package com.minxaistudio.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.minxaistudio.app.glass.StudioGlassOverlay
import com.minxaistudio.app.storage.PlatformStorage

class MainActivity : ComponentActivity() {

    private var studioGlassOverlay: StudioGlassOverlay? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        val storage = PlatformStorage(applicationContext)
        setContent {
            MinxStudioApp(storage = storage)
        }
        studioGlassOverlay = StudioGlassOverlay(this).also { it.attach() }
    }

    override fun onResume() {
        super.onResume()
        studioGlassOverlay?.refresh()
    }

    override fun onDestroy() {
        studioGlassOverlay?.detach()
        studioGlassOverlay = null
        super.onDestroy()
    }
}
