package io.originlabs.originagent.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import io.originlabs.originagent.ui.components.AuroraBackdrop
import io.originlabs.originagent.ui.components.OriginNavBar
import io.originlabs.originagent.ui.screens.AgentScreen
import io.originlabs.originagent.ui.screens.AutomationScreen
import io.originlabs.originagent.ui.screens.ExplorerScreen
import io.originlabs.originagent.ui.screens.ExploreScreen
import io.originlabs.originagent.ui.screens.HomeScreen
import io.originlabs.originagent.ui.screens.LibraryScreen
import io.originlabs.originagent.ui.screens.NexusScreen
import io.originlabs.originagent.ui.screens.PersonalisationScreen
import io.originlabs.originagent.ui.screens.SettingsSheet
import io.originlabs.originagent.ui.screens.SpacesScreen
import io.originlabs.originagent.ui.screens.SystemsScreen
import io.originlabs.originagent.ui.theme.ODL

private const val DEST_HOME = 0
private const val DEST_EXPLORE = 1
private const val DEST_AGENT = 2
private const val DEST_SPACES = 3
private const val DEST_NEXUS = 4
private const val DEST_LIBRARY = 5
private const val DEST_SYSTEMS = 6
private const val DEST_AUTOMATION = 7
private const val DEST_PERSONALISATION = 8
private const val DEST_EXPLORER = 9

/**
 * Root navigation.
 *
 * Home shows exactly one action — Explore — and every other surface is reached
 * from that hub. The bottom dock mirrors this: Home and Explore only, so the
 * first decision is always the same and never crowded by shortcuts.
 */
@Composable
fun OriginApp(viewModel: OriginViewModel = viewModel()) {
    var selected by rememberSaveable { mutableIntStateOf(DEST_HOME) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var systemsTab by rememberSaveable { mutableIntStateOf(0) }
    val snackbar = remember { SnackbarHostState() }

    BackHandler(enabled = selected != DEST_HOME) {
        selected = if (selected >= DEST_AGENT) DEST_EXPLORE else DEST_HOME
    }

    LaunchedEffect(viewModel.notice) {
        viewModel.notice?.let {
            snackbar.showSnackbar(it)
            viewModel.clearNotice()
        }
    }

    Box(Modifier.fillMaxSize()) {
        AuroraBackdrop()

        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbar,
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(bottom = 92.dp),
                ) { data ->
                    Snackbar(
                        containerColor = ODL.SurfaceRaised,
                        contentColor = ODL.Text,
                    ) { Text(data.visuals.message) }
                }
            },
        ) { padding ->
            AnimatedContent(
                targetState = selected,
                transitionSpec = {
                    val direction = if (targetState > initialState) 1 else -1
                    (slideInHorizontally { width -> direction * width / 12 } + fadeIn()) togetherWith
                        (slideOutHorizontally { width -> -direction * width / 12 } + fadeOut())
                },
                label = "screen",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
            ) { index ->
                when (index) {
                    DEST_HOME -> HomeScreen(
                        viewModel = viewModel,
                        onExplore = { selected = DEST_EXPLORE },
                    )
                    DEST_EXPLORE -> ExploreScreen(
                        viewModel = viewModel,
                        onOpenAgent = { selected = DEST_AGENT },
                        onOpenSpaces = { selected = DEST_SPACES },
                        onOpenNexus = { selected = DEST_NEXUS },
                        onOpenLibrary = { selected = DEST_LIBRARY },
                        onOpenSystems = { tab ->
                            systemsTab = tab
                            selected = DEST_SYSTEMS
                        },
                        onOpenAutomation = { selected = DEST_AUTOMATION },
                        onOpenPersonalisation = { selected = DEST_PERSONALISATION },
                        onOpenExplorer = { selected = DEST_EXPLORER },
                        onSettings = { showSettings = true },
                    )
                    DEST_AGENT -> AgentScreen(
                        viewModel = viewModel,
                        onSettings = { showSettings = true },
                        onOpenModels = {
                            systemsTab = 0
                            selected = DEST_SYSTEMS
                        },
                        onOpenSpaces = { selected = DEST_SPACES },
                        onOpenLibrary = { selected = DEST_LIBRARY },
                        onOpenAutomation = { selected = DEST_AUTOMATION },
                        onOpenNexus = { selected = DEST_NEXUS },
                    )
                    DEST_SPACES -> SpacesScreen(viewModel)
                    DEST_NEXUS -> NexusScreen(viewModel)
                    DEST_SYSTEMS -> SystemsScreen(viewModel, initialTab = systemsTab)
                    DEST_AUTOMATION -> AutomationScreen(viewModel)
                    DEST_PERSONALISATION -> PersonalisationScreen(viewModel)
                    DEST_EXPLORER -> ExplorerScreen(viewModel)
                    else -> LibraryScreen(viewModel)
                }
            }
        }

        OriginNavBar(
            selected = if (selected == DEST_HOME) 0 else 1,
            onSelect = { index -> selected = if (index == 0) DEST_HOME else DEST_EXPLORE },
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }

    if (showSettings) {
        SettingsSheet(viewModel = viewModel, onDismiss = { showSettings = false })
    }
}
