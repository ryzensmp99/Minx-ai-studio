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
        "gemini-3.1-pro-preview"
    )

    fun displayLabel(modelId: String): String = when (modelId.trim().removePrefix("models/")) {
        "gemini-4-helium" -> "#1 gemini-4-helium (Default)"
        "gemini-3.8-flash" -> "#2 gemini-3.8-flash"
        "gemini-4-hydrogen" -> "#3 gemini-4-hydrogen"
        "gemini-3.5-flash-lite" -> "#4 gemini-3.5-flash-lite"
        "gemini-4-neon" -> "#5 gemini-4-neon"
        "gemini-3.1-pro-preview" -> "#6 gemini-3.1-pro-preview"
        else -> modelId
    }

    fun priorityIndex(modelId: String): Int {
        val normalized = modelId.trim().removePrefix("models/")
        val idx = PRIORITY_MODELS.indexOfFirst { it.equals(normalized, ignoreCase = true) }
        return if (idx >= 0) idx else Int.MAX_VALUE
    }

    fun buildOrderedList(extraModels: List<String> = emptyList()): List<String> {
        val merged = LinkedHashSet<String>()
        PRIORITY_MODELS.forEach { merged.add(it) }
        extraModels
            .map { it.trim().removePrefix("models/") }
            .filter { it.startsWith("gemini", ignoreCase = true) && it.isNotBlank() }
            .forEach { candidate ->
                if (merged.none { it.equals(candidate, ignoreCase = true) }) {
                    merged.add(candidate)
                }
            }
        return merged.toList()
    }

    fun buildFallbackChain(
        selectedModel: String,
        smartFallbackEnabled: Boolean,
        extraModels: List<String> = emptyList()
    ): List<String> {
        val cleanSelected = selectedModel.trim().removePrefix("models/").ifBlank { DEFAULT_MODEL }
        if (!smartFallbackEnabled) return listOf(cleanSelected)

        val ordered = LinkedHashSet<String>()
        val normalizedExtras = extraModels
            .map { it.trim().removePrefix("models/") }
            .filter { it.startsWith("gemini", ignoreCase = true) && it.isNotBlank() }
        val isKnownSelection = PRIORITY_MODELS.any { it.equals(cleanSelected, ignoreCase = true) } ||
            normalizedExtras.any { it.equals(cleanSelected, ignoreCase = true) }

        if (isKnownSelection) {
            val canonical = PRIORITY_MODELS.firstOrNull { it.equals(cleanSelected, ignoreCase = true) }
                ?: cleanSelected
            ordered.add(canonical)
        }

        PRIORITY_MODELS.forEach { ordered.add(it) }
        normalizedExtras.forEach { candidate ->
            if (ordered.none { it.equals(candidate, ignoreCase = true) }) {
                ordered.add(candidate)
            }
        }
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
    val modLegacySupport: Boolean = true,
    val appTarget: String = "Android App",
    val appStack: String = "Kotlin + Compose",
    val scriptType: String = "Custom Panel / Dashboard",
    val scriptEnv: String = "Ubuntu / Debian",
    val launcherEdition: String = "Standalone Launcher",
    val launcherPlatform: String = "Cross-Platform (Desktop)",
    val launcherVersion: String = "All Versions (1.21.1+)",
    val launcherCustomBranding: Boolean = true,
    val launcherModManager: Boolean = true,
    val launcherAutoUpdater: Boolean = true
) {
    fun summaryLine(): String = when (mode) {
        BuildMode.PLUGIN -> "$pluginPlatform • $pluginVersion • $pluginJava"
        BuildMode.MOD -> "$modLoader • $modVersion • $modJava"
        BuildMode.APP -> "$appTarget • $appStack"
        BuildMode.SCRIPT -> "$scriptType • $scriptEnv"
        BuildMode.LAUNCHER -> "$launcherEdition • $launcherPlatform • $launcherVersion"
    }
}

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
    val createdAt: String,
    val prompt: String = "",
    val files: List<GeneratedFile> = emptyList(),
    val repoUrl: String = ""
)

enum class LogLevel(val label: String) {
    INFO("INFO"),
    MODEL("MODEL"),
    FALLBACK("FALLBACK"),
    SUCCESS("SUCCESS"),
    WARN("WARN"),
    ERROR("ERROR")
}

data class LogEntry(
    val id: String = UUID.randomUUID().toString(),
    val timestamp: String,
    val level: LogLevel,
    val message: String
)

data class ThemePreset(
    val id: String,
    val name: String,
    val accentHex: String,
    val liquidButtonHex: String,
    val secondaryHex: String,
    val bgTopHex: String,
    val bgBottomHex: String
)

object StudioThemePresets {
    val PRESETS: List<ThemePreset> = listOf(
        ThemePreset(
            id = "cyber_void",
            name = "Cyber Void",
            accentHex = "#00E5FF",
            liquidButtonHex = "#6366F1",
            secondaryHex = "#A855F7",
            bgTopHex = "#050918",
            bgBottomHex = "#0D0720"
        ),
        ThemePreset(
            id = "nebula_violet",
            name = "Nebula Violet",
            accentHex = "#C084FC",
            liquidButtonHex = "#7C3AED",
            secondaryHex = "#22D3EE",
            bgTopHex = "#0A0618",
            bgBottomHex = "#160B2B"
        ),
        ThemePreset(
            id = "emerald_pulse",
            name = "Emerald Pulse",
            accentHex = "#10B981",
            liquidButtonHex = "#059669",
            secondaryHex = "#06B6D4",
            bgTopHex = "#04120F",
            bgBottomHex = "#071A1F"
        ),
        ThemePreset(
            id = "solar_amber",
            name = "Solar Amber",
            accentHex = "#F59E0B",
            liquidButtonHex = "#EA580C",
            secondaryHex = "#EC4899",
            bgTopHex = "#140A05",
            bgBottomHex = "#1E091A"
        ),
        ThemePreset(
            id = "aurora_rose",
            name = "Aurora Rose",
            accentHex = "#F43F5E",
            liquidButtonHex = "#E11D48",
            secondaryHex = "#A855F7",
            bgTopHex = "#15060C",
            bgBottomHex = "#160824"
        ),
        ThemePreset(
            id = "electric_cobalt",
            name = "Electric Cobalt",
            accentHex = "#38BDF8",
            liquidButtonHex = "#2563EB",
            secondaryHex = "#818CF8",
            bgTopHex = "#040A1A",
            bgBottomHex = "#0C1230"
        )
    )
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
    val glowIntensity: Float = 0.80f,
    val requestTimeoutMinutes: Int = 20
) {
    val accentColor: Color get() = parseHexColor(accentHex, Color(0xFF00E5FF))
    val liquidButtonColor: Color get() = parseHexColor(liquidButtonHex, Color(0xFF6366F1))
    val secondaryColor: Color get() = parseHexColor(secondaryHex, Color(0xFFA855F7))
    val bgTopColor: Color get() = parseHexColor(bgTopHex, Color(0xFF050918))
    val bgBottomColor: Color get() = parseHexColor(bgBottomHex, Color(0xFF0D0720))
}

fun parseHexColor(hex: String, fallback: Color): Color {
    return try {
        val cleaned = hex.trim().removePrefix("#")
        val parsed = when (cleaned.length) {
            6 -> ("FF$cleaned").toLong(16)
            8 -> cleaned.toLong(16)
            else -> return fallback
        }
        Color(parsed)
    } catch (_: Throwable) {
        fallback
    }
}
