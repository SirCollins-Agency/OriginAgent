package io.originlabs.originagent.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import io.originlabs.originagent.core.MessageRole
import io.originlabs.originagent.core.SkillRegistry
import io.originlabs.originagent.ui.OriginViewModel
import io.originlabs.originagent.ui.components.GlassCard
import io.originlabs.originagent.ui.components.IconTile
import io.originlabs.originagent.ui.components.OriginIconButton
import io.originlabs.originagent.ui.components.OriginSigil
import io.originlabs.originagent.ui.components.Pressable
import io.originlabs.originagent.ui.components.StatusPill
import io.originlabs.originagent.ui.icons.OriginIcons
import io.originlabs.originagent.ui.theme.ODL
import io.originlabs.originagent.ui.theme.OriginDisplay

/**
 * The hub behind Home's single Explore button.
 *
 * Everything that used to compete for attention on Home now lives here, in one
 * deliberate place: the Agent first, then the three rooms of the workspace.
 */
@Composable
fun ExploreScreen(
    viewModel: OriginViewModel,
    onOpenAgent: () -> Unit,
    onOpenSpaces: () -> Unit,
    onOpenNexus: () -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenSystems: (Int) -> Unit,
    onOpenAutomation: () -> Unit,
    onOpenPersonalisation: () -> Unit,
    onOpenExplorer: () -> Unit,
    onSettings: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 124.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "EXPLORE",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 3.sp),
                        color = ODL.Mint,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Your world, one tap away",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = OriginDisplay,
                            fontSize = 27.sp,
                        ),
                        color = ODL.Text,
                    )
                }
                OriginIconButton(
                    icon = OriginIcons.Settings2,
                    contentDescription = "Settings",
                    onClick = onSettings,
                    diameter = 42.dp,
                )
            }
        }

        item {
            AgentCard(viewModel = viewModel, onClick = onOpenAgent)
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SignalTile(
                    label = "Mode",
                    value = viewModel.accessLabel,
                    tint = ODL.Mint,
                    modifier = Modifier.weight(1f),
                )
                SignalTile(
                    label = "Memory",
                    value = "${viewModel.memories.size} kept",
                    tint = ODL.Sky,
                    modifier = Modifier.weight(1f),
                )
                SignalTile(
                    label = "Intelligence",
                    value = if (viewModel.activeLocalId.isNotBlank() || viewModel.activeModelId != "origin-local") "Model ready" else "Local",
                    tint = ODL.Violet,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        item {
            Text(
                text = "YOUR WORKSPACE",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.sp),
                color = ODL.TextMuted,
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ModuleCard(
                    icon = OriginIcons.Layers,
                    tint = ODL.Sky,
                    title = "Spaces",
                    subtitle = "${viewModel.spaces.size} contexts",
                    onClick = onOpenSpaces,
                    modifier = Modifier.weight(1f),
                )
                ModuleCard(
                    icon = OriginIcons.Compass,
                    tint = ODL.Violet,
                    title = "Nexus",
                    subtitle = "Rings & autonomy",
                    onClick = onOpenNexus,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ModuleCard(
                    icon = OriginIcons.Library,
                    tint = ODL.Amber,
                    title = "Library",
                    subtitle = "Everything kept",
                    onClick = onOpenLibrary,
                    modifier = Modifier.weight(1f),
                )
                ModuleCard(
                    icon = OriginIcons.Settings2,
                    tint = ODL.Mint,
                    title = "Settings",
                    subtitle = "Identity & data",
                    onClick = onSettings,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        item {
            Text(
                text = "INTELLIGENCE SYSTEMS",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.sp),
                color = ODL.TextMuted,
            )
        }

        item {
            ModuleCard(
                icon = OriginIcons.Cpu,
                tint = ODL.Mint,
                title = "Model Hub",
                subtitle = if (viewModel.modelConfig.enabled) {
                    "Endpoint connected · ${viewModel.endpointModels.size} models"
                } else {
                    "Discover models · use local"
                },
                onClick = { onOpenSystems(0) },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ModuleCard(
                    icon = OriginIcons.Clock,
                    tint = ODL.Mint,
                    title = "Automation",
                    subtitle = "${viewModel.automations.count { it.enabled }} running",
                    onClick = onOpenAutomation,
                    modifier = Modifier.weight(1f),
                )
                ModuleCard(
                    icon = OriginIcons.WandSparkles,
                    tint = ODL.Violet,
                    title = "Personalisation",
                    subtitle = if (viewModel.profile.isEmpty) "Not set" else "Profile stated",
                    onClick = onOpenPersonalisation,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        item {
            ModuleCard(
                icon = OriginIcons.Folder,
                tint = ODL.Amber,
                title = "Explorer",
                subtitle = "${viewModel.folders.size} folders · ${viewModel.items.size} items",
                onClick = onOpenExplorer,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ModuleCard(
                    icon = OriginIcons.GitBranch,
                    tint = ODL.Sky,
                    title = "Plans",
                    subtitle = "${viewModel.plans.size} plans · sub-agents",
                    onClick = { onOpenSystems(1) },
                    modifier = Modifier.weight(1f),
                )
                ModuleCard(
                    icon = OriginIcons.Zap,
                    tint = ODL.Amber,
                    title = "Skills",
                    subtitle = "${SkillRegistry.all.size} tools",
                    onClick = { onOpenSystems(2) },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ModuleCard(
                    icon = OriginIcons.Terminal,
                    tint = ODL.Violet,
                    title = "MCP & UTCP",
                    subtitle = "${viewModel.servers.size} endpoints",
                    onClick = { onOpenSystems(3) },
                    modifier = Modifier.weight(1f),
                )
                ModuleCard(
                    icon = OriginIcons.Compass,
                    tint = ODL.Mint,
                    title = "Directory",
                    subtitle = "${viewModel.directoryEntries.size} agents",
                    onClick = { onOpenSystems(4) },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        item {
            GlassCard(contentPadding = 18.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OriginSigil(diameter = 34.dp, animated = false)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = "Private by default",
                            style = MaterialTheme.typography.titleSmall,
                            color = ODL.Text,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "${viewModel.memories.size} memories and " +
                                "${viewModel.items.size} files kept on this device · nothing leaves it",
                            style = MaterialTheme.typography.labelSmall,
                            color = ODL.TextMuted,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AgentCard(viewModel: OriginViewModel, onClick: () -> Unit) {
    val lastMessage = viewModel.messages.lastOrNull { it.role == MessageRole.ORIGIN }
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        glow = ODL.Mint,
        onClick = onClick,
        contentPadding = 22.dp,
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(58.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    ODL.Mint.copy(alpha = 0.24f),
                                    ODL.Sky.copy(alpha = 0.16f),
                                ),
                            ),
                        )
                        .border(1.dp, ODL.Mint.copy(alpha = 0.34f), RoundedCornerShape(20.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = OriginIcons.Sparkles,
                        contentDescription = null,
                        tint = ODL.Mint,
                        modifier = Modifier.size(26.dp),
                    )
                }
                Spacer(Modifier.width(15.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Agent",
                        style = MaterialTheme.typography.titleLarge,
                        color = ODL.Text,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "Talk to Origin",
                        style = MaterialTheme.typography.bodySmall,
                        color = ODL.TextSecondary,
                    )
                }
                StatusPill("On-device", color = ODL.Mint)
            }

            if (lastMessage != null) {
                Spacer(Modifier.height(16.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(ODL.SurfaceSunken.copy(alpha = 0.55f))
                        .padding(14.dp),
                ) {
                    Text(
                        text = lastMessage.text,
                        style = MaterialTheme.typography.bodySmall,
                        color = ODL.TextSecondary,
                        maxLines = 2,
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Continue",
                    style = MaterialTheme.typography.labelLarge,
                    color = ODL.Mint,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.weight(1f))
                Icon(
                    imageVector = OriginIcons.ArrowRight,
                    contentDescription = null,
                    tint = ODL.Mint,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun SignalTile(
    label: String,
    value: String,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    GlassCard(modifier = modifier, shape = RoundedCornerShape(20.dp), contentPadding = 14.dp) {
        Column {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp, fontSize = 9.sp),
                color = ODL.TextMuted,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = tint,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun ModuleCard(
    icon: ImageVector,
    tint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Pressable(
        onClick = onClick,
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(ODL.Surface.copy(alpha = 0.72f))
            .border(1.dp, ODL.LineSoft, RoundedCornerShape(24.dp)),
    ) {
        Column(Modifier.padding(18.dp)) {
            IconTile(icon, tint, size = 42.dp, iconSize = 19.dp, radius = 14.dp)
            Spacer(Modifier.height(16.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = ODL.Text,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = ODL.TextMuted,
            )
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(tint),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Open",
                    style = MaterialTheme.typography.labelSmall,
                    color = tint,
                )
                Spacer(Modifier.weight(1f))
                Icon(
                    imageVector = OriginIcons.ArrowRight,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(15.dp),
                )
            }
        }
    }
}
