package io.originlabs.originagent.core

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * Ring 1 organisation models: Folders, Library items and the Explorer.
 *
 * Memory stays its own type because it is the agent's durable context; the
 * Library holds everything a person chooses to keep around it (notes, plans,
 * briefs and saved outputs). Folders give Spaces and Library items one shared
 * hierarchy without turning Spaces into folders — a Space is still a context,
 * a Folder is only an organisational shelf.
 */

data class Folder(
    val id: String,
    val name: String,
    val at: Long,
    val accent: Int = 0,
) {
    fun toJson(): JSONObject = JSONObject()
        .put("id", id)
        .put("name", name)
        .put("at", at)
        .put("accent", accent)

    companion object {
        fun new(name: String, accent: Int = 0): Folder = Folder(
            id = UUID.randomUUID().toString(),
            name = name.trim(),
            at = System.currentTimeMillis(),
            accent = accent,
        )

        fun fromJson(json: JSONObject): Folder = Folder(
            id = json.optString("id").ifBlank { UUID.randomUUID().toString() },
            name = json.optString("name"),
            at = json.optLong("at", 0L),
            accent = json.optInt("accent", 0),
        )
    }
}

enum class LibraryKind { NOTE, PLAN, BRIEF, DOCUMENT, LINK, SNAPSHOT }

data class LibraryItem(
    val id: String,
    val title: String,
    val body: String,
    val kind: LibraryKind,
    val at: Long,
    val spaceId: String? = null,
    val folderId: String? = null,
    val source: String = "Origin",
    val pinned: Boolean = false,
    /** DocumentFormat name for imported files; null for notes written in Origin. */
    val format: String? = null,
    /** Page count for PDFs; zero for other material. */
    val pages: Int = 0,
    /** True when only the leading portion of a long document was kept. */
    val truncated: Boolean = false,
) {
    fun toJson(): JSONObject = JSONObject()
        .put("id", id)
        .put("title", title)
        .put("body", body)
        .put("kind", kind.name)
        .put("at", at)
        .put("spaceId", spaceId ?: JSONObject.NULL)
        .put("folderId", folderId ?: JSONObject.NULL)
        .put("source", source)
        .put("pinned", pinned)
        .put("format", format ?: JSONObject.NULL)
        .put("pages", pages)
        .put("truncated", truncated)

    companion object {
        fun new(
            title: String,
            body: String,
            kind: LibraryKind,
            spaceId: String? = null,
            folderId: String? = null,
            source: String = "Origin",
        ): LibraryItem = LibraryItem(
            id = UUID.randomUUID().toString(),
            title = title.trim().take(120).ifBlank { "Untitled" },
            body = body.trim(),
            kind = kind,
            at = System.currentTimeMillis(),
            spaceId = spaceId,
            folderId = folderId,
            source = source,
        )

        fun fromJson(json: JSONObject): LibraryItem = LibraryItem(
            id = json.optString("id").ifBlank { UUID.randomUUID().toString() },
            title = json.optString("title").ifBlank { "Untitled" },
            body = json.optString("body"),
            kind = runCatching { LibraryKind.valueOf(json.optString("kind")) }
                .getOrDefault(LibraryKind.NOTE),
            at = json.optLong("at", 0L),
            spaceId = json.optString("spaceId").takeIf { it.isNotBlank() && it != "null" },
            folderId = json.optString("folderId").takeIf { it.isNotBlank() && it != "null" },
            source = json.optString("source", "Origin"),
            pinned = json.optBoolean("pinned", false),
            format = json.optString("format").takeIf { it.isNotBlank() && it != "null" },
            pages = json.optInt("pages", 0),
            truncated = json.optBoolean("truncated", false),
        )
    }
}

/**
 * Local persistence for organisation and kept material.
 *
 * Kept apart from [OriginStore] so an organisation change never risks the
 * conversation itself. Everything here is included in the portable snapshot.
 */
class WorkspaceRepository(context: Context) {

    private val prefs = context.getSharedPreferences("origin_workspace", Context.MODE_PRIVATE)

    fun folders(): List<Folder> = decodeArray(KEY_FOLDERS) { Folder.fromJson(it) }
        .sortedBy { it.name.lowercase() }

    fun items(): List<LibraryItem> = decodeArray(KEY_ITEMS) { LibraryItem.fromJson(it) }
        .sortedWith(compareByDescending<LibraryItem> { it.pinned }.thenByDescending { it.at })

    fun saveFolders(folders: List<Folder>) {
        prefs.edit().putString(KEY_FOLDERS, encode(folders) { it.toJson() }).apply()
    }

    fun saveItems(items: List<LibraryItem>) {
        prefs.edit().putString(KEY_ITEMS, encode(items) { it.toJson() }).apply()
    }

    fun seedIfEmpty(): Pair<List<Folder>, List<LibraryItem>> {
        val existingFolders = folders()
        val existingItems = items()
        if (existingFolders.isNotEmpty() || existingItems.isNotEmpty()) {
            return existingFolders to existingItems
        }
        val now = System.currentTimeMillis()
        val folders = listOf(
            Folder(UUID.randomUUID().toString(), "Projects", now, 0),
            Folder(UUID.randomUUID().toString(), "Learning", now, 1),
            Folder(UUID.randomUUID().toString(), "Archive", now, 2),
        )
        val items = listOf(
            LibraryItem(
                id = UUID.randomUUID().toString(),
                title = "Welcome to your Library",
                body = "Notes, plans, briefs and anything you choose to keep from the Agent land here. " +
                    "Search it, pin it, or export it as a portable JSON snapshot.",
                kind = LibraryKind.NOTE,
                at = now,
                source = "Origin",
                pinned = true,
            ),
        )
        saveFolders(folders)
        saveItems(items)
        return folders to items
    }

    private fun <T> decodeArray(key: String, transform: (JSONObject) -> T): List<T> {
        val raw = prefs.getString(key, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (index in 0 until array.length()) {
                    array.optJSONObject(index)?.let { add(transform(it)) }
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun <T> encode(items: List<T>, transform: (T) -> JSONObject): String {
        val array = JSONArray()
        items.forEach { array.put(transform(it)) }
        return array.toString()
    }

    companion object {
        private const val KEY_FOLDERS = "folders"
        private const val KEY_ITEMS = "items"
    }
}

/** Read/write helpers shared with the versioned snapshot. */
object WorkspaceCodec {
    fun foldersToJson(list: List<Folder>): JSONArray = JSONArray().apply {
        list.forEach { put(it.toJson()) }
    }

    fun itemsToJson(list: List<LibraryItem>): JSONArray = JSONArray().apply {
        list.forEach { put(it.toJson()) }
    }

    fun parseFolders(array: JSONArray?): List<Folder> = buildList {
        if (array == null) return@buildList
        for (index in 0 until array.length()) {
            array.optJSONObject(index)?.let { add(Folder.fromJson(it)) }
        }
    }

    fun parseItems(array: JSONArray?): List<LibraryItem> = buildList {
        if (array == null) return@buildList
        for (index in 0 until array.length()) {
            array.optJSONObject(index)?.let { add(LibraryItem.fromJson(it)) }
        }
    }
}
