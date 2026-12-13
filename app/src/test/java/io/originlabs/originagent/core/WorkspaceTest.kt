package io.originlabs.originagent.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkspaceTest {

    @Test
    fun `folder round trips through json`() {
        val folder = Folder.new("Projects", accent = 2)
        val restored = Folder.fromJson(folder.toJson())

        assertEquals(folder.id, restored.id)
        assertEquals("Projects", restored.name)
        assertEquals(2, restored.accent)
    }

    @Test
    fun `library item keeps its kind space and folder`() {
        val item = LibraryItem.new(
            title = "Launch brief",
            body = "Promise, proof, timeline.",
            kind = LibraryKind.BRIEF,
            spaceId = "s1",
            folderId = "f1",
        )
        val restored = LibraryItem.fromJson(item.toJson())

        assertEquals(item.id, restored.id)
        assertEquals("Launch brief", restored.title)
        assertEquals(LibraryKind.BRIEF, restored.kind)
        assertEquals("s1", restored.spaceId)
        assertEquals("f1", restored.folderId)
        assertEquals("Origin", restored.source)
    }

    @Test
    fun `snapshot carries every workspace dimension`() {
        val original = OriginSnapshot(
            messages = listOf(
                ChatMessage("m1", MessageRole.USER, "remember the launch is Friday", 1L, source = "Origin local"),
            ),
            memories = listOf(Memory("mem1", "the launch is Friday", 1L)),
            spaces = listOf(Space("s1", "Work", "Launch work.", 1L)),
            folders = listOf(Folder("f1", "Projects", 1L, 0)),
            items = listOf(LibraryItem("i1", "Brief", "Body", LibraryKind.BRIEF, 1L)),
            automations = listOf(Automation.new("Morning brief", "Summarise.", Cadence.DAILY)),
            plans = listOf(Planner.plan("Ship the beta", emptyList(), emptyList())),
            directory = listOf(
                DirectoryEntry(
                    id = "peer-1",
                    name = "Research peer",
                    url = "https://peer.example/a2a",
                    transport = "A2A HTTP",
                    skills = listOf("recall", "brief"),
                    addedAt = 2L,
                ),
            ),
        )

        val decoded = SnapshotCodec.decode(SnapshotCodec.encode(original))

        assertEquals("origin-agent/1.0", SnapshotCodec.SCHEMA)
        assertEquals("Origin local", decoded.messages.single().source)
        assertEquals("the launch is Friday", decoded.memories.single().text)
        assertEquals("Work", decoded.spaces.single().name)
        assertEquals("Projects", decoded.folders.single().name)
        assertEquals("Brief", decoded.items.single().title)
        assertEquals("Morning brief", decoded.automations.single().name)
        assertEquals("Ship the beta", decoded.plans.single().goal)
        assertEquals("Research peer", decoded.directory.single().name)
        assertEquals(listOf("recall", "brief"), decoded.directory.single().skills)
    }

    @Test
    fun `older snapshots decode leniently`() {
        val decoded = SnapshotCodec.parse(
            """{"messages":[],"memories":[],"spaces":[]}""",
        )

        assertTrue(decoded.folders.isEmpty())
        assertTrue(decoded.items.isEmpty())
        assertTrue(decoded.automations.isEmpty())
        assertTrue(decoded.plans.isEmpty())
        assertTrue(decoded.directory.isEmpty())
    }

    @Test
    fun `foreign documents are rejected`() {
        var failed = false
        runCatching { SnapshotCodec.parse("""{"hello":"world"}""") }
            .onFailure { failed = true }
        assertTrue(failed)
    }

    @Test
    fun `workspace codec ignores null arrays`() {
        assertEquals(0, WorkspaceCodec.parseFolders(null).size)
        assertEquals(0, WorkspaceCodec.parseItems(null).size)
    }
}
