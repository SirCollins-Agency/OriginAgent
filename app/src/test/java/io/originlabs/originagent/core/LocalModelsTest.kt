package io.originlabs.originagent.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalModelsTest {

    @Test
    fun `curated catalogue is internally consistent`() {
        val ids = LocalModelCatalogue.curated.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        LocalModelCatalogue.curated.forEach { spec ->
            assertTrue(spec.sizeBytes > 0L)
            assertTrue(spec.sha256.length == 64)
            assertTrue(spec.url.startsWith("https://"))
            assertTrue(
                spec.fileName.endsWith(".task") || spec.fileName.endsWith(".litertlm"),
            )
            assertTrue(spec.minimumFreeBytes > spec.sizeBytes)
        }
    }

    @Test
    fun `size label stays human`() {
        assertEquals("343 MB", LocalModelCatalogue.curated.first { it.parameters == "0.6B" }.sizeLabel)
        assertTrue(
            LocalModelCatalogue.curated.first { it.parameters == "1.5B" }.sizeLabel.endsWith("GB"),
        )
    }

    @Test
    fun `local prompt keeps the request and the profile`() {
        val prompt = LocalPrompt.build(
            profile = "Address them as Ada.",
            context = "• the launch is Friday",
            recent = listOf("user" to "when is the launch?"),
            request = "What did I say about Friday?",
        )
        assertTrue(prompt.contains("Origin Agent"))
        assertTrue(prompt.contains("Address them as Ada."))
        assertTrue(prompt.contains("the launch is Friday"))
        assertTrue(prompt.contains("What did I say about Friday?"))
        assertTrue(prompt.trimEnd().endsWith("Origin:"))
    }

    @Test
    fun `local prompt trims to the character budget`() {
        val prompt = LocalPrompt.build(
            profile = "x".repeat(2000),
            context = "y".repeat(8000),
            recent = emptyList(),
            request = "Still here?",
            maxChars = 1200,
        )
        assertTrue(prompt.length <= 1206)
        assertTrue(prompt.contains("Still here?"))
    }

    @Test
    fun `personal profile is empty by default and explicit when stated`() {
        assertTrue(PersonalProfile().isEmpty)
        assertTrue(PersonalProfile().systemBlock().isBlank())

        val profile = PersonalProfile(
            displayName = "Ada",
            pronouns = "she/her",
            tone = ResponseTone.DIRECT,
            length = ResponseLength.BRIEF,
            about = "Builds local-first software.",
            boundaries = "Do not flatter me.",
        )
        val block = profile.systemBlock()
        assertFalse(profile.isEmpty)
        assertTrue(block.contains("Ada"))
        assertTrue(block.contains("she/her"))
        assertTrue(block.contains("Lead with the answer."))
        assertTrue(block.contains("few sentences"))
        assertTrue(block.contains("Do not flatter me."))
    }

    @Test
    fun `pairing cipher round trips and rejects the wrong code`() {
        val code = PairingCipher.newCode()
        assertTrue(PairingCipher.isWellFormed(code))
        assertEquals(10, PairingCipher.normalize(code).length)
        assertTrue(PairingCipher.display(code).contains("-"))

        val plain = """{"schema":"origin-agent/1.0","memories":[]}"""
        val encrypted = PairingCipher.encrypt(plain, code)
        assertNotEquals(plain, encrypted)
        assertEquals(plain, PairingCipher.decrypt(encrypted, code))

        val other = PairingCipher.newCode()
        runCatching { PairingCipher.decrypt(encrypted, other) }
            .onSuccess { error("A different code must not decrypt the payload") }
    }

    @Test
    fun `pairing hash is stable and does not contain the code`() {
        val code = "ABCDEFGHJK"
        assertEquals(PairingCipher.hash(code), PairingCipher.hash(code.lowercase()))
        assertFalse(PairingCipher.hash(code).contains(code))
        assertTrue(PairingCipher.hash(code).length >= 16)
    }

    @Test
    fun `automation run composes a real brief`() {
        val automation = Automation(
            id = "auto-1",
            name = "Morning brief",
            prompt = "Summarise what matters today.",
            cadence = Cadence.DAILY,
            runs = 2,
        )
        val run = AutomationRunner.compose(
            automation = automation,
            memories = listOf(Memory("m1", "the launch is Friday", 1000L)),
            spaces = listOf(Space("s1", "Work", "Work context", 900L)),
            items = emptyList(),
            automations = listOf(automation),
            now = 10_000L,
        )
        assertTrue(run.title.startsWith("Morning brief ·"))
        assertTrue(run.body.contains("Run · 3"))
        assertTrue(run.body.contains("Summarise what matters today."))
        assertTrue(run.body.contains("the launch is Friday"))
        assertEquals("auto-1", run.automationId)
        assertEquals(10_000L, run.at)
    }
}
