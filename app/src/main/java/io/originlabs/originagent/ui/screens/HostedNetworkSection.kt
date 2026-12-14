package io.originlabs.originagent.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.originlabs.originagent.core.PairingCipher
import io.originlabs.originagent.ui.OriginViewModel
import io.originlabs.originagent.ui.components.GhostAction
import io.originlabs.originagent.ui.components.GlassCard
import io.originlabs.originagent.ui.components.GradientAction
import io.originlabs.originagent.ui.components.IconTile
import io.originlabs.originagent.ui.components.StatusPill
import io.originlabs.originagent.ui.components.Tag
import io.originlabs.originagent.ui.icons.OriginIcons
import io.originlabs.originagent.ui.theme.ODL

/**
 * The hosted half of Ring 3, rendered with the same honesty as the local half.
 *
 * The public directory is a real Appwrite collection; the live relay is a real
 * short-lived encrypted handoff. Both require a connection, and both say so
 * when they are unavailable. The pairing code is never sent to the service.
 */
@Composable
fun HostedDirectoryCard(viewModel: OriginViewModel) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var contact by remember { mutableStateOf("") }
    var publishing by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { viewModel.refreshHostedDirectory() }

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        contentPadding = 18.dp,
        glow = ODL.Sky,
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconTile(OriginIcons.Globe, ODL.Sky, size = 36.dp, iconSize = 16.dp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Hosted public directory",
                        style = MaterialTheme.typography.titleMedium,
                        color = ODL.Text,
                    )
                    Text(
                        text = "A real, public Appwrite collection. Publish an endpoint others can discover.",
                        style = MaterialTheme.typography.labelSmall,
                        color = ODL.TextMuted,
                    )
                }
                if (viewModel.hostedBusy) StatusPill("Syncing", color = ODL.Sky)
            }
            Spacer(Modifier.height(11.dp))
            if (!publishing) {
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    GradientAction(
                        text = "Publish this agent",
                        onClick = { publishing = true },
                        icon = OriginIcons.Upload,
                        modifier = Modifier.weight(1f),
                    )
                    GhostAction(
                        text = if (viewModel.hostedBusy) "Loading…" else "Refresh",
                        onClick = { viewModel.refreshHostedDirectory() },
                        enabled = !viewModel.hostedBusy,
                        icon = OriginIcons.RefreshCw,
                    )
                }
            } else {
                OriginField(
                    value = name,
                    onValueChange = { name = it },
                    label = "Display name",
                    placeholder = "Origin on my phone",
                    leadingIcon = OriginIcons.User,
                )
                Spacer(Modifier.height(9.dp))
                OriginField(
                    value = description,
                    onValueChange = { description = it },
                    label = "What it can do",
                    placeholder = "Local notes, briefs and plans over A2A.",
                    leadingIcon = OriginIcons.MessageSquare,
                )
                Spacer(Modifier.height(9.dp))
                OriginField(
                    value = contact,
                    onValueChange = { contact = it },
                    label = "Contact · optional",
                    placeholder = "How a peer should reach you",
                    leadingIcon = OriginIcons.Link2,
                )
                Spacer(Modifier.height(11.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    GradientAction(
                        text = if (viewModel.hostedBusy) "Publishing…" else "Publish",
                        onClick = {
                            viewModel.publishToHostedDirectory(name, description, contact)
                            publishing = false
                        },
                        enabled = !viewModel.hostedBusy,
                        icon = OriginIcons.Upload,
                        modifier = Modifier.weight(1f),
                    )
                    GhostAction(
                        text = "Cancel",
                        onClick = { publishing = false },
                    )
                }
            }
            val error = viewModel.hostedError
            if (error != null) {
                Spacer(Modifier.height(9.dp))
                Text(
                    text = error,
                    style = MaterialTheme.typography.labelSmall,
                    color = ODL.Rose,
                )
            }
            if (viewModel.hostedAgents.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "PUBLISHED AGENTS · ${viewModel.hostedAgents.size}",
                    style = MaterialTheme.typography.labelSmall,
                    color = ODL.TextMuted,
                )
                Spacer(Modifier.height(7.dp))
                viewModel.hostedAgents.take(12).forEach { agent ->
                    Column(Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = agent.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ODL.Text,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = agent.description.ifBlank { agent.url },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ODL.TextMuted,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Tag(if (agent.isMine) "Yours" else agent.platform.take(12), color = ODL.Sky)
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (!agent.isMine) {
                                GhostAction(
                                    text = "Save locally",
                                    onClick = { viewModel.adoptHostedAgent(agent) },
                                    icon = OriginIcons.Plus,
                                )
                            } else {
                                GhostAction(
                                    text = "Remove",
                                    onClick = { viewModel.removeHostedAgent(agent.documentId) },
                                    icon = OriginIcons.Trash2,
                                )
                            }
                            if (agent.skills.isNotEmpty()) {
                                Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                                    agent.skills.take(4).forEach { skill ->
                                        StatusPill(skill, color = ODL.Violet, dot = false)
                                        Spacer(Modifier.width(5.dp))
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                    }
                }
            } else if (!viewModel.hostedBusy) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Nothing is published yet. The directory is public: anyone with the app can read it.",
                    style = MaterialTheme.typography.labelSmall,
                    color = ODL.TextMuted,
                )
            }
        }
    }
}

@Composable
fun LivePairingCard(viewModel: OriginViewModel) {
    var code by remember { mutableStateOf("") }
    val live = viewModel.livePairing

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        contentPadding = 18.dp,
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconTile(OriginIcons.Wifi, ODL.Mint, size = 36.dp, iconSize = 16.dp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Live pairing",
                        style = MaterialTheme.typography.titleMedium,
                        color = ODL.Text,
                    )
                    Text(
                        text = "A short-lived relay. The code stays between two people; the payload is AES-GCM encrypted.",
                        style = MaterialTheme.typography.labelSmall,
                        color = ODL.TextMuted,
                    )
                }
                StatusPill(
                    text = if (live == null) "Idle" else "Open",
                    color = if (live == null) ODL.TextMuted else ODL.Mint,
                )
            }
            Spacer(Modifier.height(12.dp))
            if (live == null) {
                GradientAction(
                    text = "Host a pairing",
                    onClick = { viewModel.startLivePairing() },
                    icon = OriginIcons.Radio,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(9.dp))
                OriginField(
                    value = code,
                    onValueChange = { code = it.uppercase().take(12) },
                    label = "Or join with a code",
                    placeholder = "ABCDE-FGHJK",
                    leadingIcon = OriginIcons.Lock,
                )
                Spacer(Modifier.height(9.dp))
                GhostAction(
                    text = "Join and send my handoff",
                    onClick = { viewModel.joinLivePairing(code) },
                    icon = OriginIcons.ArrowRight,
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                Text(
                    text = if (live.role == "host") PairingCipher.display(live.code) else live.peerName,
                    style = MaterialTheme.typography.headlineSmall,
                    color = ODL.Mint,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = live.status,
                    style = MaterialTheme.typography.bodySmall,
                    color = ODL.TextSecondary,
                )
                if (live.role == "host") {
                    Spacer(Modifier.height(5.dp))
                    Text(
                        text = "Peer · ${live.peerName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ODL.TextMuted,
                    )
                }
                Spacer(Modifier.height(11.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    if (live.status.startsWith("Linked")) {
                        GradientAction(
                            text = "Done",
                            onClick = { viewModel.clearLivePairing() },
                            icon = OriginIcons.Check,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    GhostAction(
                        text = "Close",
                        onClick = { viewModel.cancelLivePairing() },
                        icon = OriginIcons.X,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = "The relay stores a SHA-256 of the code, never the code itself. " +
                    "If the service is unreachable, Create handoff still works offline.",
                style = MaterialTheme.typography.labelSmall,
                color = ODL.TextMuted,
            )
        }
    }
}
