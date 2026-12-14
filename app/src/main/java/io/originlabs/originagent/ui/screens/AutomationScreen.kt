package io.originlabs.originagent.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.originlabs.originagent.core.Automation
import io.originlabs.originagent.core.Cadence
import io.originlabs.originagent.ui.OriginViewModel
import io.originlabs.originagent.ui.components.EmptyState
import io.originlabs.originagent.ui.components.GhostAction
import io.originlabs.originagent.ui.components.GlassCard
import io.originlabs.originagent.ui.components.GradientAction
import io.originlabs.originagent.ui.components.IconTile
import io.originlabs.originagent.ui.components.OriginSegmented
import io.originlabs.originagent.ui.components.StatusPill
import io.originlabs.originagent.ui.icons.OriginIcons
import io.originlabs.originagent.ui.theme.ODL
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * Automation is a working surface, not a catalogue.
 *
 * A person writes an instruction, picks a cadence and saves it. Origin hands the
 * job to WorkManager immediately, so it runs even when the app is closed and
 * after a reboot. Every run writes a real brief to the Library; notifications
 * are a courtesy, never the only record.
 */
@Composable
fun AutomationScreen(viewModel: OriginViewModel) {
    var name by remember { mutableStateOf("") }
    var prompt by remember { mutableStateOf("") }
    var cadenceIndex by rememberSaveable { mutableIntStateOf(1) }
    var editingId by remember { mutableStateOf<String?>(null) }
    val cadences = Cadence.entries

    LaunchedEffect(Unit) {
        viewModel.refreshAutomations()
        viewModel.refreshWorkspaceFromDisk()
    }

    val results = viewModel.items.filter { it.source.startsWith("automation://") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 124.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column {
                Text(
                    text = "AUTOMATION",
                    style = MaterialTheme.typography.labelSmall,
                    color = ODL.Mint,
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    text = "Work that keeps happening",
                    style = MaterialTheme.typography.headlineMedium,
                    color = ODL.Text,
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    text = "Scheduled locally with WorkManager. Each run writes a brief to the Library, " +
                        "whether the app is open or not.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ODL.TextMuted,
                )
            }
        }

        item {
            GlassCard(contentPadding = 18.dp, glow = ODL.Mint) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconTile(OriginIcons.Clock, ODL.Mint, size = 36.dp, iconSize = 15.dp)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = "${viewModel.automations.count { it.enabled }} active",
                                style = MaterialTheme.typography.titleMedium,
                                color = ODL.Text,
                            )
                            Text(
                                text = "${viewModel.automations.size} automations · " +
                                    "${results.size} briefs kept",
                                style = MaterialTheme.typography.labelSmall,
                                color = ODL.TextMuted,
                            )
                        }
                        StatusPill("On-device", color = ODL.Mint)
                    }
                    Spacer(Modifier.height(9.dp))
                    Text(
                        text = "WorkManager keeps the schedule across process death and reboot. " +
                            "The job itself is deterministic and local; no context leaves the phone.",
                        style = MaterialTheme.typography.labelSmall,
                        color = ODL.TextMuted,
                    )
                }
            }
        }

        item {
            GlassCard(contentPadding = 18.dp) {
                Column {
                    Text(
                        text = if (editingId == null) "NEW AUTOMATION" else "EDIT AUTOMATION",
                        style = MaterialTheme.typography.labelSmall,
                        color = ODL.TextMuted,
                    )
                    Spacer(Modifier.height(8.dp))
                    OriginField(
                        value = name,
                        onValueChange = { name = it },
                        label = "Name",
                        placeholder = "Morning brief",
                        leadingIcon = OriginIcons.Zap,
                    )
                    Spacer(Modifier.height(9.dp))
                    OriginField(
                        value = prompt,
                        onValueChange = { prompt = it },
                        label = "Instruction",
                        placeholder = "Summarise what matters today from memory and Spaces.",
                        leadingIcon = OriginIcons.MessageSquare,
                        singleLine = false,
                    )
                    Spacer(Modifier.height(10.dp))
                    OriginSegmented(
                        options = cadences.map { it.label },
                        selected = cadenceIndex.coerceIn(0, cadences.lastIndex),
                        onSelect = { cadenceIndex = it },
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (cadences[cadenceIndex] == Cadence.ON_OPEN) {
                            "On-open automations are available from Run now; periodic background work needs a cadence."
                        } else {
                            "WorkManager batches this cadence with the rest of the system to protect battery."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = ODL.TextMuted,
                    )
                    Spacer(Modifier.height(11.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        GradientAction(
                            text = if (editingId == null) "Save automation" else "Save changes",
                            onClick = {
                                viewModel.upsertAutomation(
                                    id = editingId,
                                    name = name,
                                    prompt = prompt,
                                    cadence = cadences[cadenceIndex],
                                )
                                name = ""
                                prompt = ""
                                editingId = null
                                cadenceIndex = 1
                            },
                            icon = OriginIcons.Check,
                            modifier = Modifier.weight(1f),
                        )
                        if (editingId != null) {
                            GhostAction(
                                text = "Cancel",
                                onClick = {
                                    name = ""
                                    prompt = ""
                                    editingId = null
                                },
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "SCHEDULED",
                style = MaterialTheme.typography.labelSmall,
                color = ODL.TextMuted,
            )
        }

        if (viewModel.automations.isEmpty()) {
            item {
                EmptyState(
                    icon = OriginIcons.Clock,
                    title = "Nothing scheduled",
                    body = "Create an automation above. It will run in the background, not only while this screen is open.",
                )
            }
        } else {
            items(viewModel.automations, key = { it.id }) { automation ->
                AutomationCard(
                    automation = automation,
                    onEdit = {
                        editingId = automation.id
                        name = automation.name
                        prompt = automation.prompt
                        cadenceIndex = cadences.indexOf(automation.cadence).coerceAtLeast(0)
                    },
                    onToggle = { viewModel.toggleAutomation(automation.id) },
                    onRun = { viewModel.runAutomationNow(automation.id) },
                    onDelete = {
                        viewModel.deleteAutomation(automation.id)
                        if (editingId == automation.id) {
                            editingId = null
                            name = ""
                            prompt = ""
                        }
                    },
                )
            }
        }

        item {
            Text(
                text = "RECENT RESULTS",
                style = MaterialTheme.typography.labelSmall,
                color = ODL.TextMuted,
            )
        }

        if (results.isEmpty()) {
            item {
                Text(
                    text = "No automation has run yet. Run one above to see the brief it writes.",
                    style = MaterialTheme.typography.labelSmall,
                    color = ODL.TextMuted,
                )
            }
        } else {
            items(results.take(6), key = { "result-${it.id}" }) { item ->
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    contentPadding = 16.dp,
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconTile(OriginIcons.Library, ODL.Amber, size = 30.dp, iconSize = 13.dp)
                            Spacer(Modifier.width(9.dp))
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = ODL.Text,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            StatusPill("Brief", color = ODL.Amber, dot = false)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = item.body.lineSequence().firstOrNull { it.isNotBlank() }.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = ODL.TextMuted,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AutomationCard(
    automation: Automation,
    onEdit: () -> Unit,
    onToggle: () -> Unit,
    onRun: () -> Unit,
    onDelete: () -> Unit,
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        contentPadding = 17.dp,
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconTile(
                    icon = OriginIcons.Clock,
                    tint = if (automation.enabled) ODL.Mint else ODL.TextMuted,
                    size = 32.dp,
                    iconSize = 14.dp,
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = automation.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = ODL.Text,
                    )
                    Text(
                        text = "${automation.cadence.label} · ${automation.runs} run" +
                            (if (automation.runs == 1) "" else "s"),
                        style = MaterialTheme.typography.labelSmall,
                        color = ODL.TextMuted,
                    )
                }
                StatusPill(
                    text = if (automation.enabled) "On" else "Paused",
                    color = if (automation.enabled) ODL.Mint else ODL.TextMuted,
                )
            }
            if (automation.prompt.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = automation.prompt,
                    style = MaterialTheme.typography.bodySmall,
                    color = ODL.TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.height(7.dp))
            Text(
                text = buildString {
                    append("Last · ${stamp(automation.lastRun)}")
                    if (automation.cadence != Cadence.ON_OPEN) {
                        append("  ·  Next · ${stamp(automation.nextRun)}")
                    }
                },
                style = MaterialTheme.typography.labelSmall,
                color = ODL.TextMuted,
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GhostAction(
                    text = "Run now",
                    onClick = onRun,
                    icon = OriginIcons.Zap,
                    modifier = Modifier.weight(1f),
                )
                GhostAction(
                    text = if (automation.enabled) "Pause" else "Enable",
                    onClick = onToggle,
                    icon = if (automation.enabled) OriginIcons.X else OriginIcons.Check,
                )
                GhostAction(
                    text = "Edit",
                    onClick = onEdit,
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

private fun stamp(at: Long): String {
    if (at <= 0L) return "never"
    return DateTimeFormatter.ofPattern("d MMM, HH:mm")
        .withZone(ZoneId.systemDefault())
        .format(Instant.ofEpochMilli(at))
}
