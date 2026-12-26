package com.minxaistudio.app.ui.glass

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

enum class LiquidAccentPreset(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val primary: Color,
    val secondary: Color,
    val tertiary: Color,
    val glow: Color,
    val deepTint: Color
) {
    NEON_PURPLE(
        id = "neon_purple",
        displayName = "Neon Purple",
        subtitle = "Ultraviolet + Cyan Prism",
        primary = Color(0xFFA855F7),
        secondary = Color(0xFF22D3EE),
        tertiary = Color(0xFF34D399),
        glow = Color(0xFF9333EA),
        deepTint = Color(0xFF170E2E)
    ),
    CYBER_CYAN(
        id = "cyber_cyan",
        displayName = "Cyber Cyan",
        subtitle = "Cryo Aqua + Electric Blue",
        primary = Color(0xFF00E5FF),
        secondary = Color(0xFF6366F1),
        tertiary = Color(0xFF10B981),
        glow = Color(0xFF06B6D4),
        deepTint = Color(0xFF081B2C)
    ),
    EMERALD(
        id = "emerald",
        displayName = "Emerald",
        subtitle = "Matrix Mint + Teal Glass",
        primary = Color(0xFF10B981),
        secondary = Color(0xFF22D3EE),
        tertiary = Color(0xFFA78BFA),
        glow = Color(0xFF059669),
        deepTint = Color(0xFF07211C)
    ),
    SUNSET_GOLD(
        id = "sunset_gold",
        displayName = "Sunset Gold",
        subtitle = "Solar Amber + Rose Quartz",
        primary = Color(0xFFF59E0B),
        secondary = Color(0xFFF43F5E),
        tertiary = Color(0xFFC084FC),
        glow = Color(0xFFD97706),
        deepTint = Color(0xFF261412)
    );

    companion object {
        fun fromId(id: String): LiquidAccentPreset =
            entries.firstOrNull { it.id.equals(id.trim(), ignoreCase = true) } ?: NEON_PURPLE
    }
}

enum class BackgroundStyle(
    val id: String,
    val displayName: String,
    val description: String
) {
    AURORA("aurora", "Floating Aurora", "Breathing neon liquid glass orbs"),
    SNOW("snow", "Falling Snow", "Layered glowing snowflakes drifting gently"),
    STARS("stars", "Starfield Galaxy", "Twinkling stars with nebula parallax"),
    PARTICLES("particles", "Matrix Particles", "Rising cyber energy nodes & trails"),
    STATIC("static", "Minimal Dark Glass", "Ultra-low-end battery saver backdrop");

    fun next(): BackgroundStyle {
        val list = entries
        return list[(ordinal + 1) % list.size]
    }

    companion object {
        fun fromId(id: String): BackgroundStyle =
            entries.firstOrNull { it.id.equals(id.trim(), ignoreCase = true) } ?: AURORA
    }
}

enum class AnimationIntensity(val id: String, val label: String, val speedMultiplier: Float) {
    LOW("low", "Low", 0.5f),
    NORMAL("normal", "Normal", 1.0f),
    ULTRA("ultra", "Ultra", 1.45f);

    companion object {
        fun fromId(id: String): AnimationIntensity =
            entries.firstOrNull { it.id.equals(id.trim(), ignoreCase = true) } ?: NORMAL
    }
}

@Immutable
data class LiquidPalette(
    val accent: LiquidAccentPreset,
    val background: Color = Color(0xFF05070F),
    val backgroundDeep: Color = Color(0xFF03040A),
    val glassSurface: Color = Color(0x9E0E1426),
    val glassSurfaceStrong: Color = Color(0xC9111930),
    val glassSurfaceSoft: Color = Color(0x66121A31),
    val glassBorderTop: Color = Color(0x52FFFFFF),
    val glassBorderSide: Color = Color(0x28FFFFFF),
    val textPrimary: Color = Color(0xFFF8FAFC),
    val textSecondary: Color = Color(0xFFB6C2D9),
    val textMuted: Color = Color(0xFF7D8BA6),
    val success: Color = Color(0xFF34D399),
    val info: Color = Color(0xFF38BDF8),
    val warning: Color = Color(0xFFFBBF24),
    val error: Color = Color(0xFFFB7185),
    val buildPurple: Color = Color(0xFFC084FC)
) {
    val primary: Color get() = accent.primary
    val secondary: Color get() = accent.secondary
    val tertiary: Color get() = accent.tertiary
    val glow: Color get() = accent.glow
    val deepTint: Color get() = accent.deepTint
}

val LocalLiquidPalette = compositionLocalOf {
    LiquidPalette(accent = LiquidAccentPreset.NEON_PURPLE)
}

private val LiquidTypography = Typography(
    headlineLarge = TextStyle(
        fontWeight = FontWeight.ExtraBold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.3).sp
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.1).sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        letterSpacing = 0.2.sp
    ),
    labelSmall = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        fontFamily = FontFamily.SansSerif,
        letterSpacing = 0.3.sp
    )
)

@Composable
fun LiquidGlassTheme(
    accent: LiquidAccentPreset,
    content: @Composable () -> Unit
) {
    val palette = LiquidPalette(accent = accent)
    val colorScheme = darkColorScheme(
        primary = palette.primary,
        secondary = palette.secondary,
        tertiary = palette.tertiary,
        background = palette.background,
        surface = palette.glassSurfaceStrong,
        surfaceVariant = palette.glassSurface,
        onPrimary = Color(0xFF060811),
        onSecondary = Color(0xFF060811),
        onBackground = palette.textPrimary,
        onSurface = palette.textPrimary,
        onSurfaceVariant = palette.textSecondary,
        error = palette.error,
        outline = palette.glassBorderSide
    )

    CompositionLocalProvider(LocalLiquidPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = LiquidTypography,
            content = content
        )
    }
}
