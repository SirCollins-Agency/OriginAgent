package io.originlabs.originagent.core

import android.content.Context
import io.appwrite.ID
import io.appwrite.Permission
import io.appwrite.Query
import io.appwrite.Role
import io.appwrite.models.Document
import io.appwrite.services.Account
import io.appwrite.services.Databases
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import java.util.Locale
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Ring 3 — the hosted half of the ecosystem.
 *
 * Two real Appwrite services sit behind this class:
 *
 *  * a public directory of agents (`origin_network/agents`), readable by
 *    anyone and writable by the signed-in or anonymous app instance that owns
 *    the document; and
 *  * a short-lived live pairing relay (`pairing_sessions` + `pairing_replies`)
 *    that carries an end-to-end encrypted handoff between two devices.
 *
 * The relay never sees the pairing code: a session stores only a SHA-256 hash
 * of it, and the handoff payload is AES-GCM encrypted with a key derived from
 * the code. The code travels between the two people, not through the service.
 */

data class HostedAgent(
    val documentId: String,
    val name: String,
    val description: String,
    val url: String,
    val transport: String,
    val skills: List<String>,
    val deviceId: String,
    val appVersion: String,
    val platform: String,
    val kind: String,
    val contact: String,
    val publishedAt: Long,
    val isMine: Boolean,
) {
    fun toDirectoryEntry(): DirectoryEntry = DirectoryEntry(
        id = "hosted-$documentId",
        name = name,
        url = url,
        transport = transport,
        skills = skills,
        addedAt = publishedAt,
        hosted = true,
        documentId = documentId,
        deviceId = deviceId,
    )
}

data class HostedPairing(
    val documentId: String,
    val code: String,
    val expiresAt: Long,
    val hostName: String,
)

data class PairingSessionInfo(
    val documentId: String,
    val hostDeviceId: String,
    val hostName: String,
    val hostPlatform: String,
    val expiresAt: Long,
    val state: String,
) {
    fun isActive(now: Long = System.currentTimeMillis()): Boolean =
        now < expiresAt && state != "closed"
}

data class PairingReply(
    val documentId: String,
    val fromDeviceId: String,
    val fromName: String,
    val payload: String,
    val createdAt: Long,
)

class OriginNetworkRepository(context: Context) {

    private val client = Appwrite.client(context)
    private val account = Account(client)
    private val databases = Databases(client)

    @Volatile
    private var cachedUserId: String? = null

    /**
     * A real Appwrite user session is required to create documents. Guest Mode
     * stays guest: the app creates an anonymous session only when a hosted
     * action is requested, and never gates local content behind it.
     */
    suspend fun ensureUserId(): String? = withContext(Dispatchers.IO) {
        cachedUserId?.let { return@withContext it }
        val existing = runCatching { account.get().id }.getOrNull()
        val id = existing ?: runCatching {
            account.createAnonymousSession()
            account.get().id
        }.getOrNull()
        cachedUserId = id
        id
    }

    fun forgetSession() {
        cachedUserId = null
    }

    // -- Hosted agent directory ---------------------------------------------

    suspend fun publish(
        name: String,
        description: String,
        url: String,
        transport: String,
        skills: List<String>,
        deviceId: String,
        appVersion: String,
        platform: String,
        contact: String,
    ): Result<HostedAgent> = withContext(Dispatchers.IO) {
        runCatching {
            val userId = ensureUserId()
                ?: error("Origin could not open a directory session. Check the connection and try again.")
            val data = mapOf(
                "name" to name.trim().take(80).ifBlank { "Origin agent" },
                "description" to description.trim().take(400),
                "url" to url.trim().take(600),
                "transport" to transport.trim().take(40).ifBlank { "A2A HTTP" },
                "skills" to skills.take(12).joinToString(",").take(1200),
                "deviceId" to deviceId,
                "appVersion" to appVersion,
                "platform" to platform.take(120),
                "kind" to "agent",
                "contact" to contact.trim().take(300),
                "publishedAt" to System.currentTimeMillis(),
            )
            val permissions = listOf(
                Permission.read(Role.any()),
                Permission.update(Role.user(userId)),
                Permission.delete(Role.user(userId)),
            )
            val document = databases.createDocument(
                DATABASE_ID,
                AGENTS,
                ID.unique(),
                data,
                permissions,
            )
            document.toHostedAgent(userId)
        }
    }

    suspend fun list(): Result<List<HostedAgent>> = withContext(Dispatchers.IO) {
        runCatching {
            val userId = runCatching { account.get().id }.getOrNull()
            val response = databases.listDocuments(
                DATABASE_ID,
                AGENTS,
                listOf(
                    Query.orderDesc("publishedAt"),
                    Query.limit(60),
                ),
            )
            response.documents.map { it.toHostedAgent(userId) }
        }
    }

    suspend fun remove(documentId: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            databases.deleteDocument(DATABASE_ID, AGENTS, documentId)
            Unit
        }
    }

    // -- Live pairing relay --------------------------------------------------

    suspend fun createPairing(
        code: String,
        hostDeviceId: String,
        hostName: String,
        hostPlatform: String,
        ttlMs: Long = PAIRING_TTL_MS,
    ): Result<HostedPairing> = withContext(Dispatchers.IO) {
        runCatching {
            val userId = ensureUserId()
                ?: error("Origin could not open a pairing session. Check the connection and try again.")
            val now = System.currentTimeMillis()
            val expires = now + ttlMs
            val data = mapOf(
                // Only a one-way hash is stored. The service never sees the code.
                "code" to PairingCipher.hash(code),
                "hostDeviceId" to hostDeviceId,
                "hostName" to hostName.take(80),
                "hostPlatform" to hostPlatform.take(120),
                "hostUserId" to userId,
                "expiresAt" to expires,
                "state" to "waiting",
                "createdAt" to now,
            )
            val permissions = listOf(
                Permission.read(Role.any()),
                Permission.update(Role.user(userId)),
                Permission.delete(Role.user(userId)),
            )
            val document = databases.createDocument(
                DATABASE_ID,
                SESSIONS,
                ID.unique(),
                data,
                permissions,
            )
            HostedPairing(
                documentId = document.id,
                code = code,
                expiresAt = expires,
                hostName = hostName,
            )
        }
    }

    suspend fun findPairing(code: String): Result<PairingSessionInfo?> = withContext(Dispatchers.IO) {
        runCatching {
            ensureUserId()
            val response = databases.listDocuments(
                DATABASE_ID,
                SESSIONS,
                listOf(
                    Query.equal("code", listOf(PairingCipher.hash(code))),
                    Query.limit(1),
                ),
            )
            response.documents.firstOrNull()?.let { document ->
                PairingSessionInfo(
                    documentId = document.id,
                    hostDeviceId = document.data.string("hostDeviceId"),
                    hostName = document.data.string("hostName").ifBlank { "Origin device" },
                    hostPlatform = document.data.string("hostPlatform"),
                    expiresAt = document.data.long("expiresAt"),
                    state = document.data.string("state"),
                )
            }
        }
    }

    suspend fun sendReply(
        sessionId: String,
        fromDeviceId: String,
        fromName: String,
        payload: String,
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val userId = ensureUserId()
                ?: error("Origin could not open a pairing session. Check the connection and try again.")
            if (payload.length > MAX_PAYLOAD_CHARS) {
                error(
                    "This workspace is too large for the live relay. " +
                        "Use Create handoff and move the JSON file instead.",
                )
            }
            val data = mapOf(
                "sessionId" to sessionId,
                "fromDeviceId" to fromDeviceId,
                "fromName" to fromName.take(80),
                "payload" to payload,
                "createdAt" to System.currentTimeMillis(),
            )
            // Appwrite only lets a client grant roles it belongs to. The payload
            // is encrypted, so "users" is a transport scope, not a content grant.
            val permissions = listOf(
                Permission.read(Role.users()),
                Permission.delete(Role.users()),
            )
            databases.createDocument(
                DATABASE_ID,
                REPLIES,
                ID.unique(),
                data,
                permissions,
            ).id
        }
    }

    suspend fun pollReplies(sessionId: String): Result<List<PairingReply>> = withContext(Dispatchers.IO) {
        runCatching {
            val response = databases.listDocuments(
                DATABASE_ID,
                REPLIES,
                listOf(
                    Query.equal("sessionId", listOf(sessionId)),
                    Query.orderAsc("createdAt"),
                    Query.limit(5),
                ),
            )
            response.documents.map { document ->
                PairingReply(
                    documentId = document.id,
                    fromDeviceId = document.data.string("fromDeviceId"),
                    fromName = document.data.string("fromName"),
                    payload = document.data.string("payload"),
                    createdAt = document.data.long("createdAt"),
                )
            }
        }
    }

    suspend fun closePairing(sessionId: String, replyIds: List<String> = emptyList()) =
        withContext(Dispatchers.IO) {
            replyIds.forEach { id ->
                runCatching { databases.deleteDocument(DATABASE_ID, REPLIES, id) }
            }
            runCatching { databases.deleteDocument(DATABASE_ID, SESSIONS, sessionId) }
            Unit
        }

    suspend fun cancelPairing(sessionId: String) = withContext(Dispatchers.IO) {
        runCatching { databases.deleteDocument(DATABASE_ID, SESSIONS, sessionId) }
        Unit
    }

    private fun Document<Map<String, Any>>.toHostedAgent(userId: String?): HostedAgent {
        val mine = userId != null && permissions.any { it == "update(\"user:$userId\")" }
        return HostedAgent(
            documentId = id,
            name = data.string("name").ifBlank { "Origin agent" },
            description = data.string("description"),
            url = data.string("url"),
            transport = data.string("transport").ifBlank { "A2A HTTP" },
            skills = data.string("skills")
                .split(',')
                .map { it.trim() }
                .filter { it.isNotEmpty() },
            deviceId = data.string("deviceId"),
            appVersion = data.string("appVersion"),
            platform = data.string("platform"),
            kind = data.string("kind").ifBlank { "agent" },
            contact = data.string("contact"),
            publishedAt = data.long("publishedAt"),
            isMine = mine,
        )
    }

    companion object {
        const val DATABASE_ID = "origin_network"
        const val AGENTS = "agents"
        const val SESSIONS = "pairing_sessions"
        const val REPLIES = "pairing_replies"

        const val PAIRING_TTL_MS = 10 * 60 * 1000L

        /** Appwrite's document limit is well above this; keep the relay sane. */
        const val MAX_PAYLOAD_CHARS = 900_000
    }
}

private fun Map<String, Any>.string(key: String): String = this[key]?.toString().orEmpty()

private fun Map<String, Any>.long(key: String): Long = when (val value = this[key]) {
    is Number -> value.toLong()
    is String -> value.toLongOrNull() ?: 0L
    else -> 0L
}

/** Pairing codes and the end-to-end envelope used by the live relay. */
object PairingCipher {

    private const val ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    private const val CODE_LENGTH = 10
    private const val IV_BYTES = 12
    private const val TAG_BITS = 128

    fun newCode(random: SecureRandom = SecureRandom()): String =
        buildString {
            repeat(CODE_LENGTH) { append(ALPHABET[random.nextInt(ALPHABET.length)]) }
        }

    fun normalize(raw: String): String =
        raw.uppercase(Locale.ROOT).filter { it in ALPHABET }.take(CODE_LENGTH)

    fun isWellFormed(raw: String): Boolean = normalize(raw).length == CODE_LENGTH

    /** Human-friendly grouping; dashes are ignored when normalising. */
    fun display(code: String): String {
        val clean = normalize(code)
        if (clean.length != CODE_LENGTH) return clean
        return clean.chunked(5).joinToString("-")
    }

    fun hash(code: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(normalize(code).toByteArray(Charsets.UTF_8))
        // 128 bits is plenty for a ten-minute lookup key and fits the attribute.
        return digest.joinToString("") { "%02x".format(it) }.take(32)
    }

    fun encrypt(plainText: String, code: String): String {
        val key = keyFor(code)
        val iv = ByteArray(IV_BYTES).also { SecureRandom().nextBytes(it) }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(TAG_BITS, iv))
        val encrypted = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
        val combined = ByteArray(iv.size + encrypted.size)
        iv.copyInto(combined, 0)
        encrypted.copyInto(combined, iv.size)
        return Base64.getEncoder().encodeToString(combined)
    }

    fun decrypt(payload: String, code: String): String {
        val combined = Base64.getDecoder().decode(payload)
        require(combined.size > IV_BYTES) { "The encrypted handoff is too short." }
        val iv = combined.copyOfRange(0, IV_BYTES)
        val body = combined.copyOfRange(IV_BYTES, combined.size)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, keyFor(code), GCMParameterSpec(TAG_BITS, iv))
        return String(cipher.doFinal(body), Charsets.UTF_8)
    }

    private fun keyFor(code: String): SecretKeySpec {
        val clean = normalize(code)
        require(clean.length == CODE_LENGTH) { "That pairing code is not complete." }
        val key = MessageDigest.getInstance("SHA-256").digest(clean.toByteArray(Charsets.UTF_8))
        return SecretKeySpec(key, "AES")
    }

    /** Kept for tests and for showing a fingerprint without the code. */
    fun fingerprint(code: String): String = hash(code).take(6).uppercase(Locale.ROOT)

    fun asJson(payload: String, code: String): JSONObject = JSONObject()
        .put("v", 1)
        .put("cipher", "AES-GCM")
        .put("payload", encrypt(payload, code))
}
