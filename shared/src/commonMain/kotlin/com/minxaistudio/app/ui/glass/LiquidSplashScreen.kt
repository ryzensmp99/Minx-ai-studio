package com.minxaistudio.app.ui.glass

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun LiquidSplashScreen(
    accent: LiquidAccentPreset,
    backgroundStyle: BackgroundStyle,
    onSplashFinished: () -> Unit
) {
    val palette = LocalLiquidPalette.current
    var startAnim by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }

    val logoScale by animateFloatAsState(
        targetValue = if (startAnim) 1f else 0.72f,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "splash_logo_scale"
    )
    val contentAlpha by animateFloatAsState(
        targetValue = if (startAnim) 1f else 0f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "splash_alpha"
    )

    LaunchedEffect(Unit) {
        startAnim = true
        progress = 0.35f
        delay(420)
        progress = 0.78f
        delay(560)
        progress = 1f
        delay(460)
        onSplashFinished()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedLiquidBackground(
            style = if (backgroundStyle == BackgroundStyle.STATIC) BackgroundStyle.AURORA else backgroundStyle,
            palette = palette,
            intensity = AnimationIntensity.NORMAL,
            batterySaver = false
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 36.dp)
                .alpha(contentAlpha),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            LiquidGlassLogo(
                size = 120.dp,
                animated = true,
                modifier = Modifier.scale(logoScale)
            )

            Spacer(Modifier.height(24.dp))

            Text(
                text = "MINX AI STUDIO",
                style = TextStyle(
                    brush = Brush.horizontalGradient(listOf(palette.secondary, palette.primary, palette.tertiary)),
                    fontWeight = FontWeight.Black,
                    fontSize = 28.sp,
                    letterSpacing = 2.6.sp
                )
            )

            Spacer(Modifier.height(8.dp))

            StatusPill(
                text = "LIQUID GLASS v2.0 • ${accent.displayName.uppercase()}",
                color = palette.secondary,
                pulsing = true
            )

            Spacer(Modifier.height(34.dp))

            LiquidProgressBar(
                progress = progress,
                modifier = Modifier.width(210.dp),
                height = 6.dp
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = "Booting Autonomous Build & Preview Engine...",
                color = palette.textMuted,
                fontSize = 12.sp
            )
        }
    }
}
