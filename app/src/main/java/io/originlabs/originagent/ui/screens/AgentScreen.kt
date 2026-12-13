package io.originlabs.originagent.ui.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Send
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.originlabs.originagent.core.ChatMessage
import io.originlabs.originagent.core.MessageRole
import io.originlabs.originagent.ui.OriginViewModel
import io.originlabs.originagent.ui.components.AuroraBrush
import io.originlabs.originagent.ui.components.OriginSigil
import io.originlabs.originagent.ui.components.StatusPill
import io.originlabs.originagent.ui.components.ThinkingDots
import io.originlabs.originagent.ui.theme.ODL
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun AgentScreen(
    viewModel: OriginViewModel,
    onSettings: () -> Unit,
) {
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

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
        AgentHeader(viewModel, onSettings)

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            items(viewModel.messages, key = { it.id }) { message ->
                Box(Modifier.animateItem()) {
                    MessageRow(message)
                }
            }
            if (viewModel.thinking) {
                item(key = "thinking") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OriginSigil(diameter = 30.dp)
                        Spacer(Modifier.width(12.dp))
                        ThinkingDots()
                    }
                }
            }
        }

        SuggestionRail(onPick = { viewModel.send(it) })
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
private fun AgentHeader(viewModel: OriginViewModel, onSettings: () -> Unit) {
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
                    text = "On-device · deterministic",
                    style = MaterialTheme.typography.labelSmall,
                    color = ODL.TextMuted,
                )
            }
        }
        StatusPill("Local", color = ODL.Mint)
        Spacer(Modifier.width(8.dp))
        Text(
            text = "•••",
            style = MaterialTheme.typography.titleMedium,
            color = ODL.TextMuted,
            modifier = Modifier
                .clip(CircleShape)
                .clickable(onClick = onSettings)
                .padding(horizontal = 10.dp, vertical = 6.dp),
        )
    }
}

@Composable
private fun MessageRow(message: ChatMessage) {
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
                        .fillMaxWidth(0.86f)
                        .clip(RoundedCornerShape(22.dp, 22.dp, 6.dp, 22.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    ODL.Mint.copy(alpha = 0.18f),
                                    ODL.Sky.copy(alpha = 0.10f),
                                ),
                            ),
                        )
                        .border(
                            1.dp,
                            Brush.verticalGradient(
                                listOf(ODL.Mint.copy(alpha = 0.36f), ODL.Sky.copy(alpha = 0.10f)),
                            ),
                            RoundedCornerShape(22.dp, 22.dp, 6.dp, 22.dp),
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
            }
        }
    }
}

@Composable
private fun SuggestionRail(onPick: (String) -> Unit) {
    val prompts = listOf("help", "remember launch is Friday", "my spaces", "ring")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        prompts.forEach { prompt ->
            Text(
                text = prompt,
                style = MaterialTheme.typography.labelSmall,
                color = ODL.TextSecondary,
                modifier = Modifier
                    .clip(RoundedCornerShape(11.dp))
                    .background(ODL.SurfaceRaised.copy(alpha = 0.7f))
                    .border(1.dp, ODL.LineSoft, RoundedCornerShape(11.dp))
                    .clickable { onPick(prompt) }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            )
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
    Box(
        Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 108.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(ODL.Surface.copy(alpha = 0.96f))
                .border(1.dp, ODL.LineSoft, RoundedCornerShape(26.dp))
                .padding(start = 20.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.weight(1f)) {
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
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        if (canSend) {
                            AuroraBrush
                        } else {
                            Brush.verticalGradient(listOf(ODL.SurfaceRaised, ODL.SurfaceRaised))
                        },
                    )
                    .clickable(enabled = canSend, onClick = onSend),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Send,
                    contentDescription = "Send",
                    tint = if (canSend) ODL.TextOnAccent else ODL.TextMuted,
                    modifier = Modifier.size(19.dp),
                )
            }
        }
    }
}

private fun formatTime(at: Long): String {
    if (at <= 0L) return "now"
    return DateTimeFormatter.ofPattern("HH:mm")
        .withZone(ZoneId.systemDefault())
        .format(Instant.ofEpochMilli(at))
}
