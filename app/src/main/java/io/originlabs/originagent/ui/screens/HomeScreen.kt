package io.originlabs.originagent.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.originlabs.originagent.core.ChatMessage
import io.originlabs.originagent.core.MessageRole
import io.originlabs.originagent.ui.OriginViewModel
import io.originlabs.originagent.ui.components.AuroraBrush
import io.originlabs.originagent.ui.components.GlassCard
import io.originlabs.originagent.ui.components.GradientAction
import io.originlabs.originagent.ui.components.IconTile
import io.originlabs.originagent.ui.components.OriginIconButton
import io.originlabs.originagent.ui.components.OriginSigil
import io.originlabs.originagent.ui.components.PresenceOrb
import io.originlabs.originagent.ui.components.Pressable
import io.originlabs.originagent.ui.components.SectionHeading
import io.originlabs.originagent.ui.components.StatTile
import io.originlabs.originagent.ui.components.StatusPill
import io.originlabs.originagent.ui.components.accentFor
import io.originlabs.originagent.ui.components.spaceBrush
import io.originlabs.originagent.ui.icons.OriginIcons
import io.originlabs.originagent.ui.theme.ODL
import io.originlabs.originagent.ui.theme.OriginDisplay
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HomeScreen(
    viewModel: OriginViewModel,
    onOpenAgent: () -> Unit,
    onOpenSpaces: () -> Unit,
    onOpenNexus: () -> Unit,
    onOpenLibrary: () -> Unit,
    onSettings: () -> Unit,
    onAsk: (String) -> Unit,
) {
    val greeting = remember { greetingFor(LocalTime.now().hour) }
    val date = remember {
        LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault()))
    }
    val lastAgent = viewModel.messages.lastOrNull { it.role == MessageRole.ORIGIN }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 128.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        item { BrandBar(viewModel, onSettings) }

        item {
            Column {
                Text(
                    text = date.uppercase(Locale.getDefault()),
                    style = MaterialTheme.typography.labelSmall,
                    color = ODL.TextMuted,
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "$greeting.",
                    style = MaterialTheme.typography.displaySmall,
                    color = ODL.Text,
                )
                Text(
                    text = "What should we make possible?",
                    style = MaterialTheme.typography.displaySmall.copy(brush = AuroraBrush),
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "One agent for thought, memory and action — private by default, on this device.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ODL.TextSecondary,
                )
            }
        }

        item { AskBar(onOpenAgent) }

        item {
            GlassCard(glow = ODL.Mint, onClick = onOpenAgent, contentPadding = 22.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PresenceOrb(92.dp)
                    Spacer(Modifier.width(18.dp))
                    Column(Modifier.weight(1f)) {
                        StatusPill("On-device")
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Origin is present",
                            style = MaterialTheme.typography.titleLarge,
                            color = ODL.Text,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Guest Mode · no account needed · nothing leaves this device",
                            style = MaterialTheme.typography.bodySmall,
                            color = ODL.TextMuted,
                        )
                    }
                }
                Spacer(Modifier.height(18.dp))
                GradientAction(
                    text = "Talk to Origin",
                    onClick = onOpenAgent,
                    modifier = Modifier.fillMaxWidth(),
                    icon = OriginIcons.MessageSquare,
                    trailingIcon = OriginIcons.ArrowUp,
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickAction(
                    "New chat",
                    "Start with a thought",
                    OriginIcons.Sparkles,
                    ODL.Mint,
                    onOpenAgent,
                    Modifier.weight(1f),
                )
                QuickAction(
                    "Spaces",
                    "Context, grouped",
                    OriginIcons.Layers,
                    ODL.Sky,
                    onOpenSpaces,
                    Modifier.weight(1f),
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickAction(
                    "Nexus",
                    "Ring 3 · continuity",
                    OriginIcons.Compass,
                    ODL.Violet,
                    onOpenNexus,
                    Modifier.weight(1f),
                )
                QuickAction(
                    "Library",
                    "Everything kept",
                    OriginIcons.Library,
                    ODL.Amber,
                    onOpenLibrary,
                    Modifier.weight(1f),
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile(
                    value = viewModel.messages.count { it.role == MessageRole.USER }.toString(),
                    label = "MESSAGES",
                    accent = ODL.Mint,
                    icon = OriginIcons.MessageSquare,
                    modifier = Modifier.weight(1f),
                )
                StatTile(
                    value = viewModel.memories.size.toString(),
                    label = "MEMORIES",
                    accent = ODL.Sky,
                    icon = OriginIcons.Database,
                    modifier = Modifier.weight(1f),
                )
                StatTile(
                    value = viewModel.spaces.size.toString(),
                    label = "SPACES",
                    accent = ODL.Violet,
                    icon = OriginIcons.Layers,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        item {
            Column {
                SectionHeading(eyebrow = "Try asking", title = "Start with a thought")
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PromptChip(OriginIcons.Sparkles, "What can you do?", onAsk)
                    PromptChip(OriginIcons.Layers, "Show my spaces", onAsk)
                    PromptChip(OriginIcons.Compass, "Ring status", onAsk)
                    PromptChip(OriginIcons.Database, "Remember the launch is Friday", onAsk)
                }
            }
        }

        if (lastAgent != null) {
            item {
                ContinueCard(lastAgent, onOpenAgent)
            }
        }

        item {
            SectionHeading(
                eyebrow = "Context",
                title = "Your Spaces",
                trailing = {
                    Text(
                        text = "View all",
                        style = MaterialTheme.typography.labelSmall,
                        color = ODL.Mint,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onOpenSpaces)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                },
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(viewModel.spaces, key = { it.id }) { space ->
                    val index = viewModel.spaces.indexOf(space).coerceAtLeast(0)
                    SpacePreviewCard(
                        name = space.name,
                        purpose = space.purpose,
                        memories = viewModel.memoriesIn(space.id),
                        index = index,
                        onClick = onOpenSpaces,
                    )
                }
            }
        }

        item { RingProgressCard(onOpenNexus) }
    }
}

@Composable
private fun BrandBar(viewModel: OriginViewModel, onSettings: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        OriginSigil(diameter = 34.dp, animated = false)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = "ORIGIN",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = OriginDisplay,
                    letterSpacing = 5.sp,
                    fontSize = 15.sp,
                ),
                color = ODL.Text,
            )
            Text(
                text = "PERSONAL AGENT",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = ODL.TextMuted,
            )
        }
        StatusPill(
            text = viewModel.accessLabel,
            color = if (viewModel.identity.email != null) ODL.Sky else ODL.Mint,
        )
        Spacer(Modifier.width(8.dp))
        OriginIconButton(
            icon = OriginIcons.Settings2,
            contentDescription = "Settings",
            onClick = onSettings,
            diameter = 40.dp,
        )
    }
}

@Composable
private fun AskBar(onOpenAgent: () -> Unit) {
    GlassCard(
        shape = RoundedCornerShape(24.dp),
        contentPadding = 14.dp,
        onClick = onOpenAgent,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconTile(OriginIcons.Sparkles, ODL.Mint, size = 40.dp, iconSize = 18.dp)
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = "Ask Origin anything",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ODL.TextSecondary,
                )
                Text(
                    text = "Local intelligence, instantly available",
                    style = MaterialTheme.typography.labelSmall,
                    color = ODL.TextMuted,
                )
            }
            Box(
                Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(ODL.SurfaceRaised)
                    .border(1.dp, ODL.LineSoft, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = OriginIcons.ArrowUp,
                    contentDescription = null,
                    tint = ODL.Mint,
                    modifier = Modifier.size(17.dp),
                )
            }
        }
    }
}

@Composable
private fun QuickAction(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Pressable(
        onClick = onClick,
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(ODL.Surface.copy(alpha = 0.72f))
            .border(1.dp, ODL.LineSoft, RoundedCornerShape(22.dp)),
    ) {
        Column(Modifier.padding(16.dp)) {
            IconTile(icon, tint, size = 38.dp, iconSize = 18.dp, radius = 13.dp)
            Spacer(Modifier.height(13.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = ODL.Text,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = ODL.TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun PromptChip(icon: ImageVector, text: String, onAsk: (String) -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(15.dp))
            .background(ODL.SurfaceRaised.copy(alpha = 0.72f))
            .border(1.dp, ODL.LineSoft, RoundedCornerShape(15.dp))
            .clickable { onAsk(text) }
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = ODL.TextMuted,
            modifier = Modifier.size(14.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = ODL.TextSecondary,
        )
    }
}

@Composable
private fun ContinueCard(message: ChatMessage, onOpenAgent: () -> Unit) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        onClick = onOpenAgent,
        contentPadding = 20.dp,
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconTile(OriginIcons.MessageSquare, ODL.Sky, size = 34.dp, iconSize = 15.dp, radius = 11.dp)
                Spacer(Modifier.width(10.dp))
                StatusPill("Continue", color = ODL.Sky)
                Spacer(Modifier.weight(1f))
                Icon(
                    imageVector = OriginIcons.ArrowRight,
                    contentDescription = null,
                    tint = ODL.TextMuted,
                    modifier = Modifier.size(16.dp),
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = message.text,
                style = MaterialTheme.typography.bodyMedium,
                color = ODL.TextSecondary,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SpacePreviewCard(
    name: String,
    purpose: String,
    memories: Int,
    index: Int,
    onClick: () -> Unit,
) {
    Pressable(
        onClick = onClick,
        modifier = Modifier
            .width(180.dp)
            .height(156.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(spaceBrush(index))
            .border(
                1.dp,
                Brush.linearGradient(listOf(ODL.LineBright, ODL.LineSoft)),
                RoundedCornerShape(24.dp),
            ),
    ) {
        Box(Modifier.padding(18.dp)) {
            Text(
                text = name.take(1).uppercase(Locale.getDefault()),
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 76.sp),
                color = ODL.Text.copy(alpha = 0.045f),
                modifier = Modifier.align(Alignment.BottomEnd),
            )
            Column {
                Icon(
                    imageVector = OriginIcons.Layers,
                    contentDescription = null,
                    tint = accentFor(index),
                    modifier = Modifier.size(17.dp),
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium,
                    color = ODL.Text,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = purpose.ifBlank { "A space for context." },
                    style = MaterialTheme.typography.bodySmall,
                    color = ODL.TextSecondary.copy(alpha = 0.9f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = "$memories ${if (memories == 1) "memory" else "memories"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = accentFor(index),
                )
            }
        }
    }
}

private data class RingRow(
    val index: Int,
    val name: String,
    val state: String,
    val fraction: Float,
    val color: Color,
)

@Composable
private fun RingProgressCard(onOpenNexus: () -> Unit) {
    val rows = listOf(
        RingRow(0, "Trust & foundation", "Delivered", 1f, ODL.Mint),
        RingRow(1, "Essential intelligence", "Live shell", 0.55f, ODL.Sky),
        RingRow(2, "Autonomous intelligence", "Ahead", 0f, ODL.Violet),
        RingRow(3, "Universal ecosystem", "Foundations", 0.4f, ODL.Amber),
    )
    GlassCard(contentPadding = 22.dp) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Development rings",
                    style = MaterialTheme.typography.titleMedium,
                    color = ODL.Text,
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = "Honest status",
                    style = MaterialTheme.typography.labelSmall,
                    color = ODL.TextMuted,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onOpenNexus)
                        .padding(4.dp),
                )
            }
            Spacer(Modifier.height(16.dp))
            rows.forEach { row ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(row.color.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = row.index.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = row.color,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = row.name,
                        style = MaterialTheme.typography.bodySmall,
                        color = ODL.TextSecondary,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = row.state,
                        style = MaterialTheme.typography.labelSmall,
                        color = row.color,
                    )
                }
                Spacer(Modifier.height(8.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(ODL.LineSoft),
                ) {
                    if (row.fraction > 0f) {
                        Box(
                            Modifier
                                .fillMaxWidth(row.fraction)
                                .height(5.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(row.color.copy(alpha = 0.5f), row.color),
                                    ),
                                ),
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
            }
            Text(
                text = "Ring 3 foundations are in this build: an A2A agent card, device identity and verified cross-device handoff. Ring 2 planning, tools and automation remain ahead.",
                style = MaterialTheme.typography.bodySmall,
                color = ODL.TextMuted,
            )
        }
    }
}

private fun greetingFor(hour: Int): String = when (hour) {
    in 5..11 -> "Good morning"
    in 12..16 -> "Good afternoon"
    in 17..21 -> "Good evening"
    else -> "Still awake"
}
