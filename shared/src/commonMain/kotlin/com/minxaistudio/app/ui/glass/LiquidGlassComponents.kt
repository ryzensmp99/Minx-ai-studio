package com.minxaistudio.app.ui.glass

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class SnowFlake(
    val x: Float,
    val yOffset: Float,
    val speed: Float,
    val radius: Float,
    val drift: Float,
    val phase: Float,
    val alpha: Float
)

private data class StarPoint(
    val x: Float,
    val y: Float,
    val radius: Float,
    val phase: Float,
    val twinkleSpeed: Float,
    val tinted: Boolean
)

private data class CyberParticle(
    val x: Float,
    val yOffset: Float,
    val speed: Float,
    val size: Float,
    val trail: Float,
    val huePick: Int
)

@Composable
fun AnimatedLiquidBackground(
    style: BackgroundStyle,
    palette: LiquidPalette,
    intensity: AnimationIntensity,
    batterySaver: Boolean,
    modifier: Modifier = Modifier
) {
    val effectiveStyle = if (batterySaver) BackgroundStyle.STATIC else style
    val speedFactor = intensity.speedMultiplier.coerceIn(0.4f, 1.6f)

    val snowflakes = remember {
        val rng = Random(42)
        List(46) {
            SnowFlake(
                x = rng.nextFloat(),
                yOffset = rng.nextFloat(),
                speed = 0.55f + rng.nextFloat() * 1.15f,
                radius = 1.6f + rng.nextFloat() * 4.2f,
                drift = 0.012f + rng.nextFloat() * 0.028f,
                phase = rng.nextFloat() * 6.283f,
                alpha = 0.25f + rng.nextFloat() * 0.65f
            )
        }
    }

    val stars = remember {
        val rng = Random(137)
        List(72) {
            StarPoint(
                x = rng.nextFloat(),
                y = rng.nextFloat(),
                radius = 0.8f + rng.nextFloat() * 2.4f,
                phase = rng.nextFloat() * 6.283f,
                twinkleSpeed = 1f + rng.nextFloat() * 3f,
                tinted = rng.nextFloat() > 0.68f
            )
        }
    }

    val particles = remember {
        val rng = Random(99)
        List(42) {
            CyberParticle(
                x = rng.nextFloat(),
                yOffset = rng.nextFloat(),
                speed = 0.45f + rng.nextFloat() * 1.2f,
                size = 1.6f + rng.nextFloat() * 3.0f,
                trail = 24f + rng.nextFloat() * 64f,
                huePick = rng.nextInt(3)
            )
        }
    }

    val baseBg = Brush.verticalGradient(
        colors = listOf(
            palette.background,
            palette.deepTint.copy(alpha = 0.92f),
            palette.backgroundDeep
        )
    )

    if (effectiveStyle == BackgroundStyle.STATIC) {
        Canvas(modifier = modifier.fillMaxSize().background(baseBg)) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(palette.primary.copy(alpha = 0.14f), Color.Transparent),
                    center = Offset(size.width * 0.15f, size.height * 0.1f),
                    radius = size.maxDimension * 0.55f
                ),
                radius = size.maxDimension * 0.55f,
                center = Offset(size.width * 0.15f, size.height * 0.1f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(palette.secondary.copy(alpha = 0.10f), Color.Transparent),
                    center = Offset(size.width * 0.88f, size.height * 0.85f),
                    radius = size.maxDimension * 0.5f
                ),
                radius = size.maxDimension * 0.5f,
                center = Offset(size.width * 0.88f, size.height * 0.85f)
            )
        }
        return
    }

    val durationMs = (24000f / speedFactor).toInt().coerceIn(11000, 48000)
    val infiniteTransition = rememberInfiniteTransition(label = "liquid_bg")
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bg_progress"
    )
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = (9000f / speedFactor).toInt().coerceIn(4500, 16000), easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bg_pulse"
    )

    Canvas(modifier = modifier.fillMaxSize().background(baseBg)) {
        val w = size.width
        val h = size.height
        val t = progress * 2f * PI.toFloat()

        when (effectiveStyle) {
            BackgroundStyle.AURORA -> {
                val orb1 = Offset(w * (0.22f + 0.16f * sin(t)), h * (0.2f + 0.1f * cos(t)))
                val orb2 = Offset(w * (0.8f - 0.18f * cos(t * 0.9f)), h * (0.48f + 0.16f * sin(t)))
                val orb3 = Offset(w * (0.35f + 0.2f * sin(t * 0.7f + 1.4f)), h * (0.82f - 0.1f * cos(t)))

                val r1 = size.maxDimension * (0.46f + 0.06f * pulse)
                val r2 = size.maxDimension * (0.42f + 0.08f * (1f - pulse))
                val r3 = size.maxDimension * (0.38f + 0.06f * pulse)

                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(palette.primary.copy(alpha = 0.28f), palette.primary.copy(alpha = 0.07f), Color.Transparent),
                        center = orb1,
                        radius = r1
                    ),
                    radius = r1,
                    center = orb1
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(palette.secondary.copy(alpha = 0.24f), palette.secondary.copy(alpha = 0.05f), Color.Transparent),
                        center = orb2,
                        radius = r2
                    ),
                    radius = r2,
                    center = orb2
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(palette.tertiary.copy(alpha = 0.18f), Color.Transparent),
                        center = orb3,
                        radius = r3
                    ),
                    radius = r3,
                    center = orb3
                )
            }

            BackgroundStyle.SNOW -> {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(palette.secondary.copy(alpha = 0.18f), Color.Transparent),
                        center = Offset(w * 0.2f, h * 0.12f),
                        radius = size.maxDimension * 0.55f
                    ),
                    radius = size.maxDimension * 0.55f,
                    center = Offset(w * 0.2f, h * 0.12f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(palette.primary.copy(alpha = 0.18f), Color.Transparent),
                        center = Offset(w * 0.85f, h * 0.82f),
                        radius = size.maxDimension * 0.5f
                    ),
                    radius = size.maxDimension * 0.5f,
                    center = Offset(w * 0.85f, h * 0.82f)
                )
                snowflakes.forEach { flake ->
                    val yNorm = (flake.yOffset + progress * flake.speed) % 1f
                    val xNorm = (flake.x + sin(t * flake.speed + flake.phase) * flake.drift + 1f) % 1f
                    val center = Offset(xNorm * w, yNorm * h)
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(palette.secondary.copy(alpha = flake.alpha * 0.45f), Color.Transparent),
                            center = center,
                            radius = flake.radius * 3.4f
                        ),
                        radius = flake.radius * 3.4f,
                        center = center
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = flake.alpha),
                        radius = flake.radius,
                        center = center
                    )
                }
            }

            BackgroundStyle.STARS -> {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(palette.primary.copy(alpha = 0.20f), Color.Transparent),
                        center = Offset(w * 0.5f, h * 0.34f),
                        radius = size.maxDimension * 0.62f
                    ),
                    radius = size.maxDimension * 0.62f,
                    center = Offset(w * 0.5f, h * 0.34f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(palette.secondary.copy(alpha = 0.14f), Color.Transparent),
                        center = Offset(w * 0.15f, h * 0.78f),
                        radius = size.maxDimension * 0.48f
                    ),
                    radius = size.maxDimension * 0.48f,
                    center = Offset(w * 0.15f, h * 0.78f)
                )
                stars.forEach { star ->
                    val twinkle = 0.3f + 0.7f * ((sin(t * star.twinkleSpeed + star.phase) + 1f) * 0.5f)
                    val sx = ((star.x + progress * 0.04f * (star.radius / 2f)) % 1f) * w
                    val sy = star.y * h
                    val starColor = if (star.tinted) palette.secondary else Color.White
                    if (star.radius > 2.0f) {
                        drawCircle(
                            color = starColor.copy(alpha = twinkle * 0.22f),
                            radius = star.radius * 3.5f,
                            center = Offset(sx, sy)
                        )
                    }
                    drawCircle(
                        color = starColor.copy(alpha = twinkle * 0.92f),
                        radius = star.radius,
                        center = Offset(sx, sy)
                    )
                }
                // Subtle shooting star streak
                val shootPos = (progress * 3f) % 1f
                if (shootPos < 0.25f) {
                    val p = shootPos / 0.25f
                    val startX = w * (0.1f + p * 0.78f)
                    val startY = h * (0.08f + p * 0.22f)
                    drawLine(
                        brush = Brush.linearGradient(
                            listOf(Color.Transparent, palette.secondary.copy(alpha = (1f - p) * 0.85f), Color.White.copy(alpha = 1f - p)),
                            start = Offset(startX - 95f, startY - 32f),
                            end = Offset(startX, startY)
                        ),
                        start = Offset(startX - 95f, startY - 32f),
                        end = Offset(startX, startY),
                        strokeWidth = 2.4f,
                        cap = StrokeCap.Round
                    )
                }
            }

            BackgroundStyle.PARTICLES -> {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(palette.tertiary.copy(alpha = 0.14f), Color.Transparent),
                        center = Offset(w * 0.5f, h * 0.9f),
                        radius = size.maxDimension * 0.65f
                    ),
                    radius = size.maxDimension * 0.65f,
                    center = Offset(w * 0.5f, h * 0.9f)
                )
                particles.forEach { p ->
                    val yNorm = 1f - ((p.yOffset + progress * p.speed) % 1f)
                    val px = p.x * w
                    val py = yNorm * h
                    val col = when (p.huePick) {
                        0 -> palette.primary
                        1 -> palette.secondary
                        else -> palette.tertiary
                    }
                    drawLine(
                        brush = Brush.verticalGradient(
                            listOf(col.copy(alpha = 0.68f), Color.Transparent),
                            startY = py,
                            endY = py + p.trail
                        ),
                        start = Offset(px, py),
                        end = Offset(px, py + p.trail),
                        strokeWidth = p.size * 0.75f,
                        cap = StrokeCap.Round
                    )
                    drawCircle(
                        color = col.copy(alpha = 0.25f),
                        radius = p.size * 2.8f,
                        center = Offset(px, py)
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.85f),
                        radius = p.size * 0.85f,
                        center = Offset(px, py)
                    )
                }
            }

            BackgroundStyle.STATIC -> Unit
        }
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    selected: Boolean = false,
    strongSurface: Boolean = false,
    accentColor: Color? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalLiquidPalette.current
    val activeAccent = accentColor ?: palette.primary
    val shape = RoundedCornerShape(cornerRadius)

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (onClick != null && isPressed) 0.975f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMediumLow),
        label = "glass_card_scale"
    )

    val borderTop by animateColorAsState(
        targetValue = if (selected) activeAccent.copy(alpha = 0.92f) else palette.glassBorderTop.copy(alpha = 0.42f),
        animationSpec = tween(250),
        label = "glass_border_top"
    )
    val borderBottom by animateColorAsState(
        targetValue = if (selected) palette.secondary.copy(alpha = 0.72f) else activeAccent.copy(alpha = 0.16f),
        animationSpec = tween(250),
        label = "glass_border_bottom"
    )

    val fillBrush = if (selected) {
        Brush.linearGradient(
            colors = listOf(
                activeAccent.copy(alpha = 0.24f),
                palette.glassSurfaceStrong,
                palette.secondary.copy(alpha = 0.12f)
            )
        )
    } else if (strongSurface) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xD8151E38),
                Color(0xCE0C1122)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color(0xB316203B),
                palette.glassSurface,
                Color(0x9C0A0F20)
            )
        )
    }

    val borderBrush = Brush.linearGradient(
        colors = listOf(
            borderTop,
            Color.White.copy(alpha = if (selected) 0.35f else 0.14f),
            borderBottom
        )
    )

    val clickableModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .scale(scale)
            .clip(shape)
            .background(fillBrush)
            .border(if (selected) 1.4.dp else 1.dp, borderBrush, shape)
            .drawWithContent {
                drawContent()
                // Top glass specular reflection rim
                drawLine(
                    brush = Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = if (selected) 0.34f else 0.18f),
                            Color.Transparent
                        )
                    ),
                    start = Offset(size.width * 0.12f, 1.5f),
                    end = Offset(size.width * 0.88f, 1.5f),
                    strokeWidth = 1.6f
                )
            }
            .then(clickableModifier)
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun LiquidGlowButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    isAccentSecondary: Boolean = false,
    compact: Boolean = false,
    gradientColors: List<Color>? = null
) {
    val palette = LocalLiquidPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (enabled && isPressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.52f, stiffness = Spring.StiffnessMedium),
        label = "glow_btn_scale"
    )

    val transition = rememberInfiniteTransition(label = "btn_shimmer")
    val shimmer by transition.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_pos"
    )

    val colors = gradientColors ?: if (isAccentSecondary) {
        listOf(palette.secondary, palette.primary)
    } else {
        listOf(palette.primary, palette.secondary)
    }
    val shape = CircleShape
    val height = if (compact) 40.dp else 54.dp

    Box(
        modifier = modifier
            .scale(scale)
            .height(height)
            .clip(shape)
            .background(
                brush = if (enabled) {
                    Brush.horizontalGradient(colors)
                } else {
                    Brush.horizontalGradient(listOf(Color(0x66334155), Color(0x661E293B)))
                }
            )
            .border(
                width = 1.2.dp,
                brush = Brush.horizontalGradient(
                    listOf(
                        Color.White.copy(alpha = if (enabled) 0.65f else 0.18f),
                        colors.last().copy(alpha = if (enabled) 0.9f else 0.2f),
                        Color.White.copy(alpha = if (enabled) 0.55f else 0.18f)
                    )
                ),
                shape = shape
            )
            .drawWithContent {
                drawContent()
                if (enabled) {
                    val x = shimmer * size.width
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.28f),
                                Color.Transparent
                            ),
                            start = Offset(x - 110f, 0f),
                            end = Offset(x + 90f, size.height)
                        )
                    )
                }
            }
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = if (compact) 16.dp else 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (enabled) Color(0xFF04070E) else palette.textMuted,
                    modifier = Modifier.size(if (compact) 16.dp else 20.dp)
                )
                Spacer(Modifier.width(if (compact) 6.dp else 8.dp))
            }
            Text(
                text = text,
                color = if (enabled) Color(0xFF04070E) else palette.textMuted,
                fontWeight = FontWeight.ExtraBold,
                fontSize = if (compact) 12.sp else 14.sp,
                letterSpacing = if (compact) 0.2.sp else 0.6.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun GlassPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    tint: Color? = null,
    enabled: Boolean = true
) {
    val palette = LocalLiquidPalette.current
    val activeTint = tint ?: palette.textPrimary
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (enabled && isPressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium),
        label = "pill_btn_scale"
    )
    val shape = CircleShape

    Box(
        modifier = modifier
            .scale(scale)
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    listOf(
                        Color(0xB817213B),
                        activeTint.copy(alpha = 0.14f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(
                    listOf(Color.White.copy(alpha = 0.28f), activeTint.copy(alpha = 0.45f))
                ),
                shape = shape
            )
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 13.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (enabled) activeTint else palette.textMuted,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(6.dp))
            }
            Text(
                text = text,
                color = if (enabled) palette.textPrimary else palette.textMuted,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun StatusPill(
    text: String,
    color: Color,
    pulsing: Boolean = false,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "status_pulse")
    val dotAlpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "dot_alpha"
    )
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(color.copy(alpha = 0.14f))
            .border(1.dp, color.copy(alpha = 0.45f), CircleShape)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = if (pulsing) dotAlpha else 1f))
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = text,
            color = color,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun LiquidProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 10.dp,
    animatedShimmer: Boolean = true
) {
    val palette = LocalLiquidPalette.current
    val clamped = progress.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = clamped,
        animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
        label = "liquid_progress"
    )
    val transition = rememberInfiniteTransition(label = "progress_flow")
    val flow by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Restart),
        label = "flow"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(CircleShape)
    ) {
        val corner = CornerRadius(size.height / 2f, size.height / 2f)
        drawRoundRect(
            color = Color(0x66212C4A),
            cornerRadius = corner
        )
        if (animatedProgress > 0.01f) {
            val fillW = (size.width * animatedProgress).coerceAtLeast(size.height)
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(palette.primary, palette.secondary, palette.tertiary),
                    startX = -size.width * 0.4f + flow * size.width * 0.8f,
                    endX = fillW + size.width * 0.4f
                ),
                size = Size(fillW, size.height),
                cornerRadius = corner
            )
            if (animatedShimmer) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.72f),
                    radius = size.height * 0.55f,
                    center = Offset((fillW - size.height * 0.45f).coerceAtLeast(size.height * 0.5f), size.height / 2f)
                )
            }
        }
    }
}

@Composable
fun LiquidGlassLogo(
    size: Dp = 44.dp,
    animated: Boolean = true,
    modifier: Modifier = Modifier
) {
    val palette = LocalLiquidPalette.current
    val pulse = if (animated) {
        val transition = rememberInfiniteTransition(label = "logo_pulse")
        val p by transition.animateFloat(
            initialValue = 0.75f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(tween(2200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "logo_glow"
        )
        p
    } else 0.9f

    Canvas(modifier = modifier.size(size)) {
        val s = this.size.minDimension
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f

        // Outer glow halo
        drawCircle(
            brush = Brush.radialGradient(
                listOf(palette.primary.copy(alpha = 0.32f * pulse), palette.secondary.copy(alpha = 0.14f * pulse), Color.Transparent),
                center = Offset(cx, cy),
                radius = s * 0.56f
            ),
            radius = s * 0.56f,
            center = Offset(cx, cy)
        )

        // Hexagon dark glass shield
        val hex = Path().apply {
            for (i in 0 until 6) {
                val angle = (i * 60f - 90f) * (PI / 180.0)
                val r = s * 0.44f
                val x = cx + (r * cos(angle)).toFloat()
                val y = cy + (r * sin(angle)).toFloat()
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }
        drawPath(
            path = hex,
            brush = Brush.linearGradient(
                listOf(Color(0xEE141E3B), Color(0xEE080C18))
            )
        )
        drawPath(
            path = hex,
            brush = Brush.linearGradient(
                listOf(palette.secondary.copy(alpha = 0.92f), palette.primary.copy(alpha = 0.92f))
            ),
            style = Stroke(width = s * 0.042f)
        )

        // Left M pillar + blade
        val leftBlade = Path().apply {
            moveTo(cx - s * 0.21f, cy + s * 0.18f)
            lineTo(cx - s * 0.21f, cy - s * 0.17f)
            lineTo(cx - s * 0.10f, cy - s * 0.17f)
            lineTo(cx, cy + s * 0.03f)
            lineTo(cx, cy + s * 0.14f)
            lineTo(cx - s * 0.12f, cy - s * 0.07f)
            lineTo(cx - s * 0.12f, cy + s * 0.18f)
            close()
        }
        drawPath(
            path = leftBlade,
            brush = Brush.linearGradient(
                listOf(palette.secondary, palette.primary),
                start = Offset(cx - s * 0.21f, cy - s * 0.17f),
                end = Offset(cx, cy + s * 0.18f)
            )
        )

        // Right M pillar + blade
        val rightBlade = Path().apply {
            moveTo(cx + s * 0.21f, cy + s * 0.18f)
            lineTo(cx + s * 0.21f, cy - s * 0.17f)
            lineTo(cx + s * 0.10f, cy - s * 0.17f)
            lineTo(cx, cy + s * 0.03f)
            lineTo(cx, cy + s * 0.14f)
            lineTo(cx + s * 0.12f, cy - s * 0.07f)
            lineTo(cx + s * 0.12f, cy + s * 0.18f)
            close()
        }
        drawPath(
            path = rightBlade,
            brush = Brush.linearGradient(
                listOf(palette.primary, palette.secondary),
                start = Offset(cx + s * 0.21f, cy - s * 0.17f),
                end = Offset(cx, cy + s * 0.18f)
            )
        )

        // AI Spark Diamond
        val spark = Path().apply {
            moveTo(cx, cy + s * 0.13f)
            lineTo(cx + s * 0.048f, cy + s * 0.195f)
            lineTo(cx, cy + s * 0.26f)
            lineTo(cx - s * 0.048f, cy + s * 0.195f)
            close()
        }
        drawPath(path = spark, color = Color.White)
    }
}
