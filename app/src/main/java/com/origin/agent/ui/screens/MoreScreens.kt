package com.origin.agent.ui.screens

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.runtime.Composable

@Composable
fun FilesScreen() {
    ModulePlaceholder(
        title = "Files",
        subtitle = "Actual filesystem directories and files (permission-scoped).",
        icon = Icons.Outlined.Description
    )
}

@Composable
fun ConnectScreen() {
    ModulePlaceholder(
        title = "Connect",
        subtitle = "Integrations and protocols (MCP, UTCP, OpenAPI, A2A-ready adapters).",
        icon = Icons.Outlined.Hub
    )
}

@Composable
fun SkillsScreen() {
    ModulePlaceholder(
        title = "Skills",
        subtitle = "Reusable, permissioned agent capabilities and workflows.",
        icon = Icons.Outlined.Psychology
    )
}

@Composable
fun WorkflowScreen() {
    ModulePlaceholder(
        title = "Workflow",
        subtitle = "Repeatable multi-step processes with approvals and recovery.",
        icon = Icons.Outlined.Route
    )
}

@Composable
fun RemoteScreen() {
    ModulePlaceholder(
        title = "Remote",
        subtitle = "Controlled, auditable access to remote environments.",
        icon = Icons.Outlined.Cloud
    )
}

@Composable
fun MediaScreen() {
    ModulePlaceholder(
        title = "Media",
        subtitle = "Text, image, audio, and video capabilities via replaceable adapters.",
        icon = Icons.Outlined.PlayCircle
    )
}

@Composable
fun TrustScreen() {
    ModulePlaceholder(
        title = "Trust & Permissions",
        subtitle = "Local-first control, explicit authorization, and auditability.",
        icon = Icons.Outlined.Security
    )
}

@Composable
fun UpdatesScreen() {
    ModulePlaceholder(
        title = "Updates",
        subtitle = "Transparent, user-controlled updates with compatibility checks.",
        icon = Icons.Outlined.SystemUpdate
    )
}
