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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.outlined.BookmarkAdded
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.origin.agent.data.OriginCatalog
import com.origin.agent.data.Role
import com.origin.agent.ui.LocalOriginStore

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InteractionScreen(
    onOpenExplore: () -> Unit,
    onOpenModels: () -> Unit,
    onOpenCustomize: () -> Unit,
    onOpenLibrary: () -> Unit,
) {
    val store = LocalOriginStore.current
    val context = LocalContext.current
    var input by remember { mutableStateOf("") }
    var editingId by remember { mutableStateOf<String?>(null) }
    var editingText by remember { mutableStateOf("") }
    var selectedId by remember { mutableStateOf<String?>(null) }
    var status by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()

    fun copyText(text: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("Origin message", text))
        status = "Copied to clipboard"
    }

    fun send(text: String) {
        val t = text.trim()
        if (t.isEmpty()) return
        store.sendUserMessage(t)
        store.addAgentReply(store.generateReply(t))
        input = ""
        selectedId = null
        status = null
    }

    LaunchedEffect(store.messages.size) {
        if (store.messages.isNotEmpty()) listState.animateScrollToItem(store.messages.lastIndex)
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
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                }
                Spacer(Modifier.size(12.dp))
                Column {
                    Text("Origin", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    Text(
                        "Local-first • ${store.mode} Mode",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            AssistChip(onClick = onOpenExplore, label = { Text("Explore") }, leadingIcon = { Icon(Icons.Outlined.Explore, null, Modifier.size(18.dp)) })
        }

        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AssistChip(onClick = onOpenModels, label = { Text("Models") }, leadingIcon = { Icon(Icons.Outlined.Hub, null, Modifier.size(18.dp)) })
            AssistChip(onClick = onOpenLibrary, label = { Text("Library") }, leadingIcon = { Icon(Icons.Outlined.LocalLibrary, null, Modifier.size(18.dp)) })
            AssistChip(onClick = onOpenCustomize, label = { Text("Customize") }, leadingIcon = { Icon(Icons.Outlined.Tune, null, Modifier.size(18.dp)) })
        }

        Spacer(Modifier.height(10.dp))

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (store.messages.size <= 1) {
                item {
                    Column(modifier = Modifier.padding(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            "Hello, ${store.displayName}.",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "How can I help you accomplish something meaningful today?",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OriginCatalog.suggestedPrompts.forEach { prompt ->
                                AssistChip(onClick = { send(prompt) }, label = { Text(prompt) })
                            }
                        }
                    }
                }
            }

            items(store.messages, key = { it.id }) { msg ->
                val isUser = msg.role == Role.USER
                val isSelected = selectedId == msg.id
                val isEditing = editingId == msg.id
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
                ) {
                    if (!isUser) {
                        Text("Origin", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(start = 6.dp, bottom = 4.dp))
                    }
                    Card(
                        modifier = Modifier
                            .widthIn(max = 560.dp)
                            .fillMaxWidth(0.92f)
                            .animateContentSize()
                            .clickable { selectedId = if (isSelected) null else msg.id },
                        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = if (isUser) 20.dp else 6.dp, bottomEnd = if (isUser) 6.dp else 20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isUser) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                        )
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            if (isEditing) {
                                OutlinedTextField(value = editingText, onValueChange = { editingText = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Edit message") }, minLines = 2, shape = RoundedCornerShape(14.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    TextButton(onClick = {
                                        if (editingText.trim().isNotEmpty()) { store.updateMessage(msg.id, editingText); status = "Message edited" }
                                        editingId = null; editingText = ""
                                    }) { Icon(Icons.Outlined.Check, null, Modifier.size(16.dp)); Spacer(Modifier.size(4.dp)); Text("Save") }
                                    TextButton(onClick = { editingId = null; editingText = "" }) { Icon(Icons.Outlined.Close, null, Modifier.size(16.dp)); Spacer(Modifier.size(4.dp)); Text("Cancel") }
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
                                        listOfNotNull(if (msg.edited) "edited" else null, if (msg.saved) "saved to library" else null).joinToString(" • "),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                    AnimatedVisibility(visible = isSelected && !isEditing) {
                        Row(modifier = Modifier.padding(top = 4.dp, start = 4.dp, end = 4.dp), horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (isUser) {
                                ActionPill("Edit", Icons.Outlined.Edit) { editingId = msg.id; editingText = msg.content }
                                ActionPill("Copy", Icons.Outlined.ContentCopy) { copyText(msg.content) }
                                ActionPill(if (msg.saved) "Saved" else "Save", if (msg.saved) Icons.Outlined.BookmarkAdded else Icons.Outlined.BookmarkAdd) { store.toggleSave(msg.id); status = if (msg.saved) "Removed from library" else "Saved to library" }
                                ActionPill("Resend", Icons.Outlined.Refresh) { send(msg.content); status = "Resent" }
                            } else {
                                ActionPill("Copy", Icons.Outlined.ContentCopy) { copyText(msg.content) }
                                ActionPill(if (msg.saved) "Saved" else "Save", if (msg.saved) Icons.Outlined.BookmarkAdded else Icons.Outlined.BookmarkAdd) { store.toggleSave(msg.id); status = if (msg.saved) "Removed from library" else "Saved to library" }
                            }
                        }
                    }
                }
            }
        }

        if (status != null) {
            Text(status!!, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 4.dp, start = 6.dp))
        }

        Spacer(Modifier.height(8.dp))
        Surface(shape = RoundedCornerShape(28.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Ask Origin anything…") },
                    shape = RoundedCornerShape(20.dp),
                    minLines = 1,
                    maxLines = 5
                )
                FilledIconButton(onClick = { send(input) }, enabled = input.trim().isNotEmpty()) {
                    Icon(Icons.Outlined.Send, contentDescription = "Send")
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            "Tap a message for actions. Local-first foundation — your data stays on this device.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 8.dp, bottom = 2.dp)
        )
    }
}

@Composable
private fun ActionPill(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    TextButton(onClick = onClick) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.size(4.dp))
        Text(label, style = MaterialTheme.typography.labelMedium)
    }
}
