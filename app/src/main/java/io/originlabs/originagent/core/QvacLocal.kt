package io.originlabs.originagent.core

import android.content.Context
import android.os.Build
import io.tether.qvac.sdk.QvacClient
import io.tether.qvac.sdk.QvacCompletionOptions
import io.tether.qvac.sdk.QvacGenerationOptions
import io.tether.qvac.sdk.QvacMessage
import io.tether.qvac.sdk.barekit.AndroidServiceTransport
import io.tether.qvac.sdk.completion
import io.tether.qvac.sdk.models
import io.tether.qvac.sdk.run
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * QVAC's preview GGUF runtime, bundled in the APK.
 *
 * The runtime is an arm64 native worker published for Android 9 and newer. It
 * lives in its own process, so a phone that cannot run it never loads any of
 * its native code: [QvacRuntime.isSupported] is checked before a connection is
 * opened, and Android 8 / 32-bit devices keep using MediaPipe and LiteRT-LM.
 *
 * Only GGUF files are sent here. Models in `.task` and `.litertlm` format keep
 * their own engines, and no two engines are loaded at the same time.
 */
object QvacRuntime {

    /** QVAC publishes 64-bit ARM native code only. */
    private val supportedAbis = setOf("arm64-v8a")

    fun isSupported(
        sdkInt: Int = Build.VERSION.SDK_INT,
        abis: List<String> = Build.SUPPORTED_ABIS.toList(),
    ): Boolean = unsupportedReason(sdkInt, abis) == null

    /** A precise, user-facing reason, or null when the runtime can run here. */
    fun unsupportedReason(
        sdkInt: Int = Build.VERSION.SDK_INT,
        abis: List<String> = Build.SUPPORTED_ABIS.toList(),
    ): String? = when {
        sdkInt < Build.VERSION_CODES.Q ->
            "QVAC's GGUF runtime needs Android 9 or newer. This device can still run " +
                "MediaPipe .task and LiteRT-LM .litertlm models."
        abis.none { it in supportedAbis } ->
            "QVAC's GGUF runtime is 64-bit ARM only. This device can still run " +
                "MediaPipe .task and LiteRT-LM .litertlm models."
        else -> null
    }

    fun isArm64(abis: List<String> = Build.SUPPORTED_ABIS.toList()): Boolean =
        abis.any { it in supportedAbis }
}

internal class QvacLocalEngine(context: Context) {

    private val app = context.applicationContext
    private val mutex = Mutex()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var client: QvacClient? = null
    private var transport: AndroidServiceTransport? = null

    /** Keep one GGUF resident between turns, exactly like the other engines. */
    private var loadedId: String? = null
    private var loadedPath: String? = null
    private var loadedTokens: Int = 0

    suspend fun generate(
        modelPath: String,
        modelName: String,
        request: LocalRequest,
        contextTokens: Int,
    ): String = withContext(Dispatchers.IO) {
        QvacRuntime.unsupportedReason()?.let { reason -> throw IllegalStateException(reason) }
        mutex.withLock {
            val qvac = ensureClient()
            val tokens = contextTokens.coerceIn(512, 4096)
            val id = ensureModel(qvac, modelPath, modelName, tokens)
            val history = buildList {
                add(QvacMessage.system(systemBlock(request)))
                request.recent.takeLast(4).forEach { (role, text) ->
                    val clean = text.trim().take(240)
                    if (clean.isNotEmpty()) {
                        val speaker =
                            if (role.contains("user", ignoreCase = true)) "user" else "assistant"
                        add(QvacMessage(speaker, clean))
                    }
                }
                add(QvacMessage.user(request.request.trim()))
            }
            val conversation = qvac.completion.run(
                modelId = id,
                history = history,
                options = QvacCompletionOptions(
                    generation = QvacGenerationOptions(
                        temperature = 0.7,
                        topP = 0.95,
                        topK = 40.0,
                        predict = 512L,
                    ),
                    stream = false,
                ),
            )
            conversation.text()
        }
    }

    private suspend fun ensureModel(
        qvac: QvacClient,
        modelPath: String,
        modelName: String,
        contextTokens: Int,
    ): String {
        loadedId?.let { current ->
            if (loadedPath == modelPath && loadedTokens == contextTokens) return current
        }
        unloadModel(qvac)
        val threads = Runtime.getRuntime().availableProcessors().coerceIn(2, 4)
        val config = buildJsonObject {
            put("threads", threads)
            put("ctxSize", contextTokens)
            put("device", "cpu")
        }
        val loaded = qvac.models.load(
            source = modelPath,
            modelType = "llamacpp-completion",
            modelName = modelName,
            modelConfig = config,
        )
        val id = loaded.modelId
        if (!loaded.success || id.isNullOrBlank()) {
            throw IllegalStateException(
                loaded.error?.takeIf { it.isNotBlank() }
                    ?: "The QVAC runtime could not load this GGUF file.",
            )
        }
        loadedId = id
        loadedPath = modelPath
        loadedTokens = contextTokens
        return id
    }

    private suspend fun unloadModel(qvac: QvacClient) {
        val current = loadedId
        loadedId = null
        loadedPath = null
        loadedTokens = 0
        if (current != null) runCatching { qvac.models.unload(current) }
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

    private suspend fun ensureClient(): QvacClient {
        client?.let { return it }
        val connected = AndroidServiceTransport.connect(app)
        val created = QvacClient(connected)
        transport = connected
        client = created
        return created
    }

    /** Drop the worker connection without blocking the caller. */
    fun release() {
        val current = client
        client = null
        transport = null
        loadedId = null
        loadedPath = null
        loadedTokens = 0
        if (current != null) {
            scope.launch { runCatching { current.close() } }
        }
    }
}
