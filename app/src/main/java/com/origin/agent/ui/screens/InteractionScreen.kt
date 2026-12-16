package com.origin.agent.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.LocalLibrary
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.origin.agent.R
import java.util.UUID

private enum class Role { USER, AGENT }

private data class ChatMsg(
    val id: String = UUID.randomUUID().toString(),
    val role: Role,
    val content: String,
    val saved: Boolean = false,
    val edited: Boolean = false,
)

@Composable
fun InteractionScreen(
    onOpenExplore: () -> Unit,
    onOpenModels: () -> Unit,
    onOpenCustomize: () -> Unit,
    onOpenLibrary: () -> Unit,
) {
    val context = LocalContext.current
    val messages = remember {
        mutableStateListOf(
            ChatMsg(
                role = Role.AGENT,
                content = "Hello. I’m Origin — your universal adaptive agent.\n\nThis v0.0.1 foundation is local-first and built to grow with you. Ask me anything, or open Explore to navigate modules."
            )
        )
    }
    val savedMessages = remember { mutableStateListOf<ChatMsg>() }
    var input by remember { mutableStateOf("") }
    var editingId by remember { mutableStateOf<String?>(null) }
    var editingText by remember { mutableStateOf("") }
    var selectedId by remember { mutableStateOf<String?>(null) }
    var status by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()

    fun copyText(text: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("Origin message", text))
        status = "Copied"
    }

    fun generateReply(userText: String): String {
        val l = userText.lowercase()
        return when {
            l.startsWith("remember ") -> {
                val note = userText.removePrefix("remember ").removePrefix("Remember ").trim()
                "Saved to local memory: “$note”. (Memory is local to this session in v0.0.1; persistent Origin Memory lands in Ring 1.)"
            }
            l.contains("explore") -> "Explore is your unified hub. It brings together Spaces, Projects, Folders, Library, Files, Connect, Skills, Workflow, Media, Remote, and more — while keeping each concept distinct."
            l.contains("space") -> "Spaces are context and ownership boundaries. They can hold identity, membership, resources, and AI context without forcing unnecessary complexity."
            l.contains("project") -> "Projects are sustained work environments for goals, files, plans, tasks, and context. They don’t require Git, but Git can integrate when needed."
            l.contains("model") || l.contains("qvac") || l.contains("runtime") -> "Model Hub manages models and runtimes. The foundation is adapter-based: QVAC is the planned local-first AI runtime/capability integration (text, embeddings, RAG, speech, multimodal) behind replaceable contracts."
            l.contains("trust") || l.contains("privacy") || l.contains("permission") -> "Origin Trust keeps you in control: local-first by default, least privilege, explicit authorization, inspectable actions, and no hidden data collection. High-impact actions require approval."
            l.contains("hello") || l.contains("hi") -> "Hello. I’m here — calm, capable, and ready to help you accomplish something meaningful."
            l.contains("help") -> "I can help you plan, write, organize, learn, and build. Try: “Create a project plan”, “Remember I prefer concise answers”, or open Explore to navigate modules."
            else -> "I’m with you.\n\nYou said: “$userText”\n\nIn this v0.0.1 foundation I can respond locally, help you organize work, and capture memory notes. Next rings connect this same interface to real model runtimes (including QVAC adapters), tools, memory, and workflows — while keeping you in control."
        }
    }

    fun send(text: String) {
        val t = text.trim()
        if (t.isEmpty()) return
        messages.add(ChatMsg(role = Role.USER, content = t))
        messages.add(ChatMsg(role = Role.AGENT, content = generateReply(t)))
        input = ""
        selectedId = null
        status = null
    }

    fun resend(msg: ChatMsg) {
        send(msg.content)
        status = "Resent"
    }

    fun saveMessage(msg: ChatMsg) {
        val idx = messages.indexOfFirst { it.id == msg.id }
        if (idx >= 0) messages[idx] = messages[idx].copy(saved = true)
        if (savedMessages.none { it.id == msg.id }) savedMessages.add(0, msg.copy(saved = true))
        status = "Saved"
    }

    fun startEdit(msg: ChatMsg) {
        editingId = msg.id
        editingText = msg.content
        selectedId = msg.id
    }

    fun commitEdit() {
        val id = editingId ?: return
        val idx = messages.indexOfFirst { it.id == id }
        if (idx >= 0 && editingText.trim().isNotEmpty()) {
            messages[idx] = messages[idx].copy(content = editingText.trim(), edited = true)
            status = "Edited"
        }
        editingId = null
        editingText = ""
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                }
                Spacer(Modifier.size(12.dp))
                Column {
                    Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    Text("Local-first foundation • Guest Mode", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            AssistChip(onClick = onOpenExplore, label = { Text("Explore") }, leadingIcon = { Icon(Icons.Outlined.Explore, null) })
        }

        Spacer(Modifier.height(10.dp))

        // Quick actions
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AssistChip(onClick = onOpenModels, label = { Text("Models") }, leadingIcon = { Icon(Icons.Outlined.Hub, null) })
            AssistChip(onClick = onOpenLibrary, label = { Text("Library") }, leadingIcon = { Icon(Icons.Outlined.LocalLibrary, null) })
            AssistChip(onClick = onOpenCustomize, label = { Text("Customize") }, leadingIcon = { Icon(Icons.Outlined.Tune, null) })
        }

        Spacer(Modifier.height(10.dp))

        // Messages
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                val isUser = msg.role == Role.USER
                val isSelected = selectedId == msg.id
                val isEditing = editingId == msg.id
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
                ) {
                    if (!isUser) {
                        Text(
                            "Origin",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
                        )
                    }
                    Card(
                        modifier = Modifier
                            .widthIn(max = 520.dp)
                            .fillMaxWidth(0.9f)
                            .animateContentSize()
                            .clickable { selectedId = if (isSelected) null else msg.id },
                        shape = RoundedCornerShape(
                            topStart = 20.dp,
                            topEnd = 20.dp,
                            bottomStart = if (isUser) 20.dp else 6.dp,
                            bottomEnd = if (isUser) 6.dp else 20.dp
                        ),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isUser) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                        )
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            if (isEditing) {
                                OutlinedTextField(
                                    value = editingText,
                                    onValueChange = { editingText = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text("Edit message") },
                                    shape = RoundedCornerShape(14.dp),
                                    minLines = 2
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    TextButton(onClick = { commitEdit() }) { Icon(Icons.Outlined.Check, null); Spacer(Modifier.size(4.dp)); Text("Save edit") }
                                    TextButton(onClick = { editingId = null; editingText = "" }) { Icon(Icons.Outlined.Close, null); Spacer(Modifier.size(4.dp)); Text("Cancel") }
                                }
                            } else {
                                Text(
                                    text = msg.content,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = if (isUser) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                )
                                if (msg.edited || msg.saved) {
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = listOfNotNull(if (msg.edited) "edited" else null, if (msg.saved) "saved" else null).joinToString(" • "),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    // Inline actions
                    AnimatedVisibility(visible = isSelected && !isEditing) {
                        Row(
                            modifier = Modifier.padding(top = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isUser) {
                                ActionPill("Edit", Icons.Outlined.Edit) { startEdit(msg) }
                                ActionPill("Copy", Icons.Outlined.ContentCopy) { copyText(msg.content) }
                                ActionPill("Save", Icons.Outlined.BookmarkAdd) { saveMessage(msg) }
                                ActionPill("Resend", Icons.Outlined.Refresh) { resend(msg) }
                            } else {
                                ActionPill("Copy", Icons.Outlined.ContentCopy) { copyText(msg.content) }
                                ActionPill("Save", Icons.Outlined.BookmarkAdd) { saveMessage(msg) }
                            }
                        }
                    }
                }
            }
        }

        if (status != null) {
            Text(
                status!!,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 4.dp, start = 4.dp)
            )
        }

        Spacer(Modifier.height(8.dp))

        // Composer
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            shadowElevation = 0.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text(stringResource(R.string.interaction_input_hint)) },
                    shape = RoundedCornerShape(20.dp),
                    minLines = 1,
                    maxLines = 5
                )
                FilledIconButton(
                    onClick = { send(input) },
                    enabled = input.trim().isNotEmpty()
                ) {
                    Icon(Icons.Outlined.Send, contentDescription = "Send")
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            "Tap a message for inline actions. Local-first foundation.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 8.dp)
        )
    }
}

@Composable
private fun ActionPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    TextButton(onClick = onClick) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.size(4.dp))
        Text(label, style = MaterialTheme.typography.labelMedium)
    }
}
