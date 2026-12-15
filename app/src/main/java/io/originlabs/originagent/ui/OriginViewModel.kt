package io.originlabs.originagent.ui

import android.app.Application
import android.net.Uri
import android.os.Build
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.originlabs.originagent.core.A2AEnvelope
import io.originlabs.originagent.core.AccessMode
import io.originlabs.originagent.core.AgentCard
import io.originlabs.originagent.core.AppwriteConfig
import io.originlabs.originagent.core.Automation
import io.originlabs.originagent.core.AutomationScheduler
import io.originlabs.originagent.core.AutonomyRepository
import io.originlabs.originagent.core.BriefComposer
import io.originlabs.originagent.core.BrowseFile
import io.originlabs.originagent.core.BrowseFormat
import io.originlabs.originagent.core.BrowseModel
import io.originlabs.originagent.core.Cadence
import io.originlabs.originagent.core.ChatMessage
import io.originlabs.originagent.core.Conformance
import io.originlabs.originagent.core.ConnectRepository
import io.originlabs.originagent.core.ContinuityPackage
import io.originlabs.originagent.core.DeviceIdentity
import io.originlabs.originagent.core.DirectoryEntry
import io.originlabs.originagent.core.DirectoryRepository
import io.originlabs.originagent.core.DiscoveredModel
import io.originlabs.originagent.core.DocumentImport
import io.originlabs.originagent.core.DocumentReader
import io.originlabs.originagent.core.DocumentText
import io.originlabs.originagent.core.EcosystemRepository
import io.originlabs.originagent.core.EndpointProbe
import io.originlabs.originagent.core.Folder
import io.originlabs.originagent.core.HostedAgent
import io.originlabs.originagent.core.HuggingFaceClient
import io.originlabs.originagent.core.Identity
import io.originlabs.originagent.core.IdentityRepository
import io.originlabs.originagent.core.IntelligenceRoute
import io.originlabs.originagent.core.IntelligenceRouter
import io.originlabs.originagent.core.LibraryItem
import io.originlabs.originagent.core.LibraryKind
import io.originlabs.originagent.core.LinkedDevice
import io.originlabs.originagent.core.LocalGeneration
import io.originlabs.originagent.core.LocalLlm
import io.originlabs.originagent.core.LocalModelCatalogue
import io.originlabs.originagent.core.LocalModelDownload
import io.originlabs.originagent.core.LocalModelDownloader
import io.originlabs.originagent.core.LocalModelInstall
import io.originlabs.originagent.core.LocalModelRuntime
import io.originlabs.originagent.core.LocalModelSpec
import io.originlabs.originagent.core.LocalModelStore
import io.originlabs.originagent.core.LocalPrompt
import io.originlabs.originagent.core.LocalRequest
import io.originlabs.originagent.core.McpServer
import io.originlabs.originagent.core.Memory
import io.originlabs.originagent.core.MemoryRanker
import io.originlabs.originagent.core.MessageRole
import io.originlabs.originagent.core.ModelEndpoints
import io.originlabs.originagent.core.ModelBrowser
import io.originlabs.originagent.core.ModelFiles
import io.originlabs.originagent.core.ModelHubRepository
import io.originlabs.originagent.core.ModelRuntime
import io.originlabs.originagent.core.ModelSource
import io.originlabs.originagent.core.OriginEngine
import io.originlabs.originagent.core.OriginNetworkRepository
import io.originlabs.originagent.core.OriginSkill
import io.originlabs.originagent.core.OriginSnapshot
import io.originlabs.originagent.core.OriginStore
import io.originlabs.originagent.core.PairingCipher
import io.originlabs.originagent.core.PairingSessionInfo
import io.originlabs.originagent.core.PairingToken
import io.originlabs.originagent.core.PairingTokens
import io.originlabs.originagent.core.PersonalProfile
import io.originlabs.originagent.core.PersonalisationRepository
import io.originlabs.originagent.core.Plan
import io.originlabs.originagent.core.PlanStatus
import io.originlabs.originagent.core.PlanStep
import io.originlabs.originagent.core.Planner
import io.originlabs.originagent.core.QvacClient
import io.originlabs.originagent.core.QvacConfig
import io.originlabs.originagent.core.QvacHealth
import io.originlabs.originagent.core.QvacRuntime
import io.originlabs.originagent.core.ResponseLength
import io.originlabs.originagent.core.ResponseTone
import io.originlabs.originagent.core.SkillPermission
import io.originlabs.originagent.core.SkillRegistry
import io.originlabs.originagent.core.Space
import io.originlabs.originagent.core.StepKind
import io.originlabs.originagent.core.StepStatus
import io.originlabs.originagent.core.SubagentCatalog
import io.originlabs.originagent.core.WorkspaceRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Single state holder for the Origin surface. It owns the local-first store,
 * the optional membership identity, the interaction shell and the Ring 3
 * ecosystem layer. No UI code talks to Appwrite or the filesystem directly.
 */
class OriginViewModel(application: Application) : AndroidViewModel(application) {

    private val app: Application = application

    private val store = OriginStore(application)
    private val identityRepository = IdentityRepository(application)
    private val ecosystem = EcosystemRepository(application)
    private val workspace = WorkspaceRepository(application)
    private val modelHub = ModelHubRepository(application)
    private val autonomy = AutonomyRepository(application)
    private val connect = ConnectRepository(application)
    private val directory = DirectoryRepository(application)
    private val localModels = LocalModelStore(application)
    private val localDownloader = LocalModelDownloader(application, localModels)
    private val localLlm = LocalLlm(application)
    private val personalisation = PersonalisationRepository(application)
    private val network = OriginNetworkRepository(application)

    var messages by mutableStateOf(store.loadMessages())
        private set
    var memories by mutableStateOf(store.loadMemories())
        private set
    var spaces by mutableStateOf(store.loadSpaces())
        private set
    var folders by mutableStateOf(emptyList<Folder>())
        private set
    var items by mutableStateOf(emptyList<LibraryItem>())
        private set
    var identity by mutableStateOf(Identity())
        private set
    var busy by mutableStateOf(false)
        private set
    var thinking by mutableStateOf(false)
        private set
    var importing by mutableStateOf(false)
        private set
    var notice by mutableStateOf<String?>(null)
        private set

    // -- Ring 1: real model discovery and routing ---------------------------

    var modelConfig by mutableStateOf(modelHub.config())
        private set
    var activeModelId by mutableStateOf(modelHub.activeModelId())
        private set
    var modelHealth by mutableStateOf<QvacHealth?>(null)
        private set
    var modelRoute by mutableStateOf(
        IntelligenceRouter.route(modelHub.activeModelId(), null, modelHub.config().enabled),
    )
        private set
    var probingModels by mutableStateOf(false)
        private set
    var endpointModels by mutableStateOf(emptyList<DiscoveredModel>())
        private set
    var publicModels by mutableStateOf(emptyList<DiscoveredModel>())
        private set
    var searchingModels by mutableStateOf(false)
        private set
    var modelDiscoveryError by mutableStateOf<String?>(null)
        private set
    var modelDiscoveryQuery by mutableStateOf("llama")
        private set

    // -- Ring 1: discovery of public runnable models -------------------------

    var browseResults by mutableStateOf<List<BrowseModel>>(emptyList())
        private set
    var browseQuery by mutableStateOf("")
        private set
    var browseLoading by mutableStateOf(false)
        private set
    var browseError by mutableStateOf<String?>(null)
        private set
    var browseFiles by mutableStateOf<Map<String, List<BrowseFile>>>(emptyMap())
        private set
    var browseOpenRepo by mutableStateOf<String?>(null)
        private set
    var browseBusyRepo by mutableStateOf<String?>(null)
        private set
    var browseLoaded by mutableStateOf(false)
        private set
    var localFreeBytes by mutableStateOf(ModelFiles.freeBytes(app))
        private set
    val deviceRamGb: Int = LocalLlm.deviceRamGb(app)

    // -- Ring 1: real on-device model weights --------------------------------

    var localInstalls by mutableStateOf(localModels.installed())
        private set
    var customLocalSpecs by mutableStateOf(localModels.customSpecs())
        private set
    var activeLocalId by mutableStateOf(localModels.activeId())
        private set
    var modelDownloads by mutableStateOf<Map<String, LocalModelDownload>>(emptyMap())
        private set
    var localGenerating by mutableStateOf(false)
        private set
    var lastLocalGeneration by mutableStateOf<LocalGeneration?>(null)
        private set

    // -- Personalisation -----------------------------------------------------

    var profile by mutableStateOf(personalisation.profile())
        private set

    // -- Ring 3: hosted directory and live pairing ---------------------------

    var hostedAgents by mutableStateOf<List<HostedAgent>>(emptyList())
        private set
    var hostedBusy by mutableStateOf(false)
        private set
    var hostedError by mutableStateOf<String?>(null)
        private set
    var livePairing by mutableStateOf<LivePairing?>(null)
        private set
    private var pairingPollJob: Job? = null

    // -- Ring 2/3: visible autonomy, skills, endpoints and directory --------

    var plans by mutableStateOf(autonomy.plans())
        private set
    var automations by mutableStateOf(autonomy.automations())
        private set
    var disabledSkills by mutableStateOf(autonomy.disabledSkills())
        private set
    var servers by mutableStateOf(connect.servers())
        private set
    var directoryEntries by mutableStateOf(directory.entries())
        private set
    var probingServerId by mutableStateOf<String?>(null)
        private set
    var runningSkillId by mutableStateOf<String?>(null)
        private set
    var skillResult by mutableStateOf<Pair<String, String>?>(null)
        private set
    var planRunningId by mutableStateOf<String?>(null)
        private set

    var device by mutableStateOf(ecosystem.device(AppwriteConfig.APP_VERSION))
        private set
    var pairingToken by mutableStateOf(ecosystem.token())
        private set
    var linkedDevices by mutableStateOf(ecosystem.linkedDevices())
        private set
    var handoffCount by mutableStateOf(ecosystem.totalHandoffs())
        private set

    init {
        seedIfEmpty()
        seedWorkspace()
        refreshIdentity()
        directoryEntries = directory.syncSelf(agentCard())
        if (activeLocalId.isNotBlank()) refreshRoute()
        AutomationScheduler.syncAll(app)
        if (modelConfig.enabled) refreshModels(announce = false)
    }

    private fun seedWorkspace() {
        val (seededFolders, seededItems) = workspace.seedIfEmpty()
        folders = seededFolders
        items = sortItems(seededItems)
    }

    private fun seedIfEmpty() {
        if (messages.isEmpty()) {
            messages = listOf(
                ChatMessage(
                    id = OriginStore.newId(),
                    role = MessageRole.ORIGIN,
                    text = OriginEngine.welcome(),
                    at = System.currentTimeMillis(),
                ),
            )
            store.saveMessages(messages)
        }
        if (spaces.isEmpty()) {
            val now = System.currentTimeMillis()
            spaces = listOf(
                Space(OriginStore.newId(), "Personal", "Everyday life, notes and personal context.", now),
                Space(OriginStore.newId(), "Learning", "Study, research and things I want to understand.", now),
            )
            store.saveSpaces(spaces)
        }
    }

    private fun refreshIdentity() {
        viewModelScope.launch {
            identityRepository.current()?.let { identity = it }
        }
    }

    fun send(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty() || thinking) return
        val now = System.currentTimeMillis()
        messages = messages + ChatMessage(OriginStore.newId(), MessageRole.USER, trimmed, now)

        val rememberText = rememberPayload(trimmed)
        if (rememberText != null) {
            memories = memories + Memory(
                id = OriginStore.newId(),
                text = rememberText,
                at = now,
            )
            store.saveMemories(memories)
        }
        store.saveMessages(messages)

        thinking = true
        viewModelScope.launch {
            val (replyText, source) = if (rememberText != null) {
                delay(350)
                "Kept \u201C$rememberText\u201D. It is stored in Memory on this device, and you can find it in the Library." to
                    "Origin local"
            } else {
                answerWithBestIntelligence(trimmed)
            }
            val reply = ChatMessage(
                id = OriginStore.newId(),
                role = MessageRole.ORIGIN,
                text = replyText,
                at = System.currentTimeMillis(),
                source = source,
            )
            messages = messages + reply
            store.saveMessages(messages)
            thinking = false
        }
    }

    /**
     * Answer with the strongest intelligence that is genuinely available:
     * an installed on-device model first, then the endpoint the person
     * configured, then the deterministic floor with an honest reason.
     */
    private suspend fun answerWithBestIntelligence(prompt: String): Pair<String, String> {
        val install = activeLocalInstall()
        if (install != null) {
            val spec = localSpec(install.modelId)
            val context = MemoryRanker.contextBlock(memories, spaces, prompt, limit = 5)
            // The current request is already appended to messages; do not send
            // it twice as both history and the new turn.
            val recent = messages.dropLast(1).takeLast(6)
                .map { it.role.name.lowercase() to it.text }
            localGenerating = true
            val generation = try {
                localLlm.generate(
                    modelPath = install.path,
                    modelName = spec?.name ?: "On-device model",
                    request = LocalRequest(
                        system = profile.systemBlock(),
                        context = context,
                        recent = recent,
                        request = prompt,
                    ),
                    contextTokens = spec?.contextTokens ?: 1280,
                )
            } finally {
                localGenerating = false
            }
            lastLocalGeneration = generation
            localModels.touch(install.modelId)
            if (generation.ok) {
                modelRoute = IntelligenceRoute(
                    label = "On-device model",
                    detail = "${spec?.name ?: "Local model"} answered on this device in " +
                        "${generation.elapsedMs}ms. The prompt and memory never left the phone.",
                    runtime = ModelRuntime.LITERT,
                )
                return generation.text to "On-device · ${spec?.name ?: "LiteRT"}"
            }
            notice = "The on-device model could not answer, so Origin fell back. ${generation.detail}"
        }

        val wantsEndpoint = modelConfig.enabled && activeModelId != "origin-local"
        if (!wantsEndpoint) {
            delay(500)
            modelRoute = IntelligenceRouter.route(
                activeModelId,
                modelHealth,
                qvacEnabled = modelConfig.enabled,
                endpoint = modelConfig.endpoint,
            )
            return OriginEngine.respond(prompt, memories, spaces) to "Origin local"
        }

        val local = ModelEndpoints.isLocal(modelConfig.endpoint)
        val context = if (local) {
            MemoryRanker.contextBlock(memories, spaces, prompt, limit = 5)
        } else {
            "No local memory was sent to this remote endpoint."
        }
        val system = buildString {
            append("You are Origin Agent, a personal assistant. ")
            append("Answer the person directly and concisely. ")
            append("Use the local context only when it is relevant; never claim to have taken an action you did not take. ")
            append("If the context is empty, say what you do not know instead of inventing it.\n")
            val personal = profile.systemBlock()
            if (personal.isNotBlank()) {
                appendLine()
                appendLine(personal)
            }
            appendLine()
            appendLine("Local context:")
            append(context)
        }

        val started = System.currentTimeMillis()
        val reply = QvacClient(modelConfig.copy(model = activeModelId)).complete(prompt, system)
        val elapsed = System.currentTimeMillis() - started
        return if (reply.ok) {
            modelHealth = QvacHealth(
                reachable = true,
                detail = "Answered in ${elapsed}ms · ${modelConfig.endpoint}",
                latencyMs = elapsed,
                models = endpointModels.map { it.id },
            )
            modelRoute = IntelligenceRouter.route(
                activeModelId,
                modelHealth,
                qvacEnabled = true,
                endpoint = modelConfig.endpoint,
            )
            reply.content to reply.detail.ifBlank { "Model · $activeModelId" }
        } else {
            modelHealth = QvacHealth(
                reachable = false,
                detail = reply.detail.ifBlank { "The endpoint did not answer." },
                latencyMs = elapsed,
            )
            modelRoute = IntelligenceRouter.route(
                activeModelId,
                modelHealth,
                qvacEnabled = true,
                endpoint = modelConfig.endpoint,
            )
            notice = "The model endpoint did not answer, so Origin local replied. " +
                reply.detail.ifBlank { "Check the endpoint and model id." }
            OriginEngine.respond(prompt, memories, spaces) to "Origin local · fallback"
        }
    }

    private fun activeLocalInstall(): LocalModelInstall? =
        activeLocalId.takeIf { it.isNotBlank() }?.let { localModels.install(it) }

    private fun localSpec(id: String): LocalModelSpec? =
        LocalModelCatalogue.find(id, customLocalSpecs)

    private fun refreshRoute() {
        val install = activeLocalInstall()
        modelRoute = if (install != null) {
            IntelligenceRoute(
                label = "On-device model",
                detail = "${localSpec(install.modelId)?.name ?: "Local model"} is installed and verified. " +
                    "Prompts and ranked memory stay on this phone.",
                runtime = ModelRuntime.LITERT,
            )
        } else {
            IntelligenceRouter.route(
                activeModelId,
                modelHealth,
                qvacEnabled = modelConfig.enabled,
                endpoint = modelConfig.endpoint,
            )
        }
    }

    private fun rememberPayload(text: String): String? {
        val match = Regex("^remember[:\\s]+(.+)$", RegexOption.IGNORE_CASE).find(text) ?: return null
        return match.groupValues[1].trim().takeIf { it.isNotEmpty() }
    }

    fun addMemory(text: String, spaceId: String? = null) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        memories = memories + Memory(
            id = OriginStore.newId(),
            text = trimmed,
            at = System.currentTimeMillis(),
            spaceId = spaceId,
        )
        store.saveMemories(memories)
    }

    fun rememberMessage(message: ChatMessage) {
        addMemory(message.text)
        note("Saved to the Library.")
    }

    /** Edit a chat turn in place. Later turns remain until the person resends. */
    fun editMessage(id: String, text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        val index = messages.indexOfFirst { it.id == id }
        if (index < 0) return
        messages = messages.toMutableList().also { it[index] = it[index].copy(text = trimmed) }
        store.saveMessages(messages)
        note("Message updated. Resend it for a fresh answer.")
    }

    fun deleteMessage(id: String) {
        if (messages.none { it.id == id }) return
        messages = messages.filterNot { it.id == id }
        store.saveMessages(messages)
        note("Message deleted.")
    }

    /**
     * Resend a user turn, or regenerate an Origin reply by resending the user
     * turn immediately before it. Later turns are removed so the conversation
     * stays honest about which answer belongs to which prompt.
     */
    fun resendMessage(id: String) {
        if (thinking) return
        val index = messages.indexOfFirst { it.id == id }
        if (index < 0) return
        val userIndex = when (messages[index].role) {
            MessageRole.USER -> index
            MessageRole.ORIGIN -> messages.take(index).indexOfLast {
                it.role == MessageRole.USER
            }
        }
        if (userIndex < 0) {
            note("There is no earlier prompt to resend.")
            return
        }
        val prompt = messages[userIndex].text
        messages = messages.take(userIndex)
        store.saveMessages(messages)
        send(prompt)
    }

    fun deleteMemory(id: String) {
        memories = memories.filterNot { it.id == id }
        store.saveMemories(memories)
    }

    // -- Ring 1: live model discovery and selection -------------------------

    /**
     * Probe `/v1/models` on the configured endpoint. When a person has just
     * connected an endpoint, the first advertised model is selected so chat
     * works immediately instead of leaving them on a dead selection.
     */
    fun refreshModels(announce: Boolean = false, autoSelect: Boolean = false) {
        if (probingModels) return
        probingModels = true
        viewModelScope.launch {
            val config = modelConfig
            val health = QvacClient(config).health()
            modelHealth = health
            endpointModels = health.models.map { id ->
                DiscoveredModel(
                    id = id,
                    source = ModelSource.ENDPOINT,
                    author = config.endpoint.substringAfter("://").substringBefore('/'),
                )
            }
            if (autoSelect && health.reachable && endpointModels.isNotEmpty() &&
                activeModelId == "origin-local"
            ) {
                val first = endpointModels.first().id
                val next = config.copy(enabled = true, model = first)
                modelHub.saveConfig(next)
                modelConfig = next
                activeModelId = first
                modelHub.saveActiveModel(first)
            }
            modelRoute = IntelligenceRouter.route(
                activeModelId,
                health,
                qvacEnabled = modelConfig.enabled,
                endpoint = modelConfig.endpoint,
            )
            refreshRoute()
            if (announce) {
                notice = if (health.reachable) {
                    "${health.detail}. ${endpointModels.size} model" +
                        "${if (endpointModels.size == 1) "" else "s"} ready."
                } else {
                    "No endpoint answered at ${modelConfig.endpoint}. ${health.detail}"
                }
            }
            probingModels = false
        }
    }

    fun saveModelEndpoint(rawEndpoint: String, apiKey: String) {
        val endpoint = ModelEndpoints.normalize(rawEndpoint)
        if (endpoint == null) {
            notice = "Enter a valid model endpoint, for example http://127.0.0.1:8080/v1."
            return
        }
        val next = modelConfig.copy(
            enabled = true,
            endpoint = endpoint,
            apiKey = apiKey.trim(),
        )
        modelHub.saveConfig(next)
        modelConfig = next
        modelHealth = null
        modelRoute = IntelligenceRouter.route(
            activeModelId,
            null,
            qvacEnabled = true,
            endpoint = endpoint,
        )
        notice = "Endpoint saved. Probing for models…"
        refreshModels(announce = true, autoSelect = true)
    }

    fun selectEndpointModel(id: String) {
        if (id.isBlank()) return
        val next = modelConfig.copy(enabled = true, model = id)
        modelHub.saveConfig(next)
        modelConfig = next
        activeModelId = id
        modelHub.saveActiveModel(id)
        activeLocalId = ""
        localModels.saveActiveId("")
        modelRoute = IntelligenceRouter.route(
            id,
            modelHealth,
            qvacEnabled = true,
            endpoint = next.endpoint,
        )
        notice = "Using $id. Ask the Agent a question to test it."
    }

    fun useOriginLocal() {
        activeModelId = "origin-local"
        modelHub.saveActiveModel(activeModelId)
        activeLocalId = ""
        localModels.saveActiveId("")
        modelRoute = IntelligenceRouter.route(
            activeModelId,
            modelHealth,
            qvacEnabled = modelConfig.enabled,
            endpoint = modelConfig.endpoint,
        )
        notice = "Origin local is answering on-device."
    }

    fun disconnectModelEndpoint() {
        val next = modelConfig.copy(enabled = false)
        modelHub.saveConfig(next)
        modelConfig = next
        modelHealth = null
        endpointModels = emptyList()
        activeModelId = "origin-local"
        modelHub.saveActiveModel(activeModelId)
        activeLocalId = ""
        localModels.saveActiveId("")
        modelRoute = IntelligenceRouter.route(activeModelId, null, qvacEnabled = false)
        notice = "Model endpoint disconnected. Origin local still works offline."
    }

    fun updateModelDiscoveryQuery(query: String) {
        modelDiscoveryQuery = query.take(64)
    }

    /** Search the public GGUF catalogue. Only the query leaves the device. */
    fun discoverModels(query: String = modelDiscoveryQuery) {
        if (searchingModels) return
        modelDiscoveryQuery = query.take(64)
        searchingModels = true
        modelDiscoveryError = null
        viewModelScope.launch {
            HuggingFaceClient().search(query)
                .onSuccess { models ->
                    publicModels = models
                    if (models.isEmpty()) {
                        modelDiscoveryError = "No GGUF models matched “$query”. Try a broader term."
                    }
                }
                .onFailure { error ->
                    publicModels = emptyList()
                    modelDiscoveryError = error.message ?: "Discovery could not reach Hugging Face."
                }
            searchingModels = false
        }
    }

    // -- Ring 1: real model weights ------------------------------------------

    private val localDownloadJobs = mutableMapOf<String, Job>()

    /** Load the public catalogue once, when the Models tab is first opened. */
    fun ensureBrowseLoaded() {
        if (browseLoaded || browseLoading) return
        searchLocalModels("")
    }

    fun searchLocalModels(query: String) {
        browseQuery = query
        browseLoading = true
        browseError = null
        browseOpenRepo = null
        viewModelScope.launch {
            runCatching { ModelBrowser.search(query) }
                .onSuccess { models ->
                    browseResults = models.filterNot { it.gated }
                    browseLoaded = true
                    if (browseResults.isEmpty()) {
                        browseError = if (query.isBlank()) {
                            "The public catalogue returned nothing. Check the connection and try again."
                        } else {
                            "No public models matched “$query”. Try a broader term."
                        }
                    }
                }
                .onFailure { error ->
                    browseResults = emptyList()
                    browseError = error.message ?: "The model catalogue could not be reached."
                }
            browseLoading = false
        }
    }

    /** Expand a repository and fetch its real file list, once. */
    fun toggleBrowseRepo(repo: String) {
        if (browseOpenRepo == repo) {
            browseOpenRepo = null
            return
        }
        browseOpenRepo = repo
        if (browseFiles[repo] != null) return
        val model = browseResults.firstOrNull { it.repo == repo } ?: return
        browseBusyRepo = repo
        viewModelScope.launch {
            runCatching { ModelBrowser.files(model) }
                .onSuccess { files ->
                    browseFiles = browseFiles + (repo to files)
                    if (files.isEmpty()) {
                        notice = "That repository publishes no portable .litertlm, .task or .gguf file."
                    }
                }
                .onFailure { error ->
                    browseError = error.message ?: "The file list could not be loaded."
                }
            browseBusyRepo = null
        }
    }

    fun recommendedBrowseFile(repo: String): BrowseFile? = ModelBrowser.recommend(
        files = browseFiles[repo].orEmpty(),
        freeBytes = localFreeBytes,
        ramGb = LocalLlm.deviceRamGb(app),
    )

    /**
     * Install one file discovered in the public catalogue. The SHA-256 comes
     * from Hugging Face's own metadata, so the download is verified exactly like
     * a curated model.
     */
    fun installBrowseFile(file: BrowseFile) {
        if (file.sha256.isBlank()) {
            notice = "That file has no published SHA-256, so Origin will not install it unverified."
            return
        }
        if (file.format == BrowseFormat.GGUF) {
            QvacRuntime.unsupportedReason()?.let { reason ->
                notice = reason
                return
            }
        }
        val spec = file.toSpec()
        if (customLocalSpecs.none { it.id == spec.id }) {
            customLocalSpecs = localModels.saveCustom(spec)
        }
        installLocalModel(spec.id)
    }

    fun installLocalModel(id: String) {
        val spec = localSpec(id)
        if (spec == null) {
            notice = "That model is not in the catalogue."
            return
        }
        if (localDownloadJobs[id]?.isActive == true) return
        if (localModels.install(id) != null) {
            selectLocalModel(id)
            return
        }
        localFreeBytes = ModelFiles.freeBytes(app)
        modelDownloads = modelDownloads + (id to LocalModelDownload(id))
        localDownloadJobs[id] = viewModelScope.launch {
            val result = localDownloader.download(spec) { progress ->
                modelDownloads = modelDownloads + (id to progress)
            }
            result.onSuccess { install ->
                localInstalls = localModels.installed()
                selectLocalModel(install.modelId)
                notice = "${spec.name} downloaded, verified and ready on this device."
            }.onFailure { error ->
                notice = error.message ?: "The model download did not finish."
            }
            if (result.isSuccess) {
                modelDownloads = modelDownloads - id
            }
            localFreeBytes = ModelFiles.freeBytes(app)
            localDownloadJobs.remove(id)
        }
    }

    fun cancelLocalDownload(id: String) {
        localDownloadJobs.remove(id)?.cancel()
        modelDownloads = modelDownloads - id
        notice = "Download stopped. The partial file is kept so you can resume."
    }

    fun selectLocalModel(id: String) {
        if (localModels.install(id) == null) {
            notice = "Download that model before using it."
            return
        }
        activeLocalId = id
        localModels.saveActiveId(id)
        refreshRoute()
        notice = "${localSpec(id)?.name ?: "The model"} is answering on this device."
    }

    fun deleteLocalModel(id: String) {
        if (activeLocalId == id) {
            activeLocalId = ""
            localModels.saveActiveId("")
        }
        localInstalls = localModels.removeInstall(id)
        localFreeBytes = ModelFiles.freeBytes(app)
        refreshRoute()
        notice = "Model removed from this device. Downloads are never run in the background."
    }

    fun verifyLocalModel(id: String) {
        val spec = localSpec(id) ?: return
        viewModelScope.launch {
            localDownloader.verify(spec)
                .onSuccess {
                    localInstalls = localModels.installed()
                    notice = "${spec.name} matches its published SHA-256."
                }
                .onFailure { error ->
                    localInstalls = localModels.installed()
                    notice = error.message ?: "Verification failed."
                }
        }
    }

    /**
     * Add a model from any public URL. The file must be a MediaPipe `.task`, a
     * LiteRT-LM `.litertlm` or a GGUF file that this device can run; a checksum
     * is strongly recommended because it is the only way Origin can prove the
     * bytes are the model you meant.
     */
    fun addCustomLocalModel(name: String, url: String, sha256: String, sizeMb: String) {
        val cleanUrl = url.trim()
        if (!cleanUrl.startsWith("https://") && !cleanUrl.startsWith("http://")) {
            notice = "Enter a direct http(s) link to a .task, .litertlm or .gguf file."
            return
        }
        val fileName = cleanUrl.substringBefore('?').substringAfterLast('/')
        val extension = fileName.substringAfterLast('.', "").lowercase()
        if (extension !in setOf("task", "litertlm", "gguf")) {
            notice = "Origin can load MediaPipe .task, LiteRT-LM .litertlm or GGUF .gguf files."
            return
        }
        if (extension == "gguf") {
            QvacRuntime.unsupportedReason()?.let { reason ->
                notice = reason
                return
            }
        }
        val size = sizeMb.trim().toDoubleOrNull()?.let { (it * 1_000_000).toLong() } ?: 0L
        val spec = LocalModelSpec(
            id = "custom-${OriginStore.newId()}",
            name = name.trim().ifBlank { fileName },
            family = "Custom",
            parameters = "—",
            quantisation = "As published",
            contextTokens = if (extension == "gguf") 2048 else 1280,
            sizeBytes = size,
            sha256 = sha256.trim(),
            url = cleanUrl,
            fileName = fileName,
            license = "Check the source",
            description = "Added from $cleanUrl. Origin verifies the download before it is used.",
            runtime = if (extension == "gguf") LocalModelRuntime.QVAC else LocalModelRuntime.CUSTOM,
            minimumFreeBytes = if (size > 0L) size + size / 10 + 64L * 1024L * 1024L else 0L,
        )
        customLocalSpecs = localModels.saveCustom(spec)
        notice = "${spec.name} added. Download it to use it on this device."
    }

    fun removeCustomLocalModel(id: String) {
        if (!LocalModelCatalogue.isCurated(id)) {
            deleteLocalModel(id)
            customLocalSpecs = localModels.removeCustom(id)
        }
    }

    fun localModelFor(id: String): LocalModelSpec? = localSpec(id)

    // -- Personalisation -----------------------------------------------------

    fun savePersonalProfile(
        displayName: String,
        pronouns: String,
        tone: ResponseTone,
        length: ResponseLength,
        about: String,
        boundaries: String,
    ) {
        profile = personalisation.save(
            PersonalProfile(
                displayName = displayName.trim().take(60),
                pronouns = pronouns.trim().take(40),
                tone = tone,
                length = length,
                about = about.trim().take(2000),
                boundaries = boundaries.trim().take(1200),
            ),
        )
        notice = "Personalisation saved. It is kept on this device and added to every model prompt."
    }

    fun clearPersonalProfile() {
        profile = personalisation.clear()
        notice = "Personalisation cleared. Origin is back to its neutral instructions."
    }

    // -- Ring 2: automation execution ---------------------------------------

    fun refreshAutomations() {
        automations = autonomy.automations()
    }

    fun upsertAutomation(id: String?, name: String, prompt: String, cadence: Cadence) {
        if (name.isBlank()) {
            notice = "Give the automation a name."
            return
        }
        val existing = id?.let { key -> automations.firstOrNull { it.id == key } }
        val automation = existing?.copy(
            name = name.trim().take(80),
            prompt = prompt.trim().take(2000),
            cadence = cadence,
        ) ?: Automation.new(name, prompt, cadence)
        automations = automations.filterNot { it.id == automation.id } + automation
        autonomy.saveAutomations(automations)
        AutomationScheduler.sync(getApplication<Application>(), automations)
        notice = "${automation.name} saved. Background work is scheduled on this device."
    }

    fun toggleAutomation(id: String) {
        automations = automations.map {
            if (it.id == id) it.copy(enabled = !it.enabled) else it
        }
        autonomy.saveAutomations(automations)
        AutomationScheduler.sync(getApplication<Application>(), automations)
        val automation = automations.firstOrNull { it.id == id }
        maybeNotify(automation)
    }

    private fun maybeNotify(automation: Automation?) {
        if (automation == null) return
        notice = if (automation.enabled) {
            "${automation.name} enabled. ${automation.cadence.label} work is queued."
        } else {
            "${automation.name} paused. Scheduled work was cancelled."
        }
    }

    fun deleteAutomation(id: String) {
        automations = automations.filterNot { it.id == id }
        autonomy.saveAutomations(automations)
        AutomationScheduler.cancel(getApplication<Application>(), id)
        AutomationScheduler.sync(getApplication<Application>(), automations)
        notice = "Automation removed."
    }

    fun runAutomationNow(id: String) {
        if (automations.none { it.id == id }) return
        AutomationScheduler.runNow(getApplication<Application>(), id)
        notice = "Running in the background. The result will appear in the Library."
    }

    fun refreshWorkspaceFromDisk() {
        items = sortItems(workspace.items())
        folders = workspace.folders()
    }

    // -- Ring 3: hosted directory and live pairing ---------------------------

    fun refreshHostedDirectory() {
        if (hostedBusy) return
        hostedBusy = true
        hostedError = null
        viewModelScope.launch {
            network.list()
                .onSuccess { hostedAgents = it }
                .onFailure { error ->
                    hostedError = error.message ?: "The public directory could not be reached."
                }
            hostedBusy = false
        }
    }

    fun publishToHostedDirectory(name: String, description: String, contact: String) {
        if (hostedBusy) return
        hostedBusy = true
        hostedError = null
        val card = agentCard()
        viewModelScope.launch {
            network.publish(
                name = name.ifBlank { card.name },
                description = description,
                url = card.url,
                transport = card.preferredTransport,
                skills = card.skills.map { it.id },
                deviceId = device.id,
                appVersion = AppwriteConfig.APP_VERSION,
                platform = "Android ${Build.VERSION.RELEASE}",
                contact = contact,
            )
                .onSuccess { agent ->
                    hostedAgents = (listOf(agent) + hostedAgents.filterNot {
                        it.documentId == agent.documentId
                    })
                    notice = "Published to the public directory. It can be removed at any time."
                }
                .onFailure { error ->
                    hostedError = error.message ?: "Publishing failed."
                    notice = hostedError
                }
            hostedBusy = false
        }
    }

    fun removeHostedAgent(documentId: String) {
        viewModelScope.launch {
            network.remove(documentId)
                .onSuccess {
                    hostedAgents = hostedAgents.filterNot { it.documentId == documentId }
                    directoryEntries = directory.remove("hosted-$documentId")
                    notice = "Removed from the public directory."
                }
                .onFailure { notice = it.message ?: "Could not remove that directory entry." }
        }
    }

    fun adoptHostedAgent(agent: HostedAgent) {
        if (agent.deviceId == device.id) {
            notice = "That is this device's own directory entry."
            return
        }
        directoryEntries = directory.add(agent.toDirectoryEntry())
        notice = "${agent.name} saved to the local directory."
    }

    data class LivePairing(
        val role: String,
        val code: String,
        val sessionId: String,
        val peerName: String,
        val status: String,
        val expiresAt: Long,
    )

    fun startLivePairing() {
        if (livePairing != null) {
            notice = "A pairing is already open. Cancel it before starting another."
            return
        }
        val code = PairingCipher.newCode()
        viewModelScope.launch {
            network.createPairing(
                code = code,
                hostDeviceId = device.id,
                hostName = device.name,
                hostPlatform = "Android ${Build.VERSION.RELEASE}",
            )
                .onSuccess { session ->
                    livePairing = LivePairing(
                        role = "host",
                        code = code,
                        sessionId = session.documentId,
                        peerName = "Waiting for a device",
                        status = "Share the code. It expires in ten minutes.",
                        expiresAt = session.expiresAt,
                    )
                    pollPairingHost(session.documentId, code, session.expiresAt)
                }
                .onFailure { notice = it.message ?: "Could not open a live pairing session." }
        }
    }

    private fun pollPairingHost(sessionId: String, code: String, expiresAt: Long) {
        pairingPollJob?.cancel()
        pairingPollJob = viewModelScope.launch {
            while (isActive && System.currentTimeMillis() < expiresAt) {
                val current = livePairing ?: break
                if (current.sessionId != sessionId) break
                val replies = network.pollReplies(sessionId).getOrDefault(emptyList())
                val reply = replies.firstOrNull()
                if (reply != null) {
                    val payload = runCatching { PairingCipher.decrypt(reply.payload, code) }.getOrNull()
                    if (payload == null) {
                        livePairing = current.copy(
                            status = "A handoff arrived but the code did not decrypt it.",
                        )
                    } else if (importHandoff(payload)) {
                        network.closePairing(sessionId, replies.map { it.documentId })
                        livePairing = current.copy(
                            peerName = reply.fromName.ifBlank { "Another Origin device" },
                            status = "Linked. The handoff was applied on this device.",
                        )
                    } else {
                        livePairing = current.copy(
                            status = "A handoff arrived but could not be applied. See the notice above.",
                        )
                    }
                    break
                }
                delay(2500)
            }
            val current = livePairing
            if (current != null && current.sessionId == sessionId &&
                current.status.startsWith("Share the code")
            ) {
                livePairing = current.copy(status = "Expired. Start a new pairing code.")
            }
        }
    }

    /** Guest side: look up the code, encrypt the handoff, and relay it. */
    fun joinLivePairing(rawCode: String) {
        if (livePairing != null) {
            notice = "A pairing is already open."
            return
        }
        val code = PairingCipher.normalize(rawCode)
        if (!PairingCipher.isWellFormed(code)) {
            notice = "Enter the complete ten-character pairing code."
            return
        }
        viewModelScope.launch {
            network.findPairing(code)
                .onSuccess { session: PairingSessionInfo? ->
                    if (session == null) {
                        notice = "No live session matches that code. Check it and try again."
                        return@onSuccess
                    }
                    if (!session.isActive()) {
                        notice = "That pairing session has expired. Ask for a new code."
                        return@onSuccess
                    }
                    livePairing = LivePairing(
                        role = "guest",
                        code = code,
                        sessionId = session.documentId,
                        peerName = session.hostName,
                        status = "Encrypting and sending the handoff…",
                        expiresAt = session.expiresAt,
                    )
                    val payload = runCatching { PairingCipher.encrypt(handoffJson(), code) }
                    if (payload.isFailure) {
                        livePairing = livePairing?.copy(status = "Could not encrypt the handoff.")
                        return@onSuccess
                    }
                    network.sendReply(
                        sessionId = session.documentId,
                        fromDeviceId = device.id,
                        fromName = device.name,
                        payload = payload.getOrThrow(),
                    )
                        .onSuccess {
                            livePairing = livePairing?.copy(
                                status = "Handoff sent to ${session.hostName}. " +
                                    "The receiving device must apply it.",
                            )
                        }
                        .onFailure { error ->
                            livePairing = livePairing?.copy(
                                status = error.message ?: "The relay rejected the handoff.",
                            )
                        }
                }
                .onFailure { notice = it.message ?: "Could not reach the pairing relay." }
        }
    }

    fun cancelLivePairing() {
        val session = livePairing
        pairingPollJob?.cancel()
        pairingPollJob = null
        livePairing = null
        if (session != null && session.role == "host") {
            viewModelScope.launch { network.cancelPairing(session.sessionId) }
            notice = "Live pairing closed."
        } else if (session != null) {
            notice = "Pairing closed on this device."
        }
    }

    fun clearLivePairing() {
        pairingPollJob?.cancel()
        pairingPollJob = null
        livePairing = null
    }

    // -- Ring 2: plans, subagents and skills --------------------------------

    fun createPlan(goal: String, source: String = "Origin planner"): Plan? {
        val clean = goal.trim()
        if (clean.isEmpty()) {
            notice = "Describe a goal first, then Origin can plan it."
            return null
        }
        val plan = Planner.plan(clean, memories, spaces, folders).copy(source = source)
        plans = (listOf(plan) + plans).take(24)
        autonomy.savePlans(plans)
        note("Plan ready: ${plan.steps.size} visible steps.")
        return plan
    }

    fun planWithSubagent(subagentId: String, goal: String): Plan? {
        val agent = SubagentCatalog.all.firstOrNull { it.id == subagentId }
            ?: return createPlan(goal)
        return createPlan(goal, source = "${agent.name} · ${agent.role}")
    }

    fun runPlan(planId: String) {
        if (planRunningId != null) return
        val existing = plans.firstOrNull { it.id == planId } ?: return
        planRunningId = planId
        viewModelScope.launch {
            var plan = savePlan(existing.copy(status = PlanStatus.RUNNING))
            for (step in plan.steps) {
                if (planRunningId != planId) break
                if (step.status == StepStatus.DONE || step.status == StepStatus.SKIPPED) continue
                if (step.kind == StepKind.ACT) {
                    plan = savePlan(
                        plan.withStep(
                            step.id,
                            step.copy(
                                status = StepStatus.PENDING,
                                result = "Ready for you: ${step.detail}",
                            ),
                        ),
                    )
                    break
                }
                plan = savePlan(
                    plan.withStep(step.id, step.copy(status = StepStatus.RUNNING, result = null)),
                )
                delay(280)
                val result = executePlanStep(plan, step)
                plan = savePlan(
                    plan.withStep(step.id, step.copy(status = StepStatus.DONE, result = result)),
                )
            }
            val safeSteps = plan.steps.filter { it.kind != StepKind.ACT }
            val safeDone = safeSteps.all {
                it.status == StepStatus.DONE || it.status == StepStatus.SKIPPED
            }
            plan = savePlan(
                plan.copy(status = if (safeDone) PlanStatus.DONE else PlanStatus.RUNNING),
            )
            planRunningId = null
            note(
                if (plan.status == PlanStatus.DONE) {
                    "Plan finished locally. Nothing external was changed."
                } else {
                    "Plan paused at the action step. Confirm it when you are ready."
                },
            )
        }
    }

    fun markPlanStep(planId: String, stepId: String, done: Boolean) {
        val plan = plans.firstOrNull { it.id == planId } ?: return
        val next = plan.withStep(
            stepId,
            plan.steps.first { it.id == stepId }.copy(
                status = if (done) StepStatus.DONE else StepStatus.PENDING,
                result = if (done) {
                    plan.steps.first { it.id == stepId }.result ?: "Marked done by you."
                } else {
                    null
                },
            ),
        )
        savePlan(
            next.copy(
                status = if (next.steps.all {
                        it.status == StepStatus.DONE || it.status == StepStatus.SKIPPED
                    }
                ) {
                    PlanStatus.DONE
                } else {
                    PlanStatus.RUNNING
                },
            ),
        )
    }

    fun stopPlan(planId: String) {
        if (planRunningId == planId) planRunningId = null
        val plan = plans.firstOrNull { it.id == planId } ?: return
        savePlan(
            plan.copy(
                status = PlanStatus.STOPPED,
                steps = plan.steps.map {
                    if (it.status == StepStatus.RUNNING) {
                        it.copy(status = StepStatus.PENDING, result = "Stopped by you.")
                    } else {
                        it
                    }
                },
            ),
        )
        note("Plan stopped. Completed steps are kept.")
    }

    fun resetPlan(planId: String) {
        val plan = plans.firstOrNull { it.id == planId } ?: return
        savePlan(
            plan.copy(
                status = PlanStatus.DRAFT,
                steps = plan.steps.map {
                    it.copy(status = StepStatus.PENDING, result = null)
                },
            ),
        )
        note("Plan reset to draft.")
    }

    fun deletePlan(planId: String) {
        plans = plans.filterNot { it.id == planId }
        autonomy.savePlans(plans)
        note("Plan removed.")
    }

    private fun savePlan(plan: Plan): Plan {
        plans = (plans.filterNot { it.id == plan.id } + plan).sortedByDescending { it.at }
        autonomy.savePlans(plans)
        return plan
    }

    private fun executePlanStep(plan: Plan, step: PlanStep): String = when (step.kind) {
        StepKind.RECALL -> {
            val ranked = MemoryRanker.rank(memories, plan.goal, limit = 4)
            if (ranked.isEmpty()) {
                "No local memory matched. The plan starts from a clean context."
            } else {
                buildString {
                    append("${ranked.size} relevant local memories. ")
                    append(ranked.joinToString(" · ") { it.memory.text.take(80) })
                }
            }
        }
        StepKind.REASON -> {
            "Outcome: ${plan.goal}. Constraint: keep every step local and reversible. " +
                "Next move: ${plan.steps.firstOrNull { it.status == StepStatus.PENDING }?.title ?: "verify the result"}."
        }
        StepKind.ORGANISE -> {
            val names = (spaces.map { it.name } + listOf("Projects", "Reference"))
                .distinct()
                .take(3)
                .filter { name -> folders.none { it.name.equals(name, ignoreCase = true) } }
            if (names.isEmpty()) {
                "The existing folders already cover this plan: " +
                    folders.joinToString { it.name }.ifBlank { "no folders yet" } + "."
            } else {
                val created = names.mapIndexed { index, name ->
                    Folder.new(name, index)
                }
                folders = folders + created
                workspace.saveFolders(folders)
                "Created folder${if (created.size == 1) "" else "s"}: " +
                    created.joinToString { it.name } + ". Move items from the Library when ready."
            }
        }
        StepKind.CAPTURE -> {
            val title = "Plan · ${plan.goal.take(80)}"
            val body = buildString {
                appendLine("Goal: ${plan.goal}")
                appendLine("Source: ${plan.source}")
                appendLine()
                plan.steps.forEach { item ->
                    appendLine(
                        "${if (item.status == StepStatus.DONE) "✓" else "•"} ${item.title}: " +
                            (item.result ?: item.detail),
                    )
                }
            }.trim()
            val existing = items.firstOrNull { it.source == "plan://${plan.id}" }
            val item = existing?.copy(title = title, body = body, at = System.currentTimeMillis())
                ?: LibraryItem.new(
                    title = title,
                    body = body,
                    kind = LibraryKind.PLAN,
                    source = "plan://${plan.id}",
                )
            items = sortItems(items.filterNot { it.id == item.id } + item)
            workspace.saveItems(items)
            "Saved “$title” to the Library."
        }
        StepKind.ACT -> "Ready for you: ${step.detail}"
        StepKind.VERIFY -> {
            val done = plan.steps.count { it.status == StepStatus.DONE }
            val pending = plan.steps.count { it.status != StepStatus.DONE && it.status != StepStatus.SKIPPED }
            "Checked $done of ${plan.steps.size} steps; $pending still need attention. " +
                "No claim is made about work that was not done."
        }
    }

    fun setSkillEnabled(id: String, enabled: Boolean) {
        disabledSkills = autonomy.setSkillEnabled(id, enabled)
        val skill = SkillRegistry.find(id)?.name ?: id
        note(if (enabled) "$skill enabled." else "$skill disabled.")
    }

    fun runSkill(id: String, input: String = "") {
        val skill = SkillRegistry.find(id) ?: return
        if (id in disabledSkills) {
            note("${skill.name} is disabled. Enable it first.")
            return
        }
        if (runningSkillId != null) return
        runningSkillId = id
        viewModelScope.launch {
            delay(220)
            val output = when (id) {
                "recall" -> BriefComposer.digest(memories, input, spaces)
                "brief" -> BriefComposer.brief(memories, spaces, items, automations)
                "plan" -> createPlan(input)?.let {
                    "Created “${it.goal}” with ${it.steps.size} steps. Open Planning to run it."
                } ?: "Give the plan skill a goal."
                "capture" -> {
                    if (input.isBlank()) {
                        "Nothing to capture. Type a note first."
                    } else {
                        val item = LibraryItem.new(
                            title = input.lineSequence().first().take(80),
                            body = input,
                            kind = LibraryKind.NOTE,
                            source = "skill://capture",
                        )
                        items = sortItems(items + item)
                        workspace.saveItems(items)
                        "Saved “${item.title}” to the Library."
                    }
                }
                "organise" -> organiseLibrary()
                "qvac-check" -> {
                    val health = QvacClient(modelConfig).health()
                    if (health.reachable) {
                        "Endpoint reachable: ${health.detail}. " +
                            "Models: ${health.models.joinToString().ifBlank { "none advertised" }}."
                    } else {
                        "Endpoint did not answer: ${health.detail}"
                    }
                }
                "conformance" -> conformanceReport()
                else -> "This skill has no local runner yet."
            }
            skillResult = skill.name to output
            runningSkillId = null
        }
    }

    fun clearSkillResult() {
        skillResult = null
    }

    private fun organiseLibrary(): String {
        val proposals = (spaces.map { it.name } + listOf("Projects", "Reference"))
            .distinct()
            .take(3)
            .filter { name -> folders.none { it.name.equals(name, ignoreCase = true) } }
        if (proposals.isEmpty()) {
            return "Structure already covers ${folders.size} folder" +
                "${if (folders.size == 1) "" else "s"}. " +
                "${items.count { it.folderId == null }} item" +
                "${if (items.count { it.folderId == null } == 1) "" else "s"} still unfiled."
        }
        val created = proposals.mapIndexed { index, name -> Folder.new(name, index) }
        folders = folders + created
        workspace.saveFolders(folders)
        return "Created ${created.size} folder${if (created.size == 1) "" else "s"}: " +
            created.joinToString { it.name } + ". Move items in the Library."
    }

    private fun conformanceReport(): String {
        val envelope = A2AEnvelope.message(
            text = "local conformance check",
            from = device.id,
            to = linkedDevices.firstOrNull()?.id ?: device.id,
        )
        val checks = Conformance.evaluate(agentCard(), envelope)
        return buildString {
            appendLine("Score ${Conformance.score(checks)}% · ${checks.size} checks")
            checks.forEach { check ->
                appendLine("${if (check.passed) "PASS" else "FAIL"} · ${check.title}: ${check.detail}")
            }
        }.trim()
    }

    // -- Ring 2: MCP / UTCP endpoints ---------------------------------------

    fun addServer(name: String, rawEndpoint: String, protocol: String, authHeader: String) {
        val endpoint = ModelEndpoints.normalize(rawEndpoint, defaultScheme = "https")
        if (endpoint == null) {
            notice = "Enter a reachable MCP or UTCP endpoint."
            return
        }
        val server = McpServer.new(
            name = name,
            endpoint = endpoint,
            protocol = protocol,
            authHeader = authHeader,
        )
        servers = connect.upsert(server)
        note("${server.protocol} endpoint saved. Probe it to verify what answers.")
    }

    fun removeServer(id: String) {
        servers = connect.remove(id)
        note("Endpoint removed.")
    }

    fun toggleServer(id: String) {
        val server = servers.firstOrNull { it.id == id } ?: return
        servers = connect.upsert(server.copy(enabled = !server.enabled))
    }

    fun probeServer(id: String) {
        if (probingServerId != null) return
        val server = servers.firstOrNull { it.id == id } ?: return
        probingServerId = id
        viewModelScope.launch {
            val result = EndpointProbe.probe(server)
            servers = connect.upsert(
                server.copy(
                    status = result.detail,
                    lastChecked = System.currentTimeMillis(),
                ),
            )
            probingServerId = null
            note("${server.name}: ${result.detail}")
        }
    }

    // -- Ring 3: local, structured directory --------------------------------

    fun syncDirectory() {
        directoryEntries = directory.syncSelf(agentCard())
        note("Directory self entry refreshed from the agent card.")
    }

    fun addDirectoryEntry(name: String, url: String, transport: String, skills: String) {
        if (name.isBlank()) {
            notice = "Give the directory entry a name."
            return
        }
        val entry = DirectoryEntry(
            id = OriginStore.newId(),
            name = name.trim().take(60),
            url = url.trim().ifBlank { "local://${name.trim().lowercase().replace(' ', '-')}" },
            transport = transport.trim().ifBlank { "JSONRPC" },
            skills = skills.split(',', '\n')
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .take(12),
            addedAt = System.currentTimeMillis(),
        )
        directoryEntries = directory.add(entry)
        note("Added ${entry.name} to the local directory.")
    }

    fun updateDirectoryEntry(id: String, name: String, url: String, transport: String, skills: String) {
        val existing = directoryEntries.firstOrNull { it.id == id } ?: return
        val updated = existing.copy(
            name = name.trim().take(60).ifBlank { existing.name },
            url = url.trim().ifBlank { existing.url },
            transport = transport.trim().ifBlank { existing.transport },
            skills = skills.split(',', '\n').map { it.trim() }.filter { it.isNotEmpty() }.take(12),
        )
        directoryEntries = directory.add(updated)
        note("Updated ${updated.name}.")
    }

    fun removeDirectoryEntry(id: String) {
        if (id == "self") {
            note("The self entry is refreshed with Sync self, not removed.")
            return
        }
        directoryEntries = directory.remove(id)
        note("Removed from the local directory.")
    }

    // -- Ring 1: documents, folders and the Library --------------------------

    /**
     * Read a Markdown, text or PDF file on a background thread and keep it as a
     * Library item. Nothing leaves the device; only extracted text is stored.
     */
    fun importDocument(uri: Uri, spaceId: String? = null, folderId: String? = null) {
        if (importing) return
        importing = true
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching { DocumentReader(getApplication<Application>()).read(uri) }
                    .getOrElse { DocumentImport.Failure("Origin could not read that file.") }
            }
            when (result) {
                is DocumentImport.Success -> {
                    val item = result.item.copy(spaceId = spaceId, folderId = folderId)
                    items = sortItems(items + item)
                    workspace.saveItems(items)
                    notice = buildString {
                        append("Added \u201C${item.title}\u201D")
                        if (result.pages > 0) append(" \u00B7 ${result.pages} pages")
                        if (result.truncated) {
                            append(" \u00B7 first ${DocumentText.MAX_CHARS / 1000}k characters kept")
                        }
                    }
                }
                is DocumentImport.Failure -> notice = result.reason
            }
            importing = false
        }
    }

    fun documentsIn(spaceId: String): Int = items.count { it.spaceId == spaceId }

    fun folderName(folderId: String?): String? =
        folderId?.let { id -> folders.firstOrNull { it.id == id }?.name }

    fun togglePinned(id: String) {
        items = sortItems(items.map { if (it.id == id) it.copy(pinned = !it.pinned) else it })
        workspace.saveItems(items)
    }

    fun moveItem(id: String, folderId: String?) {
        items = sortItems(items.map { if (it.id == id) it.copy(folderId = folderId) else it })
        workspace.saveItems(items)
    }

    fun addFolder(name: String) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        if (folders.any { it.name.equals(clean, ignoreCase = true) }) {
            notice = "A folder called “$clean” already exists."
            return
        }
        folders = folders + Folder.new(clean, folders.size)
        workspace.saveFolders(folders)
        notice = "Folder “$clean” created."
    }

    fun renameFolder(id: String, name: String) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        folders = folders.map { if (it.id == id) it.copy(name = clean) else it }
        workspace.saveFolders(folders)
        notice = "Folder renamed to “$clean”."
    }

    fun deleteFolder(id: String) {
        val folder = folders.firstOrNull { it.id == id } ?: return
        folders = folders.filterNot { it.id == id }
        items = items.map { if (it.folderId == id) it.copy(folderId = null) else it }
        workspace.saveFolders(folders)
        workspace.saveItems(items)
        notice = "Folder “${folder.name}” removed. Its items moved to Unfiled."
    }

    fun deleteItem(id: String) {
        items = items.filterNot { it.id == id }
        workspace.saveItems(items)
        note("Removed from the Library.")
    }

    private fun sortItems(list: List<LibraryItem>): List<LibraryItem> =
        list.sortedWith(compareByDescending<LibraryItem> { it.pinned }.thenByDescending { it.at })

    fun addSpace(name: String, purpose: String) {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) return
        spaces = spaces + Space(
            id = OriginStore.newId(),
            name = trimmedName,
            purpose = purpose.trim(),
            at = System.currentTimeMillis(),
        )
        store.saveSpaces(spaces)
    }

    fun deleteSpace(id: String) {
        spaces = spaces.filterNot { it.id == id }
        memories = memories.map { if (it.spaceId == id) it.copy(spaceId = null) else it }
        items = items.map { if (it.spaceId == id) it.copy(spaceId = null) else it }
        store.saveSpaces(spaces)
        store.saveMemories(memories)
        workspace.saveItems(items)
    }

    fun memoriesIn(spaceId: String): Int = memories.count { it.spaceId == spaceId }

    fun spaceName(spaceId: String?): String? =
        spaceId?.let { id -> spaces.firstOrNull { it.id == id }?.name }

    // -- Ring 3: ecosystem ---------------------------------------------------

    fun agentCard(): AgentCard = AgentCard.local(
        identity = device,
        appVersion = AppwriteConfig.APP_VERSION,
        memoryCount = memories.size,
        spaceCount = spaces.size,
    )

    fun agentCardJson(): String = agentCard().toPrettyJson()

    fun rotatePairingToken() {
        pairingToken = ecosystem.rotateToken()
        note("New transfer token issued.")
    }

    fun renameDevice(name: String) {
        ecosystem.renameDevice(name)
        device = ecosystem.device(AppwriteConfig.APP_VERSION)
        note("Device name updated.")
    }

    /** Build a self-contained handoff document for another Origin device. */
    fun handoffJson(): String {
        val token = if (pairingToken.isActive()) pairingToken else ecosystem.rotateToken().also {
            pairingToken = it
        }
        return ContinuityPackage(
            device = device,
            card = agentCard(),
            token = token,
            snapshot = OriginSnapshot(
                messages = messages,
                memories = memories,
                spaces = spaces,
                folders = folders,
                items = items,
                plans = plans,
                directory = directoryEntries,
            ),
        ).toPrettyJson()
    }

    fun a2aEnvelopePreview(): String = A2AEnvelope.message(
        text = "remember the launch is Friday",
        from = device.id,
        to = linkedDevices.firstOrNull()?.id ?: device.id,
    ).toWire()

    /**
     * Restore a handoff package: verify its schema and live transfer token,
     * apply the snapshot, then record the sending device in the registry.
     */
    fun importHandoff(raw: String): Boolean {
        val pkg = runCatching { ContinuityPackage.parse(raw) }.getOrNull()
        if (pkg == null) {
            notice = "That file is not an Origin handoff package."
            return false
        }
        if (pkg.token == null || !PairingTokens.isWellFormed(pkg.token.code)) {
            notice = "That handoff package is missing a valid transfer token."
            return false
        }
        if (!pkg.token.isActive()) {
            notice = "That transfer token has expired. Ask the other device for a fresh handoff."
            return false
        }
        if (pkg.device.id == device.id) {
            notice = "This handoff came from this same device."
            return false
        }
        applySnapshot(pkg.snapshot)
        linkedDevices = ecosystem.link(pkg.device)
        handoffCount = ecosystem.recordHandoff()
        notice = "Resumed from ${pkg.device.name}: ${pkg.snapshot.memories.size} memories, " +
            "${pkg.snapshot.spaces.size} Spaces, ${pkg.snapshot.items.size} files and notes."
        return true
    }

    fun unlinkDevice(id: String) {
        linkedDevices = ecosystem.unlink(id)
    }

    private fun applySnapshot(snapshot: OriginSnapshot) {
        messages = snapshot.messages
        memories = snapshot.memories
        spaces = snapshot.spaces
        folders = snapshot.folders
        items = sortItems(snapshot.items)
        plans = snapshot.plans.sortedByDescending { it.at }.take(24)
        store.saveMessages(messages)
        store.saveMemories(memories)
        store.saveSpaces(spaces)
        workspace.saveFolders(folders)
        workspace.saveItems(items)
        autonomy.savePlans(plans)
        // The self entry is always rebuilt from this device, never imported.
        directory.save(snapshot.directory.filterNot { it.isSelf })
        directoryEntries = directory.syncSelf(agentCard())
    }

    // -- Membership identity -------------------------------------------------

    fun signIn(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            notice = "Enter an email and password."
            return
        }
        runIdentity { identityRepository.signIn(email.trim(), password) }
    }

    fun signUp(name: String, email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            notice = "Enter an email and password."
            return
        }
        runIdentity { identityRepository.signUp(name.trim(), email.trim(), password) }
    }

    fun signOut() {
        viewModelScope.launch {
            busy = true
            identityRepository.signOut()
            identity = Identity()
            busy = false
            notice = "Signed out. Local data is unchanged."
        }
    }

    private fun runIdentity(block: suspend () -> Identity) {
        viewModelScope.launch {
            busy = true
            runCatching { block() }
                .onSuccess {
                    identity = it
                    notice = "Signed in as ${it.email ?: "member"}."
                }
                .onFailure { error ->
                    notice = error.message ?: "Authentication failed."
                }
            busy = false
        }
    }

    // -- Portability ---------------------------------------------------------

    fun exportJson(): String = store.exportJson(
        messages = messages,
        memories = memories,
        spaces = spaces,
        folders = folders,
        items = items,
        plans = plans,
        directory = directoryEntries,
    )

    fun importJson(raw: String) {
        runCatching { store.importJson(raw) }
            .onSuccess { snapshot ->
                applySnapshot(snapshot)
                notice = "Imported ${messages.size} messages, ${memories.size} memories, " +
                    "${spaces.size} Spaces, ${items.size} files and notes, " +
                    "${plans.size} plans and ${directoryEntries.count { !it.isSelf }} directory peers."
            }
            .onFailure { notice = "That file is not a valid Origin Agent backup." }
    }

    fun note(message: String) {
        notice = message
    }

    fun clearNotice() {
        notice = null
    }

    val accessLabel: String
        get() = if (identity.mode == AccessMode.MEMBER) "Member" else "Guest"
}

private fun Plan.withStep(id: String, step: PlanStep): Plan =
    copy(steps = steps.map { if (it.id == id) step else it })
