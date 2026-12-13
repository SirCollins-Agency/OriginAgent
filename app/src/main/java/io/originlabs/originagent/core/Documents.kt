package io.originlabs.originagent.core

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import java.io.File
import java.io.InputStream
import java.util.Locale

/**
 * Ring 1 document intake: Markdown, plain text and PDF.
 *
 * A person can bring the material they already have into a Space or the
 * Library. Text is extracted on the device and stored as a normal
 * [LibraryItem], so the same item is searchable, portable in a snapshot and
 * usable as agent context without a cloud round-trip. The original file is
 * never uploaded and is not copied into the app; only the extracted text and
 * its provenance are kept.
 */

enum class DocumentFormat(val label: String) {
    MARKDOWN("Markdown"),
    TEXT("Text"),
    PDF("PDF"),
}

sealed interface DocumentImport {
    data class Success(
        val item: LibraryItem,
        val format: DocumentFormat,
        val pages: Int = 0,
        val truncated: Boolean = false,
    ) : DocumentImport

    data class Failure(val reason: String) : DocumentImport
}

/**
 * Pure text rules, kept free of Android APIs so they can be unit-tested.
 */
object DocumentText {

    /** Upper bound for stored text. A snapshot stays portable and quick to load. */
    const val MAX_CHARS = 120_000

    /** Upper bound for a PDF read. Long reports are sampled, not swallowed whole. */
    const val MAX_PDF_PAGES = 200

    /** Refuse files that would be slow to read on the 4 GB reference device. */
    const val MAX_BYTES = 40L * 1024 * 1024

    private val markdownExtensions = setOf("md", "markdown", "mdown", "mkd", "mdtxt")
    private val textExtensions = setOf(
        "txt", "text", "log", "csv", "tsv", "json", "yaml", "yml",
        "xml", "ini", "conf", "org", "rst",
    )
    private val textMimes = setOf(
        "application/json",
        "application/xml",
        "application/x-yaml",
        "application/yaml",
    )

    fun extensionOf(fileName: String?): String =
        fileName?.substringAfterLast('/')
            ?.substringAfterLast('.', "")
            ?.lowercase(Locale.ROOT)
            .orEmpty()

    /**
     * Decide whether a file is one Origin can read. Returns null when the type
     * is outside the supported set so the caller can explain the limit instead
     * of importing a binary as gibberish.
     */
    fun detectFormat(mime: String?, fileName: String?): DocumentFormat? {
        val type = mime?.lowercase(Locale.ROOT)?.substringBefore(';')?.trim().orEmpty()
        val extension = extensionOf(fileName)
        return when {
            type == "application/pdf" || extension == "pdf" -> DocumentFormat.PDF
            type.contains("markdown") || extension in markdownExtensions -> DocumentFormat.MARKDOWN
            type.startsWith("text/") || type in textMimes || extension in textExtensions ->
                DocumentFormat.TEXT
            else -> null
        }
    }

    /**
     * Prefer the document's own first heading for Markdown, then the filename.
     * The filename fallback makes a PDF or text file recognisable even when its
     * first line is boilerplate.
     */
    fun titleFor(fileName: String?, text: String, format: DocumentFormat): String {
        if (format == DocumentFormat.MARKDOWN) {
            Regex("^#{1,4}\\s+(.+)$", RegexOption.MULTILINE)
                .find(text)
                ?.groupValues
                ?.get(1)
                ?.trim()
                ?.take(120)
                ?.takeIf { it.isNotBlank() }
                ?.let { return it }
        }
        val base = fileName
            ?.substringAfterLast('/')
            ?.substringBeforeLast('.')
            ?.trim()
            .orEmpty()
        return base
            .replace('_', ' ')
            .replace(Regex("\\s+"), " ")
            .trim()
            .ifBlank { "Imported document" }
            .take(120)
    }

    /** Normalise line endings and invisible characters without flattening structure. */
    fun normalize(raw: String): String = raw
        .removePrefix("\uFEFF")
        .replace("\r\n", "\n")
        .replace('\r', '\n')
        .replace('\u0000', ' ')
        .replace('\u00A0', ' ')
        .replace('\u000C', '\n')
        .lineSequence()
        .joinToString("\n") { it.trimEnd() }
        .replace(Regex("\n{3,}"), "\n\n")
        .trim()

    /** Trim at a character boundary and say so, rather than silently losing text. */
    fun cap(text: String, limit: Int = MAX_CHARS): Pair<String, Boolean> {
        if (text.length <= limit) return text to false
        val cut = text.take(limit).substringBeforeLast('\n').ifBlank { text.take(limit) }
        return "$cut\n\n[Text truncated at $limit characters. The original file is unchanged.]" to true
    }

    /** Read at most [MAX_CHARS] characters from a text stream. */
    fun readLimited(input: InputStream, limit: Int = MAX_CHARS): Pair<String, Boolean> {
        val builder = StringBuilder()
        val buffer = CharArray(8_192)
        input.bufferedReader(Charsets.UTF_8).use { reader ->
            while (true) {
                val read = reader.read(buffer)
                if (read < 0) break
                if (builder.length + read > limit) {
                    builder.append(buffer, 0, limit - builder.length)
                    return DocumentText.normalize(builder.toString()) to true
                }
                builder.append(buffer, 0, read)
            }
        }
        return DocumentText.normalize(builder.toString()) to false
    }
}

/**
 * Android-side reader. The caller must run [read] off the main thread.
 */
class DocumentReader(private val context: Context) {

    private val resolver = context.contentResolver

    fun read(uri: Uri): DocumentImport {
        val meta = queryMeta(uri)
        val mime = runCatching { resolver.getType(uri) }.getOrNull()
        val format = DocumentText.detectFormat(mime, meta.name)
            ?: return DocumentImport.Failure(
                "Origin reads Markdown, plain-text and PDF files. That file is not one of them.",
            )
        if (meta.bytes != null && meta.bytes > DocumentText.MAX_BYTES) {
            return DocumentImport.Failure(
                "That file is larger than ${DocumentText.MAX_BYTES / (1024 * 1024)} MB. " +
                    "Import a smaller copy so it stays quick on this device.",
            )
        }
        return when (format) {
            DocumentFormat.PDF -> readPdf(uri, meta.name)
            DocumentFormat.MARKDOWN, DocumentFormat.TEXT -> readText(uri, meta.name, format)
        }
    }

    private fun readText(uri: Uri, fileName: String?, format: DocumentFormat): DocumentImport {
        val text = runCatching {
            resolver.openInputStream(uri)?.use { DocumentText.readLimited(it) }
        }.getOrElse {
            return DocumentImport.Failure("Origin could not open that file.")
        } ?: return DocumentImport.Failure("Origin could not open that file.")

        val body = text.first
        if (body.isBlank()) return DocumentImport.Failure("That file is empty.")
        val title = DocumentText.titleFor(fileName, body, format)
        val item = LibraryItem.new(
            title = title,
            body = body,
            kind = LibraryKind.DOCUMENT,
            source = fileName ?: format.label,
        ).copy(format = format.name, truncated = text.second)
        return DocumentImport.Success(item, format, truncated = text.second)
    }

    private fun readPdf(uri: Uri, fileName: String?): DocumentImport {
        val cache = File.createTempFile("origin-import-", ".pdf", context.cacheDir)
        return try {
            resolver.openInputStream(uri)?.use { input ->
                cache.outputStream().use { output ->
                    val copied = input.copyTo(output)
                    if (copied > DocumentText.MAX_BYTES) {
                        return DocumentImport.Failure(
                            "That PDF is larger than " +
                                "${DocumentText.MAX_BYTES / (1024 * 1024)} MB. " +
                                "Import a smaller copy so it stays quick on this device.",
                        )
                    }
                }
            } ?: return DocumentImport.Failure("Origin could not open that PDF.")

            PDFBoxResourceLoader.init(context.applicationContext)
            PDDocument.load(cache).use { document ->
                val pages = document.numberOfPages
                if (pages <= 0) {
                    return DocumentImport.Failure("That PDF has no readable pages.")
                }
                val stripper = PDFTextStripper().apply {
                    startPage = 1
                    endPage = minOf(pages, DocumentText.MAX_PDF_PAGES)
                    sortByPosition = true
                }
                val extracted = DocumentText.normalize(stripper.getText(document))
                val capped = DocumentText.cap(extracted)
                val truncated = capped.second || pages > DocumentText.MAX_PDF_PAGES
                val title = DocumentText.titleFor(fileName, extracted, DocumentFormat.PDF)
                val body = if (capped.first.isBlank()) {
                    "This PDF has no selectable text. It may be a scan. Origin kept the " +
                        "file record, but it cannot read these pages yet."
                } else {
                    capped.first
                }
                val item = LibraryItem.new(
                    title = title,
                    body = body,
                    kind = LibraryKind.DOCUMENT,
                    source = fileName ?: "PDF",
                ).copy(format = DocumentFormat.PDF.name, pages = pages, truncated = truncated)
                DocumentImport.Success(
                    item = item,
                    format = DocumentFormat.PDF,
                    pages = pages,
                    truncated = truncated,
                )
            }
        } catch (error: OutOfMemoryError) {
            DocumentImport.Failure("That PDF is too large to read on this device. Try a smaller copy.")
        } catch (error: Exception) {
            val passwordProtected = error.message
                ?.contains("password", ignoreCase = true) == true
            DocumentImport.Failure(
                if (passwordProtected) {
                    "That PDF is password-protected. Remove the password, then import it again."
                } else {
                    "Origin could not read that PDF. It may be encrypted or damaged."
                },
            )
        } finally {
            cache.delete()
        }
    }

    private data class Meta(val name: String?, val bytes: Long?)

    private fun queryMeta(uri: Uri): Meta = runCatching {
        resolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
            null,
            null,
            null,
        )?.use { cursor ->
            if (!cursor.moveToFirst()) return@use Meta(null, null)
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
            Meta(
                name = if (nameIndex >= 0) cursor.getString(nameIndex) else null,
                bytes = if (sizeIndex >= 0 && !cursor.isNull(sizeIndex)) {
                    cursor.getLong(sizeIndex)
                } else {
                    null
                },
            )
        } ?: Meta(null, null)
    }.getOrDefault(Meta(null, null))
}
