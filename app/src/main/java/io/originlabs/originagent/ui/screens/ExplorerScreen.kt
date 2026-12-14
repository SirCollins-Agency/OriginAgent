package io.originlabs.originagent.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.originlabs.originagent.core.Folder
import io.originlabs.originagent.core.LibraryItem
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

/**
 * Explorer is the shape of the workspace, not a second file manager.
 *
 * Every folder here is real: create, rename, delete and move are written to the
 * same repository the Library and Spaces read. Deleting a folder never deletes
 * an item; its contents move to Unfiled.
 */
@Composable
fun ExplorerScreen(viewModel: OriginViewModel) {
    var creating by remember { mutableStateOf(false) }
    var folderName by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf<Folder?>(null) }
    var deleting by remember { mutableStateOf<Folder?>(null) }
    var moving by remember { mutableStateOf<LibraryItem?>(null) }
    var filter by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) { viewModel.refreshWorkspaceFromDisk() }

    val visibleItems = viewModel.items.filter { item ->
        when (val key = filter) {
            null -> true
            "" -> item.folderId == null
            else -> item.folderId == key
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 124.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp),
    ) {
        item {
            Column {
                Text(
                    text = "EXPLORER",
                    style = MaterialTheme.typography.labelSmall,
                    color = ODL.Amber,
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    text = "The shape of your workspace",
                    style = MaterialTheme.typography.headlineMedium,
                    color = ODL.Text,
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    text = "Folders, files and notes in one place. Every change is local and immediate.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ODL.TextMuted,
                )
            }
        }

        item {
            GlassCard(contentPadding = 18.dp, glow = ODL.Amber) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconTile(OriginIcons.Folder, ODL.Amber, size = 38.dp, iconSize = 17.dp)
                    Spacer(Modifier.width(11.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = "${viewModel.folders.size} folders",
                            style = MaterialTheme.typography.titleMedium,
                            color = ODL.Text,
                        )
                        Text(
                            text = "${viewModel.items.size} items · " +
                                "${viewModel.items.count { it.folderId == null }} unfiled",
                            style = MaterialTheme.typography.labelSmall,
                            color = ODL.TextMuted,
                        )
                    }
                    GradientAction(
                        text = "New",
                        onClick = {
                            folderName = ""
                            creating = true
                        },
                        icon = OriginIcons.Plus,
                    )
                }
            }
        }

        item {
            Text(
                text = "FOLDERS",
                style = MaterialTheme.typography.labelSmall,
                color = ODL.TextMuted,
            )
        }

        if (viewModel.folders.isEmpty()) {
            item {
                EmptyState(
                    icon = OriginIcons.Folder,
                    title = "No folders yet",
                    body = "Create one to group notes, plans and imported documents without deleting anything.",
                )
            }
        } else {
            items(viewModel.folders, key = { it.id }) { folder ->
                FolderCard(
                    folder = folder,
                    count = viewModel.items.count { it.folderId == folder.id },
                    selected = filter == folder.id,
                    onOpen = { filter = if (filter == folder.id) null else folder.id },
                    onRename = {
                        editing = folder
                        folderName = folder.name
                    },
                    onDelete = { deleting = folder },
                )
            }
        }

        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                FilterChip(
                    label = "All",
                    selected = filter == null,
                    onClick = { filter = null },
                )
                FilterChip(
                    label = "Unfiled",
                    selected = filter == "",
                    onClick = { filter = "" },
                )
                viewModel.folders.forEach { folder ->
                    FilterChip(
                        label = folder.name,
                        selected = filter == folder.id,
                        onClick = { filter = folder.id },
                    )
                }
            }
        }

        item {
            Text(
                text = "ITEMS · ${visibleItems.size}",
                style = MaterialTheme.typography.labelSmall,
                color = ODL.TextMuted,
            )
        }

        if (visibleItems.isEmpty()) {
            item {
                EmptyState(
                    icon = OriginIcons.Box,
                    title = "Nothing here",
                    body = "Move an item into this folder from the list, or import a document from the Library.",
                )
            }
        } else {
            items(visibleItems, key = { "explorer-${it.id}" }) { item ->
                ExplorerItemCard(
                    item = item,
                    folder = viewModel.folderName(item.folderId),
                    onMove = { moving = item },
                )
            }
        }
    }

    if (creating) {
        NameDialog(
            title = "New folder",
            initial = folderName,
            confirm = "Create",
            onDismiss = { creating = false },
            onConfirm = {
                viewModel.addFolder(it)
                creating = false
            },
        )
    }

    editing?.let { folder ->
        NameDialog(
            title = "Rename folder",
            initial = folder.name,
            confirm = "Save",
            onDismiss = { editing = null },
            onConfirm = {
                viewModel.renameFolder(folder.id, it)
                editing = null
            },
        )
    }

    deleting?.let { folder ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("Delete ${folder.name}?") },
            text = {
                Text(
                    "The folder is removed. Its ${viewModel.items.count { it.folderId == folder.id }} " +
                        "items move to Unfiled; nothing is deleted.",
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteFolder(folder.id)
                        if (filter == folder.id) filter = null
                        deleting = null
                    },
                ) { Text("Delete folder", color = ODL.Rose) }
            },
            dismissButton = {
                TextButton(onClick = { deleting = null }) { Text("Cancel") }
            },
            containerColor = ODL.SurfaceRaised,
            titleContentColor = ODL.Text,
            textContentColor = ODL.TextSecondary,
        )
    }

    moving?.let { item ->
        AlertDialog(
            onDismissRequest = { moving = null },
            title = { Text("Move “${item.title.take(50)}”") },
            text = {
                Column(
                    Modifier
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                    MoveTarget(
                        label = "Unfiled",
                        selected = item.folderId == null,
                        onClick = {
                            viewModel.moveItem(item.id, null)
                            moving = null
                        },
                    )
                    viewModel.folders.forEach { folder ->
                        MoveTarget(
                            label = folder.name,
                            selected = item.folderId == folder.id,
                            onClick = {
                                viewModel.moveItem(item.id, folder.id)
                                moving = null
                            },
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { moving = null }) { Text("Close") }
            },
            containerColor = ODL.SurfaceRaised,
            titleContentColor = ODL.Text,
            textContentColor = ODL.TextSecondary,
        )
    }
}

@Composable
private fun FolderCard(
    folder: Folder,
    count: Int,
    selected: Boolean,
    onOpen: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        contentPadding = 16.dp,
        glow = if (selected) ODL.Amber else null,
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconTile(
                    icon = OriginIcons.Folder,
                    tint = if (selected) ODL.Amber else ODL.Sky,
                    size = 32.dp,
                    iconSize = 14.dp,
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = folder.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = ODL.Text,
                    )
                    Text(
                        text = "$count item${if (count == 1) "" else "s"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ODL.TextMuted,
                    )
                }
                if (selected) StatusPill("Showing", color = ODL.Amber)
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GhostAction(
                    text = if (selected) "Show all" else "Show items",
                    onClick = onOpen,
                    icon = OriginIcons.Box,
                    modifier = Modifier.weight(1f),
                )
                GhostAction(
                    text = "Rename",
                    onClick = onRename,
                    icon = OriginIcons.Pencil,
                )
                GhostAction(
                    text = "Delete",
                    onClick = onDelete,
                    icon = OriginIcons.Trash2,
                )
            }
        }
    }
}

@Composable
private fun ExplorerItemCard(item: LibraryItem, folder: String?, onMove: () -> Unit) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        contentPadding = 15.dp,
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconTile(
                    icon = when (item.kind.name) {
                        "DOCUMENT" -> OriginIcons.BookOpen
                        "PLAN" -> OriginIcons.GitBranch
                        "BRIEF" -> OriginIcons.Sparkles
                        else -> OriginIcons.Library
                    },
                    tint = ODL.Sky,
                    size = 30.dp,
                    iconSize = 13.dp,
                )
                Spacer(Modifier.width(9.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = ODL.Text,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = (folder ?: "Unfiled") + " · " + date(item.at),
                        style = MaterialTheme.typography.labelSmall,
                        color = ODL.TextMuted,
                    )
                }
                StatusPill(item.kind.name.lowercase(), color = ODL.Violet, dot = false)
            }
            Spacer(Modifier.height(8.dp))
            GhostAction(
                text = "Move to folder",
                onClick = onMove,
                icon = OriginIcons.Folder,
                modifier = Modifier.fillMaxWidth(),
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
                if (selected) ODL.Amber.copy(alpha = 0.14f) else ODL.SurfaceRaised.copy(alpha = 0.72f),
            )
            .border(
                1.dp,
                if (selected) ODL.Amber.copy(alpha = 0.4f) else ODL.LineSoft,
                CircleShape,
            ),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) ODL.Amber else ODL.TextSecondary,
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
        )
    }
}

@Composable
private fun MoveTarget(label: String, selected: Boolean, onClick: () -> Unit) {
    Pressable(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = if (selected) ODL.Amber else ODL.Text,
                modifier = Modifier.weight(1f),
            )
            if (selected) {
                Text("Current", style = MaterialTheme.typography.labelSmall, color = ODL.Amber)
            }
        }
    }
}

@Composable
private fun NameDialog(
    title: String,
    initial: String,
    confirm: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var value by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OriginField(
                value = value,
                onValueChange = { value = it },
                label = "Folder name",
                placeholder = "Research, Archive, Launch…",
                leadingIcon = OriginIcons.Folder,
            )
        },
        confirmButton = {
            TextButton(onClick = { if (value.isNotBlank()) onConfirm(value) }) {
                Text(confirm)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
        containerColor = ODL.SurfaceRaised,
        titleContentColor = ODL.Text,
        textContentColor = ODL.TextSecondary,
    )
}

private fun date(at: Long): String {
    if (at <= 0L) return "—"
    return DateTimeFormatter.ofPattern("d MMM")
        .withZone(ZoneId.systemDefault())
        .format(Instant.ofEpochMilli(at))
}
