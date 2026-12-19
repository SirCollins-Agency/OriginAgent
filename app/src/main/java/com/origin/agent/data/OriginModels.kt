package com.origin.agent.data

import com.origin.agent.ui.icons.OriginGlyphs
import androidx.compose.ui.graphics.vector.ImageVector
import java.util.UUID

enum class Role { USER, AGENT }

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val role: Role,
    val content: String,
    val createdAt: Long = System.currentTimeMillis(),
    val edited: Boolean = false,
    val saved: Boolean = false,
)

enum class ModuleStatus(val label: String) {
    READY("Ready"),
    FOUNDATION("Foundation"),
    PLANNED("Planned")
}

data class ModuleItem(
    val id: String,
    val title: String,
    val description: String,
    val icon: ImageVector,
    val route: String,
    val ring: Int = 1,
    val status: ModuleStatus = ModuleStatus.FOUNDATION
)

data class SpaceItem(val id: String = UUID.randomUUID().toString(), val name: String, val description: String, val type: String)
data class ProjectItem(val id: String = UUID.randomUUID().toString(), val name: String, val goal: String, val status: String = "Active")
data class LibraryItem(val id: String = UUID.randomUUID().toString(), val title: String, val kind: String, val note: String)
data class SkillItem(val id: String = UUID.randomUUID().toString(), val name: String, val description: String, val permission: String = "local", val enabled: Boolean = true)
data class WorkflowItem(val id: String = UUID.randomUUID().toString(), val name: String, val steps: String, val status: String = "Ready")
data class ConnectionItem(val id: String = UUID.randomUUID().toString(), val name: String, val protocol: String, val scope: String, val enabled: Boolean = false)
data class ActionEvent(val id: String = UUID.randomUUID().toString(), val time: Long = System.currentTimeMillis(), val module: String, val state: String, val summary: String)
data class ModelDownload(val modelId: String, val name: String, val format: String, val sizeGb: Double, val source: String, val status: String = "pending", val progress: Float = 0f, val localPath: String? = null, val sha256: String? = null, val bytes: Long = 0L, val error: String? = null)

object OriginCatalog {
    val modules: List<ModuleItem> = listOf(
        ModuleItem("spaces", "Spaces", "Contextual environments for people, activities, and capabilities.", OriginGlyphs.Spaces, "spaces", 1, ModuleStatus.FOUNDATION),
        ModuleItem("projects", "Projects", "Goal-oriented bodies of work with clear outcomes.", OriginGlyphs.Projects, "projects", 1, ModuleStatus.FOUNDATION),
        ModuleItem("library", "Library", "Knowledge, notes, templates, and reusable resources.", OriginGlyphs.Library, "library", 1, ModuleStatus.FOUNDATION),
        ModuleItem("files", "Files & Directories", "Filesystem-level organization and access, permission-scoped.", OriginGlyphs.Files, "files", 1, ModuleStatus.FOUNDATION),
        ModuleItem("folders", "Folders", "Logical organization across information and resources.", OriginGlyphs.Folders, "folders", 1, ModuleStatus.FOUNDATION),
        ModuleItem("models", "Model Hub", "Discover, evaluate, and manage models and runtimes.", OriginGlyphs.Models, "models", 2, ModuleStatus.FOUNDATION),
        ModuleItem("connect", "Connect", "Tools and services via adapters (MCP/UTCP/A2A-ready).", OriginGlyphs.Connect, "connect", 2, ModuleStatus.PLANNED),
        ModuleItem("skills", "Skills", "Reusable, permissioned agent capabilities.", OriginGlyphs.Skills, "skills", 2, ModuleStatus.PLANNED),
        ModuleItem("workflow", "Workflow", "Repeatable multi-step processes with approvals.", OriginGlyphs.Workflow, "workflow", 2, ModuleStatus.PLANNED),
        ModuleItem("media", "Media", "Text, image, audio, and video through adapters.", OriginGlyphs.Media, "media", 2, ModuleStatus.PLANNED),
        ModuleItem("remote", "Remote", "Controlled, auditable remote environments.", OriginGlyphs.Remote, "remote", 3, ModuleStatus.PLANNED),
        ModuleItem("floating", "Floating Presence", "OFIS: bubble, quick actions, mini agent, notifications, voice.", OriginGlyphs.Bubble, "floating", 3, ModuleStatus.FOUNDATION),
        ModuleItem("customize", "Customize", "Personalize how Origin feels and behaves.", OriginGlyphs.Customize, "customize", 1, ModuleStatus.FOUNDATION),
        ModuleItem("trust", "Trust & Permissions", "Local-first control, authorization, auditability.", OriginGlyphs.Trust, "trust", 0, ModuleStatus.FOUNDATION),
        ModuleItem("updates", "Updates", "Transparent, user-controlled updates.", OriginGlyphs.Updates, "updates", 2, ModuleStatus.FOUNDATION),
    )

    val starterSpaces = listOf(
        SpaceItem(name = "Personal", description = "Your private space for everyday work and thinking.", type = "Personal"),
        SpaceItem(name = "Origin Labs", description = "A workspace for building Origin Agent and ecosystem projects.", type = "Workspace"),
    )

    val starterProjects = listOf(
        ProjectItem(name = "Origin Agent v2.0.0", goal = "Ship a coherent, blueprint-aligned Ring 0–3 foundation with OFIS, model ecosystem, and real local capability.", status = "Active"),
        ProjectItem(name = "Personal Knowledge", goal = "Organize notes, resources, and reusable prompts.", status = "Planning"),
    )

    val starterLibrary = listOf(
        LibraryItem(title = "Origin Agent Blueprint v0.4.0", kind = "Reference", note = "The governing product, experience, and engineering blueprint for Origin Agent."),
        LibraryItem(title = "Local-first principles", kind = "Note", note = "Useful functionality should remain available without mandatory cloud connectivity. You decide what leaves the device."),
        LibraryItem(title = "Model runtime strategy", kind = "Integration", note = "Adapter-based model/runtime layer. Local and remote runtimes are replaceable; availability never implies compatibility."),
    )

    val starterSkills = listOf(
        SkillItem(name = "Summarize text", description = "Summarize notes or messages into clear points.", permission = "local", enabled = true),
        SkillItem(name = "Plan a task", description = "Turn a goal into steps with outcomes and checks.", permission = "local", enabled = true),
        SkillItem(name = "Capture memory note", description = "Save explicit user-requested memory to Library.", permission = "local-storage", enabled = true),
    )

    val starterWorkflows = listOf(
        WorkflowItem(name = "Daily planning", steps = "Capture goal → propose plan → user approves → save to project → verify checklist", status = "Ready"),
        WorkflowItem(name = "Model import & verify", steps = "Select model → check compatibility → download/import → verify checksum → load → use locally", status = "Ready"),
    )

    val starterConnections = listOf(
        ConnectionItem(name = "Hugging Face (catalog)", protocol = "HTTP/OpenAPI (read)", scope = "model metadata discovery", enabled = false),
        ConnectionItem(name = "MCP tool server", protocol = "MCP", scope = "user-approved tools", enabled = false),
        ConnectionItem(name = "A2A agent peer", protocol = "A2A", scope = "agent-to-agent delegation", enabled = false),
    )

    val suggestedPrompts = listOf(
        "Help me plan my day",
        "What can you do locally?",
        "Create a new project plan",
        "Explain Origin Spaces",
        "Remember: I prefer concise answers"
    )

    fun moduleByRoute(route: String): ModuleItem? = modules.find { it.route == route }
}
