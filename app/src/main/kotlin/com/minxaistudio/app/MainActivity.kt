package com.minxaistudio.app

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.util.Log
import android.view.ViewGroup
import android.widget.Button as AndroidButton
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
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
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

private const val TAG = "MinxAIStudio"
private const val PREFS_NAME = "minx_ai_studio_prefs"
private const val KEY_GEMINI_API = "gemini_api_key"
private const val KEY_GITHUB_TOKEN = "github_token"
private const val KEY_GITHUB_OWNER = "github_owner"
private const val KEY_GEMINI_MODEL = "gemini_model"
private const val KEY_AUTO_FALLBACK = "auto_fallback_enabled"
private const val KEY_PROJECTS_JSON = "saved_projects_json"
private const val KEY_THEME_PRESET = "theme_preset_id"
private const val KEY_PRIMARY_ACCENT = "primary_accent_hex"
private const val KEY_LIQUID_BUTTON_COLOR = "liquid_button_hex"
private const val KEY_ANIMATIONS_ENABLED = "liquid_animations_enabled"
private const val DEFAULT_GEMINI_MODEL = "gemini-4-helium"
private const val DEFAULT_PRIMARY_HEX = "#00E5FF"
private const val DEFAULT_LIQUID_HEX = "#6366F1"

private val crashHandlerInstalled = AtomicBoolean(false)
private val lastCrashHandledAt = AtomicLong(0L)

// ---------------------------------------------------------------------------
// Data Models & Presets
// ---------------------------------------------------------------------------

enum class StudioTab(val label: String, val icon: ImageVector) {
    BUILD("Build", Icons.Default.AutoAwesome),
    PROJECTS("Projects", Icons.Default.Folder),
    CONSOLE("Console", Icons.Default.Terminal),
    SETTINGS("Settings", Icons.Default.Settings)
}

enum class GeminiModelSpec(
    val id: String,
    val displayName: String,
    val badge: String,
    val description: String
) {
    HELIUM(
        id = "gemini-4-helium",
        displayName = "Gemini 4 Helium",
        badge = "FLAGSHIP",
        description = "Next-gen reasoning & multi-file synthesis"
    ),
    HYDROGEN(
        id = "gemini-4-hydrogen",
        displayName = "Gemini 4 Hydrogen",
        badge = "BALANCED",
        description = "High-throughput code generation & polish"
    ),
    NEON(
        id = "gemini-4-neon",
        displayName = "Gemini 4 Neon",
        badge = "CREATIVE",
        description = "Rich UI/UX, shaders & modern Compose design"
    ),
    FLASH_38(
        id = "gemini-3.8-flash",
        displayName = "Gemini 3.8 Flash",
        badge = "TURBO",
        description = "Ultra-low latency iteration & quick builds"
    ),
    PRO_31(
        id = "gemini-3.1-pro-preview",
        displayName = "Gemini 3.1 Pro",
        badge = "PRO",
        description = "Deep architecture, Gradle & debugging"
    );

    companion object {
        fun fromId(id: String?): GeminiModelSpec =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: HELIUM
    }
}

enum class BuildMode(
    val id: String,
    val title: String,
    val shortLabel: String,
    val subtitle: String,
    val icon: ImageVector,
    val samplePrompt: String,
    val ideas: List<String>,
    val defaultFileName: String,
    val systemInstruction: String
) {
    PLUGIN(
        id = "plugin",
        title = "Plugin Mode",
        shortLabel = "Plugin",
        subtitle = "Paper / Spigot",
        icon = Icons.Default.Extension,
        samplePrompt = "Build a Paper 1.21 economy & bounty plugin with /bounty command, GUI menu, and SQLite storage.",
        ideas = listOf("Bounty GUI Plugin", "Custom Enchants", "Anti-Grief Claims", "Ranks & Perks"),
        defaultFileName = "MainPlugin.java",
        systemInstruction = "You are MinxForge AI building a production-ready Minecraft Paper/Spigot plugin (Java 17/21). Output complete files using '--- FILE: relative/path ---' headers followed by fenced code blocks. Include plugin.yml, build.gradle.kts (or pom.xml), and clean Java source files with proper event listeners and commands."
    ),
    APP(
        id = "app",
        title = "App Mode",
        shortLabel = "App",
        subtitle = "Compose APK",
        icon = Icons.Default.PhoneAndroid,
        samplePrompt = "Create a sleek Jetpack Compose habit tracker APK with dark neon glass cards, daily streak counter, and SharedPreferences persistence.",
        ideas = listOf("Habit Tracker APK", "Crypto Glass UI", "Music Controller", "Study Timer"),
        defaultFileName = "MainActivity.kt",
        systemInstruction = "You are MinxForge AI building a production-ready Android Jetpack Compose + Material 3 app (Kotlin, minSdk 26, compileSdk 35). Output complete files using '--- FILE: relative/path ---' headers followed by fenced code blocks. Ensure zero crash-prone libraries, safe try-catch startup, and clean Material Icons."
    ),
    SCRIPT(
        id = "script",
        title = "Script Mode",
        shortLabel = "Script",
        subtitle = "install.sh / bash",
        icon = Icons.Default.Code,
        samplePrompt = "Write an install.sh script that sets up a hardened Paper Minecraft server on Ubuntu with Java 21, screen/systemd auto-restart, and daily backups.",
        ideas = listOf("MC Server Installer", "Docker Deploy SH", "Auto Backup Cron", "Firewall Hardener"),
        defaultFileName = "install.sh",
        systemInstruction = "You are MinxForge AI writing production-ready shell/bash automation scripts (install.sh, start.sh, systemd units). Output complete files using '--- FILE: relative/path ---' headers followed by fenced code blocks. Use 'set -euo pipefail', clear colored output, dependency checks, and safe error handling."
    ),
    LAUNCHER(
        id = "launcher",
        title = "Launcher Mode",
        shortLabel = "Launcher",
        subtitle = "Custom MC Launcher",
        icon = Icons.Default.RocketLaunch,
        samplePrompt = "Design a custom Minecraft launcher with modpack auto-sync, JVM RAM slider, account profiles, and a glowing glass UI.",
        ideas = listOf("Modpack Launcher", "PVP Client Hub", "Server Selector", "Skin Manager"),
        defaultFileName = "MinxLauncher.kt",
        systemInstruction = "You are MinxForge AI architecting a custom Minecraft launcher. Output complete files using '--- FILE: relative/path ---' headers followed by fenced code blocks. Cover profile/auth handling, version manifest parsing, asset/modpack verification, JVM launch arguments, and a polished modern UI."
    );

    companion object {
        fun fromId(id: String?): BuildMode =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: PLUGIN
    }
}

enum class ThemePreset(
    val id: String,
    val label: String,
    val bgTopHex: String,
    val bgBottomHex: String,
    val cardSurfaceHex: String,
    val defaultPrimaryHex: String,
    val defaultLiquidHex: String
) {
    OBSIDIAN_CYAN(
        id = "obsidian_cyan",
        label = "Obsidian Cyan",
        bgTopHex = "#060914",
        bgBottomHex = "#0D1530",
        cardSurfaceHex = "#101933",
        defaultPrimaryHex = "#00E5FF",
        defaultLiquidHex = "#6366F1"
    ),
    NEBULA_VIOLET(
        id = "nebula_violet",
        label = "Nebula Violet",
        bgTopHex = "#090517",
        bgBottomHex = "#1B0D3B",
        cardSurfaceHex = "#170F2E",
        defaultPrimaryHex = "#A855F7",
        defaultLiquidHex = "#22D3EE"
    ),
    MATRIX_EMERALD(
        id = "matrix_emerald",
        label = "Matrix Emerald",
        bgTopHex = "#040F0C",
        bgBottomHex = "#08241E",
        cardSurfaceHex = "#0B1F1B",
        defaultPrimaryHex = "#10B981",
        defaultLiquidHex = "#06B6D4"
    ),
    SYNTHWAVE_ROSE(
        id = "synthwave_rose",
        label = "Synthwave Rose",
        bgTopHex = "#120512",
        bgBottomHex = "#2B0C29",
        cardSurfaceHex = "#210D22",
        defaultPrimaryHex = "#F43F5E",
        defaultLiquidHex = "#C084FC"
    ),
    SOLAR_AMBER(
        id = "solar_amber",
        label = "Solar Amber",
        bgTopHex = "#120B05",
        bgBottomHex = "#2A1708",
        cardSurfaceHex = "#211409",
        defaultPrimaryHex = "#F59E0B",
        defaultLiquidHex = "#EC4899"
    ),
    ARCTIC_COBALT(
        id = "arctic_cobalt",
        label = "Arctic Cobalt",
        bgTopHex = "#040A18",
        bgBottomHex = "#0B2147",
        cardSurfaceHex = "#0D1B38",
        defaultPrimaryHex = "#3B82F6",
        defaultLiquidHex = "#38BDF8"
    );

    companion object {
        fun fromId(id: String?): ThemePreset =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: OBSIDIAN_CYAN
    }
}

data class ColorSwatch(val label: String, val hex: String)

private val ACCENT_SWATCHES = listOf(
    ColorSwatch("Cyan", "#00E5FF"),
    ColorSwatch("Violet", "#A855F7"),
    ColorSwatch("Emerald", "#10B981"),
    ColorSwatch("Rose", "#F43F5E"),
    ColorSwatch("Amber", "#F59E0B"),
    ColorSwatch("Cobalt", "#3B82F6"),
    ColorSwatch("Lime", "#84CC16"),
    ColorSwatch("Magenta", "#EC4899")
)

private val LIQUID_SWATCHES = listOf(
    ColorSwatch("Indigo", "#6366F1"),
    ColorSwatch("Aqua", "#22D3EE"),
    ColorSwatch("Purple", "#C084FC"),
    ColorSwatch("Pink", "#EC4899"),
    ColorSwatch("Teal", "#14B8A6"),
    ColorSwatch("Orange", "#FB923C"),
    ColorSwatch("Sky", "#38BDF8"),
    ColorSwatch("Mint", "#34D399")
)

data class LiquidPalette(
    val preset: ThemePreset,
    val primary: Color,
    val liquidButton: Color,
    val bgTop: Color,
    val bgBottom: Color,
    val cardSurface: Color,
    val textPrimary: Color = Color(0xFFF4F7FF),
    val textSecondary: Color = Color(0xFFA5B4D4),
    val textMuted: Color = Color(0xFF6B7B9E),
    val success: Color = Color(0xFF34D399),
    val warning: Color = Color(0xFFFBBF24),
    val error: Color = Color(0xFFFB7185),
    val animationsEnabled: Boolean = true
)

private val LocalLiquidPalette = compositionLocalOf {
    LiquidPalette(
        preset = ThemePreset.OBSIDIAN_CYAN,
        primary = Color(0xFF00E5FF),
        liquidButton = Color(0xFF6366F1),
        bgTop = Color(0xFF060914),
        bgBottom = Color(0xFF0D1530),
        cardSurface = Color(0xFF101933)
    )
}

enum class LogLevel(val tag: String, val color: Color) {
    INFO("INFO", Color(0xFFA5B4FC)),
    API("API", Color(0xFF38BDF8)),
    OK("OK", Color(0xFF34D399)),
    WARN("WARN", Color(0xFFFBBF24)),
    ERR("ERR", Color(0xFFFB7185)),
    BUILD("BUILD", Color(0xFFC084FC))
}

data class ConsoleEntry(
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
    val id: String,
    val name: String,
    val modeId: String,
    val modelId: String,
    val prompt: String,
    val output: String,
    val createdAt: String,
    val githubUrl: String = "",
    val fileCount: Int = 1
)

// ---------------------------------------------------------------------------
// Safe Helpers (Crash-proof Preferences, Colors, JSON, Sharing)
// ---------------------------------------------------------------------------

private fun safeColor(hex: String?, fallback: Color): Color {
    if (hex.isNullOrBlank()) return fallback
    return try {
        Color(AndroidColor.parseColor(hex.trim()))
    } catch (_: Throwable) {
        fallback
    }
}

private fun contrastTextOn(color: Color): Color {
    val luminance = 0.299f * color.red + 0.587f * color.green + 0.114f * color.blue
    return if (luminance > 0.6f) Color(0xFF07101F) else Color(0xFFF8FAFC)
}

private fun nowTime(): String = try {
    SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
} catch (_: Throwable) {
    "--:--:--"
}

private fun nowDateTime(): String = try {
    SimpleDateFormat("MMM d, HH:mm", Locale.US).format(Date())
} catch (_: Throwable) {
    "Recent"
}

private class SafePrefs(private val context: Context) {
    private val prefs = try {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    } catch (t: Throwable) {
        Log.e(TAG, "SharedPreferences unavailable", t)
        null
    }

    fun getString(key: String, default: String = ""): String = try {
        prefs?.getString(key, default) ?: default
    } catch (t: Throwable) {
        Log.e(TAG, "Prefs read failed for $key", t)
        default
    }

    fun putString(key: String, value: String) {
        try {
            prefs?.edit()?.putString(key, value)?.apply()
        } catch (t: Throwable) {
            Log.e(TAG, "Prefs write failed for $key", t)
        }
    }

    fun getBool(key: String, default: Boolean): Boolean = try {
        prefs?.getBoolean(key, default) ?: default
    } catch (t: Throwable) {
        Log.e(TAG, "Prefs bool read failed for $key", t)
        default
    }

    fun putBool(key: String, value: Boolean) {
        try {
            prefs?.edit()?.putBoolean(key, value)?.apply()
        } catch (t: Throwable) {
            Log.e(TAG, "Prefs bool write failed for $key", t)
        }
    }

    fun remove(key: String) {
        try {
            prefs?.edit()?.remove(key)?.apply()
        } catch (t: Throwable) {
            Log.e(TAG, "Prefs remove failed for $key", t)
        }
    }
}

private fun loadSavedProjects(prefs: SafePrefs): List<SavedProject> {
    val raw = prefs.getString(KEY_PROJECTS_JSON, "")
    if (raw.isBlank()) return emptyList()
    return try {
        val arr = JSONArray(raw)
        buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val output = obj.optString("output", obj.optString("content", ""))
                val name = obj.optString("name", obj.optString("title", "Untitled Project"))
                add(
                    SavedProject(
                        id = obj.optString("id", UUID.randomUUID().toString()),
                        name = name.ifBlank { "Untitled Project" },
                        modeId = obj.optString("modeId", obj.optString("platform", "plugin")),
                        modelId = obj.optString("modelId", DEFAULT_GEMINI_MODEL),
                        prompt = obj.optString("prompt", ""),
                        output = output,
                        createdAt = obj.optString("createdAt", "Saved"),
                        githubUrl = obj.optString("githubUrl", ""),
                        fileCount = obj.optInt("fileCount", 1).coerceAtLeast(1)
                    )
                )
            }
        }
    } catch (t: Throwable) {
        Log.e(TAG, "Failed parsing saved projects JSON", t)
        emptyList()
    }
}

private fun persistSavedProjects(prefs: SafePrefs, projects: List<SavedProject>) {
    try {
        val arr = JSONArray()
        projects.take(60).forEach { p ->
            arr.put(
                JSONObject().apply {
                    put("id", p.id)
                    put("name", p.name)
                    put("modeId", p.modeId)
                    put("modelId", p.modelId)
                    put("prompt", p.prompt)
                    put("output", p.output)
                    put("createdAt", p.createdAt)
                    put("githubUrl", p.githubUrl)
                    put("fileCount", p.fileCount)
                }
            )
        }
        prefs.putString(KEY_PROJECTS_JSON, arr.toString())
    } catch (t: Throwable) {
        Log.e(TAG, "Failed persisting projects JSON", t)
    }
}

private fun copyToClipboard(context: Context, label: String, text: String) {
    try {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        cm?.setPrimaryClip(ClipData.newPlainText(label, text))
        Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
    } catch (t: Throwable) {
        Log.e(TAG, "Clipboard copy failed", t)
    }
}

private fun shareText(context: Context, title: String, text: String) {
    try {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, text.take(120_000))
        }
        context.startActivity(Intent.createChooser(intent, "Share $title"))
    } catch (t: Throwable) {
        Log.e(TAG, "Share failed", t)
        Toast.makeText(context, "Unable to share right now", Toast.LENGTH_SHORT).show()
    }
}

private fun openUrlSafe(context: Context, url: String) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        context.startActivity(intent)
    } catch (t: Throwable) {
        Log.e(TAG, "Open URL failed: $url", t)
        Toast.makeText(context, "Could not open link", Toast.LENGTH_SHORT).show()
    }
}

private fun extractGeneratedFiles(
    rawOutput: String,
    mode: BuildMode,
    projectName: String
): List<GeneratedFile> {
    return try {
        val headerRegex = Regex("(?m)^---\\s*FILE:\\s*(.+?)\\s*---\\s*$")
        val matches = headerRegex.findAll(rawOutput).toList()
        if (matches.isEmpty()) {
            val safeBase = projectName.trim().lowercase(Locale.US)
                .replace(Regex("[^a-z0-9_-]+"), "-")
                .trim('-')
                .ifBlank { "minx-output" }
            val fallbackPath = when (mode) {
                BuildMode.PLUGIN -> "src/$safeBase/${mode.defaultFileName}"
                BuildMode.APP -> "app/src/main/kotlin/$safeBase/${mode.defaultFileName}"
                BuildMode.SCRIPT -> mode.defaultFileName
                BuildMode.LAUNCHER -> "launcher/$safeBase/${mode.defaultFileName}"
            }
            return listOf(GeneratedFile(fallbackPath, rawOutput.trim()))
        }
        buildList {
            for (i in matches.indices) {
                val path = matches[i].groupValues[1].trim()
                    .replace("\\", "/")
                    .removePrefix("/")
                    .ifBlank { mode.defaultFileName }
                val start = matches[i].range.last + 1
                val end = if (i + 1 < matches.size) matches[i + 1].range.first else rawOutput.length
                var body = rawOutput.substring(start, end).trim()
                val fenceMatch = Regex("^```[a-zA-Z0-9_+.-]*\\s*\\n([\\s\\S]*?)\\n```\\s*$").find(body)
                if (fenceMatch != null) {
                    body = fenceMatch.groupValues[1].trimEnd()
                }
                if (body.isNotBlank()) {
                    add(GeneratedFile(path, body))
                }
            }
        }.ifEmpty { listOf(GeneratedFile(mode.defaultFileName, rawOutput.trim())) }
    } catch (_: Throwable) {
        listOf(GeneratedFile(mode.defaultFileName, rawOutput.trim()))
    }
}

// ---------------------------------------------------------------------------
// Gemini & GitHub REST Clients (with Safe 429/503 Auto-Fallback)
// ---------------------------------------------------------------------------

private data class GeminiCallResult(
    val success: Boolean,
    val text: String = "",
    val usedModel: String = "",
    val httpCode: Int = 0,
    val error: String = ""
)

private suspend fun callGeminiWithFallback(
    apiKey: String,
    selectedModel: String,
    autoFallback: Boolean,
    mode: BuildMode,
    projectName: String,
    userPrompt: String,
    onLog: (LogLevel, String) -> Unit
): GeminiCallResult = withContext(Dispatchers.IO) {
    val cleanKey = apiKey.trim()
    if (cleanKey.isBlank()) {
        return@withContext GeminiCallResult(false, error = "Missing Gemini API key. Add it in Settings.")
    }
    val orderedCandidates = buildList {
        add(selectedModel)
        if (autoFallback) {
            GeminiModelSpec.entries.forEach { spec ->
                if (!contains(spec.id)) add(spec.id)
            }
        }
    }

    var lastError = "No model responded."
    var lastCode = 0

    val fullPrompt = buildString {
        append("Project Name: ").append(projectName.ifBlank { "Minx Project" }).append("\n")
        append("Build Mode: ").append(mode.title).append(" (").append(mode.subtitle).append(")\n\n")
        append("User Request:\n").append(userPrompt.trim())
    }

    for ((index, modelId) in orderedCandidates.withIndex()) {
        var conn: HttpURLConnection? = null
        try {
            onLog(LogLevel.API, "Requesting $modelId (${index + 1}/${orderedCandidates.size})...")
            val encodedKey = URLEncoder.encode(cleanKey, "UTF-8")
            val endpoint = "https://generativelanguage.googleapis.com/v1beta/models/$modelId:generateContent?key=$encodedKey"
            conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 20_000
                readTimeout = 65_000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            }

            val payload = JSONObject().apply {
                put(
                    "system_instruction",
                    JSONObject().apply {
                        put("parts", JSONArray().put(JSONObject().put("text", mode.systemInstruction)))
                    }
                )
                put(
                    "contents",
                    JSONArray().put(
                        JSONObject().apply {
                            put("role", "user")
                            put("parts", JSONArray().put(JSONObject().put("text", fullPrompt)))
                        }
                    )
                )
                put(
                    "generationConfig",
                    JSONObject().apply {
                        put("temperature", 0.65)
                        put("maxOutputTokens", 8192)
                    }
                )
            }

            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(payload.toString())
                writer.flush()
            }

            val code = conn.responseCode
            lastCode = code
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val responseBody = if (stream != null) {
                BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { it.readText() }
            } else {
                ""
            }

            if (code in 200..299) {
                val json = JSONObject(responseBody)
                val candidates = json.optJSONArray("candidates")
                val parts = candidates?.optJSONObject(0)?.optJSONObject("content")?.optJSONArray("parts")
                val text = buildString {
                    if (parts != null) {
                        for (i in 0 until parts.length()) {
                            val partText = parts.optJSONObject(i)?.optString("text", "") ?: ""
                            if (partText.isNotEmpty()) append(partText)
                        }
                    }
                }.trim()

                if (text.isNotBlank()) {
                    onLog(LogLevel.OK, "HTTP $code from $modelId (${text.length} chars generated).")
                    return@withContext GeminiCallResult(
                        success = true,
                        text = text,
                        usedModel = modelId,
                        httpCode = code
                    )
                } else {
                    lastError = "Empty response from $modelId."
                    onLog(LogLevel.WARN, "$modelId returned HTTP $code with empty text.")
                }
            } else {
                val apiMsg = try {
                    JSONObject(responseBody).optJSONObject("error")?.optString("message", "") ?: ""
                } catch (_: Throwable) {
                    responseBody.take(180)
                }.ifBlank { "HTTP $code error" }
                lastError = "$modelId (HTTP $code): $apiMsg"
                val shouldFallback = autoFallback && index < orderedCandidates.lastIndex &&
                    (code == 429 || code == 503 || code == 404 || code == 500)
                if (shouldFallback) {
                    val nextModel = orderedCandidates[index + 1]
                    onLog(LogLevel.WARN, "$modelId returned HTTP $code — auto-fallback to $nextModel")
                    delay(450L)
                    continue
                } else {
                    onLog(LogLevel.ERR, "Gemini error: $lastError")
                    return@withContext GeminiCallResult(false, usedModel = modelId, httpCode = code, error = lastError)
                }
            }
        } catch (t: Throwable) {
            lastError = "${t.javaClass.simpleName}: ${t.message ?: "network error"}"
            if (autoFallback && index < orderedCandidates.lastIndex) {
                val nextModel = orderedCandidates[index + 1]
                onLog(LogLevel.WARN, "$modelId failed ($lastError) — trying $nextModel")
                delay(350L)
            } else {
                onLog(LogLevel.ERR, "Request failed on $modelId: $lastError")
            }
        } finally {
            try {
                conn?.disconnect()
            } catch (_: Throwable) {
            }
        }
    }
    GeminiCallResult(false, httpCode = lastCode, error = lastError)
}

private suspend fun testGeminiConnection(
    apiKey: String,
    modelId: String,
    onLog: (LogLevel, String) -> Unit
): Pair<Boolean, String> = withContext(Dispatchers.IO) {
    val cleanKey = apiKey.trim()
    if (cleanKey.isBlank()) return@withContext false to "Enter a Gemini API key first."
    var conn: HttpURLConnection? = null
    return@withContext try {
        onLog(LogLevel.API, "Testing Gemini API key against models list...")
        val encodedKey = URLEncoder.encode(cleanKey, "UTF-8")
        val url = URL("https://generativelanguage.googleapis.com/v1beta/models?key=$encodedKey")
        conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15_000
            readTimeout = 20_000
        }
        val code = conn.responseCode
        if (code in 200..299) {
            onLog(LogLevel.OK, "Gemini API key verified (HTTP $code). Active target: $modelId")
            true to "API key valid! (HTTP $code)"
        } else {
            val body = conn.errorStream?.bufferedReader()?.use { it.readText() } ?: ""
            val msg = try {
                JSONObject(body).optJSONObject("error")?.optString("message", "HTTP $code") ?: "HTTP $code"
            } catch (_: Throwable) {
                "HTTP $code"
            }
            onLog(LogLevel.ERR, "Gemini key test failed (HTTP $code): $msg")
            false to "Failed (HTTP $code): $msg"
        }
    } catch (t: Throwable) {
        val msg = t.message ?: t.javaClass.simpleName
        onLog(LogLevel.ERR, "Gemini key test exception: $msg")
        false to "Error: $msg"
    } finally {
        try {
            conn?.disconnect()
        } catch (_: Throwable) {
        }
    }
}

private suspend fun verifyGitHubToken(
    token: String,
    onLog: (LogLevel, String) -> Unit
): Pair<Boolean, String> = withContext(Dispatchers.IO) {
    val clean = token.trim()
    if (clean.isBlank()) return@withContext false to "Enter a GitHub PAT first."
    var conn: HttpURLConnection? = null
    return@withContext try {
        onLog(LogLevel.API, "Verifying GitHub token...")
        conn = (URL("https://api.github.com/user").openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15_000
            readTimeout = 20_000
            setRequestProperty("Authorization", "Bearer $clean")
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "Minx-AI-Studio")
        }
        val code = conn.responseCode
        val body = (if (code in 200..299) conn.inputStream else conn.errorStream)
            ?.bufferedReader()?.use { it.readText() } ?: ""
        if (code in 200..299) {
            val login = JSONObject(body).optString("login", "authenticated")
            onLog(LogLevel.OK, "GitHub token verified for @$login (HTTP $code).")
            true to login
        } else {
            onLog(LogLevel.ERR, "GitHub token rejected (HTTP $code).")
            false to "Rejected (HTTP $code)"
        }
    } catch (t: Throwable) {
        val msg = t.message ?: t.javaClass.simpleName
        onLog(LogLevel.ERR, "GitHub verify error: $msg")
        false to "Error: $msg"
    } finally {
        try {
            conn?.disconnect()
        } catch (_: Throwable) {
        }
    }
}

private suspend fun pushFilesToGitHub(
    token: String,
    ownerHint: String,
    projectName: String,
    files: List<GeneratedFile>,
    onLog: (LogLevel, String) -> Unit
): Pair<Boolean, String> = withContext(Dispatchers.IO) {
    val cleanToken = token.trim()
    if (cleanToken.isBlank()) return@withContext false to "Save a GitHub Token (PAT) in Settings first."
    val (verified, ownerOrErr) = verifyGitHubToken(cleanToken, onLog)
    if (!verified) return@withContext false to ownerOrErr
    val owner = ownerHint.trim().ifBlank { ownerOrErr }
    val repoName = projectName.trim().lowercase(Locale.US)
        .replace(Regex("[^a-z0-9._-]+"), "-")
        .trim('-', '.')
        .ifBlank { "minx-project-${System.currentTimeMillis() / 1000}" }

    try {
        onLog(LogLevel.API, "Preparing GitHub repository: $owner/$repoName")
        var createConn: HttpURLConnection? = null
        try {
            createConn = (URL("https://api.github.com/user/repos").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15_000
                readTimeout = 20_000
                doOutput = true
                setRequestProperty("Authorization", "Bearer $cleanToken")
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "Minx-AI-Studio")
                setRequestProperty("Content-Type", "application/json")
            }
            val repoJson = JSONObject().apply {
                put("name", repoName)
                put("description", "Generated with Minx AI Studio")
                put("auto_init", true)
                put("private", false)
            }
            OutputStreamWriter(createConn.outputStream, Charsets.UTF_8).use { it.write(repoJson.toString()) }
            val code = createConn.responseCode
            if (code in 200..299) {
                onLog(LogLevel.OK, "Created repository $owner/$repoName")
                delay(700L)
            } else if (code == 422) {
                onLog(LogLevel.INFO, "Repository $owner/$repoName already exists; updating files.")
            } else {
                onLog(LogLevel.WARN, "Repo create returned HTTP $code; attempting direct commit.")
            }
        } finally {
            try {
                createConn?.disconnect()
            } catch (_: Throwable) {
            }
        }

        var uploaded = 0
        for (file in files.take(12)) {
            val safePath = file.path.trim().replace("\\", "/").removePrefix("/").ifBlank { "output.txt" }
            val contentUrl = "https://api.github.com/repos/$owner/$repoName/contents/$safePath"
            var existingSha: String? = null
            var getConn: HttpURLConnection? = null
            try {
                getConn = (URL(contentUrl).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 12_000
                    readTimeout = 15_000
                    setRequestProperty("Authorization", "Bearer $cleanToken")
                    setRequestProperty("Accept", "application/vnd.github+json")
                    setRequestProperty("User-Agent", "Minx-AI-Studio")
                }
                if (getConn.responseCode == 200) {
                    val resp = getConn.inputStream.bufferedReader().use { it.readText() }
                    existingSha = JSONObject(resp).optString("sha", "").ifBlank { null }
                }
            } catch (_: Throwable) {
            } finally {
                try {
                    getConn?.disconnect()
                } catch (_: Throwable) {
                }
            }

            var putConn: HttpURLConnection? = null
            try {
                putConn = (URL(contentUrl).openConnection() as HttpURLConnection).apply {
                    requestMethod = "PUT"
                    connectTimeout = 15_000
                    readTimeout = 25_000
                    doOutput = true
                    setRequestProperty("Authorization", "Bearer $cleanToken")
                    setRequestProperty("Accept", "application/vnd.github+json")
                    setRequestProperty("User-Agent", "Minx-AI-Studio")
                    setRequestProperty("Content-Type", "application/json")
                }
                val b64 = Base64.encodeToString(file.content.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
                val commitJson = JSONObject().apply {
                    put("message", "Minx AI Studio: add/update $safePath")
                    put("content", b64)
                    if (existingSha != null) put("sha", existingSha)
                }
                OutputStreamWriter(putConn.outputStream, Charsets.UTF_8).use { it.write(commitJson.toString()) }
                val putCode = putConn.responseCode
                if (putCode in 200..299) {
                    uploaded++
                    onLog(LogLevel.OK, "Committed $safePath (HTTP $putCode)")
                } else {
                    onLog(LogLevel.WARN, "Failed committing $safePath (HTTP $putCode)")
                }
            } finally {
                try {
                    putConn?.disconnect()
                } catch (_: Throwable) {
                }
            }
        }

        val url = "https://github.com/$owner/$repoName"
        if (uploaded > 0) {
            true to url
        } else {
            false to "No files could be committed to $url"
        }
    } catch (t: Throwable) {
        val msg = t.message ?: t.javaClass.simpleName
        onLog(LogLevel.ERR, "GitHub push failed: $msg")
        false to "Push failed: $msg"
    }
}

// ---------------------------------------------------------------------------
// Crash-Safe Activity
// ---------------------------------------------------------------------------

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        installSafeCrashHandler()

        try {
            @Suppress("DEPRECATION")
            window.statusBarColor = AndroidColor.parseColor("#060914")
            @Suppress("DEPRECATION")
            window.navigationBarColor = AndroidColor.parseColor("#060914")
        } catch (_: Throwable) {
        }

        try {
            setContent {
                MinxAIStudioApp()
            }
        } catch (t: Throwable) {
            Log.e(TAG, "Fatal Compose startup error", t)
            showSafeCrashScreen("Startup Recovery Mode", t)
        }
    }

    private fun installSafeCrashHandler() {
        if (!crashHandlerInstalled.compareAndSet(false, true)) return
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            Log.e(TAG, "Uncaught exception on ${thread.name}", throwable)
            val now = System.currentTimeMillis()
            val last = lastCrashHandledAt.get()
            if (now - last < 2500L) {
                previous?.uncaughtException(thread, throwable)
                return@setDefaultUncaughtExceptionHandler
            }
            lastCrashHandledAt.set(now)
            if (thread.name == "main" && !isFinishing && !isDestroyed) {
                try {
                    runOnUiThread { showSafeCrashScreen("Runtime Recovery", throwable) }
                } catch (_: Throwable) {
                    previous?.uncaughtException(thread, throwable)
                }
            } else {
                previous?.uncaughtException(thread, throwable)
            }
        }
    }

    private fun showSafeCrashScreen(title: String, throwable: Throwable) {
        try {
            val stackTrace = Log.getStackTraceString(throwable)
            val scroll = ScrollView(this).apply {
                setBackgroundColor(AndroidColor.parseColor("#070B16"))
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            }
            val container = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(48, 72, 48, 64)
            }
            val heading = TextView(this).apply {
                text = "Minx AI Studio — $title"
                setTextColor(AndroidColor.parseColor("#00E5FF"))
                textSize = 20f
                typeface = Typeface.DEFAULT_BOLD
            }
            val message = TextView(this).apply {
                text = "The app caught an unexpected error and stayed open safely so you can inspect or copy the details below.\n\n${throwable.message ?: throwable.javaClass.simpleName}"
                setTextColor(AndroidColor.parseColor("#E2E8F0"))
                textSize = 14f
                setPadding(0, 24, 0, 24)
            }
            val retryBtn = AndroidButton(this).apply {
                text = "Reload Studio"
                setBackgroundColor(AndroidColor.parseColor("#00E5FF"))
                setTextColor(AndroidColor.parseColor("#07101F"))
                setOnClickListener {
                    try {
                        setContent { MinxAIStudioApp() }
                    } catch (e: Throwable) {
                        Toast.makeText(this@MainActivity, "Retry failed: ${e.message}", Toast.LENGTH_LONG).show()
                    }
                }
            }
            val copyBtn = AndroidButton(this).apply {
                text = "Copy Error Report"
                setBackgroundColor(AndroidColor.parseColor("#1E293B"))
                setTextColor(AndroidColor.WHITE)
                setOnClickListener { copyToClipboard(this@MainActivity, "Minx Error", stackTrace) }
            }
            val traceView = TextView(this).apply {
                text = stackTrace
                setTextColor(AndroidColor.parseColor("#94A3B8"))
                textSize = 11f
                typeface = Typeface.MONOSPACE
                setPadding(0, 32, 0, 0)
            }
            container.addView(heading)
            container.addView(message)
            container.addView(retryBtn)
            container.addView(copyBtn)
            container.addView(traceView)
            scroll.addView(container)
            setContentView(scroll)
        } catch (nested: Throwable) {
            Log.e(TAG, "Fallback screen failed", nested)
        }
    }
}

// ---------------------------------------------------------------------------
// Root Composable App
// ---------------------------------------------------------------------------

@Composable
private fun MinxAIStudioApp() {
    val context = LocalContext.current
    val prefs = remember { SafePrefs(context) }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    // Theme state (persisted safely)
    var themePreset by remember {
        mutableStateOf(ThemePreset.fromId(prefs.getString(KEY_THEME_PRESET, ThemePreset.OBSIDIAN_CYAN.id)))
    }
    var primaryAccentHex by remember {
        mutableStateOf(prefs.getString(KEY_PRIMARY_ACCENT, DEFAULT_PRIMARY_HEX).ifBlank { DEFAULT_PRIMARY_HEX })
    }
    var liquidButtonHex by remember {
        mutableStateOf(prefs.getString(KEY_LIQUID_BUTTON_COLOR, DEFAULT_LIQUID_HEX).ifBlank { DEFAULT_LIQUID_HEX })
    }
    var animationsEnabled by remember {
        mutableStateOf(prefs.getBool(KEY_ANIMATIONS_ENABLED, true))
    }

    // Credentials & Model state (migrates away from gemini-2.0-flash automatically)
    var geminiApiKey by remember { mutableStateOf(prefs.getString(KEY_GEMINI_API, "")) }
    var githubToken by remember { mutableStateOf(prefs.getString(KEY_GITHUB_TOKEN, "")) }
    var githubOwner by remember { mutableStateOf(prefs.getString(KEY_GITHUB_OWNER, "")) }
    var selectedModelId by remember {
        val stored = prefs.getString(KEY_GEMINI_MODEL, DEFAULT_GEMINI_MODEL)
        val valid = if (stored.equals("gemini-2.0-flash", ignoreCase = true) || stored.isBlank()) {
            prefs.putString(KEY_GEMINI_MODEL, DEFAULT_GEMINI_MODEL)
            DEFAULT_GEMINI_MODEL
        } else {
            GeminiModelSpec.fromId(stored).id
        }
        mutableStateOf(valid)
    }
    var autoFallback by remember { mutableStateOf(prefs.getBool(KEY_AUTO_FALLBACK, true)) }

    // Navigation & Splash state
    var currentTab by remember { mutableStateOf(StudioTab.BUILD) }
    var showSplash by remember { mutableStateOf(true) }

    // Build tab state
    var selectedMode by remember { mutableStateOf(BuildMode.PLUGIN) }
    var projectName by remember { mutableStateOf("MinxDemoPlugin") }
    var promptText by remember { mutableStateOf("") }
    var isBuilding by remember { mutableStateOf(false) }
    var isPushingGithub by remember { mutableStateOf(false) }
    var buildStatusText by remember { mutableStateOf("Ready to forge") }
    var lastOutput by remember { mutableStateOf("") }
    var lastOutputModel by remember { mutableStateOf("") }
    var lastOutputMode by remember { mutableStateOf(BuildMode.PLUGIN) }
    var lastHttpStatus by remember { mutableStateOf("—") }
    var lastGithubUrl by remember { mutableStateOf("") }

    // Projects & Logs
    val savedProjects = remember {
        mutableStateListOf<SavedProject>().apply { addAll(loadSavedProjects(prefs)) }
    }
    val consoleLogs = remember {
        mutableStateListOf<ConsoleEntry>().apply {
            add(ConsoleEntry(timestamp = nowTime(), level = LogLevel.OK, message = "Minx AI Studio initialized safely."))
            add(ConsoleEntry(timestamp = nowTime(), level = LogLevel.INFO, message = "Active model: $selectedModelId | Auto-fallback: ${if (autoFallback) "ON" else "OFF"}"))
            if (geminiApiKey.isBlank()) {
                add(ConsoleEntry(timestamp = nowTime(), level = LogLevel.WARN, message = "Gemini API key not configured yet. Open Settings to add it."))
            } else {
                add(ConsoleEntry(timestamp = nowTime(), level = LogLevel.OK, message = "Gemini API key loaded from SharedPreferences."))
            }
        }
    }

    fun addLog(level: LogLevel, message: String) {
        val entry = ConsoleEntry(timestamp = nowTime(), level = level, message = message)
        consoleLogs.add(entry)
        if (consoleLogs.size > 300) {
            consoleLogs.removeAt(0)
        }
    }

    fun notify(message: String) {
        scope.launch {
            try {
                snackbarHostState.showSnackbar(message)
            } catch (_: Throwable) {
            }
        }
    }

    // Animated palette colors
    val targetPrimary = safeColor(primaryAccentHex, safeColor(themePreset.defaultPrimaryHex, Color(0xFF00E5FF)))
    val targetLiquid = safeColor(liquidButtonHex, safeColor(themePreset.defaultLiquidHex, Color(0xFF6366F1)))
    val targetBgTop = safeColor(themePreset.bgTopHex, Color(0xFF060914))
    val targetBgBottom = safeColor(themePreset.bgBottomHex, Color(0xFF0D1530))
    val targetCard = safeColor(themePreset.cardSurfaceHex, Color(0xFF101933))

    val animPrimary by animateColorAsState(targetPrimary, tween(450), label = "primary")
    val animLiquid by animateColorAsState(targetLiquid, tween(450), label = "liquid")
    val animBgTop by animateColorAsState(targetBgTop, tween(450), label = "bgTop")
    val animBgBottom by animateColorAsState(targetBgBottom, tween(450), label = "bgBottom")
    val animCard by animateColorAsState(targetCard, tween(450), label = "card")

    val palette = LiquidPalette(
        preset = themePreset,
        primary = animPrimary,
        liquidButton = animLiquid,
        bgTop = animBgTop,
        bgBottom = animBgBottom,
        cardSurface = animCard,
        animationsEnabled = animationsEnabled
    )

    val materialScheme = darkColorScheme(
        primary = palette.primary,
        onPrimary = contrastTextOn(palette.primary),
        secondary = palette.liquidButton,
        onSecondary = contrastTextOn(palette.liquidButton),
        background = palette.bgTop,
        onBackground = palette.textPrimary,
        surface = palette.cardSurface,
        onSurface = palette.textPrimary,
        surfaceVariant = palette.cardSurface.copy(alpha = 0.8f),
        onSurfaceVariant = palette.textSecondary,
        error = palette.error
    )

    CompositionLocalProvider(LocalLiquidPalette provides palette) {
        MaterialTheme(colorScheme = materialScheme) {
            Box(modifier = Modifier.fillMaxSize()) {
                LiquidBackground(modifier = Modifier.fillMaxSize())

                Scaffold(
                    containerColor = Color.Transparent,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        LiquidBottomNav(
                            currentTab = currentTab,
                            projectCount = savedProjects.size,
                            errorCount = consoleLogs.count { it.level == LogLevel.ERR },
                            onSelect = { currentTab = it }
                        )
                    }
                ) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .imePadding()
                    ) {
                        StudioHeader(
                            activeModel = GeminiModelSpec.fromId(selectedModelId),
                            hasApiKey = geminiApiKey.isNotBlank(),
                            onModelChipClick = { currentTab = StudioTab.BUILD },
                            onKeyBadgeClick = { currentTab = StudioTab.SETTINGS }
                        )

                        Crossfade(
                            targetState = currentTab,
                            animationSpec = tween(220),
                            label = "tabCrossfade",
                            modifier = Modifier.weight(1f)
                        ) { tab ->
                            when (tab) {
                                StudioTab.BUILD -> BuildTab(
                                    selectedMode = selectedMode,
                                    onSelectMode = { mode ->
                                        selectedMode = mode
                                        if (projectName.startsWith("MinxDemo")) {
                                            projectName = when (mode) {
                                                BuildMode.PLUGIN -> "MinxDemoPlugin"
                                                BuildMode.APP -> "MinxDemoApp"
                                                BuildMode.SCRIPT -> "minx-server-setup"
                                                BuildMode.LAUNCHER -> "MinxLauncher"
                                            }
                                        }
                                        addLog(LogLevel.INFO, "Switched mode to ${mode.title}.")
                                    },
                                    selectedModelId = selectedModelId,
                                    onSelectModel = { modelId ->
                                        selectedModelId = modelId
                                        prefs.putString(KEY_GEMINI_MODEL, modelId)
                                        addLog(LogLevel.INFO, "Model switched to $modelId")
                                        notify("Model set to $modelId")
                                    },
                                    autoFallback = autoFallback,
                                    onToggleFallback = { enabled ->
                                        autoFallback = enabled
                                        prefs.putBool(KEY_AUTO_FALLBACK, enabled)
                                        addLog(LogLevel.INFO, "Auto-fallback ${if (enabled) "enabled" else "disabled"}.")
                                    },
                                    projectName = projectName,
                                    onProjectNameChange = { projectName = it },
                                    promptText = promptText,
                                    onPromptChange = { promptText = it },
                                    hasApiKey = geminiApiKey.isNotBlank(),
                                    hasGithubToken = githubToken.isNotBlank(),
                                    isBuilding = isBuilding,
                                    isPushingGithub = isPushingGithub,
                                    buildStatusText = buildStatusText,
                                    lastOutput = lastOutput,
                                    lastOutputModel = lastOutputModel,
                                    lastOutputMode = lastOutputMode,
                                    lastGithubUrl = lastGithubUrl,
                                    onOpenSettings = { currentTab = StudioTab.SETTINGS },
                                    onGenerate = {
                                        if (isBuilding) return@BuildTab
                                        if (geminiApiKey.isBlank()) {
                                            addLog(LogLevel.WARN, "Cannot build: Gemini API key is missing.")
                                            notify("Add your Gemini API Key in Settings first")
                                            currentTab = StudioTab.SETTINGS
                                            return@BuildTab
                                        }
                                        val finalPrompt = promptText.trim().ifBlank { selectedMode.samplePrompt }
                                        if (promptText.isBlank()) promptText = finalPrompt
                                        val finalName = projectName.trim().ifBlank { "Minx${selectedMode.shortLabel}" }
                                        isBuilding = true
                                        lastGithubUrl = ""
                                        buildStatusText = "Forging with $selectedModelId..."
                                        addLog(LogLevel.BUILD, "Starting ${selectedMode.title} build: '$finalName'")
                                        scope.launch {
                                            val result = callGeminiWithFallback(
                                                apiKey = geminiApiKey,
                                                selectedModel = selectedModelId,
                                                autoFallback = autoFallback,
                                                mode = selectedMode,
                                                projectName = finalName,
                                                userPrompt = finalPrompt,
                                                onLog = { lvl, msg -> addLog(lvl, msg) }
                                            )
                                            isBuilding = false
                                            lastHttpStatus = if (result.httpCode > 0) "HTTP ${result.httpCode}" else "ERR"
                                            if (result.success) {
                                                lastOutput = result.text
                                                lastOutputModel = result.usedModel
                                                lastOutputMode = selectedMode
                                                val files = extractGeneratedFiles(result.text, selectedMode, finalName)
                                                buildStatusText = "Built with ${result.usedModel} (${files.size} file${if (files.size == 1) "" else "s"})"
                                                val project = SavedProject(
                                                    id = UUID.randomUUID().toString(),
                                                    name = finalName,
                                                    modeId = selectedMode.id,
                                                    modelId = result.usedModel,
                                                    prompt = finalPrompt,
                                                    output = result.text,
                                                    createdAt = nowDateTime(),
                                                    fileCount = files.size
                                                )
                                                savedProjects.add(0, project)
                                                persistSavedProjects(prefs, savedProjects)
                                                addLog(LogLevel.OK, "Saved '$finalName' (${files.size} file(s)) to Projects.")
                                                notify("Build complete via ${result.usedModel}")
                                            } else {
                                                buildStatusText = "Build failed"
                                                notify(result.error.take(90))
                                            }
                                        }
                                    },
                                    onSaveProject = {
                                        if (lastOutput.isNotBlank()) {
                                            val finalName = projectName.trim().ifBlank { "Minx${lastOutputMode.shortLabel}" }
                                            val files = extractGeneratedFiles(lastOutput, lastOutputMode, finalName)
                                            val project = SavedProject(
                                                id = UUID.randomUUID().toString(),
                                                name = finalName,
                                                modeId = lastOutputMode.id,
                                                modelId = lastOutputModel.ifBlank { selectedModelId },
                                                prompt = promptText.trim(),
                                                output = lastOutput,
                                                createdAt = nowDateTime(),
                                                githubUrl = lastGithubUrl,
                                                fileCount = files.size
                                            )
                                            savedProjects.add(0, project)
                                            persistSavedProjects(prefs, savedProjects)
                                            addLog(LogLevel.OK, "Saved snapshot '$finalName' to Projects.")
                                            notify("Saved to Projects")
                                        }
                                    },
                                    onPushGithub = {
                                        if (isPushingGithub || lastOutput.isBlank()) return@BuildTab
                                        if (githubToken.isBlank()) {
                                            notify("Add your GitHub Token (PAT) in Settings")
                                            currentTab = StudioTab.SETTINGS
                                            return@BuildTab
                                        }
                                        isPushingGithub = true
                                        val finalName = projectName.trim().ifBlank { "minx-project" }
                                        val files = extractGeneratedFiles(lastOutput, lastOutputMode, finalName)
                                        scope.launch {
                                            val (ok, msgOrUrl) = pushFilesToGitHub(
                                                token = githubToken,
                                                ownerHint = githubOwner,
                                                projectName = finalName,
                                                files = files,
                                                onLog = { lvl, msg -> addLog(lvl, msg) }
                                            )
                                            isPushingGithub = false
                                            if (ok) {
                                                lastGithubUrl = msgOrUrl
                                                notify("Pushed to GitHub!")
                                            } else {
                                                notify(msgOrUrl.take(90))
                                            }
                                        }
                                    }
                                )

                                StudioTab.PROJECTS -> ProjectsTab(
                                    projects = savedProjects,
                                    onLoadIntoBuild = { proj ->
                                        projectName = proj.name
                                        selectedMode = BuildMode.fromId(proj.modeId)
                                        promptText = proj.prompt
                                        lastOutput = proj.output
                                        lastOutputModel = proj.modelId
                                        lastOutputMode = BuildMode.fromId(proj.modeId)
                                        lastGithubUrl = proj.githubUrl
                                        currentTab = StudioTab.BUILD
                                        addLog(LogLevel.INFO, "Loaded '${proj.name}' into Build tab.")
                                    },
                                    onDeleteProject = { proj ->
                                        savedProjects.removeAll { it.id == proj.id }
                                        persistSavedProjects(prefs, savedProjects)
                                        addLog(LogLevel.INFO, "Deleted project '${proj.name}'.")
                                        notify("Deleted ${proj.name}")
                                    },
                                    onGoToBuild = { currentTab = StudioTab.BUILD }
                                )

                                StudioTab.CONSOLE -> ConsoleTab(
                                    logs = consoleLogs,
                                    activeModelId = selectedModelId,
                                    autoFallback = autoFallback,
                                    lastHttpStatus = lastHttpStatus,
                                    onClearLogs = {
                                        consoleLogs.clear()
                                        addLog(LogLevel.INFO, "Console cleared.")
                                    },
                                    onPingConfig = {
                                        addLog(LogLevel.INFO, "--- Studio Diagnostics ---")
                                        addLog(LogLevel.INFO, "Model: $selectedModelId | Fallback: ${if (autoFallback) "ON" else "OFF"}")
                                        addLog(if (geminiApiKey.isNotBlank()) LogLevel.OK else LogLevel.WARN, "Gemini Key: ${if (geminiApiKey.isNotBlank()) "Configured (${geminiApiKey.length} chars)" else "Missing"}")
                                        addLog(if (githubToken.isNotBlank()) LogLevel.OK else LogLevel.INFO, "GitHub PAT: ${if (githubToken.isNotBlank()) "Configured" else "Not set"}")
                                        addLog(LogLevel.INFO, "Theme: ${themePreset.label} | Accent: $primaryAccentHex | Liquid: $liquidButtonHex")
                                        addLog(LogLevel.OK, "Saved projects: ${savedProjects.size}")
                                    }
                                )

                                StudioTab.SETTINGS -> SettingsTab(
                                    geminiApiKey = geminiApiKey,
                                    githubToken = githubToken,
                                    githubOwner = githubOwner,
                                    selectedModelId = selectedModelId,
                                    autoFallback = autoFallback,
                                    themePreset = themePreset,
                                    primaryAccentHex = primaryAccentHex,
                                    liquidButtonHex = liquidButtonHex,
                                    animationsEnabled = animationsEnabled,
                                    projectCount = savedProjects.size,
                                    logCount = consoleLogs.size,
                                    onSaveCredentials = { newKey, newToken, newOwner ->
                                        geminiApiKey = newKey.trim()
                                        githubToken = newToken.trim()
                                        githubOwner = newOwner.trim()
                                        prefs.putString(KEY_GEMINI_API, geminiApiKey)
                                        prefs.putString(KEY_GITHUB_TOKEN, githubToken)
                                        prefs.putString(KEY_GITHUB_OWNER, githubOwner)
                                        addLog(LogLevel.OK, "Credentials saved securely in SharedPreferences.")
                                        notify("Credentials saved!")
                                    },
                                    onClearGeminiKey = {
                                        geminiApiKey = ""
                                        prefs.remove(KEY_GEMINI_API)
                                        addLog(LogLevel.INFO, "Gemini API key cleared.")
                                        notify("Gemini API key cleared")
                                    },
                                    onClearGithubToken = {
                                        githubToken = ""
                                        prefs.remove(KEY_GITHUB_TOKEN)
                                        addLog(LogLevel.INFO, "GitHub token cleared.")
                                        notify("GitHub token cleared")
                                    },
                                    onTestGemini = { keyToTest, callback ->
                                        scope.launch {
                                            val res = testGeminiConnection(keyToTest, selectedModelId) { lvl, msg ->
                                                addLog(lvl, msg)
                                            }
                                            callback(res.first, res.second)
                                        }
                                    },
                                    onTestGithub = { tokenToTest, callback ->
                                        scope.launch {
                                            val res = verifyGitHubToken(tokenToTest) { lvl, msg ->
                                                addLog(lvl, msg)
                                            }
                                            if (res.first && githubOwner.isBlank()) {
                                                githubOwner = res.second
                                                prefs.putString(KEY_GITHUB_OWNER, res.second)
                                            }
                                            callback(res.first, if (res.first) "Connected as @${res.second}" else res.second)
                                        }
                                    },
                                    onSelectModel = { modelId ->
                                        selectedModelId = modelId
                                        prefs.putString(KEY_GEMINI_MODEL, modelId)
                                        addLog(LogLevel.INFO, "Default model set to $modelId")
                                    },
                                    onToggleFallback = { enabled ->
                                        autoFallback = enabled
                                        prefs.putBool(KEY_AUTO_FALLBACK, enabled)
                                        addLog(LogLevel.INFO, "Auto-fallback ${if (enabled) "enabled" else "disabled"}.")
                                    },
                                    onSelectThemePreset = { preset ->
                                        themePreset = preset
                                        primaryAccentHex = preset.defaultPrimaryHex
                                        liquidButtonHex = preset.defaultLiquidHex
                                        prefs.putString(KEY_THEME_PRESET, preset.id)
                                        prefs.putString(KEY_PRIMARY_ACCENT, primaryAccentHex)
                                        prefs.putString(KEY_LIQUID_BUTTON_COLOR, liquidButtonHex)
                                        addLog(LogLevel.INFO, "Applied theme preset: ${preset.label}")
                                    },
                                    onSelectPrimaryAccent = { hex ->
                                        primaryAccentHex = hex
                                        prefs.putString(KEY_PRIMARY_ACCENT, hex)
                                    },
                                    onSelectLiquidColor = { hex ->
                                        liquidButtonHex = hex
                                        prefs.putString(KEY_LIQUID_BUTTON_COLOR, hex)
                                    },
                                    onToggleAnimations = { enabled ->
                                        animationsEnabled = enabled
                                        prefs.putBool(KEY_ANIMATIONS_ENABLED, enabled)
                                    },
                                    onResetTheme = {
                                        themePreset = ThemePreset.OBSIDIAN_CYAN
                                        primaryAccentHex = DEFAULT_PRIMARY_HEX
                                        liquidButtonHex = DEFAULT_LIQUID_HEX
                                        animationsEnabled = true
                                        prefs.putString(KEY_THEME_PRESET, ThemePreset.OBSIDIAN_CYAN.id)
                                        prefs.putString(KEY_PRIMARY_ACCENT, DEFAULT_PRIMARY_HEX)
                                        prefs.putString(KEY_LIQUID_BUTTON_COLOR, DEFAULT_LIQUID_HEX)
                                        prefs.putBool(KEY_ANIMATIONS_ENABLED, true)
                                        notify("Theme reset to Liquid Cyan default")
                                    },
                                    onReplaySplash = { showSplash = true },
                                    onClearLogs = {
                                        consoleLogs.clear()
                                        addLog(LogLevel.INFO, "Console logs cleared from Settings.")
                                        notify("Logs cleared")
                                    }
                                )
                            }
                        }
                    }
                }

                // Smooth animated startup splash overlay
                AnimatedVisibility(
                    visible = showSplash,
                    enter = fadeIn(tween(180)),
                    exit = fadeOut(tween(420)) + scaleOut(targetScale = 1.06f, animationSpec = tween(420))
                ) {
                    SplashLogoOverlay(
                        onFinished = { showSplash = false }
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Liquid / Glassmorphic Shared Components & Animated Splash
// ---------------------------------------------------------------------------

@Composable
private fun LiquidBackground(modifier: Modifier = Modifier) {
    val palette = LocalLiquidPalette.current
    val phase = if (palette.animationsEnabled) {
        val transition = rememberInfiniteTransition(label = "liquidBg")
        val animated by transition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 14_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "liquidPhase"
        )
        animated
    } else {
        0.6f
    }

    Canvas(
        modifier = modifier.background(
            Brush.verticalGradient(listOf(palette.bgTop, palette.bgBottom, palette.bgTop))
        )
    ) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        // Orb 1: Primary accent drift
        val orb1 = Offset(
            x = w * (0.22f + 0.14f * cos(phase)),
            y = h * (0.18f + 0.08f * sin(phase * 0.9f))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(palette.primary.copy(alpha = 0.24f), Color.Transparent),
                center = orb1,
                radius = w * 0.72f
            ),
            radius = w * 0.72f,
            center = orb1
        )

        // Orb 2: Liquid button color drift
        val orb2 = Offset(
            x = w * (0.80f + 0.12f * sin(phase * 0.8f)),
            y = h * (0.55f + 0.14f * cos(phase * 0.7f))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(palette.liquidButton.copy(alpha = 0.22f), Color.Transparent),
                center = orb2,
                radius = w * 0.68f
            ),
            radius = w * 0.68f,
            center = orb2
        )

        // Orb 3: Soft bottom glow
        val orb3 = Offset(
            x = w * (0.35f + 0.16f * sin(phase + 1.4f)),
            y = h * 0.90f
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(palette.primary.copy(alpha = 0.14f), Color.Transparent),
                center = orb3,
                radius = w * 0.62f
            ),
            radius = w * 0.62f,
            center = orb3
        )
    }
}

@Composable
private fun SplashLogoOverlay(onFinished: () -> Unit) {
    val palette = LocalLiquidPalette.current
    var started by remember { mutableStateOf(false) }

    val logoScale by animateFloatAsState(
        targetValue = if (started) 1f else 0.58f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "splashScale"
    )
    val logoAlpha by animateFloatAsState(
        targetValue = if (started) 1f else 0f,
        animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
        label = "splashAlpha"
    )
    val progressFill by animateFloatAsState(
        targetValue = if (started) 1f else 0f,
        animationSpec = tween(durationMillis = 1280, easing = FastOutSlowInEasing),
        label = "splashProgress"
    )

    val pulseTransition = rememberInfiniteTransition(label = "splashPulse")
    val ringPulse by pulseTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ringPulse"
    )

    LaunchedEffect(Unit) {
        started = true
        delay(1550L)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(palette.bgTop, palette.bgBottom, palette.bgTop)
                )
            )
            .clickable { onFinished() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .padding(32.dp)
                .alpha(logoAlpha)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(164.dp)
            ) {
                Canvas(
                    modifier = Modifier
                        .size(164.dp)
                        .scale(ringPulse)
                ) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                palette.primary.copy(alpha = 0.36f),
                                palette.liquidButton.copy(alpha = 0.14f),
                                Color.Transparent
                            )
                        )
                    )
                }

                MinxHexLogo(
                    primary = palette.primary,
                    secondary = palette.liquidButton,
                    modifier = Modifier
                        .size(116.dp)
                        .scale(logoScale)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            AnimatedVisibility(
                visible = started,
                enter = fadeIn(tween(520, delayMillis = 160)) + scaleIn(
                    initialScale = 0.92f,
                    animationSpec = tween(520, delayMillis = 160)
                )
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "MINX AI STUDIO",
                        color = palette.textPrimary,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 3.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Liquid Neural Forge • Gemini 4",
                        color = palette.primary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 1.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Box(
                modifier = Modifier
                    .width(180.dp)
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.12f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progressFill.coerceIn(0f, 1f))
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(palette.primary, palette.liquidButton)
                            )
                        )
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Tap anywhere to skip",
                color = palette.textMuted,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun MinxHexLogo(
    primary: Color,
    secondary: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val r = minOf(w, h) * 0.45f

        val hex = Path().apply {
            for (i in 0 until 6) {
                val angle = (PI / 3.0 * i) - (PI / 2.0)
                val x = cx + (r * cos(angle)).toFloat()
                val y = cy + (r * sin(angle)).toFloat()
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }

        drawPath(
            path = hex,
            brush = Brush.linearGradient(
                listOf(Color(0xD80A1128), Color(0xEC060B1A))
            )
        )
        drawPath(
            path = hex,
            brush = Brush.linearGradient(listOf(primary, secondary)),
            style = Stroke(width = w * 0.045f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        val monogram = Path().apply {
            moveTo(cx - w * 0.22f, cy + h * 0.19f)
            lineTo(cx - w * 0.22f, cy - h * 0.17f)
            lineTo(cx, cy + h * 0.06f)
            lineTo(cx + w * 0.22f, cy - h * 0.17f)
            lineTo(cx + w * 0.22f, cy + h * 0.19f)
        }
        drawPath(
            path = monogram,
            brush = Brush.linearGradient(listOf(primary, Color.White, secondary)),
            style = Stroke(width = w * 0.085f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        drawCircle(
            color = primary,
            radius = w * 0.042f,
            center = Offset(cx, cy - h * 0.26f)
        )
    }
}

@Composable
private fun GlassCard(
    modifier: Modifier = Modifier,
    glowColor: Color? = null,
    borderAlpha: Float = 0.42f,
    cornerRadius: Dp = 20.dp,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val palette = LocalLiquidPalette.current
    val activeGlow = glowColor ?: palette.primary
    val shape = RoundedCornerShape(cornerRadius)

    val borderBrush = Brush.linearGradient(
        listOf(
            activeGlow.copy(alpha = borderAlpha),
            palette.liquidButton.copy(alpha = borderAlpha * 0.55f),
            Color.White.copy(alpha = 0.12f)
        )
    )

    val cardModifier = modifier
        .clip(shape)
        .background(
            Brush.linearGradient(
                listOf(
                    palette.cardSurface.copy(alpha = 0.82f),
                    palette.bgTop.copy(alpha = 0.72f)
                )
            )
        )
        .border(BorderStroke(1.1.dp, borderBrush), shape)
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
        .padding(contentPadding)

    Box(modifier = cardModifier) {
        content()
    }
}

@Composable
private fun LiquidButton(
    text: String,
    icon: ImageVector? = null,
    loading: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalLiquidPalette.current
    val shape = RoundedCornerShape(16.dp)
    val contentColor = contrastTextOn(palette.primary)

    val brush = if (enabled) {
        Brush.horizontalGradient(listOf(palette.primary, palette.liquidButton))
    } else {
        Brush.horizontalGradient(
            listOf(
                palette.primary.copy(alpha = 0.35f),
                palette.liquidButton.copy(alpha = 0.35f)
            )
        )
    }

    Box(
        modifier = modifier
            .height(52.dp)
            .clip(shape)
            .background(brush)
            .border(
                BorderStroke(
                    1.dp,
                    Brush.horizontalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.45f),
                            palette.primary.copy(alpha = 0.3f)
                        )
                    )
                ),
                shape
            )
            .clickable(enabled = enabled && !loading, onClick = onClick)
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (loading) {
                CircularProgressIndicator(
                    color = contentColor,
                    strokeWidth = 2.2.dp,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
            } else if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                color = contentColor,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PillBadge(
    text: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = color.copy(alpha = 0.16f),
        shape = CircleShape,
        border = BorderStroke(0.8.dp, color.copy(alpha = 0.48f))
    ) {
        Text(
            text = text,
            color = color,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun glassFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = LocalLiquidPalette.current.primary,
    unfocusedBorderColor = Color.White.copy(alpha = 0.18f),
    focusedLabelColor = LocalLiquidPalette.current.primary,
    unfocusedLabelColor = LocalLiquidPalette.current.textSecondary,
    cursorColor = LocalLiquidPalette.current.primary,
    focusedTextColor = LocalLiquidPalette.current.textPrimary,
    unfocusedTextColor = LocalLiquidPalette.current.textPrimary,
    focusedContainerColor = Color(0x55040814),
    unfocusedContainerColor = Color(0x44040814)
)

@Composable
private fun StudioHeader(
    activeModel: GeminiModelSpec,
    hasApiKey: Boolean,
    onModelChipClick: () -> Unit,
    onKeyBadgeClick: () -> Unit
) {
    val palette = LocalLiquidPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        MinxHexLogo(
            primary = palette.primary,
            secondary = palette.liquidButton,
            modifier = Modifier.size(34.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Minx AI Studio",
                color = palette.textPrimary,
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )
            Text(
                text = activeModel.displayName,
                color = palette.primary,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.clickable { onModelChipClick() }
            )
        }
        Surface(
            color = (if (hasApiKey) palette.success else palette.warning).copy(alpha = 0.15f),
            shape = CircleShape,
            border = BorderStroke(
                0.9.dp,
                (if (hasApiKey) palette.success else palette.warning).copy(alpha = 0.5f)
            ),
            modifier = Modifier.clickable { onKeyBadgeClick() }
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = if (hasApiKey) Icons.Default.CheckCircle else Icons.Default.Key,
                    contentDescription = null,
                    tint = if (hasApiKey) palette.success else palette.warning,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = if (hasApiKey) "API Ready" else "Add Key",
                    color = if (hasApiKey) palette.success else palette.warning,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun LiquidBottomNav(
    currentTab: StudioTab,
    projectCount: Int,
    errorCount: Int,
    onSelect: (StudioTab) -> Unit
) {
    val palette = LocalLiquidPalette.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(Color.Transparent, palette.bgTop.copy(alpha = 0.92f))
                )
            )
            .border(
                BorderStroke(
                    0.8.dp,
                    Brush.horizontalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.08f),
                            palette.primary.copy(alpha = 0.35f),
                            palette.liquidButton.copy(alpha = 0.35f),
                            Color.White.copy(alpha = 0.08f)
                        )
                    )
                )
            )
    ) {
        NavigationBar(
            containerColor = palette.cardSurface.copy(alpha = 0.72f),
            tonalElevation = 0.dp
        ) {
            StudioTab.entries.forEach { tab ->
                val selected = tab == currentTab
                NavigationBarItem(
                    selected = selected,
                    onClick = { onSelect(tab) },
                    icon = {
                        Box(contentAlignment = Alignment.TopEnd) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label,
                                modifier = Modifier.size(22.dp)
                            )
                            if (tab == StudioTab.PROJECTS && projectCount > 0 && !selected) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(palette.primary)
                                )
                            } else if (tab == StudioTab.CONSOLE && errorCount > 0 && !selected) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(palette.error)
                                )
                            }
                        }
                    },
                    label = {
                        Text(
                            text = tab.label,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = palette.primary,
                        selectedTextColor = palette.primary,
                        indicatorColor = palette.primary.copy(alpha = 0.16f),
                        unselectedIconColor = palette.textMuted,
                        unselectedTextColor = palette.textMuted
                    )
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// TAB 1: Build Tab (Modes, Gemini 4/3.x Selector, Prompt, Result & GitHub Push)
// ---------------------------------------------------------------------------

@Composable
private fun BuildTab(
    selectedMode: BuildMode,
    onSelectMode: (BuildMode) -> Unit,
    selectedModelId: String,
    onSelectModel: (String) -> Unit,
    autoFallback: Boolean,
    onToggleFallback: (Boolean) -> Unit,
    projectName: String,
    onProjectNameChange: (String) -> Unit,
    promptText: String,
    onPromptChange: (String) -> Unit,
    hasApiKey: Boolean,
    hasGithubToken: Boolean,
    isBuilding: Boolean,
    isPushingGithub: Boolean,
    buildStatusText: String,
    lastOutput: String,
    lastOutputModel: String,
    lastOutputMode: BuildMode,
    lastGithubUrl: String,
    onOpenSettings: () -> Unit,
    onGenerate: () -> Unit,
    onSaveProject: () -> Unit,
    onPushGithub: () -> Unit
) {
    val palette = LocalLiquidPalette.current
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    var modelDropdownExpanded by remember { mutableStateOf(false) }
    val activeModel = GeminiModelSpec.fromId(selectedModelId)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Missing key callout banner
        AnimatedVisibility(visible = !hasApiKey) {
            GlassCard(
                glowColor = palette.warning,
                borderAlpha = 0.55f,
                contentPadding = PaddingValues(14.dp),
                onClick = onOpenSettings
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Key,
                        contentDescription = null,
                        tint = palette.warning,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Gemini API Key Required",
                            color = palette.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Text(
                            text = "Tap here to enter your key in Settings and unlock live builds.",
                            color = palette.textSecondary,
                            fontSize = 11.sp
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = palette.warning,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // 1. Gemini Model Selector Card
        GlassCard(borderAlpha = 0.50f) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { modelDropdownExpanded = !modelDropdownExpanded },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.primary.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Memory,
                            contentDescription = null,
                            tint = palette.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = activeModel.displayName,
                                color = palette.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            PillBadge(activeModel.badge, palette.primary)
                        }
                        Text(
                            text = activeModel.id + if (autoFallback) " • Auto-fallback ON" else "",
                            color = palette.textSecondary,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = if (modelDropdownExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = "Choose model",
                        tint = palette.primary
                    )
                }

                // Quick horizontal chips
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GeminiModelSpec.entries.forEach { spec ->
                        val isSelected = spec.id == selectedModelId
                        Surface(
                            color = if (isSelected) palette.primary.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.05f),
                            shape = CircleShape,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) palette.primary else Color.White.copy(alpha = 0.14f)
                            ),
                            modifier = Modifier.clickable { onSelectModel(spec.id) }
                        ) {
                            Text(
                                text = spec.id,
                                color = if (isSelected) palette.primary else palette.textSecondary,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                AnimatedVisibility(
                    visible = modelDropdownExpanded,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(
                        modifier = Modifier.padding(top = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GeminiModelSpec.entries.forEach { spec ->
                            val selected = spec.id == selectedModelId
                            Surface(
                                color = if (selected) palette.primary.copy(alpha = 0.14f) else Color(0x40050914),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) palette.primary.copy(alpha = 0.8f) else Color.White.copy(alpha = 0.10f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onSelectModel(spec.id)
                                        modelDropdownExpanded = false
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = spec.displayName,
                                                color = if (selected) palette.primary else palette.textPrimary,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            PillBadge(spec.badge, if (selected) palette.primary else palette.liquidButton)
                                        }
                                        Text(
                                            text = spec.description,
                                            color = palette.textSecondary,
                                            fontSize = 11.sp
                                        )
                                    }
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = palette.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Safe Auto-Fallback (429 / 503)",
                                    color = palette.textPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Automatically retries the next Gemini model when rate-limited.",
                                    color = palette.textMuted,
                                    fontSize = 10.sp
                                )
                            }
                            Switch(
                                checked = autoFallback,
                                onCheckedChange = onToggleFallback,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = contrastTextOn(palette.primary),
                                    checkedTrackColor = palette.primary,
                                    uncheckedThumbColor = palette.textSecondary,
                                    uncheckedTrackColor = Color.White.copy(alpha = 0.12f)
                                )
                            )
                        }
                    }
                }
            }
        }

        // 2. Build Modes Selector (2x2 Grid of Glowing Cards)
        Text(
            text = "BUILD MODE",
            color = palette.textSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.4.sp,
            modifier = Modifier.padding(start = 4.dp)
        )

        val rows = BuildMode.entries.chunked(2)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            rows.forEach { rowModes ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowModes.forEach { mode ->
                        val selected = mode == selectedMode
                        GlassCard(
                            modifier = Modifier.weight(1f),
                            glowColor = if (selected) palette.primary else palette.liquidButton,
                            borderAlpha = if (selected) 0.92f else 0.24f,
                            cornerRadius = 18.dp,
                            contentPadding = PaddingValues(13.dp),
                            onClick = { onSelectMode(mode) }
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                if (selected) palette.primary.copy(alpha = 0.24f)
                                                else Color.White.copy(alpha = 0.08f)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = mode.icon,
                                            contentDescription = mode.title,
                                            tint = if (selected) palette.primary else palette.textSecondary,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = palette.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = mode.title,
                                    color = if (selected) palette.textPrimary else palette.textSecondary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    maxLines = 1
                                )
                                Text(
                                    text = mode.subtitle,
                                    color = if (selected) palette.primary else palette.textMuted,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Forge Prompt Composer
        GlassCard(borderAlpha = 0.45f) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Project Blueprint",
                        color = palette.textPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    PillBadge(selectedMode.shortLabel.uppercase(Locale.US), palette.liquidButton)
                }

                OutlinedTextField(
                    value = projectName,
                    onValueChange = onProjectNameChange,
                    label = { Text("Project Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = glassFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = promptText,
                    onValueChange = onPromptChange,
                    label = { Text("Describe your ${selectedMode.shortLabel.lowercase(Locale.US)}...") },
                    placeholder = { Text(selectedMode.samplePrompt, fontSize = 12.sp, color = palette.textMuted) },
                    minLines = 4,
                    maxLines = 7,
                    shape = RoundedCornerShape(14.dp),
                    colors = glassFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                // Quick Idea Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    selectedMode.ideas.forEach { idea ->
                        Surface(
                            color = palette.liquidButton.copy(alpha = 0.14f),
                            shape = CircleShape,
                            border = BorderStroke(0.8.dp, palette.liquidButton.copy(alpha = 0.45f)),
                            modifier = Modifier.clickable {
                                onPromptChange("Create a complete $idea for ${selectedMode.subtitle} with modern architecture, clean code, and full config files.")
                            }
                        ) {
                            Text(
                                text = "+ $idea",
                                color = palette.textPrimary,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                LiquidButton(
                    text = if (isBuilding) "Forging Build..." else "Generate with ${activeModel.displayName}",
                    icon = Icons.Default.AutoAwesome,
                    loading = isBuilding,
                    onClick = onGenerate,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = buildStatusText,
                    color = if (isBuilding) palette.primary else palette.textMuted,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // 4. Output Preview & Actions Card
        AnimatedVisibility(
            visible = lastOutput.isNotBlank(),
            enter = fadeIn() + expandVertically(),
            exit = fadeOut()
        ) {
            val extractedFiles = remember(lastOutput, lastOutputMode, projectName) {
                extractGeneratedFiles(lastOutput, lastOutputMode, projectName)
            }
            GlassCard(
                glowColor = palette.success,
                borderAlpha = 0.55f
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Generated Output",
                                color = palette.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = "${lastOutputModel.ifBlank { selectedModelId }} • ${extractedFiles.size} file(s)",
                                color = palette.success,
                                fontSize = 11.sp
                            )
                        }
                        PillBadge(lastOutputMode.shortLabel.uppercase(Locale.US), palette.primary)
                    }

                    // Extracted file pills
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        extractedFiles.forEach { file ->
                            Surface(
                                color = Color.White.copy(alpha = 0.07f),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(0.6.dp, palette.primary.copy(alpha = 0.35f))
                            ) {
                                Text(
                                    text = file.path.substringAfterLast('/'),
                                    color = palette.textPrimary,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xBB03060E))
                            .border(BorderStroke(0.8.dp, Color.White.copy(alpha = 0.12f)), RoundedCornerShape(12.dp))
                            .verticalScroll(rememberScrollState())
                            .horizontalScroll(rememberScrollState())
                            .padding(12.dp)
                    ) {
                        SelectionContainer {
                            Text(
                                text = lastOutput,
                                color = Color(0xFFD6E4FF),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { copyToClipboard(context, projectName, lastOutput) },
                            border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.ContentCopy, null, tint = palette.primary, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Copy", color = palette.textPrimary, fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = onSaveProject,
                            border = BorderStroke(1.dp, palette.liquidButton.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Save, null, tint = palette.liquidButton, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Save", color = palette.textPrimary, fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = { shareText(context, projectName, lastOutput) },
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Share, null, tint = palette.textSecondary, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Share", color = palette.textPrimary, fontSize = 12.sp)
                        }
                    }

                    LiquidButton(
                        text = when {
                            isPushingGithub -> "Pushing to GitHub..."
                            hasGithubToken -> "Push ${extractedFiles.size} File(s) to GitHub"
                            else -> "Connect GitHub Token in Settings"
                        },
                        icon = Icons.Default.Upload,
                        loading = isPushingGithub,
                        onClick = onPushGithub,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (lastGithubUrl.isNotBlank()) {
                        OutlinedButton(
                            onClick = { openUrlSafe(context, lastGithubUrl) },
                            border = BorderStroke(1.dp, palette.success.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.OpenInBrowser, null, tint = palette.success, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Open Repository", color = palette.success, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// TAB 2: Projects Tab
// ---------------------------------------------------------------------------

@Composable
private fun ProjectsTab(
    projects: List<SavedProject>,
    onLoadIntoBuild: (SavedProject) -> Unit,
    onDeleteProject: (SavedProject) -> Unit,
    onGoToBuild: () -> Unit
) {
    val palette = LocalLiquidPalette.current
    val context = LocalContext.current
    var search by remember { mutableStateOf("") }
    var filterMode by remember { mutableStateOf<String>("all") }
    var expandedId by remember { mutableStateOf<String?>(null) }
    var deleteCandidate by remember { mutableStateOf<SavedProject?>(null) }

    val filtered = projects.filter { p ->
        val modeOk = filterMode == "all" || p.modeId.equals(filterMode, ignoreCase = true)
        val q = search.trim()
        val queryOk = q.isBlank() ||
            p.name.contains(q, ignoreCase = true) ||
            p.prompt.contains(q, ignoreCase = true) ||
            p.modelId.contains(q, ignoreCase = true)
        modeOk && queryOk
    }

    if (deleteCandidate != null) {
        AlertDialog(
            onDismissRequest = { deleteCandidate = null },
            containerColor = palette.cardSurface,
            title = { Text("Delete Project?", color = palette.textPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Remove '${deleteCandidate?.name}' from saved projects?",
                    color = palette.textSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    deleteCandidate?.let { onDeleteProject(it) }
                    deleteCandidate = null
                }) {
                    Text("Delete", color = palette.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteCandidate = null }) {
                    Text("Cancel", color = palette.textSecondary)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text("Search projects, prompts, models...") },
            leadingIcon = { Icon(Icons.Default.Search, null, tint = palette.primary) },
            trailingIcon = {
                if (search.isNotBlank()) {
                    IconButton(onClick = { search = "" }) {
                        Icon(Icons.Default.Clear, null, tint = palette.textMuted)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = glassFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val filters = listOf("all" to "All (${projects.size})") +
                BuildMode.entries.map { it.id to it.shortLabel }
            filters.forEach { (id, label) ->
                val selected = filterMode == id
                Surface(
                    color = if (selected) palette.primary.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.06f),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, if (selected) palette.primary else Color.White.copy(alpha = 0.14f)),
                    modifier = Modifier.clickable { filterMode = id }
                ) {
                    Text(
                        text = label,
                        color = if (selected) palette.primary else palette.textSecondary,
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(28.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Folder,
                        contentDescription = null,
                        tint = palette.primary.copy(alpha = 0.7f),
                        modifier = Modifier.size(46.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (projects.isEmpty()) "No Projects Forged Yet" else "No Matching Projects",
                        color = palette.textPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Generate a plugin, app, script, or launcher in the Build tab to save it automatically here.",
                        color = palette.textSecondary,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    LiquidButton(
                        text = "Start Building",
                        icon = Icons.Default.AutoAwesome,
                        onClick = onGoToBuild
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(filtered, key = { it.id }) { proj ->
                    val mode = BuildMode.fromId(proj.modeId)
                    val expanded = expandedId == proj.id
                    GlassCard(
                        borderAlpha = if (expanded) 0.75f else 0.36f,
                        onClick = { expandedId = if (expanded) null else proj.id }
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(palette.primary.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(mode.icon, null, tint = palette.primary, modifier = Modifier.size(20.dp))
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = proj.name,
                                        color = palette.textPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${proj.createdAt} • ${proj.modelId} • ${proj.fileCount} file(s)",
                                        color = palette.textSecondary,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                PillBadge(mode.shortLabel.uppercase(Locale.US), palette.liquidButton)
                            }

                            if (proj.prompt.isNotBlank()) {
                                Text(
                                    text = proj.prompt,
                                    color = palette.textMuted,
                                    fontSize = 12.sp,
                                    maxLines = if (expanded) 6 else 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            AnimatedVisibility(visible = expanded) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(160.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color(0xAA03060E))
                                            .verticalScroll(rememberScrollState())
                                            .padding(10.dp)
                                    ) {
                                        Text(
                                            text = proj.output,
                                            color = Color(0xFFD6E4FF),
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 10.sp,
                                            lineHeight = 14.sp
                                        )
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = { onLoadIntoBuild(proj) },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = palette.primary,
                                                contentColor = contrastTextOn(palette.primary)
                                            ),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Default.PlayArrow, null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Load", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                        IconButton(onClick = { copyToClipboard(context, proj.name, proj.output) }) {
                                            Icon(Icons.Default.ContentCopy, "Copy", tint = palette.primary)
                                        }
                                        IconButton(onClick = { shareText(context, proj.name, proj.output) }) {
                                            Icon(Icons.Default.Share, "Share", tint = palette.textSecondary)
                                        }
                                        if (proj.githubUrl.isNotBlank()) {
                                            IconButton(onClick = { openUrlSafe(context, proj.githubUrl) }) {
                                                Icon(Icons.Default.OpenInBrowser, "GitHub", tint = palette.success)
                                            }
                                        }
                                        IconButton(onClick = { deleteCandidate = proj }) {
                                            Icon(Icons.Default.Delete, "Delete", tint = palette.error)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// TAB 3: Live Console Tab
// ---------------------------------------------------------------------------

@Composable
private fun ConsoleTab(
    logs: List<ConsoleEntry>,
    activeModelId: String,
    autoFallback: Boolean,
    lastHttpStatus: String,
    onClearLogs: () -> Unit,
    onPingConfig: () -> Unit
) {
    val palette = LocalLiquidPalette.current
    val context = LocalContext.current
    val listState = rememberLazyListState()
    var levelFilter by remember { mutableStateOf<LogLevel?>(null) }

    val filtered = if (levelFilter == null) logs else logs.filter { it.level == levelFilter }

    LaunchedEffect(filtered.size) {
        if (filtered.isNotEmpty()) {
            try {
                listState.animateScrollToItem(filtered.lastIndex)
            } catch (_: Throwable) {
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Telemetry strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GlassCard(
                modifier = Modifier.weight(1f),
                cornerRadius = 14.dp,
                contentPadding = PaddingValues(10.dp)
            ) {
                Column {
                    Text("MODEL", color = palette.textMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Text(
                        text = activeModelId.removePrefix("gemini-"),
                        color = palette.primary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
            GlassCard(
                modifier = Modifier.weight(1f),
                cornerRadius = 14.dp,
                contentPadding = PaddingValues(10.dp)
            ) {
                Column {
                    Text("FALLBACK", color = palette.textMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Text(
                        text = if (autoFallback) "429/503 ON" else "OFF",
                        color = if (autoFallback) palette.success else palette.warning,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            GlassCard(
                modifier = Modifier.weight(0.8f),
                cornerRadius = 14.dp,
                contentPadding = PaddingValues(10.dp)
            ) {
                Column {
                    Text("LAST", color = palette.textMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Text(
                        text = lastHttpStatus,
                        color = palette.textPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Filter row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                color = if (levelFilter == null) palette.primary.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.06f),
                shape = CircleShape,
                border = BorderStroke(1.dp, if (levelFilter == null) palette.primary else Color.White.copy(alpha = 0.14f)),
                modifier = Modifier.clickable { levelFilter = null }
            ) {
                Text(
                    "ALL (${logs.size})",
                    color = if (levelFilter == null) palette.primary else palette.textSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
            LogLevel.entries.forEach { lvl ->
                val selected = levelFilter == lvl
                Surface(
                    color = if (selected) lvl.color.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.05f),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, if (selected) lvl.color else Color.White.copy(alpha = 0.12f)),
                    modifier = Modifier.clickable { levelFilter = if (selected) null else lvl }
                ) {
                    Text(
                        lvl.tag,
                        color = if (selected) lvl.color else palette.textSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }

        // Terminal pane
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            borderAlpha = 0.48f,
            contentPadding = PaddingValues(12.dp)
        ) {
            if (filtered.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No console events for this filter.", color = palette.textMuted, fontSize = 12.sp)
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filtered, key = { it.id }) { entry ->
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = entry.timestamp,
                                color = palette.textMuted,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "[${entry.level.tag}]",
                                color = entry.level.color,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = entry.message,
                                color = Color(0xFFE2E8F0),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                lineHeight = 15.sp,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Action bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onPingConfig,
                border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.55f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.Refresh, null, tint = palette.primary, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(5.dp))
                Text("Diagnose", color = palette.textPrimary, fontSize = 12.sp)
            }
            OutlinedButton(
                onClick = {
                    val dump = logs.joinToString("\n") { "${it.timestamp} [${it.level.tag}] ${it.message}" }
                    copyToClipboard(context, "Minx Console Logs", dump)
                },
                border = BorderStroke(1.dp, palette.liquidButton.copy(alpha = 0.55f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.ContentCopy, null, tint = palette.liquidButton, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(5.dp))
                Text("Copy", color = palette.textPrimary, fontSize = 12.sp)
            }
            OutlinedButton(
                onClick = onClearLogs,
                border = BorderStroke(1.dp, palette.error.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.Delete, null, tint = palette.error, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(5.dp))
                Text("Clear", color = palette.error, fontSize = 12.sp)
            }
        }
    }
}

// ---------------------------------------------------------------------------
// TAB 4: Enhanced Settings Tab (API Keys, GitHub PAT, Live Theme Customizer)
// ---------------------------------------------------------------------------

@Composable
private fun SettingsTab(
    geminiApiKey: String,
    githubToken: String,
    githubOwner: String,
    selectedModelId: String,
    autoFallback: Boolean,
    themePreset: ThemePreset,
    primaryAccentHex: String,
    liquidButtonHex: String,
    animationsEnabled: Boolean,
    projectCount: Int,
    logCount: Int,
    onSaveCredentials: (String, String, String) -> Unit,
    onClearGeminiKey: () -> Unit,
    onClearGithubToken: () -> Unit,
    onTestGemini: (String, (Boolean, String) -> Unit) -> Unit,
    onTestGithub: (String, (Boolean, String) -> Unit) -> Unit,
    onSelectModel: (String) -> Unit,
    onToggleFallback: (Boolean) -> Unit,
    onSelectThemePreset: (ThemePreset) -> Unit,
    onSelectPrimaryAccent: (String) -> Unit,
    onSelectLiquidColor: (String) -> Unit,
    onToggleAnimations: (Boolean) -> Unit,
    onResetTheme: () -> Unit,
    onReplaySplash: () -> Unit,
    onClearLogs: () -> Unit
) {
    val palette = LocalLiquidPalette.current
    var apiInput by remember(geminiApiKey) { mutableStateOf(geminiApiKey) }
    var tokenInput by remember(githubToken) { mutableStateOf(githubToken) }
    var ownerInput by remember(githubOwner) { mutableStateOf(githubOwner) }
    var showApiKey by remember { mutableStateOf(false) }
    var showToken by remember { mutableStateOf(false) }
    var testingGemini by remember { mutableStateOf(false) }
    var testingGithub by remember { mutableStateOf(false) }
    var geminiStatus by remember { mutableStateOf<Pair<Boolean, String>?>(null) }
    var githubStatus by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. API Keys & GitHub PAT Card
        GlassCard(borderAlpha = 0.50f) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Key, null, tint = palette.primary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "API Keys & Tokens",
                        color = palette.textPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        modifier = Modifier.weight(1f)
                    )
                    PillBadge("ENCRYPTED PREFS", palette.success)
                }

                OutlinedTextField(
                    value = apiInput,
                    onValueChange = { apiInput = it },
                    label = { Text("Gemini API Key") },
                    placeholder = { Text("AIza...") },
                    singleLine = true,
                    visualTransformation = if (showApiKey) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showApiKey = !showApiKey }) {
                            Icon(
                                imageVector = if (showApiKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "Toggle key",
                                tint = palette.primary
                            )
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = glassFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            if (testingGemini) return@OutlinedButton
                            testingGemini = true
                            onTestGemini(apiInput) { ok, msg ->
                                testingGemini = false
                                geminiStatus = ok to msg
                            }
                        },
                        border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        if (testingGemini) {
                            CircularProgressIndicator(strokeWidth = 2.dp, color = palette.primary, modifier = Modifier.size(14.dp))
                        } else {
                            Icon(Icons.Default.CheckCircle, null, tint = palette.primary, modifier = Modifier.size(15.dp))
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Test Key", color = palette.textPrimary, fontSize = 12.sp)
                    }
                    TextButton(onClick = {
                        apiInput = ""
                        geminiStatus = null
                        onClearGeminiKey()
                    }) {
                        Text("Clear", color = palette.error, fontSize = 12.sp)
                    }
                }

                geminiStatus?.let { (ok, msg) ->
                    Text(
                        text = msg,
                        color = if (ok) palette.success else palette.error,
                        fontSize = 11.sp
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                OutlinedTextField(
                    value = tokenInput,
                    onValueChange = { tokenInput = it },
                    label = { Text("GitHub Token (PAT)") },
                    placeholder = { Text("ghp_... or github_pat_...") },
                    singleLine = true,
                    visualTransformation = if (showToken) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showToken = !showToken }) {
                            Icon(
                                imageVector = if (showToken) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "Toggle token",
                                tint = palette.liquidButton
                            )
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = glassFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = ownerInput,
                    onValueChange = { ownerInput = it },
                    label = { Text("GitHub Username / Owner (optional)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = glassFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            if (testingGithub) return@OutlinedButton
                            testingGithub = true
                            onTestGithub(tokenInput) { ok, msg ->
                                testingGithub = false
                                githubStatus = ok to msg
                            }
                        },
                        border = BorderStroke(1.dp, palette.liquidButton.copy(alpha = 0.55f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        if (testingGithub) {
                            CircularProgressIndicator(strokeWidth = 2.dp, color = palette.liquidButton, modifier = Modifier.size(14.dp))
                        } else {
                            Icon(Icons.Default.Upload, null, tint = palette.liquidButton, modifier = Modifier.size(15.dp))
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Verify PAT", color = palette.textPrimary, fontSize = 12.sp)
                    }
                    TextButton(onClick = {
                        tokenInput = ""
                        githubStatus = null
                        onClearGithubToken()
                    }) {
                        Text("Clear", color = palette.error, fontSize = 12.sp)
                    }
                }

                githubStatus?.let { (ok, msg) ->
                    Text(
                        text = msg,
                        color = if (ok) palette.success else palette.error,
                        fontSize = 11.sp
                    )
                }

                LiquidButton(
                    text = "Save Credentials",
                    icon = Icons.Default.Save,
                    onClick = { onSaveCredentials(apiInput, tokenInput, ownerInput) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // 2. Theme & Color Customizer (Live Preview!)
        GlassCard(borderAlpha = 0.55f) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Palette, null, tint = palette.primary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Theme & Color Customizer",
                        color = palette.textPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = onResetTheme) {
                        Text("Reset", color = palette.textSecondary, fontSize = 11.sp)
                    }
                }

                // Live Preview Box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(palette.bgTop, palette.cardSurface, palette.bgBottom)
                            )
                        )
                        .border(
                            BorderStroke(
                                1.2.dp,
                                Brush.horizontalGradient(listOf(palette.primary, palette.liquidButton))
                            ),
                            RoundedCornerShape(16.dp)
                        )
                        .padding(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        MinxHexLogo(
                            primary = palette.primary,
                            secondary = palette.liquidButton,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = themePreset.label,
                                color = palette.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "Accent $primaryAccentHex • Liquid $liquidButtonHex",
                                color = palette.textSecondary,
                                fontSize = 10.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(listOf(palette.primary, palette.liquidButton))
                                )
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "LIVE",
                                color = contrastTextOn(palette.primary),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                // Dark / Neon Theme Presets
                Text(
                    text = "DARK / NEON PRESETS",
                    color = palette.textSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                ThemePreset.entries.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pair.forEach { preset ->
                            val selected = preset == themePreset
                            val pColor = safeColor(preset.defaultPrimaryHex, palette.primary)
                            val lColor = safeColor(preset.defaultLiquidHex, palette.liquidButton)
                            val bgPreview = safeColor(preset.bgBottomHex, palette.bgBottom)
                            Surface(
                                color = bgPreview.copy(alpha = 0.85f),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(
                                    if (selected) 1.6.dp else 0.9.dp,
                                    if (selected) pColor else Color.White.copy(alpha = 0.16f)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onSelectThemePreset(preset) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(Brush.linearGradient(listOf(pColor, lColor)))
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = preset.label,
                                        color = palette.textPrimary,
                                        fontSize = 11.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (selected) {
                                        Icon(Icons.Default.Check, null, tint = pColor, modifier = Modifier.size(15.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                // Primary Accent Swatches
                Text(
                    text = "PRIMARY ACCENT COLOR",
                    color = palette.textSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                SwatchRow(
                    swatches = ACCENT_SWATCHES,
                    selectedHex = primaryAccentHex,
                    onSelect = onSelectPrimaryAccent
                )

                // Liquid Button Gradient Swatches
                Text(
                    text = "LIQUID BUTTON COLOR",
                    color = palette.textSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                SwatchRow(
                    swatches = LIQUID_SWATCHES,
                    selectedHex = liquidButtonHex,
                    onSelect = onSelectLiquidColor
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Animated Liquid Orbs",
                            color = palette.textPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Smooth glowing glass backdrop motion.",
                            color = palette.textMuted,
                            fontSize = 11.sp
                        )
                    }
                    Switch(
                        checked = animationsEnabled,
                        onCheckedChange = onToggleAnimations,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = contrastTextOn(palette.primary),
                            checkedTrackColor = palette.primary,
                            uncheckedThumbColor = palette.textSecondary,
                            uncheckedTrackColor = Color.White.copy(alpha = 0.12f)
                        )
                    )
                }
            }
        }

        // 3. Default Gemini Model Preferences
        GlassCard(borderAlpha = 0.40f) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Memory, null, tint = palette.liquidButton, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Default Gemini Model",
                        color = palette.textPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
                GeminiModelSpec.entries.forEach { spec ->
                    val selected = spec.id == selectedModelId
                    Surface(
                        color = if (selected) palette.primary.copy(alpha = 0.14f) else Color(0x33050914),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (selected) palette.primary else Color.White.copy(alpha = 0.1f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectModel(spec.id) }
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = spec.displayName,
                                    color = if (selected) palette.primary else palette.textPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(spec.id, color = palette.textMuted, fontSize = 10.sp)
                            }
                            PillBadge(spec.badge, if (selected) palette.primary else palette.liquidButton)
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Auto-Fallback on 429 / 503", color = palette.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text("Safely falls back across Gemini 4 / 3.x models", color = palette.textMuted, fontSize = 11.sp)
                    }
                    Switch(
                        checked = autoFallback,
                        onCheckedChange = onToggleFallback,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = contrastTextOn(palette.primary),
                            checkedTrackColor = palette.primary,
                            uncheckedThumbColor = palette.textSecondary,
                            uncheckedTrackColor = Color.White.copy(alpha = 0.12f)
                        )
                    )
                }
            }
        }

        // 4. Studio Info & Actions
        GlassCard(borderAlpha = 0.35f) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Info, null, tint = palette.textSecondary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Minx AI Studio • $projectCount Projects • $logCount Logs",
                        color = palette.textSecondary,
                        fontSize = 12.sp
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onReplaySplash,
                        border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.PlayArrow, null, tint = palette.primary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Replay Logo", color = palette.textPrimary, fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = onClearLogs,
                        border = BorderStroke(1.dp, palette.error.copy(alpha = 0.45f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Delete, null, tint = palette.error, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Clear Logs", color = palette.error, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun SwatchRow(
    swatches: List<ColorSwatch>,
    selectedHex: String,
    onSelect: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        swatches.forEach { swatch ->
            val color = safeColor(swatch.hex, Color.Cyan)
            val selected = selectedHex.equals(swatch.hex, ignoreCase = true)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable { onSelect(swatch.hex) }
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(color)
                        .border(
                            BorderStroke(
                                if (selected) 2.6.dp else 1.dp,
                                if (selected) Color.White else Color.White.copy(alpha = 0.25f)
                            ),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (selected) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = swatch.label,
                            tint = contrastTextOn(color),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = swatch.label,
                    color = if (selected) color else LocalLiquidPalette.current.textMuted,
                    fontSize = 9.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}
