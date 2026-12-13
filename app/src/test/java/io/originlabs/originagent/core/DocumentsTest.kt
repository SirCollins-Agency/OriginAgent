package io.originlabs.originagent.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream

class DocumentsTest {

    @Test
    fun `markdown is recognised by mime and extension`() {
        assertEquals(DocumentFormat.MARKDOWN, DocumentText.detectFormat("text/markdown", "brief.md"))
        assertEquals(DocumentFormat.MARKDOWN, DocumentText.detectFormat(null, "NOTES.MARKDOWN"))
        assertEquals(DocumentFormat.MARKDOWN, DocumentText.detectFormat("text/plain", "readme.md"))
    }

    @Test
    fun `pdf and plain text are recognised`() {
        assertEquals(DocumentFormat.PDF, DocumentText.detectFormat("application/pdf", "report"))
        assertEquals(DocumentFormat.PDF, DocumentText.detectFormat(null, "report.PDF"))
        assertEquals(DocumentFormat.TEXT, DocumentText.detectFormat("text/plain", "notes.txt"))
        assertEquals(DocumentFormat.TEXT, DocumentText.detectFormat("application/json", "data.json"))
        assertEquals(DocumentFormat.TEXT, DocumentText.detectFormat(null, "lifelog.log"))
    }

    @Test
    fun `binary and unknown files are refused`() {
        assertNull(DocumentText.detectFormat("image/png", "photo.png"))
        assertNull(DocumentText.detectFormat("application/zip", "archive.zip"))
        assertNull(DocumentText.detectFormat(null, null))
    }

    @Test
    fun `markdown title prefers the first heading`() {
        val text = "# Launch brief\n\nThe promise, proof and timeline."
        assertEquals("Launch brief", DocumentText.titleFor("notes.md", text, DocumentFormat.MARKDOWN))
    }

    @Test
    fun `title falls back to a readable filename`() {
        assertEquals(
            "Q3 research notes",
            DocumentText.titleFor("Q3_research_notes.md", "No heading here.", DocumentFormat.MARKDOWN),
        )
        assertEquals(
            "Board pack",
            DocumentText.titleFor("Board pack.pdf", "Page one", DocumentFormat.PDF),
        )
        assertEquals(
            "Imported document",
            DocumentText.titleFor(null, "Loose text", DocumentFormat.TEXT),
        )
    }

    @Test
    fun `normalise keeps structure and drops invisible noise`() {
        val raw = "First\u00A0line\r\n\r\n\r\n\r\nSecond\u000Cpage\r\n   "
        assertEquals("First line\n\nSecond\npage", DocumentText.normalize(raw))
    }

    @Test
    fun `a long document is capped with an honest marker`() {
        val (text, truncated) = DocumentText.cap("a".repeat(120) + "\n" + "b".repeat(120), limit = 150)

        assertTrue(truncated)
        assertTrue(text.startsWith("a"))
        assertTrue(text.contains("Text truncated at 150 characters"))
    }

    @Test
    fun `short documents are kept whole`() {
        val (text, truncated) = DocumentText.cap("Short note", limit = 150)

        assertFalse(truncated)
        assertEquals("Short note", text)
    }

    @Test
    fun `stream reading stops at the limit`() {
        val bytes = "x".repeat(500).toByteArray()
        val (text, truncated) = DocumentText.readLimited(ByteArrayInputStream(bytes), limit = 100)

        assertTrue(truncated)
        assertEquals(100, text.length)
    }

    @Test
    fun `import metadata survives the library snapshot`() {
        val item = LibraryItem.new(
            title = "Launch brief",
            body = "Read on device.",
            kind = LibraryKind.DOCUMENT,
            source = "launch-brief.pdf",
        ).copy(format = DocumentFormat.PDF.name, pages = 12, truncated = true)

        val restored = LibraryItem.fromJson(item.toJson())

        assertEquals("PDF", restored.format)
        assertEquals(12, restored.pages)
        assertTrue(restored.truncated)
        assertEquals("launch-brief.pdf", restored.source)
    }
}
