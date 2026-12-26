package com.minxaistudio.app.ui.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.minxaistudio.app.theme.LocalMinxTheme
import com.minxaistudio.app.ui.components.MinxLogo
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class LetterVector(
    val startX: Float,
    val startY: Float,
    val startRot: Float
)

private val LETTER_VECTORS = listOf(
    LetterVector(-260f, -180f, -35f),
    LetterVector(190f, -240f, 28f),
    LetterVector(-210f, 210f, 40f),
    LetterVector(250f, 160f, -32f),
    LetterVector(0f, -260f, 18f),
    LetterVector(0f, 240f, -22f)
)

@Composable
fun AnimatedSplashScreen(
    onSplashFinished: () -> Unit
) {
    val theme = LocalMinxTheme.current
    val assemblyProgress = remember { Animatable(0f) }
    val glowPulse = remember { Animatable(0f) }
    val shockwave = remember { Animatable(0f) }
    val subtitleAlpha = remember { Animatable(0f) }
    val exitProgress = remember { Animatable(0f) }

    val title = "Minx AI Studio"

    LaunchedEffect(Unit) {
        launch {
            assemblyProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1150, easing = FastOutSlowInEasing)
            )
        }
        delay(850)
        launch {
            shockwave.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 850, easing = LinearOutSlowInEasing)
            )
        }
        launch {
            glowPulse.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing)
            )
            glowPulse.animateTo(
                targetValue = 0.7f,
                animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing)
            )
        }
        launch {
            subtitleAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 500)
            )
        }
        delay(1250)
        exitProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing)
        )
        onSplashFinished()
    }

    val exitScale = 1f + exitProgress.value * 0.08f
    val exitAlpha = 1f - exitProgress.value

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        theme.surfaceElevated.copy(alpha = 0.75f),
                        theme.background,
                        theme.background
                    )
                )
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onSplashFinished
            )
            .graphicsLayer {
                alpha = exitAlpha
                scaleX = exitScale
                scaleY = exitScale
            },
        contentAlignment = Alignment.Center
    ) {
        // Expanding neon assembly shockwave ring
        Canvas(modifier = Modifier.fillMaxSize()) {
            val wave = shockwave.value
            if (wave > 0.01f && wave < 0.99f) {
                val radius = (size.minDimension * 0.14f) + (size.minDimension * 0.44f * wave)
                drawCircle(
                    color = theme.primaryNeon.copy(alpha = (1f - wave) * 0.55f),
                    radius = radius,
                    style = Stroke(width = (1f - wave) * 6f + 1f)
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        ) {
            MinxLogo(
                size = 132.dp,
                assemblyProgress = assemblyProgress.value,
                glowIntensity = glowPulse.value,
                primaryColor = theme.primaryNeon,
                secondaryColor = theme.secondaryNeon,
                surfaceColor = theme.surface
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Per-letter directional assembly for "Minx AI Studio"
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                title.forEachIndexed { index, ch ->
                    if (ch == ' ') {
                        Text(
                            text = " ",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    } else {
                        val delayFrac = (index * 0.022f).coerceAtMost(0.32f)
                        val localP = ((assemblyProgress.value - delayFrac) / (1f - delayFrac))
                            .coerceIn(0f, 1f)
                        val inv = 1f - localP
                        val vec = LETTER_VECTORS[index % LETTER_VECTORS.size]

                        val letterColor = when {
                            index < 4 -> theme.textPrimary
                            index in 5..6 -> theme.primaryNeon
                            else -> theme.textPrimary
                        }

                        Text(
                            text = ch.toString(),
                            style = TextStyle(
                                color = letterColor,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.8.sp,
                                shadow = Shadow(
                                    color = theme.primaryNeon.copy(alpha = glowPulse.value * 0.85f),
                                    offset = Offset.Zero,
                                    blurRadius = 18f * glowPulse.value + 2f
                                )
                            ),
                            modifier = Modifier.graphicsLayer {
                                translationX = vec.startX * inv
                                translationY = vec.startY * inv
                                rotationZ = vec.startRot * inv
                                alpha = (localP * 1.4f).coerceIn(0f, 1f)
                                val s = 0.7f + 0.3f * localP
                                scaleX = s
                                scaleY = s
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "AUTONOMOUS KMP • ANDROID • DESKTOP IDE",
                color = theme.primaryNeon.copy(alpha = 0.88f),
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 1.6.sp,
                modifier = Modifier.graphicsLayer {
                    alpha = subtitleAlpha.value
                    translationY = (1f - subtitleAlpha.value) * 14f
                }
            )
        }
    }
}
