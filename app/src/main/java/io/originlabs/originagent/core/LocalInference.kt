package io.originlabs.originagent.core

import android.app.ActivityManager
import android.content.Context
import com.google.ai.edge.litertlm.Backend
import com.google.ai.edge.litertlm.Content
import com.google.ai.edge.litertlm.Contents
import com.google.ai.edge.litertlm.ConversationConfig
import com.google.ai.edge.litertlm.Engine
import com.google.ai.edge.litertlm.EngineConfig
import com.google.ai.edge.litertlm.Message
import com.google.ai.edge.litertlm.SamplerConfig
import com.google.mediapipe.tasks.genai.llminference.LlmInference
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File

/**
 * The on-device runtime.
 *
 * Three public formats are supported, each by the runtime that publishes it:
 *
 *  - `.gguf` files through the bundled QVAC preview runtime, on Android 9+ ARM64;
 *  - `.litertlm` files through Google's LiteRT-LM engine, the current production
 *    runtime that can run the newest small instruct models;
 *  - MediaPipe `.task` files through the LLM Inference API, the older but very
 *    stable path that also covers Android 8 and 32-bit phones.
 *
 * Only one engine is kept loaded at a time: a phone with 4 GB of memory cannot
 * hold two models, so switching formats closes the previous engine. Every load
 * or generation failure is returned, never hidden.
 */

data class LocalGeneration(
    val ok: Boolean,
    val text: String,
    val detail: String,
    val elapsedMs: Long = 0L,
    val modelName: String = "",
)

/** A single request, split so a chat-tuned model can use its own template. */
data class LocalRequest(
    val system: String = "",
    val context: String = "",
    val recent: List<Pair<String, String>> = emptyList(),
    val request: String,
)

class LocalLlm(private val context: Context) {

    private val mutex = Mutex()
    private val qvac = QvacLocalEngine(context)

    @Volatile
    private var mediaPipe: LlmInference? = null
    @Volatile
    private var mediaPipePath: String? = null
    @Volatile
    private var mediaPipeTokens: Int = 0

    @Volatile
    private var liteRt: Engine? = null
    @Volatile
    private var liteRtPath: String? = null
    @Volatile
    private var liteRtTokens: Int = 0

    @Volatile
    private var qvacPath: String? = null

    suspend fun generate(
        modelPath: String,
        modelName: String,
        request: LocalRequest,
        contextTokens: Int = 1280,
        timeoutMs: Long = 120_000L,
    ): LocalGeneration = withContext(Dispatchers.IO) {
        val started = System.currentTimeMillis()
        val maxTokens = contextTokens.coerceIn(512, 4096)
        val gguf = modelPath.endsWith(".gguf", ignoreCase = true)
        val liteRtLm = modelPath.endsWith(".litertlm", ignoreCase = true)
        mutex.withLock {
            try {
                val answer = withTimeoutOrNull(timeoutMs) {
                    when {
                        gguf -> answerWithQvac(modelPath, modelName, request, maxTokens)
                        liteRtLm -> answerWithLiteRtLm(modelPath, request, maxTokens)
                        else -> answerWithMediaPipe(modelPath, request, maxTokens.coerceAtMost(2048))
                    }
                }
                val elapsed = System.currentTimeMillis() - started
                if (answer.isNullOrBlank()) {
                    LocalGeneration(
                        ok = false,
                        text = "",
                        detail = "The on-device model returned nothing within ${timeoutMs / 1000}s.",
                        elapsedMs = elapsed,
                        modelName = modelName,
                    )
                } else {
                    LocalGeneration(
                        ok = true,
                        text = answer.trim(),
                        detail = "Answered on this device in ${elapsed}ms.",
                        elapsedMs = elapsed,
                        modelName = modelName,
                    )
                }
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (error: Throwable) {
                releaseLocked()
                LocalGeneration(
                    ok = false,
                    text = "",
                    detail = "The on-device runtime could not load ${modelName}: " +
                        (error.message?.takeIf { it.isNotBlank() } ?: error.javaClass.simpleName),
                    elapsedMs = System.currentTimeMillis() - started,
                    modelName = modelName,
                )
            }
        }
    }

    /**
     * LiteRT-LM applies the model's own chat template, so the instructions are
     * passed as a system message and the request as a user turn instead of
     * being flattened into one completion prompt.
     */
    private fun answerWithLiteRtLm(path: String, request: LocalRequest, maxTokens: Int): String {
        val engine = ensureLiteRt(path, maxTokens)
        val conversation = engine.createConversation(
            ConversationConfig(
                systemInstruction = Contents.of(systemBlock(request)),
                initialMessages = request.recent
                    .takeLast(4)
                    .map { (role, text) ->
                        val clean = text.trim().take(240)
                        if (role.startsWith("user")) Message.user(clean) else Message.model(Contents.of(clean))
                    },
                samplerConfig = SamplerConfig(topK = 40, topP = 0.95, temperature = 0.7),
                maxOutputToken = 512,
            ),
        )
        conversation.use { chat ->
            val message = chat.sendMessage(request.request.trim())
            val text = message.contents.contents
                .mapNotNull { (it as? Content.Text)?.text }
                .joinToString("")
            return text.ifBlank { message.toString() }
        }
    }

    private suspend fun answerWithQvac(
        path: String,
        modelName: String,
        request: LocalRequest,
        maxTokens: Int,
    ): String {
        unloadMediaPipeAndLiteRt()
        qvacPath = path
        return qvac.generate(path, modelName, request, maxTokens)
    }

    private fun answerWithMediaPipe(path: String, request: LocalRequest, maxTokens: Int): String {
        val inference = ensureMediaPipe(path, maxTokens)
        return inference.generateResponse(
            LocalPrompt.build(
                profile = request.system,
                context = request.context,
                recent = request.recent,
                request = request.request,
            ),
        )
    }

    private fun systemBlock(request: LocalRequest): String = buildString {
        appendLine("You are Origin Agent, a private assistant running on the user's phone.")
        if (request.system.isNotBlank()) appendLine(request.system.trim())
        appendLine(
            "Answer directly and honestly. If you do not know, say so. " +
                "Do not claim to have taken an action you did not take.",
        )
        if (request.context.isNotBlank() && !request.context.startsWith("No local memory")) {
            appendLine()
            appendLine("Local context from this device:")
            appendLine(request.context.trim())
        }
    }

    private fun ensureMediaPipe(path: String, maxTokens: Int): LlmInference {
        val current = mediaPipe
        if (current != null && mediaPipePath == path && mediaPipeTokens == maxTokens) return current
        releaseLocked()
        val options = LlmInference.LlmInferenceOptions.builder()
            .setModelPath(path)
            .setMaxTokens(maxTokens)
            .setPreferredBackend(LlmInference.Backend.CPU)
            .build()
        val created = LlmInference.createFromOptions(context, options)
        mediaPipe = created
        mediaPipePath = path
        mediaPipeTokens = maxTokens
        return created
    }

    private fun ensureLiteRt(path: String, maxTokens: Int): Engine {
        val current = liteRt
        if (current != null && liteRtPath == path && liteRtTokens == maxTokens) return current
        releaseLocked()
        val threads = Runtime.getRuntime().availableProcessors().coerceIn(2, 4)
        val config = EngineConfig(
            modelPath = path,
            backend = Backend.CPU(threads),
            maxNumTokens = maxTokens,
            cacheDir = File(context.cacheDir, "litertlm").apply { mkdirs() }.absolutePath,
        )
        val created = Engine(config)
        created.initialize()
        liteRt = created
        liteRtPath = path
        liteRtTokens = maxTokens
        return created
    }

    fun release() {
        synchronized(this) { releaseLocked() }
    }

    private fun releaseLocked() {
        unloadMediaPipeAndLiteRt()
        qvacPath = null
        runCatching { qvac.release() }
    }

    private fun unloadMediaPipeAndLiteRt() {
        runCatching { mediaPipe?.close() }
        mediaPipe = null
        mediaPipePath = null
        mediaPipeTokens = 0
        runCatching { liteRt?.close() }
        liteRt = null
        liteRtPath = null
        liteRtTokens = 0
    }

    val loadedPath: String? get() = qvacPath ?: liteRtPath ?: mediaPipePath

    companion object {
        /** Approximate physical memory, used only to warn before a big download. */
        fun deviceRamGb(context: Context): Int {
            val manager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            val info = ActivityManager.MemoryInfo()
            runCatching { manager?.getMemoryInfo(info) }
            val bytes = if (info.totalMem > 0L) info.totalMem else 0L
            return if (bytes <= 0L) 0 else (bytes / 1_000_000_000L).toInt()
        }
    }
}

/**
 * Prompt assembly for the MediaPipe path, kept pure so it can be tested
 * without native libraries. A 0.5B-class model needs a short, explicit prompt:
 * role, relevant local context, recent turns and the current request.
 */
object LocalPrompt {

    fun build(
        profile: String,
        context: String,
        recent: List<Pair<String, String>>,
        request: String,
        maxChars: Int = 4200,
    ): String {
        val builder = StringBuilder()
        builder.appendLine("You are Origin Agent, a private assistant running on the user's phone.")
        if (profile.isNotBlank()) {
            builder.appendLine(profile.trim())
        }
        builder.appendLine("Answer directly and honestly. If you do not know, say so. Do not claim to have taken an action you did not take.")
        if (context.isNotBlank() && !context.startsWith("No local memory")) {
            builder.appendLine()
            builder.appendLine("Local context from this device:")
            builder.appendLine(context.trim())
        }
        if (recent.isNotEmpty()) {
            builder.appendLine()
            builder.appendLine("Recent conversation:")
            recent.takeLast(4).forEach { (role, text) ->
                builder.appendLine("$role: ${text.trim().take(240)}")
            }
        }
        builder.appendLine()
        builder.append("User: ${request.trim()}")
        builder.appendLine()
        builder.append("Origin:")
        val assembled = builder.toString()
        if (assembled.length <= maxChars) return assembled
        // Keep the opening instructions and the final request; trim context.
        val head = assembled.take(maxChars / 2)
        val tail = assembled.takeLast(maxChars / 2)
        return "$head\n…\n$tail"
    }
}
