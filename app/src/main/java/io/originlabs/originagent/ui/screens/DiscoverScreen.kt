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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.originlabs.originagent.core.AppwriteConfig
import io.originlabs.originagent.ui.components.GlassCard
import io.originlabs.originagent.ui.components.SectionHeading
import io.originlabs.originagent.ui.components.StatusPill
import io.originlabs.originagent.ui.components.Tag
import io.originlabs.originagent.ui.theme.ODL

private data class Capability(
    val glyph: String,
    val title: String,
    val body: String,
    val state: String,
    val color: Color,
)

@Composable
fun DiscoverScreen() {
    var query by remember { mutableStateOf("") }

    val available = listOf(
        Capability(
            "◍",
            "Conversation",
            "A deterministic on-device responder. Private, instant, and honest about what it is.",
            "Live",
            ODL.Mint,
        ),
        Capability(
            "❏",
            "Memory",
            "Durable context stored on this device. Nothing is scraped silently from your messages.",
            "Local",
            ODL.Sky,
        ),
        Capability(
            "▤",
            "Spaces",
            "Contextual environments that group memory by project or area of life.",
            "Local",
            ODL.Violet,
        ),
        Capability(
            "⇄",
            "Data portability",
            "Versioned JSON export and import through the system file picker. Your data is yours.",
            "Local",
            ODL.Amber,
        ),
    )

    val ahead = listOf(
        Capability(
            "◆",
            "Model Hub",
            "Local and cloud models behind one Origin-owned contract, chosen per task.",
            "Ring 1",
            ODL.Sky,
        ),
        Capability(
            "▥",
            "Folders & Explorer",
            "Nested organisation, search, favourites and discovery across Spaces.",
            "Ring 1",
            ODL.Violet,
        ),
        Capability(
            "⌘",
            "Tools & skills",
            "Reusable capabilities with explicit permissions and transparent execution.",
            "Ring 2",
            ODL.Amber,
        ),
        Capability(
            "⇌",
            "MCP / UTCP",
            "Open integration surfaces for tools and services, under your control.",
            "Ring 2",
            ODL.Rose,
        ),
        Capability(
            "◷",
            "Automation & subagents",
            "Planning, scheduling and delegated work with visible steps and stop controls.",
            "Ring 2",
            ODL.Mint,
        ),
    )

    val filteredAvailable = available.filter { it.matches(query) }
    val filteredAhead = ahead.filter { it.matches(query) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 124.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column {
                Text(
                    text = "CAPABILITIES",
                    style = MaterialTheme.typography.labelSmall,
                    color = ODL.TextMuted,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Discovery",
                    style = MaterialTheme.typography.displaySmall,
                    color = ODL.Text,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "What Origin can do today, and what is still ahead. No feature is listed as available before it ships.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ODL.TextSecondary,
                )
            }
        }

        item {
            OriginField(
                value = query,
                onValueChange = { query = it },
                label = "Search capabilities",
                placeholder = "memory, models, automation…",
            )
        }

        item {
            SectionHeading(eyebrow = "Today", title = "Available now")
        }

        if (filteredAvailable.isEmpty()) {
            item {
                Text(
                    text = "Nothing matches \"$query\".",
                    style = MaterialTheme.typography.bodySmall,
                    color = ODL.TextMuted,
                )
            }
        }

        items(filteredAvailable, key = { it.title }) { capability ->
            CapabilityCard(capability)
        }

        item {
            SectionHeading(eyebrow = "Roadmap", title = "The road ahead")
        }

        if (filteredAhead.isEmpty() && filteredAvailable.isEmpty()) {
            item { }
        }

        items(filteredAhead, key = { it.title }) { capability ->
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
                    BackendRow("Project", AppwriteConfig.PROJECT_NAME)
                    BackendRow("Region", "Appwrite Cloud · fra")
                    BackendRow("Endpoint", AppwriteConfig.ENDPOINT)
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
private fun CapabilityCard(capability: Capability, muted: Boolean = false) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        contentPadding = 18.dp,
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(capability.color.copy(alpha = if (muted) 0.08f else 0.14f))
                    .border(1.dp, capability.color.copy(alpha = 0.22f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = capability.glyph,
                    style = MaterialTheme.typography.titleMedium,
                    color = capability.color.copy(alpha = if (muted) 0.6f else 1f),
                )
            }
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
                        color = capability.color.copy(alpha = if (muted) 0.6f else 1f),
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
private fun BackendRow(label: String, value: String) {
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

private fun Capability.matches(query: String): Boolean {
    if (query.isBlank()) return true
    val q = query.trim().lowercase()
    return title.lowercase().contains(q) ||
        body.lowercase().contains(q) ||
        state.lowercase().contains(q)
}
