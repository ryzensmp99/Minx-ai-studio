package com.minxaistudio.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.minxaistudio.app.theme.LocalMinxTheme
import kotlin.math.roundToInt

/**
 * Sharp geometric dark-neon "M" emblem rendered via composable Canvas.
 * Supports shard assembly animation via [assemblyProgress] (0f..1f) and [glowIntensity] (0f..1f).
 */
@Composable
fun MinxLogo(
    modifier: Modifier = Modifier,
    size: Dp = 96.dp,
    assemblyProgress: Float = 1f,
    glowIntensity: Float = 0.65f,
    primaryColor: Color = LocalMinxTheme.current.primaryNeon,
    secondaryColor: Color = LocalMinxTheme.current.secondaryNeon,
    surfaceColor: Color = LocalMinxTheme.current.surface
) {
    val p = assemblyProgress.coerceIn(0f, 1f)
    val inv = 1f - p
    val glow = glowIntensity.coerceIn(0f, 1f)

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val center = Offset(w / 2f, h / 2f)

        // Ambient neon radial glow behind assembled emblem
        if (glow > 0.01f && p > 0.35f) {
            val glowAlpha = ((p - 0.35f) / 0.65f) * glow * 0.48f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        primaryColor.copy(alpha = glowAlpha),
                        secondaryColor.copy(alpha = glowAlpha * 0.45f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = w * 0.72f
                ),
                radius = w * 0.72f,
                center = center
            )
        }

        // Outer geometric hexagonal shield frame
        val frameScale = 1f + inv * 0.55f
        val frameAlpha = (p * 1.15f).coerceIn(0f, 1f)
        scale(scale = frameScale, pivot = center) {
            val hexPath = Path().apply {
                moveTo(w * 0.50f, h * 0.04f)
                lineTo(w * 0.92f, h * 0.26f)
                lineTo(w * 0.92f, h * 0.74f)
                lineTo(w * 0.50f, h * 0.96f)
                lineTo(w * 0.08f, h * 0.74f)
                lineTo(w * 0.08f, h * 0.26f)
                close()
            }
            drawPath(
                path = hexPath,
                color = surfaceColor.copy(alpha = 0.92f * frameAlpha)
            )
            drawPath(
                path = hexPath,
                brush = Brush.linearGradient(
                    colors = listOf(
                        primaryColor.copy(alpha = (0.75f + glow * 0.25f) * frameAlpha),
                        secondaryColor.copy(alpha = (0.75f + glow * 0.25f) * frameAlpha)
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(w, h)
                ),
                style = Stroke(
                    width = (w * 0.028f).coerceAtLeast(1.5f),
                    cap = StrokeCap.Square,
                    join = StrokeJoin.Miter
                )
            )
        }

        // Shard 1: Left vertical blade (flies in from top-left)
        drawShard(
            dx = -w * 1.35f * inv,
            dy = -h * 0.95f * inv,
            rotationDeg = -48f * inv,
            pivot = Offset(w * 0.28f, h * 0.50f)
        ) {
            val leftPillar = Path().apply {
                moveTo(w * 0.22f, h * 0.75f)
                lineTo(w * 0.22f, h * 0.24f)
                lineTo(w * 0.34f, h * 0.33f)
                lineTo(w * 0.34f, h * 0.75f)
                close()
            }
            drawPath(
                path = leftPillar,
                brush = Brush.verticalGradient(
                    colors = listOf(primaryColor, primaryColor.copy(alpha = 0.78f))
                ),
                alpha = p
            )
        }

        // Shard 2: Left inner diagonal chevron (flies in from bottom-left)
        drawShard(
            dx = -w * 0.90f * inv,
            dy = h * 1.25f * inv,
            rotationDeg = 62f * inv,
            pivot = Offset(w * 0.42f, h * 0.45f)
        ) {
            val leftSlash = Path().apply {
                moveTo(w * 0.22f, h * 0.24f)
                lineTo(w * 0.36f, h * 0.24f)
                lineTo(w * 0.50f, h * 0.52f)
                lineTo(w * 0.50f, h * 0.69f)
                lineTo(w * 0.34f, h * 0.38f)
                close()
            }
            drawPath(
                path = leftSlash,
                brush = Brush.linearGradient(
                    colors = listOf(primaryColor, secondaryColor),
                    start = Offset(w * 0.22f, h * 0.24f),
                    end = Offset(w * 0.50f, h * 0.69f)
                ),
                alpha = p
            )
        }

        // Shard 3: Right inner diagonal chevron (flies in from top-right)
        drawShard(
            dx = w * 0.90f * inv,
            dy = -h * 1.25f * inv,
            rotationDeg = -62f * inv,
            pivot = Offset(w * 0.58f, h * 0.45f)
        ) {
            val rightSlash = Path().apply {
                moveTo(w * 0.78f, h * 0.24f)
                lineTo(w * 0.64f, h * 0.24f)
                lineTo(w * 0.50f, h * 0.52f)
                lineTo(w * 0.50f, h * 0.69f)
                lineTo(w * 0.66f, h * 0.38f)
                close()
            }
            drawPath(
                path = rightSlash,
                brush = Brush.linearGradient(
                    colors = listOf(secondaryColor, primaryColor),
                    start = Offset(w * 0.78f, h * 0.24f),
                    end = Offset(w * 0.50f, h * 0.69f)
                ),
                alpha = p
            )
        }

        // Shard 4: Right vertical blade (flies in from bottom-right)
        drawShard(
            dx = w * 1.35f * inv,
            dy = h * 0.95f * inv,
            rotationDeg = 48f * inv,
            pivot = Offset(w * 0.72f, h * 0.50f)
        ) {
            val rightPillar = Path().apply {
                moveTo(w * 0.78f, h * 0.75f)
                lineTo(w * 0.78f, h * 0.24f)
                lineTo(w * 0.66f, h * 0.33f)
                lineTo(w * 0.66f, h * 0.75f)
                close()
            }
            drawPath(
                path = rightPillar,
                brush = Brush.verticalGradient(
                    colors = listOf(secondaryColor, secondaryColor.copy(alpha = 0.8f))
                ),
                alpha = p
            )
        }

        // Center diamond core spark when assembled
        if (p > 0.75f) {
            val coreAlpha = ((p - 0.75f) / 0.25f) * (0.6f + glow * 0.4f)
            val corePath = Path().apply {
                moveTo(w * 0.50f, h * 0.66f)
                lineTo(w * 0.55f, h * 0.74f)
                lineTo(w * 0.50f, h * 0.82f)
                lineTo(w * 0.45f, h * 0.74f)
                close()
            }
            drawPath(
                path = corePath,
                color = Color.White.copy(alpha = coreAlpha.coerceIn(0f, 1f))
            )
        }
    }
}

private inline fun DrawScope.drawShard(
    dx: Float,
    dy: Float,
    rotationDeg: Float,
    pivot: Offset,
    block: DrawScope.() -> Unit
) {
    translate(left = dx.roundToInt().toFloat(), top = dy.roundToInt().toFloat()) {
        rotate(degrees = rotationDeg, pivot = pivot) {
            block()
        }
    }
}
