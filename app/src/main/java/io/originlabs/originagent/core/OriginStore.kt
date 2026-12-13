package io.originlabs.originagent.core

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * Local-first persistence for Ring 0 data.
 *
 * Everything the user creates in Guest Mode lives here on the device. This is
 * intentionally independent of Appwrite: membership mode may add cloud sync
 * later, but local data must never depend on it.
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
    ): String = JSONObject()
        .put("schema", "origin-agent/0.2")
        .put("exportedAt", System.currentTimeMillis())
        .put("messages", messagesToJson(messages))
        .put("memories", memoriesToJson(memories))
        .put("spaces", spacesToJson(spaces))
        .toString(2)

    fun importJson(raw: String): Snapshot {
        val root = JSONObject(raw)
        return Snapshot(
            messages = root.optJSONArray("messages")?.let(::parseMessagesArray) ?: emptyList(),
            memories = root.optJSONArray("memories")?.let(::parseMemoriesArray) ?: emptyList(),
            spaces = root.optJSONArray("spaces")?.let(::parseSpacesArray) ?: emptyList(),
        )
    }

    data class Snapshot(
        val messages: List<ChatMessage>,
        val memories: List<Memory>,
        val spaces: List<Space>,
    )

    private fun messagesToJson(list: List<ChatMessage>) = JSONArray().apply {
        list.forEach { message ->
            put(
                JSONObject()
                    .put("id", message.id)
                    .put("role", message.role.name)
                    .put("text", message.text)
                    .put("at", message.at),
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
        parseMessagesArray(JSONArray(raw))
    }.getOrDefault(emptyList())

    private fun parseMemories(raw: String): List<Memory> = runCatching {
        parseMemoriesArray(JSONArray(raw))
    }.getOrDefault(emptyList())

    private fun parseSpaces(raw: String): List<Space> = runCatching {
        parseSpacesArray(JSONArray(raw))
    }.getOrDefault(emptyList())

    private fun parseMessagesArray(array: JSONArray): List<ChatMessage> = buildList {
        for (index in 0 until array.length()) {
            val item = array.optJSONObject(index) ?: continue
            add(
                ChatMessage(
                    id = item.optString("id", newId()),
                    role = runCatching { MessageRole.valueOf(item.optString("role")) }
                        .getOrDefault(MessageRole.ORIGIN),
                    text = item.optString("text"),
                    at = item.optLong("at", 0L),
                ),
            )
        }
    }

    private fun parseMemoriesArray(array: JSONArray): List<Memory> = buildList {
        for (index in 0 until array.length()) {
            val item = array.optJSONObject(index) ?: continue
            add(
                Memory(
                    id = item.optString("id", newId()),
                    text = item.optString("text"),
                    at = item.optLong("at", 0L),
                    spaceId = if (item.has("spaceId") && !item.isNull("spaceId")) {
                        item.optString("spaceId").takeIf { it.isNotBlank() }
                    } else {
                        null
                    },
                ),
            )
        }
    }

    private fun parseSpacesArray(array: JSONArray): List<Space> = buildList {
        for (index in 0 until array.length()) {
            val item = array.optJSONObject(index) ?: continue
            add(
                Space(
                    id = item.optString("id", newId()),
                    name = item.optString("name"),
                    purpose = item.optString("purpose"),
                    at = item.optLong("at", 0L),
                ),
            )
        }
    }

    companion object {
        private const val KEY_MESSAGES = "messages"
        private const val KEY_MEMORIES = "memories"
        private const val KEY_SPACES = "spaces"

        fun newId(): String = UUID.randomUUID().toString()
    }
}
