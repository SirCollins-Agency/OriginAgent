package io.originlabs.originagent.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.originlabs.originagent.core.Ecosystem
import io.originlabs.originagent.core.LinkedDevice
import io.originlabs.originagent.ui.OriginViewModel
import io.originlabs.originagent.ui.components.CodeBlock
import io.originlabs.originagent.ui.components.EmptyState
import io.originlabs.originagent.ui.components.GhostAction
import io.originlabs.originagent.ui.components.GlassCard
import io.originlabs.originagent.ui.components.GradientAction
import io.originlabs.originagent.ui.components.IconTile
import io.originlabs.originagent.ui.components.OriginIconButton
import io.originlabs.originagent.ui.components.OriginSegmented
import io.originlabs.originagent.ui.components.Pressable
import io.originlabs.originagent.ui.components.SectionHeading
import io.originlabs.originagent.ui.components.StatusPill
import io.originlabs.originagent.ui.components.Tag
import io.originlabs.originagent.ui.icons.OriginIcons
import io.originlabs.originagent.ui.theme.ODL
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private data class Capability(
    val icon: ImageVector,
    val title: String,
    val body: String,
    val state: String,
    val color: Color,
)

@Composable
fun NexusScreen(viewModel: OriginViewModel) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val context = LocalContext.current

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    stream.write(viewModel.handoffJson().toByteArray())
                }
                viewModel.note("Handoff package ready to move.")
            }.onFailure { viewModel.note("Could not write the handoff package.") }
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
                if (raw != null) viewModel.importHandoff(raw)
            }.onFailure { viewModel.note("Could not read that handoff package.") }
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        NexusHeader()
        OriginSegmented(
            options = listOf("Overview", "Continuity", "Developer"),
            selected = tab,
            onSelect = { tab = it },
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
        )
        when (tab) {
            0 -> OverviewTab()
            1 -> ContinuityTab(
                viewModel = viewModel,
                onExport = { exportLauncher.launch("origin-agent-handoff.json") },
                onImport = { importLauncher.launch(arrayOf("application/json", "text/*")) },
            )
            else -> DeveloperTab(
                viewModel = viewModel,
                onCopy = { text ->
                    copyText(context, text)
                    viewModel.note("Copied to the clipboard.")
                },
                onShare = {
                    val share = Intent(Intent.ACTION_SEND).apply {
                        type = "application/json"
                        putExtra(Intent.EXTRA_SUBJECT, "Origin Agent card")
                        putExtra(Intent.EXTRA_TEXT, viewModel.agentCardJson())
                    }
                    context.startActivity(Intent.createChooser(share, "Share agent card"))
                },
            )
        }
    }
}

@Composable
private fun NexusHeader() {
    Column(Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
        Text(
            text = "ECOSYSTEM",
            style = MaterialTheme.typography.labelSmall,
            color = ODL.TextMuted,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Nexus",
            style = MaterialTheme.typography.displaySmall,
            color = ODL.Text,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "The ecosystem made tangible: an agent card, device identity and continuity you control — local-first, with optional hosted reach.",
            style = MaterialTheme.typography.bodyMedium,
            color = ODL.TextSecondary,
        )
    }
}

@Composable
private fun OverviewTab() {
    val delivered = listOf(
        Capability(
            OriginIcons.MessageSquare,
            "Conversation",
            "A deterministic on-device responder. Private, instant and honest about what it is.",
            "Live",
            ODL.Mint,
        ),
        Capability(
            OriginIcons.Database,
            "Memory",
            "Durable context stored on this device. Nothing is scraped silently from your messages.",
            "Local",
            ODL.Sky,
        ),
        Capability(
            OriginIcons.Layers,
            "Spaces",
            "Contextual environments that group memory and files by project or area of life.",
            "Local",
            ODL.Violet,
        ),
        Capability(
            OriginIcons.BookOpen,
            "Documents",
            "Markdown, plain text and PDFs are read on this device, searchable and portable in a backup.",
            "Local",
            ODL.Sky,
        ),
        Capability(
            OriginIcons.Cpu,
            "Model Hub",
            "Discover models on your own OpenAI-compatible endpoint, or search the public GGUF catalogue. Origin local always remains the floor.",
            "Live",
            ODL.Sky,
        ),
        Capability(
            OriginIcons.WandSparkles,
            "Planning & sub-agents",
            "Visible multi-step plans with checkpoints, a stop control and specialist sub-agents.",
            "Live",
            ODL.Violet,
        ),
        Capability(
            OriginIcons.Zap,
            "Tools & skills",
            "Reusable capabilities with declared permissions, run by hand or through a plan.",
            "Live",
            ODL.Amber,
        ),
        Capability(
            OriginIcons.Globe,
            "MCP / UTCP",
            "Register an endpoint, probe exactly what answers, and keep secrets on this device.",
            "Live",
            ODL.Rose,
        ),
        Capability(
            OriginIcons.Compass,
            "Local directory",
            "A structured, on-device list of agents with transport, skills and a self entry synced from the agent card.",
            "Live",
            ODL.Mint,
        ),
        Capability(
            OriginIcons.Compass,
            "A2A agent card",
            "A standards-shaped discovery document: identity, skills, transport and protocol version.",
            "Ring 3",
            ODL.Amber,
        ),
        Capability(
            OriginIcons.Smartphone,
            "Cross-device handoff",
            "A transfer token and a portable snapshot resume the same context on another Origin device.",
            "Ring 3",
            ODL.Mint,
        ),
        Capability(
            OriginIcons.Fingerprint,
            "Device registry",
            "Paired devices are remembered locally, with the transport, first link and last seen time.",
            "Ring 3",
            ODL.Sky,
        ),
    )

    val ahead = listOf(
        Capability(
            OriginIcons.Radio,
            "Hosted relay",
            "An always-on relay is not shipped. Today you bring your own endpoint; nothing here pretends a hosted service exists.",
            "Not shipped",
            ODL.TextMuted,
        ),
        Capability(
            OriginIcons.Globe,
            "Hosted public directory",
            "The directory is local and yours. A public discovery service would need hosting, moderation and a privacy model.",
            "Not shipped",
            ODL.TextMuted,
        ),
        Capability(
            OriginIcons.Box,
            "Play Store listing",
            "Release APKs are signed with Origin's protected keystore. Publishing to Google Play still needs a Play Console listing and review.",
            "Not shipped",
            ODL.TextMuted,
        ),
    )

    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 124.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            GlassCard(glow = ODL.Amber, contentPadding = 22.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconTile(OriginIcons.Compass, ODL.Amber, size = 46.dp, iconSize = 21.dp)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        StatusPill("Ring 3 · foundations", color = ODL.Amber)
                        Spacer(Modifier.height(9.dp))
                        Text(
                            text = "The ecosystem begins here",
                            style = MaterialTheme.typography.headlineSmall,
                            color = ODL.Text,
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "An agent card, a transfer token and a portable snapshot make continuity real today. Models, plans, skills and MCP run locally; only hosted infrastructure is marked as not shipped.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ODL.TextMuted,
                )
            }
        }

        item { SectionHeading(eyebrow = "Today", title = "Available now") }

        items(delivered, key = { it.title }) { capability ->
            CapabilityCard(capability)
        }

        item { SectionHeading(eyebrow = "Honest gaps", title = "Not shipped yet") }

        items(ahead, key = { it.title }) { capability ->
            CapabilityCard(capability, muted = true)
        }

        item {
            GlassCard(contentPadding = 20.dp) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Backend",
                            style = MaterialTheme.typography.titleMedium,
                            color = ODL.Text,
                        )
                        Spacer(Modifier.weight(1f))
                        StatusPill("Configured", color = ODL.Sky)
                    }
                    Spacer(Modifier.height(10.dp))
                    InfoRowValue("Project", io.originlabs.originagent.core.AppwriteConfig.PROJECT_NAME)
                    InfoRowValue("Region", "Appwrite Cloud · fra")
                    InfoRowValue("Endpoint", io.originlabs.originagent.core.AppwriteConfig.ENDPOINT)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Client builds carry only the endpoint and project ID. Server keys never leave the server.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ODL.TextMuted,
                    )
                }
            }
        }
    }
}

@Composable
private fun ContinuityTab(
    viewModel: OriginViewModel,
    onExport: () -> Unit,
    onImport: () -> Unit,
) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var showRename by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            now = System.currentTimeMillis()
        }
    }

    val token = viewModel.pairingToken
    val seconds = token.secondsLeft(now)

    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 124.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            GlassCard(contentPadding = 20.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconTile(OriginIcons.Smartphone, ODL.Mint, size = 46.dp, iconSize = 21.dp)
                    Spacer(Modifier.width(13.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = viewModel.device.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = ODL.Text,
                        )
                        Text(
                            text = "${viewModel.device.platform} · ${viewModel.device.shortId} · v${viewModel.device.appVersion}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ODL.TextMuted,
                        )
                    }
                    StatusPill("This device", color = ODL.Mint)
                }
                Spacer(Modifier.height(14.dp))
                GhostAction(
                    text = "Rename this device",
                    onClick = { showRename = true },
                    icon = OriginIcons.Settings2,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        item {
            GlassCard(contentPadding = 22.dp) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Transfer token",
                            style = MaterialTheme.typography.titleMedium,
                            color = ODL.Text,
                        )
                        Spacer(Modifier.weight(1f))
                        OriginIconButton(
                            icon = OriginIcons.RefreshCw,
                            contentDescription = "New token",
                            onClick = { viewModel.rotatePairingToken() },
                            diameter = 36.dp,
                            iconSize = 15.dp,
                            tint = ODL.Mint,
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = token.code,
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 4.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                        color = ODL.Text,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StatusPill(
                            text = if (seconds > 0) {
                                "Expires in %02d:%02d".format(seconds / 60, seconds % 60)
                            } else {
                                "Expired"
                            },
                            color = if (seconds > 0) ODL.Mint else ODL.Rose,
                        )
                        Spacer(Modifier.width(8.dp))
                        Tag("${token.fingerprint}", ODL.TextMuted)
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "The token is embedded in the handoff package; the receiving device checks that it is well-formed and unexpired. It is a possession factor for a transfer, not a password.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ODL.TextMuted,
                    )
                }
            }
        }

        item {
            GlassCard(contentPadding = 20.dp) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Cross-device handoff",
                            style = MaterialTheme.typography.titleMedium,
                            color = ODL.Text,
                        )
                        Spacer(Modifier.weight(1f))
                        StatusPill("Ring 3", color = ODL.Amber)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Carry this workspace to another Origin device through the system share sheet or file picker. The snapshot replaces the receiving device's local workspace.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ODL.TextMuted,
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        GradientAction(
                            text = "Create handoff",
                            onClick = onExport,
                            icon = OriginIcons.Upload,
                            modifier = Modifier.weight(1f),
                        )
                        GhostAction(
                            text = "Restore",
                            onClick = onImport,
                            icon = OriginIcons.Download,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "${viewModel.handoffCount} handoff${if (viewModel.handoffCount == 1) "" else "s"} received on this device.",
                        style = MaterialTheme.typography.labelSmall,
                        color = ODL.TextMuted,
                    )
                }
            }
        }

        item {
            SectionHeading(
                eyebrow = "Registry",
                title = "Linked devices",
                trailing = {
                    Tag("${viewModel.linkedDevices.size}", ODL.TextMuted)
                },
            )
        }

        if (viewModel.linkedDevices.isEmpty()) {
            item {
                EmptyState(
                    icon = OriginIcons.Smartphone,
                    title = "No linked devices",
                    body = "Restore a handoff package from another Origin device and it will be registered here.",
                    modifier = Modifier.padding(vertical = 24.dp),
                )
            }
        } else {
            items(viewModel.linkedDevices, key = { it.id }) { device ->
                LinkedDeviceRow(device, onUnlink = { viewModel.unlinkDevice(device.id) })
            }
        }

        item {
            GlassCard(contentPadding = 20.dp) {
                Column {
                    Text(
                        text = "How continuity works",
                        style = MaterialTheme.typography.titleMedium,
                        color = ODL.Text,
                    )
                    Spacer(Modifier.height(12.dp))
                    StepRow(1, "Issue", "A short-lived token is issued for this device.")
                    StepRow(2, "Carry", "The handoff document travels by file or share sheet.")
                    StepRow(3, "Check", "The receiving device checks the schema and token, applies the snapshot and registers the sender.")
                }
            }
        }
    }

    if (showRename) {
        RenameDeviceDialog(
            current = viewModel.device.name,
            onDismiss = { showRename = false },
            onConfirm = { name ->
                viewModel.renameDevice(name)
                showRename = false
            },
        )
    }
}

@Composable
private fun DeveloperTab(
    viewModel: OriginViewModel,
    onCopy: (String) -> Unit,
    onShare: () -> Unit,
) {
    val cardJson = remember(viewModel.memories.size, viewModel.spaces.size) {
        viewModel.agentCardJson()
    }
    val envelope = remember { viewModel.a2aEnvelopePreview() }

    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 124.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            GlassCard(glow = ODL.Sky, contentPadding = 20.dp) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconTile(OriginIcons.Code2, ODL.Sky, size = 42.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = "A2A surface",
                                style = MaterialTheme.typography.titleMedium,
                                color = ODL.Text,
                            )
                            Text(
                                text = "Agent card + JSON-RPC 2.0",
                                style = MaterialTheme.typography.labelSmall,
                                color = ODL.TextMuted,
                            )
                        }
                        StatusPill("v${Ecosystem.A2A_PROTOCOL_VERSION}", color = ODL.Sky)
                    }
                    Spacer(Modifier.height(14.dp))
                    InfoRowValue("Protocol", "A2A · ${Ecosystem.A2A_PROTOCOL_VERSION}")
                    InfoRowValue("Transport", "JSONRPC · local handoff")
                    InfoRowValue("Endpoint", Ecosystem.LOCAL_ENDPOINT)
                    InfoRowValue("Schema", Ecosystem.CARD_SCHEMA)
                }
            }
        }

        item {
            SectionHeading(eyebrow = "Discovery", title = "Agent card")
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GhostAction(
                    text = "Copy JSON",
                    onClick = { onCopy(cardJson) },
                    icon = OriginIcons.Copy,
                    modifier = Modifier.weight(1f),
                )
                GhostAction(
                    text = "Share",
                    onClick = onShare,
                    icon = OriginIcons.Share2,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        item { CodeBlock(cardJson) }

        item {
            SectionHeading(eyebrow = "Transport", title = "Message envelope")
        }

        item { CodeBlock(envelope, maxHeight = 190.dp) }

        item {
            GlassCard(contentPadding = 20.dp) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconTile(OriginIcons.Package, ODL.Violet, size = 38.dp, iconSize = 17.dp)
                        Spacer(Modifier.width(11.dp))
                        Text(
                            text = "SDK surface",
                            style = MaterialTheme.typography.titleMedium,
                            color = ODL.Text,
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "The card and envelope are stable enough to build against today. A distributable client package and hosted relay ship with the next Ring 3 milestone.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ODL.TextMuted,
                    )
                    Spacer(Modifier.height(10.dp))
                    InfoRowValue("Method", "message/send")
                    InfoRowValue("Part", "text/plain")
                    InfoRowValue("Auth", "local · none")
                }
            }
        }

        item {
            GlassCard(contentPadding = 20.dp) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconTile(OriginIcons.ShieldCheck, ODL.Mint, size = 38.dp, iconSize = 17.dp)
                        Spacer(Modifier.width(11.dp))
                        Text(
                            text = "Honest boundary",
                            style = MaterialTheme.typography.titleMedium,
                            color = ODL.Text,
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "There is no relay, hosted directory or live pairing in this build. What ships is the contract, the local registry and checked handoff; the card declares a local endpoint rather than pretending to be reachable.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ODL.TextMuted,
                    )
                }
            }
        }
    }
}

@Composable
private fun CapabilityCard(capability: Capability, muted: Boolean = false) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        contentPadding = 18.dp,
    ) {
        Row(verticalAlignment = Alignment.Top) {
            IconTile(
                icon = capability.icon,
                tint = capability.color.copy(alpha = if (muted) 0.62f else 1f),
                size = 42.dp,
            )
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = capability.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (muted) ODL.TextSecondary else ODL.Text,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                    )
                    Tag(
                        text = capability.state,
                        color = capability.color.copy(alpha = if (muted) 0.62f else 1f),
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = capability.body,
                    style = MaterialTheme.typography.bodySmall,
                    color = ODL.TextMuted,
                )
            }
        }
    }
}

@Composable
private fun LinkedDeviceRow(device: LinkedDevice, onUnlink: () -> Unit) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        contentPadding = 16.dp,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconTile(OriginIcons.Smartphone, ODL.Sky, size = 38.dp, iconSize = 17.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = device.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = ODL.Text,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "${device.platform} · ${device.transport} · ${formatDay(device.lastSeen)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = ODL.TextMuted,
                )
            }
            Pressable(
                onClick = onUnlink,
                modifier = Modifier
                    .clip(CircleShape)
                    .padding(6.dp),
            ) {
                Icon(
                    imageVector = OriginIcons.X,
                    contentDescription = "Unlink device",
                    tint = ODL.TextMuted,
                    modifier = Modifier.size(15.dp),
                )
            }
        }
    }
}

@Composable
private fun StepRow(index: Int, title: String, body: String) {
    Row(Modifier.padding(vertical = 6.dp)) {
        Box(
            Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(ODL.Mint.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = index.toString(),
                style = MaterialTheme.typography.labelSmall,
                color = ODL.Mint,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Spacer(Modifier.width(11.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = ODL.Text,
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = ODL.TextMuted,
            )
        }
    }
}

@Composable
private fun InfoRowValue(label: String, value: String) {
    Row(Modifier.padding(vertical = 3.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = ODL.TextMuted,
            modifier = Modifier.width(78.dp),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = ODL.TextSecondary,
        )
    }
}

@Composable
private fun RenameDeviceDialog(
    current: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var name by remember { mutableStateOf(current) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ODL.SurfaceRaised,
        shape = RoundedCornerShape(28.dp),
        title = {
            Text(
                text = "Rename this device",
                style = MaterialTheme.typography.headlineSmall,
                color = ODL.Text,
            )
        },
        text = {
            Column {
                Text(
                    text = "The name appears in agent cards and on devices that receive your handoff.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ODL.TextMuted,
                )
                Spacer(Modifier.height(12.dp))
                OriginField(
                    value = name,
                    onValueChange = { name = it },
                    label = "Device name",
                    placeholder = "Studio phone",
                )
            }
        },
        confirmButton = {
            GradientAction(
                text = "Save",
                onClick = { onConfirm(name) },
                enabled = name.isNotBlank(),
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = ODL.TextMuted)
            }
        },
    )
}

private fun copyText(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("Origin Agent", text))
}

private fun formatDay(at: Long): String {
    if (at <= 0L) return "never"
    return "linked " + DateTimeFormatter.ofPattern("d MMM")
        .withZone(ZoneId.systemDefault())
        .format(Instant.ofEpochMilli(at))
}
