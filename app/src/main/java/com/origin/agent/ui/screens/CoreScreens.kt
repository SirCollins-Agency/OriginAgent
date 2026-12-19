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
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.origin.agent.ui.LocalOriginStore
import com.origin.agent.ui.components.EmptyState
import com.origin.agent.ui.components.HeroBanner
import com.origin.agent.ui.components.InfoCard
import com.origin.agent.ui.components.OriginCard
import com.origin.agent.ui.components.OriginScreenHeader
import com.origin.agent.ui.components.SectionTitle
import com.origin.agent.ui.components.StatusPill

@Composable
fun SpacesScreen() {
    val store = LocalOriginStore.current
    var showAdd by rememberSaveable { mutableStateOf(false) }
    var name by rememberSaveable { mutableStateOf("") }
    var desc by rememberSaveable { mutableStateOf("") }
    var type by rememberSaveable { mutableStateOf("Personal") }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            OriginScreenHeader(
                title = "Spaces",
                subtitle = "Contextual environments for people, activities, and capabilities — without unnecessary complexity.",
                icon = OriginGlyphs.Spaces,
                action = { FilledTonalButton(onClick = { showAdd = true }) { Icon(OriginGlyphs.Plus, null); Spacer(Modifier.padding(2.dp)); Text("New space") } }
            )
        }
        item { HeroBanner("Your contexts, clearly separated.", "Spaces can hold resources, projects, and context. Personal by default, collaborative when you need it.") }
        if (store.spaces.isEmpty()) {
            item { EmptyState(OriginGlyphs.Spaces, "No spaces yet", "Create a space to organize work and context.") { Button(onClick = { showAdd = true }) { Text("Create a space") } } }
        } else {
            items(store.spaces, key = { it.id }) { space ->
                OriginCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(space.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                Text(space.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            StatusPill(space.type)
                        }
                        TextButton(onClick = { store.removeSpace(space.id) }) { Text("Remove") }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(20.dp)) }
    }

    if (showAdd) {
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("New space") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(name, { name = it }, label = { Text("Name") }, singleLine = true)
                    OutlinedTextField(desc, { desc = it }, label = { Text("Description") })
                    OutlinedTextField(type, { type = it }, label = { Text("Type (Personal/Workspace/Community)") }, singleLine = true)
                }
            },
            confirmButton = { Button(onClick = { store.addSpace(name, desc, type); name = ""; desc = ""; type = "Personal"; showAdd = false }) { Text("Create") } },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun ProjectsScreen() {
    val store = LocalOriginStore.current
    var showAdd by rememberSaveable { mutableStateOf(false) }
    var name by rememberSaveable { mutableStateOf("") }
    var goal by rememberSaveable { mutableStateOf("") }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            OriginScreenHeader(
                title = "Projects",
                subtitle = "Goal-oriented bodies of work — outcomes, plans, files, context, and progress.",
                icon = OriginGlyphs.Projects,
                action = { FilledTonalButton(onClick = { showAdd = true }) { Icon(OriginGlyphs.Plus, null); Spacer(Modifier.padding(2.dp)); Text("New project") } }
            )
        }
        item { HeroBanner("Work that has a home.", "Projects hold objectives, plans, files, and history. No Git required — but Git can integrate when you need it.") }
        if (store.projects.isEmpty()) {
            item { EmptyState(OriginGlyphs.Projects, "No projects yet", "Create a project to give your work a clear home.") { Button(onClick = { showAdd = true }) { Text("Create a project") } } }
        } else {
            items(store.projects, key = { it.id }) { project ->
                OriginCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(project.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            StatusPill(project.status, tint = MaterialTheme.colorScheme.primary)
                        }
                        Text(project.goal, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilledTonalButton(onClick = { store.updateProjectStatus(project.id, if (project.status=="Active") "Done" else "Active") }) { Text(if (project.status=="Active") "Mark done" else "Reopen") }
                            TextButton(onClick = { store.removeProject(project.id) }) { Text("Remove") }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(20.dp)) }
    }

    if (showAdd) {
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("New project") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(name, { name = it }, label = { Text("Project name") }, singleLine = true)
                    OutlinedTextField(goal, { goal = it }, label = { Text("Intended outcome") }, minLines = 2)
                }
            },
            confirmButton = { Button(onClick = { store.addProject(name, goal); name = ""; goal = ""; showAdd = false }) { Text("Create") } },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun LibraryScreen() {
    val store = LocalOriginStore.current
    var showAdd by rememberSaveable { mutableStateOf(false) }
    var title by rememberSaveable { mutableStateOf("") }
    var kind by rememberSaveable { mutableStateOf("Note") }
    var note by rememberSaveable { mutableStateOf("") }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            OriginScreenHeader(
                title = "Library",
                subtitle = "Knowledge and reusable resources you trust — available when you need them.",
                icon = OriginGlyphs.Library,
                action = { FilledTonalButton(onClick = { showAdd = true }) { Icon(OriginGlyphs.Plus, null); Spacer(Modifier.padding(2.dp)); Text("Add item") } }
            )
        }
        item { HeroBanner("Your knowledge, organized.", "Save notes, references, templates, and memory notes. Local-first and always under your control.") }
        if (store.library.isEmpty()) {
            item { EmptyState(OriginGlyphs.Library, "Library is empty", "Add a note or save a message from chat.") { Button(onClick = { showAdd = true }) { Text("Add an item") } } }
        } else {
            items(store.library, key = { it.id }) { item ->
                OriginCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            StatusPill(item.kind, tint = MaterialTheme.colorScheme.secondary)
                        }
                        if (item.note.isNotBlank()) Text(item.note, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        TextButton(onClick = { store.removeLibraryItem(item.id) }) { Text("Remove") }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(20.dp)) }
    }

    if (showAdd) {
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Add to Library") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(title, { title = it }, label = { Text("Title") }, singleLine = true)
                    OutlinedTextField(kind, { kind = it }, label = { Text("Kind (Note/Reference/Template)") }, singleLine = true)
                    OutlinedTextField(note, { note = it }, label = { Text("Content") }, minLines = 3)
                }
            },
            confirmButton = { Button(onClick = { store.addLibraryItem(title, kind, note); title = ""; kind = "Note"; note = ""; showAdd = false }) { Text("Save") } },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun ModelHubScreen() {
    val store = LocalOriginStore.current
    val context = androidx.compose.ui.platform.LocalContext.current
    var importName by androidx.compose.runtime.remember { mutableStateOf("") }
    var importPath by androidx.compose.runtime.remember { mutableStateOf("") }
    var importFormat by androidx.compose.runtime.remember { mutableStateOf("GGUF") }
    var status by androidx.compose.runtime.remember { mutableStateOf<String?>(null) }
    LazyColumn(modifier = Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            OriginScreenHeader(
                title = "Model Hub",
                subtitle = "Discover, evaluate, and manage models and runtimes — adapter-based and replaceable.",
                icon = OriginGlyphs.Models
            )
        }
        item { HeroBanner("Local-first. Provider-independent.", "Origin separates model format, runtime, and hardware so capabilities stay portable. Model availability is never runtime compatibility.") }
        if (status != null) item { Text(status!!, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall) }

        item { SectionTitle("On-device models (download / load / unload / delete)") }
        if (store.modelDownloads.isEmpty()) {
            item { InfoCard("No local models yet", "Download a catalog model or import a local model file. Downloaded models are stored in app-private storage and can be loaded/unloaded/deleted.", "Ready") }
        } else {
            items(store.modelDownloads, key = { it.modelId }) { dl ->
                OriginCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(Modifier.weight(1f)) {
                                Text(dl.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                Text("${dl.format} • ${String.format("%.2f", dl.sizeGb)} GB • ${dl.source}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("Status: ${dl.status}${if (dl.progress in 0.01f..0.99f) " ${(dl.progress*100).toInt()}%" else ""}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                if (dl.status == "downloading") {
                                    androidx.compose.material3.LinearProgressIndicator(progress = dl.progress.coerceIn(0f,1f), modifier = Modifier.fillMaxWidth())
                                }
                                if (dl.localPath != null) Text("Path: ${dl.localPath}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (dl.sha256 != null) Text("SHA-256: ${dl.sha256.take(24)}…", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (dl.error != null) Text("Error: ${dl.error}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                            }
                            StatusPill(dl.status.replaceFirstChar { if (it.isLowerCase()) it.titlecase(java.util.Locale.getDefault()) else it.toString() })
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (dl.status == "downloaded") FilledTonalButton(onClick = { store.loadModel(dl.modelId); status = "Loaded ${dl.name}" }) { Text("Load") }
                            if (dl.status == "loaded") FilledTonalButton(onClick = { store.unloadModel(dl.modelId); status = "Unloaded ${dl.name}" }) { Text("Unload") }
                            if (dl.status == "failed") FilledTonalButton(onClick = { val art = com.origin.agent.data.RuntimeRegistry.sampleCatalog.find { it.id==dl.modelId }; if (art!=null) store.startModelDownload(art) }) { Text("Retry") }
                            androidx.compose.material3.OutlinedButton(onClick = { store.deleteModel(dl.modelId); status = "Deleted ${dl.name}" }) { Text("Delete") }
                        }
                    }
                }
            }
        }

        item { SectionTitle("Model catalog (downloadable)") }
        items(com.origin.agent.data.RuntimeRegistry.sampleCatalog.size) { i ->
            val m = com.origin.agent.data.RuntimeRegistry.sampleCatalog[i]
            val local = store.modelDownloads.find { it.modelId == m.id }
            OriginCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f)) {
                            Text(m.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            val compat = if (m.compatible) "" else "\nCompatibility: ${m.reason}"
                            Text("${m.format} • ${m.sizeGb} GB${m.quantization?.let { " • $it" } ?: ""} • ${m.source}\nCapabilities: ${m.capabilities.joinToString()}$compat", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        StatusPill(if (local?.status == "loaded") "Loaded" else if (local?.status == "downloaded") "Downloaded" else if (m.compatible) "Available" else "Review")
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { store.startModelDownload(m); status = "Downloading ${m.name} to on-device storage..." }, enabled = local == null || local.status == "failed" || local.status == "deleted") { Text(if (local==null) "Download" else "Download again") }
                        if (local?.status == "downloaded") FilledTonalButton(onClick = { store.loadModel(m.id); status = "Loaded ${m.name}" }) { Text("Load") }
                        if (local?.status == "loaded") FilledTonalButton(onClick = { store.unloadModel(m.id); status = "Unloaded ${m.name}" }) { Text("Unload") }
                    }
                }
            }
        }

        item { SectionTitle("Import local model file") }
        item {
            OriginCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Import an existing on-device model file by path (GGUF/ONNX/SafeTensors/etc.).", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedTextField(importName, { importName = it }, label = { Text("Model name") }, singleLine = true)
                    OutlinedTextField(importFormat, { importFormat = it }, label = { Text("Format") }, singleLine = true)
                    OutlinedTextField(importPath, { importPath = it }, label = { Text("Absolute file path") }, singleLine = true)
                    Button(onClick = {
                        val ok = store.importModelFromPath(importName, importFormat, importPath)
                        status = if (ok) "Imported model" else "Import failed: file not found"
                    }) { Text("Import model") }
                }
            }
        }

        item { SectionTitle("Download from URL") }
        item {
            var urlName by remember { mutableStateOf("") }
            var urlFormat by remember { mutableStateOf("GGUF") }
            var urlValue by remember { mutableStateOf("") }
            OriginCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Download a model from a direct URL (uses INTERNET permission). The file is stored on-device and can be loaded/unloaded/deleted.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedTextField(urlName, { urlName = it }, label = { Text("Model name") }, singleLine = true)
                    OutlinedTextField(urlFormat, { urlFormat = it }, label = { Text("Format (GGUF/ONNX/etc.)") }, singleLine = true)
                    OutlinedTextField(urlValue, { urlValue = it }, label = { Text("https://... model URL") }, singleLine = true)
                    Button(onClick = {
                        if (urlName.isNotBlank() && urlValue.startsWith("http")) {
                            val art = com.origin.agent.data.ModelArtifact(id = "url-" + System.currentTimeMillis(), name = urlName.trim(), format = urlFormat.trim().ifBlank { "GGUF" }, sizeGb = 0.0, quantization = null, source = "Direct URL", downloadUrl = urlValue.trim(), capabilities = listOf("downloaded"))
                            store.startModelDownload(art)
                            status = "Downloading ${urlName.trim()}..."
                            urlName = ""; urlValue = ""
                        } else { status = "Enter a name and a valid http(s) URL" }
                    }) { Text("Download from URL") }
                }
            }
        }

        item { SectionTitle("Runtime adapters (reference-informed)") }
        items(com.origin.agent.data.RuntimeRegistry.adapters.size) { i ->
            val a = com.origin.agent.data.RuntimeRegistry.adapters[i]
            InfoCard(a.name, "${a.notes}\nFormats: ${a.formats.joinToString()} • Ref: ${a.reference}", a.status)
        }
        item { SectionTitle("Discovery & governance") }
        item { InfoCard("Hugging Face-compatible sources / internet downloads", "Catalog entries include source/provenance metadata. When a real download URL is provided, Origin can fetch it over the internet (INTERNET permission). When offline or no URL is set, it creates a managed on-device package. SHA-256 is recorded.", "Implemented") }
        item { InfoCard("Capability-based selection", "Selection considers RAM, storage, battery, thermals, and task needs — not RAM alone. Compatibility is shown before load.", "Implemented") }
        item { InfoCard("Load/unload behavior", "Loaded model becomes the active local runtime context (used by Interaction/Media). Unload releases it without deleting files; Delete removes on-device files.", "Implemented") }
        item { InfoCard("RWKV/MNN/llamatik lessons", "Borrow local model switching, quantized mobile inference, and Kotlin runtime bridges — while keeping Origin provider-independent and contract-first.", "Applied") }
        item { Spacer(Modifier.height(20.dp)) }
    }
}

@Composable
fun CustomizeScreen() {
    val store = LocalOriginStore.current
    LazyColumn(modifier = Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            OriginScreenHeader(
                title = "Customize",
                subtitle = "Make Origin feel like yours — calm, clear, and personal.",
                icon = OriginGlyphs.Customize
            )
        }
        item { HeroBanner("Personalization with control.", "Adaptation is helpful only when it’s transparent and reversible. You decide what Origin remembers and changes.") }
        item { SectionTitle("Appearance") }
        item {
            OriginCard {
                Text("Theme", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Text("Choose how Origin looks. System follows your device setting.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(onClick = { store.updateTheme("System") }, enabled = store.themeMode != "System") { Text("System") }
                    FilledTonalButton(onClick = { store.updateTheme("Light") }, enabled = store.themeMode != "Light") { Text("Light") }
                    FilledTonalButton(onClick = { store.updateTheme("Dark") }, enabled = store.themeMode != "Dark") { Text("Dark") }
                }
                Spacer(Modifier.height(8.dp))
                Text("Active: ${store.themeMode}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            }
        }
        item { SectionTitle("Presence & motion") }
        item { com.origin.agent.ui.components.ToggleCard("Floating bubble", "Show Origin's movable bubble overlay inside the app.", store.floatingBubbleEnabled) { store.updateFloatingBubble(it) } }
        item { com.origin.agent.ui.components.ToggleCard("Reduce motion", "Minimize animations for comfort and accessibility.", store.reduceMotion) { store.updateReduceMotion(it) } }
        item { com.origin.agent.ui.components.InfoCard("Floating Presence (OFIS)", "Configure bubble, quick actions, mini agent, notifications and voice in Explore → Floating Presence.", "Ring 3") }
        item { Spacer(Modifier.height(20.dp)) }
    }
}
