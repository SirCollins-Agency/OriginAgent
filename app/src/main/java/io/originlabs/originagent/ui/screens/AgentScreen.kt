package io.originlabs.originagent.ui.screens

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.originlabs.originagent.core.ChatMessage
import io.originlabs.originagent.core.MessageRole
import io.originlabs.originagent.ui.OriginViewModel
import io.originlabs.originagent.ui.components.AuroraBrush
import io.originlabs.originagent.ui.components.GlassCard
import io.originlabs.originagent.ui.components.IconTile
import io.originlabs.originagent.ui.components.OriginIconButton
import io.originlabs.originagent.ui.components.OriginSigil
import io.originlabs.originagent.ui.components.Pressable
import io.originlabs.originagent.ui.components.StatusPill
import io.originlabs.originagent.ui.components.ThinkingDots
import io.originlabs.originagent.ui.icons.OriginIcons
import io.originlabs.originagent.ui.theme.ODL
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Origin Interaction — the primary chat surface.
 *
 * It is deliberately calm on first launch and increasingly capable as a
 * conversation grows. Suggestions, voice, files, memory and model choice are
 * available without crowding the one essential control: the composer.
 */
@Composable
fun AgentScreen(
    viewModel: OriginViewModel,
    onSettings: () -> Unit,
    onOpenModels: () -> Unit,
    onOpenSpaces: () -> Unit = {},
    onOpenLibrary: () -> Unit = {},
    onOpenAutomation: () -> Unit = {},
    onOpenNexus: () -> Unit = {},
) {
    var input by remember { mutableStateOf("") }
    var copiedId by remember { mutableStateOf<String?>(null) }
    var editingMessage by remember { mutableStateOf<ChatMessage?>(null) }
    var reviewingId by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()
    val haptics = LocalHapticFeedback.current
    val context = LocalContext.current

    val speechLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
            if (!spoken.isNullOrEmpty()) {
                input = spoken
                viewModel.note("Voice captured. Review it, then send when you are ready.")
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
        }
    }

    val documentLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
            viewModel.importDocument(uri)
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    LaunchedEffect(copiedId) {
        if (copiedId != null) {
            delay(1400)
            copiedId = null
        }
    }

    LaunchedEffect(viewModel.messages.size, viewModel.thinking) {
        val target = viewModel.messages.size + if (viewModel.thinking) 1 else 0
        if (target > 0) listState.animateScrollToItem((target - 1).coerceAtLeast(0))
    }

    fun sendPrompt(prompt: String) {
        val trimmed = prompt.trim()
        if (trimmed.isEmpty() || viewModel.thinking) return
        viewModel.send(trimmed)
        input = ""
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    fun launchVoice() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM,
            )
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault().toLanguageTag())
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to Origin")
        }
        runCatching { speechLauncher.launch(intent) }
            .onFailure { viewModel.note("Voice input is not available on this device.") }
    }

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .imePadding(),
    ) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            AgentHeader(viewModel, onSettings, onOpenModels)
        }

        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxWidth().widthIn(max = 760.dp),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                if (viewModel.messages.size <= 1) {
                    item(key = "starters") {
                        StarterGrid(::sendPrompt)
                    }
                }
                items(viewModel.messages, key = { it.id }) { message ->
                    Box(Modifier.animateItem()) {
                        MessageRow(
                            message = message,
                            copied = copiedId == message.id,
                            reviewing = reviewingId == message.id,
                            enabled = !viewModel.thinking,
                            onCopy = {
                                copyToClipboard(context, message.text)
                                copiedId = message.id
                                viewModel.note("Copied to the clipboard.")
                            },
                            onRemember = { viewModel.rememberMessage(message) },
                            onEdit = { editingMessage = message },
                            onReview = {
                                reviewingId = if (reviewingId == message.id) null else message.id
                            },
                            onResend = {
                                viewModel.resendMessage(message.id)
                                input = ""
                            },
                            onDelete = {
                                viewModel.deleteMessage(message.id)
                                if (reviewingId == message.id) reviewingId = null
                            },
                            onOpenSpaces = onOpenSpaces,
                            onOpenLibrary = onOpenLibrary,
                            onOpenAutomation = onOpenAutomation,
                            onOpenNexus = onOpenNexus,
                            onOpenModels = onOpenModels,
                        )
                    }
                }
                if (viewModel.thinking) {
                    item(key = "thinking") {
                        ThinkingBubble()
                    }
                }
            }
        }

        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
            SuggestionRail(
                viewModel = viewModel,
                onPick = ::sendPrompt,
            )
        }
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
            Composer(
                value = input,
                onValueChange = { input = it },
                enabled = !viewModel.thinking,
                onSend = { sendPrompt(input) },
                onVoice = ::launchVoice,
                onAttach = { documentLauncher.launch(arrayOf("*/*")) },
            )
        }
    }

    editingMessage?.let { message ->
        EditMessageDialog(
            message = message,
            onDismiss = { editingMessage = null },
            onSave = { updated, resend ->
                viewModel.editMessage(message.id, updated)
                if (resend) {
                    viewModel.resendMessage(message.id)
                    input = ""
                }
                editingMessage = null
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
    val route = when {
        viewModel.activeLocalId.isNotBlank() -> "On-device" to ODL.Mint
        viewModel.modelConfig.enabled && viewModel.activeModelId != "origin-local" ->
            "Endpoint" to ODL.Sky
        else -> "Local" to ODL.Mint
    }
    val privacyLine = when (route.first) {
        "On-device" -> "On-device · your prompt stays here"
        "Endpoint" -> "Endpoint · chosen by you"
        else -> "Local · private"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 760.dp)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OriginSigil(diameter = 36.dp)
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
                        .background(route.second),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = privacyLine,
                    style = MaterialTheme.typography.labelSmall,
                    color = ODL.TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Pressable(
            onClick = onOpenModels,
            modifier = Modifier.clip(CircleShape).padding(3.dp),
        ) {
            StatusPill(
                text = route.first,
                color = route.second,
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
        Starter(OriginIcons.Sparkles, "What can you do?", "An honest capability list", ODL.Mint),
        Starter(OriginIcons.Database, "Remember the launch is Friday", "Keep a durable memory", ODL.Sky),
        Starter(OriginIcons.Layers, "Show my spaces", "Context grouped by life area", ODL.Violet),
        Starter(OriginIcons.Compass, "Ring status", "Where the product stands", ODL.Amber),
    )
    Column {
        GlassCard(
            shape = RoundedCornerShape(26.dp),
            glow = ODL.Mint,
            contentPadding = 22.dp,
        ) {
            Column {
                StatusPill("READY WHEN YOU ARE", color = ODL.Mint, dot = false)
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "Hello. I'm Origin.",
                    style = MaterialTheme.typography.headlineSmall,
                    color = ODL.Text,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "What would feel useful right now?",
                    style = MaterialTheme.typography.titleMedium,
                    color = ODL.TextSecondary,
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Ask a question, keep a note, or bring a file. You decide what stays on this device and what connects.",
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
private fun StarterCard(
    starter: Starter,
    onPick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Pressable(
        onClick = { onPick(starter.title) },
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(ODL.Surface.copy(alpha = 0.72f))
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
private fun ThinkingBubble() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        OriginSigil(diameter = 30.dp)
        Spacer(Modifier.width(12.dp))
        GlassCard(shape = RoundedCornerShape(18.dp), contentPadding = 14.dp, glow = ODL.Mint) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Origin is thinking",
                    style = MaterialTheme.typography.labelMedium,
                    color = ODL.TextSecondary,
                )
                Spacer(Modifier.width(10.dp))
                ThinkingDots()
            }
        }
    }
}

@Composable
private fun MessageRow(
    message: ChatMessage,
    copied: Boolean,
    reviewing: Boolean,
    enabled: Boolean,
    onCopy: () -> Unit,
    onRemember: () -> Unit,
    onEdit: () -> Unit,
    onReview: () -> Unit,
    onResend: () -> Unit,
    onDelete: () -> Unit,
    onOpenSpaces: () -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenAutomation: () -> Unit,
    onOpenNexus: () -> Unit,
    onOpenModels: () -> Unit,
) {
    val fromUser = message.role == MessageRole.USER
    val time = remember(message.at) { formatTime(message.at) }

    if (fromUser) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
        ) {
            Column(
                modifier = Modifier.widthIn(max = 520.dp),
                horizontalAlignment = Alignment.End,
            ) {
                Box(
                    Modifier
                        .clip(RoundedCornerShape(24.dp, 24.dp, 8.dp, 24.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    ODL.SurfaceRaised.copy(alpha = 0.96f),
                                    ODL.Surface.copy(alpha = 0.96f),
                                ),
                            ),
                        )
                        .border(
                            1.dp,
                            Brush.linearGradient(
                                listOf(ODL.Mint.copy(alpha = 0.34f), ODL.LineSoft),
                            ),
                            RoundedCornerShape(24.dp, 24.dp, 8.dp, 24.dp),
                        )
                        .padding(16.dp),
                ) {
                    RichMessageText(message.text, color = ODL.Text)
                }
                Spacer(Modifier.height(5.dp))
                Text(
                    text = "You · $time",
                    style = MaterialTheme.typography.labelSmall,
                    color = ODL.TextMuted,
                    modifier = Modifier.padding(end = 6.dp),
                )
                Spacer(Modifier.height(7.dp))
                MessageActions(
                    fromUser = true,
                    copied = copied,
                    enabled = enabled,
                    onCopy = onCopy,
                    onRemember = onRemember,
                    onEdit = onEdit,
                    onReview = onReview,
                    onResend = onResend,
                    onDelete = onDelete,
                )
                if (reviewing) {
                    Spacer(Modifier.height(8.dp))
                    ReviewPanel(message, fromUser, time)
                }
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
                    val source = message.source?.takeIf { it.isNotBlank() }
                    if (source != null) {
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = source,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = sourceTint(source),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(sourceTint(source).copy(alpha = 0.09f))
                                .padding(horizontal = 7.dp, vertical = 3.dp),
                        )
                    }
                }
                Spacer(Modifier.height(7.dp))
                RichMessageText(message.text, color = ODL.TextSecondary)
                Spacer(Modifier.height(10.dp))
                AdaptiveActions(
                    message = message,
                    enabled = enabled,
                    onKeep = onRemember,
                    onOpenSpaces = onOpenSpaces,
                    onOpenLibrary = onOpenLibrary,
                    onOpenAutomation = onOpenAutomation,
                    onOpenNexus = onOpenNexus,
                    onOpenModels = onOpenModels,
                )
                MessageActions(
                    fromUser = false,
                    copied = copied,
                    enabled = enabled,
                    onCopy = onCopy,
                    onRemember = onRemember,
                    onEdit = onEdit,
                    onReview = onReview,
                    onResend = onResend,
                    onDelete = onDelete,
                )
                if (reviewing) {
                    Spacer(Modifier.height(8.dp))
                    ReviewPanel(message, fromUser, time)
                }
            }
        }
    }
}

@Composable
private fun ReviewPanel(message: ChatMessage, fromUser: Boolean, time: String) {
    GlassCard(shape = RoundedCornerShape(18.dp), contentPadding = 16.dp) {
        Column {
            Text(
                text = "MESSAGE REVIEW",
                style = MaterialTheme.typography.labelSmall,
                color = ODL.TextMuted,
            )
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusPill(
                    text = if (fromUser) "You" else message.source?.takeIf { it.isNotBlank() } ?: "Origin local",
                    color = if (fromUser) ODL.Sky else ODL.Mint,
                    dot = false,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = time,
                    style = MaterialTheme.typography.labelSmall,
                    color = ODL.TextMuted,
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = message.text,
                style = MaterialTheme.typography.bodySmall,
                color = ODL.TextSecondary,
            )
        }
    }
}

@Composable
private fun MessageActions(
    fromUser: Boolean,
    copied: Boolean,
    enabled: Boolean,
    onCopy: () -> Unit,
    onRemember: () -> Unit,
    onEdit: () -> Unit,
    onReview: () -> Unit,
    onResend: () -> Unit,
    onDelete: () -> Unit,
) {
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        MessageAction(
            icon = if (copied) OriginIcons.Check else OriginIcons.Copy,
            label = if (copied) "Copied" else "Copy",
            description = "Copy message",
            onClick = onCopy,
            tint = if (copied) ODL.Mint else ODL.TextSecondary,
            enabled = enabled,
        )
        MessageAction(
            icon = OriginIcons.BookOpen,
            label = "Keep",
            description = "Save message to Library",
            onClick = onRemember,
            tint = ODL.TextSecondary,
            enabled = enabled,
        )
        MessageAction(
            icon = OriginIcons.Pencil,
            label = "Edit",
            description = "Edit message",
            onClick = onEdit,
            tint = ODL.Violet,
            enabled = enabled,
        )
        MessageAction(
            icon = OriginIcons.ScanLine,
            label = "Review",
            description = "Review message details",
            onClick = onReview,
            tint = ODL.Sky,
            enabled = enabled,
        )
        MessageAction(
            icon = OriginIcons.RefreshCw,
            label = if (fromUser) "Resend" else "Rerun",
            description = if (fromUser) "Resend this message" else "Resend the prompt that produced this reply",
            onClick = onResend,
            tint = ODL.Mint,
            enabled = enabled,
        )
        MessageAction(
            icon = OriginIcons.Trash2,
            label = "Delete",
            description = "Delete message",
            onClick = onDelete,
            tint = ODL.Rose,
            enabled = enabled,
        )
    }
}

private enum class RichBlockKind { PARAGRAPH, BULLET, STEP }

private data class RichBlock(val kind: RichBlockKind, val text: String, val number: Int = 0)

private fun parseRichBlocks(text: String): List<RichBlock> {
    val blocks = mutableListOf<RichBlock>()
    val bullet = Regex("^[•\\-*]\\s+(.*)$")
    val step = Regex("^(\\d+)\\.\\s+(.*)$")
    text.split('\n').forEach { raw ->
        val line = raw.trim()
        if (line.isEmpty()) return@forEach
        val b = bullet.matchEntire(line)
        val s = step.matchEntire(line)
        when {
            b != null -> blocks.add(RichBlock(RichBlockKind.BULLET, b.groupValues[1]))
            s != null -> blocks.add(
                RichBlock(RichBlockKind.STEP, s.groupValues[2], s.groupValues[1].toIntOrNull() ?: 1),
            )
            else -> blocks.add(RichBlock(RichBlockKind.PARAGRAPH, line))
        }
    }
    return blocks
}

private fun richInline(text: String, codeColor: Color): AnnotatedString = buildAnnotatedString {
    var cursor = 0
    Regex("`([^`]+)`").findAll(text).forEach { match ->
        append(text.substring(cursor, match.range.first))
        withStyle(
            SpanStyle(
                color = codeColor,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Medium,
            ),
        ) {
            append(match.groupValues[1])
        }
        cursor = match.range.last + 1
    }
    append(text.substring(cursor))
}

/** Structured answer rendering: bullets, numbered steps and inline code stay legible everywhere. */
@Composable
private fun RichMessageText(text: String, color: Color) {
    val blocks = remember(text) { parseRichBlocks(text) }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        blocks.forEach { block ->
            when (block.kind) {
                RichBlockKind.PARAGRAPH -> Text(
                    text = richInline(block.text, ODL.Mint),
                    style = MaterialTheme.typography.bodyLarge,
                    color = color,
                )
                RichBlockKind.BULLET -> Row(verticalAlignment = Alignment.Top) {
                    Box(
                        Modifier
                            .padding(top = 8.dp)
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(ODL.Mint.copy(alpha = 0.8f)),
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = richInline(block.text, ODL.Mint),
                        style = MaterialTheme.typography.bodyLarge,
                        color = color,
                        modifier = Modifier.weight(1f),
                    )
                }
                RichBlockKind.STEP -> Row(verticalAlignment = Alignment.Top) {
                    Box(
                        Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(ODL.Mint.copy(alpha = 0.12f))
                            .border(1.dp, ODL.Mint.copy(alpha = 0.32f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = block.number.toString(),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = ODL.Mint,
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = richInline(block.text, ODL.Mint),
                        style = MaterialTheme.typography.bodyLarge,
                        color = color,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

private data class InlineCapability(
    val icon: ImageVector,
    val label: String,
    val tint: Color,
    val action: () -> Unit,
)

/**
 * Contextual next steps that change with the answer. They turn a good reply
 * into a useful one without adding a second conversation to manage.
 */
@Composable
private fun AdaptiveActions(
    message: ChatMessage,
    enabled: Boolean,
    onKeep: () -> Unit,
    onOpenSpaces: () -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenAutomation: () -> Unit,
    onOpenNexus: () -> Unit,
    onOpenModels: () -> Unit,
) {
    val text = message.text.lowercase()
    val capabilities = buildList {
        add(InlineCapability(OriginIcons.BookOpen, "Keep reply", ODL.Mint, onKeep))
        if ("space" in text) add(
            InlineCapability(OriginIcons.Layers, "Open Spaces", ODL.Violet, onOpenSpaces),
        )
        if ("memor" in text || "librar" in text || "remember" in text) add(
            InlineCapability(OriginIcons.Database, "Open Library", ODL.Sky, onOpenLibrary),
        )
        if ("plan" in text || "automation" in text || "scheduled" in text) add(
            InlineCapability(OriginIcons.Calendar, "Automation", ODL.Amber, onOpenAutomation),
        )
        if ("model" in text || "endpoint" in text || "device" in text) add(
            InlineCapability(OriginIcons.Cpu, "Models", ODL.Sky, onOpenModels),
        )
        if ("ring" in text || "handoff" in text || "agent card" in text || "directory" in text) add(
            InlineCapability(OriginIcons.Fingerprint, "Nexus", ODL.Violet, onOpenNexus),
        )
    }
    Column {
        Text(
            text = "NEXT",
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp, fontSize = 9.sp),
            color = ODL.TextMuted,
        )
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            capabilities.forEach { capability ->
                Pressable(
                    onClick = capability.action,
                    enabled = enabled,
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(capability.tint.copy(alpha = 0.10f))
                        .border(1.dp, capability.tint.copy(alpha = 0.32f), RoundedCornerShape(14.dp)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            capability.icon,
                            contentDescription = null,
                            tint = capability.tint,
                            modifier = Modifier.size(13.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = capability.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = capability.tint,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun sourceTint(source: String): Color = when {
    source.contains("On-device", ignoreCase = true) || source.contains("Local", ignoreCase = true) -> ODL.Mint
    source.contains("QVAC", ignoreCase = true) || source.contains("Model", ignoreCase = true) -> ODL.Sky
    else -> ODL.Violet
}

@Composable
private fun MessageAction(
    icon: ImageVector,
    label: String,
    description: String,
    onClick: () -> Unit,
    tint: Color,
    enabled: Boolean = true,
) {
    Pressable(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .clip(RoundedCornerShape(11.dp))
            .background(ODL.SurfaceRaised.copy(alpha = 0.62f))
            .border(1.dp, ODL.LineSoft, RoundedCornerShape(11.dp)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = description, tint = tint, modifier = Modifier.size(13.dp))
            Spacer(Modifier.width(5.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = tint)
        }
    }
}

@Composable
private fun SuggestionRail(
    viewModel: OriginViewModel,
    onPick: (String) -> Unit,
) {
    val prompts = if (viewModel.messages.size <= 1) {
        listOf(
            "help" to OriginIcons.Sparkles,
            "remember launch is Friday" to OriginIcons.Database,
            "my spaces" to OriginIcons.Layers,
            "ring" to OriginIcons.Compass,
        )
    } else {
        listOf(
            "help" to OriginIcons.Sparkles,
            "my spaces" to OriginIcons.Layers,
            "remember idea" to OriginIcons.Database,
            "ring" to OriginIcons.Compass,
        )
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 760.dp)
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        prompts.forEach { (prompt, icon) ->
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(ODL.SurfaceRaised.copy(alpha = 0.68f))
                    .border(1.dp, ODL.LineSoft, RoundedCornerShape(12.dp))
                    .clickable { onPick(prompt) }
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = ODL.Mint,
                    modifier = Modifier.size(13.dp),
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
    onVoice: () -> Unit,
    onAttach: () -> Unit,
) {
    val canSend = value.isNotBlank() && enabled
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val borderBrush = if (focused || value.isNotBlank()) {
        AuroraBrush
    } else {
        Brush.verticalGradient(listOf(ODL.LineSoft, ODL.LineSoft))
    }

    Column(
        Modifier
            .fillMaxWidth()
            .widthIn(max = 760.dp)
            .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 104.dp),
    ) {
        AnimatedVisibility(
            visible = focused,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            Text(
                text = "Composing · your words stay in your control",
                style = MaterialTheme.typography.labelSmall,
                color = ODL.Mint,
                modifier = Modifier.padding(start = 8.dp, bottom = 6.dp),
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(ODL.Surface.copy(alpha = 0.97f))
                .border(
                    width = if (focused) 1.5.dp else 1.dp,
                    brush = borderBrush,
                    shape = RoundedCornerShape(28.dp),
                )
                .padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            ComposerIcon(
                icon = OriginIcons.Paperclip,
                description = "Attach a file to the Library",
                onClick = onAttach,
                enabled = enabled,
            )
            Spacer(Modifier.width(4.dp))
            Box(Modifier.weight(1f).padding(vertical = 6.dp)) {
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    enabled = enabled,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = ODL.Text),
                    cursorBrush = SolidColor(ODL.Mint),
                    maxLines = 4,
                    interactionSource = interactionSource,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { onSend() }),
                    modifier = Modifier.fillMaxWidth(),
                    decorationBox = { innerTextField ->
                        if (value.isEmpty()) {
                            Text(
                                text = "Message Origin…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ODL.TextMuted,
                            )
                        }
                        innerTextField()
                    },
                )
            }
            Spacer(Modifier.width(4.dp))
            ComposerIcon(
                icon = OriginIcons.Mic,
                description = "Speak to Origin",
                onClick = onVoice,
                enabled = enabled,
                tint = ODL.Sky,
            )
            Spacer(Modifier.width(6.dp))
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
                        contentDescription = "Send message",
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
                text = "Private by default · Enter to send · voice and files stay under your control",
                style = MaterialTheme.typography.labelSmall,
                color = ODL.TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ComposerIcon(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    tint: Color = ODL.TextSecondary,
) {
    Pressable(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(ODL.SurfaceRaised.copy(alpha = 0.72f))
            .border(1.dp, ODL.LineSoft, CircleShape),
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = description,
                tint = tint,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun EditMessageDialog(
    message: ChatMessage,
    onDismiss: () -> Unit,
    onSave: (String, Boolean) -> Unit,
) {
    var draft by remember(message.id) { mutableStateOf(message.text) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Edit message",
                style = MaterialTheme.typography.titleLarge,
                color = ODL.Text,
            )
        },
        text = {
            Column {
                Text(
                    text = "Changes stay on this device. Resend to replace the answer that follows.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ODL.TextMuted,
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 4,
                    maxLines = 10,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = ODL.Text),
                    singleLine = false,
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(draft, false) },
                enabled = draft.isNotBlank(),
            ) {
                Text("Save", color = ODL.Mint)
            }
        },
        dismissButton = {
            Row {
                TextButton(
                    onClick = { onSave(draft, true) },
                    enabled = draft.isNotBlank(),
                ) {
                    Text("Save & resend", color = ODL.Sky)
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel", color = ODL.TextMuted)
                }
            }
        },
    )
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
