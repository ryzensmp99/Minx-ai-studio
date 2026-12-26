package com.minxaistudio.app.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

enum class MinxThemePreset(
    val id: String,
    val displayName: String,
    val tagline: String,
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val border: Color,
    val primaryNeon: Color,
    val secondaryNeon: Color,
    val accentSuccess: Color,
    val accentWarning: Color,
    val accentError: Color,
    val textPrimary: Color,
    val textSecondary: Color
) {
    OBSIDIAN_NEON(
        id = "obsidian_neon",
        displayName = "Obsidian Neon",
        tagline = "Deep cyber black with electric cyan & violet",
        background = Color(0xFF07090F),
        surface = Color(0xFF0E131F),
        surfaceElevated = Color(0xFF151C2E),
        border = Color(0xFF23304C),
        primaryNeon = Color(0xFF00F0FF),
        secondaryNeon = Color(0xFF9D4EDD),
        accentSuccess = Color(0xFF00F5A0),
        accentWarning = Color(0xFFFFC857),
        accentError = Color(0xFFFF4D6D),
        textPrimary = Color(0xFFF3F7FF),
        textSecondary = Color(0xFF94A3B8)
    ),
    CYBER_CRIMSON(
        id = "cyber_crimson",
        displayName = "Cyber Crimson",
        tagline = "Stealth carbon with razor crimson & cyan",
        background = Color(0xFF09070B),
        surface = Color(0xFF140E18),
        surfaceElevated = Color(0xFF1E1624),
        border = Color(0xFF392642),
        primaryNeon = Color(0xFFFF2A6D),
        secondaryNeon = Color(0xFF05D9E8),
        accentSuccess = Color(0xFF00F5A0),
        accentWarning = Color(0xFFFF9E00),
        accentError = Color(0xFFFF5964),
        textPrimary = Color(0xFFF9F5FF),
        textSecondary = Color(0xFFA89BB5)
    ),
    EMERALD_MATRIX(
        id = "emerald_matrix",
        displayName = "Emerald Matrix",
        tagline = "Terminal dark with phosphor green & teal",
        background = Color(0xFF050B08),
        surface = Color(0xFF0B1711),
        surfaceElevated = Color(0xFF12231A),
        border = Color(0xFF1E3C2D),
        primaryNeon = Color(0xFF00FF88),
        secondaryNeon = Color(0xFF00D4AA),
        accentSuccess = Color(0xFF80FF72),
        accentWarning = Color(0xFFF9C74F),
        accentError = Color(0xFFFF5964),
        textPrimary = Color(0xFFECFFF5),
        textSecondary = Color(0xFF88B09A)
    ),
    SOLAR_SLATE(
        id = "solar_slate",
        displayName = "Solar Slate",
        tagline = "Graphite studio with hyper blue & aurora purple",
        background = Color(0xFF0D1117),
        surface = Color(0xFF161B22),
        surfaceElevated = Color(0xFF1F2630),
        border = Color(0xFF30363D),
        primaryNeon = Color(0xFF58A6FF),
        secondaryNeon = Color(0xFFBC8CFF),
        accentSuccess = Color(0xFF3FB950),
        accentWarning = Color(0xFFD29922),
        accentError = Color(0xFFF85149),
        textPrimary = Color(0xFFF0F6FC),
        textSecondary = Color(0xFF8B949E)
    );

    companion object {
        fun fromId(id: String): MinxThemePreset =
            entries.firstOrNull { it.id == id } ?: OBSIDIAN_NEON
    }
}

val LocalMinxTheme = staticCompositionLocalOf { MinxThemePreset.OBSIDIAN_NEON }

private val MinxTypography = Typography(
    headlineMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        letterSpacing = (-0.5).sp
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 19.sp,
        letterSpacing = 0.sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        letterSpacing = 0.2.sp
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        letterSpacing = 0.4.sp
    )
)

@Composable
fun MinxStudioTheme(
    preset: MinxThemePreset,
    content: @Composable () -> Unit
) {
    val colorScheme = darkColorScheme(
        primary = preset.primaryNeon,
        onPrimary = preset.background,
        secondary = preset.secondaryNeon,
        onSecondary = preset.background,
        tertiary = preset.accentSuccess,
        background = preset.background,
        onBackground = preset.textPrimary,
        surface = preset.surface,
        onSurface = preset.textPrimary,
        surfaceVariant = preset.surfaceElevated,
        onSurfaceVariant = preset.textSecondary,
        outline = preset.border,
        error = preset.accentError
    )

    CompositionLocalProvider(LocalMinxTheme provides preset) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = MinxTypography,
            content = content
        )
    }
}
