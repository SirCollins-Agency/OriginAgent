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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(space.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text(space.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        StatusPill(space.type)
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
    LazyColumn(modifier = Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            OriginScreenHeader(
                title = "Model Hub",
                subtitle = "Discover, evaluate, and manage models and runtimes — adapter-based and replaceable.",
                icon = OriginGlyphs.Models
            )
        }
        item { HeroBanner("Local-first. Provider-independent.", "Origin separates model format, runtime, and hardware so capabilities stay portable. Model availability is never runtime compatibility.") }
        item { SectionTitle("Runtime adapters (reference-informed)") }
        items(com.origin.agent.data.RuntimeRegistry.adapters.size) { i ->
            val a = com.origin.agent.data.RuntimeRegistry.adapters[i]
            InfoCard(a.name, "${a.notes}\nFormats: ${a.formats.joinToString()} • Ref: ${a.reference}", a.status)
        }
        item { SectionTitle("Model catalog (local-first)") }
        items(com.origin.agent.data.RuntimeRegistry.sampleCatalog.size) { i ->
            val m = com.origin.agent.data.RuntimeRegistry.sampleCatalog[i]
            val compat = if (m.compatible) "" else "\nCompatibility: ${m.reason}"
            InfoCard(
                m.name,
                "${m.format} • ${m.sizeGb} GB${m.quantization?.let { " • $it" } ?: ""} • ${m.source}\nCapabilities: ${m.capabilities.joinToString()}$compat",
                if (m.compatible) "Compatible by policy" else "Needs review"
            )
        }
        item { SectionTitle("Discovery & governance") }
        item { InfoCard("Hugging Face-compatible sources", "Search, filter, import, update, and remove models with metadata and provenance preserved.", "Target") }
        item { InfoCard("Capability-based selection", "Selection considers RAM, storage, battery, thermals, and task needs — not RAM alone.", "Foundation") }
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
                    FilledTonalButton(onClick = { store.themeMode = "System" }, enabled = store.themeMode != "System") { Text("System") }
                    FilledTonalButton(onClick = { store.themeMode = "Light" }, enabled = store.themeMode != "Light") { Text("Light") }
                    FilledTonalButton(onClick = { store.themeMode = "Dark" }, enabled = store.themeMode != "Dark") { Text("Dark") }
                }
                Spacer(Modifier.height(8.dp))
                Text("Active: ${store.themeMode}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            }
        }
        item { SectionTitle("Presence & motion") }
        item { com.origin.agent.ui.components.ToggleCard("Floating bubble", "Show Origin's movable bubble overlay inside the app.", store.floatingBubbleEnabled) { store.floatingBubbleEnabled = it } }
        item { com.origin.agent.ui.components.ToggleCard("Reduce motion", "Minimize animations for comfort and accessibility.", store.reduceMotion) { store.reduceMotion = it } }
        item { com.origin.agent.ui.components.InfoCard("Floating Presence (OFIS)", "Configure bubble, quick actions, mini agent, notifications and voice in Explore → Floating Presence.", "Ring 3") }
        item { Spacer(Modifier.height(20.dp)) }
    }
}
