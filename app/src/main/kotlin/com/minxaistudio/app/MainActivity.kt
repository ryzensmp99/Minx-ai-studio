package com.minxaistudio.app

import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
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
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        val storage = PlatformStorage(applicationContext)
        setContent {
            MinxStudioApp(storage = storage)
        }
        applyNavigationBarPadding()
        studioGlassOverlay = StudioGlassOverlay(this).also { it.attach() }
    }

    private fun applyNavigationBarPadding() {
        val contentRoot = findViewById<ViewGroup>(android.R.id.content) ?: return
        contentRoot.setBackgroundColor(Color.parseColor("#060913"))
        val composeChild = contentRoot.getChildAt(0) ?: return
        ViewCompat.setOnApplyWindowInsetsListener(composeChild) { view, insets ->
            val navBars = insets.getInsets(WindowInsetsCompat.Type.navigationBars())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            val bottomPadding = if (ime.bottom > navBars.bottom) 0 else navBars.bottom
            view.setPadding(view.paddingLeft, view.paddingTop, view.paddingRight, bottomPadding)
            WindowInsetsCompat.Builder(insets)
                .setInsets(
                    WindowInsetsCompat.Type.navigationBars(),
                    Insets.of(navBars.left, navBars.top, navBars.right, 0)
                )
                .build()
        }
        ViewCompat.requestApplyInsets(composeChild)
        composeChild.post { ViewCompat.requestApplyInsets(composeChild) }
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
