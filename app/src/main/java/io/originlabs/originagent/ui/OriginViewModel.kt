package io.originlabs.originagent.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.originlabs.originagent.core.A2AEnvelope
import io.originlabs.originagent.core.AccessMode
import io.originlabs.originagent.core.AgentCard
import io.originlabs.originagent.core.AppwriteConfig
import io.originlabs.originagent.core.ChatMessage
import io.originlabs.originagent.core.ContinuityPackage
import io.originlabs.originagent.core.DeviceIdentity
import io.originlabs.originagent.core.EcosystemRepository
import io.originlabs.originagent.core.Identity
import io.originlabs.originagent.core.IdentityRepository
import io.originlabs.originagent.core.LinkedDevice
import io.originlabs.originagent.core.Memory
import io.originlabs.originagent.core.MessageRole
import io.originlabs.originagent.core.OriginEngine
import io.originlabs.originagent.core.OriginSnapshot
import io.originlabs.originagent.core.OriginStore
import io.originlabs.originagent.core.PairingToken
import io.originlabs.originagent.core.PairingTokens
import io.originlabs.originagent.core.Space
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Single state holder for the Origin surface. It owns the local-first store,
 * the optional membership identity, the interaction shell and the Ring 3
 * ecosystem layer. No UI code talks to Appwrite or the filesystem directly.
 */
class OriginViewModel(application: Application) : AndroidViewModel(application) {

    private val store = OriginStore(application)
    private val identityRepository = IdentityRepository(application)
    private val ecosystem = EcosystemRepository(application)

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

    var device by mutableStateOf(ecosystem.device(AppwriteConfig.APP_VERSION))
        private set
    var pairingToken by mutableStateOf(ecosystem.token())
        private set
    var linkedDevices by mutableStateOf(ecosystem.linkedDevices())
        private set
    var handoffCount by mutableStateOf(ecosystem.totalHandoffs())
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

    fun rememberMessage(message: ChatMessage) {
        addMemory(message.text)
        note("Saved to the Library.")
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

    // -- Ring 3: ecosystem ---------------------------------------------------

    fun agentCard(): AgentCard = AgentCard.local(
        identity = device,
        appVersion = AppwriteConfig.APP_VERSION,
        memoryCount = memories.size,
        spaceCount = spaces.size,
    )

    fun agentCardJson(): String = agentCard().toPrettyJson()

    fun rotatePairingToken() {
        pairingToken = ecosystem.rotateToken()
        note("New transfer token issued.")
    }

    fun renameDevice(name: String) {
        ecosystem.renameDevice(name)
        device = ecosystem.device(AppwriteConfig.APP_VERSION)
        note("Device name updated.")
    }

    /** Build a self-contained handoff document for another Origin device. */
    fun handoffJson(): String {
        val token = if (pairingToken.isActive()) pairingToken else ecosystem.rotateToken().also {
            pairingToken = it
        }
        return ContinuityPackage(
            device = device,
            card = agentCard(),
            token = token,
            snapshot = OriginSnapshot(messages, memories, spaces),
        ).toPrettyJson()
    }

    fun a2aEnvelopePreview(): String = A2AEnvelope.message(
        text = "remember the launch is Friday",
        from = device.id,
        to = linkedDevices.firstOrNull()?.id ?: device.id,
    ).toWire()

    /**
     * Restore a handoff package: verify its schema and live transfer token,
     * apply the snapshot, then record the sending device in the registry.
     */
    fun importHandoff(raw: String): Boolean {
        val pkg = runCatching { ContinuityPackage.parse(raw) }.getOrNull()
        if (pkg == null) {
            notice = "That file is not an Origin handoff package."
            return false
        }
        if (pkg.token == null || !PairingTokens.isWellFormed(pkg.token.code)) {
            notice = "That handoff package is missing a valid transfer token."
            return false
        }
        if (!pkg.token.isActive()) {
            notice = "That transfer token has expired. Ask the other device for a fresh handoff."
            return false
        }
        if (pkg.device.id == device.id) {
            notice = "This handoff came from this same device."
            return false
        }
        applySnapshot(pkg.snapshot)
        linkedDevices = ecosystem.link(pkg.device)
        handoffCount = ecosystem.recordHandoff()
        notice = "Resumed from ${pkg.device.name}: ${pkg.snapshot.memories.size} memories, " +
            "${pkg.snapshot.spaces.size} Spaces."
        return true
    }

    fun unlinkDevice(id: String) {
        linkedDevices = ecosystem.unlink(id)
    }

    private fun applySnapshot(snapshot: OriginSnapshot) {
        messages = snapshot.messages
        memories = snapshot.memories
        spaces = snapshot.spaces
        store.saveMessages(messages)
        store.saveMemories(memories)
        store.saveSpaces(spaces)
    }

    // -- Membership identity -------------------------------------------------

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

    // -- Portability ---------------------------------------------------------

    fun exportJson(): String = store.exportJson(messages, memories, spaces)

    fun importJson(raw: String) {
        runCatching { store.importJson(raw) }
            .onSuccess { snapshot ->
                applySnapshot(snapshot)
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
