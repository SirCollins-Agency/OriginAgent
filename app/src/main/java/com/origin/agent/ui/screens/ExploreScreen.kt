package com.origin.agent.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.LocalLibrary
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.ViewModule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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

private data class ExploreItem(
    val title: String,
    val desc: String,
    val icon: ImageVector,
    val route: String
)

private val exploreItems = listOf(
    ExploreItem("Spaces", "Contexts, boundaries, and collaboration.", Icons.Outlined.ViewModule, "spaces"),
    ExploreItem("Projects", "Sustained work environments.", Icons.Outlined.AccountTree, "projects"),
    ExploreItem("Folders", "Logical organization across resources.", Icons.Outlined.Folder, "folders"),
    ExploreItem("Library", "Knowledge, templates, and resources.", Icons.Outlined.LocalLibrary, "library"),
    ExploreItem("Files", "Directories and local files.", Icons.Outlined.Description, "files"),
    ExploreItem("Connect", "Integrations (MCP/UTCP/A2A-ready).", Icons.Outlined.Hub, "connect"),
    ExploreItem("Skills", "Reusable agent capabilities.", Icons.Outlined.Psychology, "skills"),
    ExploreItem("Workflow", "Repeatable multi-step processes.", Icons.Outlined.Route, "workflow"),
    ExploreItem("Media", "Text, image, audio, video.", Icons.Outlined.PlayCircle, "media"),
    ExploreItem("Remote", "Controlled remote environments.", Icons.Outlined.Cloud, "remote"),
    ExploreItem("Model Hub", "Models and runtimes (QVAC-ready).", Icons.Outlined.SmartToy, "models"),
    ExploreItem("Customize", "Personalize the experience.", Icons.Outlined.Tune, "customize"),
    ExploreItem("Trust", "Permissions and controls.", Icons.Outlined.Security, "trust"),
    ExploreItem("Updates", "Transparent, safe updates.", Icons.Outlined.SystemUpdate, "updates"),
)

@Composable
fun ExploreScreen(onOpenRoute: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        Text(
            text = stringResource(R.string.explore_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.explore_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(20.dp))

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 160.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(exploreItems) { item ->
                ExploreModuleCard(
                    title = item.title,
                    description = item.desc,
                    icon = item.icon,
                    onClick = { onOpenRoute(item.route) }
                )
            }
        }
    }
}

@Composable
private fun ExploreModuleCard(
    title: String,
    description: String,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(text = description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
