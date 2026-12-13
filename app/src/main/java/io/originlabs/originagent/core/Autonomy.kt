package io.originlabs.originagent.core

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * Ring 2 — Autonomous Intelligence.
 *
 * Planning, skills, automations and subagents are implemented as a local
 * runtime with visible steps and checkpoints. Nothing here silently acts on
 * the device: a plan is proposed, every step can be watched, and a person can
 * stop it. External capabilities (MCP/UTCP servers, relays) are explicit
 * endpoints a person configures, not hidden services.
 */

enum class StepKind(val label: String) {
    RECALL("Recall"),
    REASON("Reason"),
    ORGANISE("Organise"),
    CAPTURE("Capture"),
    ACT("Act"),
    VERIFY("Verify"),
}

enum class StepStatus { PENDING, RUNNING, DONE, SKIPPED, FAILED }

data class PlanStep(
    val id: String,
    val title: String,
    val detail: String,
    val kind: StepKind,
    val status: StepStatus = StepStatus.PENDING,
    val result: String? = null,
) {
    fun toJson(): JSONObject = JSONObject()
        .put("id", id)
        .put("title", title)
        .put("detail", detail)
        .put("kind", kind.name)
        .put("status", status.name)
        .put("result", result ?: JSONObject.NULL)

    companion object {
        fun fromJson(json: JSONObject): PlanStep = PlanStep(
            id = json.optString("id").ifBlank { UUID.randomUUID().toString() },
            title = json.optString("title"),
            detail = json.optString("detail"),
            kind = runCatching { StepKind.valueOf(json.optString("kind")) }
                .getOrDefault(StepKind.REASON),
            status = runCatching { StepStatus.valueOf(json.optString("status")) }
                .getOrDefault(StepStatus.PENDING),
            result = json.optString("result").takeIf { it.isNotBlank() && it != "null" },
        )
    }
}

enum class PlanStatus { DRAFT, RUNNING, DONE, STOPPED }

data class Plan(
    val id: String,
    val goal: String,
    val at: Long,
    val steps: List<PlanStep>,
    val status: PlanStatus = PlanStatus.DRAFT,
    val source: String = "Origin planner",
) {
    val progress: Float
        get() = if (steps.isEmpty()) 0f else steps.count { it.status == StepStatus.DONE }.toFloat() / steps.size

    fun toJson(): JSONObject = JSONObject()
        .put("id", id)
        .put("goal", goal)
        .put("at", at)
        .put("status", status.name)
        .put("source", source)
        .put("steps", JSONArray().apply { steps.forEach { put(it.toJson()) } })

    companion object {
        fun fromJson(json: JSONObject): Plan {
            val steps = json.optJSONArray("steps") ?: JSONArray()
            return Plan(
                id = json.optString("id").ifBlank { UUID.randomUUID().toString() },
                goal = json.optString("goal"),
                at = json.optLong("at", 0L),
                steps = buildList {
                    for (index in 0 until steps.length()) {
                        steps.optJSONObject(index)?.let { add(PlanStep.fromJson(it)) }
                    }
                },
                status = runCatching { PlanStatus.valueOf(json.optString("status")) }
                    .getOrDefault(PlanStatus.DRAFT),
                source = json.optString("source", "Origin planner"),
            )
        }
    }
}

object Planner {

    fun plan(
        goal: String,
        memories: List<Memory>,
        spaces: List<Space>,
        folders: List<Folder> = emptyList(),
        now: Long = System.currentTimeMillis(),
    ): Plan {
        val clean = goal.trim().ifBlank { "Move something forward" }
        val lower = clean.lowercase()
        val context = when {
            memories.isEmpty() -> "No memory yet; this plan will start a clean thread."
            else -> "${memories.size} memor${if (memories.size == 1) "y" else "ies"}, " +
                "${spaces.size} Space${if (spaces.size == 1) "" else "s"}, " +
                "${folders.size} folder${if (folders.size == 1) "" else "s"} in reach."
        }
        val steps = when {
            lower.hasAny("launch", "release", "ship", "publish", "go live") ->
                steps(
                    recall = "Rank memory that touches the launch.",
                    reason = "Frame the outcome, audience and the one constraint that matters.",
                    organise = "Stage a launch Space and a Projects folder.",
                    capture = "Draft the launch brief: promise, proof, timeline.",
                    act = "Turn the brief into a checklist with owners and dates.",
                    verify = "Re-read against memory and mark what is still unknown.",
                )
            lower.hasAny("research", "learn", "study", "investigate", "understand") ->
                steps(
                    recall = "Surface what you already keep about this subject.",
                    reason = "Write the three questions the research must answer.",
                    capture = "Capture findings as they arrive, one note per source.",
                    organise = "Group the notes under Learning.",
                    act = "Distil a one-page brief with the strongest evidence.",
                    verify = "Check claims, dates and what remains uncertain.",
                )
            lower.hasAny("organise", "organize", "clean", "sort", "folder", "tidy") ->
                steps(
                    recall = "Inventory memories, Spaces and Library items.",
                    reason = "Choose the smallest structure that future notes can still join.",
                    organise = "Propose a small folder set that will survive growth.",
                    act = "Move Spaces and items into the folders you approve.",
                    capture = "Write an index note so the system is self-explaining.",
                    verify = "Confirm nothing is orphaned and nothing was deleted.",
                )
            lower.hasAny("write", "draft", "summar", "brief", "note", "story") ->
                steps(
                    recall = "Gather the relevant local context.",
                    reason = "Choose the shape: audience, length and one clear takeaway.",
                    capture = "Draft in one pass without editing.",
                    act = "Cut, sharpen and make the opening earn attention.",
                    verify = "Check it against the source memory and save it to the Library.",
                )
            lower.hasAny("connect", "integrate", "mcp", "relay", "agent", "protocol") ->
                steps(
                    recall = "Check what is already connected on this device.",
                    reason = "Pick the transport: local, MCP, A2A or your own relay.",
                    act = "Register the endpoint and probe it once.",
                    capture = "Record the contract, auth mode and owner in the Library.",
                    verify = "Run a conformance check and keep the result.",
                )
            else ->
                steps(
                    recall = "Pull the context that matters from local memory.",
                    reason = "State the outcome and the smallest next move.",
                    act = "Do the smallest next move now.",
                    capture = "Keep the result and the decision that produced it.",
                    verify = "Check the outcome against the original intent.",
                )
        }.map { draft ->
            PlanStep(
                id = UUID.randomUUID().toString(),
                title = draft.title,
                detail = if (draft.kind == StepKind.RECALL) "$context ${draft.detail}" else draft.detail,
                kind = draft.kind,
            )
        }

        return Plan(
            id = UUID.randomUUID().toString(),
            goal = clean,
            at = now,
            steps = steps,
        )
    }

    /** Recognises a goal worth planning rather than a quick question. */
    fun looksLikeGoal(input: String): Boolean {
        val lower = input.trim().lowercase()
        if (lower.length < 14) return false
        val lead = listOf(
            "plan ", "plan:", "help me plan", "make a plan", "build a plan",
            "i need to", "i want to", "set up", "prepare", "organise", "organize",
        )
        val targets = listOf(
            "launch", "release", "ship", "publish", "research", "study", "learn",
            "organise", "organize", "clean up", "write", "draft", "brief",
            "connect", "integrate", "relay", "mcp", "my week", "the week",
        )
        return lead.any { lower.startsWith(it) } || targets.any { lower.contains(it) }
    }

    private fun steps(
        recall: String,
        reason: String,
        act: String,
        capture: String,
        verify: String,
        organise: String? = null,
    ): List<DraftStep> = buildList {
        add(DraftStep(StepKind.RECALL, "Recall", recall))
        add(DraftStep(StepKind.REASON, "Frame", reason))
        if (organise != null) add(DraftStep(StepKind.ORGANISE, "Organise", organise))
        add(DraftStep(StepKind.ACT, "Act", act))
        add(DraftStep(StepKind.CAPTURE, "Capture", capture))
        add(DraftStep(StepKind.VERIFY, "Verify", verify))
    }

    private data class DraftStep(val kind: StepKind, val title: String, val detail: String)

    private fun String.hasAny(vararg words: String): Boolean = words.any { contains(it) }
}

enum class Cadence(val label: String, val intervalMs: Long) {
    ON_OPEN("When Origin opens", 0L),
    DAILY("Daily", 24L * 60L * 60L * 1000L),
    WEEKLY("Weekly", 7L * 24L * 60L * 60L * 1000L),
}

data class Automation(
    val id: String,
    val name: String,
    val prompt: String,
    val cadence: Cadence,
    val enabled: Boolean = true,
    val lastRun: Long = 0L,
    val nextRun: Long = 0L,
    val runs: Int = 0,
) {
    fun isDue(now: Long = System.currentTimeMillis()): Boolean =
        enabled && (nextRun == 0L || now >= nextRun)

    fun afterRun(now: Long = System.currentTimeMillis()): Automation = copy(
        lastRun = now,
        nextRun = if (cadence == Cadence.ON_OPEN) 0L else now + cadence.intervalMs,
        runs = runs + 1,
    )

    fun toJson(): JSONObject = JSONObject()
        .put("id", id)
        .put("name", name)
        .put("prompt", prompt)
        .put("cadence", cadence.name)
        .put("enabled", enabled)
        .put("lastRun", lastRun)
        .put("nextRun", nextRun)
        .put("runs", runs)

    companion object {
        fun new(name: String, prompt: String, cadence: Cadence): Automation = Automation(
            id = UUID.randomUUID().toString(),
            name = name.trim().ifBlank { "Untitled automation" },
            prompt = prompt.trim(),
            cadence = cadence,
        )

        fun fromJson(json: JSONObject): Automation = Automation(
            id = json.optString("id").ifBlank { UUID.randomUUID().toString() },
            name = json.optString("name").ifBlank { "Automation" },
            prompt = json.optString("prompt"),
            cadence = runCatching { Cadence.valueOf(json.optString("cadence")) }
                .getOrDefault(Cadence.DAILY),
            enabled = json.optBoolean("enabled", true),
            lastRun = json.optLong("lastRun", 0L),
            nextRun = json.optLong("nextRun", 0L),
            runs = json.optInt("runs", 0),
        )
    }
}

class AutonomyRepository(context: Context) {

    private val prefs = context.getSharedPreferences("origin_autonomy", Context.MODE_PRIVATE)

    fun automations(): List<Automation> {
        val raw = prefs.getString(KEY_AUTOMATIONS, null) ?: return seed()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (index in 0 until array.length()) {
                    array.optJSONObject(index)?.let { add(Automation.fromJson(it)) }
                }
            }
        }.getOrDefault(seed())
    }

    fun saveAutomations(automations: List<Automation>) {
        val array = JSONArray()
        automations.forEach { array.put(it.toJson()) }
        prefs.edit().putString(KEY_AUTOMATIONS, array.toString()).apply()
    }

    fun plans(): List<Plan> {
        val raw = prefs.getString(KEY_PLANS, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (index in 0 until array.length()) {
                    array.optJSONObject(index)?.let { add(Plan.fromJson(it)) }
                }
            }
        }.getOrDefault(emptyList())
    }

    fun savePlans(plans: List<Plan>) {
        val array = JSONArray()
        plans.take(24).forEach { array.put(it.toJson()) }
        prefs.edit().putString(KEY_PLANS, array.toString()).apply()
    }

    fun disabledSkills(): Set<String> =
        prefs.getStringSet(KEY_DISABLED_SKILLS, emptySet()).orEmpty()

    fun setSkillEnabled(id: String, enabled: Boolean): Set<String> {
        val next = disabledSkills().toMutableSet().apply {
            if (enabled) remove(id) else add(id)
        }
        prefs.edit().putStringSet(KEY_DISABLED_SKILLS, next).apply()
        return next
    }

    private fun seed(): List<Automation> {
        val seeded = listOf(
            Automation.new(
                name = "Morning brief",
                prompt = "Summarise what matters today from local memory and Spaces.",
                cadence = Cadence.DAILY,
            ),
            Automation.new(
                name = "Weekly review",
                prompt = "Review the week: what moved, what was kept, what needs a decision.",
                cadence = Cadence.WEEKLY,
            ),
        )
        saveAutomations(seeded)
        return seeded
    }

    companion object {
        private const val KEY_AUTOMATIONS = "automations"
        private const val KEY_PLANS = "plans"
        private const val KEY_DISABLED_SKILLS = "disabled_skills"
    }
}

enum class SkillPermission(val label: String) {
    READ_LOCAL("Reads local context"),
    WRITE_LOCAL("Writes to the Library"),
    NETWORK("Uses a configured endpoint"),
}

data class OriginSkill(
    val id: String,
    val name: String,
    val description: String,
    val permission: SkillPermission,
    val category: String,
)

object SkillRegistry {
    val all: List<OriginSkill> = listOf(
        OriginSkill(
            "recall",
            "Recall",
            "Search and rank local memory with an explanation for every result.",
            SkillPermission.READ_LOCAL,
            "Memory",
        ),
        OriginSkill(
            "brief",
            "Daily brief",
            "Compose a short brief from memory, Spaces, plans and recent Library material.",
            SkillPermission.WRITE_LOCAL,
            "Memory",
        ),
        OriginSkill(
            "plan",
            "Plan a goal",
            "Turn a goal into visible steps with recall, acting, capture and verification.",
            SkillPermission.READ_LOCAL,
            "Autonomy",
        ),
        OriginSkill(
            "capture",
            "Capture a note",
            "Keep an observation in the Library with its Space and folder.",
            SkillPermission.WRITE_LOCAL,
            "Library",
        ),
        OriginSkill(
            "organise",
            "Organise",
            "Propose a folder structure and tidy the current workspace.",
            SkillPermission.WRITE_LOCAL,
            "Library",
        ),
        OriginSkill(
            "qvac-check",
            "QVAC check",
            "Probe the configured QVAC node and report latency and models.",
            SkillPermission.NETWORK,
            "Intelligence",
        ),
        OriginSkill(
            "conformance",
            "A2A conformance",
            "Check the agent card and envelope against the protocol contract.",
            SkillPermission.READ_LOCAL,
            "Ecosystem",
        ),
    )

    fun find(id: String): OriginSkill? = all.firstOrNull { it.id == id }
}

data class Subagent(
    val id: String,
    val name: String,
    val role: String,
    val description: String,
    val accent: Int,
)

object SubagentCatalog {
    val all: List<Subagent> = listOf(
        Subagent(
            "researcher",
            "Researcher",
            "Finds and frames",
            "Searches local memory, separates fact from assumption and returns a short evidence brief.",
            0,
        ),
        Subagent(
            "planner",
            "Planner",
            "Sequences the work",
            "Turns a goal into visible steps with a stop control and a verification pass.",
            1,
        ),
        Subagent(
            "librarian",
            "Librarian",
            "Keeps the system legible",
            "Groups notes, names things consistently and keeps the Library searchable.",
            2,
        ),
        Subagent(
            "connector",
            "Connector",
            "Bridges protocols",
            "Checks MCP, UTCP, A2A and relay profiles and records what answered.",
            3,
        ),
    )
}

/** Ring-level capability catalogue rendered by Nexus. Every entry describes
 * something this build actually does; external services are named as adapters
 * a person configures, never as hosted features that already exist. */
data class RingCapability(
    val name: String,
    val note: String,
)

data class RingDefinition(
    val index: Int,
    val name: String,
    val promise: String,
    val capabilities: List<RingCapability>,
)

object RingCatalog {    val rings: List<RingDefinition> = listOf(
        RingDefinition(
            index = 0,
            name = "Trust & Foundation",
            promise = "The ground everything else stands on.",
            capabilities = listOf(
                RingCapability("Local-first data", "Versioned snapshot, export/import and handoff."),
                RingCapability("Optional identity", "Guest Mode first; Appwrite membership behind one seam."),
                RingCapability("Recovery", "Portable JSON restores conversation, memory and organisation."),
                RingCapability("ODL 2.0", "Bundled type, tokens, motion, light and dark."),
            ),
        ),
        RingDefinition(
            index = 1,
            name = "Essential Intelligence",
            promise = "A capable agent before it is an autonomous one.",
            capabilities = listOf(
                RingCapability("Conversation & routing", "Deterministic intent routing, QVAC adapter when configured."),
                RingCapability("Model Hub", "QVAC, LiteRT, ONNX, GGUF and managed profiles in one catalogue."),
                RingCapability("Memory ranking", "Explainable lexical recall with recency and Space affinity."),
                RingCapability("Personalisation", "Profiles from memory, Spaces and conversation."),
                RingCapability("Spaces & Folders", "Contexts plus an organisational hierarchy."),
                RingCapability("Explorer", "Folder-aware browsing of Spaces and kept material."),
                RingCapability("Library", "Notes, plans, briefs and saved outputs, searchable and portable."),
                RingCapability("Tool execution", "Recall, brief, capture, organise and QVAC tools with permissions."),
            ),
        ),
        RingDefinition(
            index = 2,
            name = "Autonomous Intelligence",
            promise = "Work that can be watched, stopped and trusted.",
            capabilities = listOf(
                RingCapability("Planning", "Goal decomposition with visible steps and checkpoints."),
                RingCapability("Skills", "Reusable local capabilities with explicit permissions."),
                RingCapability("Automations", "Daily, weekly and on-open briefs, persisted with run history."),
                RingCapability("Subagents", "Researcher, planner, librarian and connector roles."),
                RingCapability("MCP / UTCP", "Server registry and a real JSON-RPC 2.0 reachability probe."),
                RingCapability("Secure extension boundaries", "Each endpoint is named, permissioned and owner-recorded."),
            ),
        ),
        RingDefinition(
            index = 3,
            name = "Universal Ecosystem",
            promise = "One agent, continuous across devices and protocols.",
            capabilities = listOf(
                RingCapability("A2A agent card", "Schema-checked discovery document with skills."),
                RingCapability("JSON-RPC envelope", "message/send with typed parts and routing metadata."),
                RingCapability("Pairing & handoff", "Short-lived token, schema-checked transfer, local registry."),
                RingCapability("Agent directory", "Local directory of self and linked agents."),
                RingCapability("Relay profile", "Bring-your-own endpoint with a reachability probe."),
                RingCapability("SDK surface", "Card and envelope contracts ready to build against."),
                RingCapability("Conformance", "Card and envelope checks scored in the Nexus."),
            ),
        ),
    )
}

/**
 * Composes the daily/weekly brief and digests used by chat, automations and
 * the Brief skill. Deterministic, local and fully explainable.
 */
object BriefComposer {

    fun brief(
        memories: List<Memory>,
        spaces: List<Space>,
        items: List<LibraryItem>,
        automations: List<Automation>,
        now: Long = System.currentTimeMillis(),
    ): String {
        val dayAgo = now - 24L * 60L * 60L * 1000L
        val today = memories.filter { it.at >= dayAgo }
        val spaceNames = spaces.associate { it.id to it.name }
        val topSpace = spaces.maxByOrNull { space -> memories.count { it.spaceId == space.id } }
        val due = automations.count { it.isDue(now) }
        val recentItems = items.sortedByDescending { it.at }.take(3)

        return buildString {
            appendLine("Origin brief · ${java.time.LocalDate.now()}")
            appendLine()
            appendLine(
                "${memories.size} ${if (memories.size == 1) "memory" else "memories"} kept, " +
                    "${spaces.size} ${if (spaces.size == 1) "Space" else "Spaces"}, " +
                    "${items.size} Library ${if (items.size == 1) "item" else "items"}.",
            )
            if (today.isNotEmpty()) {
                appendLine()
                appendLine("Kept in the last 24 hours:")
                today.takeLast(4).forEach { memory ->
                    val space = memory.spaceId?.let { spaceNames[it] }
                    appendLine("• ${memory.text}${if (space != null) " · $space" else ""}")
                }
            }
            topSpace?.let { space ->
                val count = memories.count { it.spaceId == space.id }
                if (count > 0) {
                    appendLine()
                    appendLine("Most active Space: ${space.name} ($count kept).")
                }
            }
            if (recentItems.isNotEmpty()) {
                appendLine()
                appendLine("Latest in the Library:")
                recentItems.forEach { item -> appendLine("• ${item.title} · ${item.kind.name.lowercase()}") }
            }
            if (due > 0) {
                appendLine()
                appendLine("$due automation${if (due == 1) "" else "s"} due in Nexus → Autonomy.")
            }
            appendLine()
            append("This brief was composed on-device from your own material.")
        }
    }

    fun digest(memories: List<Memory>, query: String, spaces: List<Space>): String {
        val ranked = MemoryRanker.rank(memories, query, limit = 5)
        if (ranked.isEmpty()) {
            return if (memories.isEmpty()) {
                "There is no saved memory to summarise yet. Say `remember <text>` to start one."
            } else {
                "No local memory matches “${query.ifBlank { "that" }}”. Try `recall <topic>` or open the Library."
            }
        }
        val names = spaces.associate { it.id to it.name }
        return buildString {
            appendLine("Local digest · ${ranked.size} relevant ${if (ranked.size == 1) "memory" else "memories"}")
            ranked.forEach { rankedMemory ->
                val space = rankedMemory.memory.spaceId?.let { names[it] }
                appendLine(
                    "• ${rankedMemory.memory.text}" +
                        (if (space != null) " · $space" else "") +
                        " (${rankedMemory.reason})",
                )
            }
            append("\nComposed locally; no context left the device.")
        }
    }
}
