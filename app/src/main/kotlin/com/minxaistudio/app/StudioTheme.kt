package com.minxaistudio.app

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

val GlassTextPrimary = Color(0xFFF4F8FF)
val GlassTextSecondary = Color(0xFF9FB0CC)
val GlassCardSurface = Color(0xCC0D1428)
val GlassCardSurfaceDeep = Color(0xE0090F20)

@Composable
fun LiquidBackground(
    settings: StudioSettingsState,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "liquid_bg")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 11000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bg_drift"
    )

    val accent = settings.accentColor
    val secondary = settings.secondaryColor
    val buttonColor = settings.liquidButtonColor
    val topBg = settings.bgTopColor
    val bottomBg = settings.bgBottomColor
    val glow = settings.glowIntensity.coerceIn(0.25f, 1f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(topBg, bottomBg, Color(0xFF040710))
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val orb1 = Offset(w * (0.18f + 0.16f * drift), h * (0.14f + 0.08f * drift))
            val orb2 = Offset(w * (0.85f - 0.18f * drift), h * (0.36f + 0.12f * (1f - drift)))
            val orb3 = Offset(w * (0.42f + 0.22f * (1f - drift)), h * (0.84f - 0.08f * drift))

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accent.copy(alpha = 0.24f * glow), Color.Transparent),
                    center = orb1,
                    radius = w * 0.72f
                ),
                radius = w * 0.72f,
                center = orb1
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(secondary.copy(alpha = 0.22f * glow), Color.Transparent),
                    center = orb2,
                    radius = w * 0.68f
                ),
                radius = w * 0.68f,
                center = orb2
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(buttonColor.copy(alpha = 0.20f * glow), Color.Transparent),
                    center = orb3,
                    radius = w * 0.75f
                ),
                radius = w * 0.75f,
                center = orb3
            )
        }
    }
}

@Composable
fun MinxLogoEmblem(
    settings: StudioSettingsState,
    size: Dp = 64.dp,
    modifier: Modifier = Modifier
) {
    val accent = settings.accentColor
    val secondary = settings.secondaryColor
    val btn = settings.liquidButtonColor

    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val r = minOf(cx, cy) * 0.90f

        val hex = Path()
        for (i in 0 until 6) {
            val angle = (PI / 3.0 * i - PI / 2.0)
            val px = cx + (r * cos(angle)).toFloat()
            val py = cy + (r * sin(angle)).toFloat()
            if (i == 0) hex.moveTo(px, py) else hex.lineTo(px, py)
        }
        hex.close()

        drawPath(
            path = hex,
            brush = Brush.linearGradient(listOf(Color(0xFF0A1124), Color(0xFF171338)))
        )
        drawPath(
            path = hex,
            brush = Brush.linearGradient(listOf(accent, secondary, btn)),
            style = Stroke(width = size.toPx() * 0.055f, join = StrokeJoin.Round)
        )

        val mPath = Path().apply {
            moveTo(cx - r * 0.44f, cy + r * 0.34f)
            lineTo(cx - r * 0.44f, cy - r * 0.32f)
            lineTo(cx, cy + r * 0.14f)
            lineTo(cx + r * 0.44f, cy - r * 0.32f)
            lineTo(cx + r * 0.44f, cy + r * 0.34f)
        }
        drawPath(
            path = mPath,
            brush = Brush.linearGradient(listOf(accent, Color.White, secondary)),
            style = Stroke(
                width = size.toPx() * 0.10f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
        drawCircle(
            color = accent,
            radius = r * 0.10f,
            center = Offset(cx, cy - r * 0.46f)
        )
    }
}

@Composable
fun AnimatedSplashScreen(
    visible: Boolean,
    settings: StudioSettingsState,
    onDismiss: () -> Unit
) {
    val pulseTransition = rememberInfiniteTransition(label = "splash_pulse")
    val glowPulse by pulseTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_pulse"
    )
    val logoScale by animateFloatAsState(
        targetValue = if (visible) 1f else 1.18f,
        animationSpec = tween(480, easing = FastOutSlowInEasing),
        label = "logo_scale"
    )
    val barProgress by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(1350, easing = FastOutSlowInEasing),
        label = "bar_progress"
    )

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(260)) + scaleIn(tween(380), initialScale = 0.90f),
        exit = fadeOut(tween(420)) + scaleOut(tween(420), targetScale = 1.06f)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable { onDismiss() },
            contentAlignment = Alignment.Center
        ) {
            LiquidBackground(settings = settings)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .padding(32.dp)
                    .scale(logoScale)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Canvas(
                        modifier = Modifier
                            .size(164.dp)
                            .scale(glowPulse)
                            .alpha(0.65f)
                    ) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    settings.accentColor.copy(alpha = 0.45f),
                                    settings.secondaryColor.copy(alpha = 0.16f),
                                    Color.Transparent
                                )
                            )
                        )
                    }
                    MinxLogoEmblem(settings = settings, size = 104.dp)
                }
                Spacer(Modifier.height(22.dp))
                Text(
                    text = "MINX AI STUDIO",
                    color = GlassTextPrimary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 3.sp
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Liquid Glass Forge • Gemini Auto-Fallback",
                    color = GlassTextSecondary,
                    fontSize = 13.sp
                )
                Spacer(Modifier.height(28.dp))
                Box(
                    modifier = Modifier
                        .width(200.dp)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.12f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(barProgress.coerceIn(0.08f, 1f))
                            .height(5.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(settings.accentColor, settings.liquidButtonColor, settings.secondaryColor)
                                )
                            )
                    )
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "Tap anywhere to enter",
                    color = GlassTextSecondary.copy(alpha = 0.65f),
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
fun GlassCard(
    settings: StudioSettingsState,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    borderAlphaMultiplier: Float = 1f,
    contentPadding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val g = (settings.glowIntensity * borderAlphaMultiplier).coerceIn(0.18f, 1f)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 1.2.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        settings.accentColor.copy(alpha = 0.62f * g),
                        Color.White.copy(alpha = 0.14f),
                        settings.secondaryColor.copy(alpha = 0.50f * g)
                    )
                ),
                shape = shape
            ),
        shape = shape,
        color = GlassCardSurface,
        tonalElevation = 0.dp
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

@Composable
fun GlassSectionHeader(
    title: String,
    subtitle: String? = null,
    settings: StudioSettingsState,
    trailing: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(if (subtitle != null) 30.dp else 18.dp)
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(listOf(settings.accentColor, settings.secondaryColor))
                )
        )
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = GlassTextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    color = GlassTextSecondary,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (trailing != null) trailing()
    }
}

@Composable
fun GlassPillChip(
    label: String,
    selected: Boolean,
    settings: StudioSettingsState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(14.dp)
    val bgBrush = if (selected) {
        Brush.horizontalGradient(
            listOf(
                settings.accentColor.copy(alpha = 0.28f),
                settings.liquidButtonColor.copy(alpha = 0.34f)
            )
        )
    } else {
        SolidColor(Color.White.copy(alpha = 0.05f))
    }
    val borderBrush = if (selected) {
        Brush.horizontalGradient(listOf(settings.accentColor, settings.secondaryColor))
    } else {
        SolidColor(Color.White.copy(alpha = 0.14f))
    }
    Box(
        modifier = modifier
            .clip(shape)
            .background(bgBrush)
            .border(if (selected) 1.2.dp else 0.8.dp, borderBrush, shape)
            .clickable { onClick() }
            .padding(horizontal = 13.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) GlassTextPrimary else GlassTextSecondary,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun LiquidActionButton(
    text: String,
    settings: StudioSettingsState,
    enabled: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: @Composable (() -> Unit)? = null
) {
    val shape = RoundedCornerShape(16.dp)
    val bgBrush = if (enabled) {
        Brush.horizontalGradient(
            listOf(settings.liquidButtonColor, settings.accentColor)
        )
    } else {
        SolidColor(Color.White.copy(alpha = 0.10f))
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(shape)
            .background(bgBrush)
            .border(
                width = 1.dp,
                color = if (enabled) Color.White.copy(alpha = 0.32f) else Color.White.copy(alpha = 0.10f),
                shape = shape
            )
            .clickable(enabled = enabled) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                leadingIcon()
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = text,
                color = if (enabled) Color.White else GlassTextSecondary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.3.sp
            )
        }
    }
}

@Composable
fun GlassInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    settings: StudioSettingsState,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else 6,
    isSecret: Boolean = false,
    monospace: Boolean = false,
    trailing: @Composable (() -> Unit)? = null
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(14.dp)
    val borderBrush = if (focused) {
        Brush.horizontalGradient(listOf(settings.accentColor, settings.secondaryColor))
    } else {
        SolidColor(Color.White.copy(alpha = 0.14f))
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color(0xFF070C1A).copy(alpha = 0.85f))
            .border(if (focused) 1.3.dp else 0.9.dp, borderBrush, shape)
            .padding(horizontal = 13.dp, vertical = if (singleLine) 11.dp else 12.dp),
        verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top
    ) {
        Box(modifier = Modifier.weight(1f)) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    color = GlassTextSecondary.copy(alpha = 0.55f),
                    fontSize = 13.sp
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = singleLine,
                minLines = minLines,
                maxLines = maxLines,
                cursorBrush = SolidColor(settings.accentColor),
                visualTransformation = if (isSecret) PasswordVisualTransformation() else VisualTransformation.None,
                textStyle = TextStyle(
                    color = GlassTextPrimary,
                    fontSize = 13.sp,
                    fontFamily = if (monospace) FontFamily.Monospace else FontFamily.Default
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { focused = it.isFocused }
            )
        }
        if (trailing != null) {
            Spacer(Modifier.width(6.dp))
            trailing()
        }
    }
}

@Composable
fun GlassSelectorField(
    label: String,
    selectedValue: String,
    options: List<String>,
    settings: StudioSettingsState,
    onSelect: (String) -> Unit,
    valueFormatter: (String) -> String = { it }
) {
    var showDialog by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(14.dp)

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            color = GlassTextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(Modifier.height(5.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(Color(0xFF070C1A).copy(alpha = 0.85f))
                .border(0.9.dp, Color.White.copy(alpha = 0.16f), shape)
                .clickable { showDialog = true }
                .padding(horizontal = 13.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = valueFormatter(selectedValue),
                color = GlassTextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = "Select",
                tint = settings.accentColor,
                modifier = Modifier.size(20.dp)
            )
        }
    }

    if (showDialog) {
        Dialog(
            onDismissRequest = { showDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            GlassCard(
                settings = settings,
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .padding(vertical = 24.dp),
                contentPadding = 16.dp
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = label,
                        color = GlassTextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { showDialog = false }, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = GlassTextSecondary)
                    }
                }
                Spacer(Modifier.height(10.dp))
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(minOf((options.size * 48).dp, 360.dp)),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(options) { item ->
                        val isSelected = item == selectedValue
                        val rowShape = RoundedCornerShape(12.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(rowShape)
                                .background(
                                    if (isSelected) settings.accentColor.copy(alpha = 0.20f)
                                    else Color.White.copy(alpha = 0.04f)
                                )
                                .border(
                                    BorderStroke(
                                        0.9.dp,
                                        if (isSelected) settings.accentColor.copy(alpha = 0.75f)
                                        else Color.White.copy(alpha = 0.08f)
                                    ),
                                    rowShape
                                )
                                .clickable {
                                    onSelect(item)
                                    showDialog = false
                                }
                                .padding(horizontal = 13.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = valueFormatter(item),
                                color = if (isSelected) GlassTextPrimary else GlassTextSecondary,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.weight(1f)
                            )
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Selected",
                                    tint = settings.accentColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ScrollableChipRow(
    items: List<String>,
    selected: String,
    settings: StudioSettingsState,
    onSelect: (String) -> Unit,
    labelFor: (String) -> String = { it }
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items.forEach { item ->
            GlassPillChip(
                label = labelFor(item),
                selected = item == selected,
                settings = settings,
                onClick = { onSelect(item) }
            )
        }
    }
}
