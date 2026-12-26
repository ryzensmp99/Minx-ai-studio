package com.minxaistudio.app

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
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
import com.minxaistudio.app.storage.PlatformStorage
import com.minxaistudio.app.ui.glass.LiquidGlassMainScreen
import com.minxaistudio.app.ui.glass.LiquidGlassTheme
import com.minxaistudio.app.ui.glass.LiquidSplashScreen
import com.minxaistudio.app.ui.glass.LiquidStudioController

@Composable
fun MinxStudioApp(storage: PlatformStorage) {
    val controller = remember(storage) { LiquidStudioController(storage) }
    val uiState by controller.state.collectAsState()
    var showSplash by remember { mutableStateOf(true) }

    LiquidGlassTheme(accent = uiState.accentPreset) {
        Box(modifier = Modifier.fillMaxSize()) {
            AnimatedVisibility(
                visible = !showSplash,
                enter = fadeIn(tween(450)),
                exit = fadeOut(tween(250))
            ) {
                LiquidGlassMainScreen(
                    state = uiState,
                    controller = controller
                )
            }

            AnimatedVisibility(
                visible = showSplash,
                enter = fadeIn(),
                exit = fadeOut(tween(420))
            ) {
                LiquidSplashScreen(
                    accent = uiState.accentPreset,
                    backgroundStyle = uiState.backgroundStyle,
                    onSplashFinished = { showSplash = false }
                )
            }
        }
    }
}
