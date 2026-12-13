package io.originlabs.originagent.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.originlabs.originagent.core.LibraryItem
import io.originlabs.originagent.core.Memory
import io.originlabs.originagent.core.Space
import io.originlabs.originagent.ui.OriginViewModel
import io.originlabs.originagent.ui.components.AuroraBrush
import io.originlabs.originagent.ui.components.EmptyState
import io.originlabs.originagent.ui.components.GlassCard
import io.originlabs.originagent.ui.components.GhostAction
import io.originlabs.originagent.ui.components.GradientAction
import io.originlabs.originagent.ui.components.IconTile
import io.originlabs.originagent.ui.components.OriginIconButton
import io.originlabs.originagent.ui.components.Pressable
import io.originlabs.originagent.ui.components.StatusPill
import io.originlabs.originagent.ui.components.accentFor
import io.originlabs.originagent.ui.components.spaceBrush
import io.originlabs.originagent.ui.icons.OriginIcons
import io.originlabs.originagent.ui.theme.ODL

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpacesScreen(viewModel: OriginViewModel) {
    var showCreate by remember { mutableStateOf(false) }
    var openSpace by remember { mutableStateOf<Space?>(null) }
    var createName by remember { mutableStateOf("") }
    var createPurpose by remember { mutableStateOf("") }
    var importSpaceId by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    val fileLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
            viewModel.importDocument(uri, spaceId = importSpaceId)
            importSpaceId = null
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = "CONTEXT",
                    style = MaterialTheme.typography.labelSmall,
                    color = ODL.TextMuted,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Spaces",
                    style = MaterialTheme.typography.displaySmall,
                    color = ODL.Text,
                )
            }
            Pressable(
                onClick = { showCreate = true },
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(17.dp))
                    .background(AuroraBrush),
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = OriginIcons.Plus,
                        contentDescription = "Create Space",
                        tint = ODL.TextOnAccent,
                        modifier = Modifier.size(21.dp),
                    )
                }
            }
        }

        Text(
            text = "Where your work happens. Memories attach to a Space without leaving the device.",
            style = MaterialTheme.typography.bodyMedium,
            color = ODL.TextSecondary,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
        )

        LazyColumn(
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 124.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (viewModel.spaces.isEmpty()) {
                item {
                    EmptyState(
                        icon = OriginIcons.Layers,
                        title = "No Spaces yet",
                        body = "Create a Space to give a project, study or area of life its own context.",
                        modifier = Modifier.padding(top = 40.dp),
                    )
                }
            }
            items(viewModel.spaces, key = { it.id }) { space ->
                val index = viewModel.spaces.indexOf(space).coerceAtLeast(0)
                SpaceCard(
                    space = space,
                    index = index,
                    kept = viewModel.memoriesIn(space.id) + viewModel.documentsIn(space.id),
                    onClick = { openSpace = space },
                )
            }
        }
    }

    if (showCreate) {
        ModalBottomSheet(
            onDismissRequest = { showCreate = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = ODL.Surface,
            scrimColor = Color.Black.copy(alpha = 0.62f),
        ) {
            Column(Modifier.padding(horizontal = 24.dp, vertical = 8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconTile(OriginIcons.Layers, ODL.Violet, size = 42.dp)
                    Spacer(Modifier.width(13.dp))
                    Column {
                        Text(
                            text = "New Space",
                            style = MaterialTheme.typography.headlineMedium,
                            color = ODL.Text,
                        )
                        Text(
                            text = "A context, not a folder.",
                            style = MaterialTheme.typography.labelSmall,
                            color = ODL.TextMuted,
                        )
                    }
                }
                Spacer(Modifier.height(18.dp))
                Text(
                    text = "Name the area of work or life this Space holds. Memory can attach to it from here or the Agent.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ODL.TextMuted,
                )
                Spacer(Modifier.height(18.dp))
                OriginField(
                    value = createName,
                    onValueChange = { createName = it },
                    label = "Name",
                    placeholder = "Research, Work, Health…",
                )
                Spacer(Modifier.height(12.dp))
                OriginField(
                    value = createPurpose,
                    onValueChange = { createPurpose = it },
                    label = "Purpose",
                    placeholder = "What belongs here?",
                    singleLine = false,
                )
                Spacer(Modifier.height(22.dp))
                GradientAction(
                    text = "Create Space",
                    onClick = {
                        viewModel.addSpace(createName, createPurpose)
                        createName = ""
                        createPurpose = ""
                        showCreate = false
                    },
                    enabled = createName.isNotBlank(),
                    icon = OriginIcons.Plus,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(32.dp))
            }
        }
    }

    openSpace?.let { space ->
        val live = viewModel.spaces.firstOrNull { it.id == space.id } ?: space
        ModalBottomSheet(
            onDismissRequest = { openSpace = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = ODL.Surface,
            scrimColor = Color.Black.copy(alpha = 0.62f),
        ) {
            SpaceDetail(
                space = live,
                memories = viewModel.memories.filter { it.spaceId == live.id },
                files = viewModel.items.filter { it.spaceId == live.id },
                importing = viewModel.importing,
                onAddMemory = { text -> viewModel.addMemory(text, live.id) },
                onDeleteMemory = { id -> viewModel.deleteMemory(id) },
                onAddFile = {
                    importSpaceId = live.id
                    fileLauncher.launch(arrayOf("*/*"))
                },
                onDeleteFile = { id -> viewModel.deleteItem(id) },
                onDeleteSpace = {
                    viewModel.deleteSpace(live.id)
                    openSpace = null
                },
            )
        }
    }
}

@Composable
private fun SpaceCard(space: Space, index: Int, kept: Int, onClick: () -> Unit) {
    Pressable(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(spaceBrush(index))
            .border(
                1.dp,
                Brush.linearGradient(listOf(ODL.LineBright, ODL.LineSoft)),
                RoundedCornerShape(26.dp),
            ),
    ) {
        Box(Modifier.padding(22.dp)) {
            Text(
                text = space.name.take(1).uppercase(),
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 92.sp),
                color = ODL.Text.copy(alpha = 0.04f),
                modifier = Modifier.align(Alignment.CenterEnd),
            )
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconTile(
                        icon = OriginIcons.Layers,
                        tint = accentFor(index),
                        size = 36.dp,
                        iconSize = 16.dp,
                        radius = 12.dp,
                    )
                    Spacer(Modifier.width(10.dp))
                    StatusPill(
                        text = if (kept == 0) "Empty" else "$kept kept",
                        color = accentFor(index),
                    )
                    Spacer(Modifier.weight(1f))
                    Icon(
                        imageVector = OriginIcons.ArrowRight,
                        contentDescription = null,
                        tint = ODL.TextSecondary,
                        modifier = Modifier.size(17.dp),
                    )
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    text = space.name,
                    style = MaterialTheme.typography.headlineSmall,
                    color = ODL.Text,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = space.purpose.ifBlank { "No purpose recorded." },
                    style = MaterialTheme.typography.bodySmall,
                    color = ODL.TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth(0.78f),
                )
            }
        }
    }
}

@Composable
private fun SpaceDetail(
    space: Space,
    memories: List<Memory>,
    files: List<LibraryItem>,
    importing: Boolean,
    onAddMemory: (String) -> Unit,
    onDeleteMemory: (String) -> Unit,
    onAddFile: () -> Unit,
    onDeleteFile: (String) -> Unit,
    onDeleteSpace: () -> Unit,
) {
    var text by remember { mutableStateOf("") }
    Column(Modifier.padding(horizontal = 24.dp, vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconTile(OriginIcons.Layers, ODL.Violet, size = 46.dp, iconSize = 20.dp)
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = space.name,
                    style = MaterialTheme.typography.headlineMedium,
                    color = ODL.Text,
                )
                Text(
                    text = space.purpose.ifBlank { "A Space for context." },
                    style = MaterialTheme.typography.bodySmall,
                    color = ODL.TextMuted,
                )
            }
            OriginIconButton(
                icon = OriginIcons.Trash2,
                contentDescription = "Delete Space",
                onClick = onDeleteSpace,
                tint = ODL.Rose,
                diameter = 40.dp,
                iconSize = 17.dp,
            )
        }

        Spacer(Modifier.height(18.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            OriginField(
                value = text,
                onValueChange = { text = it },
                label = "Add memory",
                placeholder = "Something worth keeping here",
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(10.dp))
            Pressable(
                onClick = {
                    if (text.isNotBlank()) {
                        onAddMemory(text)
                        text = ""
                    }
                },
                enabled = text.isNotBlank(),
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (text.isNotBlank()) AuroraBrush else Brush.verticalGradient(
                            listOf(ODL.SurfaceRaised, ODL.SurfaceRaised),
                        ),
                    ),
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = OriginIcons.Plus,
                        contentDescription = "Add memory",
                        tint = if (text.isNotBlank()) ODL.TextOnAccent else ODL.TextMuted,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        GhostAction(
            text = if (importing) "Reading file…" else "Add Markdown, text or PDF",
            onClick = onAddFile,
            enabled = !importing,
            icon = OriginIcons.Paperclip,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(Modifier.height(18.dp))
        if (memories.isEmpty() && files.isEmpty()) {
            EmptyState(
                icon = OriginIcons.Database,
                title = "Nothing kept yet",
                body = "Add the first memory or file to this Space.",
                modifier = Modifier.padding(vertical = 18.dp),
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                memories.take(6).forEach { memory ->
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        contentPadding = 14.dp,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(ODL.Mint),
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = memory.text,
                                style = MaterialTheme.typography.bodySmall,
                                color = ODL.Text,
                                modifier = Modifier.weight(1f),
                            )
                            Pressable(
                                onClick = { onDeleteMemory(memory.id) },
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .padding(5.dp),
                            ) {
                                Icon(
                                    imageVector = OriginIcons.X,
                                    contentDescription = "Delete memory",
                                    tint = ODL.TextMuted,
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                        }
                    }
                }
                files.take(6).forEach { file ->
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        contentPadding = 14.dp,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconTile(
                                icon = OriginIcons.BookOpen,
                                tint = ODL.Sky,
                                size = 28.dp,
                                iconSize = 13.dp,
                                radius = 9.dp,
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = file.title,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ODL.Text,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = buildString {
                                        append(file.format ?: "File")
                                        if (file.pages > 0) append(" \u00B7 ${file.pages} pages")
                                        append(" \u00B7 ${file.source}")
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ODL.TextMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Pressable(
                                onClick = { onDeleteFile(file.id) },
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .padding(5.dp),
                            ) {
                                Icon(
                                    imageVector = OriginIcons.X,
                                    contentDescription = "Remove file",
                                    tint = ODL.TextMuted,
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                        }
                    }
                }
                val more = (memories.size - 6).coerceAtLeast(0) +
                    (files.size - 6).coerceAtLeast(0)
                if (more > 0) {
                    Text(
                        text = "+$more more in Library",
                        style = MaterialTheme.typography.labelSmall,
                        color = ODL.TextMuted,
                    )
                }
            }
        }
        Spacer(Modifier.height(36.dp))
    }
}

@Composable
fun OriginField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    leadingIcon: ImageVector? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    visualTransformation: androidx.compose.ui.text.input.VisualTransformation =
        androidx.compose.ui.text.input.VisualTransformation.None,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { Text(placeholder) },
        singleLine = singleLine,
        visualTransformation = visualTransformation,
        shape = RoundedCornerShape(16.dp),
        leadingIcon = leadingIcon?.let {
            {
                Icon(
                    imageVector = it,
                    contentDescription = null,
                    tint = ODL.TextMuted,
                    modifier = Modifier.size(17.dp),
                )
            }
        },
        trailingIcon = trailingIcon,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = ODL.Mint.copy(alpha = 0.7f),
            unfocusedBorderColor = ODL.LineSoft,
            focusedLabelColor = ODL.Mint,
            unfocusedLabelColor = ODL.TextMuted,
            focusedContainerColor = ODL.SurfaceRaised.copy(alpha = 0.5f),
            unfocusedContainerColor = ODL.SurfaceRaised.copy(alpha = 0.35f),
            cursorColor = ODL.Mint,
        ),
        modifier = modifier.fillMaxWidth(),
    )
}
