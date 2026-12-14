package io.originlabs.originagent.core

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.Locale
import java.util.UUID
import kotlin.coroutines.coroutineContext

/**
 * Real, on-device model downloads.
 *
 * Origin ships no weights inside the APK. Instead the Model Hub carries a small,
 * verified catalogue of public MediaPipe LiteRT models and downloads the one a
 * person chooses directly from the model's public source. The file is stored in
 * app-private storage, checked against a published SHA-256, and only then handed
 * to the on-device runtime. Every failure is reported with a reason; nothing is
 * described as installed until the bytes are on disk and verified.
 *
 * The catalogue only links public, non-gated repositories. Gated families such
 * as the public Gemma LiteRT repos require accepting a licence on Hugging Face
 * with an account, so they are deliberately not offered as one-tap downloads.
 */

enum class LocalModelRuntime(val label: String) {
    LITERT("LiteRT · on this device"),
    QVAC("QVAC · on this device"),
    CUSTOM("LiteRT · custom source"),
}

data class LocalModelSpec(
    val id: String,
    val name: String,
    val family: String,
    val parameters: String,
    val quantisation: String,
    val contextTokens: Int,
    val sizeBytes: Long,
    val sha256: String,
    val url: String,
    val fileName: String,
    val license: String,
    val description: String,
    val runtime: LocalModelRuntime = LocalModelRuntime.LITERT,
    val minimumFreeBytes: Long = sizeBytes + sizeBytes / 10 + 64L * 1024L * 1024L,
    val recommendedRamGb: Int = 3,
) {
    val sizeLabel: String
        get() = when {
            sizeBytes >= 1_000_000_000L -> String.format(
                Locale.US,
                "%.1f GB",
                sizeBytes / 1_000_000_000.0,
            )
            else -> "${sizeBytes / 1_000_000L} MB"
        }

    /** Which on-device runtime can run this file. */
    val formatLabel: String
        get() = when {
            fileName.endsWith(".litertlm", ignoreCase = true) -> "LiteRT-LM"
            fileName.endsWith(".gguf", ignoreCase = true) -> "GGUF · QVAC"
            else -> "MediaPipe"
        }

    fun toJson(): JSONObject = JSONObject()
        .put("id", id)
        .put("name", name)
        .put("family", family)
        .put("parameters", parameters)
        .put("quantisation", quantisation)
        .put("contextTokens", contextTokens)
        .put("sizeBytes", sizeBytes)
        .put("sha256", sha256)
        .put("url", url)
        .put("fileName", fileName)
        .put("license", license)
        .put("description", description)
        .put("runtime", runtime.name)
        .put("minimumFreeBytes", minimumFreeBytes)
        .put("recommendedRamGb", recommendedRamGb)

    companion object {
        fun fromJson(json: JSONObject): LocalModelSpec = LocalModelSpec(
            id = json.optString("id").ifBlank { UUID.randomUUID().toString() },
            name = json.optString("name", "Local model"),
            family = json.optString("family", "Custom"),
            parameters = json.optString("parameters", "—"),
            quantisation = json.optString("quantisation", "—"),
            contextTokens = json.optInt("contextTokens", 1024),
            sizeBytes = json.optLong("sizeBytes", 0L),
            sha256 = json.optString("sha256"),
            url = json.optString("url"),
            fileName = json.optString("fileName", "model.task"),
            license = json.optString("license", "Check the source"),
            description = json.optString("description"),
            runtime = runCatching { LocalModelRuntime.valueOf(json.optString("runtime")) }
                .getOrDefault(LocalModelRuntime.CUSTOM),
            minimumFreeBytes = json.optLong(
                "minimumFreeBytes",
                (json.optLong("sizeBytes", 0L) * 11) / 10 + 64L * 1024L * 1024L,
            ),
            recommendedRamGb = json.optInt("recommendedRamGb", 3),
        )
    }
}

object LocalModelCatalogue {

    /**
     * Sizes and SHA-256 values come from the public Hugging Face repository
     * metadata (`x-linked-size` / `x-linked-etag`) at build time. The downloader
     * re-checks every byte, so a moved or replaced file fails closed.
     */
    val curated: List<LocalModelSpec> = listOf(
        LocalModelSpec(
            id = "lfm25-230m-int4",
            name = "LFM2.5 230M",
            family = "Liquid AI",
            parameters = "230M",
            quantisation = "INT4 · 2048 ctx",
            contextTokens = 2048,
            sizeBytes = 176_816_128L,
            sha256 = "edca94b195d5d2e88a6066d219df5168a619c92b63e81958e6efc4a03e335b21",
            url = "https://huggingface.co/litert-community/LFM2.5-230M/resolve/main/" +
                "LFM2.5-230M_int4.litertlm",
            fileName = "LFM2.5-230M_int4.litertlm",
            license = "LFM Open License",
            description = "The smallest working model here: under 200 MB, quick to load and " +
                "tuned for phones. Best first download if storage is tight.",
            recommendedRamGb = 3,
        ),
        LocalModelSpec(
            id = "lfm25-350m-int4",
            name = "LFM2.5 350M",
            family = "Liquid AI",
            parameters = "350M",
            quantisation = "INT4 · 2048 ctx",
            contextTokens = 2048,
            sizeBytes = 248_053_760L,
            sha256 = "5abcf699ce75520e56fc263846d3f3c5139ca2a59719f170e9acbcdebd537fe5",
            url = "https://huggingface.co/litert-community/LFM2.5-350M/resolve/main/" +
                "LFM2.5-350M_int4.litertlm",
            fileName = "LFM2.5-350M_int4.litertlm",
            license = "LFM Open License",
            description = "A little more capable than the 230M build for a quarter of a " +
                "gigabyte. Comfortable on a 4 GB phone.",
            recommendedRamGb = 3,
        ),
        LocalModelSpec(
            id = "qwen3-06b-int4",
            name = "Qwen3 0.6B",
            family = "Qwen",
            parameters = "0.6B",
            quantisation = "INT4 dynamic · 2048 ctx",
            contextTokens = 2048,
            sizeBytes = 343_490_560L,
            sha256 = "bf1aba9ce8d963124407353c6aa4cbf72eba78db21ae133de983eac672ce83e0",
            url = "https://huggingface.co/litert-community/Qwen3-0.6B/resolve/main/" +
                "Qwen3-0.6B_dynamic_wi4b32_afp32.litertlm",
            fileName = "Qwen3-0.6B_dynamic_wi4b32_afp32.litertlm",
            license = "Apache-2.0",
            description = "A newer 0.6B instruct model in LiteRT-LM format, with a larger " +
                "context. A good balance of size and answer quality.",
            recommendedRamGb = 3,
        ),
        LocalModelSpec(
            id = "qwen25-05b-instruct-q8",
            name = "Qwen2.5 0.5B Instruct",
            family = "Qwen",
            parameters = "0.5B",
            quantisation = "Q8 · 1280 ctx",
            contextTokens = 1280,
            sizeBytes = 546_660_344L,
            sha256 = "e608953f169aeb1bd7b9155fec2559825e08453fc209b84eda3a781ed0452fd2",
            url = "https://huggingface.co/litert-community/Qwen2.5-0.5B-Instruct/resolve/main/" +
                "Qwen2.5-0.5B-Instruct_multi-prefill-seq_q8_ekv1280.task",
            fileName = "Qwen2.5-0.5B-Instruct_multi-prefill-seq_q8_ekv1280.task",
            license = "Apache-2.0",
            description = "The long-standing small instruct model in MediaPipe format. " +
                "Very reliable on a 4 GB phone and quick to answer.",
            recommendedRamGb = 3,
        ),
        LocalModelSpec(
            id = "qwen35-08b-int8",
            name = "Qwen3.5 0.8B",
            family = "Qwen",
            parameters = "0.8B",
            quantisation = "INT8 dynamic · 2048 ctx",
            contextTokens = 2048,
            sizeBytes = 790_659_072L,
            sha256 = "63f10ec01fcc6b8fbe36612658593ae99c2b369cada6558f6e18b28ca01824c4",
            url = "https://huggingface.co/litert-community/Qwen3.5-0.8B/resolve/main/" +
                "Qwen3.5-0.8B_dynamic_wi8_afp32.litertlm",
            fileName = "Qwen3.5-0.8B_dynamic_wi8_afp32.litertlm",
            license = "Apache-2.0",
            description = "The strongest model that still fits a 4 GB phone: a current " +
                "0.8B instruct model with better reasoning than the 0.5B class.",
            recommendedRamGb = 4,
        ),
        LocalModelSpec(
            id = "qwen25-15b-instruct-q8",
            name = "Qwen2.5 1.5B Instruct",
            family = "Qwen",
            parameters = "1.5B",
            quantisation = "Q8 · 1280 ctx",
            contextTokens = 1280,
            sizeBytes = 1_597_913_616L,
            sha256 = "8d867a7c93a6acf2892f08e0174e2f6f351ad256b7e3cfb6d6cd9c89794b42e0",
            url = "https://huggingface.co/litert-community/Qwen2.5-1.5B-Instruct/resolve/main/" +
                "Qwen2.5-1.5B-Instruct_multi-prefill-seq_q8_ekv1280.task",
            fileName = "Qwen2.5-1.5B-Instruct_multi-prefill-seq_q8_ekv1280.task",
            license = "Apache-2.0",
            description = "The strongest option here, for phones with 6 GB or more. " +
                "It needs about 1.6 GB of free storage and takes much longer to load.",
            recommendedRamGb = 6,
        ),
    )

    fun find(id: String, custom: List<LocalModelSpec> = emptyList()): LocalModelSpec? =
        (curated + custom).firstOrNull { it.id == id }

    fun isCurated(id: String): Boolean = curated.any { it.id == id }
}

data class LocalModelInstall(
    val modelId: String,
    val path: String,
    val sizeBytes: Long,
    val sha256: String,
    val installedAt: Long,
    val verifiedAt: Long,
    val lastUsed: Long = 0L,
) {
    fun toJson(): JSONObject = JSONObject()
        .put("modelId", modelId)
        .put("path", path)
        .put("sizeBytes", sizeBytes)
        .put("sha256", sha256)
        .put("installedAt", installedAt)
        .put("verifiedAt", verifiedAt)
        .put("lastUsed", lastUsed)

    companion object {
        fun fromJson(json: JSONObject): LocalModelInstall = LocalModelInstall(
            modelId = json.optString("modelId"),
            path = json.optString("path"),
            sizeBytes = json.optLong("sizeBytes", 0L),
            sha256 = json.optString("sha256"),
            installedAt = json.optLong("installedAt", 0L),
            verifiedAt = json.optLong("verifiedAt", 0L),
            lastUsed = json.optLong("lastUsed", 0L),
        )
    }
}

data class LocalModelDownload(
    val modelId: String,
    val receivedBytes: Long = 0L,
    val totalBytes: Long = 0L,
    val phase: Phase = Phase.DOWNLOADING,
    val error: String? = null,
) {
    enum class Phase { DOWNLOADING, VERIFYING, INSTALLED, FAILED }

    val fraction: Float
        get() = if (totalBytes <= 0L) 0f else (receivedBytes.toFloat() / totalBytes).coerceIn(0f, 1f)
}

class LocalModelStore(context: Context) {

    private val app = context.applicationContext
    private val prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    val directory: File get() = File(app.filesDir, "models").apply { mkdirs() }

    fun installed(): List<LocalModelInstall> = runCatching {
        val array = JSONArray(prefs.getString(KEY_INSTALLED, "[]") ?: "[]")
        buildList {
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: continue
                val install = LocalModelInstall.fromJson(item)
                if (install.modelId.isNotBlank() && File(install.path).isFile) add(install)
            }
        }
    }.getOrDefault(emptyList())

    fun install(modelId: String): LocalModelInstall? =
        installed().firstOrNull { it.modelId == modelId }

    fun saveInstall(install: LocalModelInstall): List<LocalModelInstall> {
        val next = installed().filterNot { it.modelId == install.modelId } + install
        writeInstalls(next)
        return next
    }

    fun removeInstall(modelId: String): List<LocalModelInstall> {
        val install = install(modelId)
        if (install != null) runCatching { File(install.path).delete() }
        val next = installed().filterNot { it.modelId == modelId }
        writeInstalls(next)
        if (activeId() == modelId) saveActiveId("")
        return next
    }

    fun customSpecs(): List<LocalModelSpec> = runCatching {
        val array = JSONArray(prefs.getString(KEY_CUSTOM, "[]") ?: "[]")
        buildList {
            for (index in 0 until array.length()) {
                array.optJSONObject(index)?.let { add(LocalModelSpec.fromJson(it)) }
            }
        }
    }.getOrDefault(emptyList())

    fun saveCustom(spec: LocalModelSpec): List<LocalModelSpec> {
        val next = customSpecs().filterNot { it.id == spec.id } + spec
        writeCustom(next)
        return next
    }

    fun removeCustom(id: String): List<LocalModelSpec> {
        val next = customSpecs().filterNot { it.id == id }
        writeCustom(next)
        return next
    }

    fun activeId(): String = prefs.getString(KEY_ACTIVE, "") ?: ""

    fun saveActiveId(id: String) {
        prefs.edit().putString(KEY_ACTIVE, id).apply()
    }

    fun targetFile(spec: LocalModelSpec): File {
        val extension = spec.fileName.substringAfterLast('.', "task")
            .lowercase(Locale.ROOT)
            .filter { it.isLetterOrDigit() }
            .take(12)
            .ifBlank { "task" }
        // Ids can come from a repository name, so keep the file name to a safe
        // character set instead of trusting the source.
        val safeId = spec.id.replace(Regex("[^A-Za-z0-9._-]"), "_").take(80).ifBlank { "model" }
        return File(directory, "$safeId.$extension")
    }

    /** Resume files are kept next to the final file so a retry continues. */
    fun partialFile(spec: LocalModelSpec): File = File(targetFile(spec).path + ".part")

    fun touch(modelId: String) {
        val next = installed().map {
            if (it.modelId == modelId) it.copy(lastUsed = System.currentTimeMillis()) else it
        }
        writeInstalls(next)
    }

    private fun writeInstalls(list: List<LocalModelInstall>) {
        val array = JSONArray()
        list.forEach { array.put(it.toJson()) }
        prefs.edit().putString(KEY_INSTALLED, array.toString()).apply()
    }

    private fun writeCustom(list: List<LocalModelSpec>) {
        val array = JSONArray()
        list.forEach { array.put(it.toJson()) }
        prefs.edit().putString(KEY_CUSTOM, array.toString()).apply()
    }

    companion object {
        private const val PREFS = "origin_local_models"
        private const val KEY_INSTALLED = "installed"
        private const val KEY_CUSTOM = "custom"
        private const val KEY_ACTIVE = "active_local"
    }
}

object ModelFiles {

    fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { stream ->
            val buffer = ByteArray(256 * 1024)
            while (true) {
                val read = stream.read(buffer)
                if (read <= 0) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    fun hex(digest: ByteArray): String = digest.joinToString("") { "%02x".format(it) }

    fun freeBytes(context: Context): Long = runCatching {
        android.os.StatFs(context.filesDir.path).availableBytes
    }.getOrDefault(0L)

    fun normaliseHash(value: String): String =
        value.trim().lowercase(Locale.ROOT).removePrefix("sha256:")
}

class LocalModelDownloader(
    context: Context,
    private val store: LocalModelStore = LocalModelStore(context),
) {
    private val app = context.applicationContext

    suspend fun download(
        spec: LocalModelSpec,
        onProgress: (LocalModelDownload) -> Unit = {},
    ): Result<LocalModelInstall> = withContext(Dispatchers.IO) {
        val target = store.targetFile(spec)
        val partial = store.partialFile(spec)
        val expected = ModelFiles.normaliseHash(spec.sha256)

        fun install(file: File, actual: String): LocalModelInstall {
            val install = LocalModelInstall(
                modelId = spec.id,
                path = file.absolutePath,
                sizeBytes = file.length(),
                sha256 = actual,
                installedAt = System.currentTimeMillis(),
                verifiedAt = System.currentTimeMillis(),
            )
            store.saveInstall(install)
            onProgress(
                LocalModelDownload(
                    spec.id,
                    install.sizeBytes,
                    install.sizeBytes,
                    LocalModelDownload.Phase.INSTALLED,
                ),
            )
            return install
        }

        if (target.isFile && target.length() > 0L) {
            val existing = store.install(spec.id)
            if (existing != null) {
                onProgress(LocalModelDownload(spec.id, target.length(), target.length(), LocalModelDownload.Phase.INSTALLED))
                return@withContext Result.success(existing)
            }
            // A complete target without install metadata is cheap to re-check;
            // if it matches, promote it instead of downloading it again.
            if (expected.isNotBlank() && ModelFiles.sha256(target) == expected) {
                return@withContext Result.success(install(target, expected))
            }
            target.delete()
        }

        // An interrupted run may have finished writing but not promoted the
        // file. Verify the complete-looking partial before asking for more bytes.
        if (partial.isFile && spec.sizeBytes > 0L && partial.length() == spec.sizeBytes) {
            onProgress(
                LocalModelDownload(
                    spec.id,
                    partial.length(),
                    spec.sizeBytes,
                    LocalModelDownload.Phase.VERIFYING,
                ),
            )
            if (expected.isNotBlank() && ModelFiles.sha256(partial) == expected) {
                if (target.exists()) target.delete()
                if (!partial.renameTo(target)) {
                    partial.copyTo(target, overwrite = true)
                    partial.delete()
                }
                return@withContext Result.success(install(target, expected))
            }
            partial.delete()
        }

        val free = ModelFiles.freeBytes(app)
        if (spec.sizeBytes > 0L && free < spec.minimumFreeBytes) {
            val message = "Not enough free storage: ${formatBytes(free)} available, " +
                "${formatBytes(spec.minimumFreeBytes)} needed including working space."
            onProgress(LocalModelDownload(spec.id, 0, spec.sizeBytes, LocalModelDownload.Phase.FAILED, message))
            return@withContext Result.failure(IllegalStateException(message))
        }

        target.parentFile?.mkdirs()
        var connection: HttpURLConnection? = null
        try {
            var already = if (partial.isFile) partial.length() else 0L
            if (spec.sizeBytes > 0L && already >= spec.sizeBytes) {
                // A complete-looking partial is cheap to re-check and then promote.
                already = partial.length()
            }
            connection = (URL(spec.url).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 20_000
                readTimeout = 60_000
                instanceFollowRedirects = true
                setRequestProperty("Accept", "*/*")
                setRequestProperty(
                    "User-Agent",
                    "OriginAgent/${AppwriteConfig.APP_VERSION} (+https://github.com/SirCollins-Agency/OriginAgent)",
                )
                if (already > 0L) setRequestProperty("Range", "bytes=$already-")
            }
            val code = connection.responseCode
            if (code !in 200..299) {
                val message = "The model source answered HTTP $code. Nothing was installed."
                onProgress(LocalModelDownload(spec.id, already, spec.sizeBytes, LocalModelDownload.Phase.FAILED, message))
                return@withContext Result.failure(IllegalStateException(message))
            }

            val append = code == 206 && already > 0L
            if (!append) already = 0L
            val total = when {
                code == 206 -> already + (connection.getHeaderField("Content-Length")?.toLongOrNull() ?: 0L)
                spec.sizeBytes > 0L -> spec.sizeBytes
                else -> connection.getHeaderField("Content-Length")?.toLongOrNull() ?: 0L
            }

            val digest = MessageDigest.getInstance("SHA-256")
            if (append) {
                // Hash the bytes already on disk before appending the remainder.
                partial.inputStream().use { stream ->
                    val buffer = ByteArray(256 * 1024)
                    while (true) {
                        val read = stream.read(buffer)
                        if (read <= 0) break
                        digest.update(buffer, 0, read)
                    }
                }
            }

            var received = already
            val buffer = ByteArray(256 * 1024)
            var lastReport = 0L
            connection.inputStream.use { input ->
                java.io.FileOutputStream(partial, append).use { output ->
                    while (true) {
                        coroutineContext.ensureActive()
                        val read = input.read(buffer)
                        if (read < 0) break
                        output.write(buffer, 0, read)
                        digest.update(buffer, 0, read)
                        received += read
                        val now = System.currentTimeMillis()
                        if (now - lastReport > 400L) {
                            lastReport = now
                            onProgress(
                                LocalModelDownload(spec.id, received, total, LocalModelDownload.Phase.DOWNLOADING),
                            )
                        }
                    }
                    output.flush()
                }
            }

            onProgress(LocalModelDownload(spec.id, received, total, LocalModelDownload.Phase.VERIFYING))
            val actual = ModelFiles.hex(digest.digest())
            if (expected.isNotBlank() && actual != expected) {
                partial.delete()
                val message = "Checksum mismatch. The source file is not the verified model; " +
                    "nothing was installed."
                onProgress(LocalModelDownload(spec.id, 0, total, LocalModelDownload.Phase.FAILED, message))
                return@withContext Result.failure(IllegalStateException(message))
            }
            if (target.exists()) target.delete()
            if (!partial.renameTo(target)) {
                partial.copyTo(target, overwrite = true)
                partial.delete()
            }
            Result.success(install(target, actual))
        } catch (cancelled: kotlinx.coroutines.CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            val message = error.message?.takeIf { it.isNotBlank() }
                ?: "The download stopped before the model was complete."
            onProgress(
                LocalModelDownload(
                    spec.id,
                    runCatching { partial.length() }.getOrDefault(0L),
                    spec.sizeBytes,
                    LocalModelDownload.Phase.FAILED,
                    message,
                ),
            )
            Result.failure(error)
        } finally {
            runCatching { connection?.disconnect() }
        }
    }

    suspend fun verify(spec: LocalModelSpec): Result<LocalModelInstall> = withContext(Dispatchers.IO) {
        val install = store.install(spec.id)
            ?: return@withContext Result.failure(IllegalStateException("That model is not installed."))
        val file = File(install.path)
        if (!file.isFile) {
            store.removeInstall(spec.id)
            return@withContext Result.failure(IllegalStateException("The model file is missing. Download it again."))
        }
        val expected = ModelFiles.normaliseHash(spec.sha256)
        val actual = ModelFiles.sha256(file)
        if (expected.isNotBlank() && actual != expected) {
            file.delete()
            store.removeInstall(spec.id)
            return@withContext Result.failure(
                IllegalStateException("The file failed verification and was removed. Download it again."),
            )
        }
        val verified = install.copy(
            sizeBytes = file.length(),
            sha256 = actual,
            verifiedAt = System.currentTimeMillis(),
        )
        store.saveInstall(verified)
        Result.success(verified)
    }

    companion object {
        fun formatBytes(bytes: Long): String = when {
            bytes >= 1_000_000_000L -> String.format(Locale.US, "%.1f GB", bytes / 1_000_000_000.0)
            bytes >= 1_000_000L -> String.format(Locale.US, "%.0f MB", bytes / 1_000_000.0)
            bytes >= 1_000L -> String.format(Locale.US, "%.0f KB", bytes / 1_000.0)
            else -> "$bytes B"
        }
    }
}
