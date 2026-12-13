package io.originlabs.originagent.core

import org.json.JSONArray
import org.json.JSONObject

/**
 * Versioned, portable snapshot codec.
 *
 * The same shape is used for JSON backup/restore and for Ring 3 cross-device
 * handoff. It is deliberately provider-neutral: any surface that can read this
 * document can restore an Origin workspace without Appwrite or a model runtime.
 */
object SnapshotCodec {

    /** Current on-disk schema. Older documents are read leniently. */
    const val SCHEMA = "origin-agent/0.3"

    fun encode(snapshot: OriginSnapshot): JSONObject = JSONObject()
        .put("schema", SCHEMA)
        .put("exportedAt", System.currentTimeMillis())
        .put("messages", messagesToJson(snapshot.messages))
        .put("memories", memoriesToJson(snapshot.memories))
        .put("spaces", spacesToJson(snapshot.spaces))

    fun pretty(snapshot: OriginSnapshot): String = encode(snapshot).toString(2)

    fun decode(root: JSONObject): OriginSnapshot = OriginSnapshot(
        messages = root.optJSONArray("messages")?.let(::parseMessagesArray) ?: emptyList(),
        memories = root.optJSONArray("memories")?.let(::parseMemoriesArray) ?: emptyList(),
        spaces = root.optJSONArray("spaces")?.let(::parseSpacesArray) ?: emptyList(),
    )

    fun parse(raw: String): OriginSnapshot {
        val root = JSONObject(raw)
        require(root.has("messages") || root.has("memories") || root.has("spaces")) {
            "Not an Origin snapshot"
        }
        return decode(root)
    }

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

    private fun parseMessagesArray(array: JSONArray): List<ChatMessage> = buildList {
        for (index in 0 until array.length()) {
            val item = array.optJSONObject(index) ?: continue
            add(
                ChatMessage(
                    id = item.optString("id", OriginStore.newId()),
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
                    id = item.optString("id", OriginStore.newId()),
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
                    id = item.optString("id", OriginStore.newId()),
                    name = item.optString("name"),
                    purpose = item.optString("purpose"),
                    at = item.optLong("at", 0L),
                ),
            )
        }
    }
}

/** An in-memory snapshot of the user-owned workspace. */
data class OriginSnapshot(
    val messages: List<ChatMessage> = emptyList(),
    val memories: List<Memory> = emptyList(),
    val spaces: List<Space> = emptyList(),
)
