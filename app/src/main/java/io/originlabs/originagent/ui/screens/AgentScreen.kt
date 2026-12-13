package io.originlabs.originagent.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.originlabs.originagent.core.ChatMessage
import io.originlabs.originagent.core.MessageRole
import io.originlabs.originagent.ui.OriginViewModel
import io.originlabs.originagent.ui.components.AuroraBrush
import io.originlabs.originagent.ui.components.GlassCard
import io.originlabs.originagent.ui.components.GradientAction
import io.originlabs.originagent.ui.components.IconTile
import io.originlabs.originagent.ui.components.OriginIconButton
import io.originlabs.originagent.ui.components.OriginSigil
import io.originlabs.originagent.ui.components.Pressable
import io.originlabs.originagent.ui.components.StatusPill
import io.originlabs.originagent.ui.components.ThinkingDots
import io.originlabs.originagent.ui.icons.OriginIcons
import io.originlabs.originagent.ui.theme.ODL
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun AgentScreen(
    viewModel: OriginViewModel,
    onSettings: () -> Unit,
    onOpenModels: () -> Unit,
) {
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val haptics = LocalHapticFeedback.current
    val context = LocalContext.current

    LaunchedEffect(viewModel.messages.size, viewModel.thinking) {
        val target = viewModel.messages.size + if (viewModel.thinking) 1 else 0
        if (target > 0) listState.animateScrollToItem((target - 1).coerceAtLeast(0))
    }

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .imePadding(),
    ) {
        AgentHeader(viewModel, onSettings, onOpenModels)

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            if (viewModel.messages.size <= 1) {
                item(key = "starters") {
                    StarterGrid { prompt ->
                        viewModel.send(prompt)
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                }
            }
            items(viewModel.messages, key = { it.id }) { message ->
                Box(Modifier.animateItem()) {
                    MessageRow(
                        message = message,
                        onCopy = {
                            copyToClipboard(context, message.text)
                            viewModel.note("Copied to the clipboard.")
                        },
                        onRemember = { viewModel.rememberMessage(message) },
                    )
                }
            }
            if (viewModel.thinking) {
                item(key = "thinking") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OriginSigil(diameter = 30.dp)
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = "Thinking",
                            style = MaterialTheme.typography.labelMedium,
                            color = ODL.TextMuted,
                        )
                        Spacer(Modifier.width(9.dp))
                        ThinkingDots()
                    }
                }
            }
        }

        SuggestionRail(
            onPick = { prompt ->
                viewModel.send(prompt)
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            },
        )
        Composer(
            value = input,
            onValueChange = { input = it },
            enabled = !viewModel.thinking,
            onSend = {
                val text = input.trim()
                if (text.isNotEmpty()) {
                    viewModel.send(text)
                    input = ""
                }
            },
        )
    }
}

@Composable
private fun AgentHeader(
    viewModel: OriginViewModel,
    onSettings: () -> Unit,
    onOpenModels: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OriginSigil(diameter = 34.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = "Origin",
                style = MaterialTheme.typography.titleLarge,
                color = ODL.Text,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(ODL.Mint),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "On-device · private",
                    style = MaterialTheme.typography.labelSmall,
                    color = ODL.TextMuted,
                )
            }
        }
        Pressable(
            onClick = onOpenModels,
            modifier = Modifier
                .clip(CircleShape)
                .padding(3.dp),
        ) {
            StatusPill(
                text = if (viewModel.modelRoute.runtime.name == "QVAC") "Model" else "Local",
                color = if (viewModel.modelRoute.runtime.name == "QVAC") ODL.Sky else ODL.Mint,
            )
        }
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
private fun StarterGrid(onPick: (String) -> Unit) {
    val starters = listOf(
        Starter(OriginIcons.Sparkles, "What can you do?", "See the honest capability list", ODL.Mint),
        Starter(OriginIcons.Database, "Remember the launch is Friday", "Keep a durable memory", ODL.Sky),
        Starter(OriginIcons.Layers, "Show my spaces", "Context grouped by life area", ODL.Violet),
        Starter(OriginIcons.Compass, "Ring status", "Where the product stands", ODL.Amber),
    )
    Column {
        GlassCard(shape = RoundedCornerShape(26.dp), glow = ODL.Mint, contentPadding = 22.dp) {
            Column {
                StatusPill("Ready", color = ODL.Mint)
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Where would you like to begin?",
                    style = MaterialTheme.typography.headlineSmall,
                    color = ODL.Text,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Conversation runs deterministically on this device. Memory and Spaces are yours to keep.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ODL.TextMuted,
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            starters.chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    pair.forEach { starter ->
                        StarterCard(starter, onPick, Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

private data class Starter(
    val icon: ImageVector,
    val title: String,
    val body: String,
    val tint: Color,
)

@Composable
private fun StarterCard(starter: Starter, onPick: (String) -> Unit, modifier: Modifier = Modifier) {
    Pressable(
        onClick = { onPick(starter.title) },
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(ODL.Surface.copy(alpha = 0.7f))
            .border(1.dp, ODL.LineSoft, RoundedCornerShape(20.dp)),
    ) {
        Column(Modifier.padding(15.dp)) {
            IconTile(starter.icon, starter.tint, size = 34.dp, iconSize = 16.dp, radius = 11.dp)
            Spacer(Modifier.height(11.dp))
            Text(
                text = starter.title,
                style = MaterialTheme.typography.labelLarge,
                color = ODL.Text,
                maxLines = 2,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = starter.body,
                style = MaterialTheme.typography.labelSmall,
                color = ODL.TextMuted,
                maxLines = 2,
            )
        }
    }
}

@Composable
private fun MessageRow(
    message: ChatMessage,
    onCopy: () -> Unit,
    onRemember: () -> Unit,
) {
    val fromUser = message.role == MessageRole.USER
    val time = remember(message.at) { formatTime(message.at) }

    if (fromUser) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
        ) {
            Column(horizontalAlignment = Alignment.End) {
                Box(
                    Modifier
                        .fillMaxWidth(0.88f)
                        .clip(RoundedCornerShape(24.dp, 24.dp, 8.dp, 24.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    ODL.SurfaceRaised.copy(alpha = 0.95f),
                                    ODL.Surface.copy(alpha = 0.95f),
                                ),
                            ),
                        )
                        .border(
                            1.dp,
                            Brush.verticalGradient(
                                listOf(ODL.LineBright, ODL.LineSoft),
                            ),
                            RoundedCornerShape(24.dp, 24.dp, 8.dp, 24.dp),
                        )
                        .padding(16.dp),
                ) {
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyLarge,
                        color = ODL.Text,
                    )
                }
                Spacer(Modifier.height(5.dp))
                Text(
                    text = "You · $time",
                    style = MaterialTheme.typography.labelSmall,
                    color = ODL.TextMuted,
                    modifier = Modifier.padding(end = 6.dp),
                )
            }
        }
    } else {
        Row(Modifier.fillMaxWidth()) {
            OriginSigil(diameter = 30.dp, animated = false)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Origin",
                        style = MaterialTheme.typography.labelLarge,
                        color = ODL.Mint,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = time,
                        style = MaterialTheme.typography.labelSmall,
                        color = ODL.TextMuted,
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyLarge,
                    color = ODL.TextSecondary,
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    MessageAction(OriginIcons.Copy, "Copy reply", onCopy)
                    MessageAction(OriginIcons.BookOpen, "Save to Library", onRemember)
                }
            }
        }
    }
}

@Composable
private fun MessageAction(icon: ImageVector, description: String, onClick: () -> Unit) {
    Pressable(
        onClick = onClick,
        modifier = Modifier
            .clip(RoundedCornerShape(9.dp))
            .padding(5.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = ODL.TextMuted,
            modifier = Modifier.size(14.dp),
        )
    }
}

@Composable
private fun SuggestionRail(onPick: (String) -> Unit) {
    val prompts = listOf(
        "help" to OriginIcons.Sparkles,
        "remember launch is Friday" to OriginIcons.Database,
        "my spaces" to OriginIcons.Layers,
        "ring" to OriginIcons.Compass,
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        prompts.forEach { (prompt, icon) ->
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(ODL.SurfaceRaised.copy(alpha = 0.68f))
                    .border(1.dp, ODL.LineSoft, RoundedCornerShape(12.dp))
                    .clickable { onPick(prompt) }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = ODL.TextMuted,
                    modifier = Modifier.size(12.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = prompt,
                    style = MaterialTheme.typography.labelSmall,
                    color = ODL.TextSecondary,
                )
            }
        }
    }
}

@Composable
private fun Composer(
    value: String,
    onValueChange: (String) -> Unit,
    enabled: Boolean,
    onSend: () -> Unit,
) {
    val canSend = value.isNotBlank() && enabled
    Column(
        Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(ODL.Surface.copy(alpha = 0.96f))
                .border(1.dp, ODL.LineSoft, RoundedCornerShape(28.dp))
                .padding(start = 20.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            Box(Modifier.weight(1f).padding(vertical = 6.dp)) {
                if (value.isEmpty()) {
                    Text(
                        text = "Message Origin…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ODL.TextMuted,
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = ODL.Text),
                    cursorBrush = SolidColor(ODL.Mint),
                    maxLines = 4,
                    enabled = enabled,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Spacer(Modifier.width(8.dp))
            Pressable(
                onClick = onSend,
                enabled = canSend,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        if (canSend) {
                            AuroraBrush
                        } else {
                            Brush.verticalGradient(listOf(ODL.SurfaceRaised, ODL.SurfaceRaised))
                        },
                    ),
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = OriginIcons.ArrowUp,
                        contentDescription = "Send",
                        tint = if (canSend) ODL.TextOnAccent else ODL.TextMuted,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = OriginIcons.ShieldCheck,
                contentDescription = null,
                tint = ODL.TextMuted,
                modifier = Modifier.size(12.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = "On-device · say “remember” to keep context",
                style = MaterialTheme.typography.labelSmall,
                color = ODL.TextMuted,
            )
        }
    }
}

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("Origin Agent", text))
}

private fun formatTime(at: Long): String {
    if (at <= 0L) return "now"
    return DateTimeFormatter.ofPattern("HH:mm")
        .withZone(ZoneId.systemDefault())
        .format(Instant.ofEpochMilli(at))
}
