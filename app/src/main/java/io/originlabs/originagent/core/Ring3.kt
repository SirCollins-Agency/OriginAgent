package io.originlabs.originagent.core

import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Random
import java.util.UUID

/**
 * Ring 3 — Universal Ecosystem foundations.
 *
 * These contracts are the transport-neutral half of the ring: an A2A-style
 * agent card, a JSON-RPC 2.0 message envelope, short-lived pairing tokens, a
 * device identity and a portable handoff document. A relay, hosted directory
 * and third-party SDK packages sit on top of this contract; nothing here
 * pretends that a relay already exists.
 */
object Ecosystem {

    /** A2A protocol version this card and envelope speak. */
    const val A2A_PROTOCOL_VERSION = "0.3.0"

    /** Stable schema identifiers embedded in exported documents. */
    const val CARD_SCHEMA = "origin-agent/a2a-card/1"
    const val HANDOFF_SCHEMA = "origin-agent/handoff/1"

    /** Local-only endpoint declared by this build's agent card. */
    const val LOCAL_ENDPOINT = "local://origin-agent/a2a"

    /** Pairing tokens are deliberately short-lived. */
    const val PAIRING_TTL_MS = 10 * 60 * 1000L
}

/** A capability another agent or surface can call. */
data class AgentSkill(
    val id: String,
    val name: String,
    val description: String,
    val tags: List<String> = emptyList(),
    val examples: List<String> = emptyList(),
) {
    fun toJson(): JSONObject = JSONObject()
        .put("id", id)
        .put("name", name)
        .put("description", description)
        .put("tags", JSONArray(tags))
        .put("examples", JSONArray(examples))
}

/**
 * An A2A-compatible agent card.
 *
 * The card is a discovery document: it says who the agent is, what it can do
 * and where it can be reached. This build declares a local endpoint because
 * there is no relay yet; the shape is already the published A2A contract so a
 * future transport can serve it unchanged.
 */
data class AgentCard(
    val name: String,
    val description: String,
    val url: String,
    val version: String,
    val protocolVersion: String = Ecosystem.A2A_PROTOCOL_VERSION,
    val preferredTransport: String = "JSONRPC",
    val defaultInputModes: List<String> = listOf("text/plain"),
    val defaultOutputModes: List<String> = listOf("text/plain"),
    val streaming: Boolean = false,
    val pushNotifications: Boolean = false,
    val skills: List<AgentSkill> = emptyList(),
    val provider: String = "OriginLabs",
    val providerUrl: String = "https://originlabs.dev",
) {
    fun toJson(): JSONObject = JSONObject()
        .put("schema", Ecosystem.CARD_SCHEMA)
        .put("name", name)
        .put("description", description)
        .put("url", url)
        .put("version", version)
        .put("protocolVersion", protocolVersion)
        .put("preferredTransport", preferredTransport)
        .put("defaultInputModes", JSONArray(defaultInputModes))
        .put("defaultOutputModes", JSONArray(defaultOutputModes))
        .put(
            "capabilities",
            JSONObject()
                .put("streaming", streaming)
                .put("pushNotifications", pushNotifications),
        )
        .put("skills", JSONArray().apply { skills.forEach { put(it.toJson()) } })
        .put(
            "provider",
            JSONObject()
                .put("organization", provider)
                .put("url", providerUrl),
        )
        .put("securitySchemes", JSONObject())

    fun toPrettyJson(): String = toJson().toString(2)

    companion object {
        fun local(
            identity: DeviceIdentity,
            appVersion: String,
            memoryCount: Int,
            spaceCount: Int,
        ): AgentCard = AgentCard(
            name = "Origin Agent",
            description = "A local-first personal agent on ${identity.name}. " +
                "Conversation, memory and Spaces stay on the device.",
            url = Ecosystem.LOCAL_ENDPOINT,
            version = appVersion,
            skills = listOf(
                AgentSkill(
                    id = "conversation",
                    name = "Local conversation",
                    description = "Deterministic on-device replies; no network required.",
                    tags = listOf("local", "text"),
                    examples = listOf("help", "what can you do?"),
                ),
                AgentSkill(
                    id = "memory.capture",
                    name = "Memory capture",
                    description = "Keep a durable, searchable memory on this device.",
                    tags = listOf("memory", "local"),
                    examples = listOf("remember the launch is Friday"),
                ),
                AgentSkill(
                    id = "spaces.context",
                    name = "Spaces",
                    description = "Group context by project or area of life.",
                    tags = listOf("context", "organisation"),
                    examples = listOf("my spaces"),
                ),
                AgentSkill(
                    id = "continuity.handoff",
                    name = "Cross-device handoff",
                    description = "Export a signed snapshot and resume it on another Origin device.",
                    tags = listOf("continuity", "portable"),
                    examples = listOf("export a handoff package"),
                ),
            ),
        ).copy(
            description = "A local-first personal agent with $memoryCount " +
                "${if (memoryCount == 1) "memory" else "memories"} and $spaceCount " +
                "${if (spaceCount == 1) "Space" else "Spaces"} on ${identity.name}.",
        )
    }
}

/** Stable identity for one Origin installation. */
data class DeviceIdentity(
    val id: String,
    val name: String,
    val platform: String = "Android",
    val appVersion: String,
    val ring: Int = 3,
) {
    /** Short, human-readable id used in pairing surfaces. */
    val shortId: String
        get() = id.replace("-", "").take(8).uppercase()

    fun toJson(): JSONObject = JSONObject()
        .put("id", id)
        .put("name", name)
        .put("platform", platform)
        .put("appVersion", appVersion)
        .put("ring", ring)

    companion object {
        fun fromJson(json: JSONObject): DeviceIdentity = DeviceIdentity(
            id = json.optString("id").ifBlank { UUID.randomUUID().toString() },
            name = json.optString("name").ifBlank { "Origin device" },
            platform = json.optString("platform", "Android"),
            appVersion = json.optString("appVersion", "unknown"),
            ring = json.optInt("ring", 3),
        )
    }
}

/** A device that has exchanged a handoff package with this one. */
data class LinkedDevice(
    val id: String,
    val name: String,
    val platform: String,
    val linkedAt: Long,
    val lastSeen: Long,
    val transport: String = "handoff",
) {
    fun toJson(): JSONObject = JSONObject()
        .put("id", id)
        .put("name", name)
        .put("platform", platform)
        .put("linkedAt", linkedAt)
        .put("lastSeen", lastSeen)
        .put("transport", transport)

    companion object {
        fun fromJson(json: JSONObject): LinkedDevice = LinkedDevice(
            id = json.optString("id"),
            name = json.optString("name").ifBlank { "Origin device" },
            platform = json.optString("platform", "Android"),
            linkedAt = json.optLong("linkedAt", 0L),
            lastSeen = json.optLong("lastSeen", 0L),
            transport = json.optString("transport", "handoff"),
        )
    }
}

/**
 * Six digits, grouped for reading aloud. The token is a possession factor for
 * a handoff, not a password: it is short-lived and verified locally.
 */
data class PairingToken(
    val code: String,
    val issuedAt: Long,
    val expiresAt: Long,
) {
    val fingerprint: String
        get() = PairingTokens.fingerprint(code)

    fun isActive(now: Long = System.currentTimeMillis()): Boolean =
        now >= issuedAt && now < expiresAt

    fun secondsLeft(now: Long = System.currentTimeMillis()): Int =
        ((expiresAt - now).coerceAtLeast(0L) / 1000L).toInt()

    fun toJson(): JSONObject = JSONObject()
        .put("code", code)
        .put("issuedAt", issuedAt)
        .put("expiresAt", expiresAt)
        .put("fingerprint", fingerprint)

    companion object {
        fun fromJson(json: JSONObject): PairingToken = PairingToken(
            code = json.optString("code"),
            issuedAt = json.optLong("issuedAt", 0L),
            expiresAt = json.optLong("expiresAt", 0L),
        )
    }
}

object PairingTokens {

    private const val GROUP_SIZE = 3
    private const val DIGITS = 6

    fun newToken(
        now: Long = System.currentTimeMillis(),
        ttlMillis: Long = Ecosystem.PAIRING_TTL_MS,
        random: Random = SecureRandom(),
    ): PairingToken {
        val digits = buildString {
            repeat(DIGITS) { append(random.nextInt(10)) }
        }
        val grouped = digits.chunked(GROUP_SIZE).joinToString(" ")
        return PairingToken(
            code = grouped,
            issuedAt = now,
            expiresAt = now + ttlMillis,
        )
    }

    fun normalize(raw: String): String = raw.filter(Char::isDigit).take(DIGITS)

    fun isWellFormed(raw: String): Boolean = raw.count(Char::isDigit) == DIGITS

    fun matches(a: String, b: String): Boolean =
        isWellFormed(a) && isWellFormed(b) && normalize(a) == normalize(b)

    /** Short non-reversible fingerprint for display and logs. */
    fun fingerprint(code: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(normalize(code).toByteArray())
        return digest.take(3).joinToString("") { "%02X".format(it) }
    }
}

/**
 * One A2A `message/send` request, encoded as JSON-RPC 2.0.
 *
 * Deliberately small: an id, a text part and routing metadata. It is enough
 * for two agents to exchange a message over any transport, including a
 * clipboard or a QR code, without inventing a new protocol.
 */
data class A2AEnvelope(
    val id: String,
    val text: String,
    val from: String,
    val to: String,
    val method: String = "message/send",
    val createdAt: Long = System.currentTimeMillis(),
) {
    fun toJson(): JSONObject = JSONObject()
        .put("jsonrpc", "2.0")
        .put("id", id)
        .put("method", method)
        .put(
            "params",
            JSONObject().put(
                "message",
                JSONObject()
                    .put("messageId", id)
                    .put("role", "user")
                    .put(
                        "parts",
                        JSONArray().put(
                            JSONObject()
                                .put("kind", "text")
                                .put("text", text),
                        ),
                    )
                    .put(
                        "metadata",
                        JSONObject()
                            .put("from", from)
                            .put("to", to)
                            .put("createdAt", createdAt),
                    ),
            ),
        )

    fun toWire(): String = toJson().toString()

    companion object {
        fun message(
            text: String,
            from: String,
            to: String,
            id: String = UUID.randomUUID().toString(),
        ): A2AEnvelope = A2AEnvelope(id = id, text = text, from = from, to = to)

        fun decode(raw: String): A2AEnvelope? = runCatching {
            val root = JSONObject(raw)
            require(root.optString("jsonrpc") == "2.0") { "Not JSON-RPC 2.0" }
            val method = root.optString("method")
            require(method == "message/send") { "Unsupported method" }
            val message = root.getJSONObject("params").getJSONObject("message")
            val parts = message.optJSONArray("parts") ?: JSONArray()
            val text = buildString {
                for (index in 0 until parts.length()) {
                    val part = parts.optJSONObject(index) ?: continue
                    if (part.optString("kind") == "text") append(part.optString("text"))
                }
            }
            val metadata = message.optJSONObject("metadata") ?: JSONObject()
            A2AEnvelope(
                id = root.optString("id").ifBlank { message.optString("messageId") },
                text = text,
                from = metadata.optString("from"),
                to = metadata.optString("to"),
                method = method,
                createdAt = metadata.optLong("createdAt", 0L),
            )
        }.getOrNull()
    }
}

/**
 * A portable, self-describing handoff between two Origin installations.
 *
 * It carries the device identity, the agent card, the pairing token and the
 * user's snapshot. Transport is intentionally out of scope: the document can
 * travel by file picker, share sheet, QR payload or a future relay.
 */
data class ContinuityPackage(
    val device: DeviceIdentity,
    val card: AgentCard,
    val token: PairingToken?,
    val snapshot: OriginSnapshot,
    val exportedAt: Long = System.currentTimeMillis(),
    val schema: String = Ecosystem.HANDOFF_SCHEMA,
) {
    fun toJson(): JSONObject = JSONObject()
        .put("schema", schema)
        .put("exportedAt", exportedAt)
        .put("device", device.toJson())
        .put("agentCard", card.toJson())
        .put("handoffToken", token?.toJson() ?: JSONObject.NULL)
        .put("payload", SnapshotCodec.encode(snapshot))

    fun toPrettyJson(): String = toJson().toString(2)

    companion object {
        fun parse(raw: String): ContinuityPackage {
            val root = JSONObject(raw)
            val schema = root.optString("schema")
            require(schema == Ecosystem.HANDOFF_SCHEMA) {
                "Not an Origin handoff package"
            }
            val tokenJson = root.optJSONObject("handoffToken")
            return ContinuityPackage(
                device = DeviceIdentity.fromJson(root.getJSONObject("device")),
                card = AgentCard(
                    name = root.getJSONObject("agentCard").optString("name"),
                    description = root.getJSONObject("agentCard").optString("description"),
                    url = root.getJSONObject("agentCard").optString("url"),
                    version = root.getJSONObject("agentCard").optString("version"),
                ),
                token = tokenJson?.let(PairingToken::fromJson),
                snapshot = SnapshotCodec.decode(root.getJSONObject("payload")),
                exportedAt = root.optLong("exportedAt", 0L),
                schema = schema,
            )
        }
    }
}
