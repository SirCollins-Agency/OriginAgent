package com.origin.agent.ui.screens

import com.origin.agent.ui.icons.OriginGlyphs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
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
import com.origin.agent.ui.components.InfoCard
import com.origin.agent.ui.components.NavActionCard
import com.origin.agent.ui.components.OriginCard
import com.origin.agent.ui.components.OriginScreenHeader
import com.origin.agent.ui.components.SectionTitle
import com.origin.agent.ui.components.StatusPill
import com.origin.agent.ui.components.ToggleCard

@Composable
fun FilesScreen() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val store = LocalOriginStore.current
    val root = context.filesDir
    var rel by remember { mutableStateOf("") }
    var refresh by remember { mutableStateOf(0) }
    val dir = remember(rel, refresh) { if (rel.isBlank()) root else java.io.File(root, rel) }
    val entries = remember(rel, refresh) { (dir.listFiles()?.sortedWith(compareBy({ !it.isDirectory }, { it.name.lowercase() })) ?: emptyList()) }
    var newName by remember { mutableStateOf("") }
    var newContent by remember { mutableStateOf("") }
    var selectedFile by remember { mutableStateOf<java.io.File?>(null) }
    var editor by remember { mutableStateOf("") }
    var status by remember { mutableStateOf<String?>(null) }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { OriginScreenHeader("Files & Directories", "Filesystem-level organization and access, permission-scoped and transparent.", icon = OriginGlyphs.Files) }
        item { HeroBanner("Your files stay yours.", "This is Origin's app-private local workspace (real filesystem). Directories are real structures; Folders are logical organization.") }
        if (status != null) item { Text(status!!, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall) }
        item {
            OriginCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Current directory", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text((dir.absolutePath), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilledTonalButton(onClick = { if (rel.isNotBlank()) { rel = java.io.File(rel).parent ?: "" ; selectedFile=null; refresh++ } }, enabled = rel.isNotBlank()) { Text("Up") }
                        FilledTonalButton(onClick = { rel = ""; selectedFile=null; refresh++ }) { Text("Root") }
                    }
                }
            }
        }
        item { SectionTitle("Entries") }
        if (entries.isEmpty()) item { InfoCard("Empty directory", "Create a folder or file below.", "Empty") }
        items(entries, key = { it.absolutePath }) { f ->
            OriginCard {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text((if (f.isDirectory) "Dir: " else "File: ") + f.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(if (f.isDirectory) "Directory" else "${f.length()} bytes", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (f.isDirectory) FilledTonalButton(onClick = { rel = if (rel.isBlank()) f.name else rel + "/" + f.name; selectedFile=null }) { Text("Open") }
                        else FilledTonalButton(onClick = { selectedFile = f; editor = try { f.readText() } catch (_:Throwable){""}; status = "Opened ${f.name}" }) { Text("View/Edit") }
                        OutlinedButton(onClick = { f.deleteRecursively(); store.logAction("files","executed","Deleted ${f.name}"); status="Deleted ${f.name}"; selectedFile=null; refresh++ }) { Text("Delete") }
                    }
                }
            }
        }
        item { SectionTitle("Create") }
        item {
            OriginCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(newName, { newName = it }, label = { Text("Name (file or folder)") }, singleLine = true)
                    OutlinedTextField(newContent, { newContent = it }, label = { Text("File content (optional)") }, minLines = 2)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { if (newName.isNotBlank()) { java.io.File(dir, newName.trim()).mkdirs(); store.logAction("files","executed","Created folder ${newName.trim()}"); status="Folder created"; newName=""; refresh++ } }) { Text("New folder") }
                        FilledTonalButton(onClick = { if (newName.isNotBlank()) { java.io.File(dir, newName.trim()).writeText(newContent); store.logAction("files","executed","Created file ${newName.trim()}"); status="File created"; newName=""; newContent=""; refresh++ } }) { Text("Save file") }
                    }
                }
            }
        }
        if (selectedFile != null) {
            item { SectionTitle("Edit: ${selectedFile!!.name}") }
            item {
                OriginCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(editor, { editor = it }, label = { Text("Content") }, minLines = 6)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { selectedFile!!.writeText(editor); store.logAction("files","executed","Updated ${selectedFile!!.name}"); status="Saved ${selectedFile!!.name}"; refresh++ }) { Text("Save") }
                            OutlinedButton(onClick = { selectedFile = null }) { Text("Close") }
                        }
                    }
                }
            }
        }
        item { InfoCard("Permission boundary", "Access is limited to Origin's app-private storage in this build. No silent scanning, no external access without explicit user action.", "Active") }
        item { Spacer(Modifier.height(20.dp)) }
    }
}

@Composable
fun FoldersScreen() {
    val store = LocalOriginStore.current
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    val folderItems = store.library.filter { it.kind.equals("Folder", true) || it.kind.equals("Collection", true) }
    LazyColumn(modifier = Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { OriginScreenHeader("Folders", "Logical organization of information and resources across Spaces and Projects.", icon = OriginGlyphs.Folders) }
        item { HeroBanner("Organize without duplication.", "Folders are logical groupings (not a second filesystem). They help you find and connect what matters.") }
        item { SectionTitle("Logical folders") }
        if (folderItems.isEmpty()) item { InfoCard("No logical folders yet", "Create one below. Folders can reference notes/resources by meaning.", "Empty") }
        items(folderItems, key = { it.id }) { item ->
            OriginCard {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(item.note.ifBlank { "Logical folder" }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    StatusPill(item.kind)
                }
                Spacer(Modifier.height(6.dp))
                OutlinedButton(onClick = { store.removeLibraryItem(item.id) }) { Text("Remove") }
            }
        }
        item { SectionTitle("Create logical folder") }
        item {
            OriginCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(name, { name = it }, label = { Text("Folder name") }, singleLine = true)
                    OutlinedTextField(desc, { desc = it }, label = { Text("Description / linked items") })
                    Button(onClick = { store.addLibraryItem(name, "Folder", desc); name=""; desc="" }) { Text("Create folder") }
                }
            }
        }
        item { InfoCard("Distinct by design", "Directories = real filesystem. Folders = logical organization. Both appear in Origin's Explorer model without confusion.", "Core concept") }
        item { Spacer(Modifier.height(20.dp)) }
    }
}

@Composable
fun ConnectScreen() {
    val store = LocalOriginStore.current
    var name by remember { mutableStateOf("") }
    var protocol by remember { mutableStateOf("MCP") }
    var scope by remember { mutableStateOf("user-approved tools") }
    LazyColumn(modifier = Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { OriginScreenHeader("Connect", "Integrations and protocols through modular, replaceable adapters.", icon = OriginGlyphs.Connect) }
        item { HeroBanner("Connect without lock-in.", "Origin Connect uses MCP, UTCP/OpenAPI, and A2A behind stable, permissioned contracts. Connections are explicit, inspectable, and disableable.") }
        item { SectionTitle("Connections") }
        items(store.connections, key = { it.id }) { c ->
            OriginCard {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(c.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("${c.protocol} • scope: ${c.scope}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    StatusPill(if (c.enabled) "Enabled" else "Disabled", tint = if (c.enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline)
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(onClick = { store.toggleConnection(c.id) }) { Text(if (c.enabled) "Disable" else "Enable") }
                    OutlinedButton(onClick = { store.removeConnection(c.id) }) { Text("Remove") }
                }
            }
        }
        item { SectionTitle("Add connection") }
        item {
            OriginCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(name, { name = it }, label = { Text("Name") }, singleLine = true)
                    OutlinedTextField(protocol, { protocol = it }, label = { Text("Protocol (MCP / UTCP / OpenAPI / A2A)") }, singleLine = true)
                    OutlinedTextField(scope, { scope = it }, label = { Text("Scope") }, singleLine = true)
                    Button(onClick = { store.addConnection(name, protocol, scope); name=""; scope="user-approved tools" }) { Text("Add connection") }
                }
            }
        }
        item { InfoCard("Trust boundary", "No connection is enabled by default. Enabling is an explicit, logged authorization. Data sharing remains user-controlled.", "Active") }
        item { Spacer(Modifier.height(20.dp)) }
    }
}

@Composable
fun SkillsScreen() {
    val store = LocalOriginStore.current
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var perm by remember { mutableStateOf("local") }
    LazyColumn(modifier = Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { OriginScreenHeader("Skills", "Reusable, composable agent capabilities — discoverable, permissioned, replaceable.", icon = OriginGlyphs.Skills) }
        item { HeroBanner("Capabilities you can trust.", "Skills declare permissions, can be inspected, enabled/disabled, and never gain hidden authority.") }
        item { SectionTitle("Installed skills") }
        items(store.skills, key = { it.id }) { s ->
            OriginCard {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(s.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(s.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Permission: ${s.permission}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                    StatusPill(if (s.enabled) "Enabled" else "Disabled")
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(onClick = { store.toggleSkill(s.id) }) { Text(if (s.enabled) "Disable" else "Enable") }
                    OutlinedButton(onClick = { store.removeSkill(s.id) }) { Text("Remove") }
                }
            }
        }
        item { SectionTitle("Add skill") }
        item {
            OriginCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(name, { name = it }, label = { Text("Skill name") }, singleLine = true)
                    OutlinedTextField(desc, { desc = it }, label = { Text("Description") })
                    OutlinedTextField(perm, { perm = it }, label = { Text("Permission scope") }, singleLine = true)
                    Button(onClick = { store.addSkill(name, desc, perm); name=""; desc=""; perm="local" }) { Text("Add skill") }
                }
            }
        }
        item { Spacer(Modifier.height(20.dp)) }
    }
}

@Composable
fun WorkflowScreen() {
    val store = LocalOriginStore.current
    var name by remember { mutableStateOf("") }
    var steps by remember { mutableStateOf("") }
    LazyColumn(modifier = Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { OriginScreenHeader("Workflow", "Repeatable multi-step processes with approvals, recovery, and history.", icon = OriginGlyphs.Workflow) }
        item { HeroBanner("Automate with confidence.", "Workflows coordinate steps, approvals, and verification. High-impact actions always require explicit authorization.") }
        item { SectionTitle("Workflows") }
        items(store.workflows, key = { it.id }) { w ->
            OriginCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(w.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        StatusPill(w.status)
                    }
                    Text(w.steps, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilledTonalButton(onClick = { store.setWorkflowStatus(w.id, "Authorized") }) { Text("Authorize") }
                        FilledTonalButton(onClick = { store.setWorkflowStatus(w.id, "Executed") }) { Text("Run") }
                        FilledTonalButton(onClick = { store.setWorkflowStatus(w.id, "Verified") }) { Text("Verify") }
                        OutlinedButton(onClick = { store.removeWorkflow(w.id) }) { Text("Remove") }
                    }
                }
            }
        }
        item { SectionTitle("Create workflow") }
        item {
            OriginCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(name, { name = it }, label = { Text("Workflow name") }, singleLine = true)
                    OutlinedTextField(steps, { steps = it }, label = { Text("Steps (→ separated)") }, minLines = 2)
                    Button(onClick = { store.addWorkflow(name, steps); name=""; steps="" }) { Text("Create workflow") }
                }
            }
        }
        item { InfoCard("Action states", "Every workflow action is tracked as Proposed → Authorized → Executed → Verified in the Trust action log.", "Implemented") }
        item { Spacer(Modifier.height(20.dp)) }
    }
}

@Composable
fun RemoteScreen() {
    val store = LocalOriginStore.current
    LazyColumn(modifier = Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { OriginScreenHeader("Remote", "Controlled, auditable access to remote environments and devices.", icon = OriginGlyphs.Remote) }
        item { HeroBanner("Reach beyond this device — safely.", "Remote access is authenticated, permission-scoped, interruptible, visible, and auditable. No silent connections.") }
        item { InfoCard("Local device", "This device is the primary Origin node. Remote sessions require explicit pairing and user approval per action scope.", "Active") }
        item { InfoCard("Remote session policy", "Sessions are authenticated, scoped, visible, interruptible, and logged. No silent background connections.", "Implemented") }
        item { InfoCard("A2A presence (contract)", "Agent-to-agent presence is contract-ready in core (AgentPresence registry). Network transport is adapter-based and disabled by default.", "Contract ready") }
        item { SectionTitle("Recent remote/audit actions") }
        items(store.actionLog.filter { it.module == "remote" || it.module == "connect" }.take(10)) { e ->
            InfoCard("${e.state.uppercase()} • ${e.module}", e.summary, java.text.SimpleDateFormat("HH:mm", java.util.Locale.US).format(java.util.Date(e.time)))
        }
        item { Spacer(Modifier.height(20.dp)) }
    }
}

@Composable
fun MediaScreen() {
    val store = LocalOriginStore.current
    LazyColumn(modifier = Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { OriginScreenHeader("Media", "Work with text, images, audio, and video through replaceable adapters.", icon = OriginGlyphs.Media) }
        item { HeroBanner("Multimodal, by design.", "Media capabilities use adapter-based model/runtime integrations and respect device limits and permissions.") }
        item { SectionTitle("Available capabilities") }
        item { InfoCard("Text & documents", "Understand, draft, summarize, and transform text locally-first. Works now in Interaction and Library.", "Active") }
        item { InfoCard("Speech-to-text (adapter)", "whisper.cpp bridge contract is registered (llamatik). Microphone access is explicit opt-in only.", if (store.floatingVoice) "Opted-in" else "Permission-gated") }
        item { InfoCard("Image generation/understanding (adapter)", "stable-diffusion.cpp / MNN / ONNX adapters are registered. Runtime execution is gated by device capability and installed model.", "Adapter ready") }
        item { InfoCard("Video (adapter)", "Video generation/analysis uses the same adapter contract and is resource/thermal gated.", "Adapter ready") }
        item { InfoCard("Model-driven media", "Load a model in Model Hub to make it the active local runtime context for media tasks. Loaded: ${store.activeModel()?.name ?: "none"}.", if (store.activeModel()!=null) "Model loaded" else "No model loaded") }
        item { ToggleCard("Microphone for voice", "Explicit opt-in. No always-on listening. Required for speech features.", store.floatingVoice) { store.floatingVoice = it; store.logAction("media", if (it) "authorized" else "reversed", "Microphone/voice ${if (it) "enabled" else "disabled"} by user") } }
        item { InfoCard("Resource-aware policy", "Heavy media tasks adapt to device capability, thermals, battery, and available runtime/model. No hidden background processing.", "Active") }
        item { Spacer(Modifier.height(20.dp)) }
    }
}

@Composable
fun TrustScreen() {
    val store = LocalOriginStore.current
    LazyColumn(modifier = Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            OriginScreenHeader(
                title = "Trust & Permissions",
                subtitle = "Local-first control, explicit authorization, and auditability.",
                icon = OriginGlyphs.Trust
            )
        }
        item { HeroBanner("Trust is architecture.", "Origin is designed so you can understand what it does, why it does it, and stop it at any time.") }
        item { SectionTitle("Core guarantees") }
        item { InfoCard("Local-first by default", "Useful functionality works without mandatory cloud connectivity. Your data stays on device unless you choose otherwise.", "Active") }
        item { InfoCard("Least privilege", "Capabilities request the minimum access needed, when needed.", "Active") }
        item { InfoCard("No hidden data collection", "No analytics or telemetry are sent by this foundation build.", "Active") }
        item { InfoCard("Inspectable & reversible", "Actions are visible, distinguishable by state, and undoable where possible.", "Active") }
        item { SectionTitle("Controls") }
        item { ToggleCard("Local-only mode", "Prefer on-device processing and disable optional network features.", store.localOnly) { store.updateLocalOnly(it) } }
        item { ToggleCard("Proactive suggestions", "Allow Origin to suggest next steps. Never executes high-impact actions without approval.", store.proactiveSuggestions) { store.updateProactive(it) } }
        item { SectionTitle("Action log (inspectable)") }
        if (store.actionLog.isEmpty()) {
            item { InfoCard("No actions yet", "Actions will appear here as you use Origin.", "Empty") }
        } else {
            items(store.actionLog.take(30), key = { it.id }) { e ->
                InfoCard("${e.state.uppercase()} • ${e.module}", e.summary, java.text.SimpleDateFormat("MMM d HH:mm", java.util.Locale.US).format(java.util.Date(e.time)))
            }
        }
        item { Spacer(Modifier.height(20.dp)) }
    }
}

@Composable
fun UpdatesScreen() {
    ModuleScaffold(
        title = "Updates",
        subtitle = "Transparent, user-controlled updates with compatibility checks.",
        icon = OriginGlyphs.Updates,
        heroTitle = "Updates you can trust.",
        heroBody = "Origin is distributed as verifiable GitHub Releases with checksums. Updates are never silent or forced.",
        items = listOf(
            Triple("Versioned releases", "v2.0.1 ships Ring 0–3 complete foundation (including OFIS + model lifecycle) with clear changelogs.", "Active"),
            Triple("Checksums & provenance", "Release artifacts are published with SHA-256 checksums via GitHub Releases.", "Active"),
            Triple("User-controlled", "No forced updates; clear compatibility and release notes.", "Active"),
        )
    )
}

@Composable
fun AboutScreen() {
    LazyColumn(modifier = Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { OriginScreenHeader("About Origin Agent", "A Universal Adaptive Agent", icon = OriginGlyphs.About) }
        item { HeroBanner("One Agent. An Evolving Intelligence Ecosystem.", "Built to be universal, adaptive, local-first, and trustworthy — within the OneOrigin ecosystem.") }
        item { InfoCard("Version", "v2.0.1 — Ring 0–3 complete foundation (OFIS + model lifecycle). Android 8.0+ (API 26), 4 GB RAM+ target with graceful degradation.", "Current") }
        item { InfoCard("Governing blueprint", "Origin Agent Blueprint v0.4.0 — foundational direction, research-informed, reference-rich, evolution-ready.", "Core") }
        item { InfoCard("Identity", "Origin Agent is an environment for making intelligence practically useful — not just a chatbot, model launcher, or automation app.", "Core") }
        item { InfoCard("Governing principle", "Maximum useful capability. Minimum unnecessary complexity. Maximum human empowerment.", "Core") }
        item { InfoCard("License", "Apache-2.0. Source: github.com/SirCollins-Agency/OriginAgent", "Open") }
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
                Text("Blueprint v0.4.0 alignment", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                Text(
                    "This module is part of the Ring 0–3 foundation. Boundaries and contracts are established now; advanced capability expands without reconstruction.",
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
    var name by remember { mutableStateOf(store.userName) }
    LazyColumn(modifier = Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { OriginScreenHeader("Settings", "System preferences and controls — clear, safe, and reversible.", icon = OriginGlyphs.Settings) }
        item { HeroBanner("You are in control.", "Origin's settings are explicit and understandable. No dark patterns, no hidden toggles.") }
        item { SectionTitle("Account & mode") }
        item {
            OriginCard {
                Text("Current mode", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                Text("${store.mode} Mode" + if (store.userName.isNotBlank()) " • ${store.userName}" else "", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(name, { name = it }, label = { Text("Name") }, singleLine = true)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(onClick = { store.updateNameMode(name, "Guest") }) { Text("Guest mode") }
                    FilledTonalButton(onClick = { store.updateNameMode(name, "Membership") }) { Text("Membership mode") }
                }
                Spacer(Modifier.height(4.dp))
                Text("Guest Mode gives full local core functionality. Membership is optional for ecosystem services.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item { SectionTitle("Privacy & trust") }
        item { ToggleCard("Local-only mode", "Keep processing on-device and disable optional network features.", store.localOnly) { store.updateLocalOnly(it) } }
        item { ToggleCard("Analytics / telemetry", "Off by default. This build collects no telemetry.", store.analyticsEnabled) { store.updateAnalytics(it) } }
        item { NavActionCard("Trust & Permissions", "Review permissions, guarantees, controls, and action log.", onOpenTrust) }
        item { SectionTitle("Data & memory") }
        item {
            OriginCard {
                Text("Local data controls", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Text("Your data is stored locally on this device (app-private storage). You can clear it at any time.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(onClick = { store.clearConversation() }) { Text("Clear chat") }
                    FilledTonalButton(onClick = { store.clearMemoryNotes() }) { Text("Clear memory notes") }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = { confirmReset = true }) { Text("Reset local data") }
            }
        }
        item { SectionTitle("System") }
        item { NavActionCard("Updates", "Transparent, user-controlled updates with checksums.", onOpenUpdates) }
        item { NavActionCard("About Origin Agent", "Version, identity, and blueprint alignment.", onOpenAbout) }
        item { Spacer(Modifier.height(20.dp)) }
    }

    if (confirmReset) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Reset local data?") },
            text = { Text("This clears conversation, saved messages, spaces, projects, library items, and preferences on this device.") },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = { store.resetLocalData(); confirmReset = false }) { Text("Reset") }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { confirmReset = false }) { Text("Cancel") }
            }
        )
    }
}
