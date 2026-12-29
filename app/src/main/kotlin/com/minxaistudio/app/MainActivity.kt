package com.minxaistudio.app

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class LocalThemePreset(
    val id: String,
    val label: String,
    val accentHex: String,
    val liquidButtonHex: String,
    val secondaryHex: String,
    val bgTopHex: String,
    val bgBottomHex: String,
    val glowIntensity: Float
)

private object LocalThemeCatalog {
    val PRESETS = listOf(
        LocalThemePreset("cyber_void", "Cyber Void", "#00E5FF", "#6366F1", "#A855F7", "#050918", "#0D0720", 0.80f),
        LocalThemePreset("nebula_violet", "Nebula Violet", "#EC4899", "#C084FC", "#A855F7", "#0F0820", "#07040F", 0.85f),
        LocalThemePreset("matrix_emerald", "Matrix Emerald", "#10B981", "#06B6D4", "#34D399", "#041612", "#020B09", 0.80f),
        LocalThemePreset("solar_amber", "Solar Amber", "#F59E0B", "#EF4444", "#FB923C", "#180E04", "#0C0602", 0.80f),
        LocalThemePreset("arctic_cobalt", "Arctic Cobalt", "#38BDF8", "#3B82F6", "#818CF8", "#061020", "#030712", 0.78f)
    )

    val ACCENT_SWATCHES = listOf(
        "Cyan" to "#00E5FF",
        "Violet" to "#A855F7",
        "Emerald" to "#10B981",
        "Rose" to "#F43F5E",
        "Amber" to "#F59E0B",
        "Cobalt" to "#3B82F6",
        "Lime" to "#84CC16",
        "Magenta" to "#EC4899"
    )

    val BUTTON_SWATCHES = listOf(
        "Indigo" to "#6366F1",
        "Aqua" to "#06B6D4",
        "Purple" to "#C084FC",
        "Pink" to "#EC4899",
        "Teal" to "#14B8A6",
        "Orange" to "#F97316",
        "Sky" to "#38BDF8",
        "Mint" to "#34D399"
    )

    fun parseColorSafe(hex: String, fallback: Color = Color(0xFF00E5FF)): Color {
        return try {
            Color(AndroidColor.parseColor(hex))
        } catch (_: Throwable) {
            fallback
        }
    }
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        try {
            val previousHandler = Thread.getDefaultUncaughtExceptionHandler()
            Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
                try {
                    Log.e(TAG, "Uncaught crash on thread ${thread.name}", throwable)
                } catch (_: Throwable) {
                }
                previousHandler?.uncaughtException(thread, throwable)
            }
        } catch (_: Throwable) {
        }

        super.onCreate(savedInstanceState)

        try {
            val storage = StudioStorage(applicationContext)
            setContent {
                MinxStudioRoot(storage = storage)
            }
        } catch (t: Throwable) {
            Log.e(TAG, "Startup failed, showing emergency fallback", t)
            showEmergencyFallback(t)
        }
    }

    private fun showEmergencyFallback(error: Throwable) {
        try {
            val scroll = ScrollView(this).apply {
                setBackgroundColor(AndroidColor.parseColor("#070B16"))
            }
            val layout = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(48, 72, 48, 72)
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            }
            val title = TextView(this).apply {
                text = "Minx AI Studio Recovery Mode"
                textSize = 20f
                setTypeface(null, Typeface.BOLD)
                setTextColor(AndroidColor.parseColor("#00E5FF"))
            }
            val detail = TextView(this).apply {
                text = "\nSafe startup caught an unexpected error:\n\n${error.stackTraceToString().take(1800)}"
                textSize = 12f
                typeface = Typeface.MONOSPACE
                setTextColor(AndroidColor.parseColor("#E2E8F0"))
            }
            layout.addView(title)
            layout.addView(detail)
            scroll.addView(layout)
            setContentView(scroll)
        } catch (_: Throwable) {
        }
    }

    companion object {
        private const val TAG = "MinxAIStudio"
    }
}

@Composable
private fun MinxStudioRoot(storage: StudioStorage) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var settings by remember { mutableStateOf(storage.loadSettings()) }
    val projects = remember {
        mutableStateListOf<SavedProject>().apply { addAll(storage.loadProjects()) }
    }
    val logs = remember {
        mutableStateListOf<LogEntry>(
            LogEntry(
                timestamp = GeminiClient.nowTimestamp(),
                level = LogLevel.INFO,
                message = "Minx AI Studio initialized safely (crash-guard active)."
            ),
            LogEntry(
                timestamp = GeminiClient.nowTimestamp(),
                level = LogLevel.MODEL,
                message = "Default model: ${settings.defaultModel} | Smart Fallback: ${if (settings.smartFallbackEnabled) "ON" else "OFF"} | Timeout: ${settings.requestTimeoutMinutes}m"
            )
        )
    }

    var activeTab by remember { mutableStateOf(NavTab.BUILD) }
    var showSplash by remember { mutableStateOf(true) }
    var buildConfig by remember { mutableStateOf(BuildConfigState()) }
    var isBuilding by remember { mutableStateOf(false) }
    var activeModelInRun by remember { mutableStateOf(settings.defaultModel) }
    var lastBannerMessage by remember { mutableStateOf<String?>(null) }
    var selectedProjectForView by remember { mutableStateOf<SavedProject?>(null) }
    var isPushingGitHub by remember { mutableStateOf(false) }

    LaunchedEffect(showSplash) {
        if (showSplash) {
            try {
                delay(1500L)
            } catch (_: Throwable) {
            }
            showSplash = false
        }
    }

    fun appendLog(level: LogLevel, message: String) {
        try {
            logs.add(
                LogEntry(
                    timestamp = GeminiClient.nowTimestamp(),
                    level = level,
                    message = message
                )
            )
            if (logs.size > 250) {
                logs.removeAt(0)
            }
        } catch (_: Throwable) {
        }
    }

    fun updateSettings(updated: StudioSettingsState) {
        settings = updated
        storage.saveSettings(updated)
    }

    fun addProject(project: SavedProject) {
        projects.add(0, project)
        storage.saveProjects(projects.toList())
    }

    val colorScheme = remember(settings.accentHex, settings.secondaryHex, settings.liquidButtonHex) {
        darkColorScheme(
            primary = settings.accentColor,
            secondary = settings.secondaryColor,
            tertiary = settings.liquidButtonColor,
            background = settings.bgTopColor,
            surface = GlassCardSurface
        )
    }

    MaterialTheme(colorScheme = colorScheme) {
        Box(modifier = Modifier.fillMaxSize()) {
            LiquidBackground(settings = settings)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .imePadding()
            ) {
                StudioTopHeader(
                    settings = settings,
                    activeModel = if (isBuilding) activeModelInRun else settings.defaultModel,
                    isBuilding = isBuilding,
                    onModelSelected = { newModel ->
                        updateSettings(settings.copy(defaultModel = newModel))
                        appendLog(LogLevel.MODEL, "Default model changed to $newModel")
                        safeToast(context, "Model: $newModel")
                    }
                )

                Box(modifier = Modifier.weight(1f)) {
                    Crossfade(
                        targetState = activeTab,
                        animationSpec = tween(220),
                        label = "tab_crossfade"
                    ) { tab ->
                        when (tab) {
                            NavTab.BUILD -> BuildTab(
                                config = buildConfig,
                                settings = settings,
                                isBuilding = isBuilding,
                                activeModel = activeModelInRun,
                                statusBanner = lastBannerMessage,
                                onDismissBanner = { lastBannerMessage = null },
                                onConfigChange = { buildConfig = it },
                                onStartBuild = {
                                    if (isBuilding) return@BuildTab
                                    if (settings.geminiApiKey.isBlank()) {
                                        lastBannerMessage = "Add your Gemini API key in Settings to generate with AI, or tap Load Demo."
                                        appendLog(LogLevel.WARN, "Build skipped: Gemini API key not configured.")
                                        safeToast(context, "Add Gemini API key in Settings")
                                        return@BuildTab
                                    }
                                    isBuilding = true
                                    activeModelInRun = settings.defaultModel
                                    lastBannerMessage = null
                                    scope.launch {
                                        try {
                                            val outcome = GeminiClient.generateProject(
                                                config = buildConfig,
                                                settings = settings,
                                                onLog = { lvl, msg ->
                                                    scope.launch { appendLog(lvl, msg) }
                                                },
                                                onModelChanged = { m ->
                                                    scope.launch { activeModelInRun = m }
                                                }
                                            )
                                            if (outcome.success && outcome.project != null) {
                                                addProject(outcome.project)
                                                lastBannerMessage = "Built '${outcome.project.name}' via ${outcome.modelUsed}! Saved in Projects."
                                                safeToast(context, "Built via ${outcome.modelUsed}")
                                            } else {
                                                lastBannerMessage = "Build failed: ${outcome.errorMessage}"
                                                safeToast(context, "Build failed — check Live tab")
                                            }
                                        } catch (t: Throwable) {
                                            val msg = t.message ?: t.javaClass.simpleName
                                            appendLog(LogLevel.ERROR, "Unexpected build error: $msg")
                                            lastBannerMessage = "Error: $msg"
                                        } finally {
                                            isBuilding = false
                                        }
                                    }
                                },
                                onLoadDemo = {
                                    try {
                                        val demo = GeminiClient.createDemoProject(buildConfig)
                                        addProject(demo)
                                        appendLog(LogLevel.SUCCESS, "Created demo project '${demo.name}' (${demo.files.size} files).")
                                        lastBannerMessage = "Demo '${demo.name}' saved in Projects!"
                                        safeToast(context, "Demo saved to Projects")
                                    } catch (t: Throwable) {
                                        appendLog(LogLevel.ERROR, "Demo creation failed: ${t.message}")
                                    }
                                },
                                onToggleFallback = { enabled ->
                                    updateSettings(settings.copy(smartFallbackEnabled = enabled))
                                    appendLog(LogLevel.INFO, "Smart Fallback set to ${if (enabled) "ON" else "OFF"}")
                                },
                                onOpenSettings = { activeTab = NavTab.SETTINGS },
                                onOpenLive = { activeTab = NavTab.LIVE },
                                onOpenProjects = { activeTab = NavTab.PROJECTS }
                            )
                            NavTab.PROJECTS -> ProjectsTab(
                                projects = projects,
                                settings = settings,
                                onOpenProject = { selectedProjectForView = it },
                                onDeleteProject = { target ->
                                    projects.removeAll { it.id == target.id }
                                    storage.saveProjects(projects.toList())
                                    appendLog(LogLevel.INFO, "Deleted project '${target.name}'.")
                                    safeToast(context, "Deleted ${target.name}")
                                },
                                onLoadDemo = {
                                    val demo = GeminiClient.createDemoProject(buildConfig)
                                    addProject(demo)
                                    appendLog(LogLevel.SUCCESS, "Loaded sample project '${demo.name}'.")
                                }
                            )
                            NavTab.LIVE -> LiveTab(
                                logs = logs,
                                settings = settings,
                                isBuilding = isBuilding,
                                activeModel = if (isBuilding) activeModelInRun else settings.defaultModel,
                                onClearLogs = {
                                    logs.clear()
                                    appendLog(LogLevel.INFO, "Console cleared.")
                                },
                                onCopyAll = {
                                    val text = logs.joinToString("\n") { "[${it.timestamp}] [${it.level.name}] ${it.message}" }
                                    safeCopyText(context, "Minx AI Studio Logs", text)
                                }
                            )
                            NavTab.SETTINGS -> SettingsTab(
                                settings = settings,
                                onUpdateSettings = { updated -> updateSettings(updated) },
                                onTestGemini = {
                                    scope.launch {
                                        val res = GeminiClient.testGeminiKey(
                                            settings = settings,
                                            onLog = { lvl, msg -> scope.launch { appendLog(lvl, msg) } }
                                        )
                                        safeToast(context, res.message)
                                    }
                                },
                                onDiscoverModels = {
                                    scope.launch {
                                        val res = GeminiClient.fetchAvailableModels(
                                            apiKey = settings.geminiApiKey,
                                            onLog = { lvl, msg -> scope.launch { appendLog(lvl, msg) } }
                                        )
                                        if (res.success && res.models.isNotEmpty()) {
                                            val ordered = GeminiModels.buildOrderedList(settings.extraModels + res.models)
                                            val extraOnly = ordered.filter { it !in GeminiModels.PRIORITY_MODELS }
                                            updateSettings(settings.copy(extraModels = extraOnly))
                                        }
                                        safeToast(context, res.message)
                                    }
                                },
                                onVerifyGitHub = {
                                    scope.launch {
                                        val res = GeminiClient.verifyGitHubToken(
                                            pat = settings.githubPat,
                                            onLog = { lvl, msg -> scope.launch { appendLog(lvl, msg) } }
                                        )
                                        if (res.success && res.detail.isNotBlank()) {
                                            updateSettings(settings.copy(githubOwnerHint = res.detail))
                                        }
                                        safeToast(context, res.message)
                                    }
                                },
                                onReplaySplash = { showSplash = true },
                                onResetTheme = {
                                    val reset = storage.resetThemeOnly(settings)
                                    settings = reset
                                    safeToast(context, "Theme reset to Cyber Void")
                                },
                                onClearProjects = {
                                    projects.clear()
                                    storage.saveProjects(emptyList())
                                    appendLog(LogLevel.WARN, "All saved projects cleared.")
                                    safeToast(context, "Projects cleared")
                                },
                                onLog = { lvl, msg -> appendLog(lvl, msg) }
                            )
                        }
                    }
                }

                LiquidBottomNavBar(
                    activeTab = activeTab,
                    settings = settings,
                    projectCount = projects.size,
                    onSelectTab = { activeTab = it }
                )
            }

            selectedProjectForView?.let { proj ->
                ProjectViewerDialog(
                    project = proj,
                    settings = settings,
                    isPushing = isPushingGitHub,
                    onDismiss = { selectedProjectForView = null },
                    onCopyAll = {
                        val combined = proj.files.joinToString("\n\n") { "// === ${it.path} ===\n${it.content}" }
                        safeCopyText(context, proj.name, combined)
                    },
                    onShare = {
                        val combined = proj.files.joinToString("\n\n") { "// === ${it.path} ===\n${it.content}" }
                        safeShareText(context, proj.name, combined)
                    },
                    onPushGitHub = {
                        if (isPushingGitHub) return@ProjectViewerDialog
                        if (settings.githubPat.isBlank()) {
                            safeToast(context, "Add GitHub PAT in Settings first")
                            activeTab = NavTab.SETTINGS
                            selectedProjectForView = null
                            return@ProjectViewerDialog
                        }
                        isPushingGitHub = true
                        scope.launch {
                            try {
                                val res = GeminiClient.pushProjectToGitHub(
                                    pat = settings.githubPat,
                                    project = proj,
                                    onLog = { lvl, msg -> scope.launch { appendLog(lvl, msg) } }
                                )
                                safeToast(context, res.message)
                            } catch (t: Throwable) {
                                appendLog(LogLevel.ERROR, "GitHub push failed: ${t.message}")
                                safeToast(context, "Push failed")
                            } finally {
                                isPushingGitHub = false
                            }
                        }
                    }
                )
            }

            AnimatedSplashScreen(
                visible = showSplash,
                settings = settings,
                onDismiss = { showSplash = false }
            )
        }
    }
}

@Composable
private fun StudioTopHeader(
    settings: StudioSettingsState,
    activeModel: String,
    isBuilding: Boolean,
    onModelSelected: (String) -> Unit
) {
    var showModelPicker by remember { mutableStateOf(false) }
    val allModels = remember(settings.extraModels) {
        GeminiModels.buildOrderedList(settings.extraModels)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        MinxLogoEmblem(settings = settings, size = 38.dp)
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Minx AI Studio",
                color = GlassTextPrimary,
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isBuilding -> Color(0xFF38BDF8)
                                settings.geminiApiKey.isNotBlank() -> Color(0xFF10B981)
                                else -> Color(0xFFF59E0B)
                            }
                        )
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = when {
                        isBuilding -> "Generating..."
                        settings.smartFallbackEnabled -> "Auto-Fallback ON • ${settings.requestTimeoutMinutes}m"
                        else -> "Single Model • ${settings.requestTimeoutMinutes}m"
                    },
                    color = GlassTextSecondary,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        val pillShape = RoundedCornerShape(20.dp)
        Row(
            modifier = Modifier
                .clip(pillShape)
                .background(settings.accentColor.copy(alpha = 0.14f))
                .border(1.dp, settings.accentColor.copy(alpha = 0.50f), pillShape)
                .clickable { showModelPicker = true }
                .padding(horizontal = 11.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = "Model",
                tint = settings.accentColor,
                modifier = Modifier.size(14.dp)
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = activeModel.removePrefix("gemini-").take(14),
                color = GlassTextPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }

    if (showModelPicker) {
        Dialog(
            onDismissRequest = { showModelPicker = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            GlassCard(
                settings = settings,
                modifier = Modifier.fillMaxWidth(0.92f),
                contentPadding = 16.dp
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.SwapHoriz,
                        contentDescription = null,
                        tint = settings.accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Select Gemini Model",
                        color = GlassTextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { showModelPicker = false }, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = GlassTextSecondary)
                    }
                }
                Text(
                    text = "Priority order locked (#1 default -> auto-fallback on 429/503/timeout).",
                    color = GlassTextSecondary,
                    fontSize = 11.sp
                )
                Spacer(Modifier.height(10.dp))
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(allModels) { model ->
                        val selected = model == settings.defaultModel
                        val rShape = RoundedCornerShape(12.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(rShape)
                                .background(
                                    if (selected) settings.accentColor.copy(alpha = 0.22f)
                                    else Color.White.copy(alpha = 0.04f)
                                )
                                .border(
                                    BorderStroke(
                                        1.dp,
                                        if (selected) settings.accentColor else Color.White.copy(alpha = 0.10f)
                                    ),
                                    rShape
                                )
                                .clickable {
                                    onModelSelected(model)
                                    showModelPicker = false
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = GeminiModels.displayLabel(model),
                                color = if (selected) GlassTextPrimary else GlassTextSecondary,
                                fontSize = 13.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.weight(1f)
                            )
                            if (selected) {
                                Icon(
                                    Icons.Default.CheckCircle,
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
private fun BuildTab(
    config: BuildConfigState,
    settings: StudioSettingsState,
    isBuilding: Boolean,
    activeModel: String,
    statusBanner: String?,
    onDismissBanner: () -> Unit,
    onConfigChange: (BuildConfigState) -> Unit,
    onStartBuild: () -> Unit,
    onLoadDemo: () -> Unit,
    onToggleFallback: (Boolean) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenLive: () -> Unit,
    onOpenProjects: () -> Unit
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AnimatedVisibility(
            visible = !statusBanner.isNullOrBlank(),
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            GlassCard(settings = settings, contentPadding = 12.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Info,
                        contentDescription = null,
                        tint = settings.accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = statusBanner.orEmpty(),
                        color = GlassTextPrimary,
                        fontSize = 12.sp,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismissBanner, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Dismiss", tint = GlassTextSecondary, modifier = Modifier.size(16.dp))
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (settings.geminiApiKey.isBlank()) {
                        GlassPillChip("Open Settings", true, settings, onOpenSettings)
                    }
                    GlassPillChip("Projects", false, settings, onOpenProjects)
                    GlassPillChip("Live Logs", false, settings, onOpenLive)
                }
            }
        }

        GlassCard(settings = settings) {
            GlassSectionHeader(
                title = "Build Mode",
                subtitle = config.mode.subtitle,
                settings = settings
            )
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BuildMode.entries.forEach { mode ->
                    val selected = config.mode == mode
                    val icon = when (mode) {
                        BuildMode.PLUGIN -> Icons.Default.Extension
                        BuildMode.MOD -> Icons.Default.Code
                        BuildMode.APP -> Icons.Default.PhoneAndroid
                        BuildMode.SCRIPT -> Icons.Default.Terminal
                        BuildMode.LAUNCHER -> Icons.Default.RocketLaunch
                    }
                    val shape = RoundedCornerShape(14.dp)
                    Row(
                        modifier = Modifier
                            .clip(shape)
                            .background(
                                if (selected) Brush.horizontalGradient(
                                    listOf(settings.liquidButtonColor, settings.accentColor)
                                )
                                else Brush.horizontalGradient(
                                    listOf(Color.White.copy(alpha = 0.06f), Color.White.copy(alpha = 0.04f))
                                )
                            )
                            .border(
                                width = if (selected) 1.2.dp else 0.8.dp,
                                color = if (selected) Color.White.copy(alpha = 0.4f) else Color.White.copy(alpha = 0.14f),
                                shape = shape
                            )
                            .clickable { onConfigChange(config.copy(mode = mode)) }
                            .padding(horizontal = 13.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = mode.shortLabel,
                            tint = if (selected) Color.White else GlassTextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = mode.shortLabel,
                            color = if (selected) Color.White else GlassTextSecondary,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }

        GlassCard(settings = settings) {
            GlassSectionHeader(
                title = "${config.mode.title} Options",
                subtitle = config.summaryLine(),
                settings = settings
            )
            Spacer(Modifier.height(12.dp))

            Crossfade(targetState = config.mode, animationSpec = tween(220), label = "mode_opts") { mode ->
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    when (mode) {
                        BuildMode.PLUGIN -> {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Platform Selector", color = GlassTextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                ScrollableChipRow(
                                    items = StudioOptions.PLUGIN_PLATFORMS,
                                    selected = config.pluginPlatform,
                                    settings = settings,
                                    labelFor = { if (it == "All-in-One") "All-in-One (Paper/Spigot/Purpur/Bukkit/Velocity)" else it },
                                    onSelect = { onConfigChange(config.copy(pluginPlatform = it)) }
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Box(modifier = Modifier.weight(1.3f)) {
                                    GlassSelectorField(
                                        label = "Minecraft Version",
                                        selectedValue = config.pluginVersion,
                                        options = StudioOptions.MINECRAFT_VERSIONS,
                                        settings = settings,
                                        onSelect = { onConfigChange(config.copy(pluginVersion = it)) }
                                    )
                                }
                                Box(modifier = Modifier.weight(0.9f)) {
                                    GlassSelectorField(
                                        label = "Java Version",
                                        selectedValue = config.pluginJava,
                                        options = StudioOptions.JAVA_VERSIONS,
                                        settings = settings,
                                        onSelect = { onConfigChange(config.copy(pluginJava = it)) }
                                    )
                                }
                            }
                            ToggleRow(
                                title = "Old Version Support (Legacy / ViaVersion-friendly)",
                                subtitle = "Generates multi-version safe API calls and compatibility shims",
                                checked = config.legacySupport,
                                settings = settings,
                                onCheckedChange = { onConfigChange(config.copy(legacySupport = it)) }
                            )
                        }

                        BuildMode.MOD -> {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Mod Loader", color = GlassTextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                ScrollableChipRow(
                                    items = StudioOptions.MOD_LOADERS,
                                    selected = config.modLoader,
                                    settings = settings,
                                    onSelect = { onConfigChange(config.copy(modLoader = it)) }
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Box(modifier = Modifier.weight(1.3f)) {
                                    GlassSelectorField(
                                        label = "Minecraft Version",
                                        selectedValue = config.modVersion,
                                        options = StudioOptions.MINECRAFT_VERSIONS,
                                        settings = settings,
                                        onSelect = { onConfigChange(config.copy(modVersion = it)) }
                                    )
                                }
                                Box(modifier = Modifier.weight(0.9f)) {
                                    GlassSelectorField(
                                        label = "Java Version",
                                        selectedValue = config.modJava,
                                        options = StudioOptions.JAVA_VERSIONS,
                                        settings = settings,
                                        onSelect = { onConfigChange(config.copy(modJava = it)) }
                                    )
                                }
                            }
                        }

                        BuildMode.APP -> {
                            Text("Choose Target", color = GlassTextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                StudioOptions.APP_TARGETS.forEach { target ->
                                    val sel = config.appTarget == target
                                    val shape = RoundedCornerShape(14.dp)
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(shape)
                                            .background(
                                                if (sel) settings.accentColor.copy(alpha = 0.22f)
                                                else Color.White.copy(alpha = 0.05f)
                                            )
                                            .border(if (sel) 1.3.dp else 0.8.dp, if (sel) settings.accentColor else Color.White.copy(alpha = 0.14f), shape)
                                            .clickable {
                                                val defaultStack = if (target == "Mobile Game") StudioOptions.APP_STACKS_GAME.first() else StudioOptions.APP_STACKS_ANDROID.first()
                                                onConfigChange(config.copy(appTarget = target, appStack = defaultStack))
                                            }
                                            .padding(vertical = 12.dp, horizontal = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = if (target == "Mobile Game") Icons.Default.SportsEsports else Icons.Default.PhoneAndroid,
                                            contentDescription = target,
                                            tint = if (sel) settings.accentColor else GlassTextSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = target,
                                            color = if (sel) GlassTextPrimary else GlassTextSecondary,
                                            fontSize = 12.sp,
                                            fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium
                                        )
                                    }
                                }
                            }
                            val stacks = if (config.appTarget == "Mobile Game") StudioOptions.APP_STACKS_GAME else StudioOptions.APP_STACKS_ANDROID
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Framework / Engine", color = GlassTextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                ScrollableChipRow(
                                    items = stacks,
                                    selected = config.appStack,
                                    settings = settings,
                                    onSelect = { onConfigChange(config.copy(appStack = it)) }
                                )
                            }
                        }

                        BuildMode.SCRIPT -> {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("install.sh Preset", color = GlassTextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                ScrollableChipRow(
                                    items = StudioOptions.SCRIPT_TYPES,
                                    selected = config.scriptType,
                                    settings = settings,
                                    onSelect = { onConfigChange(config.copy(scriptType = it)) }
                                )
                            }
                            GlassSelectorField(
                                label = "Target Environment",
                                selectedValue = config.scriptEnv,
                                options = StudioOptions.SCRIPT_ENVS,
                                settings = settings,
                                onSelect = { onConfigChange(config.copy(scriptEnv = it)) }
                            )
                        }

                        BuildMode.LAUNCHER -> {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Edition Blueprint", color = GlassTextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                ScrollableChipRow(
                                    items = StudioOptions.LAUNCHER_EDITIONS,
                                    selected = config.launcherEdition,
                                    settings = settings,
                                    onSelect = { onConfigChange(config.copy(launcherEdition = it)) }
                                )
                            }
                            GlassSelectorField(
                                label = "Platform",
                                selectedValue = config.launcherPlatform,
                                options = StudioOptions.LAUNCHER_PLATFORMS,
                                settings = settings,
                                onSelect = { onConfigChange(config.copy(launcherPlatform = it)) }
                            )
                            Text(
                                text = "Tip: Apne launcher ka MC version, custom branding aur auto-updater neeche 'Describe What To Build' mein likh sakte ho.",
                                color = GlassTextSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }

        GlassCard(settings = settings) {
            GlassSectionHeader(
                title = "Smart AI Pipeline",
                subtitle = "${settings.defaultModel} • auto-switch on 429/503/timeout (${settings.requestTimeoutMinutes}m)",
                settings = settings,
                trailing = {
                    Switch(
                        checked = settings.smartFallbackEnabled,
                        onCheckedChange = onToggleFallback,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = settings.accentColor,
                            uncheckedThumbColor = GlassTextSecondary,
                            uncheckedTrackColor = Color.White.copy(alpha = 0.14f)
                        )
                    )
                }
            )
            Spacer(Modifier.height(10.dp))
            Text("Project Name", color = GlassTextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(5.dp))
            GlassInputField(
                value = config.projectName,
                onValueChange = { onConfigChange(config.copy(projectName = it)) },
                placeholder = when (config.mode) {
                    BuildMode.PLUGIN -> "e.g. HyperEconomy"
                    BuildMode.MOD -> "e.g. StarlightBiomes"
                    BuildMode.APP -> "e.g. NeonPulse"
                    BuildMode.SCRIPT -> "e.g. minx-panel-setup"
                    BuildMode.LAUNCHER -> "e.g. MyCraftEdition"
                },
                settings = settings
            )
            Spacer(Modifier.height(10.dp))
            Text("Describe What To Build", color = GlassTextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(5.dp))
            GlassInputField(
                value = config.prompt,
                onValueChange = { onConfigChange(config.copy(prompt = it)) },
                placeholder = "Features, commands, UI screens, dependencies, security rules...",
                settings = settings,
                singleLine = false,
                minLines = 3,
                maxLines = 6
            )

            val starters = remember(config.mode, config.appTarget) {
                when (config.mode) {
                    BuildMode.PLUGIN -> listOf("Economy + Shop GUI", "Anti-Grief Claims", "Cross-Server Chat")
                    BuildMode.MOD -> listOf("Magic Weapons Pack", "HUD FPS Optimizer", "Custom Dungeon Boss")
                    BuildMode.APP -> if (config.appTarget == "Mobile Game")
                        listOf("Neon Space Shooter", "Cyber Endless Runner", "Retro Block Puzzle")
                    else
                        listOf("Habit Tracker Glass UI", "AI Notes App", "Expense Manager")
                    BuildMode.SCRIPT -> listOf("Web Monitoring Panel", "MC Paper Auto-Install", "24/7 Watchdog Restart")
                    BuildMode.LAUNCHER -> listOf("Dark Neon Edition", "Modpack Installer Hub", "Low-RAM Mobile Client")
                }
            }
            Spacer(Modifier.height(8.dp))
            ScrollableChipRow(
                items = starters,
                selected = "",
                settings = settings,
                onSelect = { starter -> onConfigChange(config.copy(prompt = starter)) }
            )

            if (isBuilding) {
                Spacer(Modifier.height(12.dp))
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(CircleShape),
                    color = settings.accentColor,
                    trackColor = Color.White.copy(alpha = 0.12f)
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Contacting $activeModel (timeout ${settings.requestTimeoutMinutes}m)...",
                    color = settings.accentColor,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                LiquidActionButton(
                    text = if (isBuilding) "Building..." else "Build with Gemini",
                    settings = settings,
                    enabled = !isBuilding,
                    onClick = onStartBuild,
                    modifier = Modifier.weight(1f),
                    leadingIcon = {
                        if (isBuilding) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                )
                val demoShape = RoundedCornerShape(16.dp)
                Box(
                    modifier = Modifier
                        .height(50.dp)
                        .clip(demoShape)
                        .background(Color.White.copy(alpha = 0.07f))
                        .border(1.dp, settings.accentColor.copy(alpha = 0.45f), demoShape)
                        .clickable(enabled = !isBuilding) { onLoadDemo() }
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Demo", color = GlassTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    settings: StudioSettingsState,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.04f))
            .border(0.8.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(12.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, color = GlassTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Text(text = subtitle, color = GlassTextSecondary, fontSize = 10.sp)
        }
        Spacer(Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = settings.accentColor,
                uncheckedThumbColor = GlassTextSecondary,
                uncheckedTrackColor = Color.White.copy(alpha = 0.14f)
            )
        )
    }
}

@Composable
private fun ProjectsTab(
    projects: List<SavedProject>,
    settings: StudioSettingsState,
    onOpenProject: (SavedProject) -> Unit,
    onDeleteProject: (SavedProject) -> Unit,
    onLoadDemo: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var filterMode by remember { mutableStateOf("All") }
    val filters = listOf("All") + BuildMode.entries.map { it.shortLabel }

    val filtered = remember(projects.toList(), query, filterMode) {
        projects.filter { p ->
            val matchesMode = filterMode == "All" || p.mode.shortLabel.equals(filterMode, ignoreCase = true)
            val q = query.trim()
            val matchesQuery = q.isEmpty() ||
                p.name.contains(q, ignoreCase = true) ||
                p.summary.contains(q, ignoreCase = true)
            matchesMode && matchesQuery
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(4.dp))
        GlassInputField(
            value = query,
            onValueChange = { query = it },
            placeholder = "Search generated projects...",
            settings = settings,
            trailing = {
                Icon(Icons.Default.Search, contentDescription = null, tint = GlassTextSecondary, modifier = Modifier.size(18.dp))
            }
        )
        Spacer(Modifier.height(10.dp))
        ScrollableChipRow(
            items = filters,
            selected = filterMode,
            settings = settings,
            onSelect = { filterMode = it }
        )
        Spacer(Modifier.height(10.dp))

        if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                GlassCard(settings = settings, modifier = Modifier.fillMaxWidth()) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Folder, contentDescription = null, tint = settings.accentColor, modifier = Modifier.size(40.dp))
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = if (projects.isEmpty()) "No Projects Yet" else "No Matches",
                            color = GlassTextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Build something in the Build tab or load a sample blueprint.",
                            color = GlassTextSecondary,
                            fontSize = 12.sp
                        )
                        if (projects.isEmpty()) {
                            Spacer(Modifier.height(14.dp))
                            LiquidActionButton(
                                text = "Load Sample Blueprint",
                                settings = settings,
                                onClick = onLoadDemo,
                                modifier = Modifier.fillMaxWidth(0.75f)
                            )
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(filtered, key = { it.id }) { proj ->
                    GlassCard(
                        settings = settings,
                        modifier = Modifier.clickable { onOpenProject(proj) }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(settings.accentColor.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Code, contentDescription = null, tint = settings.accentColor, modifier = Modifier.size(20.dp))
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = proj.name,
                                    color = GlassTextPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${proj.mode.shortLabel} • ${proj.files.size} files • ${proj.createdAt}",
                                    color = settings.accentColor,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            IconButton(onClick = { onDeleteProject(proj) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFFB7185), modifier = Modifier.size(19.dp))
                            }
                        }
                        if (proj.summary.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(proj.summary, color = GlassTextSecondary, fontSize = 11.sp)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Model: ${proj.modelUsed}",
                            color = GlassTextSecondary.copy(alpha = 0.8f),
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveTab(
    logs: List<LogEntry>,
    settings: StudioSettingsState,
    isBuilding: Boolean,
    activeModel: String,
    onClearLogs: () -> Unit,
    onCopyAll: () -> Unit
) {
    var filter by remember { mutableStateOf("All") }
    val filtered = remember(logs.toList(), filter) {
        when (filter) {
            "Models" -> logs.filter { it.level == LogLevel.MODEL || it.level == LogLevel.FALLBACK }
            "Errors" -> logs.filter { it.level == LogLevel.ERROR || it.level == LogLevel.WARN }
            "Success" -> logs.filter { it.level == LogLevel.SUCCESS || it.level == LogLevel.INFO }
            else -> logs
        }
    }
    val listState = rememberLazyListState()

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
    ) {
        Spacer(Modifier.height(4.dp))
        GlassCard(settings = settings, contentPadding = 12.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Terminal, contentDescription = null, tint = settings.accentColor, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Live Console", color = GlassTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text(
                        text = "Active: $activeModel | Fallback: ${if (settings.smartFallbackEnabled) "ON" else "OFF"} | ${settings.requestTimeoutMinutes}m",
                        color = GlassTextSecondary,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
                IconButton(onClick = onCopyAll, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = GlassTextSecondary, modifier = Modifier.size(17.dp))
                }
                IconButton(onClick = onClearLogs, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = "Clear", tint = GlassTextSecondary, modifier = Modifier.size(17.dp))
                }
            }
            if (isBuilding) {
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth().height(3.dp).clip(CircleShape),
                    color = settings.accentColor,
                    trackColor = Color.White.copy(alpha = 0.1f)
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        ScrollableChipRow(
            items = listOf("All", "Models", "Success", "Errors"),
            selected = filter,
            settings = settings,
            onSelect = { filter = it }
        )
        Spacer(Modifier.height(10.dp))
        GlassCard(
            settings = settings,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(bottom = 12.dp),
            contentPadding = 10.dp
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(filtered, key = { it.id }) { entry ->
                    val badgeColor = when (entry.level) {
                        LogLevel.SUCCESS -> Color(0xFF34D399)
                        LogLevel.MODEL -> settings.accentColor
                        LogLevel.FALLBACK -> Color(0xFFFBBF24)
                        LogLevel.WARN -> Color(0xFFFB923C)
                        LogLevel.ERROR -> Color(0xFFFB7185)
                        LogLevel.INFO -> Color(0xFF94A3B8)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF060A15).copy(alpha = 0.72f))
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = "[${entry.timestamp}]",
                            color = GlassTextSecondary.copy(alpha = 0.7f),
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = entry.level.name,
                            color = badgeColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = entry.message,
                            color = GlassTextPrimary,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsTab(
    settings: StudioSettingsState,
    onUpdateSettings: (StudioSettingsState) -> Unit,
    onTestGemini: () -> Unit,
    onDiscoverModels: () -> Unit,
    onVerifyGitHub: () -> Unit,
    onReplaySplash: () -> Unit,
    onResetTheme: () -> Unit,
    onClearProjects: () -> Unit,
    onLog: (LogLevel, String) -> Unit
) {
    val context = LocalContext.current
    var apiKeyDraft by remember(settings.geminiApiKey) { mutableStateOf(settings.geminiApiKey) }
    var showApiKey by remember { mutableStateOf(false) }
    var githubPatDraft by remember(settings.githubPat) { mutableStateOf(settings.githubPat) }
    var showGithubPat by remember { mutableStateOf(false) }
    var timeoutDraft by remember(settings.requestTimeoutMinutes) {
        mutableStateOf(settings.requestTimeoutMinutes.toString())
    }

    val allModels = remember(settings.extraModels) {
        GeminiModels.buildOrderedList(settings.extraModels)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        GlassCard(settings = settings) {
            GlassSectionHeader(
                title = "API Keys & Tokens",
                subtitle = "Stored locally in SharedPreferences",
                settings = settings,
                trailing = {
                    Icon(Icons.Default.Key, contentDescription = null, tint = settings.accentColor, modifier = Modifier.size(19.dp))
                }
            )
            Spacer(Modifier.height(12.dp))

            Text("Gemini API Key", color = GlassTextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(5.dp))
            GlassInputField(
                value = apiKeyDraft,
                onValueChange = { apiKeyDraft = it },
                placeholder = "AIzaSy...",
                settings = settings,
                isSecret = !showApiKey,
                monospace = true,
                trailing = {
                    IconButton(onClick = { showApiKey = !showApiKey }, modifier = Modifier.size(26.dp)) {
                        Icon(
                            imageVector = if (showApiKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = if (showApiKey) "Hide API key" else "Show API key",
                            tint = settings.accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassPillChip(
                    label = "Save Key",
                    selected = true,
                    settings = settings,
                    onClick = {
                        onUpdateSettings(settings.copy(geminiApiKey = apiKeyDraft.trim()))
                        onLog(LogLevel.INFO, "Gemini API key saved to SharedPreferences.")
                        safeToast(context, "Gemini API key saved")
                    }
                )
                GlassPillChip(
                    label = "Test Key",
                    selected = false,
                    settings = settings,
                    onClick = {
                        onUpdateSettings(settings.copy(geminiApiKey = apiKeyDraft.trim()))
                        onTestGemini()
                    }
                )
            }

            Spacer(Modifier.height(14.dp))
            Text("GitHub Personal Access Token (PAT)", color = GlassTextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(5.dp))
            GlassInputField(
                value = githubPatDraft,
                onValueChange = { githubPatDraft = it },
                placeholder = "ghp_... or github_pat_...",
                settings = settings,
                isSecret = !showGithubPat,
                monospace = true,
                trailing = {
                    IconButton(onClick = { showGithubPat = !showGithubPat }, modifier = Modifier.size(26.dp)) {
                        Icon(
                            imageVector = if (showGithubPat) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = if (showGithubPat) "Hide PAT" else "Show PAT",
                            tint = settings.accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassPillChip(
                    label = "Save PAT",
                    selected = true,
                    settings = settings,
                    onClick = {
                        onUpdateSettings(settings.copy(githubPat = githubPatDraft.trim()))
                        onLog(LogLevel.INFO, "GitHub PAT saved to SharedPreferences.")
                        safeToast(context, "GitHub PAT saved")
                    }
                )
                GlassPillChip(
                    label = "Verify Token",
                    selected = false,
                    settings = settings,
                    onClick = {
                        onUpdateSettings(settings.copy(githubPat = githubPatDraft.trim()))
                        onVerifyGitHub()
                    }
                )
            }
            if (settings.githubOwnerHint.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Connected GitHub account: @${settings.githubOwnerHint}",
                    color = Color(0xFF34D399),
                    fontSize = 11.sp
                )
            }
        }

        GlassCard(settings = settings) {
            GlassSectionHeader(
                title = "Gemini Models & Auto-Fallback",
                subtitle = "Switches automatically on 429 / 503 / timeout",
                settings = settings,
                trailing = {
                    Icon(Icons.Default.Memory, contentDescription = null, tint = settings.accentColor, modifier = Modifier.size(19.dp))
                }
            )
            Spacer(Modifier.height(10.dp))
            ToggleRow(
                title = "Smart Auto-Fallback",
                subtitle = "Enabled by default — seamlessly tries next model in priority order",
                checked = settings.smartFallbackEnabled,
                settings = settings,
                onCheckedChange = {
                    onUpdateSettings(settings.copy(smartFallbackEnabled = it))
                    onLog(LogLevel.INFO, "Smart Auto-Fallback ${if (it) "enabled" else "disabled"}")
                }
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Request Timeout (minutes per model & fallback)",
                color = GlassTextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.height(5.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    GlassInputField(
                        value = timeoutDraft,
                        onValueChange = { raw ->
                            timeoutDraft = raw.filter { it.isDigit() }.take(3)
                        },
                        placeholder = "e.g. 20",
                        settings = settings,
                        monospace = true
                    )
                }
                GlassPillChip(
                    label = "Save Timeout",
                    selected = true,
                    settings = settings,
                    onClick = {
                        val mins = (timeoutDraft.toIntOrNull() ?: 20).coerceIn(1, 120)
                        timeoutDraft = mins.toString()
                        onUpdateSettings(settings.copy(requestTimeoutMinutes = mins))
                        onLog(LogLevel.SUCCESS, "Timeout saved: $mins minute(s) per model (also applies on fallback).")
                        safeToast(context, "Timeout saved: $mins min")
                    }
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Current: ${settings.requestTimeoutMinutes} min per model (range: 1–120 min)",
                color = settings.accentColor.copy(alpha = 0.85f),
                fontSize = 10.sp
            )

            Spacer(Modifier.height(12.dp))
            GlassSelectorField(
                label = "Default Gemini Model",
                selectedValue = settings.defaultModel,
                options = allModels,
                settings = settings,
                valueFormatter = { GeminiModels.displayLabel(it) },
                onSelect = {
                    onUpdateSettings(settings.copy(defaultModel = it))
                    onLog(LogLevel.MODEL, "Default model set to $it")
                }
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Exact Fallback Priority Chain",
                color = GlassTextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.height(6.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                GeminiModels.buildFallbackChain(
                    selectedModel = settings.defaultModel,
                    smartFallbackEnabled = true,
                    extraModels = settings.extraModels
                ).take(8).forEachIndexed { idx, model ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(9.dp))
                            .background(Color.White.copy(alpha = if (idx == 0) 0.08f else 0.03f))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${idx + 1}.",
                            color = settings.accentColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = model,
                            color = if (idx == 0) GlassTextPrimary else GlassTextSecondary,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.weight(1f)
                        )
                        if (idx == 0) {
                            Text("ACTIVE", color = Color(0xFF34D399), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            GlassPillChip(
                label = "Sync Available Models from API",
                selected = false,
                settings = settings,
                onClick = {
                    onUpdateSettings(settings.copy(geminiApiKey = apiKeyDraft.trim()))
                    onDiscoverModels()
                }
            )
        }

        GlassCard(settings = settings) {
            GlassSectionHeader(
                title = "Live Theme & Color Customizer",
                subtitle = "Liquid dark/neon presets, accent & button glow",
                settings = settings,
                trailing = {
                    Icon(Icons.Default.Palette, contentDescription = null, tint = settings.accentColor, modifier = Modifier.size(19.dp))
                }
            )
            Spacer(Modifier.height(12.dp))
            Text("Dark / Neon Presets", color = GlassTextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LocalThemeCatalog.PRESETS.forEach { preset ->
                    val selected = settings.themePresetId == preset.id
                    val presetAccent = LocalThemeCatalog.parseColorSafe(preset.accentHex)
                    val presetBtn = LocalThemeCatalog.parseColorSafe(preset.liquidButtonHex)
                    val pShape = RoundedCornerShape(14.dp)
                    Row(
                        modifier = Modifier
                            .clip(pShape)
                            .background(Color.White.copy(alpha = if (selected) 0.12f else 0.04f))
                            .border(if (selected) 1.4.dp else 0.8.dp, if (selected) presetAccent else Color.White.copy(alpha = 0.12f), pShape)
                            .clickable {
                                onUpdateSettings(
                                    settings.copy(
                                        themePresetId = preset.id,
                                        accentHex = preset.accentHex,
                                        liquidButtonHex = preset.liquidButtonHex,
                                        secondaryHex = preset.secondaryHex,
                                        bgTopHex = preset.bgTopHex,
                                        bgBottomHex = preset.bgBottomHex,
                                        glowIntensity = preset.glowIntensity
                                    )
                                )
                            }
                            .padding(horizontal = 11.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(presetAccent, presetBtn)))
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = preset.label,
                            color = if (selected) GlassTextPrimary else GlassTextSecondary,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Text("Accent Color", color = GlassTextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LocalThemeCatalog.ACCENT_SWATCHES.forEach { (_, hex) ->
                    val color = LocalThemeCatalog.parseColorSafe(hex)
                    val selected = settings.accentHex.equals(hex, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(if (selected) 2.5.dp else 1.dp, if (selected) Color.White else Color.White.copy(alpha = 0.25f), CircleShape)
                            .clickable {
                                onUpdateSettings(settings.copy(accentHex = hex, themePresetId = "custom"))
                            }
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            Text("Liquid Button Color", color = GlassTextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LocalThemeCatalog.BUTTON_SWATCHES.forEach { (_, hex) ->
                    val color = LocalThemeCatalog.parseColorSafe(hex)
                    val selected = settings.liquidButtonHex.equals(hex, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(if (selected) 2.5.dp else 1.dp, if (selected) Color.White else Color.White.copy(alpha = 0.25f), CircleShape)
                            .clickable {
                                onUpdateSettings(settings.copy(liquidButtonHex = hex, themePresetId = "custom"))
                            }
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Border Glow Intensity", color = GlassTextSecondary, fontSize = 11.sp, modifier = Modifier.weight(1f))
                Text("${(settings.glowIntensity * 100).toInt()}%", color = settings.accentColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Slider(
                value = settings.glowIntensity,
                onValueChange = { onUpdateSettings(settings.copy(glowIntensity = it)) },
                valueRange = 0.25f..1.0f,
                colors = SliderDefaults.colors(
                    thumbColor = settings.accentColor,
                    activeTrackColor = settings.accentColor,
                    inactiveTrackColor = Color.White.copy(alpha = 0.16f)
                )
            )
        }

        GlassCard(settings = settings) {
            GlassSectionHeader(
                title = "Studio Maintenance",
                subtitle = "Safe local actions & startup animation",
                settings = settings,
                trailing = {
                    Icon(Icons.Default.Shield, contentDescription = null, tint = settings.accentColor, modifier = Modifier.size(18.dp))
                }
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GlassPillChip("Replay Splash", false, settings, onReplaySplash)
                GlassPillChip("Reset Theme", false, settings, onResetTheme)
                GlassPillChip("Clear Projects", false, settings, onClearProjects)
            }
        }

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun LiquidBottomNavBar(
    activeTab: NavTab,
    settings: StudioSettingsState,
    projectCount: Int,
    onSelectTab: (NavTab) -> Unit
) {
    val shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color(0xE8080D1C))
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(
                    listOf(
                        settings.accentColor.copy(alpha = 0.45f),
                        Color.White.copy(alpha = 0.12f),
                        settings.secondaryColor.copy(alpha = 0.45f)
                    )
                ),
                shape = shape
            )
            .navigationBarsPadding()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        NavTab.entries.forEach { tab ->
            val selected = tab == activeTab
            val icon: ImageVector = when (tab) {
                NavTab.BUILD -> Icons.Default.Build
                NavTab.PROJECTS -> Icons.Default.Folder
                NavTab.LIVE -> Icons.Default.Terminal
                NavTab.SETTINGS -> Icons.Default.Settings
            }
            val tint by animateColorAsState(
                targetValue = if (selected) settings.accentColor else GlassTextSecondary,
                animationSpec = tween(220),
                label = "nav_tint"
            )
            val pillShape = RoundedCornerShape(16.dp)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(pillShape)
                    .background(
                        if (selected) settings.accentColor.copy(alpha = 0.14f) else Color.Transparent
                    )
                    .clickable { onSelectTab(tab) }
                    .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(contentAlignment = Alignment.TopEnd) {
                    Icon(
                        imageVector = icon,
                        contentDescription = tab.label,
                        tint = tint,
                        modifier = Modifier.size(22.dp)
                    )
                    if (tab == NavTab.PROJECTS && projectCount > 0) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(settings.accentColor)
                        )
                    }
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = tab.label,
                    color = tint,
                    fontSize = 11.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun ProjectViewerDialog(
    project: SavedProject,
    settings: StudioSettingsState,
    isPushing: Boolean,
    onDismiss: () -> Unit,
    onCopyAll: () -> Unit,
    onShare: () -> Unit,
    onPushGitHub: () -> Unit
) {
    val context = LocalContext.current
    var selectedFileIndex by remember(project.id) { mutableStateOf(0) }
    val currentFile = project.files.getOrNull(selectedFileIndex)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        GlassCard(
            settings = settings,
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .height(620.dp),
            contentPadding = 14.dp
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = project.name,
                        color = GlassTextPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${project.mode.title} • ${project.modelUsed}",
                        color = settings.accentColor,
                        fontSize = 11.sp
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = GlassTextSecondary)
                }
            }
            if (project.summary.isNotBlank()) {
                Text(project.summary, color = GlassTextSecondary, fontSize = 11.sp)
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                project.files.forEachIndexed { idx, file ->
                    GlassPillChip(
                        label = file.path.substringAfterLast('/'),
                        selected = idx == selectedFileIndex,
                        settings = settings,
                        onClick = { selectedFileIndex = idx }
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF060A15))
                    .border(0.8.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
                    .padding(10.dp)
            ) {
                if (currentFile != null) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = currentFile.path,
                                color = settings.accentColor,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            IconButton(
                                onClick = { safeCopyText(context, currentFile.path, currentFile.content) },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy File", tint = GlassTextSecondary, modifier = Modifier.size(16.dp))
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        SelectionContainer {
                            Text(
                                text = currentFile.content,
                                color = Color(0xFFE2E8F0),
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .horizontalScroll(rememberScrollState())
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GlassPillChip("Copy All", false, settings, onCopyAll)
                GlassPillChip("Share", false, settings, onShare)
                GlassPillChip(
                    label = if (isPushing) "Pushing..." else "Push GitHub",
                    selected = true,
                    settings = settings,
                    onClick = onPushGitHub
                )
            }
        }
    }
}

private fun safeCopyText(context: Context, label: String, text: String) {
    try {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        cm?.setPrimaryClip(ClipData.newPlainText(label, text))
        safeToast(context, "Copied to clipboard")
    } catch (_: Throwable) {
        safeToast(context, "Copy failed")
    }
}

private fun safeShareText(context: Context, subject: String, text: String) {
    try {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, "Share $subject"))
    } catch (_: Throwable) {
        safeToast(context, "Share unavailable")
    }
}

private fun safeToast(context: Context, msg: String) {
    try {
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    } catch (_: Throwable) {
    }
}
