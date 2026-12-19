package com.origin.agent.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.origin.agent.ui.LocalOriginStore
import com.origin.agent.ui.components.HeroBanner
import com.origin.agent.ui.components.InfoCard
import com.origin.agent.ui.components.OriginCard
import com.origin.agent.ui.components.OriginScreenHeader
import com.origin.agent.ui.components.SectionTitle
import com.origin.agent.ui.components.ToggleCard
import com.origin.agent.ui.icons.OriginGlyphs

@Composable
fun FloatingScreen() {
    val store = LocalOriginStore.current
    LazyColumn(modifier = Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            OriginScreenHeader(
                title = "Floating Presence",
                subtitle = "OFIS — Origin Floating Interface System. Present when useful, invisible when unnecessary.",
                icon = OriginGlyphs.Bubble
            )
        }
        item {
            HeroBanner(
                "Freedom. Elegance. Immediacy.",
                "A first-class, optional interaction layer: a living bubble, quick actions, a mini agent, smart notifications, voice, and contextual tools — always under your control."
            )
        }
        item { SectionTitle("Controls (you are sovereign)") }
        item { ToggleCard("Floating bubble", "Show the movable Origin bubble inside the app. It snaps to edges, stays out of your way, and opens quick actions.", store.floatingBubbleEnabled) { store.floatingBubbleEnabled = it } }
        item { ToggleCard("Quick actions radial", "Long-press the bubble to reveal contextual shortcuts (chat, save note, new project, voice).", store.floatingQuickActions) { store.floatingQuickActions = it } }
        item { ToggleCard("Smart notifications", "Discreet, actionable signals. Silent by default; never spammy.", store.floatingNotifications) { store.floatingNotifications = it } }
        item { ToggleCard("Voice interface", "Hands-free input when you explicitly enable it. No always-on listening in this build.", store.floatingVoice) { store.floatingVoice = it } }
        item { ToggleCard("Reduce motion", "Minimize animations for comfort and accessibility.", store.reduceMotion) { store.reduceMotion = it } }
        item { SectionTitle("OFIS surfaces") }
        item { InfoCard("Agent Bubble", "Persistent, movable entry point. Drag it, dock it, dismiss it. It remembers its place.", "Ring 3") }
        item { InfoCard("Quick Actions", "Contextual radial/menu shortcuts for the exact moment you're in.", "Ring 3") }
        item { InfoCard("Mini Agent Window", "Compact conversation without leaving your flow. Expand to full Interaction when needed.", "Ring 3") }
        item { InfoCard("Smart Notifications", "Small, actionable, respectful. They inform; they don't interrupt.", "Ring 3") }
        item { InfoCard("Voice Interface", "Optional hands-free interaction with clear visible state and explicit consent.", "Foundation") }
        item { InfoCard("Contextual Tools", "Relevant actions near selected content — the right tool, at the right time.", "Foundation") }
        item { SectionTitle("Engineering posture") }
        item {
            OriginCard {
                Text("Built as a system, not a gimmick", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Text("• Floating Surface Engine — renders bubble/window/notification surfaces\n• Context & Positioning Engine — edge snap, safe insets, collision-aware placement\n• Interaction & Gesture Engine — drag, tap, long-press, dismiss\n• Accessibility & Adaptation Engine — reduce motion, large targets, screen-reader labels\n• Permission & Lifecycle Manager — overlay/mic only on explicit grant, graceful fallback\n• Theme & Animation System — Origin Luminous Mineral identity, light/dark\n\nAndroid system overlay (SYSTEM_ALERT_WINDOW) is supported as an optional, permission-gated capability; the in-app overlay works with no special permission.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}
