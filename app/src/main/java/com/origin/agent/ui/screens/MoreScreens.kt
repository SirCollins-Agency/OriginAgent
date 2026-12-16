package com.origin.agent.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.origin.agent.ui.LocalOriginStore
import com.origin.agent.ui.components.HeroBanner
import com.origin.agent.ui.components.OriginCard
import com.origin.agent.ui.components.OriginScreenHeader
import com.origin.agent.ui.components.StatusPill

@Composable
fun FilesScreen() {
    ModuleScaffold(
        title = "Files",
        subtitle = "Access device directories and files with explicit, permission-scoped control.",
        icon = Icons.Outlined.Description,
        heroTitle = "Your files stay yours.",
        heroBody = "Origin works with real filesystem directories when you grant access. This foundation ships the module boundary; scoped storage picker and file actions land in the next ring.",
        items = listOf(
            Triple("Permission-scoped access", "Files are accessed only with explicit user grants. No silent scanning.", "Foundation"),
            Triple("Directories vs Folders", "Directories are real filesystem structures; Folders are logical organization. Origin keeps them distinct.", "Core concept"),
            Triple("Project-aware files", "A project can reference multiple directories without requiring Git.", "Planned"),
        )
    )
}

@Composable
fun ConnectScreen() {
    ModuleScaffold(
        title = "Connect",
        subtitle = "Integrations and protocols through modular, replaceable adapters.",
        icon = Icons.Outlined.Hub,
        heroTitle = "Connect without lock-in.",
        heroBody = "Origin Connect is designed for MCP, UTCP, OpenAPI, A2A, and native integrations — each behind stable, permissioned contracts.",
        items = listOf(
            Triple("MCP (Model Context Protocol)", "Tool/context integration via adapter. Permission-scoped and auditable.", "Planned"),
            Triple("UTCP / OpenAPI", "Universal/tool and HTTP API integrations through declarative contracts.", "Planned"),
            Triple("A2A (Agent-to-Agent)", "Interoperable agent collaboration with explicit trust boundaries.", "Planned"),
        )
    )
}

@Composable
fun SkillsScreen() {
    ModuleScaffold(
        title = "Skills",
        subtitle = "Reusable, composable agent capabilities — discoverable, permissioned, replaceable.",
        icon = Icons.Outlined.Psychology,
        heroTitle = "Capabilities you can trust.",
        heroBody = "Skills package behaviors and task knowledge. They declare permissions, can be inspected, and never gain hidden authority.",
        items = listOf(
            Triple("Skill contracts", "Versioned skills with declared inputs, permissions, and outputs.", "Foundation"),
            Triple("Install / remove / share", "Managed lifecycle with provenance and integrity checks.", "Planned"),
            Triple("Skill composition", "Skills can be orchestrated by the agent engine under user control.", "Planned"),
        )
    )
}

@Composable
fun WorkflowScreen() {
    ModuleScaffold(
        title = "Workflow",
        subtitle = "Repeatable multi-step processes with approvals, recovery, and history.",
        icon = Icons.Outlined.Route,
        heroTitle = "Automate with confidence.",
        heroBody = "Workflows coordinate steps, approvals, and triggers. High-impact actions always require explicit authorization.",
        items = listOf(
            Triple("Human approval steps", "Sensitive actions pause for clear, informed consent.", "Foundation"),
            Triple("Triggers & schedules", "Run on demand, on schedule, or from events — transparently.", "Planned"),
            Triple("Recovery & history", "Retry, rollback where possible, and inspect execution history.", "Planned"),
        )
    )
}

@Composable
fun RemoteScreen() {
    ModuleScaffold(
        title = "Remote",
        subtitle = "Controlled, auditable access to remote environments and devices.",
        icon = Icons.Outlined.Cloud,
        heroTitle = "Reach beyond this device — safely.",
        heroBody = "Remote access is authenticated, permission-scoped, visible, and auditable. No silent connections.",
        items = listOf(
            Triple("Authenticated sessions", "Explicit connection with clear identity and scope.", "Planned"),
            Triple("Scoped permissions", "Limit what a remote session can see or do.", "Planned"),
            Triple("Audit trail", "Remote actions are recorded for review.", "Planned"),
        )
    )
}

@Composable
fun MediaScreen() {
    ModuleScaffold(
        title = "Media",
        subtitle = "Work with text, images, audio, and video through replaceable adapters.",
        icon = Icons.Outlined.PlayCircle,
        heroTitle = "Multimodal, by design.",
        heroBody = "Media capabilities use adapter-based model/runtime integrations and respect device limits and permissions.",
        items = listOf(
            Triple("Text & documents", "Understand, draft, and transform text locally-first.", "Foundation"),
            Triple("Image / audio / video", "Modality support via runtime adapters (including QVAC) as capabilities mature.", "Planned"),
            Triple("Resource-aware", "Heavy media tasks adapt to device capability and battery.", "Foundation"),
        )
    )
}

@Composable
fun TrustScreen() {
    val store = LocalOriginStore.current
    LazyColumn(modifier = Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            OriginScreenHeader(
                title = "Trust & Permissions",
                subtitle = "Local-first control, explicit authorization, and auditability.",
                icon = Icons.Outlined.Security
            )
        }
        item { HeroBanner("Trust is architecture.", "Origin is designed so you can understand what it does, why it does it, and stop it at any time.") }
        item { SectionTitle("Core guarantees") }
        item { InfoCard("Local-first by default", "Useful functionality works without mandatory cloud connectivity. Your data stays on device unless you choose otherwise.", "Active") }
        item { InfoCard("Least privilege", "Capabilities request the minimum access needed, when needed.", "Active") }
        item { InfoCard("No hidden data collection", "No analytics or telemetry are sent by this foundation build.", "Active") }
        item { InfoCard("Inspectable & reversible", "Actions are designed to be visible and, where possible, undoable.", "Foundation") }
        item { SectionTitle("Controls") }
        item { ToggleCard("Local-only mode", "Prefer on-device processing and block optional network features.", store.localOnly) { store.localOnly = it } }
        item { ToggleCard("Proactive suggestions", "Allow Origin to suggest next steps. Never executes high-impact actions without approval.", store.proactiveSuggestions) { store.proactiveSuggestions = it } }
        item { Spacer(Modifier.height(20.dp)) }
    }
}

@Composable
fun UpdatesScreen() {
    ModuleScaffold(
        title = "Updates",
        subtitle = "Transparent, user-controlled updates with compatibility checks.",
        icon = Icons.Outlined.SystemUpdate,
        heroTitle = "Updates you can trust.",
        heroBody = "Updates are signed, verifiable, and never forced silently. You choose when to apply them.",
        items = listOf(
            Triple("Signed & verifiable", "Release artifacts are checksummed and published via GitHub Releases.", "Foundation"),
            Triple("User-controlled", "No forced updates; clear changelogs and compatibility notes.", "Foundation"),
            Triple("Safe rollback mindset", "Compatibility checks and staged rollout strategy for future releases.", "Planned"),
        )
    )
}

@Composable
fun AboutScreen() {
    LazyColumn(modifier = Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { OriginScreenHeader("About Origin Agent", "The Universal Adaptive Agent", icon = Icons.Outlined.Info) }
        item { HeroBanner("One Agent. An Evolving Intelligence Ecosystem.", "Pioneered by OriginLabs within the OneOrigin ecosystem. Built to be universal, adaptive, local-first, and trustworthy.") }
        item { InfoCard("Version", "v0.1.0 foundation (Blueprint v0.4.0 aligned). Android 8.0+ target, 4GB RAM+.", "Current") }
        item { InfoCard("Identity", "Origin Agent is a Universal Personal Agent — not just a chatbot, launcher, or OS. A coherent agentic environment.", "Core") }
        item { InfoCard("Governing principle", "Maximum useful capability. Minimum unnecessary complexity. Maximum human empowerment.", "Core") }
        item { InfoCard("License", "Apache-2.0. Source available on GitHub (SirCollins-Agency/OriginAgent).", "Open") }
        item { InfoCard("Constitutional alignment", "Operates within OneOrigin ecosystem and remains subordinate to the OneOrigin Constitution.", "Core") }
        item { Spacer(Modifier.height(20.dp)) }
    }
}

@Composable
private fun ModuleScaffold(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    heroTitle: String,
    heroBody: String,
    items: List<Triple<String, String, String>>
) {
    LazyColumn(modifier = Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { OriginScreenHeader(title = title, subtitle = subtitle, icon = icon) }
        item { HeroBanner(heroTitle, heroBody) }
        items(items.size) { i ->
            val (t, b, s) = items[i]
            InfoCard(t, b, s)
        }
        item {
            OriginCard {
                Text("Blueprint status", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                Text(
                    "This module's boundary, contract, and UI surface are established in this foundation. Full capability is delivered progressively per the Origin Agent Blueprint v0.4.0 execution rings.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        item { Spacer(Modifier.height(20.dp)) }
    }
}

@Composable
fun SettingsScreen(onOpenAbout: () -> Unit, onOpenTrust: () -> Unit, onOpenUpdates: () -> Unit) {
    val store = LocalOriginStore.current
    var confirmReset by remember { mutableStateOf(false) }
    LazyColumn(modifier = Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { OriginScreenHeader("Settings", "System preferences and controls — clear, safe, and reversible.", icon = Icons.Outlined.Settings) }
        item { HeroBanner("You are in control.", "Origin's settings are explicit and understandable. No dark patterns, no hidden toggles.") }
        item { SectionTitle("Account & mode") }
        item {
            OriginCard {
                Text("Current mode", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                Text("${store.mode} Mode" + if (store.userName.isNotBlank()) " • ${store.userName}" else "", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(4.dp))
                Text("Guest Mode gives full local core functionality. Membership is optional for ecosystem services.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item { SectionTitle("Privacy & trust") }
        item { ToggleCard("Local-only mode", "Keep processing on-device and disable optional network features.", store.localOnly) { store.localOnly = it } }
        item { ToggleCard("Analytics / telemetry", "Off by default. This foundation collects no telemetry.", store.analyticsEnabled) { store.analyticsEnabled = it } }
        item { NavActionCard("Trust & Permissions", "Review permissions, guarantees, and controls.", onOpenTrust) }
        item { SectionTitle("Data & memory") }
        item {
            OriginCard {
                Text("Local data controls", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Text("Your data is local to this device in this foundation build. You can clear it at any time.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    androidx.compose.material3.FilledTonalButton(onClick = { store.clearConversation() }) { Text("Clear chat") }
                    androidx.compose.material3.FilledTonalButton(onClick = { store.clearMemoryNotes() }) { Text("Clear memory notes") }
                }
                Spacer(Modifier.height(8.dp))
                androidx.compose.material3.OutlinedButton(onClick = { confirmReset = true }) { Text("Reset local data") }
            }
        }
        item { SectionTitle("System") }
        item { NavActionCard("Updates", "Transparent, user-controlled updates.", onOpenUpdates) }
        item { NavActionCard("About Origin Agent", "Version, identity, and blueprint alignment.", onOpenAbout) }
        item { Spacer(Modifier.height(20.dp)) }
    }

    if (confirmReset) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Reset local data?") },
            text = { Text("This clears local conversations, saved items, spaces, projects, and preferences on this device and returns Origin to onboarding. This cannot be undone.") },
            confirmButton = {
                androidx.compose.material3.Button(onClick = { confirmReset = false; store.resetLocalData() }) { Text("Reset") }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { confirmReset = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun NavActionCard(title: String, body: String, onClick: () -> Unit) {
    OriginCard(onClick = onClick) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(4.dp))
        Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
