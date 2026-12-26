package com.minxaistudio.app

import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.View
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
    private var composeContentView: View? = null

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
        composeContentView = composeChild
        ViewCompat.setOnApplyWindowInsetsListener(composeChild) { view, insets ->
            val statusBars = insets.getInsets(WindowInsetsCompat.Type.statusBars())
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val navBars = insets.getInsets(WindowInsetsCompat.Type.navigationBars())
            val tappable = insets.getInsets(WindowInsetsCompat.Type.tappableElement())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())

            val navLeft = maxOf(navBars.left, tappable.left)
            val navRight = maxOf(navBars.right, tappable.right)
            val navBottom = maxOf(navBars.bottom, tappable.bottom)
            val bottomPadding = if (ime.bottom > navBottom) 0 else navBottom

            if (view.paddingLeft != navLeft ||
                view.paddingRight != navRight ||
                view.paddingBottom != bottomPadding
            ) {
                view.setPadding(navLeft, view.paddingTop, navRight, bottomPadding)
            }

            val remainingNavBottom = (navBars.bottom - bottomPadding).coerceAtLeast(0)
            val remainingTappableBottom = (tappable.bottom - bottomPadding).coerceAtLeast(0)
            val remainingSysLeft = maxOf((systemBars.left - navLeft).coerceAtLeast(0), statusBars.left)
            val remainingSysRight = maxOf((systemBars.right - navRight).coerceAtLeast(0), statusBars.right)
            val remainingSysBottom = (systemBars.bottom - bottomPadding).coerceAtLeast(0)

            WindowInsetsCompat.Builder(insets)
                .setInsets(
                    WindowInsetsCompat.Type.navigationBars(),
                    Insets.of(0, navBars.top, 0, remainingNavBottom)
                )
                .setInsets(
                    WindowInsetsCompat.Type.tappableElement(),
                    Insets.of(0, tappable.top, 0, remainingTappableBottom)
                )
                .setInsets(
                    WindowInsetsCompat.Type.systemBars(),
                    Insets.of(remainingSysLeft, statusBars.top, remainingSysRight, remainingSysBottom)
                )
                .build()
        }
        ViewCompat.requestApplyInsets(composeChild)
        composeChild.post { ViewCompat.requestApplyInsets(composeChild) }
    }

    override fun onResume() {
        super.onResume()
        composeContentView?.let { ViewCompat.requestApplyInsets(it) }
        studioGlassOverlay?.refresh()
    }

    override fun onDestroy() {
        studioGlassOverlay?.detach()
        studioGlassOverlay = null
        composeContentView = null
        super.onDestroy()
    }
}
