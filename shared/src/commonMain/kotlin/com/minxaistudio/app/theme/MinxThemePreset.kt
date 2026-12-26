package com.minxaistudio.app.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

enum class MinxThemePreset(
    val id: String,
    val displayName: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val glowColor: Color,
    val surfaceColor: Color = Color(0xFF0F1422),
    val backgroundColor: Color = Color(0xFF07090F),
    val tagline: String = displayName,
    val background: Color = backgroundColor,
    val surface: Color = surfaceColor,
    val surfaceElevated: Color = Color(0xFF161D31),
    val border: Color = Color(0x33FFFFFF),
    val primaryNeon: Color = primaryColor,
    val secondaryNeon: Color = secondaryColor,
    val accentSuccess: Color = Color(0xFF10B981),
    val accentWarning: Color = Color(0xFFF59E0B),
    val accentError: Color = Color(0xFFEF4444),
    val textPrimary: Color = Color(0xFFF8FAFC),
    val textSecondary: Color = Color(0xFF94A3B8)
) {
    NEON_PURPLE(
        id = "neon_purple",
        displayName = "Neon Purple",
        primaryColor = Color(0xFFA855F7),
        secondaryColor = Color(0xFFC084FC),
        glowColor = Color(0xFF9333EA)
    ),
    NEON_PINK(
        id = "neon_pink",
        displayName = "Neon Pink",
        primaryColor = Color(0xFFFF2A85),
        secondaryColor = Color(0xFFFF69B4),
        glowColor = Color(0xFFFF007F)
    ),
    CYBER_CYAN(
        id = "cyber_cyan",
        displayName = "Cyber Cyan",
        primaryColor = Color(0xFF00F0FF),
        secondaryColor = Color(0xFF38BDF8),
        glowColor = Color(0xFF0284C7)
    ),
    EMERALD_GREEN(
        id = "emerald_green",
        displayName = "Emerald Green",
        primaryColor = Color(0xFF10B981),
        secondaryColor = Color(0xFF34D399),
        glowColor = Color(0xFF059669)
    ),
    SUNSET_ORANGE(
        id = "sunset_orange",
        displayName = "Sunset Orange",
        primaryColor = Color(0xFFFF7A00),
        secondaryColor = Color(0xFFFB923C),
        glowColor = Color(0xFFEA580C)
    );

    companion object {
        fun fromId(id: String): MinxThemePreset {
            return entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: NEON_PURPLE
        }
    }
}

data class NeonPalette(
    val primary: Color,
    val secondary: Color,
    val glow: Color,
    val surface: Color,
    val background: Color,
    val cardBorder: Color = Color(0x33FFFFFF),
    val terminalBg: Color = Color(0xFF05070B),
    val textPrimary: Color = Color(0xFFF8FAFC),
    val textSecondary: Color = Color(0xFF94A3B8)
)

val LocalNeonPalette = staticCompositionLocalOf {
    NeonPalette(
        primary = MinxThemePreset.NEON_PURPLE.primaryColor,
        secondary = MinxThemePreset.NEON_PURPLE.secondaryColor,
        glow = MinxThemePreset.NEON_PURPLE.glowColor,
        surface = MinxThemePreset.NEON_PURPLE.surfaceColor,
        background = MinxThemePreset.NEON_PURPLE.backgroundColor
    )
}

object MinxNeonTheme {
    val colors: NeonPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalNeonPalette.current
}

@Composable
fun MinxStudioTheme(
    preset: MinxThemePreset,
    content: @Composable () -> Unit
) {
    val animPrimary = animateColorAsState(preset.primaryColor, tween(400), label = "primary").value
    val animSecondary = animateColorAsState(preset.secondaryColor, tween(400), label = "secondary").value
    val animGlow = animateColorAsState(preset.glowColor, tween(400), label = "glow").value

    val palette = NeonPalette(
        primary = animPrimary,
        secondary = animSecondary,
        glow = animGlow,
        surface = preset.surfaceColor,
        background = preset.backgroundColor
    )

    val materialScheme = darkColorScheme(
        primary = animPrimary,
        secondary = animSecondary,
        background = preset.backgroundColor,
        surface = preset.surfaceColor,
        onPrimary = Color.White,
        onSecondary = Color.White,
        onBackground = Color(0xFFF8FAFC),
        onSurface = Color(0xFFF8FAFC)
    )

    CompositionLocalProvider(LocalNeonPalette provides palette) {
        MaterialTheme(
            colorScheme = materialScheme,
            content = content
        )
    }
}
