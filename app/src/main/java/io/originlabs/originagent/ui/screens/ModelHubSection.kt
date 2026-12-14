package io.originlabs.originagent.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.originlabs.originagent.core.BrowseFile
import io.originlabs.originagent.core.BrowseFormat
import io.originlabs.originagent.core.BrowseModel
import io.originlabs.originagent.core.LocalModelCatalogue
import io.originlabs.originagent.core.LocalModelDownload
import io.originlabs.originagent.core.LocalModelDownloader
import io.originlabs.originagent.core.LocalModelInstall
import io.originlabs.originagent.core.LocalModelSpec
import io.originlabs.originagent.core.QvacRuntime
import io.originlabs.originagent.ui.OriginViewModel
import io.originlabs.originagent.ui.components.GhostAction
import io.originlabs.originagent.ui.components.GlassCard
import io.originlabs.originagent.ui.components.GradientAction
import io.originlabs.originagent.ui.components.IconTile
import io.originlabs.originagent.ui.components.Pressable
import io.originlabs.originagent.ui.components.StatusPill
import io.originlabs.originagent.ui.components.Tag
import io.originlabs.originagent.ui.icons.OriginIcons
import io.originlabs.originagent.ui.theme.ODL

/**
 * The on-device half of the Model Hub.
 *
 * This is a real download queue: a person chooses a public model, Origin pulls
 * it from the model's own source, verifies the published SHA-256, stores it in
 * app-private storage and hands it to the MediaPipe LiteRT runtime. No weights
 * are bundled in the APK and no model is marked installed before it exists.
 */
internal fun LazyListScope.onDeviceModelsSection(viewModel: OriginViewModel) {
    item {
        Column {
            Text(
                text = "ON THIS DEVICE",
                style = MaterialTheme.typography.labelSmall,
                color = ODL.Mint,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = "Pull a model once, then answer with no network at all. " +
                    "Origin runs current .litertlm models through LiteRT-LM, MediaPipe .task files, " +
                    "and GGUF files through the bundled QVAC runtime on Android 9+ ARM64. " +
                    "Every download is checked against its published SHA-256 before it can run.",
                style = MaterialTheme.typography.bodySmall,
                color = ODL.TextMuted,
            )
        }
    }

    item { DiscoverModelsHeader(viewModel) }

    if (viewModel.browseLoading) {
        item {
            Text(
                text = "Reading the public catalogue…",
                style = MaterialTheme.typography.labelSmall,
                color = ODL.TextMuted,
            )
        }
    }

    viewModel.browseResults.forEach { model ->
        item(key = "browse-${model.repo}") { BrowseModelCard(model, viewModel) }
    }

    item {
        Column {
            Spacer(Modifier.height(4.dp))
            Text(
                text = "CURATED FOR 4 GB PHONES",
                style = MaterialTheme.typography.labelSmall,
                color = ODL.Mint,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = "Hand-checked builds with pinned sizes and hashes, ordered from smallest to largest.",
                style = MaterialTheme.typography.bodySmall,
                color = ODL.TextMuted,
            )
        }
    }

    val specs = LocalModelCatalogue.curated + viewModel.customLocalSpecs
    if (specs.isEmpty()) {
        item {
            GlassCard(contentPadding = 18.dp) {
                Text(
                    text = "The catalogue is empty. Add a direct .task or .litertlm link below.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ODL.TextMuted,
                )
            }
        }
    }

    items(specs, key = { "local-${it.id}" }) { spec ->
        val install = viewModel.localInstalls.firstOrNull { it.modelId == spec.id }
        val download = viewModel.modelDownloads[spec.id]
        val active = viewModel.activeLocalId == spec.id && install != null
        LocalModelCard(
            spec = spec,
            install = install,
            download = download,
            active = active,
            onInstall = { viewModel.installLocalModel(spec.id) },
            onCancel = { viewModel.cancelLocalDownload(spec.id) },
            onUse = { viewModel.selectLocalModel(spec.id) },
            onVerify = { viewModel.verifyLocalModel(spec.id) },
            onDelete = {
                if (LocalModelCatalogue.isCurated(spec.id)) {
                    viewModel.deleteLocalModel(spec.id)
                } else {
                    viewModel.removeCustomLocalModel(spec.id)
                }
            },
        )
    }

    item { AddCustomModelCard(viewModel) }

    item {
        Text(
            text = "Downloads come directly from the model's public source. Origin ships no weights " +
                "inside the APK. A model that fails verification is deleted, never run.",
            style = MaterialTheme.typography.labelSmall,
            color = ODL.TextMuted,
        )
    }
}

@Composable
private fun LocalModelCard(
    spec: LocalModelSpec,
    install: LocalModelInstall?,
    download: LocalModelDownload?,
    active: Boolean,
    onInstall: () -> Unit,
    onCancel: () -> Unit,
    onUse: () -> Unit,
    onVerify: () -> Unit,
    onDelete: () -> Unit,
) {
    val downloading = download != null &&
        (download.phase == LocalModelDownload.Phase.DOWNLOADING ||
            download.phase == LocalModelDownload.Phase.VERIFYING)
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        contentPadding = 17.dp,
        glow = if (active) ODL.Mint else null,
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconTile(
                    icon = OriginIcons.Cpu,
                    tint = when {
                        active -> ODL.Mint
                        install != null -> ODL.Sky
                        else -> ODL.Violet
                    },
                    size = 34.dp,
                    iconSize = 15.dp,
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = spec.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = ODL.Text,
                    )
                    Text(
                        text = "${spec.parameters} · ${spec.quantisation} · ${spec.sizeLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ODL.TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                when {
                    active -> StatusPill("Active", color = ODL.Mint)
                    install != null -> StatusPill("Ready", color = ODL.Sky)
                    else -> Tag(spec.license, color = ODL.Violet)
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = spec.description,
                style = MaterialTheme.typography.bodySmall,
                color = ODL.TextSecondary,
            )
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                StatusPill(spec.family, color = ODL.Sky, dot = false)
                StatusPill("${spec.contextTokens} ctx", color = ODL.Violet, dot = false)
                StatusPill("${spec.recommendedRamGb} GB RAM", color = ODL.Amber, dot = false)
            }

            if (downloading && download != null) {
                Spacer(Modifier.height(12.dp))
                LinearProgressIndicator(
                    progress = { download.fraction },
                    modifier = Modifier.fillMaxWidth(),
                    color = ODL.Mint,
                    trackColor = ODL.SurfaceSunken,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (download.phase == LocalModelDownload.Phase.VERIFYING) {
                        "Downloaded. Checking SHA-256 before anything runs…"
                    } else {
                        "${LocalModelDownloader.formatBytes(download.receivedBytes)} of " +
                            "${LocalModelDownloader.formatBytes(download.totalBytes)} · " +
                            "${(download.fraction * 100).toInt()}%"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = ODL.TextMuted,
                )
                Spacer(Modifier.height(9.dp))
                GhostAction(
                    text = "Stop",
                    onClick = onCancel,
                    icon = OriginIcons.X,
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                if (download?.phase == LocalModelDownload.Phase.FAILED) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = download.error ?: "The download failed. Nothing was installed.",
                        style = MaterialTheme.typography.labelSmall,
                        color = ODL.Rose,
                    )
                }
                Spacer(Modifier.height(11.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    if (install == null) {
                        GradientAction(
                            text = "Download ${spec.sizeLabel}",
                            onClick = onInstall,
                            icon = OriginIcons.Download,
                            modifier = Modifier.weight(1f),
                        )
                    } else {
                        if (!active) {
                            GradientAction(
                                text = "Use on this device",
                                onClick = onUse,
                                icon = OriginIcons.Zap,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        GhostAction(
                            text = "Verify",
                            onClick = onVerify,
                            icon = OriginIcons.ShieldCheck,
                            modifier = if (active) Modifier.weight(1f) else Modifier,
                        )
                    }
                    Pressable(
                        onClick = onDelete,
                        modifier = Modifier,
                    ) {
                        Tag("Remove", color = ODL.TextMuted)
                    }
                }
            }
        }
    }
}

/**
 * Search the public Hugging Face LiteRT catalogue and show the real files each
 * repository publishes. Nothing is installed from here without a published
 * SHA-256; the count and date are the repository's own metadata.
 */
@Composable
private fun DiscoverModelsHeader(viewModel: OriginViewModel) {
    var query by remember { mutableStateOf(viewModel.browseQuery) }
    LaunchedEffect(Unit) { viewModel.ensureBrowseLoaded() }

    GlassCard(contentPadding = 18.dp) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconTile(
                    icon = OriginIcons.Globe,
                    tint = ODL.Sky,
                    size = 32.dp,
                    iconSize = 15.dp,
                )
                Spacer(Modifier.width(9.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "DISCOVER PUBLIC MODELS",
                        style = MaterialTheme.typography.labelSmall,
                        color = ODL.Sky,
                    )
                    Text(
                        text = "The larger Hugging Face LiteRT catalogue, with sizes and hashes read " +
                            "from the publisher's own metadata.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ODL.TextMuted,
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            OriginField(
                value = query,
                onValueChange = { query = it },
                label = "Search models",
                placeholder = "qwen, lfm, granite, smollm…",
                leadingIcon = OriginIcons.Search,
            )
            Spacer(Modifier.height(9.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                GradientAction(
                    text = "Search",
                    onClick = { viewModel.searchLocalModels(query) },
                    icon = OriginIcons.Search,
                    modifier = Modifier.weight(1f),
                )
                GhostAction(
                    text = "Top",
                    onClick = {
                        query = ""
                        viewModel.searchLocalModels("")
                    },
                    icon = OriginIcons.Sparkles,
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = "${LocalModelDownloader.formatBytes(viewModel.localFreeBytes)} free on this device · " +
                    "${viewModel.deviceRamGb} GB RAM",
                style = MaterialTheme.typography.labelSmall,
                color = ODL.TextMuted,
            )
            viewModel.browseError?.let { error ->
                Spacer(Modifier.height(6.dp))
                Text(
                    text = error,
                    style = MaterialTheme.typography.labelSmall,
                    color = ODL.Rose,
                )
            }
        }
    }
}

@Composable
private fun BrowseModelCard(model: BrowseModel, viewModel: OriginViewModel) {
    val open = viewModel.browseOpenRepo == model.repo
    val files = viewModel.browseFiles[model.repo]
    val busy = viewModel.browseBusyRepo == model.repo
    val recommended = viewModel.recommendedBrowseFile(model.repo)

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        contentPadding = 16.dp,
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconTile(
                    icon = OriginIcons.Globe,
                    tint = ODL.Sky,
                    size = 32.dp,
                    iconSize = 14.dp,
                )
                Spacer(Modifier.width(9.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = model.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = ODL.Text,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = buildString {
                            append(model.owner)
                            if (model.downloads > 0) append(" · ${compactCount(model.downloads)} downloads")
                            if (model.updated.isNotBlank()) append(" · ${model.updated}")
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = ODL.TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Pressable(onClick = { viewModel.toggleBrowseRepo(model.repo) }) {
                    Tag(
                        text = if (open) "Hide" else "Files",
                        color = if (open) ODL.Mint else ODL.Sky,
                    )
                }
            }
            if (open) {
                Spacer(Modifier.height(9.dp))
                when {
                    busy -> Text(
                        text = "Reading the file list…",
                        style = MaterialTheme.typography.labelSmall,
                        color = ODL.TextMuted,
                    )
                    files == null -> Text(
                        text = "Preparing files…",
                        style = MaterialTheme.typography.labelSmall,
                        color = ODL.TextMuted,
                    )
                    files.isEmpty() -> Text(
                        text = "This repository publishes no portable .litertlm, .task or .gguf file.",
                        style = MaterialTheme.typography.labelSmall,
                        color = ODL.TextMuted,
                    )
                    else -> files.forEach { file ->
                        BrowseFileRow(file, recommended?.id == file.id, viewModel)
                        Spacer(Modifier.height(7.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun BrowseFileRow(file: BrowseFile, recommended: Boolean, viewModel: OriginViewModel) {
    val install = viewModel.localInstalls.firstOrNull { it.modelId == file.id }
    val active = install != null && viewModel.activeLocalId == file.id
    val download = viewModel.modelDownloads[file.id]
    val downloading = download != null &&
        (download.phase == LocalModelDownload.Phase.DOWNLOADING ||
            download.phase == LocalModelDownload.Phase.VERIFYING)
    val unsupported = file.format == BrowseFormat.GGUF && !QvacRuntime.isSupported()

    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(
                text = "${file.quantisation} · ${file.sizeLabel}",
                style = MaterialTheme.typography.labelSmall,
                color = ODL.Text,
            )
            Text(
                text = "${file.format.label} · ${file.path}",
                style = MaterialTheme.typography.labelSmall,
                color = ODL.TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (recommended) {
                Text(
                    text = "Best fit for this phone",
                    style = MaterialTheme.typography.labelSmall,
                    color = ODL.Mint,
                )
            }
            if (unsupported) {
                Text(
                    text = "Needs Android 9+ on 64-bit ARM for the QVAC runtime",
                    style = MaterialTheme.typography.labelSmall,
                    color = ODL.TextMuted,
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        when {
            active -> StatusPill("Active", color = ODL.Mint)
            install != null -> Pressable(onClick = { viewModel.selectLocalModel(file.id) }) {
                Tag("Use", color = ODL.Mint)
            }
            downloading -> Text(
                text = "${((download?.fraction ?: 0f) * 100).toInt()}%",
                style = MaterialTheme.typography.labelSmall,
                color = ODL.Mint,
            )
            unsupported -> Text(
                text = "Unavailable",
                style = MaterialTheme.typography.labelSmall,
                color = ODL.TextMuted,
            )
            else -> Pressable(onClick = { viewModel.installBrowseFile(file) }) {
                Tag("Get", color = ODL.Sky)
            }
        }
    }
}

private fun compactCount(value: Long): String = when {
    value >= 1_000_000 -> String.format(java.util.Locale.US, "%.1fM", value / 1_000_000.0)
    value >= 1_000 -> String.format(java.util.Locale.US, "%.1fk", value / 1_000.0)
    else -> value.toString()
}

@Composable
private fun AddCustomModelCard(viewModel: OriginViewModel) {
    var name by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var sha by remember { mutableStateOf("") }
    var size by remember { mutableStateOf("") }

    GlassCard(contentPadding = 18.dp) {
        Column {
            Text(
                text = "ADD A MODEL SOURCE",
                style = MaterialTheme.typography.labelSmall,
                color = ODL.TextMuted,
            )
            Spacer(Modifier.height(5.dp))
            Text(
                text = "Any public direct link to a MediaPipe .task or .litertlm file works. " +
                    "A SHA-256 from the publisher is the strongest guarantee that the bytes are the model you meant.",
                style = MaterialTheme.typography.bodySmall,
                color = ODL.TextMuted,
            )
            Spacer(Modifier.height(10.dp))
            OriginField(
                value = name,
                onValueChange = { name = it },
                label = "Name",
                placeholder = "Qwen 0.5B · my mirror",
                leadingIcon = OriginIcons.Cpu,
            )
            Spacer(Modifier.height(9.dp))
            OriginField(
                value = url,
                onValueChange = { url = it },
                label = "Direct download URL",
                placeholder = "https://…/model.task",
                leadingIcon = OriginIcons.Link2,
            )
            Spacer(Modifier.height(9.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                OriginField(
                    value = sha,
                    onValueChange = { sha = it },
                    label = "SHA-256 · optional",
                    placeholder = "hex digest",
                    leadingIcon = OriginIcons.ShieldCheck,
                    modifier = Modifier.weight(1f),
                )
                OriginField(
                    value = size,
                    onValueChange = { size = it },
                    label = "Size MB",
                    placeholder = "550",
                    leadingIcon = OriginIcons.Database,
                    modifier = Modifier.width(112.dp),
                )
            }
            Spacer(Modifier.height(11.dp))
            GhostAction(
                text = "Add source",
                onClick = {
                    viewModel.addCustomLocalModel(name, url, sha, size)
                    name = ""
                    url = ""
                    sha = ""
                    size = ""
                },
                icon = OriginIcons.Plus,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
