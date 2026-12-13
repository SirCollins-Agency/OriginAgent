package io.originlabs.originagent.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IntelligenceTest {

    private val memories = listOf(
        Memory("m1", "The launch is Friday and the brief is due on Thursday.", 1_000L),
        Memory("m2", "Groceries: coffee, oats and a lemon.", 2_000L),
        Memory("m3", "Launch checklist lives in the Projects folder.", 3_000L),
    )

    @Test
    fun `memory ranker surfaces a phrase match first`() {
        val ranked = MemoryRanker.rank(memories, "launch is friday")

        assertEquals("m1", ranked.first().memory.id)
        assertTrue(ranked.first().reason.contains("matches"))
        assertTrue(ranked.first().score > 6.0)
    }

    @Test
    fun `memory ranker explains term overlap and filters noise`() {
        val ranked = MemoryRanker.rank(memories, "launch checklist")
        val ids = ranked.map { it.memory.id }

        assertTrue("m3" in ids)
        assertTrue("m1" in ids)
        assertFalse("m2" in ids)
        assertTrue(ranked.all { it.reason.isNotBlank() })
    }

    @Test
    fun `memory ranker handles an empty workspace`() {
        assertTrue(MemoryRanker.rank(emptyList(), "anything").isEmpty())
        assertEquals("No local memory matched.", MemoryRanker.contextBlock(emptyList(), emptyList(), "q"))
    }

    @Test
    fun `context block keeps the space label`() {
        val spaces = listOf(Space("s1", "Work", "Launch work.", 0L))
        val scoped = listOf(memories.first().copy(spaceId = "s1"))
        val block = MemoryRanker.contextBlock(scoped, spaces, "launch")

        assertTrue(block.contains("Work"))
        assertTrue(block.contains("launch"))
    }

    @Test
    fun `qvac config round trips without losing intent`() {
        val config = QvacConfig(
            enabled = true,
            endpoint = "http://127.0.0.1:9090",
            model = "qvac-test",
            apiKey = "local-token",
        )
        assertEquals(config, QvacConfig.fromJson(config.toJson()))
        assertFalse(QvacConfig().enabled)
    }

    @Test
    fun `model catalogue is unique and names the local floor`() {
        val ids = ModelCatalog.models.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        assertTrue(ModelCatalog.models.any { it.runtime == ModelRuntime.QVAC })
        assertEquals(ModelState.READY, ModelCatalog.find("origin-local").state)
        assertEquals(ModelRuntime.QVAC, ModelCatalog.find("qvac-llama-3.2-1b").runtime)
    }

    @Test
    fun `router is explicit about every fallback`() {
        val local = IntelligenceRouter.route("origin-local", null, qvacEnabled = false)
        assertEquals(ModelRuntime.DETERMINISTIC, local.runtime)
        assertEquals("Origin local", local.label)

        val live = IntelligenceRouter.route(
            "llama3",
            QvacHealth(true, "3 models", 42L),
            true,
            endpoint = "http://127.0.0.1:11434/v1",
        )
        assertEquals(ModelRuntime.QVAC, live.runtime)
        assertEquals("Local model", live.label)

        val remote = IntelligenceRouter.route(
            "gpt-4o-mini",
            QvacHealth(true, "3 models", 42L),
            true,
            endpoint = "https://api.openai.com/v1",
        )
        assertEquals(ModelRuntime.QVAC, remote.runtime)
        assertEquals("Model endpoint", remote.label)

        val down = IntelligenceRouter.route(
            "llama3",
            QvacHealth(false, "offline"),
            true,
            endpoint = "http://127.0.0.1:11434/v1",
        )
        assertEquals(ModelRuntime.DETERMINISTIC, down.runtime)
        assertEquals("Endpoint requested", down.label)
        assertTrue(down.detail.contains("deterministic"))

        val unprobed = IntelligenceRouter.route("llama3", null, qvacEnabled = true)
        assertEquals("Endpoint requested", unprobed.label)
        assertTrue(unprobed.detail.contains("tried"))
    }

    @Test
    fun `personalisation profile counts what it can prove`() {
        val spaces = listOf(Space("s1", "Work", "Launch.", 0L))
        val messages = listOf(
            ChatMessage("c1", MessageRole.USER, "hello", 1L),
            ChatMessage("c2", MessageRole.ORIGIN, "hi", 2L),
            ChatMessage("c3", MessageRole.USER, "again", 3L),
        )
        val profile = PersonalizationEngine.profile(
            memories = memories + memories.first().copy(id = "m4", spaceId = "s1", at = 10_000L),
            spaces = spaces,
            messages = messages,
            now = 10_000L,
        )

        assertEquals(4, profile.memoryCount)
        assertEquals(1, profile.spaceCount)
        assertEquals(2, profile.messageCount)
        assertEquals("Work", profile.topSpace)
        assertTrue(profile.keptToday >= 1)
    }
}
