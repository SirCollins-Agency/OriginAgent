package com.origin.agent.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Local-first in-memory store for v1.0.0 foundation.
 * No network, no hidden collection. Persistence is a future adapter (SQLite) behind this boundary.
 */
class OriginStore {
    var onboarded by mutableStateOf(false)
    var userName by mutableStateOf("")
    var mode by mutableStateOf("Guest") // Guest | Membership
    var themeMode by mutableStateOf("System") // System | Light | Dark
    var dynamicColor by mutableStateOf(false)

    val messages = mutableStateListOf(
        ChatMessage(
            role = Role.AGENT,
            content = "Hello. I’m Origin — your universal adaptive agent.\n\nThis is a local-first foundation: your work stays on your device, and you stay in control. Ask me to plan, write, organize, or explore what Origin can become."
        )
    )
    val savedMessages = mutableStateListOf<ChatMessage>()

    val spaces = mutableStateListOf<SpaceItem>().also { it.addAll(OriginCatalog.starterSpaces) }
    val projects = mutableStateListOf<ProjectItem>().also { it.addAll(OriginCatalog.starterProjects) }
    val library = mutableStateListOf<LibraryItem>().also { it.addAll(OriginCatalog.starterLibrary) }

    var localOnly by mutableStateOf(true)
    var analyticsEnabled by mutableStateOf(false)
    var proactiveSuggestions by mutableStateOf(false)

    // Ring 3 — OFIS (Origin Floating Interface System)
    var floatingBubbleEnabled by mutableStateOf(true)
    var floatingQuickActions by mutableStateOf(true)
    var floatingNotifications by mutableStateOf(true)
    var floatingVoice by mutableStateOf(false) // explicit opt-in only
    var reduceMotion by mutableStateOf(false)
    var floatingMiniAgentOpen by mutableStateOf(false)
    var floatingDockSide by mutableStateOf("right")

    val displayName: String get() = userName.ifBlank { "there" }

    fun clearConversation() {
        messages.clear()
        messages.add(ChatMessage(role = Role.AGENT, content = "Conversation cleared. I’m here when you’re ready."))
    }

    fun clearMemoryNotes() {
        library.removeAll { it.kind.equals("Memory", true) }
        savedMessages.clear()
        messages.forEachIndexed { i, m -> if (m.saved) messages[i] = m.copy(saved = false) }
    }

    fun resetLocalData() {
        messages.clear(); savedMessages.clear()
        spaces.clear(); spaces.addAll(OriginCatalog.starterSpaces)
        projects.clear(); projects.addAll(OriginCatalog.starterProjects)
        library.clear(); library.addAll(OriginCatalog.starterLibrary)
        userName = ""; mode = "Guest"; themeMode = "System"; dynamicColor = false
        localOnly = true; analyticsEnabled = false; proactiveSuggestions = false; onboarded = false
        floatingBubbleEnabled = true; floatingQuickActions = true; floatingNotifications = true; floatingVoice = false; reduceMotion = false; floatingMiniAgentOpen = false; floatingDockSide = "right" 
        messages.add(ChatMessage(role = Role.AGENT, content = "Hello. I’m Origin — your universal adaptive agent.\n\nThis is a local-first foundation: your work stays on your device, and you stay in control. Ask me to plan, write, organize, or explore what Origin can become."))
    }

    fun sendUserMessage(text: String): ChatMessage {
        val msg = ChatMessage(role = Role.USER, content = text.trim())
        messages.add(msg)
        return msg
    }

    fun addAgentReply(text: String): ChatMessage {
        val msg = ChatMessage(role = Role.AGENT, content = text)
        messages.add(msg)
        return msg
    }

    fun updateMessage(id: String, newContent: String) {
        val idx = messages.indexOfFirst { it.id == id }
        if (idx >= 0) messages[idx] = messages[idx].copy(content = newContent.trim(), edited = true)
        val sidx = savedMessages.indexOfFirst { it.id == id }
        if (sidx >= 0) savedMessages[sidx] = savedMessages[sidx].copy(content = newContent.trim(), edited = true)
    }

    fun toggleSave(id: String) {
        val idx = messages.indexOfFirst { it.id == id }
        if (idx >= 0) {
            val nowSaved = !messages[idx].saved
            messages[idx] = messages[idx].copy(saved = nowSaved)
            val existing = savedMessages.indexOfFirst { it.id == id }
            if (nowSaved && existing < 0) savedMessages.add(0, messages[idx])
            if (!nowSaved && existing >= 0) savedMessages.removeAt(existing)
        }
    }

    fun addSpace(name: String, description: String, type: String) {
        if (name.isNotBlank()) spaces.add(0, SpaceItem(name = name.trim(), description = description.trim().ifBlank { "A new space." }, type = type))
    }
    fun addProject(name: String, goal: String) {
        if (name.isNotBlank()) projects.add(0, ProjectItem(name = name.trim(), goal = goal.trim().ifBlank { "A new project." }))
    }
    fun addLibraryItem(title: String, kind: String, note: String) {
        if (title.isNotBlank()) library.add(0, LibraryItem(title = title.trim(), kind = kind, note = note.trim()))
    }

    fun generateReply(userText: String): String {
        val l = userText.lowercase().trim()
        return when {
            l.startsWith("remember ") || l.startsWith("remember:") -> {
                val note = userText.substringAfter(":").ifBlank { userText.removePrefix("remember ").removePrefix("Remember ") }.trim()
                val item = LibraryItem(title = "Memory note", kind = "Memory", note = note)
                library.add(0, item)
                "Noted and saved locally to your Library as a memory note:\n\n“$note”\n\nYou stay in control — you can review or remove it anytime in Library."
            }
            l.contains("what can you do") || l.contains("capabilities") -> {
                "In this foundation I can help you:\n\n• Plan and break down work into clear steps\n• Draft and refine writing\n• Organize Spaces, Projects, and Library items\n• Capture memory notes you explicitly ask me to remember\n• Guide you through Origin’s modules and next actions\n\nI’m local-first in this build (no mandatory cloud). Model/runtime execution plugs in next via the Model Hub adapter contracts."
            }
            l.contains("plan my day") -> "Here’s a simple, calm plan for today:\n\n1. Pick one meaningful outcome (the thing that matters most).\n2. Do a 25–45 minute focused block on it.\n3. Handle one small admin task you’ve been avoiding.\n4. Take a real break — step away for 10 minutes.\n5. Close the day by capturing one note: what moved forward.\n\nWant me to turn this into a Project with tasks?"
            l.contains("project plan") || l.contains("create a new project") -> {
                val p = ProjectItem(name = "New plan", goal = "Define the goal, milestones, and next actions.")
                projects.add(0, p)
                "I created a new Project called “${p.name}”.\n\nSuggested next steps:\n• Name the outcome you want\n• Add 3 milestones\n• Define the very next action\n\nOpen Projects to refine it."
            }
            l.contains("space") -> "Spaces are contextual environments for people, activities, and capabilities. They hold context without forcing complexity.\n\nYou already have: ${spaces.joinToString { it.name }}. You can create more in Spaces."
            l.contains("project") -> "Projects are goal-oriented bodies of work — outcomes, plans, files, and context in one place. They don’t require Git, but Git can integrate when needed.\n\nOpen Projects to see and create them."
            l.contains("library") -> "Library holds reusable knowledge: notes, references, templates, and memory notes you trust. I use what you save here when you ask me to.\n\nOpen Library to review items."
            l.contains("model") || l.contains("runtime") || l.contains("hugging") || l.contains("gguf") -> "Model Hub manages models and runtimes through replaceable adapters. It’s designed for local, remote, and hybrid intelligence (GGUF and other formats, Hugging Face-compatible sources, capability-based selection).\n\nModel availability is never confused with runtime compatibility. This build ships the hub foundation; real runtime execution wiring comes next."
            l.contains("trust") || l.contains("privacy") || l.contains("permission") -> "Origin Trust keeps you in control:\n\n• Local-first by default\n• Least privilege, explicit authorization\n• Inspectable actions and no hidden data collection\n• High-impact actions require approval\n\nOpen Trust & Permissions to review controls."
            l.contains("hello") || l.contains("hi") -> "Hello, ${displayName}. I’m here — calm, capable, and ready to help."
            l.contains("help") -> "Tell me what you’re trying to accomplish. I can plan it, draft it, organize it, or break it into next actions. You can also tap a suggestion below to get started."
            else -> "I hear you.\n\n“$userText”\n\nA useful next step: tell me the outcome you want, any constraints (time, device, privacy), and I’ll propose a clear plan. You can also save this as a note or turn it into a Project."
        }
    }
}
