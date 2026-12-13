package io.originlabs.originagent.ui.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.originlabs.originagent.core.Memory
import io.originlabs.originagent.core.Space
import io.originlabs.originagent.ui.OriginViewModel
import io.originlabs.originagent.ui.components.AuroraBrush
import io.originlabs.originagent.ui.components.EmptyState
import io.originlabs.originagent.ui.components.GlassCard
import io.originlabs.originagent.ui.components.GradientAction
import io.originlabs.originagent.ui.components.SectionHeading
import io.originlabs.originagent.ui.components.StatusPill
import io.originlabs.originagent.ui.components.accentFor
import io.originlabs.originagent.ui.components.spaceBrush
import io.originlabs.originagent.ui.theme.ODL
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpacesScreen(viewModel: OriginViewModel) {
    var showCreate by remember { mutableStateOf(false) }
    var openSpace by remember { mutableStateOf<Space?>(null) }
    var createName by remember { mutableStateOf("") }
    var createPurpose by remember { mutableStateOf("") }

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier.padding(start = 20.dp, end = 12.dp, top = 18.dp, bottom = 4.dp),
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
            Box(
                Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(AuroraBrush)
                    .clickable { showCreate = true },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Rounded.Add,
                    contentDescription = "Create Space",
                    tint = ODL.TextOnAccent,
                    modifier = Modifier.size(22.dp),
                )
            }
        }

        Text(
            text = "Where and within what context your work happens. Memories attach to a Space without leaving the device.",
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
                    memories = viewModel.memoriesIn(space.id),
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
                Text(
                    text = "New Space",
                    style = MaterialTheme.typography.headlineMedium,
                    color = ODL.Text,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "A Space is a context, not a folder. Name the area of work or life it holds.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ODL.TextMuted,
                )
                Spacer(Modifier.height(20.dp))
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
                onAddMemory = { text -> viewModel.addMemory(text, live.id) },
                onDeleteMemory = { id -> viewModel.deleteMemory(id) },
                onDeleteSpace = {
                    viewModel.deleteSpace(live.id)
                    openSpace = null
                },
            )
        }
    }
}

@Composable
private fun SpaceCard(space: Space, index: Int, memories: Int, onClick: () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(spaceBrush(index))
            .border(
                1.dp,
                Brush.linearGradient(
                    listOf(ODL.LineBright, ODL.LineSoft),
                ),
                RoundedCornerShape(26.dp),
            )
            .clickable(onClick = onClick)
            .padding(22.dp),
    ) {
        Text(
            text = space.name.take(1).uppercase(Locale.getDefault()),
            style = MaterialTheme.typography.displayLarge.copy(fontSize = 88.sp),
            color = ODL.Text.copy(alpha = 0.04f),
            modifier = Modifier.align(Alignment.CenterEnd),
        )
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusPill(
                    text = if (memories == 0) "Empty" else "$memories kept",
                    color = accentFor(index),
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = "Open →",
                    style = MaterialTheme.typography.labelSmall,
                    color = ODL.TextSecondary,
                )
            }
            Spacer(Modifier.height(12.dp))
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

@Composable
private fun SpaceDetail(
    space: Space,
    memories: List<Memory>,
    onAddMemory: (String) -> Unit,
    onDeleteMemory: (String) -> Unit,
    onDeleteSpace: () -> Unit,
) {
    var text by remember { mutableStateOf("") }
    Column(Modifier.padding(horizontal = 24.dp, vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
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
            IconButton(onClick = onDeleteSpace) {
                Icon(
                    Icons.Rounded.Delete,
                    contentDescription = "Delete Space",
                    tint = ODL.Rose,
                    modifier = Modifier.size(20.dp),
                )
            }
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
            Box(
                Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(AuroraBrush)
                    .clickable(enabled = text.isNotBlank()) {
                        onAddMemory(text)
                        text = ""
                    },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Rounded.Add,
                    contentDescription = "Add memory",
                    tint = ODL.TextOnAccent,
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        Spacer(Modifier.height(18.dp))
        if (memories.isEmpty()) {
            Text(
                text = "No memories in this Space yet.",
                style = MaterialTheme.typography.bodySmall,
                color = ODL.TextMuted,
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
                                    .size(7.dp)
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
                            IconButton(onClick = { onDeleteMemory(memory.id) }) {
                                Icon(
                                    Icons.Rounded.Close,
                                    contentDescription = "Delete memory",
                                    tint = ODL.TextMuted,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
                if (memories.size > 6) {
                    Text(
                        text = "+${memories.size - 6} more in Library",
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
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { Text(placeholder) },
        singleLine = singleLine,
        shape = RoundedCornerShape(16.dp),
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
