package com.minxaistudio.app.state

import androidx.compose.runtime.Immutable
import com.minxaistudio.app.storage.PlatformStorage
import com.minxaistudio.app.theme.MinxThemePreset
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class StudioTab(val label: String) {
    BUILD("Build"),
    PROJECTS("Projects"),
    LIVE("Live"),
    SETTINGS("Settings")
}

enum class BuildTarget(val title: String, val artifactExt: String) {
    ANDROID_APK("Android APK", ".apk"),
    WINDOWS_EXE("Desktop EXE", ".exe"),
    KMP_SHARED("KMP Module", ".klib"),
    MINECRAFT_PLUGIN("Paper Plugin", ".jar")
}

enum class LogLevel { INFO, SUCCESS, WARN, BUILD }

@Immutable
data class ConsoleLogEntry(
    val timestamp: String,
    val level: LogLevel,
    val tag: String,
    val message: String
)

@Immutable
data class StudioProject(
    val id: String,
    val name: String,
    val repository: String,
    val packageId: String,
    val platformSummary: String,
    val lastStatus: String,
    val isActiveWorkspace: Boolean = false
)

@Immutable
data class StudioUiState(
    val activeTab: StudioTab = StudioTab.BUILD,
    val selectedTheme: MinxThemePreset = MinxThemePreset.OBSIDIAN_NEON,
    val githubToken: String = "",
    val geminiApiKey: String = "",
    val selectedTarget: BuildTarget = BuildTarget.ANDROID_APK,
    val buildPrompt: String = "",
    val isPipelineRunning: Boolean = false,
    val lastBuildPlanSummary: String = "",
    val projects: List<StudioProject> = defaultProjects(),
    val logs: List<ConsoleLogEntry> = defaultLogs()
) {
    val isGeminiConfigured: Boolean get() = geminiApiKey.isNotBlank()
    val isGitHubConfigured: Boolean get() = githubToken.isNotBlank()
}

class StudioStateHolder(private val storage: PlatformStorage) {
    private val _state = MutableStateFlow(
        StudioUiState(
            selectedTheme = MinxThemePreset.fromId(storage.getSelectedThemeId()),
            githubToken = storage.getGitHubToken(),
            geminiApiKey = storage.getGeminiApiKey()
        )
    )
    val state: StateFlow<StudioUiState> = _state.asStateFlow()

    fun selectTab(tab: StudioTab) {
        _state.update { it.copy(activeTab = tab) }
    }

    fun selectTheme(preset: MinxThemePreset) {
        storage.setSelectedThemeId(preset.id)
        _state.update { it.copy(selectedTheme = preset) }
        appendLog(LogLevel.INFO, "THEME", "Switched theme preset to ${preset.displayName}")
    }

    fun saveGitHubToken(token: String) {
        storage.setGitHubToken(token)
        val sanitized = storage.getGitHubToken()
        _state.update { it.copy(githubToken = sanitized) }
        appendLog(
            if (sanitized.isNotBlank()) LogLevel.SUCCESS else LogLevel.WARN,
            "STORAGE",
            if (sanitized.isNotBlank()) "GitHub Token saved to persistent local storage." else "GitHub Token cleared."
        )
    }

    fun saveGeminiApiKey(key: String) {
        storage.setGeminiApiKey(key)
        val sanitized = storage.getGeminiApiKey()
        _state.update { it.copy(geminiApiKey = sanitized) }
        appendLog(
            if (sanitized.isNotBlank()) LogLevel.SUCCESS else LogLevel.WARN,
            "STORAGE",
            if (sanitized.isNotBlank()) "Gemini API Key saved to persistent local storage." else "Gemini API Key cleared."
        )
    }

    fun clearCredentials() {
        storage.clearCredentials()
        _state.update { it.copy(githubToken = "", geminiApiKey = "") }
        appendLog(LogLevel.WARN, "STORAGE", "Cleared stored API credentials.")
    }

    fun selectBuildTarget(target: BuildTarget) {
        _state.update { it.copy(selectedTarget = target) }
    }

    fun updateBuildPrompt(prompt: String) {
        _state.update { it.copy(buildPrompt = prompt) }
    }

    fun queueLocalBuildPlan() {
        val current = _state.value
        val target = current.selectedTarget
        val promptText = current.buildPrompt.trim().ifEmpty {
            "Core ${target.title} workspace architecture"
        }
        val summary = buildString {
            appendLine("Target: ${target.title} (${target.artifactExt})")
            appendLine("Package: com.minxaistudio.app")
            appendLine("Gemini Engine: ${if (current.isGeminiConfigured) "Key Loaded" else "Key Not Set (Configure in Settings)"}")
            appendLine("GitHub CI Sync: ${if (current.isGitHubConfigured) "Token Loaded" else "Token Not Set (Configure in Settings)"}")
            append("Blueprint: $promptText")
        }
        _state.update { it.copy(lastBuildPlanSummary = summary) }
        appendLog(LogLevel.BUILD, "ARCHITECT", "Prepared ${target.title} blueprint: $promptText")
    }

    fun runDiagnosticCheck() {
        val current = _state.value
        appendLog(LogLevel.BUILD, "DIAG", "Running studio environment diagnostic...")
        appendLog(
            if (current.isGeminiConfigured) LogLevel.SUCCESS else LogLevel.WARN,
            "GEMINI",
            if (current.isGeminiConfigured) "Gemini API Key present (${current.geminiApiKey.length} chars)." else "Gemini API Key missing — add in Settings."
        )
        appendLog(
            if (current.isGitHubConfigured) LogLevel.SUCCESS else LogLevel.WARN,
            "GITHUB",
            if (current.isGitHubConfigured) "GitHub PAT present (${current.githubToken.length} chars)." else "GitHub PAT missing — add in Settings."
        )
        appendLog(LogLevel.SUCCESS, "CORE", "KMP Storage & Theme engine operational.")
    }

    fun clearLogs() {
        _state.update { it.copy(logs = emptyList()) }
    }

    private fun appendLog(level: LogLevel, tag: String, message: String) {
        _state.update { current ->
            val index = current.logs.size + 1
            val stamp = "00:${(index / 60).toString().padStart(2, '0')}:${(index % 60).toString().padStart(2, '0')}"
            val entry = ConsoleLogEntry(timestamp = stamp, level = level, tag = tag, message = message)
            current.copy(logs = (current.logs + entry).takeLast(100))
        }
    }
}

private fun defaultProjects(): List<StudioProject> = listOf(
    StudioProject(
        id = "minx_ai_studio",
        name = "Minx AI Studio",
        repository = "ryzensmp99/Minx-AI-Studio",
        packageId = "com.minxaistudio.app",
        platformSummary = "Android APK • Windows EXE • KMP",
        lastStatus = "Phase 1 Core Active",
        isActiveWorkspace = true
    ),
    StudioProject(
        id = "build_engine_template",
        name = "Compose Neon Core",
        repository = "ryzensmp99/Minx-AI-Studio/shared",
        packageId = "com.minxaistudio.app.shared",
        platformSummary = "Kotlin Multiplatform UI",
        lastStatus = "Ready"
    ),
    StudioProject(
        id = "ci_pipeline_runner",
        name = "Auto-Sign APK Pipeline",
        repository = ".github/workflows/build-all.yml",
        packageId = "JDK 17 • Gradle 8.9",
        platformSummary = "CI/CD Artifact Builder",
        lastStatus = "Configured"
    )
)

private fun defaultLogs(): List<ConsoleLogEntry> = listOf(
    ConsoleLogEntry("00:00:01", LogLevel.INFO, "BOOT", "Minx AI Studio Phase 1 initialized."),
    ConsoleLogEntry("00:00:02", LogLevel.SUCCESS, "STORAGE", "PlatformStorage mounted locally."),
    ConsoleLogEntry("00:00:03", LogLevel.BUILD, "KMP", "Shared Compose UI bound to com.minxaistudio.app.")
)
