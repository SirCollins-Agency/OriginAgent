package io.originlabs.originagent.core

import org.junit.Assert.assertTrue
import org.junit.Test

class OriginEngineTest {

    @Test
    fun helpDescribesLocalCapabilities() {
        val reply = OriginEngine.respond("help", emptyList(), emptyList())
        assertTrue(reply.contains("What works in this build"))
        assertTrue(reply.contains("remember"))
        assertTrue(reply.contains("Spaces"))
        assertTrue(reply.contains("Library"))
    }

    @Test
    fun countsMemoriesLocally() {
        val memories = listOf(
            Memory("1", "first", 0L),
            Memory("2", "second", 0L),
        )
        val reply = OriginEngine.respond("how many memories", memories, emptyList())
        assertTrue(reply.contains("2 memories"))
    }

    @Test
    fun listsSpaceNames() {
        val spaces = listOf(
            Space("1", "Personal", "", 0L),
            Space("2", "Learning", "", 0L),
        )
        val reply = OriginEngine.respond("my spaces", emptyList(), spaces)
        assertTrue(reply.contains("Personal"))
        assertTrue(reply.contains("Learning"))
    }

    @Test
    fun blankInputStaysGentle() {
        val reply = OriginEngine.respond("   ", emptyList(), emptyList())
        assertTrue(reply.contains("here"))
    }

    @Test
    fun ringStatusIsStructured() {
        val reply = OriginEngine.respond("ring", emptyList(), emptyList())
        assertTrue(reply.contains("Ring status"))
        assertTrue(reply.contains("• Ring 0"))
        assertTrue(reply.contains("• Ring 3"))
    }

    @Test
    fun welcomeIsHonestAboutLocality() {
        val reply = OriginEngine.welcome()
        assertTrue(reply.contains("local-first"))
        assertTrue(reply.contains("Guest Mode"))
    }
}
