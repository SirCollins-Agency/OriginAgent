package io.originlabs.originagent.core

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * Local-first persistence for the user-owned workspace.
 *
 * Everything the user creates in Guest Mode lives here on the device. This is
 * intentionally independent of Appwrite: membership mode may add cloud sync
 * later, but local data must never depend on it.
 *
 * The wire format itself lives in [SnapshotCodec] so backup and Ring 3 handoff
 * share exactly one definition of a workspace.
 */
class OriginStore(context: Context) {

    private val prefs = context.getSharedPreferences("origin_store", Context.MODE_PRIVATE)

    fun loadMessages(): List<ChatMessage> =
        prefs.getString(KEY_MESSAGES, null)?.let(::parseMessages) ?: emptyList()

    fun loadMemories(): List<Memory> =
        prefs.getString(KEY_MEMORIES, null)?.let(::parseMemories) ?: emptyList()

    fun loadSpaces(): List<Space> =
        prefs.getString(KEY_SPACES, null)?.let(::parseSpaces) ?: emptyList()

    fun saveMessages(messages: List<ChatMessage>) {
        prefs.edit().putString(KEY_MESSAGES, messagesToJson(messages).toString()).apply()
    }

    fun saveMemories(memories: List<Memory>) {
        prefs.edit().putString(KEY_MEMORIES, memoriesToJson(memories).toString()).apply()
    }

    fun saveSpaces(spaces: List<Space>) {
        prefs.edit().putString(KEY_SPACES, spacesToJson(spaces).toString()).apply()
    }

    fun exportJson(
        messages: List<ChatMessage>,
        memories: List<Memory>,
        spaces: List<Space>,
        folders: List<Folder> = emptyList(),
        items: List<LibraryItem> = emptyList(),
        plans: List<Plan> = emptyList(),
        directory: List<DirectoryEntry> = emptyList(),
    ): String = SnapshotCodec.pretty(
        OriginSnapshot(
            messages = messages,
            memories = memories,
            spaces = spaces,
            folders = folders,
            items = items,
            plans = plans,
            directory = directory,
        ),
    )

    fun importJson(raw: String): OriginSnapshot = SnapshotCodec.parse(raw)

    private fun messagesToJson(list: List<ChatMessage>) = JSONArray().apply {
        list.forEach { message ->
            put(
                JSONObject()
                    .put("id", message.id)
                    .put("role", message.role.name)
                    .put("text", message.text)
                    .put("at", message.at)
                    .put("source", message.source ?: JSONObject.NULL),
            )
        }
    }

    private fun memoriesToJson(list: List<Memory>) = JSONArray().apply {
        list.forEach { memory ->
            put(
                JSONObject()
                    .put("id", memory.id)
                    .put("text", memory.text)
                    .put("at", memory.at)
                    .put("spaceId", memory.spaceId ?: JSONObject.NULL),
            )
        }
    }

    private fun spacesToJson(list: List<Space>) = JSONArray().apply {
        list.forEach { space ->
            put(
                JSONObject()
                    .put("id", space.id)
                    .put("name", space.name)
                    .put("purpose", space.purpose)
                    .put("at", space.at),
            )
        }
    }

    private fun parseMessages(raw: String): List<ChatMessage> = runCatching {
        SnapshotCodec.decode(JSONObject().put("messages", JSONArray(raw))).messages
    }.getOrDefault(emptyList())

    private fun parseMemories(raw: String): List<Memory> = runCatching {
        SnapshotCodec.decode(JSONObject().put("memories", JSONArray(raw))).memories
    }.getOrDefault(emptyList())

    private fun parseSpaces(raw: String): List<Space> = runCatching {
        SnapshotCodec.decode(JSONObject().put("spaces", JSONArray(raw))).spaces
    }.getOrDefault(emptyList())

    companion object {
        private const val KEY_MESSAGES = "messages"
        private const val KEY_MEMORIES = "memories"
        private const val KEY_SPACES = "spaces"

        fun newId(): String = UUID.randomUUID().toString()
    }
}
