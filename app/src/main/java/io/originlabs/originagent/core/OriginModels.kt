package io.originlabs.originagent.core

/**
 * Ring 0/1 domain models.
 *
 * These are deliberately small, serialisable value types so the same shapes can
 * move between local storage today and an Origin-owned cloud adapter later
 * without the UI depending on Appwrite directly.
 */

enum class MessageRole { USER, ORIGIN }

data class ChatMessage(
    val id: String,
    val role: MessageRole,
    val text: String,
    val at: Long,
    /** Which intelligence answered: "Origin local", "QVAC · <model>" and so on. */
    val source: String? = null,
)

data class Memory(
    val id: String,
    val text: String,
    val at: Long,
    val spaceId: String? = null,
)

data class Space(
    val id: String,
    val name: String,
    val purpose: String,
    val at: Long,
)

enum class AccessMode { GUEST, MEMBER }

data class Identity(
    val mode: AccessMode = AccessMode.GUEST,
    val userId: String? = null,
    val email: String? = null,
    val name: String? = null,
)
