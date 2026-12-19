package com.origin.agent.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import com.origin.agent.ui.icons.OriginGlyphs
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.origin.agent.ui.floating.OriginFloatingOverlay
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.origin.agent.R
import com.origin.agent.data.OriginStore
import com.origin.agent.ui.screens.AboutScreen
import com.origin.agent.ui.screens.FloatingScreen
import com.origin.agent.ui.screens.ConnectScreen
import com.origin.agent.ui.screens.CustomizeScreen
import com.origin.agent.ui.screens.ExploreScreen
import com.origin.agent.ui.screens.FilesScreen
import com.origin.agent.ui.screens.FoldersScreen
import com.origin.agent.ui.screens.InteractionScreen
import com.origin.agent.ui.screens.LibraryScreen
import com.origin.agent.ui.screens.MediaScreen
import com.origin.agent.ui.screens.ModelHubScreen
import com.origin.agent.ui.screens.OnboardingScreen
import com.origin.agent.ui.screens.ProjectsScreen
import com.origin.agent.ui.screens.RemoteScreen
import com.origin.agent.ui.screens.SettingsScreen
import com.origin.agent.ui.screens.SkillsScreen
import com.origin.agent.ui.screens.SpacesScreen
import com.origin.agent.ui.screens.TrustScreen
import com.origin.agent.ui.screens.UpdatesScreen
import com.origin.agent.ui.screens.WorkflowScreen

sealed class OriginDestination(val route: String, val labelRes: Int, val icon: ImageVector) {
    data object Interaction : OriginDestination("interaction", R.string.nav_interaction, OriginGlyphs.Origin)
    data object Explore : OriginDestination("explore", R.string.nav_explore, OriginGlyphs.Explore)
    data object Spaces : OriginDestination("spaces", R.string.nav_spaces, OriginGlyphs.Spaces)
    data object Projects : OriginDestination("projects", R.string.nav_projects, OriginGlyphs.Projects)
    data object Settings : OriginDestination("settings", R.string.nav_settings, OriginGlyphs.Settings)
}

private val bottomDestinations = listOf(
    OriginDestination.Interaction,
    OriginDestination.Explore,
    OriginDestination.Spaces,
    OriginDestination.Projects,
    OriginDestination.Settings,
)

val LocalOriginStore = staticCompositionLocalOf<OriginStore> { error("OriginStore not provided") }

@Composable
fun OriginAgentRoot(store: OriginStore) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    CompositionLocalProvider(LocalOriginStore provides store) {
        if (!store.onboarded) {
            OnboardingScreen(onComplete = { name, selectedMode ->
                store.userName = name
                store.mode = selectedMode
                store.onboarded = true
            })
            return@CompositionLocalProvider
        }

        Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            bottomBar = {
                NavigationBar {
                    bottomDestinations.forEach { destination ->
                        val selected = currentDestination?.hierarchy?.any { it.route == destination.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(destination.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(destination.icon, contentDescription = stringResource(destination.labelRes)) },
                            label = { Text(stringResource(destination.labelRes)) }
                        )
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = OriginDestination.Interaction.route,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(OriginDestination.Interaction.route) {
                    InteractionScreen(
                        onOpenExplore = { navController.navigate(OriginDestination.Explore.route) },
                        onOpenModels = { navController.navigate("models") },
                        onOpenCustomize = { navController.navigate("customize") },
                        onOpenLibrary = { navController.navigate("library") }
                    )
                }
                composable(OriginDestination.Explore.route) { ExploreScreen(onOpenRoute = { navController.navigate(it) }) }
                composable(OriginDestination.Spaces.route) { SpacesScreen() }
                composable(OriginDestination.Projects.route) { ProjectsScreen() }
                composable(OriginDestination.Settings.route) { SettingsScreen(onOpenAbout = { navController.navigate("about") }, onOpenTrust = { navController.navigate("trust") }, onOpenUpdates = { navController.navigate("updates") }) }
                composable("library") { LibraryScreen() }
                composable("models") { ModelHubScreen() }
                composable("customize") { CustomizeScreen() }
                composable("floating") { FloatingScreen() }
                composable("files") { FilesScreen() }
                composable("folders") { FoldersScreen() }
                composable("connect") { ConnectScreen() }
                composable("skills") { SkillsScreen() }
                composable("workflow") { WorkflowScreen() }
                composable("remote") { RemoteScreen() }
                composable("media") { MediaScreen() }
                composable("trust") { TrustScreen() }
                composable("updates") { UpdatesScreen() }
                composable("about") { AboutScreen() }
            }
        }
        OriginFloatingOverlay(
            onOpenInteraction = { navController.navigate(OriginDestination.Interaction.route) { launchSingleTop = true } },
            onOpenModels = { navController.navigate("models") { launchSingleTop = true } },
            onOpenFloating = { navController.navigate("floating") { launchSingleTop = true } },
            onNewNote = {
                store.addLibraryItem("Quick note", "Memory", "Captured from Origin Bubble.")
            }
        )
        }
    }
}
