package com.minxaistudio.app

import androidx.compose.ui.graphics.Color
import java.util.UUID

object GeminiModels {
    const val DEFAULT_MODEL = "gemini-4-helium"

    val PRIORITY_MODELS: List<String> = listOf(
        "gemini-4-helium",
        "gemini-3.8-flash",
        "gemini-4-hydrogen",
        "gemini-3.5-flash-lite",
        "gemini-4-neon",
        "gemini-3.1-pro-preview",
        "gemini-2.5-pro",
        "gemini-2.5-flash",
        "gemini-2.0-flash",
        "gemini-1.5-pro"
    )

    fun displayLabel(modelId: String): String = when (modelId) {
        "gemini-4-helium" -> "#1 gemini-4-helium (Default)"
        "gemini-3.8-flash" -> "#2 gemini-3.8-flash"
        "gemini-4-hydrogen" -> "#3 gemini-4-hydrogen"
        "gemini-3.5-flash-lite" -> "#4 gemini-3.5-flash-lite"
        "gemini-4-neon" -> "#5 gemini-4-neon"
        "gemini-3.1-pro-preview" -> "#6 gemini-3.1-pro-preview"
        else -> modelId
    }

    fun buildOrderedList(extraModels: List<String> = emptyList()): List<String> {
        val merged = LinkedHashSet<String>()
        PRIORITY_MODELS.forEach { merged.add(it) }
        extraModels
            .map { it.trim().removePrefix("models/") }
            .filter { it.startsWith("gemini", ignoreCase = true) && it.isNotBlank() }
            .forEach { merged.add(it) }
        return merged.toList()
    }

    fun buildFallbackChain(
        selectedModel: String,
        smartFallbackEnabled: Boolean,
        extraModels: List<String> = emptyList()
    ): List<String> {
        val cleanSelected = selectedModel.trim().ifBlank { DEFAULT_MODEL }
        if (!smartFallbackEnabled) return listOf(cleanSelected)
        val ordered = LinkedHashSet<String>()
        ordered.add(cleanSelected)
        buildOrderedList(extraModels).forEach { ordered.add(it) }
        return ordered.toList()
    }
}

object StudioOptions {
    val MINECRAFT_VERSIONS: List<String> = listOf(
        "All Versions (1.21.1+)",
        "26.3",
        "26.2",
        "26.1",
        "1.21.11",
        "1.21.10",
        "1.21.9",
        "1.21.8",
        "1.21.7",
        "1.21.6",
        "1.21.5",
        "1.21.4",
        "1.21.3",
        "1.21.2",
        "1.21.1",
        "1.20.6",
        "1.20.4",
        "1.20.1"
    )

    val JAVA_VERSIONS: List<String> = listOf("Java 17", "Java 21", "Java 25")

    val PLUGIN_PLATFORMS: List<String> = listOf(
        "All-in-One",
        "Paper",
        "Spigot",
        "Purpur",
        "Bukkit",
        "Velocity"
    )

    val MOD_LOADERS: List<String> = listOf("Fabric", "Forge", "NeoForge", "Quilt")

    val APP_TARGETS: List<String> = listOf("Android App", "Mobile Game")

    val APP_STACKS_ANDROID: List<String> = listOf("Kotlin + Compose", "Kotlin + XML", "Offline-First App")
    val APP_STACKS_GAME: List<String> = listOf("Canvas 2D Engine", "SurfaceView Loop", "Pixel Arcade")

    val SCRIPT_TYPES: List<String> = listOf(
        "Custom Panel / Dashboard",
        "Server Setup",
        "Keepalive / Automation"
    )

    val SCRIPT_ENVS: List<String> = listOf("Ubuntu / Debian", "Pterodactyl", "Docker", "Termux")

    val LAUNCHER_EDITIONS: List<String> = listOf(
        "Standalone Launcher",
        "Custom Client Edition",
        "Modpack Launcher"
    )

    val LAUNCHER_PLATFORMS: List<String> = listOf(
        "Cross-Platform (Desktop)",
        "Android (Mobile Edition)",
        "Windows Only"
    )
}

enum class NavTab(val label: String) {
    BUILD("Build"),
    PROJECTS("Projects"),
    LIVE("Live"),
    SETTINGS("Settings")
}

enum class BuildMode(val shortLabel: String, val title: String, val subtitle: String) {
    PLUGIN("Plugin", "Minecraft Plugin", "Paper, Spigot, Purpur, Bukkit, Velocity"),
    MOD("Mod", "Minecraft Mod", "Fabric, Forge, NeoForge, Quilt"),
    APP("App", "Mobile App / Game", "Android App or Mobile Game"),
    SCRIPT("Script", "install.sh Script", "Panel, Server Setup, Keepalive"),
    LAUNCHER("Launcher", "Custom Launcher (My Edition)", "Standalone Minecraft edition builder")
}

data class BuildConfigState(
    val mode: BuildMode = BuildMode.PLUGIN,
    val projectName: String = "",
    val prompt: String = "",
    val pluginPlatform: String = "All-in-One",
    val pluginVersion: String = "All Versions (1.21.1+)",
    val pluginJava: String = "Java 21",
    val legacySupport: Boolean = true,
    val modLoader: String = "Fabric",
    val modVersion: String = "All Versions (1.21.1+)",
    val modJava: String = "Java 21",
    val appTarget: String = "Android App",
    val appStack: String = "Kotlin + Compose",
    val scriptType: String = "Custom Panel / Dashboard",
    val scriptEnv: String = "Ubuntu / Debian",
    val launcherEdition: String = "Standalone Launcher",
    val launcherPlatform: String = "Cross-Platform (Desktop)",
    val launcherVersion: String = "All Versions (1.21.1+)",
    val launcherCustomBranding: Boolean = true,
    val launcherAutoUpdater: Boolean = true,
    val launcherModManager: Boolean = true,
    val launcherDualAuth: Boolean = true
) {
    fun summaryLine(): String = when (mode) {
        BuildMode.PLUGIN -> {
            val legacy = if (legacySupport) " | Legacy/ViaVersion" else ""
            "$pluginPlatform | $pluginVersion | $pluginJava$legacy"
        }
        BuildMode.MOD -> "$modLoader | $modVersion | $modJava"
        BuildMode.APP -> "$appTarget | $appStack"
        BuildMode.SCRIPT -> "$scriptType | $scriptEnv"
        BuildMode.LAUNCHER -> {
            val flags = buildList {
                if (launcherCustomBranding) add("Branding")
                if (launcherAutoUpdater) add("Updater")
                if (launcherModManager) add("Mods")
                if (launcherDualAuth) add("Auth")
            }.joinToString(", ")
            "$launcherEdition | $launcherPlatform | $launcherVersion" + if (flags.isNotEmpty()) " | $flags" else ""
        }
    }
}

enum class LogLevel(val tag: String) {
    INFO("INFO"),
    MODEL("MODEL"),
    FALLBACK("FALLBACK"),
    SUCCESS("SUCCESS"),
    WARN("WARN"),
    ERROR("ERROR"),
    GITHUB("GITHUB")
}

data class LogEntry(
    val id: String = UUID.randomUUID().toString(),
    val timestamp: String,
    val level: LogLevel,
    val message: String
)

data class GeneratedFile(
    val path: String,
    val content: String
)

data class SavedProject(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val mode: BuildMode,
    val summary: String,
    val modelUsed: String,
    val prompt: String,
    val description: String,
    val createdAt: String,
    val files: List<GeneratedFile>,
    val githubUrl: String = ""
)

data class StudioThemePreset(
    val id: String,
    val label: String,
    val accentHex: String,
    val liquidButtonHex: String,
    val secondaryHex: String,
    val bgTopHex: String,
    val bgBottomHex: String,
    val glowIntensity: Float
)

object ThemeCatalog {
    val PRESETS: List<StudioThemePreset> = listOf(
        StudioThemePreset(
            id = "cyber_void",
            label = "Cyber Void",
            accentHex = "#00E5FF",
            liquidButtonHex = "#6366F1",
            secondaryHex = "#A855F7",
            bgTopHex = "#050918",
            bgBottomHex = "#0D0720",
            glowIntensity = 0.80f
        ),
        StudioThemePreset(
            id = "nebula_glass",
            label = "Nebula Glass",
            accentHex = "#A855F7",
            liquidButtonHex = "#EC4899",
            secondaryHex = "#22D3EE",
            bgTopHex = "#0B061B",
            bgBottomHex = "#071426",
            glowIntensity = 0.88f
        ),
        StudioThemePreset(
            id = "matrix_pulse",
            label = "Matrix Pulse",
            accentHex = "#10B981",
            liquidButtonHex = "#06B6D4",
            secondaryHex = "#34D399",
            bgTopHex = "#04110E",
            bgBottomHex = "#061420",
            glowIntensity = 0.78f
        ),
        StudioThemePreset(
            id = "aurora_rose",
            label = "Aurora Rose",
            accentHex = "#F43F5E",
            liquidButtonHex = "#A855F7",
            secondaryHex = "#FB7185",
            bgTopHex = "#160512",
            bgBottomHex = "#0A0B20",
            glowIntensity = 0.85f
        ),
        StudioThemePreset(
            id = "solar_obsidian",
            label = "Solar Neon",
            accentHex = "#F59E0B",
            liquidButtonHex = "#F43F5E",
            secondaryHex = "#FBBF24",
            bgTopHex = "#140B04",
            bgBottomHex = "#120818",
            glowIntensity = 0.82f
        ),
        StudioThemePreset(
            id = "arctic_neon",
            label = "Arctic Neon",
            accentHex = "#38BDF8",
            liquidButtonHex = "#2563EB",
            secondaryHex = "#2DD4BF",
            bgTopHex = "#040D1C",
            bgBottomHex = "#071929",
            glowIntensity = 0.75f
        )
    )

    val ACCENT_SWATCHES: List<Pair<String, String>> = listOf(
        "Cyan" to "#00E5FF",
        "Violet" to "#A855F7",
        "Emerald" to "#10B981",
        "Rose" to "#F43F5E",
        "Amber" to "#F59E0B",
        "Sky" to "#38BDF8",
        "Pink" to "#EC4899",
        "Lime" to "#84CC16"
    )

    val BUTTON_SWATCHES: List<Pair<String, String>> = listOf(
        "Indigo" to "#6366F1",
        "Cyan" to "#06B6D4",
        "Magenta" to "#D946EF",
        "Rose" to "#F43F5E",
        "Emerald" to "#059669",
        "Royal" to "#2563EB",
        "Orange" to "#EA580C",
        "Violet" to "#7C3AED"
    )

    fun parseColorSafe(hex: String, fallback: Color = Color(0xFF00E5FF)): Color = try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (_: Throwable) {
        fallback
    }
}

data class StudioSettingsState(
    val geminiApiKey: String = "",
    val githubPat: String = "",
    val githubOwnerHint: String = "",
    val defaultModel: String = GeminiModels.DEFAULT_MODEL,
    val smartFallbackEnabled: Boolean = true,
    val extraModels: List<String> = emptyList(),
    val themePresetId: String = "cyber_void",
    val accentHex: String = "#00E5FF",
    val liquidButtonHex: String = "#6366F1",
    val secondaryHex: String = "#A855F7",
    val bgTopHex: String = "#050918",
    val bgBottomHex: String = "#0D0720",
    val glowIntensity: Float = 0.80f
) {
    val accentColor: Color get() = ThemeCatalog.parseColorSafe(accentHex, Color(0xFF00E5FF))
    val liquidButtonColor: Color get() = ThemeCatalog.parseColorSafe(liquidButtonHex, Color(0xFF6366F1))
    val secondaryColor: Color get() = ThemeCatalog.parseColorSafe(secondaryHex, Color(0xFFA855F7))
    val bgTopColor: Color get() = ThemeCatalog.parseColorSafe(bgTopHex, Color(0xFF050918))
    val bgBottomColor: Color get() = ThemeCatalog.parseColorSafe(bgBottomHex, Color(0xFF0D0720))
}
