package io.originlabs.originagent.core

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale

/**
 * Ring 1 — Essential Intelligence.
 *
 * The local inference plane is deliberately provider-neutral. QVAC is the
 * first-choice local runtime: its adapter lives here behind [QvacClient], and
 * the rest of the product never talks to a model endpoint directly. The
 * deterministic [OriginEngine] remains the always-available floor, so Guest
 * Mode is useful before a model is configured.
 */

enum class ModelRuntime(val label: String, val short: String) {
    QVAC("QVAC · local", "QVAC"),
    LITERT("LiteRT · on-device", "LiteRT"),
    ONNX("ONNX Runtime · on-device", "ONNX"),
    GGUF("GGUF · on-device", "GGUF"),
    CLOUD("Origin Cloud · managed", "Cloud"),
    DETERMINISTIC("Origin local · deterministic", "Local"),
}

enum class ModelState(val label: String) {
    ACTIVE("Active"),
    READY("Ready"),
    RUNTIME_REQUIRED("Needs runtime"),
    DOWNLOAD("Download"),
    PLANNED("Planned"),
}

data class OriginModel(
    val id: String,
    val name: String,
    val family: String,
    val runtime: ModelRuntime,
    val parameters: String,
    val quantisation: String,
    val contextTokens: Int,
    val sizeMb: Int,
    val state: ModelState,
    val description: String,
    val privacy: String,
)

/** The Model Hub catalogue. It is a plan, not a download queue: nothing here
 * claims to be installed until a runtime reports it. */
object ModelCatalog {

    val models: List<OriginModel> = listOf(
        OriginModel(
            id = "qvac-llama-3.2-1b",
            name = "Llama 3.2 1B Instruct",
            family = "Llama",
            runtime = ModelRuntime.QVAC,
            parameters = "1B",
            quantisation = "Q4_K_M",
            contextTokens = 8192,
            sizeMb = 780,
            state = ModelState.RUNTIME_REQUIRED,
            description = "The default QVAC target: fast, private instruction-following that fits a 4 GB phone.",
            privacy = "On-device through QVAC",
        ),
        OriginModel(
            id = "qvac-qwen3-0.6b",
            name = "Qwen 3 0.6B",
            family = "Qwen",
            runtime = ModelRuntime.QVAC,
            parameters = "0.6B",
            quantisation = "Q4_0",
            contextTokens = 4096,
            sizeMb = 420,
            state = ModelState.RUNTIME_REQUIRED,
            description = "The smallest QVAC profile. Good for quick classification, rewriting and recall.",
            privacy = "On-device through QVAC",
        ),
        OriginModel(
            id = "qvac-gemma-3-1b",
            name = "Gemma 3 1B",
            family = "Gemma",
            runtime = ModelRuntime.QVAC,
            parameters = "1B",
            quantisation = "Q4_K_M",
            contextTokens = 8192,
            sizeMb = 810,
            state = ModelState.RUNTIME_REQUIRED,
            description = "A warm, compact QVAC profile with strong multilingual behaviour.",
            privacy = "On-device through QVAC",
        ),
        OriginModel(
            id = "litert-gemma-3-1b",
            name = "Gemma 3 1B (LiteRT)",
            family = "Gemma",
            runtime = ModelRuntime.LITERT,
            parameters = "1B",
            quantisation = "INT4",
            contextTokens = 4096,
            sizeMb = 560,
            state = ModelState.PLANNED,
            description = "Android-native LiteRT path, kept as a fallback when a QVAC node is unavailable.",
            privacy = "On-device",
        ),
        OriginModel(
            id = "onnx-phi-3-mini",
            name = "Phi-3 Mini (ONNX)",
            family = "Phi",
            runtime = ModelRuntime.ONNX,
            parameters = "3.8B",
            quantisation = "INT4",
            contextTokens = 4096,
            sizeMb = 2100,
            state = ModelState.PLANNED,
            description = "Higher quality, heavier footprint. Reserved for 8 GB devices and up.",
            privacy = "On-device",
        ),
        OriginModel(
            id = "gguf-llama-3.2-3b",
            name = "Llama 3.2 3B (GGUF)",
            family = "Llama",
            runtime = ModelRuntime.GGUF,
            parameters = "3B",
            quantisation = "Q4_K_M",
            contextTokens = 8192,
            sizeMb = 1900,
            state = ModelState.PLANNED,
            description = "llama.cpp profile for teams that bring their own local runtime.",
            privacy = "On-device",
        ),
        OriginModel(
            id = "origin-local",
            name = "Origin local",
            family = "Deterministic",
            runtime = ModelRuntime.DETERMINISTIC,
            parameters = "—",
            quantisation = "—",
            contextTokens = 0,
            sizeMb = 0,
            state = ModelState.READY,
            description = "The always-available floor: intent routing, memory ranking, planning and tools with no download.",
            privacy = "On-device, no network",
        ),
        OriginModel(
            id = "origin-cloud",
            name = "Origin Cloud",
            family = "Managed",
            runtime = ModelRuntime.CLOUD,
            parameters = "Managed",
            quantisation = "—",
            contextTokens = 128000,
            sizeMb = 0,
            state = ModelState.PLANNED,
            description = "Optional, explicit cloud routing for tasks a device should not carry. Never silent.",
            privacy = "Cloud, per task",
        ),
    )

    fun find(id: String): OriginModel = models.firstOrNull { it.id == id } ?: models.last()
}

data class QvacConfig(
    val enabled: Boolean = false,
    val endpoint: String = "http://127.0.0.1:8080",
    val model: String = "qvac-local",
    val apiKey: String = "",
) {
    fun toJson(): JSONObject = JSONObject()
        .put("enabled", enabled)
        .put("endpoint", endpoint)
        .put("model", model)
        .put("apiKey", apiKey)

    companion object {
        fun fromJson(json: JSONObject): QvacConfig = QvacConfig(
            enabled = json.optBoolean("enabled", false),
            endpoint = json.optString("endpoint", "http://127.0.0.1:8080"),
            model = json.optString("model", "qvac-local"),
            apiKey = json.optString("apiKey"),
        )
    }
}

data class QvacHealth(
    val reachable: Boolean,
    val detail: String,
    val latencyMs: Long = 0L,
    val models: List<String> = emptyList(),
)

data class QvacReply(
    val ok: Boolean,
    val content: String,
    val detail: String = "",
)

/**
 * A thin, honest QVAC bridge.
 *
 * QVAC exposes a local runtime to the app. This client speaks the
 * OpenAI-compatible HTTP shape that QVAC nodes and local model servers commonly
 * present, so the app can be pointed at a QVAC node without bundling native
 * binaries. If the node is absent, nothing breaks: the deterministic floor
 * answers instead.
 */
class QvacClient(private val config: QvacConfig) {

    private fun apiBase(): String {
        val clean = config.endpoint.trim().trimEnd('/')
        return if (clean.endsWith("/v1")) clean else "$clean/v1"
    }

    suspend fun health(): QvacHealth = withContext(Dispatchers.IO) {
        val started = System.currentTimeMillis()
        runCatching {
            val connection = open("${apiBase()}/models", "GET")
            val code = connection.responseCode
            val body = readBody(connection)
            connection.disconnect()
            val latency = System.currentTimeMillis() - started
            if (code in 200..299) {
                val names = runCatching {
                    val data = JSONObject(body).optJSONArray("data") ?: JSONArray()
                    buildList {
                        for (index in 0 until data.length()) {
                            data.optJSONObject(index)?.optString("id")
                                ?.takeIf { it.isNotBlank() }
                                ?.let(::add)
                        }
                    }
                }.getOrDefault(emptyList())
                QvacHealth(
                    reachable = true,
                    detail = if (names.isEmpty()) {
                        "QVAC node answered in ${latency}ms."
                    } else {
                        "${names.size} model${if (names.size == 1) "" else "s"} available · ${latency}ms"
                    },
                    latencyMs = latency,
                    models = names,
                )
            } else {
                QvacHealth(false, "Node answered HTTP $code.", latency)
            }
        }.getOrElse { error ->
            QvacHealth(false, error.message ?: "QVAC node unreachable.")
        }
    }

    suspend fun complete(prompt: String, system: String? = null): QvacReply = withContext(Dispatchers.IO) {
        runCatching {
            val connection = open("${apiBase()}/chat/completions", "POST")
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/json")
            val messages = JSONArray().apply {
                if (!system.isNullOrBlank()) {
                    put(JSONObject().put("role", "system").put("content", system))
                }
                put(JSONObject().put("role", "user").put("content", prompt))
            }
            val payload = JSONObject()
                .put("model", config.model)
                .put("messages", messages)
                .put("temperature", 0.4)
                .put("stream", false)
            connection.outputStream.use { it.write(payload.toString().toByteArray()) }
            val code = connection.responseCode
            val body = readBody(connection)
            connection.disconnect()
            if (code !in 200..299) {
                return@runCatching QvacReply(false, "", "QVAC returned HTTP $code.")
            }
            val content = JSONObject(body)
                .optJSONArray("choices")
                ?.optJSONObject(0)
                ?.optJSONObject("message")
                ?.optString("content")
                .orEmpty()
            if (content.isBlank()) {
                QvacReply(false, "", "QVAC returned an empty completion.")
            } else {
                QvacReply(true, content.trim(), "Model · ${config.model}")
            }
        }.getOrElse { error ->
            QvacReply(false, "", error.message ?: "QVAC request failed.")
        }
    }

    private fun open(url: String, method: String): HttpURLConnection {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.requestMethod = method
        connection.connectTimeout = 2500
        connection.readTimeout = 12000
        connection.setRequestProperty("Accept", "application/json")
        if (config.apiKey.isNotBlank()) {
            connection.setRequestProperty("Authorization", "Bearer ${config.apiKey}")
        }
        return connection
    }

    private fun readBody(connection: HttpURLConnection): String = runCatching {
        val stream = if (connection.responseCode in 200..299) {
            connection.inputStream
        } else {
            connection.errorStream
        }
        stream?.bufferedReader()?.use { it.readText() }.orEmpty()
    }.getOrDefault("")
}

class ModelHubRepository(context: Context) {
    private val prefs = context.getSharedPreferences("origin_models", Context.MODE_PRIVATE)

    fun config(): QvacConfig = prefs.getString(KEY_QVAC, null)
        ?.let { runCatching { QvacConfig.fromJson(JSONObject(it)) }.getOrNull() }
        ?: QvacConfig()

    fun saveConfig(config: QvacConfig) {
        prefs.edit().putString(KEY_QVAC, config.toJson().toString()).apply()
    }

    fun activeModelId(): String = prefs.getString(KEY_ACTIVE, "origin-local") ?: "origin-local"

    fun saveActiveModel(id: String) {
        prefs.edit().putString(KEY_ACTIVE, id).apply()
    }

    companion object {
        private const val KEY_QVAC = "qvac"
        private const val KEY_ACTIVE = "active_model"
    }
}

/** A memory with an explainable relevance score. */
data class RankedMemory(val memory: Memory, val score: Double, val reason: String)

/**
 * Local lexical ranking with recency and Space affinity. It is intentionally
 * transparent: the UI can show why a memory surfaced, and no embedding service
 * or network call is required for recall to work.
 */
object MemoryRanker {

    private val stopWords = setOf(
        "the", "a", "an", "and", "or", "to", "of", "in", "on", "for", "with",
        "is", "are", "was", "were", "be", "been", "it", "this", "that", "my",
        "me", "i", "we", "you", "your", "our", "at", "as", "by", "from",
    )

    fun tokens(text: String): List<String> = text.lowercase(Locale.ROOT)
        .split(Regex("[^\\p{L}\\p{N}]+"))
        .filter { it.length > 1 && it !in stopWords }
        .distinct()

    fun rank(
        memories: List<Memory>,
        query: String,
        spaceId: String? = null,
        limit: Int = 6,
    ): List<RankedMemory> {
        val phrase = query.trim().lowercase(Locale.ROOT)
        val queryTokens = tokens(query)
        val relevant = memories.filter { spaceId == null || it.spaceId == spaceId }
        if (relevant.isEmpty()) return emptyList()
        val newest = relevant.maxOfOrNull { it.at } ?: 0L
        val oldest = relevant.minOfOrNull { it.at } ?: 0L
        val span = (newest - oldest).coerceAtLeast(1L)

        return relevant.map { memory ->
            val haystack = memory.text.lowercase(Locale.ROOT)
            val memoryTokens = tokens(memory.text).toSet()
            val overlap = queryTokens.count { it in memoryTokens }
            val phraseHit = phrase.isNotBlank() && haystack.contains(phrase)
            val recency = ((memory.at - oldest).toDouble() / span).coerceIn(0.0, 1.0)
            val score = when {
                phrase.isBlank() -> recency
                phraseHit && overlap > 0 -> 8.0 + overlap + recency
                phraseHit -> 6.0 + recency
                else -> overlap * 2.4 + recency
            }
            val reason = when {
                phraseHit -> "matches “${query.trim()}”"
                overlap > 0 -> "shares ${overlap} term${if (overlap == 1) "" else "s"}"
                else -> "recent context"
            }
            RankedMemory(memory, score, reason)
        }
            .filter { queryTokens.isEmpty() || it.score > 1.0 }
            .sortedByDescending { it.score }
            .take(limit)
    }

    /** Compact context block handed to a model or the deterministic planner. */
    fun contextBlock(
        memories: List<Memory>,
        spaces: List<Space>,
        query: String,
        limit: Int = 4,
    ): String {
        val ranked = rank(memories, query, limit = limit)
        if (ranked.isEmpty()) return "No local memory matched."
        val names = spaces.associate { it.id to it.name }
        return ranked.joinToString("\n") { rankedMemory ->
            val space = rankedMemory.memory.spaceId?.let { names[it] }
            val label = if (space != null) " · $space" else ""
            "• ${rankedMemory.memory.text}$label"
        }
    }
}

data class PersonalizationProfile(
    val memoryCount: Int,
    val spaceCount: Int,
    val messageCount: Int,
    val topSpace: String?,
    val keptToday: Int,
)

object PersonalizationEngine {
    fun profile(
        memories: List<Memory>,
        spaces: List<Space>,
        messages: List<ChatMessage>,
        now: Long = System.currentTimeMillis(),
    ): PersonalizationProfile {
        val top = spaces.maxByOrNull { space -> memories.count { it.spaceId == space.id } }
            ?.takeIf { space -> memories.any { it.spaceId == space.id } }
            ?.name
        val dayAgo = now - 24L * 60L * 60L * 1000L
        return PersonalizationProfile(
            memoryCount = memories.size,
            spaceCount = spaces.size,
            messageCount = messages.count { it.role == MessageRole.USER },
            topSpace = top,
            keptToday = memories.count { it.at >= dayAgo },
        )
    }
}

/** One transparent routing decision, shown in the UI. */
data class IntelligenceRoute(
    val label: String,
    val detail: String,
    val runtime: ModelRuntime,
)

object IntelligenceRouter {
    fun route(
        modelId: String,
        qvac: QvacHealth?,
        qvacEnabled: Boolean,
        endpoint: String = "http://127.0.0.1:8080",
    ): IntelligenceRoute {
        val wantsEndpoint = qvacEnabled && modelId.isNotBlank() && modelId != "origin-local"
        val local = ModelEndpoints.isLocal(endpoint)
        val liveLabel = if (local) "Local model" else "Model endpoint"
        return when {
            wantsEndpoint && qvac?.reachable == true -> IntelligenceRoute(
                label = liveLabel,
                detail = if (local) {
                    "Routed to ${qvac.detail} on your device."
                } else {
                    "Routed to ${qvac.detail} on the endpoint you configured."
                },
                runtime = ModelRuntime.QVAC,
            )
            wantsEndpoint && qvac != null && !qvac.reachable -> IntelligenceRoute(
                label = "Endpoint requested",
                detail = "Endpoint not reachable; the deterministic floor is answering.",
                runtime = ModelRuntime.DETERMINISTIC,
            )
            wantsEndpoint -> IntelligenceRoute(
                label = "Endpoint requested",
                detail = "Not probed yet; the endpoint is tried before any fallback.",
                runtime = ModelRuntime.DETERMINISTIC,
            )
            else -> IntelligenceRoute(
                label = "Origin local",
                detail = "Intent routing, memory ranking, planning and tools run on-device.",
                runtime = ModelRuntime.DETERMINISTIC,
            )
        }
    }
}

/** URL-encoding helper kept here so the QVAC client stays dependency-free. */
internal fun encodeQuery(value: String): String = URLEncoder.encode(value, "UTF-8")
