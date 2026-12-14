package io.originlabs.originagent.core

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

/**
 * Ring 3 — Universal Ecosystem, beyond the single-device handoff.
 *
 * A local agent directory, a bring-your-own relay profile and a conformance
 * report make the protocol tangible without inventing hosted infrastructure.
 * If a relay is configured, Origin probes it; if it is not, the card honestly
 * declares a local endpoint.
 */

data class DirectoryEntry(
    val id: String,
    val name: String,
    val url: String,
    val transport: String,
    val skills: List<String>,
    val addedAt: Long,
    val isSelf: Boolean = false,
    /** True when this entry mirrors a document in the hosted public directory. */
    val hosted: Boolean = false,
    /** The Appwrite document id when [hosted] is true. */
    val documentId: String = "",
    /** The publishing device, kept for de-duplication and display. */
    val deviceId: String = "",
) {
    fun toJson(): JSONObject = JSONObject()
        .put("id", id)
        .put("name", name)
        .put("url", url)
        .put("transport", transport)
        .put("skills", JSONArray(skills))
        .put("addedAt", addedAt)
        .put("isSelf", isSelf)
        .put("hosted", hosted)
        .put("documentId", documentId)
        .put("deviceId", deviceId)

    companion object {
        fun fromJson(json: JSONObject): DirectoryEntry {
            val skills = json.optJSONArray("skills") ?: JSONArray()
            return DirectoryEntry(
                id = json.optString("id").ifBlank { UUID.randomUUID().toString() },
                name = json.optString("name").ifBlank { "Origin agent" },
                url = json.optString("url"),
                transport = json.optString("transport", "JSONRPC"),
                skills = buildList {
                    for (index in 0 until skills.length()) {
                        skills.optString(index).takeIf { it.isNotBlank() }?.let(::add)
                    }
                },
                addedAt = json.optLong("addedAt", 0L),
                isSelf = json.optBoolean("isSelf", false),
                hosted = json.optBoolean("hosted", false),
                documentId = json.optString("documentId"),
                deviceId = json.optString("deviceId"),
            )
        }
    }
}

class DirectoryRepository(context: Context) {
    private val prefs = context.getSharedPreferences("origin_directory", Context.MODE_PRIVATE)

    fun entries(): List<DirectoryEntry> {
        val raw = prefs.getString(KEY_ENTRIES, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (index in 0 until array.length()) {
                    array.optJSONObject(index)?.let { add(DirectoryEntry.fromJson(it)) }
                }
            }
        }.getOrDefault(emptyList())
    }

    fun save(entries: List<DirectoryEntry>) {
        val array = JSONArray()
        entries.forEach { array.put(it.toJson()) }
        prefs.edit().putString(KEY_ENTRIES, array.toString()).apply()
    }

    /** Keep exactly one self entry in sync with the current card. */
    fun syncSelf(card: AgentCard, now: Long = System.currentTimeMillis()): List<DirectoryEntry> {
        val self = DirectoryEntry(
            id = "self",
            name = card.name,
            url = card.url,
            transport = card.preferredTransport,
            skills = card.skills.map { it.id },
            addedAt = entries().firstOrNull { it.isSelf }?.addedAt ?: now,
            isSelf = true,
        )
        val next = entries().filterNot { it.isSelf } + self
        save(next)
        return next
    }

    fun add(entry: DirectoryEntry): List<DirectoryEntry> {
        val next = entries().filterNot { it.id == entry.id || it.url == entry.url } + entry
        save(next)
        return next
    }

    fun remove(id: String): List<DirectoryEntry> {
        val next = entries().filterNot { it.id == id }
        save(next)
        return next
    }

    companion object {
        private const val KEY_ENTRIES = "entries"
    }
}

data class RelayProfile(
    val enabled: Boolean = false,
    val name: String = "My relay",
    val endpoint: String = "",
    val transport: String = "A2A HTTP",
    val lastStatus: String = "Unprobed",
    val lastChecked: Long = 0L,
) {
    fun toJson(): JSONObject = JSONObject()
        .put("enabled", enabled)
        .put("name", name)
        .put("endpoint", endpoint)
        .put("transport", transport)
        .put("lastStatus", lastStatus)
        .put("lastChecked", lastChecked)

    companion object {
        fun fromJson(json: JSONObject): RelayProfile = RelayProfile(
            enabled = json.optBoolean("enabled", false),
            name = json.optString("name", "My relay"),
            endpoint = json.optString("endpoint"),
            transport = json.optString("transport", "A2A HTTP"),
            lastStatus = json.optString("lastStatus", "Unprobed"),
            lastChecked = json.optLong("lastChecked", 0L),
        )
    }
}

class RelayRepository(context: Context) {
    private val prefs = context.getSharedPreferences("origin_relay", Context.MODE_PRIVATE)

    fun profile(): RelayProfile = prefs.getString(KEY_PROFILE, null)
        ?.let { runCatching { RelayProfile.fromJson(JSONObject(it)) }.getOrNull() }
        ?: RelayProfile()

    fun save(profile: RelayProfile) {
        prefs.edit().putString(KEY_PROFILE, profile.toJson().toString()).apply()
    }

    companion object {
        private const val KEY_PROFILE = "profile"
    }
}

object RelayProbe {
    suspend fun probe(profile: RelayProfile): ProbeResult = withContext(Dispatchers.IO) {
        val endpoint = profile.endpoint.trim()
        if (endpoint.isBlank() || endpoint.startsWith("local://")) {
            return@withContext ProbeResult(false, "No relay endpoint is configured.")
        }
        val started = System.currentTimeMillis()
        runCatching {
            val connection = URL(endpoint).openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 2500
            connection.readTimeout = 5000
            connection.setRequestProperty("Accept", "application/json")
            val code = connection.responseCode
            connection.disconnect()
            val latency = System.currentTimeMillis() - started
            if (code in 200..399) {
                ProbeResult(true, "Relay reachable · HTTP $code · ${latency}ms", latency)
            } else {
                ProbeResult(false, "Relay answered HTTP $code.", latency)
            }
        }.getOrElse { error ->
            ProbeResult(false, error.message ?: "Relay unreachable.")
        }
    }
}

data class ConformanceCheck(
    val id: String,
    val title: String,
    val passed: Boolean,
    val detail: String,
)

/**
 * Structural conformance, run locally and shown with reasons.
 *
 * This is not a certification body; it is the same contract checks a peer can
 * repeat. That honesty is the point: interoperability should be verifiable,
 * not asserted.
 */
object Conformance {

    fun evaluate(
        card: AgentCard,
        envelope: A2AEnvelope,
        relay: RelayProfile = RelayProfile(),
    ): List<ConformanceCheck> {
        val cardJson = card.toJson()
        val envelopeJson = envelope.toJson()
        val params = envelopeJson.optJSONObject("params")
        val message = params?.optJSONObject("message")
        val parts = message?.optJSONArray("parts")
        val firstPart = parts?.optJSONObject(0)
        val metadata = message?.optJSONObject("metadata")
        val skillIds = card.skills.map { it.id }
        return listOf(
            ConformanceCheck(
                "card.schema",
                "Card schema",
                cardJson.optString("schema") == Ecosystem.CARD_SCHEMA,
                cardJson.optString("schema"),
            ),
            ConformanceCheck(
                "card.protocol",
                "Protocol version",
                card.protocolVersion.isNotBlank() &&
                    cardJson.optString("protocolVersion") == card.protocolVersion,
                card.protocolVersion,
            ),
            ConformanceCheck(
                "card.transport",
                "Preferred transport",
                card.preferredTransport.isNotBlank(),
                card.preferredTransport,
            ),
            ConformanceCheck(
                "card.skills",
                "Skills declared",
                skillIds.isNotEmpty() && skillIds.toSet().size == skillIds.size,
                "${skillIds.size} unique skill${if (skillIds.size == 1) "" else "s"}",
            ),
            ConformanceCheck(
                "card.capabilities",
                "Capabilities object",
                cardJson.optJSONObject("capabilities")?.has("streaming") == true,
                if (card.streaming) "streaming" else "buffered",
            ),
            ConformanceCheck(
                "card.provider",
                "Provider metadata",
                cardJson.optJSONObject("provider")?.optString("organization")?.isNotBlank() == true,
                card.provider,
            ),
            ConformanceCheck(
                "envelope.jsonrpc",
                "JSON-RPC 2.0",
                envelopeJson.optString("jsonrpc") == "2.0",
                envelopeJson.optString("jsonrpc"),
            ),
            ConformanceCheck(
                "envelope.method",
                "message/send",
                envelope.method == "message/send",
                envelope.method,
            ),
            ConformanceCheck(
                "envelope.part",
                "Typed text part",
                firstPart?.optString("kind") == "text" && !firstPart.optString("text").isBlank(),
                firstPart?.optString("kind").orEmpty(),
            ),
            ConformanceCheck(
                "envelope.routing",
                "Routing metadata",
                envelope.from.isNotBlank() && envelope.to.isNotBlank() &&
                    metadata?.optString("from") == envelope.from,
                "${envelope.from.take(8)} → ${envelope.to.take(8)}",
            ),
            ConformanceCheck(
                "endpoint.honest",
                "Endpoint is honest",
                card.url.startsWith("local://") || relay.enabled,
                if (card.url.startsWith("local://")) "local endpoint declared" else "relay configured",
            ),
        )
    }

    fun score(checks: List<ConformanceCheck>): Int {
        if (checks.isEmpty()) return 0
        return (checks.count { it.passed } * 100) / checks.size
    }
}

/** The distributable contract surface. Kept explicit so docs and UI agree. */
object ProtocolSdk {
    const val CARD_SCHEMA = Ecosystem.CARD_SCHEMA
    const val HANDOFF_SCHEMA = Ecosystem.HANDOFF_SCHEMA
    const val METHOD = "message/send"
    const val PART = "text/plain"
    val languages: List<String> = listOf("Kotlin", "Swift", "TypeScript")
}
