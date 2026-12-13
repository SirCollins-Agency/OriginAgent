package io.originlabs.originagent.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.originlabs.originagent.core.Memory
import io.originlabs.originagent.ui.OriginViewModel
import io.originlabs.originagent.ui.components.EmptyState
import io.originlabs.originagent.ui.components.GhostAction
import io.originlabs.originagent.ui.components.GlassCard
import io.originlabs.originagent.ui.components.GradientAction
import io.originlabs.originagent.ui.components.IconTile
import io.originlabs.originagent.ui.components.Pressable
import io.originlabs.originagent.ui.components.StatusPill
import io.originlabs.originagent.ui.icons.OriginIcons
import io.originlabs.originagent.ui.theme.ODL
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun LibraryScreen(viewModel: OriginViewModel) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var spaceFilter by remember { mutableStateOf<String?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    stream.write(viewModel.exportJson().toByteArray())
                }
                viewModel.note("Backup exported.")
            }.onFailure { viewModel.note("Could not write the backup.") }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
            runCatching {
                val raw = context.contentResolver.openInputStream(uri)
                    ?.bufferedReader()
                    ?.use { it.readText() }
                if (raw != null) viewModel.importJson(raw)
            }.onFailure { viewModel.note("Could not read that file.") }
        }
    }

    val filtered = viewModel.memories
        .filter { memory -> spaceFilter == null || memory.spaceId == spaceFilter }
        .filter { memory ->
            query.isBlank() || memory.text.contains(query.trim(), ignoreCase = true)
        }
        .sortedByDescending { it.at }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 124.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column {
                Text(
                    text = "DURABLE CONTEXT",
                    style = MaterialTheme.typography.labelSmall,
                    color = ODL.TextMuted,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Library",
                    style = MaterialTheme.typography.displaySmall,
                    color = ODL.Text,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Everything you have chosen to keep. Searchable, local and portable.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ODL.TextSecondary,
                )
            }
        }

        item {
            OriginField(
                value = query,
                onValueChange = { query = it },
                label = "Search memory",
                placeholder = "launch, research, Friday…",
                leadingIcon = OriginIcons.Search,
                trailingIcon = if (query.isNotEmpty()) {
                    {
                        Icon(
                            imageVector = OriginIcons.X,
                            contentDescription = "Clear search",
                            tint = ODL.TextMuted,
                            modifier = Modifier
                                .padding(end = 12.dp)
                                .size(16.dp)
                                .clickable { query = "" },
                        )
                    }
                } else {
                    null
                },
            )
        }

        item {
            GlassCard(contentPadding = 18.dp) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        StatusPill("${viewModel.memories.size} memories", color = ODL.Mint)
                        Spacer(Modifier.weight(1f))
                        StatusPill("Local", color = ODL.Sky)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Export a JSON backup or restore one. Import replaces the current local snapshot.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ODL.TextMuted,
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        GradientAction(
                            text = "Export",
                            onClick = { exportLauncher.launch("origin-agent-backup.json") },
                            icon = OriginIcons.Download,
                            modifier = Modifier.weight(1f),
                        )
                        GhostAction(
                            text = "Import",
                            onClick = {
                                importLauncher.launch(arrayOf("application/json", "text/*"))
                            },
                            icon = OriginIcons.Upload,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        if (viewModel.spaces.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                ) {
                    FilterChip(
                        label = "All",
                        selected = spaceFilter == null,
                        onClick = { spaceFilter = null },
                    )
                    viewModel.spaces.forEach { space ->
                        Spacer(Modifier.width(8.dp))
                        FilterChip(
                            label = space.name,
                            selected = spaceFilter == space.id,
                            onClick = {
                                spaceFilter = if (spaceFilter == space.id) null else space.id
                            },
                        )
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyState(
                    icon = if (query.isBlank()) OriginIcons.Library else OriginIcons.Search,
                    title = if (query.isBlank()) "Nothing in the Library yet" else "No matches",
                    body = if (query.isBlank()) {
                        "Keep a memory from the Agent or a Space and it will appear here."
                    } else {
                        "No memory contains \"$query\". Try a shorter phrase."
                    },
                    modifier = Modifier.padding(top = 48.dp),
                )
            }
        } else {
            items(filtered, key = { it.id }) { memory ->
                MemoryRow(
                    memory = memory,
                    spaceName = viewModel.spaceName(memory.spaceId),
                    onDelete = { viewModel.deleteMemory(memory.id) },
                )
            }
        }
    }
}

@Composable
private fun MemoryRow(memory: Memory, spaceName: String?, onDelete: () -> Unit) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        contentPadding = 18.dp,
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconTile(
                    icon = OriginIcons.Database,
                    tint = if (spaceName != null) ODL.Violet else ODL.Mint,
                    size = 28.dp,
                    iconSize = 13.dp,
                    radius = 9.dp,
                )
                Spacer(Modifier.width(9.dp))
                if (spaceName != null) {
                    Text(
                        text = spaceName.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = ODL.Violet,
                        modifier = Modifier
                            .clip(RoundedCornerShape(7.dp))
                            .background(ODL.Violet.copy(alpha = 0.10f))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = formatDate(memory.at),
                    style = MaterialTheme.typography.labelSmall,
                    color = ODL.TextMuted,
                )
                Spacer(Modifier.weight(1f))
                Pressable(
                    onClick = onDelete,
                    modifier = Modifier
                        .clip(CircleShape)
                        .padding(5.dp),
                ) {
                    Icon(
                        imageVector = OriginIcons.Trash2,
                        contentDescription = "Delete memory",
                        tint = ODL.TextMuted,
                        modifier = Modifier.size(15.dp),
                    )
                }
            }
            Spacer(Modifier.height(7.dp))
            Text(
                text = memory.text,
                style = MaterialTheme.typography.bodyMedium,
                color = ODL.Text,
                maxLines = 5,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun FilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Pressable(
        onClick = onClick,
        modifier = Modifier
            .clip(CircleShape)
            .background(
                if (selected) ODL.Mint.copy(alpha = 0.12f) else ODL.SurfaceRaised.copy(alpha = 0.7f),
            )
            .border(
                1.dp,
                if (selected) ODL.Mint.copy(alpha = 0.30f) else ODL.LineSoft,
                CircleShape,
            ),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) ODL.Mint else ODL.TextSecondary,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
        )
    }
}

private fun formatDate(at: Long): String {
    if (at <= 0L) return "—"
    return DateTimeFormatter.ofPattern("d MMM · HH:mm")
        .withZone(ZoneId.systemDefault())
        .format(Instant.ofEpochMilli(at))
}
