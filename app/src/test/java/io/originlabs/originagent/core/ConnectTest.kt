package io.originlabs.originagent.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ConnectTest {

    private val device = DeviceIdentity(
        id = "11111111-2222-3333-4444-555555555555",
        name = "Review device",
        appVersion = "0.5.0",
    )

    private val card = AgentCard.local(device, "0.5.0", memoryCount = 2, spaceCount = 1)
    private val envelope = A2AEnvelope.message(
        text = "remember the launch is Friday",
        from = device.id,
        to = "peer-device",
    )

    @Test
    fun `mcp server round trips`() {
        val server = McpServer.new(
            name = "Local tools",
            endpoint = "http://127.0.0.1:3000/mcp/",
            protocol = "MCP",
            authHeader = "Bearer local",
        )
        val restored = McpServer.fromJson(server.toJson())

        assertEquals(server.id, restored.id)
        assertEquals("http://127.0.0.1:3000/mcp", restored.endpoint)
        assertEquals("Bearer local", restored.authHeader)
        assertTrue(restored.enabled)
        assertEquals("Unprobed", restored.status)
    }

    @Test
    fun `directory entries keep skills and self flag`() {
        val entry = DirectoryEntry(
            id = "self",
            name = "Origin Agent",
            url = Ecosystem.LOCAL_ENDPOINT,
            transport = "JSONRPC",
            skills = listOf("conversation", "memory.capture"),
            addedAt = 1L,
            isSelf = true,
        )
        val restored = DirectoryEntry.fromJson(entry.toJson())

        assertEquals(listOf("conversation", "memory.capture"), restored.skills)
        assertTrue(restored.isSelf)
        assertEquals(Ecosystem.LOCAL_ENDPOINT, restored.url)
    }

    @Test
    fun `conformance passes a local honest card`() {
        val checks = Conformance.evaluate(card, envelope)

        assertTrue(checks.all { it.passed })
        assertEquals(100, Conformance.score(checks))
        assertEquals(11, checks.size)
    }

    @Test
    fun `conformance catches a dishonest remote endpoint`() {
        val checks = Conformance.evaluate(card.copy(url = "https://example.com/agent"), envelope)
        val endpoint = checks.first { it.id == "endpoint.honest" }

        assertFalse(endpoint.passed)
        assertTrue(Conformance.score(checks) < 100)
    }

    @Test
    fun `relay profile is quiet by default`() {
        val profile = RelayProfile()

        assertFalse(profile.enabled)
        assertEquals("Unprobed", profile.lastStatus)
        assertEquals(profile, RelayProfile.fromJson(profile.toJson()))
    }

    @Test
    fun `protocol sdk exposes the distributable contract`() {
        assertEquals(Ecosystem.CARD_SCHEMA, ProtocolSdk.CARD_SCHEMA)
        assertEquals("message/send", ProtocolSdk.METHOD)
        assertEquals("text/plain", ProtocolSdk.PART)
        assertTrue(ProtocolSdk.languages.contains("Kotlin"))
    }
}
