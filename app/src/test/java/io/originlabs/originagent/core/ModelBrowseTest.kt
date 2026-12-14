package io.originlabs.originagent.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ModelBrowseTest {

    @Test
    fun `search results parse tags, gating and dates`() {
        val json = """
            [
              {
                "id": "google/Gemma-3-270m-it-litert-lm",
                "downloads": 12000,
                "likes": 40,
                "gated": false,
                "pipeline_tag": "text-generation",
                "lastModified": "2026-01-02T03:04:05.000Z"
              },
              {
                "id": "Qwen/Qwen2.5-0.5B-Instruct-GGUF",
                "downloads": 90000,
                "gated": "auto",
                "lastModified": "2025-10-10T00:00:00.000Z"
              }
            ]
        """.trimIndent()
        val models = ModelBrowser.parseModels(json)
        assertEquals(2, models.size)
        assertEquals("google/Gemma-3-270m-it-litert-lm", models[0].repo)
        assertEquals("google", models[0].owner)
        assertFalse(models[0].gated)
        assertEquals("2026-01-02", models[0].updated)
        assertTrue(models[1].gated)
        assertEquals("Qwen2.5 0.5B Instruct GGUF", models[1].name)
    }

    @Test
    fun `file list keeps portable formats and drops projectors and backends`() {
        val json = """
            [
              {"type":"file","path":"model_int4.litertlm","size":176816128,
               "lfs":{"oid":"edca94b195d5d2e88a6066d219df5168a619c92b63e81958e6efc4a03e335b21"}},
              {"type":"file","path":"model.task","size":546660344},
              {"type":"file","path":"llama-3.2-1b-q4_k_m.gguf","size":808000000,
               "lfs":{"oid":"aabbcc"}},
              {"type":"file","path":"mmproj-model-f16.gguf","size":700000000},
              {"type":"file","path":"model_q8_sm8850.litertlm","size":900000000},
              {"type":"file","path":"README.md","size":5000},
              {"type":"directory","path":"assets"},
              {"type":"file","path":"tiny.gguf","size":1024}
            ]
        """.trimIndent()
        val files = ModelBrowser.parseFiles("acme/Small-Models", json)
        assertEquals(3, files.size)
        assertEquals(
            listOf("model_int4.litertlm", "model.task", "llama-3.2-1b-q4_k_m.gguf"),
            files.map { it.path },
        )
        assertEquals(BrowseFormat.LITERT_LM, files[0].format)
        assertEquals(BrowseFormat.MEDIAPIPE, files[1].format)
        assertEquals(BrowseFormat.GGUF, files[2].format)
        assertEquals("LiteRT-LM", files[0].format.label)
        assertEquals("GGUF · QVAC", files[2].format.label)
    }

    @Test
    fun `recommendation prefers the smallest quantised file that fits`() {
        val files = listOf(
            file("big-q8.gguf", 1_400_000_000L),
            file("small-q4_k_m.gguf", 400_000_000L),
            file("medium-q5_k_m.gguf", 700_000_000L),
            file("huge-f16.gguf", 3_000_000_000L),
        )
        val pick = ModelBrowser.recommend(files, freeBytes = 4_000_000_000L, ramGb = 4)
        assertNotNull(pick)
        assertEquals("small-q4_k_m.gguf", pick?.path)
    }

    @Test
    fun `recommendation is null when nothing fits the free space`() {
        val files = listOf(file("model.gguf", 900_000_000L))
        assertNull(ModelBrowser.recommend(files, freeBytes = 500_000_000L, ramGb = 4))
    }

    @Test
    fun `a GGUF file becomes a QVAC install with a stable id`() {
        val file = BrowseFile(
            repo = "Qwen/Qwen2.5-0.5B-Instruct-GGUF",
            path = "qwen2.5-0.5b-instruct-q4_k_m.gguf",
            sizeBytes = 400_000_000L,
            sha256 = "abcdef0123456789abcdef0123456789abcdef0123456789abcdef0123456789",
            format = BrowseFormat.GGUF,
        )
        val spec = file.toSpec()
        assertEquals("hf-abcdef0123456789abcd", spec.id)
        assertEquals(LocalModelRuntime.QVAC, spec.runtime)
        assertEquals("GGUF · QVAC", spec.formatLabel)
        assertTrue(spec.fileName.endsWith(".gguf"))
        assertEquals(
            400_000_000L + 40_000_000L + 64L * 1024L * 1024L,
            spec.minimumFreeBytes,
        )
    }

    @Test
    fun `a litert file becomes a LiteRT install`() {
        val file = BrowseFile(
            repo = "acme/Tiny-LiteRT",
            path = "tiny_int4.litertlm",
            sizeBytes = 200_000_000L,
            sha256 = "",
            format = BrowseFormat.LITERT_LM,
        )
        val spec = file.toSpec()
        assertEquals(LocalModelRuntime.LITERT, spec.runtime)
        assertEquals("LiteRT-LM", spec.formatLabel)
        assertTrue(spec.id.startsWith("hf-acme-tiny-litert-"))
        assertEquals("Tiny", spec.name)
    }

    @Test
    fun `QVAC is offered on Android 9 arm64 and refused elsewhere`() {
        assertNull(
            QvacRuntime.unsupportedReason(sdkInt = 29, abis = listOf("arm64-v8a")),
        )
        assertTrue(QvacRuntime.isSupported(sdkInt = 34, abis = listOf("arm64-v8a", "armeabi-v7a")))
        assertNotNull(
            QvacRuntime.unsupportedReason(sdkInt = 28, abis = listOf("arm64-v8a")),
        )
        assertNotNull(
            QvacRuntime.unsupportedReason(sdkInt = 30, abis = listOf("armeabi-v7a")),
        )
        assertFalse(QvacRuntime.isSupported(sdkInt = 30, abis = listOf("x86_64")))
    }

    private fun file(path: String, size: Long): BrowseFile = BrowseFile(
        repo = "acme/Small-Models",
        path = path,
        sizeBytes = size,
        sha256 = path.hashCode().toString(),
        format = BrowseFormat.GGUF,
    )
}
