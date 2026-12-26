package com.minxaistudio.app.desktop

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.minxaistudio.app.MinxStudioApp
import com.minxaistudio.app.storage.PlatformStorage

fun main() = application {
    val storage = PlatformStorage()
    val windowState = rememberWindowState(width = 1160.dp, height = 760.dp)

    Window(
        onCloseRequest = ::exitApplication,
        state = windowState,
        title = "Minx AI Studio"
    ) {
        MinxStudioApp(storage = storage)
    }
}
