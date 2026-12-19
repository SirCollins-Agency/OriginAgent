package com.origin.agent.ui.floating

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.origin.agent.ui.LocalOriginStore
import com.origin.agent.ui.icons.OriginGlyphs
import com.origin.agent.ui.theme.OriginAura
import com.origin.agent.ui.theme.OriginAura2
import kotlin.math.roundToInt

/**
 * OFIS — Origin Floating Interface System (in-app overlay, no special permission).
 * Principles: non-intrusive, contextual, user-sovereign, minimal, accessible, responsive.
 * This is the reusable surface engine: bubble + quick actions + mini agent window.
 */
@Composable
fun BoxScope.OriginFloatingOverlay(
    onOpenInteraction: () -> Unit,
    onOpenModels: () -> Unit,
    onOpenFloating: () -> Unit,
    onNewNote: () -> Unit,
) {
    val store = LocalOriginStore.current
    if (!store.floatingBubbleEnabled) return

    val config = LocalConfiguration.current
    val density = LocalDensity.current
    val screenW = with(density) { config.screenWidthDp.dp.toPx() }
    val screenH = with(density) { config.screenHeightDp.dp.toPx() }
    val bubbleSize = 62.dp
    val bubblePx = with(density) { bubbleSize.toPx() }
    val margin = with(density) { 12.dp.toPx() }
    val bottomSafe = with(density) { 96.dp.toPx() }

    var offsetX by remember(store.floatingDockSide) {
        mutableFloatStateOf(if (store.floatingDockSide == "left") margin else (screenW - bubblePx - margin).coerceAtLeast(margin))
    }
    var offsetY by remember { mutableFloatStateOf(screenH * 0.62f) }
    var dragging by remember { mutableStateOf(false) }
    var menuOpen by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(if (dragging) 1.06f else 1f, label = "bubbleScale")
    val elevation by animateDpAsState(if (dragging) 14.dp else 8.dp, label = "bubbleElev")

    // Mini agent panel
    AnimatedVisibility(
        visible = store.floatingMiniAgentOpen,
        enter = fadeIn() + scaleIn(initialScale = 0.92f),
        exit = fadeOut() + scaleOut(targetScale = 0.96f),
        modifier = Modifier.align(Alignment.BottomEnd).padding(end = 16.dp, bottom = 110.dp)
    ) {
        MiniAgentWindow(
            onClose = { store.floatingMiniAgentOpen = false },
            onOpenFull = { store.floatingMiniAgentOpen = false; onOpenInteraction() },
            onAsk = { q ->
                store.sendUserMessage(q)
                store.addAgentReply(store.generateReply(q))
                store.floatingMiniAgentOpen = false
                onOpenInteraction()
            }
        )
    }

    // Quick actions radial/menu
    AnimatedVisibility(
        visible = menuOpen && store.floatingQuickActions,
        enter = fadeIn() + scaleIn(initialScale = 0.9f),
        exit = fadeOut() + scaleOut(targetScale = 0.9f),
        modifier = Modifier.offset { IntOffset((offsetX - with(density){ 150.dp.toPx() }).roundToInt().coerceAtLeast(8), (offsetY - with(density){ 210.dp.toPx() }).roundToInt().coerceAtLeast(8)) }
    ) {
        QuickActionsPanel(
            onChat = { menuOpen = false; store.floatingMiniAgentOpen = true },
            onNote = { menuOpen = false; onNewNote() },
            onModels = { menuOpen = false; onOpenModels() },
            onSettings = { menuOpen = false; onOpenFloating() },
            onDismiss = { menuOpen = false }
        )
    }

    // The bubble itself
    Box(
        modifier = Modifier
            .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
            .size(bubbleSize)
            .shadow(elevation, CircleShape, clip = false)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, OriginAura2)))
            .semantics { contentDescription = "Origin floating bubble. Drag to move. Tap for quick actions. Double use opens mini agent." }
            .pointerInput(store.reduceMotion) {
                detectDragGestures(
                    onDragStart = { dragging = true; menuOpen = false },
                    onDragEnd = {
                        dragging = false
                        // snap to nearest edge
                        val mid = screenW / 2f
                        val snapLeft = offsetX < mid - bubblePx / 2
                        offsetX = if (snapLeft) margin else (screenW - bubblePx - margin)
                        store.floatingDockSide = if (snapLeft) "left" else "right"
                        offsetY = offsetY.coerceIn(margin, screenH - bubblePx - bottomSafe)
                    },
                    onDragCancel = { dragging = false },
                    onDrag = { change, drag ->
                        change.consume()
                        offsetX = (offsetX + drag.x).coerceIn(0f, screenW - bubblePx)
                        offsetY = (offsetY + drag.y).coerceIn(margin, screenH - bubblePx - bottomSafe)
                    }
                )
            }
            .clickable {
                if (menuOpen) { menuOpen = false; store.floatingMiniAgentOpen = true }
                else menuOpen = true
            }
    ) {
        // inner glow / identity mark
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Box(Modifier.size(44.dp).clip(CircleShape).background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.12f)))
            Icon(OriginGlyphs.Origin, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(28.dp))
            // status dot
            Box(Modifier.align(Alignment.BottomEnd).padding(10.dp).size(9.dp).clip(CircleShape).background(OriginAura))
        }
    }
}

@Composable
private fun QuickActionsPanel(
    onChat: () -> Unit,
    onNote: () -> Unit,
    onModels: () -> Unit,
    onSettings: () -> Unit,
    onDismiss: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Origin", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
            ActionRow("Mini agent", OriginGlyphs.Origin, onChat)
            ActionRow("Quick note", OriginGlyphs.Save, onNote)
            ActionRow("Models", OriginGlyphs.Models, onModels)
            ActionRow("Floating controls", OriginGlyphs.Customize, onSettings)
            ActionRow("Dismiss", OriginGlyphs.Close, onDismiss)
        }
    }
}

@Composable
private fun ActionRow(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)) {
        Row(Modifier.widthIn(min = 180.dp).padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(10.dp))
            Text(label, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun MiniAgentWindow(
    onClose: () -> Unit,
    onOpenFull: () -> Unit,
    onAsk: (String) -> Unit,
) {
    val store = LocalOriginStore.current
    var text by remember { mutableStateOf("") }
    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
        modifier = Modifier.widthIn(min = 280.dp, max = 340.dp)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(34.dp).clip(CircleShape).background(Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, OriginAura2))), contentAlignment = Alignment.Center) {
                    Icon(OriginGlyphs.Origin, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("Origin", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text("Mini agent", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Surface(onClick = onClose, shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant) {
                    Icon(OriginGlyphs.Close, "Close", modifier = Modifier.padding(6.dp).size(16.dp))
                }
            }
            val last = store.messages.lastOrNull { it.role.name == "AGENT" }?.content ?: "How can I help?"
            Text(last.take(140) + if ((last.length) > 140) "…" else "", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            androidx.compose.material3.OutlinedTextField(
                value = text, onValueChange = { text = it },
                placeholder = { Text("Ask quickly…") },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(56.dp),
                singleLine = true
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(onClick = onOpenFull, shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
                    Text("Open full", modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp), style = MaterialTheme.typography.labelLarge)
                }
                Surface(onClick = { if (text.isNotBlank()) { onAsk(text.trim()); text = "" } }, shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.primary) {
                    Text("Send", modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimary)
                }
            }
        }
    }
}
