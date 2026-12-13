package io.originlabs.originagent.core

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale

/**
 * Real model discovery, kept honest.
 *
 * Origin does not bundle weights. What it can do is (a) talk to any
 * OpenAI-compatible endpoint a person controls and list the models that endpoint
 * actually serves, and (b) search the public Hugging Face catalogue for GGUF
 * models worth loading into that endpoint. A search result is a lead, not an
 * installed model; the interface says so explicitly.
 */

enum class ModelSource(val label: String, val short: String) {
    ENDPOINT("Your endpoint", "Endpoint"),
    HUGGING_FACE("Hugging Face", "HF"),
}

data class DiscoveredModel(
    val id: String,
    val source: ModelSource,
    val author: String = "",
    val downloads: Long = 0L,
    val likes: Int = 0,
    val updated: String = "",
    val pipeline: String = "",
    val gated: Boolean = false,
    val url: String = "",
)

/** A one-tap starting point for an OpenAI-compatible runtime. */
data class ModelEndpointPreset(
    val id: String,
    val label: String,
    val endpoint: String,
    val local: Boolean,
    val keyHint: String,
    val note: String,
)

object ModelEndpoints {

    val presets: List<ModelEndpointPreset> = listOf(
        ModelEndpointPreset(
            id = "qvac",
            label = "QVAC",
            endpoint = "http://127.0.0.1:8080/v1",
            local = true,
            keyHint = "Optional",
            note = "The default local node. Run QVAC on this device.",
        ),
        ModelEndpointPreset(
            id = "ollama",
            label = "Ollama",
            endpoint = "http://127.0.0.1:11434/v1",
            local = true,
            keyHint = "Not needed",
            note = "Ollama's OpenAI-compatible API on this device.",
        ),
        ModelEndpointPreset(
            id = "lmstudio",
            label = "LM Studio",
            endpoint = "http://127.0.0.1:1234/v1",
            local = true,
            keyHint = "Not needed",
            note = "Start the local server in LM Studio first.",
        ),
        ModelEndpointPreset(
            id = "llamacpp",
            label = "llama.cpp",
            endpoint = "http://127.0.0.1:8081/v1",
            local = true,
            keyHint = "Optional",
            note = "A llama.cpp server on this device or local network.",
        ),
        ModelEndpointPreset(
            id = "openrouter",
            label = "OpenRouter",
            endpoint = "https://openrouter.ai/api/v1",
            local = false,
            keyHint = "Required",
            note = "Hundreds of hosted models through one key.",
        ),
        ModelEndpointPreset(
            id = "groq",
            label = "Groq",
            endpoint = "https://api.groq.com/openai/v1",
            local = false,
            keyHint = "Required",
            note = "Very fast hosted inference.",
        ),
        ModelEndpointPreset(
            id = "together",
            label = "Together",
            endpoint = "https://api.together.xyz/v1",
            local = false,
            keyHint = "Required",
            note = "Open models, hosted.",
        ),
        ModelEndpointPreset(
            id = "mistral",
            label = "Mistral",
            endpoint = "https://api.mistral.ai/v1",
            local = false,
            keyHint = "Required",
            note = "Mistral's hosted API.",
        ),
        ModelEndpointPreset(
            id = "deepseek",
            label = "DeepSeek",
            endpoint = "https://api.deepseek.com/v1",
            local = false,
            keyHint = "Required",
            note = "DeepSeek's hosted API.",
        ),
        ModelEndpointPreset(
            id = "openai",
            label = "OpenAI",
            endpoint = "https://api.openai.com/v1",
            local = false,
            keyHint = "Required",
            note = "OpenAI's hosted API.",
        ),
    )

    /** Normalise a typed endpoint, accepting a bare host or a full URL. */
    fun normalize(raw: String, defaultScheme: String = "http"): String? {
        var value = raw.trim()
        if (value.isEmpty()) return null
        if (!value.startsWith("http://", ignoreCase = true) &&
            !value.startsWith("https://", ignoreCase = true)
        ) {
            value = "$defaultScheme://$value"
        }
        value = value.trimEnd('/')
        val parsed = runCatching { URL(value) }.getOrNull() ?: return null
        if (parsed.host.isNullOrBlank()) return null
        return value
    }

    /**
     * A privacy label, not a security boundary. It decides whether the UI says
     * "on this device / local network" or "remote service".
     */
    fun isLocal(endpoint: String): Boolean {
        val host = runCatching { URL(endpoint).host }.getOrNull()
            ?.lowercase(Locale.ROOT)
            ?: return true
        if (host == "localhost" || host == "127.0.0.1" || host == "::1" ||
            host == "10.0.2.2" || host.endsWith(".local")
        ) {
            return true
        }
        if (host.startsWith("10.") || host.startsWith("192.168.")) return true
        if (host.startsWith("172.")) {
            val second = host.split('.').getOrNull(1)?.toIntOrNull() ?: return false
            return second in 16..31
        }
        return false
    }

    fun presetFor(endpoint: String): ModelEndpointPreset? =
        presets.firstOrNull { it.endpoint.trimEnd('/') == endpoint.trimEnd('/') }
}

/**
 * Thin client for the public Hugging Face catalogue.
 *
 * The app sends only the search terms a person types. No memory, prompt or
 * document content is included in discovery requests.
 */
class HuggingFaceClient {

    suspend fun search(query: String, limit: Int = 24): Result<List<DiscoveredModel>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val params = buildString {
                    append("https://huggingface.co/api/models?filter=gguf")
                    append("&sort=downloads&direction=-1")
                    append("&limit=").append(limit.coerceIn(1, 50))
                    if (query.isNotBlank()) {
                        append("&search=").append(
                            URLEncoder.encode(query.trim(), "UTF-8"),
                        )
                    }
                }
                val connection = URL(params).openConnection() as HttpURLConnection
                connection.requestMethod = "GET"
                connection.connectTimeout = 6000
                connection.readTimeout = 12000
                connection.setRequestProperty("Accept", "application/json")
                connection.setRequestProperty(
                    "User-Agent",
                    "OriginAgent/${AppwriteConfig.APP_VERSION} (+https://github.com/SirCollins-Agency/OriginAgent)",
                )
                val code = connection.responseCode
                val body = runCatching {
                    val stream = if (code in 200..299) {
                        connection.inputStream
                    } else {
                        connection.errorStream
                    }
                    stream?.bufferedReader()?.use { it.readText() }.orEmpty()
                }.getOrDefault("")
                connection.disconnect()
                if (code !in 200..299) {
                    error("Hugging Face answered HTTP $code.")
                }
                parse(body)
            }
        }

    companion object {
        /** Pure parser, covered by JVM tests with a captured response shape. */
        fun parse(body: String): List<DiscoveredModel> = runCatching {
            val array = JSONArray(body)
            buildList {
                for (index in 0 until array.length()) {
                    val item = array.optJSONObject(index) ?: continue
                    val id = item.optString("id").trim()
                    if (id.isEmpty()) continue
                    val gated = when (val raw = item.opt("gated")) {
                        is Boolean -> raw
                        is String -> raw.isNotBlank() && !raw.equals("false", true)
                        else -> false
                    }
                    add(
                        DiscoveredModel(
                            id = id,
                            source = runCatching {
                                ModelSource.valueOf(item.optString("source").uppercase(Locale.ROOT))
                            }.getOrDefault(ModelSource.HUGGING_FACE),
                            author = item.optString("author")
                                .ifBlank { id.substringBefore('/', "") },
                            downloads = item.optLong("downloads", 0L),
                            likes = item.optInt("likes", 0),
                            updated = item.optString("lastModified")
                                .take(10)
                                .ifBlank { item.optString("updated").take(10) }
                                .ifBlank { item.optString("createdAt").take(10) },
                            pipeline = item.optString("pipeline_tag")
                                .ifBlank { item.optString("pipeline") },
                            gated = gated,
                            url = item.optString("url")
                                .ifBlank { "https://huggingface.co/$id" },
                        ),
                    )
                }
            }
        }.getOrElse { emptyList() }

        fun fromJsonArray(array: JSONArray): List<DiscoveredModel> = parse(array.toString())

        fun asJson(model: DiscoveredModel): JSONObject = JSONObject()
            .put("id", model.id)
            .put("source", model.source.name)
            .put("author", model.author)
            .put("downloads", model.downloads)
            .put("likes", model.likes)
            .put("updated", model.updated)
            .put("pipeline", model.pipeline)
            .put("gated", model.gated)
            .put("url", model.url)
    }
}
