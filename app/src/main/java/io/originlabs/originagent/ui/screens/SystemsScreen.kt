package io.originlabs.originagent.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.originlabs.originagent.core.DirectoryEntry
import io.originlabs.originagent.core.McpServer
import io.originlabs.originagent.core.ModelEndpoints
import io.originlabs.originagent.core.OriginSkill
import io.originlabs.originagent.core.Plan
import io.originlabs.originagent.core.PlanStatus
import io.originlabs.originagent.core.SkillRegistry
import io.originlabs.originagent.core.StepStatus
import io.originlabs.originagent.core.SubagentCatalog
import io.originlabs.originagent.ui.OriginViewModel
import io.originlabs.originagent.ui.components.CodeBlock
import io.originlabs.originagent.ui.components.EmptyState
import io.originlabs.originagent.ui.components.GhostAction
import io.originlabs.originagent.ui.components.GlassCard
import io.originlabs.originagent.ui.components.GradientAction
import io.originlabs.originagent.ui.components.IconTile
import io.originlabs.originagent.ui.components.OriginSegmented
import io.originlabs.originagent.ui.components.Pressable
import io.originlabs.originagent.ui.components.StatusPill
import io.originlabs.originagent.ui.components.Tag
import io.originlabs.originagent.ui.icons.OriginIcons
import io.originlabs.originagent.ui.theme.ODL
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * The intelligence systems behind the Agent: live model discovery, plans and
 * sub-agents, skills, MCP/UTCP endpoints and the local directory. Each tab is a
 * working surface, not a roadmap placeholder.
 */
@Composable
fun SystemsScreen(viewModel: OriginViewModel, initialTab: Int = 0) {
    var tab by rememberSaveable { mutableIntStateOf(initialTab) }
    LaunchedEffect(initialTab) { tab = initialTab }

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        Column(Modifier.padding(horizontal = 20.dp, vertical = 10.dp)) {
            Text(
                text = "INTELLIGENCE SYSTEMS",
                style = MaterialTheme.typography.labelSmall,
                color = ODL.Mint,
            )
            Spacer(Modifier.height(5.dp))
            Text(
                text = "Models, plans and connections",
                style = MaterialTheme.typography.headlineMedium,
                color = ODL.Text,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Everything here runs locally or against an endpoint you choose. Nothing is silently routed.",
                style = MaterialTheme.typography.bodySmall,
                color = ODL.TextMuted,
            )
        }
        OriginSegmented(
            options = listOf("Models", "Plans", "Skills", "MCP", "Directory"),
            selected = tab,
            onSelect = { tab = it },
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
        )
        when (tab) {
            0 -> ModelsTab(viewModel)
            1 -> PlansTab(viewModel)
            2 -> SkillsTab(viewModel)
            3 -> ConnectTab(viewModel)
            else -> DirectoryTab(viewModel)
        }
    }
}

// -- Models -----------------------------------------------------------------

@Composable
private fun ModelsTab(viewModel: OriginViewModel) {
    val uriHandler = LocalUriHandler.current
    var endpoint by remember { mutableStateOf(viewModel.modelConfig.endpoint) }
    var key by remember { mutableStateOf(viewModel.modelConfig.apiKey) }
    var query by remember { mutableStateOf(viewModel.modelDiscoveryQuery) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 124.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            GlassCard(contentPadding = 18.dp, glow = ODL.Mint) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconTile(OriginIcons.Cpu, ODL.Mint, size = 38.dp, iconSize = 17.dp)
                        Spacer(Modifier.width(11.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = viewModel.modelRoute.label,
                                style = MaterialTheme.typography.titleMedium,
                                color = ODL.Text,
                            )
                            Text(
                                text = if (viewModel.activeLocalId.isNotBlank()) {
                                    "On-device · " +
                                        (viewModel.localModelFor(viewModel.activeLocalId)?.name
                                            ?: "installed model")
                                } else if (viewModel.activeModelId == "origin-local") {
                                    "No model required · works offline"
                                } else {
                                    viewModel.activeModelId
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = ODL.TextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        StatusPill(
                            text = if (viewModel.modelRoute.runtime.name == "DETERMINISTIC") {
                                "Local"
                            } else {
                                "Model"
                            },
                            color = if (viewModel.modelRoute.runtime.name == "DETERMINISTIC") {
                                ODL.Mint
                            } else {
                                ODL.Sky
                            },
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = viewModel.modelRoute.detail,
                        style = MaterialTheme.typography.bodySmall,
                        color = ODL.TextSecondary,
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        GhostAction(
                            text = if (viewModel.probingModels) "Probing…" else "Refresh",
                            onClick = { viewModel.refreshModels(announce = true) },
                            enabled = !viewModel.probingModels,
                            icon = OriginIcons.RefreshCw,
                            modifier = Modifier.weight(1f),
                        )
                        GhostAction(
                            text = "Use local",
                            onClick = { viewModel.useOriginLocal() },
                            icon = OriginIcons.Cpu,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        onDeviceModelsSection(viewModel)

        item {
            SectionTitle("YOUR ENDPOINT", "Any OpenAI-compatible runtime: QVAC, Ollama, LM Studio, llama.cpp or a hosted API.")
        }

        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
            ) {
                ModelEndpoints.presets.forEach { preset ->
                    SelectChip(
                        label = preset.label,
                        selected = viewModel.modelConfig.endpoint.trimEnd('/') ==
                            preset.endpoint.trimEnd('/'),
                        onClick = {
                            endpoint = preset.endpoint
                            key = ""
                        },
                    )
                    Spacer(Modifier.width(8.dp))
                }
            }
        }

        item {
            GlassCard(contentPadding = 18.dp) {
                Column {
                    OriginField(
                        value = endpoint,
                        onValueChange = { endpoint = it },
                        label = "Endpoint",
                        placeholder = "http://127.0.0.1:8080/v1",
                        leadingIcon = OriginIcons.Globe,
                    )
                    Spacer(Modifier.height(10.dp))
                    OriginField(
                        value = key,
                        onValueChange = { key = it },
                        label = "API key · optional",
                        placeholder = "Stored on this device only",
                        leadingIcon = OriginIcons.Lock,
                        visualTransformation = PasswordVisualTransformation(),
                    )
                    Spacer(Modifier.height(10.dp))
                    val local = ModelEndpoints.isLocal(viewModel.modelConfig.endpoint)
                    Text(
                        text = if (viewModel.modelConfig.enabled) {
                            if (local) {
                                "Configured endpoint is local. Prompts and ranked memory stay inside your network."
                            } else {
                                "Configured endpoint is remote. Prompts leave the device; stored memory is not attached."
                            }
                        } else {
                            "No endpoint connected. Origin local answers without a network."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (local || !viewModel.modelConfig.enabled) ODL.TextMuted else ODL.Amber,
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        GradientAction(
                            text = if (viewModel.probingModels) "Connecting…" else "Save & probe",
                            onClick = { viewModel.saveModelEndpoint(endpoint, key) },
                            enabled = !viewModel.probingModels,
                            icon = OriginIcons.Wifi,
                            modifier = Modifier.weight(1f),
                        )
                        GhostAction(
                            text = "Disconnect",
                            onClick = { viewModel.disconnectModelEndpoint() },
                            enabled = viewModel.modelConfig.enabled,
                            icon = OriginIcons.X,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    val health = viewModel.modelHealth
                    if (health != null) {
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = health.detail,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (health.reachable) ODL.Mint else ODL.Rose,
                        )
                    }
                }
            }
        }

        if (viewModel.endpointModels.isNotEmpty()) {
            item { SectionTitle("SERVED BY YOUR ENDPOINT", "Selecting one makes it the model the Agent asks.") }
            items(viewModel.endpointModels, key = { "endpoint-${it.id}" }) { model ->
                val active = viewModel.activeModelId == model.id
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    contentPadding = 16.dp,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconTile(OriginIcons.Cpu, if (active) ODL.Mint else ODL.Sky, size = 32.dp, iconSize = 14.dp)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = model.id,
                                style = MaterialTheme.typography.titleSmall,
                                color = ODL.Text,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = model.author.ifBlank { "Advertised by your endpoint" },
                                style = MaterialTheme.typography.labelSmall,
                                color = ODL.TextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (active) {
                            StatusPill("Active", color = ODL.Mint)
                        } else {
                            GhostAction(
                                text = "Use",
                                onClick = { viewModel.selectEndpointModel(model.id) },
                            )
                        }
                    }
                }
            }
        }

        item {
            SectionTitle("DISCOVER ON HUGGING FACE", "Search real GGUF models. A result is a lead; your endpoint must load it before it can answer.")
        }

        item {
            GlassCard(contentPadding = 18.dp) {
                Column {
                    OriginField(
                        value = query,
                        onValueChange = {
                            query = it
                            viewModel.updateModelDiscoveryQuery(it)
                        },
                        label = "Search the catalogue",
                        placeholder = "qwen, llama, gemma, mistral…",
                        leadingIcon = OriginIcons.Search,
                    )
                    Spacer(Modifier.height(12.dp))
                    GradientAction(
                        text = if (viewModel.searchingModels) "Searching…" else "Search models",
                        onClick = { viewModel.discoverModels(query) },
                        enabled = !viewModel.searchingModels,
                        icon = OriginIcons.Search,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    val error = viewModel.modelDiscoveryError
                    if (error != null) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = error,
                            style = MaterialTheme.typography.labelSmall,
                            color = ODL.Amber,
                        )
                    }
                }
            }
        }

        items(viewModel.publicModels, key = { "hf-${it.id}" }) { model ->
            val active = viewModel.activeModelId == model.id
            val served = viewModel.endpointModels.any { it.id == model.id }
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                contentPadding = 16.dp,
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconTile(OriginIcons.Box, ODL.Violet, size = 32.dp, iconSize = 14.dp)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = model.id,
                                style = MaterialTheme.typography.titleSmall,
                                color = ODL.Text,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = buildString {
                                    append(model.author.ifBlank { "Hugging Face" })
                                    if (model.pipeline.isNotBlank()) append(" · ${model.pipeline}")
                                    if (model.updated.isNotBlank()) append(" · ${model.updated}")
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = ODL.TextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (model.gated) StatusPill("Gated", color = ODL.Amber)
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        StatusPill("${compact(model.downloads)} downloads", color = ODL.Sky, dot = false)
                        Spacer(Modifier.width(7.dp))
                        StatusPill("${model.likes} likes", color = ODL.Rose, dot = false)
                        if (served) {
                            Spacer(Modifier.width(7.dp))
                            StatusPill("Served here", color = ODL.Mint, dot = false)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        GhostAction(
                            text = "Open",
                            onClick = { runCatching { uriHandler.openUri(model.url) } },
                            icon = OriginIcons.ExternalLink,
                            modifier = Modifier.weight(1f),
                        )
                        GradientAction(
                            text = if (active) "Active" else "Target",
                            onClick = { viewModel.selectEndpointModel(model.id) },
                            enabled = !active,
                            icon = OriginIcons.Zap,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Spacer(Modifier.height(7.dp))
                    Text(
                        text = if (served) {
                            "This endpoint already advertises the exact id."
                        } else {
                            "Targeting assumes your endpoint serves this id; otherwise Origin falls back and says why."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = ODL.TextMuted,
                    )
                }
            }
        }

        item {
            Text(
                text = "Origin bundles no weights. The endpoint does the inference; discovery only lists what exists.",
                style = MaterialTheme.typography.labelSmall,
                color = ODL.TextMuted,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

// -- Plans & sub-agents -----------------------------------------------------

@Composable
private fun PlansTab(viewModel: OriginViewModel) {
    var goal by remember { mutableStateOf("") }
    var agentId by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 124.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            GlassCard(contentPadding = 18.dp) {
                Column {
                    Text(
                        text = "Create a visible plan",
                        style = MaterialTheme.typography.titleMedium,
                        color = ODL.Text,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Origin decomposes the goal, recalls local context and stops before any external action.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ODL.TextMuted,
                    )
                    Spacer(Modifier.height(12.dp))
                    OriginField(
                        value = goal,
                        onValueChange = { goal = it },
                        label = "Goal",
                        placeholder = "Launch the beta, organise my week, research a topic…",
                        leadingIcon = OriginIcons.Sparkles,
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "SUB-AGENT",
                        style = MaterialTheme.typography.labelSmall,
                        color = ODL.TextMuted,
                    )
                    Spacer(Modifier.height(7.dp))
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        SelectChip(
                            label = "Origin",
                            selected = agentId == null,
                            onClick = { agentId = null },
                        )
                        Spacer(Modifier.width(7.dp))
                        SubagentCatalog.all.forEach { agent ->
                            SelectChip(
                                label = agent.name,
                                selected = agentId == agent.id,
                                color = ODL.Violet,
                                onClick = { agentId = agent.id },
                            )
                            Spacer(Modifier.width(7.dp))
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    GradientAction(
                        text = "Create plan",
                        onClick = {
                            if (agentId == null) {
                                viewModel.createPlan(goal)
                            } else {
                                viewModel.planWithSubagent(agentId!!, goal)
                            }
                            goal = ""
                        },
                        icon = OriginIcons.GitBranch,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        item {
            GlassCard(contentPadding = 16.dp) {
                Column {
                    Text(
                        text = "SUB-AGENTS ON THIS DEVICE",
                        style = MaterialTheme.typography.labelSmall,
                        color = ODL.TextMuted,
                    )
                    Spacer(Modifier.height(8.dp))
                    SubagentCatalog.all.forEach { agent ->
                        Row(
                            modifier = Modifier.padding(vertical = 6.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Box(
                                Modifier
                                    .padding(top = 5.dp)
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(ODL.Violet),
                            )
                            Spacer(Modifier.width(9.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = "${agent.name} · ${agent.role}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ODL.Text,
                                )
                                Text(
                                    text = agent.description,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ODL.TextMuted,
                                )
                            }
                        }
                    }
                }
            }
        }

        if (viewModel.plans.isEmpty()) {
            item {
                EmptyState(
                    icon = OriginIcons.GitBranch,
                    title = "No plans yet",
                    body = "Write a goal above. Plans, their steps and results persist on this device.",
                    modifier = Modifier.padding(top = 12.dp),
                )
            }
        } else {
            items(viewModel.plans, key = { "plan-${it.id}" }) { plan ->
                PlanCard(
                    plan = plan,
                    running = viewModel.planRunningId == plan.id,
                    onRun = { viewModel.runPlan(plan.id) },
                    onStop = { viewModel.stopPlan(plan.id) },
                    onReset = { viewModel.resetPlan(plan.id) },
                    onDelete = { viewModel.deletePlan(plan.id) },
                    onStep = { stepId, done -> viewModel.markPlanStep(plan.id, stepId, done) },
                )
            }
        }
    }
}

@Composable
private fun PlanCard(
    plan: Plan,
    running: Boolean,
    onRun: () -> Unit,
    onStop: () -> Unit,
    onReset: () -> Unit,
    onDelete: () -> Unit,
    onStep: (String, Boolean) -> Unit,
) {
    val statusColor = when (plan.status) {
        PlanStatus.DRAFT -> ODL.TextMuted
        PlanStatus.RUNNING -> ODL.Sky
        PlanStatus.DONE -> ODL.Mint
        PlanStatus.STOPPED -> ODL.Amber
    }
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        contentPadding = 18.dp,
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconTile(OriginIcons.GitBranch, statusColor, size = 32.dp, iconSize = 14.dp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = plan.goal,
                        style = MaterialTheme.typography.titleMedium,
                        color = ODL.Text,
                    )
                    Text(
                        text = "${plan.source} · ${formatDay(plan.at)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ODL.TextMuted,
                    )
                }
                StatusPill(plan.status.name.lowercase().replaceFirstChar { it.uppercase() }, color = statusColor)
            }
            Spacer(Modifier.height(10.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(ODL.SurfaceSunken),
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(plan.progress.coerceIn(0f, 1f))
                        .height(4.dp)
                        .background(statusColor),
                )
            }
            Spacer(Modifier.height(12.dp))
            plan.steps.forEach { step ->
                val done = step.status == StepStatus.DONE
                val skipped = step.status == StepStatus.SKIPPED
                Row(
                    modifier = Modifier.padding(vertical = 5.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Pressable(
                        onClick = { onStep(step.id, !done) },
                        enabled = !running,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    done -> ODL.Mint.copy(alpha = 0.18f)
                                    skipped -> ODL.Amber.copy(alpha = 0.14f)
                                    else -> ODL.SurfaceRaised
                                },
                            )
                            .border(
                                1.dp,
                                if (done) ODL.Mint.copy(alpha = 0.5f) else ODL.LineSoft,
                                CircleShape,
                            ),
                    ) {
                        Box(
                            Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (done) {
                                Icon(
                                    imageVector = OriginIcons.Check,
                                    contentDescription = "Mark step pending",
                                    tint = ODL.Mint,
                                    modifier = Modifier.size(11.dp),
                                )
                            }
                        }
                    }
                    Spacer(Modifier.width(9.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = step.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = ODL.Text,
                        )
                        Text(
                            text = step.result ?: step.detail,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (step.result != null) ODL.TextSecondary else ODL.TextMuted,
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                if (running) {
                    GhostAction(
                        text = "Stop",
                        onClick = onStop,
                        icon = OriginIcons.X,
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    GradientAction(
                        text = if (plan.status == PlanStatus.DONE) "Run again" else "Run safe steps",
                        onClick = onRun,
                        icon = OriginIcons.Zap,
                        modifier = Modifier.weight(1f),
                    )
                }
                GhostAction(
                    text = "Reset",
                    onClick = onReset,
                    icon = OriginIcons.RefreshCw,
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                GhostAction(
                    text = "Delete plan",
                    onClick = onDelete,
                    icon = OriginIcons.Trash2,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

// -- Skills -----------------------------------------------------------------

@Composable
private fun SkillsTab(viewModel: OriginViewModel) {
    var dialogSkill by remember { mutableStateOf<OriginSkill?>(null) }
    var draft by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 124.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            GlassCard(contentPadding = 18.dp) {
                Column {
                    Text(
                        text = "Tool & skill registry",
                        style = MaterialTheme.typography.titleMedium,
                        color = ODL.Text,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Every skill declares what it reads, writes or sends. Run one by hand here; the same permissions apply when the planner invokes it.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ODL.TextMuted,
                    )
                }
            }
        }

        val result = viewModel.skillResult
        if (result != null) {
            item {
                GlassCard(contentPadding = 16.dp, glow = ODL.Mint) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = result.first,
                                style = MaterialTheme.typography.titleSmall,
                                color = ODL.Mint,
                            )
                            Spacer(Modifier.weight(1f))
                            GhostAction(
                                text = "Clear",
                                onClick = { viewModel.clearSkillResult() },
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        CodeBlock(result.second, maxHeight = 240.dp)
                    }
                }
            }
        }

        items(SkillRegistry.all, key = { "skill-${it.id}" }) { skill ->
            val enabled = skill.id !in viewModel.disabledSkills
            val running = viewModel.runningSkillId == skill.id
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                contentPadding = 17.dp,
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconTile(
                            icon = when (skill.id) {
                                "recall" -> OriginIcons.Search
                                "brief" -> OriginIcons.BookOpen
                                "plan" -> OriginIcons.GitBranch
                                "capture" -> OriginIcons.Paperclip
                                "organise" -> OriginIcons.Folder
                                "qvac-check" -> OriginIcons.Cpu
                                else -> OriginIcons.ShieldCheck
                            },
                            tint = if (enabled) ODL.Mint else ODL.TextMuted,
                            size = 34.dp,
                            iconSize = 15.dp,
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = skill.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = ODL.Text,
                            )
                            Text(
                                text = skill.category,
                                style = MaterialTheme.typography.labelSmall,
                                color = ODL.TextMuted,
                            )
                        }
                        StatusPill(
                            text = skill.permission.label,
                            color = when (skill.permission) {
                                io.originlabs.originagent.core.SkillPermission.READ_LOCAL -> ODL.Sky
                                io.originlabs.originagent.core.SkillPermission.WRITE_LOCAL -> ODL.Amber
                                io.originlabs.originagent.core.SkillPermission.NETWORK -> ODL.Violet
                            },
                            dot = false,
                        )
                    }
                    Spacer(Modifier.height(7.dp))
                    Text(
                        text = skill.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = ODL.TextSecondary,
                    )
                    Spacer(Modifier.height(11.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        SelectChip(
                            label = if (enabled) "Enabled" else "Disabled",
                            selected = enabled,
                            color = if (enabled) ODL.Mint else ODL.TextMuted,
                            onClick = { viewModel.setSkillEnabled(skill.id, !enabled) },
                        )
                        Spacer(Modifier.weight(1f))
                        GhostAction(
                            text = when {
                                running -> "Running…"
                                skill.id == "recall" -> "Recall"
                                skill.id == "plan" -> "Plan"
                                skill.id == "capture" -> "Capture"
                                else -> "Run"
                            },
                            onClick = {
                                if (skill.id in setOf("recall", "plan", "capture")) {
                                    draft = ""
                                    dialogSkill = skill
                                } else {
                                    viewModel.runSkill(skill.id)
                                }
                            },
                            enabled = enabled && !running,
                            icon = OriginIcons.Zap,
                        )
                    }
                }
            }
        }
    }

    val skill = dialogSkill
    if (skill != null) {
        AlertDialog(
            onDismissRequest = { dialogSkill = null },
            containerColor = ODL.Surface,
            title = { Text(skill.name, color = ODL.Text) },
            text = {
                Column {
                    Text(
                        text = skill.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = ODL.TextMuted,
                    )
                    Spacer(Modifier.height(12.dp))
                    OriginField(
                        value = draft,
                        onValueChange = { draft = it },
                        label = when (skill.id) {
                            "capture" -> "Note"
                            "plan" -> "Goal"
                            else -> "Query"
                        },
                        placeholder = when (skill.id) {
                            "capture" -> "What should Origin keep?"
                            "plan" -> "What do you want to move forward?"
                            else -> "launch, research, this week…"
                        },
                        singleLine = skill.id != "capture",
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.runSkill(skill.id, draft)
                        dialogSkill = null
                    },
                    enabled = draft.isNotBlank(),
                ) {
                    Text("Run", color = ODL.Mint)
                }
            },
            dismissButton = {
                TextButton(onClick = { dialogSkill = null }) {
                    Text("Cancel", color = ODL.TextMuted)
                }
            },
        )
    }
}

// -- MCP / UTCP -------------------------------------------------------------

@Composable
private fun ConnectTab(viewModel: OriginViewModel) {
    var name by remember { mutableStateOf("") }
    var endpoint by remember { mutableStateOf("") }
    var auth by remember { mutableStateOf("") }
    var protocol by remember { mutableStateOf("MCP") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 124.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            GlassCard(contentPadding = 18.dp) {
                Column {
                    Text(
                        text = "MCP & UTCP endpoints",
                        style = MaterialTheme.typography.titleMedium,
                        color = ODL.Text,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Add a real server, then probe it. MCP uses a JSON-RPC initialize request; UTCP fetches the manual. Secrets stay on this device.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ODL.TextMuted,
                    )
                    Spacer(Modifier.height(12.dp))
                    OriginField(
                        value = name,
                        onValueChange = { name = it },
                        label = "Name",
                        placeholder = "Local tools, research server…",
                        leadingIcon = OriginIcons.Terminal,
                    )
                    Spacer(Modifier.height(10.dp))
                    OriginField(
                        value = endpoint,
                        onValueChange = { endpoint = it },
                        label = "Endpoint",
                        placeholder = "https://example.com/mcp",
                        leadingIcon = OriginIcons.Globe,
                    )
                    Spacer(Modifier.height(10.dp))
                    OriginField(
                        value = auth,
                        onValueChange = { auth = it },
                        label = "Authorization header · optional",
                        placeholder = "Bearer …",
                        leadingIcon = OriginIcons.Lock,
                        visualTransformation = PasswordVisualTransformation(),
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SelectChip("MCP", protocol == "MCP", onClick = { protocol = "MCP" })
                        SelectChip("UTCP", protocol == "UTCP", color = ODL.Violet, onClick = { protocol = "UTCP" })
                    }
                    Spacer(Modifier.height(12.dp))
                    GradientAction(
                        text = "Add endpoint",
                        onClick = {
                            viewModel.addServer(name, endpoint, protocol, auth)
                            name = ""
                            endpoint = ""
                            auth = ""
                        },
                        icon = OriginIcons.Plus,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        if (viewModel.servers.isEmpty()) {
            item {
                EmptyState(
                    icon = OriginIcons.Link2,
                    title = "No endpoints yet",
                    body = "Add an MCP or UTCP server above. The probe will tell you exactly what answered.",
                    modifier = Modifier.padding(top = 12.dp),
                )
            }
        } else {
            items(viewModel.servers, key = { "server-${it.id}" }) { server ->
                ServerCard(
                    server = server,
                    probing = viewModel.probingServerId == server.id,
                    onProbe = { viewModel.probeServer(server.id) },
                    onToggle = { viewModel.toggleServer(server.id) },
                    onRemove = { viewModel.removeServer(server.id) },
                )
            }
        }
    }
}

@Composable
private fun ServerCard(
    server: McpServer,
    probing: Boolean,
    onProbe: () -> Unit,
    onToggle: () -> Unit,
    onRemove: () -> Unit,
) {
    val reachable = server.status.contains("reachable", true) ||
        server.status.contains("answered", true) ||
        server.status.contains("MCP 2", true)
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        contentPadding = 17.dp,
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconTile(
                    icon = if (server.protocol.equals("UTCP", true)) OriginIcons.Globe else OriginIcons.Terminal,
                    tint = if (server.enabled) ODL.Violet else ODL.TextMuted,
                    size = 34.dp,
                    iconSize = 15.dp,
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = server.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = ODL.Text,
                    )
                    Text(
                        text = server.endpoint,
                        style = MaterialTheme.typography.labelSmall,
                        color = ODL.TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Tag(server.protocol, color = ODL.Violet)
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = server.status,
                style = MaterialTheme.typography.labelSmall,
                color = if (reachable) ODL.Mint else ODL.TextMuted,
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GhostAction(
                    text = if (probing) "Probing…" else "Probe",
                    onClick = onProbe,
                    enabled = !probing && server.enabled,
                    icon = OriginIcons.Wifi,
                    modifier = Modifier.weight(1f),
                )
                SelectChip(
                    label = if (server.enabled) "On" else "Off",
                    selected = server.enabled,
                    onClick = onToggle,
                )
                Pressable(
                    onClick = onRemove,
                    modifier = Modifier
                        .clip(CircleShape)
                        .padding(10.dp),
                ) {
                    Icon(
                        imageVector = OriginIcons.Trash2,
                        contentDescription = "Remove endpoint",
                        tint = ODL.TextMuted,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

// -- Directory --------------------------------------------------------------

@Composable
private fun DirectoryTab(viewModel: OriginViewModel) {
    var name by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var transport by remember { mutableStateOf("JSONRPC") }
    var skills by remember { mutableStateOf("") }
    var editingId by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 124.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            GlassCard(contentPadding = 18.dp) {
                Column {
                    Text(
                        text = "Local agent directory",
                        style = MaterialTheme.typography.titleMedium,
                        color = ODL.Text,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "A structured, on-device list of agents you know. Add, edit by re-adding, remove and resync the self entry at any time.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ODL.TextMuted,
                    )
                    Spacer(Modifier.height(12.dp))
                    val self = viewModel.directoryEntries.firstOrNull { it.isSelf }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconTile(OriginIcons.Fingerprint, ODL.Mint, size = 36.dp, iconSize = 16.dp)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = self?.name ?: viewModel.device.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = ODL.Text,
                            )
                            Text(
                                text = self?.skills?.take(4)?.joinToString() ?: "Self entry not synced",
                                style = MaterialTheme.typography.labelSmall,
                                color = ODL.TextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        GhostAction(
                            text = "Sync self",
                            onClick = { viewModel.syncDirectory() },
                            icon = OriginIcons.RefreshCw,
                        )
                    }
                }
            }
        }

        item { HostedDirectoryCard(viewModel) }

        item { LivePairingCard(viewModel) }

        item {
            GlassCard(contentPadding = 18.dp) {
                Column {
                    Text(
                        text = if (editingId == null) "ADD AN AGENT" else "EDIT AGENT",
                        style = MaterialTheme.typography.labelSmall,
                        color = ODL.TextMuted,
                    )
                    Spacer(Modifier.height(8.dp))
                    OriginField(
                        value = name,
                        onValueChange = { name = it },
                        label = "Name",
                        placeholder = "Research peer, home server…",
                        leadingIcon = OriginIcons.User,
                    )
                    Spacer(Modifier.height(10.dp))
                    OriginField(
                        value = url,
                        onValueChange = { url = it },
                        label = "URL or local address",
                        placeholder = "https://peer.example/a2a or local://notes",
                        leadingIcon = OriginIcons.Globe,
                    )
                    Spacer(Modifier.height(10.dp))
                    OriginField(
                        value = skills,
                        onValueChange = { skills = it },
                        label = "Skills · comma separated",
                        placeholder = "recall, brief, organise",
                        leadingIcon = OriginIcons.Zap,
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        listOf("JSONRPC", "A2A HTTP", "MCP", "UTCP").forEach { option ->
                            SelectChip(
                                label = option,
                                selected = transport == option,
                                color = ODL.Sky,
                                onClick = { transport = option },
                            )
                            Spacer(Modifier.width(7.dp))
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        GradientAction(
                            text = if (editingId == null) "Add to directory" else "Save changes",
                            onClick = {
                                val id = editingId
                                if (id == null) {
                                    viewModel.addDirectoryEntry(name, url, transport, skills)
                                } else {
                                    viewModel.updateDirectoryEntry(id, name, url, transport, skills)
                                }
                                name = ""
                                url = ""
                                skills = ""
                                editingId = null
                            },
                            icon = if (editingId == null) OriginIcons.Plus else OriginIcons.Check,
                            modifier = Modifier.weight(1f),
                        )
                        if (editingId != null) {
                            GhostAction(
                                text = "Cancel",
                                onClick = {
                                    name = ""
                                    url = ""
                                    skills = ""
                                    editingId = null
                                },
                            )
                        }
                    }
                }
            }
        }

        val others = viewModel.directoryEntries.filterNot { it.isSelf }
        if (others.isEmpty()) {
            item {
                EmptyState(
                    icon = OriginIcons.Compass,
                    title = "Only Origin is here",
                    body = "Add a peer above. Entries are local metadata; nothing is contacted until you choose to.",
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        } else {
            items(others, key = { "directory-${it.id}" }) { entry ->
                DirectoryCard(
                    entry = entry,
                    onEdit = {
                        editingId = entry.id
                        name = entry.name
                        url = entry.url
                        transport = entry.transport
                        skills = entry.skills.joinToString(", ")
                    },
                    onRemove = { viewModel.removeDirectoryEntry(entry.id) },
                )
            }
        }
    }
}

@Composable
private fun DirectoryCard(entry: DirectoryEntry, onEdit: () -> Unit, onRemove: () -> Unit) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        contentPadding = 16.dp,
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconTile(OriginIcons.Compass, ODL.Sky, size = 32.dp, iconSize = 14.dp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = entry.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = ODL.Text,
                    )
                    Text(
                        text = entry.url,
                        style = MaterialTheme.typography.labelSmall,
                        color = ODL.TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Tag(entry.transport, color = ODL.Sky)
            }
            if (entry.skills.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    entry.skills.forEach { skill ->
                        StatusPill(skill, color = ODL.Violet, dot = false)
                        Spacer(Modifier.width(6.dp))
                    }
                }
            }
            Spacer(Modifier.height(9.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Added ${formatDay(entry.addedAt)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = ODL.TextMuted,
                )
                Spacer(Modifier.weight(1f))
                Pressable(
                    onClick = onEdit,
                    modifier = Modifier
                        .clip(CircleShape)
                        .padding(8.dp),
                ) {
                    Icon(
                        imageVector = OriginIcons.Pencil,
                        contentDescription = "Edit directory entry",
                        tint = ODL.Sky,
                        modifier = Modifier.size(16.dp),
                    )
                }
                Pressable(
                    onClick = onRemove,
                    modifier = Modifier
                        .clip(CircleShape)
                        .padding(8.dp),
                ) {
                    Icon(
                        imageVector = OriginIcons.Trash2,
                        contentDescription = "Remove directory entry",
                        tint = ODL.TextMuted,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

// -- Shared bits ------------------------------------------------------------

@Composable
private fun SectionTitle(eyebrow: String, body: String) {
    Column {
        Text(
            text = eyebrow,
            style = MaterialTheme.typography.labelSmall,
            color = ODL.Mint,
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.bodySmall,
            color = ODL.TextMuted,
        )
    }
}

@Composable
private fun SelectChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    color: Color = ODL.Mint,
) {
    Pressable(
        onClick = onClick,
        modifier = Modifier
            .clip(CircleShape)
            .background(
                if (selected) color.copy(alpha = 0.13f) else ODL.SurfaceRaised.copy(alpha = 0.7f),
            )
            .border(
                1.dp,
                if (selected) color.copy(alpha = 0.34f) else ODL.LineSoft,
                CircleShape,
            ),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) color else ODL.TextSecondary,
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
        )
    }
}

private fun compact(value: Long): String = when {
    value >= 1_000_000 -> String.format(Locale.US, "%.1fM", value / 1_000_000.0)
    value >= 1_000 -> String.format(Locale.US, "%.1fk", value / 1_000.0)
    else -> value.toString()
}

private fun formatDay(at: Long): String {
    if (at <= 0L) return "—"
    return DateTimeFormatter.ofPattern("d MMM")
        .withZone(ZoneId.systemDefault())
        .format(Instant.ofEpochMilli(at))
}
