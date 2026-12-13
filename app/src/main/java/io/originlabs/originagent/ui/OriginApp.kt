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
import io.originlabs.originagent.ui.screens.HomeScreen
import io.originlabs.originagent.ui.screens.LibraryScreen
import io.originlabs.originagent.ui.screens.NexusScreen
import io.originlabs.originagent.ui.screens.SettingsSheet
import io.originlabs.originagent.ui.screens.SpacesScreen
import io.originlabs.originagent.ui.theme.ODL

@Composable
fun OriginApp(viewModel: OriginViewModel = viewModel()) {
    var selected by rememberSaveable { mutableIntStateOf(0) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }

    BackHandler(enabled = selected != 0) {
        selected = 0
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
                    0 -> HomeScreen(
                        viewModel = viewModel,
                        onOpenAgent = { selected = 1 },
                        onOpenSpaces = { selected = 2 },
                        onOpenNexus = { selected = 3 },
                        onOpenLibrary = { selected = 4 },
                        onSettings = { showSettings = true },
                        onAsk = { prompt ->
                            viewModel.send(prompt)
                            selected = 1
                        },
                    )
                    1 -> AgentScreen(
                        viewModel = viewModel,
                        onSettings = { showSettings = true },
                    )
                    2 -> SpacesScreen(viewModel)
                    3 -> NexusScreen(viewModel)
                    else -> LibraryScreen(viewModel)
                }
            }
        }

        OriginNavBar(
            selected = selected,
            onSelect = { selected = it },
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }

    if (showSettings) {
        SettingsSheet(viewModel = viewModel, onDismiss = { showSettings = false })
    }
}
