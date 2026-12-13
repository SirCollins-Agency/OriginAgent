package io.originlabs.originagent.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.originlabs.originagent.core.AccessMode
import io.originlabs.originagent.core.ChatMessage
import io.originlabs.originagent.core.Identity
import io.originlabs.originagent.core.IdentityRepository
import io.originlabs.originagent.core.Memory
import io.originlabs.originagent.core.MessageRole
import io.originlabs.originagent.core.OriginEngine
import io.originlabs.originagent.core.OriginStore
import io.originlabs.originagent.core.Space
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Single state holder for the Ring 0/1 surface. It owns the local-first store,
 * the optional membership identity, and the interaction shell. No UI code talks
 * to Appwrite directly.
 */
class OriginViewModel(application: Application) : AndroidViewModel(application) {

    private val store = OriginStore(application)
    private val identityRepository = IdentityRepository(application)

    var messages by mutableStateOf(store.loadMessages())
        private set
    var memories by mutableStateOf(store.loadMemories())
        private set
    var spaces by mutableStateOf(store.loadSpaces())
        private set
    var identity by mutableStateOf(Identity())
        private set
    var busy by mutableStateOf(false)
        private set
    var thinking by mutableStateOf(false)
        private set
    var notice by mutableStateOf<String?>(null)
        private set

    init {
        seedIfEmpty()
        refreshIdentity()
    }

    private fun seedIfEmpty() {
        if (messages.isEmpty()) {
            messages = listOf(
                ChatMessage(
                    id = OriginStore.newId(),
                    role = MessageRole.ORIGIN,
                    text = OriginEngine.welcome(),
                    at = System.currentTimeMillis(),
                ),
            )
            store.saveMessages(messages)
        }
        if (spaces.isEmpty()) {
            val now = System.currentTimeMillis()
            spaces = listOf(
                Space(OriginStore.newId(), "Personal", "Everyday life, notes and personal context.", now),
                Space(OriginStore.newId(), "Learning", "Study, research and things I want to understand.", now),
            )
            store.saveSpaces(spaces)
        }
    }

    private fun refreshIdentity() {
        viewModelScope.launch {
            identityRepository.current()?.let { identity = it }
        }
    }

    fun send(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty() || thinking) return
        val now = System.currentTimeMillis()
        messages = messages + ChatMessage(OriginStore.newId(), MessageRole.USER, trimmed, now)

        val rememberText = rememberPayload(trimmed)
        if (rememberText != null) {
            memories = memories + Memory(
                id = OriginStore.newId(),
                text = rememberText,
                at = now,
            )
            store.saveMemories(memories)
        }
        store.saveMessages(messages)

        thinking = true
        viewModelScope.launch {
            delay(700)
            val replyText = if (rememberText != null) {
                "Kept \u201C$rememberText\u201D. It is stored in Memory on this device, and you can find it in the Library."
            } else {
                OriginEngine.respond(trimmed, memories, spaces)
            }
            val reply = ChatMessage(
                id = OriginStore.newId(),
                role = MessageRole.ORIGIN,
                text = replyText,
                at = System.currentTimeMillis(),
            )
            messages = messages + reply
            store.saveMessages(messages)
            thinking = false
        }
    }

    private fun rememberPayload(text: String): String? {
        val match = Regex("^remember[:\\s]+(.+)$", RegexOption.IGNORE_CASE).find(text) ?: return null
        return match.groupValues[1].trim().takeIf { it.isNotEmpty() }
    }

    fun addMemory(text: String, spaceId: String? = null) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        memories = memories + Memory(
            id = OriginStore.newId(),
            text = trimmed,
            at = System.currentTimeMillis(),
            spaceId = spaceId,
        )
        store.saveMemories(memories)
    }

    fun deleteMemory(id: String) {
        memories = memories.filterNot { it.id == id }
        store.saveMemories(memories)
    }

    fun addSpace(name: String, purpose: String) {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) return
        spaces = spaces + Space(
            id = OriginStore.newId(),
            name = trimmedName,
            purpose = purpose.trim(),
            at = System.currentTimeMillis(),
        )
        store.saveSpaces(spaces)
    }

    fun deleteSpace(id: String) {
        spaces = spaces.filterNot { it.id == id }
        memories = memories.map { if (it.spaceId == id) it.copy(spaceId = null) else it }
        store.saveSpaces(spaces)
        store.saveMemories(memories)
    }

    fun memoriesIn(spaceId: String): Int = memories.count { it.spaceId == spaceId }

    fun spaceName(spaceId: String?): String? =
        spaceId?.let { id -> spaces.firstOrNull { it.id == id }?.name }

    fun signIn(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            notice = "Enter an email and password."
            return
        }
        runIdentity { identityRepository.signIn(email.trim(), password) }
    }

    fun signUp(name: String, email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            notice = "Enter an email and password."
            return
        }
        runIdentity { identityRepository.signUp(name.trim(), email.trim(), password) }
    }

    fun signOut() {
        viewModelScope.launch {
            busy = true
            identityRepository.signOut()
            identity = Identity()
            busy = false
            notice = "Signed out. Local data is unchanged."
        }
    }

    private fun runIdentity(block: suspend () -> Identity) {
        viewModelScope.launch {
            busy = true
            runCatching { block() }
                .onSuccess {
                    identity = it
                    notice = "Signed in as ${it.email ?: "member"}."
                }
                .onFailure { error ->
                    notice = error.message ?: "Authentication failed."
                }
            busy = false
        }
    }

    fun exportJson(): String = store.exportJson(messages, memories, spaces)

    fun importJson(raw: String) {
        runCatching { store.importJson(raw) }
            .onSuccess { snapshot ->
                messages = snapshot.messages
                memories = snapshot.memories
                spaces = snapshot.spaces
                store.saveMessages(messages)
                store.saveMemories(memories)
                store.saveSpaces(spaces)
                notice = "Imported ${messages.size} messages, ${memories.size} memories, ${spaces.size} Spaces."
            }
            .onFailure { notice = "That file is not a valid Origin Agent backup." }
    }

    fun note(message: String) {
        notice = message
    }

    fun clearNotice() {
        notice = null
    }

    val accessLabel: String
        get() = if (identity.mode == AccessMode.MEMBER) "Member" else "Guest"
}
