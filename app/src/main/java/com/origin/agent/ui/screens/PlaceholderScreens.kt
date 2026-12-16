package com.origin.agent.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.LocalLibrary
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.ViewModule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.origin.agent.R

@Composable
internal fun ModulePlaceholder(
    title: String,
    subtitle: String,
    icon: ImageVector
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Top
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(32.dp))
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(34.dp)
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = stringResource(R.string.placeholder_title),
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.placeholder_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun SpacesScreen() {
    ModulePlaceholder(
        title = "Spaces",
        subtitle = "Contexts, ownership, and collaboration boundaries.",
        icon = Icons.Outlined.ViewModule
    )
}

@Composable
fun ProjectsScreen() {
    ModulePlaceholder(
        title = "Projects",
        subtitle = "Sustained environments for meaningful work.",
        icon = Icons.Outlined.AccountTree
    )
}

@Composable
fun LibraryScreen() {
    ModulePlaceholder(
        title = "Library",
        subtitle = "Knowledge and reusable resources.",
        icon = Icons.Outlined.LocalLibrary
    )
}

@Composable
fun ModelHubScreen() {
    ModulePlaceholder(
        title = "Model Hub",
        subtitle = "Discover, manage, and select models and runtimes.",
        icon = Icons.Outlined.Hub
    )
}

@Composable
fun CustomizeScreen() {
    ModulePlaceholder(
        title = "Customize",
        subtitle = "Personalize how Origin Agent feels and behaves.",
        icon = Icons.Outlined.Tune
    )
}

@Composable
fun SettingsScreen() {
    ModulePlaceholder(
        title = "Settings",
        subtitle = "System preferences, permissions, and controls.",
        icon = Icons.Outlined.Settings
    )
}
