package com.origin.agent.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.ViewModule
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

object OriginCatalog {
    val modules: List<ModuleItem> = listOf(
        ModuleItem("spaces", "Spaces", "Contextual environments for people, activities, and capabilities.", Icons.Outlined.ViewModule, "spaces", 1, ModuleStatus.FOUNDATION),
        ModuleItem("projects", "Projects", "Goal-oriented bodies of work with clear outcomes.", Icons.Outlined.AccountTree, "projects", 1, ModuleStatus.FOUNDATION),
        ModuleItem("library", "Library", "Knowledge, notes, templates, and reusable resources.", Icons.AutoMirrored.Outlined.MenuBook, "library", 1, ModuleStatus.FOUNDATION),
        ModuleItem("files", "Files & Directories", "Filesystem-level organization and access, permission-scoped.", Icons.Outlined.Description, "files", 1, ModuleStatus.FOUNDATION),
        ModuleItem("folders", "Folders", "Logical organization across information and resources.", Icons.Outlined.Folder, "folders", 1, ModuleStatus.FOUNDATION),
        ModuleItem("models", "Model Hub", "Discover, evaluate, and manage models and runtimes.", Icons.Outlined.SmartToy, "models", 2, ModuleStatus.FOUNDATION),
        ModuleItem("connect", "Connect", "Tools and services via adapters (MCP/UTCP/A2A-ready).", Icons.Outlined.Hub, "connect", 2, ModuleStatus.PLANNED),
        ModuleItem("skills", "Skills", "Reusable, permissioned agent capabilities.", Icons.Outlined.Psychology, "skills", 2, ModuleStatus.PLANNED),
        ModuleItem("workflow", "Workflow", "Repeatable multi-step processes with approvals.", Icons.Outlined.Route, "workflow", 2, ModuleStatus.PLANNED),
        ModuleItem("media", "Media", "Text, image, audio, and video through adapters.", Icons.Outlined.PlayCircle, "media", 2, ModuleStatus.PLANNED),
        ModuleItem("remote", "Remote", "Controlled, auditable remote environments.", Icons.Outlined.Cloud, "remote", 3, ModuleStatus.PLANNED),
        ModuleItem("customize", "Customize", "Personalize how Origin feels and behaves.", Icons.Outlined.Tune, "customize", 1, ModuleStatus.FOUNDATION),
        ModuleItem("trust", "Trust & Permissions", "Local-first control, authorization, auditability.", Icons.Outlined.Security, "trust", 0, ModuleStatus.FOUNDATION),
        ModuleItem("updates", "Updates", "Transparent, user-controlled updates.", Icons.Outlined.SystemUpdate, "updates", 2, ModuleStatus.FOUNDATION),
    )

    val starterSpaces = listOf(
        SpaceItem(name = "Personal", description = "Your private space for everyday work and thinking.", type = "Personal"),
        SpaceItem(name = "Origin Labs", description = "A workspace for building Origin Agent and ecosystem projects.", type = "Workspace"),
    )

    val starterProjects = listOf(
        ProjectItem(name = "Origin Agent v1.0.0", goal = "Ship a coherent, blueprint-aligned Ring 0–2 foundation with real local capability.", status = "Active"),
        ProjectItem(name = "Personal Knowledge", goal = "Organize notes, resources, and reusable prompts.", status = "Planning"),
    )

    val starterLibrary = listOf(
        LibraryItem(title = "Origin Agent Blueprint v0.4.0", kind = "Reference", note = "The governing product, experience, and engineering blueprint for Origin Agent."),
        LibraryItem(title = "Local-first principles", kind = "Note", note = "Useful functionality should remain available without mandatory cloud connectivity. You decide what leaves the device."),
        LibraryItem(title = "Model runtime strategy", kind = "Integration", note = "Adapter-based model/runtime layer. Local and remote runtimes are replaceable; availability never implies compatibility."),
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
