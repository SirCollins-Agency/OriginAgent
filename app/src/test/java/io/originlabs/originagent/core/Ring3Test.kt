package io.originlabs.originagent.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Ring3Test {

    private val device = DeviceIdentity(
        id = "11111111-2222-3333-4444-555555555555",
        name = "Pixel review device",
        appVersion = "0.4.0",
    )

    private val snapshot = OriginSnapshot(
        messages = listOf(
            ChatMessage("m1", MessageRole.USER, "remember the launch is Friday", 1_000L),
            ChatMessage("m2", MessageRole.ORIGIN, "Kept.", 1_100L),
        ),
        memories = listOf(Memory("mem1", "the launch is Friday", 1_000L)),
        spaces = listOf(Space("s1", "Work", "Launch work.", 900L)),
    )

    @Test
    fun `agent card carries the a2a contract`() {
        val card = AgentCard.local(device, "0.4.0", memoryCount = 1, spaceCount = 1)
        val json = card.toJson()

        assertEquals("origin-agent/a2a-card/1", json.getString("schema"))
        assertEquals(Ecosystem.A2A_PROTOCOL_VERSION, json.getString("protocolVersion"))
        assertEquals("JSONRPC", json.getString("preferredTransport"))
        assertEquals(4, json.getJSONArray("skills").length())
        assertTrue(json.getJSONObject("capabilities").has("streaming"))
        assertTrue(json.getString("description").contains("Pixel review device"))
    }

    @Test
    fun `envelope round trips as json rpc message send`() {
        val envelope = A2AEnvelope.message(
            text = "remember the launch is Friday",
            from = device.id,
            to = "peer-device",
            id = "req-1",
        )
        val wire = envelope.toWire()
        assertTrue(wire.contains("\"jsonrpc\":\"2.0\""))
        assertTrue(wire.contains("message/send"))

        val decoded = A2AEnvelope.decode(wire)
        assertNotNull(decoded)
        assertEquals("remember the launch is Friday", decoded!!.text)
        assertEquals(device.id, decoded.from)
        assertEquals("peer-device", decoded.to)
        assertEquals("req-1", decoded.id)
    }

    @Test
    fun `pairing tokens are six digits grouped and verifiable`() {
        val token = PairingTokens.newToken(now = 10_000L, ttlMillis = 60_000L)
        assertTrue(PairingTokens.isWellFormed(token.code))
        assertEquals(6, PairingTokens.normalize(token.code).length)
        assertEquals("123 456".length, token.code.length)
        assertEquals(' ', token.code[3])
        assertTrue(token.isActive(now = 20_000L))
        assertFalse(token.isActive(now = 80_000L))
        assertEquals(60, token.secondsLeft(now = 10_000L))
        assertTrue(PairingTokens.matches(token.code, PairingTokens.normalize(token.code)))
        assertFalse(PairingTokens.matches(token.code, "000000"))
        assertFalse(PairingTokens.isWellFormed("1234567"))
        assertFalse(PairingTokens.isWellFormed("12345"))
        assertEquals(6, token.fingerprint.length)
    }

    @Test
    fun `handoff package preserves the workspace`() {
        val token = PairingTokens.newToken(now = System.currentTimeMillis())
        val pkg = ContinuityPackage(device = device, card = AgentCard.local(device, "0.4.0", 1, 1), token = token, snapshot = snapshot)
        val restored = ContinuityPackage.parse(pkg.toPrettyJson())

        assertEquals(Ecosystem.HANDOFF_SCHEMA, restored.schema)
        assertEquals(device.id, restored.device.id)
        assertEquals(2, restored.snapshot.messages.size)
        assertEquals("the launch is Friday", restored.snapshot.memories.single().text)
        assertEquals("Work", restored.snapshot.spaces.single().name)
        assertEquals(token.code, restored.token?.code)
    }

    @Test
    fun `handoff rejects foreign documents`() {
        var failed = false
        runCatching { ContinuityPackage.parse("""{"schema":"something/else"}""") }
            .onFailure { failed = true }
        assertTrue(failed)
    }
}
