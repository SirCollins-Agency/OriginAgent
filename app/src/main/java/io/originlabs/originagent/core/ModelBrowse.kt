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
 * Discovery of public, runnable models.
 *
 * The curated catalogue stays small and hand-checked. This browser covers the
 * rest of the public Hugging Face LiteRT catalogue: a person searches, sees the
 * actual files a repository publishes, and downloads one directly. Size and
 * SHA-256 come from Hugging Face's own repository metadata, so the downloader
 * can still verify every byte before a model is installed.
 *
 * Only text-generation repositories are offered: the public LiteRT catalogue
 * and the public GGUF catalogue. Only portable `.litertlm` / MediaPipe `.task`
 * files and `.gguf` files are listed. Backend-specific bundles (Google Tensor,
 * Qualcomm, Core AI, web, vision, audio) are hidden because they will not run
 * on an ordinary phone CPU, and GGUF runs through the bundled QVAC runtime on
 * Android 9+ ARM64 while the other formats also cover Android 8 and 32-bit.
 */

enum class BrowseFormat(val label: String, val extension: String) {
    LITERT_LM("LiteRT-LM", "litertlm"),
    MEDIAPIPE("MediaPipe", "task"),
    GGUF("GGUF · QVAC", "gguf"),
}

data class BrowseModel(
    val repo: String,
    val downloads: Long = 0L,
    val likes: Int = 0,
    val updated: String = "",
    val gated: Boolean = false,
    val pipeline: String = "",
) {
    val name: String
        get() = repo.substringAfter('/')
            .removeSuffix("-litert-lm")
            .removeSuffix("-LiteRT")
            .replace('-', ' ')
            .replace('_', ' ')
            .trim()

    val owner: String get() = repo.substringBefore('/', "Hugging Face")
}

data class BrowseFile(
    val repo: String,
    val path: String,
    val sizeBytes: Long,
    val sha256: String = "",
    val format: BrowseFormat = BrowseFormat.LITERT_LM,
) {
    val url: String get() = "https://huggingface.co/$repo/resolve/main/$path"

    /** Stable identity for the installed model list. */
    val id: String
        get() {
            val digest = sha256.lowercase(Locale.ROOT)
            if (digest.isNotBlank()) return "hf-" + digest.take(20)
            val repoPart = repo.lowercase(Locale.ROOT).replace(Regex("[^a-z0-9]+"), "-")
            return "hf-$repoPart-$sizeBytes"
        }

    val sizeLabel: String get() = LocalModelDownloader.formatBytes(sizeBytes)

    val quantisation: String
        get() {
            val name = path.lowercase(Locale.ROOT)
            val base = when {
                name.contains("int4") || name.contains("_q4") || name.contains("wi4") ||
                    name.contains("mixed4") || name.contains("mixed48") -> "INT4"
                name.contains("int8") || name.contains("_q8") || name.contains("wi8") ||
                    name.contains("mixed8") -> "INT8"
                name.contains("q6") -> "Q6"
                name.contains("f32") -> "FP32"
                name.contains("f16") -> "FP16"
                else -> "As published"
            }
            val dynamic = if (name.contains("dynamic")) " · dynamic" else ""
            val context = Regex("ekv(\\d+)").find(name)?.groupValues?.getOrNull(1)
            return if (context != null) "$base$dynamic · ${context} ctx" else base + dynamic
        }

    fun toSpec(): LocalModelSpec {
        val ram = when {
            sizeBytes >= 2_400_000_000L -> 8
            sizeBytes >= 1_400_000_000L -> 6
            sizeBytes >= 900_000_000L -> 4
            else -> 3
        }
        return LocalModelSpec(
            id = id,
            name = repo.substringAfter('/')
                .removeSuffix("-litert-lm")
                .removeSuffix("-LiteRT")
                .replace('-', ' ')
                .replace('_', ' ')
                .trim(),
            family = repo.substringBefore('/'),
            parameters = parametersFrom(repo),
            quantisation = quantisation,
            contextTokens = if (format == BrowseFormat.MEDIAPIPE) 1280 else 2048,
            sizeBytes = sizeBytes,
            sha256 = sha256,
            url = url,
            fileName = path,
            license = "See the model card",
            description = "Published by ${repo.substringBefore('/')} on Hugging Face. " +
                "Origin downloads this file directly and checks it against the publisher's SHA-256.",
            runtime = if (format == BrowseFormat.GGUF) LocalModelRuntime.QVAC else LocalModelRuntime.LITERT,
            minimumFreeBytes = sizeBytes + sizeBytes / 10 + 64L * 1024L * 1024L,
            recommendedRamGb = ram,
        )
    }

    companion object {
        private val parameterPattern =
            Regex("(\\d+(?:\\.\\d+)?)\\s*([bm])", RegexOption.IGNORE_CASE)

        fun parametersFrom(text: String): String {
            val match = parameterPattern.find(text) ?: return "—"
            val value = match.groupValues[1].trimEnd('.')
            val unit = match.groupValues[2].uppercase(Locale.ROOT)
            return "$value$unit"
        }
    }
}

object ModelBrowser {

    private const val BASE = "https://huggingface.co/api/models"

    private val backendSpecific = listOf(
        "google_tensor", "qualcomm", "mediatek", "coreai", "intel_", "npu_",
        "sm8850", "sm8750", "mt6993", "web.litertlm", "gpu_composite",
    )

    private val notChat = listOf(
        "-vl", "vision", "audio", "embedding", "whisper", "tts", "parakeet",
        "kokoro", "anti-spoofing", "clip-", "gesture", "detector",
    )

    /** Search the public LiteRT and GGUF text-generation catalogues. */
    suspend fun search(query: String, limit: Int = 30): List<BrowseModel> =
        withContext(Dispatchers.IO) {
            val encoded = URLEncoder.encode(query.trim(), "UTF-8")
            val cap = limit.coerceIn(2, 50)
            fun urlFor(filter: String) = buildString {
                append(BASE)
                append("?filter=").append(filter)
                append("&pipeline_tag=text-generation")
                append("&sort=downloads&direction=-1&limit=")
                append((cap / 2).coerceAtLeast(1))
                append("&full=true")
                if (encoded.isNotBlank()) append("&search=").append(encoded)
            }
            // LiteRT models first because they fit phones best. A failed GGUF
            // query must not hide the LiteRT result, and vice versa.
            val litert = runCatching { parseModels(fetch(urlFor("litert"))) }
            val gguf = runCatching { parseModels(fetch(urlFor("gguf"))) }
            val firstError = litert.exceptionOrNull() ?: gguf.exceptionOrNull()
            val merged = litert.getOrDefault(emptyList()) + gguf.getOrDefault(emptyList())
            if (merged.isEmpty() && firstError != null) throw firstError
            merged.distinctBy { it.repo }.take(cap)
        }

    /** List the runnable files a repository publishes, with size and SHA-256. */
    suspend fun files(model: BrowseModel): List<BrowseFile> = withContext(Dispatchers.IO) {
        val url = "https://huggingface.co/api/models/${model.repo}/tree/main?recursive=true&expand=true"
        parseFiles(model.repo, fetch(url))
    }

    fun parseModels(json: String): List<BrowseModel> {
        val array = runCatching { JSONArray(json) }.getOrNull()
            ?: runCatching { JSONObject(json).optJSONArray("models") }.getOrNull()
            ?: return emptyList()
        return buildList {
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: continue
                val id = item.optString("id").ifBlank { item.optString("modelId") }
                if (id.isBlank()) continue
                add(
                    BrowseModel(
                        repo = id,
                        downloads = item.optLong("downloads", 0L),
                        likes = item.optInt("likes", 0),
                        updated = item.optString("lastModified").take(10),
                        gated = when (val gated = item.opt("gated")) {
                            is Boolean -> gated
                            is String -> gated.isNotBlank() && !gated.equals("false", true)
                            else -> false
                        },
                        pipeline = item.optString("pipeline_tag"),
                    ),
                )
            }
        }
    }

    fun parseFiles(repo: String, json: String): List<BrowseFile> {
        val array = runCatching { JSONArray(json) }.getOrNull() ?: return emptyList()
        return buildList {
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: continue
                if (item.optString("type", "file") != "file") continue
                val path = item.optString("path")
                val extension = path.substringAfterLast('.', "").lowercase(Locale.ROOT)
                val format = when (extension) {
                    BrowseFormat.LITERT_LM.extension -> BrowseFormat.LITERT_LM
                    BrowseFormat.MEDIAPIPE.extension -> BrowseFormat.MEDIAPIPE
                    BrowseFormat.GGUF.extension -> BrowseFormat.GGUF
                    else -> continue
                }
                val lower = path.lowercase(Locale.ROOT)
                // Vision projectors are GGUF files too, but cannot answer text
                // on their own. The base weights are listed instead.
                if (lower.contains("mmproj") || lower.contains("projector")) continue
                if (backendSpecific.any { lower.contains(it) }) continue
                if (notChat.any { lower.contains(it) }) continue
                val size = item.optLong("size", 0L)
                if (size < 50_000_000L) continue
                val sha = (item.optJSONObject("lfs") ?: JSONObject()).optString("oid")
                add(BrowseFile(repo = repo, path = path, sizeBytes = size, sha256 = sha, format = format))
            }
        }.sortedBy { it.sizeBytes }
    }

    /**
     * Pick the file most likely to run well on this device: a small quantised
     * build that fits the free space and the physical memory. Returns null when
     * everything is genuinely too large, so the interface can say so instead of
     * starting a download that cannot finish.
     */
    fun recommend(files: List<BrowseFile>, freeBytes: Long, ramGb: Int): BrowseFile? {
        val ramCeiling = when {
            ramGb <= 0 -> 1_600_000_000L
            ramGb <= 3 -> 700_000_000L
            ramGb <= 4 -> 1_300_000_000L
            ramGb <= 6 -> 2_400_000_000L
            else -> 4_500_000_000L
        }
        return files
            .filter { it.sizeBytes in 50_000_000L..ramCeiling }
            .filter { freeBytes <= 0L || it.sizeBytes + it.sizeBytes / 10 + 64L * 1024L * 1024L <= freeBytes }
            .minWithOrNull(
                compareBy<BrowseFile> { rank(it.path) }.thenBy { it.sizeBytes },
            )
    }

    private fun rank(path: String): Int {
        val name = path.lowercase(Locale.ROOT)
        return when {
            name.contains("int4") || name.contains("wi4") || name.contains("mixed48") -> 0
            name.contains("q4_k_m") || name.contains("q4_k_s") || name.contains("iq4") -> 1
            name.contains("mixed") -> 2
            name.contains("q5_k_m") || name.contains("q5") -> 3
            name.contains("int8") || name.contains("wi8") || name.contains("_q8") ||
                name.contains("q8_0") -> 4
            name.contains("q6") -> 5
            name.contains("f16") || name.contains("bf16") -> 6
            name.contains("f32") -> 7
            else -> 8
        }
    }

    private fun fetch(url: String): String {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.requestMethod = "GET"
        connection.connectTimeout = 20_000
        connection.readTimeout = 40_000
        connection.instanceFollowRedirects = true
        connection.setRequestProperty("Accept", "application/json")
        connection.setRequestProperty(
            "User-Agent",
            "OriginAgent/${AppwriteConfig.APP_VERSION} (+https://github.com/SirCollins-Agency/OriginAgent)",
        )
        try {
            val code = connection.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("Hugging Face answered HTTP $code for that request.")
            }
            return connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            runCatching { connection.disconnect() }
        }
    }
}
