package io.originlabs.originagent.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ModelDiscoveryTest {

    @Test
    fun `normalize accepts bare hosts and full urls`() {
        assertEquals("http://127.0.0.1:8080/v1", ModelEndpoints.normalize("127.0.0.1:8080/v1"))
        assertEquals(
            "https://api.example.com/v1",
            ModelEndpoints.normalize("https://api.example.com/v1/"),
        )
        assertEquals(
            "https://example.com/mcp",
            ModelEndpoints.normalize("example.com/mcp", defaultScheme = "https"),
        )
        assertNull(ModelEndpoints.normalize("   "))
        assertNull(ModelEndpoints.normalize("http://"))
    }

    @Test
    fun `local detection covers loopback and private ranges`() {
        assertTrue(ModelEndpoints.isLocal("http://127.0.0.1:11434/v1"))
        assertTrue(ModelEndpoints.isLocal("http://localhost:8080/v1"))
        assertTrue(ModelEndpoints.isLocal("http://10.0.2.2:8080/v1"))
        assertTrue(ModelEndpoints.isLocal("http://192.168.1.20:8080/v1"))
        assertTrue(ModelEndpoints.isLocal("http://172.16.0.9:8080/v1"))
        assertTrue(ModelEndpoints.isLocal("http://box.local:8080/v1"))
        assertFalse(ModelEndpoints.isLocal("https://api.openai.com/v1"))
        assertFalse(ModelEndpoints.isLocal("http://172.32.0.9:8080/v1"))
    }

    @Test
    fun `presets map back to their endpoint`() {
        val qvac = ModelEndpoints.presetFor("http://127.0.0.1:8080/v1/")
        assertEquals("qvac", qvac?.id)
        assertEquals(10, ModelEndpoints.presets.size)
        assertTrue(ModelEndpoints.presets.any { it.local })
        assertTrue(ModelEndpoints.presets.any { !it.local })
    }

    @Test
    fun `hugging face parser keeps real metadata and drops junk`() {
        val body = """
            [
              {
                "id": "unsloth/Qwen2.5-7B-Instruct-GGUF",
                "author": "unsloth",
                "downloads": 182345,
                "likes": 412,
                "lastModified": "2026-01-04T10:00:00.000Z",
                "pipeline_tag": "text-generation",
                "gated": false
              },
              { "id": "" },
              { "author": "nobody" }
            ]
        """.trimIndent()

        val models = HuggingFaceClient.parse(body)

        assertEquals(1, models.size)
        val model = models.first()
        assertEquals(ModelSource.HUGGING_FACE, model.source)
        assertEquals("unsloth/Qwen2.5-7B-Instruct-GGUF", model.id)
        assertEquals(182345L, model.downloads)
        assertEquals(412, model.likes)
        assertEquals("2026-01-04", model.updated)
        assertEquals("text-generation", model.pipeline)
        assertFalse(model.gated)
        assertEquals("https://huggingface.co/${model.id}", model.url)
    }

    @Test
    fun `gated models are marked and bad payloads stay empty`() {
        val gated = HuggingFaceClient.parse(
            """[{"id":"meta-llama/Llama-3.1-8B-GGUF","gated":"manual"}]""",
        )
        assertTrue(gated.single().gated)

        assertEquals(emptyList<DiscoveredModel>(), HuggingFaceClient.parse("not json"))
        assertEquals(emptyList<DiscoveredModel>(), HuggingFaceClient.parse("{}"))
    }

    @Test
    fun `discovered models survive a json round trip`() {
        val model = DiscoveredModel(
            id = "bartowski/gemma-2-2b-it-GGUF",
            source = ModelSource.ENDPOINT,
            author = "bartowski",
            downloads = 9_000L,
            likes = 11,
            updated = "2026-02-02",
            pipeline = "text-generation",
            gated = true,
            url = "https://huggingface.co/bartowski/gemma-2-2b-it-GGUF",
        )
        val restored = HuggingFaceClient.fromJsonArray(
            org.json.JSONArray().put(HuggingFaceClient.asJson(model)),
        ).single()

        assertEquals(model, restored)
    }
}
