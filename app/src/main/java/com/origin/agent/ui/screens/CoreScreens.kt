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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.LocalLibrary
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.ViewModule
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
import com.origin.agent.data.ModuleStatus
import com.origin.agent.data.OriginCatalog
import com.origin.agent.ui.LocalOriginStore
import com.origin.agent.ui.components.EmptyState
import com.origin.agent.ui.components.HeroBanner
import com.origin.agent.ui.components.OriginCard
import com.origin.agent.ui.components.OriginScreenHeader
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
                subtitle = "Context, ownership, and collaboration boundaries — without unnecessary complexity.",
                icon = Icons.Outlined.ViewModule,
                action = { FilledTonalButton(onClick = { showAdd = true }) { Icon(Icons.Outlined.Add, null); Spacer(Modifier.padding(2.dp)); Text("New space") } }
            )
        }
        item { HeroBanner("Your contexts, clearly separated.", "Spaces can hold resources, projects, and AI context. Personal by default, collaborative when you need it.") }
        if (store.spaces.isEmpty()) {
            item { EmptyState(Icons.Outlined.ViewModule, "No spaces yet", "Create a space to organize work and context.") { Button(onClick = { showAdd = true }) { Text("Create a space") } } }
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
                subtitle = "Sustained environments for meaningful work — goals, context, and progress.",
                icon = Icons.Outlined.AccountTree,
                action = { FilledTonalButton(onClick = { showAdd = true }) { Icon(Icons.Outlined.Add, null); Spacer(Modifier.padding(2.dp)); Text("New project") } }
            )
        }
        item { HeroBanner("Work that has a home.", "Projects hold objectives, plans, files, and history. No Git required — but Git can integrate when you need it.") }
        if (store.projects.isEmpty()) {
            item { EmptyState(Icons.Outlined.AccountTree, "No projects yet", "Create a project to give your work a clear home.") { Button(onClick = { showAdd = true }) { Text("Create a project") } } }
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
                    OutlinedTextField(goal, { goal = it }, label = { Text("Goal / outcome") }, minLines = 2)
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
                icon = Icons.Outlined.LocalLibrary,
                action = { FilledTonalButton(onClick = { showAdd = true }) { Icon(Icons.Outlined.Add, null); Spacer(Modifier.padding(2.dp)); Text("Add item") } }
            )
        }
        item { HeroBanner("Your knowledge, organized.", "Save notes, references, templates, and memory notes. Local-first and always under your control.") }
        if (store.library.isEmpty()) {
            item { EmptyState(Icons.Outlined.LocalLibrary, "Library is empty", "Add a note or save a message from chat.") { Button(onClick = { showAdd = true }) { Text("Add an item") } } }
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
                subtitle = "Discover, manage, and select models and runtimes — adapter-based and replaceable.",
                icon = Icons.Outlined.SmartToy
            )
        }
        item { HeroBanner("Local-first. Provider-independent.", "Origin separates model format, runtime, and hardware so capabilities stay portable. QVAC is the planned local runtime adapter.") }
        item { SectionTitle("Runtime foundation (planned adapters)") }
        item { InfoCard("QVAC (Tether) — local runtime", "Planned local-first adapter for text, embeddings, RAG, speech, and multimodal. Runs behind stable Origin Runtime contracts.", "Planned") }
        item { InfoCard("Cloud / remote runtimes", "Optional remote inference when you choose it. Never mandatory for core functionality.", "Optional") }
        item { SectionTitle("Supported format targets") }
        items(listOf(
            Triple("GGUF", "Local LLM format, quantized for efficient on-device use.", "Target"),
            Triple("SafeTensors", "Safe model weight format for portable loading.", "Target"),
            Triple("ONNX", "Cross-runtime model interchange format.", "Target"),
            Triple("LiteRT / ExecuTorch", "On-device runtime formats for mobile/edge.", "Target"),
        )) { (name, desc, status) -> InfoCard(name, desc, status) }
        item { SectionTitle("Device-aware selection") }
        item { InfoCard("Resource-aware by design", "Model selection will consider RAM, storage, battery, thermal state, and task needs. Heavy capabilities degrade gracefully on 4GB devices.", "Foundation") }
        item { SectionTitle("Governance") }
        item { InfoCard("No vendor lock-in", "Models and providers are swappable through adapters. Import/export and provenance are first-class requirements.", "Foundation") }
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
                icon = Icons.Outlined.Tune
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
        item { SectionTitle("Intelligence preferences") }
        item { ToggleCard("Proactive suggestions", "Let Origin suggest helpful next steps. Never takes high-impact actions without permission.", store.proactiveSuggestions) { store.proactiveSuggestions = it } }
        item { ToggleCard("Local-only mode", "Prefer on-device processing and keep cloud features off by default.", store.localOnly) { store.localOnly = it } }
        item { SectionTitle("Identity") }
        item {
            OriginCard {
                Text("How Origin addresses you", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Text(if (store.userName.isNotBlank()) "Current name: ${store.userName}" else "No name set. Origin will use a friendly default.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item { Spacer(Modifier.height(20.dp)) }
    }
}

@Composable internal fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 4.dp))
}

@Composable internal fun InfoCard(title: String, body: String, status: String) {
    OriginCard {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            StatusPill(status, tint = MaterialTheme.colorScheme.tertiary)
        }
        Spacer(Modifier.height(6.dp))
        Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable internal fun ToggleCard(title: String, body: String, checked: Boolean, onChecked: (Boolean) -> Unit) {
    OriginCard {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column(Modifier.weight(1f).padding(end = 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            androidx.compose.material3.Switch(checked = checked, onCheckedChange = onChecked)
        }
    }
}
