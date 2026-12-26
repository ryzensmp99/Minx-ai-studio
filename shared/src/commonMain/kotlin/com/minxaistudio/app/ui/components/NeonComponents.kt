package com.minxaistudio.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.minxaistudio.app.theme.MinxNeonTheme

/**
 * 60fps Micro-interaction clickable modifier:
 * Spring press-scale + neon ripple without sound.
 */
@Composable
fun Modifier.neonSpringClick(
    enabled: Boolean = true,
    scaleDown: Float = 0.95f,
    onClick: () -> Unit
): Modifier {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) scaleDown else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 600f),
        label = "springScale"
    )

    return this
        .scale(scale)
        .clickable(
            interactionSource = interactionSource,
            indication = ripple(bounded = true, color = MinxNeonTheme.colors.primary),
            enabled = enabled,
            onClick = onClick
        )
}

/**
 * Pulsing neon border modifier
 */
@Composable
fun Modifier.pulsingNeonBorder(
    shape: Shape = RoundedCornerShape(14.dp),
    pulseColor: Color = MinxNeonTheme.colors.primary
): Modifier {
    val infinite = rememberInfiniteTransition(label = "pulseBorder")
    val glowAlpha by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )

    return this
        .shadow(
            elevation = 12.dp * glowAlpha,
            shape = shape,
            spotColor = pulseColor.copy(alpha = glowAlpha),
            ambientColor = pulseColor.copy(alpha = glowAlpha * 0.5f)
        )
        .border(
            width = 1.8.dp,
            color = pulseColor.copy(alpha = glowAlpha.coerceIn(0.4f, 1.0f)),
            shape = shape
        )
}

/**
 * Shimmering progress bar for 60fps live monitoring
 */
@Composable
fun ShimmeringNeonProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 8.dp
) {
    val neon = MinxNeonTheme.colors
    val infinite = rememberInfiniteTransition(label = "shimmer")
    val shimmerOffset by infinite.animateFloat(
        initialValue = -300f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerOffset"
    )

    val shimmerBrush = Brush.linearGradient(
        colors = listOf(
            neon.primary.copy(alpha = 0.75f),
            neon.secondary,
            Color.White.copy(alpha = 0.9f),
            neon.secondary,
            neon.primary.copy(alpha = 0.75f)
        ),
        start = Offset(shimmerOffset, 0f),
        end = Offset(shimmerOffset + 350f, 0f)
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(height / 2))
            .background(Color(0xFF141A29))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction = progress.coerceIn(0f, 1f))
                .height(height)
                .clip(RoundedCornerShape(height / 2))
                .background(shimmerBrush)
        )
    }
}
