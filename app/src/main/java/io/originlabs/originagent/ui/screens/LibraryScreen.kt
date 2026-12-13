package io.originlabs.originagent.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.originlabs.originagent.core.Folder
import io.originlabs.originagent.core.LibraryItem
import io.originlabs.originagent.core.Memory
import io.originlabs.originagent.ui.OriginViewModel
import io.originlabs.originagent.ui.components.EmptyState
import io.originlabs.originagent.ui.components.GhostAction
import io.originlabs.originagent.ui.components.GlassCard
import io.originlabs.originagent.ui.components.GradientAction
import io.originlabs.originagent.ui.components.IconTile
import io.originlabs.originagent.ui.components.OriginIconButton
import io.originlabs.originagent.ui.components.OriginSegmented
import io.originlabs.originagent.ui.components.Pressable
import io.originlabs.originagent.ui.components.StatusPill
import io.originlabs.originagent.ui.icons.OriginIcons
import io.originlabs.originagent.ui.theme.ODL
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private const val NO_FOLDER = "__unfiled__"
private const val PREVIEW_CHARS = 20_000

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(viewModel: OriginViewModel) {
    val context = LocalContext.current
    var mode by rememberSaveable { mutableIntStateOf(0) }
    var query by remember { mutableStateOf("") }
    var spaceFilter by remember { mutableStateOf<String?>(null) }
    var folderFilter by remember { mutableStateOf<String?>(null) }
    var openItemId by remember { mutableStateOf<String?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    stream.write(viewModel.exportJson().toByteArray())
                }
                viewModel.note("Backup exported with memory, files and Spaces.")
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

    val documentLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
            viewModel.importDocument(uri)
        }
    }

    val term = query.trim()
    val filteredMemories = viewModel.memories
        .filter { memory -> spaceFilter == null || memory.spaceId == spaceFilter }
        .filter { memory -> term.isBlank() || memory.text.contains(term, ignoreCase = true) }
        .sortedByDescending { it.at }

    val filteredItems = viewModel.items
        .filter { item -> spaceFilter == null || item.spaceId == spaceFilter }
        .filter { item ->
            folderFilter == null ||
                if (folderFilter == NO_FOLDER) item.folderId == null else item.folderId == folderFilter
        }
        .filter { item ->
            term.isBlank() ||
                item.title.contains(term, ignoreCase = true) ||
                item.body.contains(term, ignoreCase = true) ||
                item.source.contains(term, ignoreCase = true)
        }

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
                    text = "Memory and the files you bring. Read on this device, searchable and portable.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ODL.TextSecondary,
                )
            }
        }

        item {
            OriginSegmented(
                options = listOf("Memory", "Files"),
                selected = mode,
                onSelect = { mode = it },
            )
        }

        item {
            OriginField(
                value = query,
                onValueChange = { query = it },
                label = if (mode == 0) "Search memory" else "Search files",
                placeholder = if (mode == 0) {
                    "launch, research, Friday…"
                } else {
                    "title, page text, filename…"
                },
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

        if (mode == 0) {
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
                            text = "Back up everything, including files, to one JSON snapshot. " +
                                "Import replaces the current local workspace.",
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
        } else {
            item {
                GlassCard(contentPadding = 18.dp) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconTile(
                                icon = OriginIcons.Paperclip,
                                tint = ODL.Sky,
                                size = 38.dp,
                                iconSize = 17.dp,
                                radius = 13.dp,
                            )
                            Spacer(Modifier.width(11.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = "Bring your own files",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ODL.Text,
                                )
                                Text(
                                    text = "Markdown · plain text · PDF",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ODL.TextMuted,
                                )
                            }
                            StatusPill("${viewModel.items.size} kept", color = ODL.Mint)
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "Origin extracts the text on this device, keeps the original " +
                                "untouched and adds no cloud step. Scanned PDFs are catalogued " +
                                "but need selectable text to be read.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ODL.TextMuted,
                        )
                        Spacer(Modifier.height(14.dp))
                        GradientAction(
                            text = if (viewModel.importing) "Reading file…" else "Add a file",
                            onClick = { documentLauncher.launch(arrayOf("*/*")) },
                            enabled = !viewModel.importing,
                            icon = OriginIcons.Paperclip,
                            modifier = Modifier.fillMaxWidth(),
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
                        label = "All Spaces",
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

        if (mode == 1 && viewModel.folders.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                ) {
                    FilterChip(
                        label = "All folders",
                        selected = folderFilter == null,
                        onClick = { folderFilter = null },
                    )
                    Spacer(Modifier.width(8.dp))
                    FilterChip(
                        label = "Unfiled",
                        selected = folderFilter == NO_FOLDER,
                        onClick = {
                            folderFilter = if (folderFilter == NO_FOLDER) null else NO_FOLDER
                        },
                    )
                    viewModel.folders.forEach { folder ->
                        Spacer(Modifier.width(8.dp))
                        FilterChip(
                            label = folder.name,
                            selected = folderFilter == folder.id,
                            onClick = {
                                folderFilter = if (folderFilter == folder.id) null else folder.id
                            },
                        )
                    }
                }
            }
        }

        if (mode == 0) {
            if (filteredMemories.isEmpty()) {
                item {
                    EmptyState(
                        icon = if (query.isBlank()) OriginIcons.Library else OriginIcons.Search,
                        title = if (query.isBlank()) "Nothing in Memory yet" else "No matches",
                        body = if (query.isBlank()) {
                            "Keep a memory from the Agent or a Space and it will appear here."
                        } else {
                            "No memory contains \"$query\". Try a shorter phrase."
                        },
                        modifier = Modifier.padding(top = 40.dp),
                    )
                }
            } else {
                items(filteredMemories, key = { "memory-${it.id}" }) { memory ->
                    MemoryRow(
                        memory = memory,
                        spaceName = viewModel.spaceName(memory.spaceId),
                        onDelete = { viewModel.deleteMemory(memory.id) },
                    )
                }
            }
        } else {
            if (filteredItems.isEmpty()) {
                item {
                    EmptyState(
                        icon = if (query.isBlank()) OriginIcons.BookOpen else OriginIcons.Search,
                        title = if (query.isBlank()) "No files yet" else "No matches",
                        body = if (query.isBlank()) {
                            "Add a Markdown, text or PDF file. Origin reads it here, so it stays " +
                                "searchable, available to the agent and portable in a backup."
                        } else {
                            "No file matches \"$query\". Search inside page text, a title or a filename."
                        },
                        modifier = Modifier.padding(top = 40.dp),
                    )
                }
            } else {
                items(filteredItems, key = { "item-${it.id}" }) { item ->
                    DocumentRow(
                        item = item,
                        spaceName = viewModel.spaceName(item.spaceId),
                        folderName = viewModel.folderName(item.folderId),
                        onOpen = { openItemId = item.id },
                        onDelete = { viewModel.deleteItem(item.id) },
                    )
                }
            }
        }
    }

    val openItem = openItemId?.let { id -> viewModel.items.firstOrNull { it.id == id } }
    if (openItem != null) {
        ModalBottomSheet(
            onDismissRequest = { openItemId = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = ODL.Surface,
            scrimColor = Color.Black.copy(alpha = 0.62f),
        ) {
            ItemDetail(
                item = openItem,
                folders = viewModel.folders,
                spaceName = viewModel.spaceName(openItem.spaceId),
                onTogglePin = { viewModel.togglePinned(openItem.id) },
                onMove = { folderId -> viewModel.moveItem(openItem.id, folderId) },
                onDelete = {
                    openItemId = null
                    viewModel.deleteItem(openItem.id)
                },
                onDismiss = { openItemId = null },
            )
        }
    }
}

@Composable
private fun DocumentRow(
    item: LibraryItem,
    spaceName: String?,
    folderName: String?,
    onOpen: () -> Unit,
    onDelete: () -> Unit,
) {
    Pressable(onClick = onOpen, modifier = Modifier.fillMaxWidth()) {
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            contentPadding = 18.dp,
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconTile(
                        icon = OriginIcons.BookOpen,
                        tint = ODL.Sky,
                        size = 28.dp,
                        iconSize = 13.dp,
                        radius = 9.dp,
                    )
                    Spacer(Modifier.width(9.dp))
                    if (item.pinned) {
                        StatusPill("Pinned", color = ODL.Amber)
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(
                        text = formatDate(item.at),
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
                            contentDescription = "Delete file",
                            tint = ODL.TextMuted,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = ODL.Text,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    text = item.body.replace('\n', ' ').replace(Regex("\\s+"), " "),
                    style = MaterialTheme.typography.bodySmall,
                    color = ODL.TextSecondary,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                ) {
                    StatusPill(item.format ?: "Note", color = ODL.Sky)
                    if (item.pages > 0) {
                        Spacer(Modifier.width(7.dp))
                        StatusPill("${item.pages} pages", color = ODL.Violet)
                    }
                    if (spaceName != null) {
                        Spacer(Modifier.width(7.dp))
                        StatusPill(spaceName, color = ODL.Mint)
                    }
                    if (folderName != null) {
                        Spacer(Modifier.width(7.dp))
                        StatusPill(folderName, color = ODL.Amber)
                    }
                }
            }
        }
    }
}

@Composable
private fun ItemDetail(
    item: LibraryItem,
    folders: List<Folder>,
    spaceName: String?,
    onTogglePin: () -> Unit,
    onMove: (String?) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    val preview = if (item.body.length > PREVIEW_CHARS) {
        item.body.take(PREVIEW_CHARS) +
            "\n\n[Preview ends here. ${item.body.length - PREVIEW_CHARS} more characters are stored.]"
    } else {
        item.body
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 6.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconTile(OriginIcons.BookOpen, ODL.Sky, size = 44.dp, iconSize = 20.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = ODL.Text,
                )
                Text(
                    text = buildString {
                        append(item.format ?: item.kind.name.lowercase().replaceFirstChar { it.uppercase() })
                        if (item.pages > 0) append(" \u00B7 ${item.pages} pages")
                        if (spaceName != null) append(" \u00B7 $spaceName")
                        append(" \u00B7 ${formatDate(item.at)}")
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = ODL.TextMuted,
                )
            }
            OriginIconButton(
                icon = OriginIcons.X,
                contentDescription = "Close",
                onClick = onDismiss,
                diameter = 36.dp,
                iconSize = 15.dp,
            )
        }

        Spacer(Modifier.height(14.dp))
        Text(
            text = item.source,
            style = MaterialTheme.typography.labelSmall,
            color = ODL.TextMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(12.dp))
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 340.dp),
            shape = RoundedCornerShape(18.dp),
            contentPadding = 16.dp,
        ) {
            Text(
                text = preview,
                style = MaterialTheme.typography.bodySmall,
                color = ODL.Text,
                modifier = Modifier.verticalScroll(rememberScrollState()),
            )
        }

        if (folders.isNotEmpty()) {
            Spacer(Modifier.height(16.dp))
            Text(
                text = "FOLDER",
                style = MaterialTheme.typography.labelSmall,
                color = ODL.TextMuted,
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
            ) {
                FilterChip(
                    label = "Unfiled",
                    selected = item.folderId == null,
                    onClick = { onMove(null) },
                )
                folders.forEach { folder ->
                    Spacer(Modifier.width(8.dp))
                    FilterChip(
                        label = folder.name,
                        selected = item.folderId == folder.id,
                        onClick = { onMove(folder.id) },
                    )
                }
            }
        }

        Spacer(Modifier.height(18.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GhostAction(
                text = if (item.pinned) "Unpin" else "Pin",
                onClick = onTogglePin,
                icon = OriginIcons.CheckCircle2,
                modifier = Modifier.weight(1f),
            )
            GhostAction(
                text = "Delete",
                onClick = onDelete,
                icon = OriginIcons.Trash2,
                modifier = Modifier.weight(1f),
            )
        }
        if (item.truncated) {
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Only the leading part of this document was kept. The original file is unchanged.",
                style = MaterialTheme.typography.labelSmall,
                color = ODL.Amber,
            )
        }
        Spacer(Modifier.height(36.dp))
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
