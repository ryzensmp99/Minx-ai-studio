package com.minxaistudio.app

import androidx.compose.ui.graphics.Color
import java.util.UUID

enum class ApiProvider(val id: String, val label: String, val defaultBaseUrl: String) {
    GEMINI("gemini", "Gemini", "https://generativelanguage.googleapis.com/v1beta"),
    OPENROUTER("openrouter", "OpenRouter", "https://openrouter.ai/api/v1"),
    CUSTOM("custom", "Custom OpenAI", "https://api.openai.com/v1");

    companion object {
        fun fromId(raw: String?): ApiProvider {
            val clean = raw?.trim()?.lowercase().orEmpty()
            return entries.firstOrNull { it.id == clean || it.name.equals(clean, ignoreCase = true) }
                ?: GEMINI
        }
    }
}

object GeminiModels {
    const val DEFAULT_MODEL = ""

    fun normalizeId(modelId: String): String = modelId.trim().removePrefix("models/")

    fun displayLabel(modelId: String): String {
        val clean = normalizeId(modelId)
        return if (clean.isBlank()) "No Model" else clean
    }

    /**
     * Keeps all discovered models visible in Models Box (including Carbon/Argon)
     * so the user can manually reorder or delete them.
     */
    fun isArgonExcluded(modelId: String): Boolean = false

    fun isCarbonModel(modelId: String): Boolean {
        val lower = normalizeId(modelId).lowercase()
        return lower.contains("carbon")
    }

    fun filterFallbackModels(models: List<String>): List<String> {
        return models
            .map { normalizeId(it) }
            .filter { it.isNotBlank() && !isArgonExcluded(it) }
            .distinctBy { it.lowercase() }
    }

    fun buildOrderedList(
        discoveredModels: List<String>,
        customOrder: List<String> = emptyList(),
        deletedModels: List<String> = emptyList()
    ): List<String> {
        val deletedSet = deletedModels.map { normalizeId(it).lowercase() }.toSet()
        val available = LinkedHashMap<String, String>()

        discoveredModels
            .map { normalizeId(it) }
            .filter { it.isNotBlank() && !isArgonExcluded(it) }
            .forEach { m ->
                val key = m.lowercase()
                if (key !in deletedSet && !available.containsKey(key)) {
                    available[key] = m
                }
            }

        val ordered = LinkedHashSet<String>()

        customOrder
            .map { normalizeId(it) }
            .filter { it.isNotBlank() && !isArgonExcluded(it) }
            .forEach { m ->
                val key = m.lowercase()
                if (key !in deletedSet && available.containsKey(key)) {
                    ordered.add(available.getValue(key))
                }
            }

        available.values.forEach { m ->
            if (ordered.none { it.equals(m, ignoreCase = true) }) {
                ordered.add(m)
            }
        }

        return ordered.toList()
    }

    fun buildFallbackChain(
        selectedModel: String,
        smartFallbackEnabled: Boolean,
        orderedModels: List<String>,
        deletedModels: List<String> = emptyList(),
        maxAttempts: Int = 7
    ): List<String> {
        val limit = maxAttempts.coerceIn(1, 100)
        val deletedSet = deletedModels.map { normalizeId(it).lowercase() }.toSet()
        val cleanSelected = normalizeId(selectedModel)

        val validOrdered = filterFallbackModels(orderedModels)
            .filter { it.lowercase() !in deletedSet }

        if (validOrdered.isEmpty()) return emptyList()

        if (!smartFallbackEnabled) {
            val chosen = validOrdered.firstOrNull { it.equals(cleanSelected, ignoreCase = true) }
                ?: validOrdered.first()
            return listOf(chosen)
        }

        val chain = LinkedHashSet<String>()
        val selectedMatch = validOrdered.firstOrNull { it.equals(cleanSelected, ignoreCase = true) }
        if (selectedMatch != null) {
            chain.add(selectedMatch)
        }
        validOrdered.forEach { model ->
            if (chain.size < limit) {
                chain.add(model)
            }
        }
        return chain.toList().take(limit)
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
    val editingProjectId: String? = null,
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
    val repoUrl: String = "",
    val lastBuildError: String = ""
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

enum class AttemptStatus {
    PENDING,
    RUNNING,
    SUCCESS,
    FAILED
}

data class AttemptTrackerItem(
    val attemptNumber: Int,
    val model: String,
    val status: AttemptStatus = AttemptStatus.PENDING,
    val detail: String = ""
)

data class ApiKeyEntry(
    val id: String = UUID.randomUUID().toString(),
    val label: String = "",
    val key: String = "",
    val enabled: Boolean = true,
    val provider: ApiProvider = ApiProvider.GEMINI,
    val baseUrl: String = ApiProvider.GEMINI.defaultBaseUrl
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
        ThemePreset("cyber_void", "Cyber Void", "#00E5FF", "#6366F1", "#A855F7", "#050918", "#0D0720"),
        ThemePreset("nebula_violet", "Nebula Violet", "#C084FC", "#7C3AED", "#22D3EE", "#0A0618", "#160B2B"),
        ThemePreset("emerald_pulse", "Emerald Pulse", "#10B981", "#059669", "#06B6D4", "#04120F", "#071A1F"),
        ThemePreset("solar_amber", "Solar Amber", "#F59E0B", "#EA580C", "#EC4899", "#140A05", "#1E091A"),
        ThemePreset("aurora_rose", "Aurora Rose", "#F43F5E", "#E11D48", "#A855F7", "#15060C", "#160824"),
        ThemePreset("electric_cobalt", "Electric Cobalt", "#38BDF8", "#2563EB", "#818CF8", "#040A1A", "#0C1230")
    )
}

data class StudioSettingsState(
    val geminiApiKey: String = "",
    val apiKeys: List<ApiKeyEntry> = emptyList(),
    val githubPat: String = "",
    val githubUsername: String = "",
    val githubOwnerHint: String = "",
    val defaultModel: String = "",
    val smartFallbackEnabled: Boolean = true,
    val discoveredModels: List<String> = emptyList(),
    val modelOrder: List<String> = emptyList(),
    val deletedModels: List<String> = emptyList(),
    val maxAttempts: Int = 7,
    val themePresetId: String = "cyber_void",
    val accentHex: String = "#00E5FF",
    val liquidButtonHex: String = "#6366F1",
    val secondaryHex: String = "#A855F7",
    val bgTopHex: String = "#050918",
    val bgBottomHex: String = "#0D0720",
    val glowIntensity: Float = 0.80f,
    val requestTimeoutMinutes: Int = 20
) {
    val activeKeys: List<ApiKeyEntry>
        get() {
            val fromList = apiKeys.filter { it.enabled && it.key.isNotBlank() }
            if (fromList.isNotEmpty()) return fromList
            return if (geminiApiKey.isNotBlank()) {
                listOf(
                    ApiKeyEntry(
                        id = "legacy",
                        label = "Primary",
                        key = geminiApiKey.trim(),
                        enabled = true,
                        provider = ApiProvider.GEMINI,
                        baseUrl = ApiProvider.GEMINI.defaultBaseUrl
                    )
                )
            } else {
                emptyList()
            }
        }

    val effectiveModels: List<String>
        get() {
            if (activeKeys.isEmpty()) return emptyList()
            return GeminiModels.buildOrderedList(
                discoveredModels = discoveredModels,
                customOrder = modelOrder,
                deletedModels = deletedModels
            )
        }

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
