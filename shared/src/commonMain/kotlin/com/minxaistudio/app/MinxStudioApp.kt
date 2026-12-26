package com.minxaistudio.app

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.minxaistudio.app.state.StudioStateHolder
import com.minxaistudio.app.storage.PlatformStorage
import com.minxaistudio.app.theme.MinxStudioTheme
import com.minxaistudio.app.ui.MainScreen
import com.minxaistudio.app.ui.splash.AnimatedSplashScreen

@Composable
fun MinxStudioApp(storage: PlatformStorage) {
    val stateHolder = remember(storage) { StudioStateHolder(storage) }
    val uiState by stateHolder.state.collectAsState()
    var showSplash by remember { mutableStateOf(true) }

    MinxStudioTheme(preset = uiState.selectedTheme) {
        Box(modifier = Modifier.fillMaxSize()) {
            AnimatedVisibility(
                visible = !showSplash,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                MainScreen(state = uiState, stateHolder = stateHolder)
            }

            AnimatedVisibility(
                visible = showSplash,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                AnimatedSplashScreen(
                    onSplashFinished = { showSplash = false }
                )
            }
        }
    }
}
