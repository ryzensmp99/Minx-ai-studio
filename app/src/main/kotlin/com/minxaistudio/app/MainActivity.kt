package com.minxaistudio.app

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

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
                message = "Minx AI Studio ready. Key-driven models: ${settings.effectiveModels.size} active."
            )
        )
    }
    val attemptItems = remember { mutableStateListOf<AttemptTrackerItem>() }

    var activeTab by remember { mutableStateOf(NavTab.BUILD) }
    var showSplash by remember { mutableStateOf(true) }
    var buildConfig by remember { mutableStateOf(BuildConfigState()) }
    var isBuilding by remember { mutableStateOf(false) }
    var lastRunSucceeded by remember { mutableStateOf(false) }
    var lastBuiltProject by remember { mutableStateOf<SavedProject?>(null) }
    var activeModelInRun by remember { mutableStateOf(settings.defaultModel) }
    var lastBannerMessage by remember { mutableStateOf<String?>(null) }
    var selectedProjectForView by remember { mutableStateOf<SavedProject?>(null) }
    var errorLogDialogProject by remember { mutableStateOf<SavedProject?>(null) }
    var errorLogText by remember { mutableStateOf("") }
    var isPushingGitHub by remember { mutableStateOf(false) }

    LaunchedEffect(showSplash) {
        if (showSplash) {
            try {
                delay(1400L)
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
            if (logs.size > 300) {
                logs.removeAt(0)
            }
        } catch (_: Throwable) {
        }
    }

    fun updateSettings(updated: StudioSettingsState) {
        settings = updated
        storage.saveSettings(updated)
    }

    fun upsertProject(project: SavedProject) {
        val existingIdx = projects.indexOfFirst { it.id == project.id }
        if (existingIdx >= 0) {
            val prev = projects[existingIdx]
            projects[existingIdx] = project.copy(repoUrl = project.repoUrl.ifBlank { prev.repoUrl })
        } else {
            projects.add(0, project)
        }
        storage.saveProjects(projects.toList())
    }

    fun openGitHubRepo(project: SavedProject?) {
        val user = settings.githubUsername.trim().ifBlank { settings.githubOwnerHint.trim() }
        val targetUrl = when {
            project != null && project.repoUrl.isNotBlank() -> project.repoUrl
            user.isNotBlank() -> {
                val repoName = (project?.name ?: buildConfig.projectName)
                    .trim()
                    .lowercase()
                    .replace(Regex("[^a-z0-9._-]+"), "-")
                    .trim('-')
                    .ifBlank { "minx-ai-project" }
                "https://github.com/$user/$repoName"
            }
            else -> "https://github.com"
        }
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(targetUrl)))
        } catch (_: Throwable) {
            safeToast(context, "Cannot open browser")
        }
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
                        appendLog(LogLevel.MODEL, "Default model set to $newModel")
                        safeToast(context, "Model: $newModel")
                    },
                    onToggleFallback = { enabled ->
                        updateSettings(settings.copy(smartFallbackEnabled = enabled))
                        appendLog(LogLevel.INFO, "Auto-Fallback ${if (enabled) "ON" else "OFF"}")
                    }
                )

                Box(modifier = Modifier.weight(1f)) {
                    Crossfade(
                        targetState = activeTab,
                        animationSpec = tween(200),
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
                                onClearEditing = { buildConfig = buildConfig.copy(editingProjectId = null) },
                                onStartBuild = {
                                    if (isBuilding) return@BuildTab
                                    if (settings.activeKeys.isEmpty()) {
                                        lastBannerMessage = "Add at least one API key in Settings first."
                                        appendLog(LogLevel.WARN, "Build blocked: no API key.")
                                        safeToast(context, "Add API key in Settings")
                                        return@BuildTab
                                    }
                                    if (settings.effectiveModels.isEmpty()) {
                                        lastBannerMessage = "No models synced yet. Save API key in Settings to fetch models."
                                        appendLog(LogLevel.WARN, "Build blocked: 0 models available.")
                                        safeToast(context, "Save key in Settings to sync models")
                                        return@BuildTab
                                    }

                                    isBuilding = true
                                    lastRunSucceeded = false
                                    activeModelInRun = settings.defaultModel
                                    lastBannerMessage = null
                                    attemptItems.clear()
                                    activeTab = NavTab.LIVE

                                    scope.launch {
                                        try {
                                            val outcome = GeminiClient.generateProject(
                                                config = buildConfig,
                                                settings = settings,
                                                onLog = { lvl, msg -> scope.launch { appendLog(lvl, msg) } },
                                                onModelChanged = { m -> scope.launch { activeModelInRun = m } },
                                                onAttemptsUpdated = { list ->
                                                    scope.launch {
                                                        attemptItems.clear()
                                                        attemptItems.addAll(list)
                                                    }
                                                }
                                            )
                                            if (outcome.success && outcome.project != null) {
                                                upsertProject(outcome.project)
                                                lastBuiltProject = outcome.project
                                                lastRunSucceeded = true
                                                buildConfig = buildConfig.copy(editingProjectId = outcome.project.id)
                                                lastBannerMessage = "Saved '${outcome.project.name}' (${outcome.project.files.size} files) via ${outcome.modelUsed}."
                                                safeToast(context, "Build SUCCESS (${outcome.project.files.size} files)")
                                            } else {
                                                lastRunSucceeded = false
                                                val targetId = buildConfig.editingProjectId
                                                if (targetId != null) {
                                                    val idx = projects.indexOfFirst { it.id == targetId }
                                                    if (idx >= 0) {
                                                        projects[idx] = projects[idx].copy(lastBuildError = outcome.errorMessage)
                                                        storage.saveProjects(projects.toList())
                                                    }
                                                }
                                                lastBannerMessage = "Build FAIL: ${outcome.errorMessage}"
                                                safeToast(context, "Build FAILED")
                                            }
                                        } catch (t: Throwable) {
                                            val msg = t.message ?: t.javaClass.simpleName
                                            lastRunSucceeded = false
                                            appendLog(LogLevel.ERROR, "FAIL: $msg")
                                            lastBannerMessage = "Build FAIL: $msg"
                                        } finally {
                                            isBuilding = false
                                        }
                                    }
                                },
                                onLoadDemo = {
                                    val demo = GeminiClient.createDemoProject(buildConfig)
                                    upsertProject(demo)
                                    lastBuiltProject = demo
                                    appendLog(LogLevel.SUCCESS, "Loaded demo '${demo.name}'.")
                                    lastBannerMessage = "Demo '${demo.name}' saved in Projects."
                                },
                                onToggleFallback = { enabled ->
                                    updateSettings(settings.copy(smartFallbackEnabled = enabled))
                                },
                                onOpenSettings = { activeTab = NavTab.SETTINGS },
                                onOpenLive = { activeTab = NavTab.LIVE },
                                onOpenProjects = { activeTab = NavTab.PROJECTS }
                            )

                            NavTab.PROJECTS -> ProjectsTab(
                                projects = projects,
                                settings = settings,
                                onOpenProject = { selectedProjectForView = it },
                                onUpdateProject = { target ->
                                    buildConfig = buildConfig.copy(
                                        mode = target.mode,
                                        projectName = target.name,
                                        prompt = target.prompt,
                                        editingProjectId = target.id
                                    )
                                    activeTab = NavTab.BUILD
                                    safeToast(context, "Updating ${target.name}")
                                },
                                onDownloadZip = { target ->
                                    val savedPath = exportProjectZipToDownloads(context, target)
                                    if (savedPath != null) {
                                        appendLog(LogLevel.SUCCESS, "ZIP exported: $savedPath")
                                        safeToast(context, "ZIP saved: $savedPath")
                                    } else {
                                        appendLog(LogLevel.ERROR, "ZIP export failed for ${target.name}")
                                        safeToast(context, "ZIP export failed")
                                    }
                                },
                                onFetchErrorLog = { target ->
                                    errorLogDialogProject = target
                                    errorLogText = target.lastBuildError.ifBlank { "Fetching GitHub Actions error log..." }
                                    scope.launch {
                                        val res = GeminiClient.fetchLatestGitHubErrorLog(
                                            project = target,
                                            token = settings.githubPat,
                                            usernameHint = settings.githubUsername
                                        )
                                        errorLogText = res.detail.ifBlank { res.message }
                                    }
                                },
                                onOpenRepo = { target -> openGitHubRepo(target) },
                                onDeleteProject = { target ->
                                    projects.removeAll { it.id == target.id }
                                    storage.saveProjects(projects.toList())
                                    appendLog(LogLevel.INFO, "Deleted project '${target.name}'.")
                                },
                                onLoadDemo = {
                                    val demo = GeminiClient.createDemoProject(buildConfig)
                                    upsertProject(demo)
                                }
                            )

                            NavTab.LIVE -> LiveTab(
                                logs = logs,
                                attempts = attemptItems,
                                settings = settings,
                                isBuilding = isBuilding,
                                lastRunSucceeded = lastRunSucceeded,
                                lastBuiltProject = lastBuiltProject,
                                activeModel = if (isBuilding) activeModelInRun else settings.defaultModel,
                                onResetLive = {
                                    logs.clear()
                                    attemptItems.clear()
                                    lastRunSucceeded = false
                                },
                                onDownloadZip = { proj ->
                                    val saved = exportProjectZipToDownloads(context, proj)
                                    if (saved != null) {
                                        appendLog(LogLevel.SUCCESS, "ZIP downloaded: $saved")
                                        safeToast(context, "ZIP saved: $saved")
                                    } else {
                                        safeToast(context, "ZIP export failed")
                                    }
                                },
                                onOpenRepo = { openGitHubRepo(lastBuiltProject) }
                            )

                            NavTab.SETTINGS -> SettingsTab(
                                settings = settings,
                                onSaveAllAndSync = { newSettings ->
                                    updateSettings(newSettings)
                                    if (newSettings.activeKeys.isEmpty()) {
                                        updateSettings(
                                            newSettings.copy(
                                                discoveredModels = emptyList(),
                                                modelOrder = emptyList(),
                                                defaultModel = ""
                                            )
                                        )
                                        appendLog(LogLevel.WARN, "No API keys saved. Models cleared.")
                                        safeToast(context, "Saved (0 keys, 0 models)")
                                        return@SettingsTab
                                    }
                                    scope.launch {
                                        val res = GeminiClient.discoverModelsForKeys(
                                            keys = newSettings.activeKeys,
                                            onLog = { lvl, msg -> scope.launch { appendLog(lvl, msg) } }
                                        )
                                        if (res.success) {
                                            val ordered = GeminiModels.buildOrderedList(
                                                discoveredModels = res.models,
                                                customOrder = newSettings.modelOrder,
                                                deletedModels = newSettings.deletedModels
                                            )
                                            val nextDefault = if (newSettings.defaultModel in ordered) {
                                                newSettings.defaultModel
                                            } else {
                                                ordered.firstOrNull().orEmpty()
                                            }
                                            updateSettings(
                                                newSettings.copy(
                                                    discoveredModels = res.models,
                                                    modelOrder = ordered,
                                                    defaultModel = nextDefault
                                                )
                                            )
                                            activeModelInRun = nextDefault
                                            appendLog(LogLevel.SUCCESS, "Synced ${ordered.size} models. Active #1: $nextDefault")
                                            safeToast(context, "Saved & synced ${ordered.size} models")
                                        } else {
                                            safeToast(context, res.message)
                                        }
                                    }
                                },
                                onUpdateSettings = { updated -> updateSettings(updated) },
                                onReplaySplash = { showSplash = true },
                                onResetTheme = {
                                    settings = storage.resetThemeOnly(settings)
                                    safeToast(context, "Theme reset")
                                },
                                onClearProjects = {
                                    projects.clear()
                                    storage.saveProjects(emptyList())
                                    appendLog(LogLevel.WARN, "Cleared all projects.")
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

            errorLogDialogProject?.let { errProj ->
                Dialog(
                    onDismissRequest = { errorLogDialogProject = null },
                    properties = DialogProperties(usePlatformDefaultWidth = false)
                ) {
                    GlassCard(
                        settings = settings,
                        modifier = Modifier
                            .fillMaxWidth(0.94f)
                            .height(500.dp),
                        contentPadding = 14.dp
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "GitHub Error Log — ${errProj.name}",
                                color = GlassTextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { errorLogDialogProject = null }) {
                                Icon(Icons.Default.Close, contentDescription = "Close", tint = GlassTextSecondary)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF060A15))
                                .padding(10.dp)
                        ) {
                            SelectionContainer {
                                Text(
                                    text = errorLogText,
                                    color = Color(0xFFFCA5A5),
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .verticalScroll(rememberScrollState())
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            GlassPillChip(
                                label = "Copy Error Log",
                                selected = true,
                                settings = settings,
                                onClick = { safeCopyText(context, "GitHub Error Log", errorLogText) }
                            )
                            GlassPillChip(
                                label = "Update in Build",
                                selected = false,
                                settings = settings,
                                onClick = {
                                    buildConfig = buildConfig.copy(
                                        mode = errProj.mode,
                                        projectName = errProj.name,
                                        prompt = "${errProj.prompt}\n\nFix this GitHub Actions error:\n$errorLogText".trim(),
                                        editingProjectId = errProj.id
                                    )
                                    errorLogDialogProject = null
                                    activeTab = NavTab.BUILD
                                }
                            )
                        }
                    }
                }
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
                    onDownloadZip = {
                        val saved = exportProjectZipToDownloads(context, proj)
                        safeToast(context, if (saved != null) "ZIP saved: $saved" else "ZIP export failed")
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
                                    project = proj,
                                    token = settings.githubPat,
                                    usernameHint = settings.githubUsername,
                                    onLog = { lvl, msg -> scope.launch { appendLog(lvl, msg) } }
                                )
                                if (res.success && res.repoUrl.isNotBlank()) {
                                    upsertProject(proj.copy(repoUrl = res.repoUrl))
                                }
                                safeToast(context, res.message)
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
    onModelSelected: (String) -> Unit,
    onToggleFallback: (Boolean) -> Unit
) {
    var showModelPicker by remember { mutableStateOf(false) }
    val models = settings.effectiveModels

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        MinxLogoEmblem(settings = settings, size = 36.dp)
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
                                models.isNotEmpty() -> Color(0xFF10B981)
                                else -> Color(0xFFF59E0B)
                            }
                        )
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (models.isEmpty()) "No Keys / 0 Models"
                    else "Fallback ${if (settings.smartFallbackEnabled) "ON" else "OFF"} • ${settings.maxAttempts} att • ${settings.requestTimeoutMinutes}m",
                    color = GlassTextSecondary,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        GlassPillChip(
            label = if (settings.smartFallbackEnabled) "FB:ON" else "FB:OFF",
            selected = settings.smartFallbackEnabled,
            settings = settings,
            onClick = { onToggleFallback(!settings.smartFallbackEnabled) }
        )
        Spacer(Modifier.width(6.dp))

        val pillShape = RoundedCornerShape(20.dp)
        Row(
            modifier = Modifier
                .clip(pillShape)
                .background(settings.accentColor.copy(alpha = 0.14f))
                .border(1.dp, settings.accentColor.copy(alpha = 0.50f), pillShape)
                .clickable { if (models.isNotEmpty()) showModelPicker = true }
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = settings.accentColor, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(4.dp))
            Text(
                text = if (activeModel.isBlank()) "None" else activeModel.removePrefix("gemini-").take(12),
                color = GlassTextPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }

    if (showModelPicker && models.isNotEmpty()) {
        Dialog(onDismissRequest = { showModelPicker = false }) {
            GlassCard(settings = settings, modifier = Modifier.fillMaxWidth(0.92f), contentPadding = 16.dp) {
                Text("Select Active Model", color = GlassTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                LazyColumn(modifier = Modifier.height(320.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(models) { model ->
                        val selected = model.equals(settings.defaultModel, ignoreCase = true)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) settings.accentColor.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.04f))
                                .clickable {
                                    onModelSelected(model)
                                    showModelPicker = false
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(model, color = GlassTextPrimary, fontSize = 12.sp, modifier = Modifier.weight(1f))
                            if (selected) Icon(Icons.Default.CheckCircle, contentDescription = null, tint = settings.accentColor, modifier = Modifier.size(18.dp))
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
    onClearEditing: () -> Unit,
    onStartBuild: () -> Unit,
    onLoadDemo: () -> Unit,
    onToggleFallback: (Boolean) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenLive: () -> Unit,
    onOpenProjects: () -> Unit
) {
    val models = settings.effectiveModels
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        GlassCard(settings = settings, contentPadding = 12.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (config.editingProjectId != null) "Update Mode: ${config.projectName}" else "Synced Model Chain (${models.size})",
                        color = GlassTextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (models.isEmpty()) "No models synced. Add API key & tap Save in Settings."
                        else models.take(4).joinToString(" -> "),
                        color = settings.accentColor,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (config.editingProjectId != null) {
                    GlassPillChip(
                        label = "New",
                        selected = false,
                        settings = settings,
                        onClick = onClearEditing
                    )
                }
            }
        }

        AnimatedVisibility(visible = !statusBanner.isNullOrBlank()) {
            GlassCard(settings = settings, contentPadding = 12.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = settings.accentColor, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(statusBanner.orEmpty(), color = GlassTextPrimary, fontSize = 12.sp, modifier = Modifier.weight(1f))
                    IconButton(onClick = onDismissBanner, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Close, contentDescription = null, tint = GlassTextSecondary, modifier = Modifier.size(16.dp))
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (models.isEmpty()) {
                        GlassPillChip(
                            label = "Settings",
                            selected = true,
                            settings = settings,
                            onClick = onOpenSettings
                        )
                    }
                    GlassPillChip(
                        label = "Projects",
                        selected = false,
                        settings = settings,
                        onClick = onOpenProjects
                    )
                    GlassPillChip(
                        label = "Live",
                        selected = false,
                        settings = settings,
                        onClick = onOpenLive
                    )
                }
            }
        }

        GlassCard(settings = settings) {
            GlassSectionHeader("Build Mode", config.mode.subtitle, settings)
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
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
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (selected) Brush.horizontalGradient(listOf(settings.liquidButtonColor, settings.accentColor))
                                else Brush.horizontalGradient(listOf(Color.White.copy(alpha = 0.06f), Color.White.copy(alpha = 0.04f)))
                            )
                            .clickable { onConfigChange(config.copy(mode = mode)) }
                            .padding(horizontal = 13.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(mode.shortLabel, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        GlassCard(settings = settings) {
            GlassSectionHeader(
                title = "Smart AI Pipeline",
                subtitle = "Model: ${activeModel.ifBlank { "None" }} • Fallback: ${if (settings.smartFallbackEnabled) "ON" else "OFF"}",
                settings = settings,
                trailing = {
                    Switch(
                        checked = settings.smartFallbackEnabled,
                        onCheckedChange = onToggleFallback,
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = settings.accentColor)
                    )
                }
            )
            Spacer(Modifier.height(10.dp))
            Text("Project Name", color = GlassTextSecondary, fontSize = 11.sp)
            Spacer(Modifier.height(5.dp))
            GlassInputField(
                value = config.projectName,
                onValueChange = { onConfigChange(config.copy(projectName = it)) },
                placeholder = "e.g. CoreMenuX",
                settings = settings
            )
            Spacer(Modifier.height(10.dp))
            Text("Describe What To Build", color = GlassTextSecondary, fontSize = 11.sp)
            Spacer(Modifier.height(5.dp))
            GlassInputField(
                value = config.prompt,
                onValueChange = { onConfigChange(config.copy(prompt = it)) },
                placeholder = "Features, GUIs, commands, multi-file requirements...",
                settings = settings,
                singleLine = false,
                minLines = 4,
                maxLines = 8
            )
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                LiquidActionButton(
                    text = if (isBuilding) "Building..." else if (config.editingProjectId != null) "Update Project" else "Build with AI",
                    settings = settings,
                    enabled = !isBuilding,
                    onClick = onStartBuild,
                    modifier = Modifier.weight(1f),
                    leadingIcon = {
                        if (isBuilding) CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                        else Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                )
                Box(
                    modifier = Modifier
                        .height(50.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.07f))
                        .border(1.dp, settings.accentColor.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                        .clickable(enabled = !isBuilding) { onLoadDemo() }
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Demo", color = GlassTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun ProjectsTab(
    projects: List<SavedProject>,
    settings: StudioSettingsState,
    onOpenProject: (SavedProject) -> Unit,
    onUpdateProject: (SavedProject) -> Unit,
    onDownloadZip: (SavedProject) -> Unit,
    onFetchErrorLog: (SavedProject) -> Unit,
    onOpenRepo: (SavedProject) -> Unit,
    onDeleteProject: (SavedProject) -> Unit,
    onLoadDemo: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = projects.filter {
        query.isBlank() || it.name.contains(query, ignoreCase = true) || it.summary.contains(query, ignoreCase = true)
    }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(4.dp))
        GlassInputField(
            value = query,
            onValueChange = { query = it },
            placeholder = "Search projects...",
            settings = settings,
            trailing = { Icon(Icons.Default.Search, contentDescription = null, tint = GlassTextSecondary, modifier = Modifier.size(18.dp)) }
        )
        Spacer(Modifier.height(10.dp))

        if (filtered.isEmpty()) {
            GlassCard(settings = settings) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Folder, contentDescription = null, tint = settings.accentColor, modifier = Modifier.size(36.dp))
                    Spacer(Modifier.height(8.dp))
                    Text("No Projects Yet", color = GlassTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    LiquidActionButton(text = "Load Demo", settings = settings, onClick = onLoadDemo, modifier = Modifier.fillMaxWidth(0.6f))
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 16.dp)) {
                items(filtered, key = { it.id }) { proj ->
                    var menuExpanded by remember { mutableStateOf(false) }
                    GlassCard(settings = settings, modifier = Modifier.clickable { onUpdateProject(proj) }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(proj.name, color = GlassTextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "${proj.mode.shortLabel} • ${proj.files.size} files • ${proj.createdAt}",
                                    color = settings.accentColor,
                                    fontSize = 11.sp
                                )
                                Text(
                                    text = "Tap card to Update in Build",
                                    color = GlassTextSecondary,
                                    fontSize = 10.sp
                                )
                            }
                            Box {
                                IconButton(onClick = { menuExpanded = true }) {
                                    Icon(Icons.Default.MoreVert, contentDescription = "More", tint = GlassTextPrimary)
                                }
                                DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                                    DropdownMenuItem(
                                        text = { Text("Update Project") },
                                        leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
                                        onClick = { menuExpanded = false; onUpdateProject(proj) }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Download ZIP") },
                                        leadingIcon = { Icon(Icons.Default.Download, contentDescription = null) },
                                        onClick = { menuExpanded = false; onDownloadZip(proj) }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("GitHub Error Log") },
                                        leadingIcon = { Icon(Icons.Default.Terminal, contentDescription = null) },
                                        onClick = { menuExpanded = false; onFetchErrorLog(proj) }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Open Files") },
                                        leadingIcon = { Icon(Icons.Default.Code, contentDescription = null) },
                                        onClick = { menuExpanded = false; onOpenProject(proj) }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Open GitHub Repo") },
                                        leadingIcon = { Icon(Icons.Default.OpenInBrowser, contentDescription = null) },
                                        onClick = { menuExpanded = false; onOpenRepo(proj) }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Delete") },
                                        leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null) },
                                        onClick = { menuExpanded = false; onDeleteProject(proj) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveTab(
    logs: List<LogEntry>,
    attempts: List<AttemptTrackerItem>,
    settings: StudioSettingsState,
    isBuilding: Boolean,
    lastRunSucceeded: Boolean,
    lastBuiltProject: SavedProject?,
    activeModel: String,
    onResetLive: () -> Unit,
    onDownloadZip: (SavedProject) -> Unit,
    onOpenRepo: () -> Unit
) {
    val listState = rememberLazyListState()
    LaunchedEffect(logs.size) {
        if (logs.isNotEmpty()) {
            try { listState.animateScrollToItem(logs.lastIndex) } catch (_: Throwable) {}
        }
    }

    val hasFailed = logs.any { it.level == LogLevel.ERROR } && !isBuilding

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(4.dp))

        if (isBuilding || attempts.isNotEmpty()) {
            GlassCard(settings = settings, contentPadding = 12.dp) {
                Text(
                    text = if (isBuilding) "Generating via ${activeModel.ifBlank { "Model" }}..." else "Attempt Summary",
                    color = GlassTextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    attempts.forEach { item ->
                        val bg = when (item.status) {
                            AttemptStatus.SUCCESS -> Color(0xFF10B981).copy(alpha = 0.25f)
                            AttemptStatus.FAILED -> Color(0xFFEF4444).copy(alpha = 0.28f)
                            AttemptStatus.RUNNING -> settings.accentColor.copy(alpha = 0.28f)
                            AttemptStatus.PENDING -> Color.White.copy(alpha = 0.06f)
                        }
                        val border = when (item.status) {
                            AttemptStatus.SUCCESS -> Color(0xFF34D399)
                            AttemptStatus.FAILED -> Color(0xFFFB7185)
                            AttemptStatus.RUNNING -> settings.accentColor
                            AttemptStatus.PENDING -> Color.White.copy(alpha = 0.14f)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(bg)
                                .border(1.dp, border, RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Attempt ${item.attemptNumber}: ${item.status.name}",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
                if (isBuilding) {
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth().height(3.dp), color = settings.accentColor)
                }
            }
            Spacer(Modifier.height(10.dp))
        }

        GlassCard(
            settings = settings,
            modifier = Modifier.fillMaxWidth().weight(1f),
            contentPadding = 10.dp
        ) {
            if (logs.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Idle — start a build to see live progress.", color = GlassTextSecondary, fontSize = 12.sp)
                }
            } else {
                LazyColumn(state = listState, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(logs, key = { it.id }) { entry ->
                        val col = when (entry.level) {
                            LogLevel.SUCCESS -> Color(0xFF34D399)
                            LogLevel.ERROR -> Color(0xFFFB7185)
                            LogLevel.FALLBACK -> Color(0xFFFBBF24)
                            LogLevel.WARN -> Color(0xFFFB923C)
                            LogLevel.MODEL -> settings.accentColor
                            LogLevel.INFO -> Color(0xFF94A3B8)
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF060A15).copy(alpha = 0.72f))
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Text(entry.level.label, color = col, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                            Spacer(Modifier.width(6.dp))
                            Text(entry.message, color = col, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (lastRunSucceeded && lastBuiltProject != null && !isBuilding) {
                LiquidActionButton(
                    text = "Download ZIP",
                    settings = settings,
                    onClick = { onDownloadZip(lastBuiltProject) },
                    modifier = Modifier.weight(1f)
                )
            } else if (hasFailed) {
                GlassPillChip(
                    label = "Reset Live",
                    selected = true,
                    settings = settings,
                    onClick = onResetLive
                )
            } else {
                GlassPillChip(
                    label = "Reset",
                    selected = false,
                    settings = settings,
                    onClick = onResetLive
                )
            }

            GlassPillChip(
                label = "GitHub Repo",
                selected = false,
                settings = settings,
                onClick = onOpenRepo
            )
        }
    }
}

@Composable
private fun SettingsTab(
    settings: StudioSettingsState,
    onSaveAllAndSync: (StudioSettingsState) -> Unit,
    onUpdateSettings: (StudioSettingsState) -> Unit,
    onReplaySplash: () -> Unit,
    onResetTheme: () -> Unit,
    onClearProjects: () -> Unit,
    onLog: (LogLevel, String) -> Unit
) {
    val context = LocalContext.current
    val keyDrafts = remember {
        mutableStateListOf<ApiKeyEntry>().apply {
            if (settings.apiKeys.isNotEmpty()) addAll(settings.apiKeys)
            else if (settings.geminiApiKey.isNotBlank()) {
                add(
                    ApiKeyEntry(
                        label = "Key 1",
                        key = settings.geminiApiKey,
                        provider = ApiProvider.GEMINI,
                        baseUrl = ApiProvider.GEMINI.defaultBaseUrl
                    )
                )
            }
        }
    }
    var selectedProvider by remember { mutableStateOf(ApiProvider.GEMINI) }
    var newKeyLabel by remember { mutableStateOf("") }
    var newKeyValue by remember { mutableStateOf("") }
    var newBaseUrl by remember { mutableStateOf(ApiProvider.GEMINI.defaultBaseUrl) }
    var showNewKey by remember { mutableStateOf(false) }

    var githubPatDraft by remember(settings.githubPat) { mutableStateOf(settings.githubPat) }
    var githubUserDraft by remember(settings.githubUsername) { mutableStateOf(settings.githubUsername) }
    var showPat by remember { mutableStateOf(false) }

    var timeoutDraft by remember(settings.requestTimeoutMinutes) { mutableStateOf(settings.requestTimeoutMinutes.toString()) }
    var attemptsDraft by remember(settings.maxAttempts) { mutableStateOf(settings.maxAttempts.toString()) }

    val models = settings.effectiveModels

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        GlassCard(settings = settings) {
            GlassSectionHeader("Multi-API Key Vault", "Gemini, OpenRouter & Custom OpenAI endpoints", settings)
            Spacer(Modifier.height(10.dp))

            keyDrafts.forEachIndexed { idx, entry ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White.copy(alpha = 0.05f))
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${entry.label.ifBlank { "Key ${idx + 1}" }} • ${entry.provider.label}",
                            color = GlassTextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${entry.key.take(8)}... • ${entry.baseUrl}",
                            color = GlassTextSecondary,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = { keyDrafts.removeAt(idx) }, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "Remove key", tint = Color(0xFFFB7185), modifier = Modifier.size(16.dp))
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Text("Provider", color = GlassTextSecondary, fontSize = 11.sp)
            Spacer(Modifier.height(5.dp))
            ScrollableChipRow(
                items = ApiProvider.entries.map { it.id },
                selected = selectedProvider.id,
                settings = settings,
                onSelect = { id ->
                    val prov = ApiProvider.fromId(id)
                    selectedProvider = prov
                    newBaseUrl = prov.defaultBaseUrl
                },
                labelFor = { id -> ApiProvider.fromId(id).label }
            )

            Spacer(Modifier.height(8.dp))
            GlassInputField(value = newKeyLabel, onValueChange = { newKeyLabel = it }, placeholder = "Key label (e.g. OpenRouter Free)", settings = settings)
            Spacer(Modifier.height(6.dp))
            GlassInputField(
                value = newKeyValue,
                onValueChange = { newKeyValue = it },
                placeholder = if (selectedProvider == ApiProvider.GEMINI) "AIzaSy..." else "sk-... or provider API key",
                settings = settings,
                isSecret = !showNewKey,
                monospace = true,
                trailing = {
                    IconButton(onClick = { showNewKey = !showNewKey }, modifier = Modifier.size(26.dp)) {
                        Icon(if (showNewKey) Icons.Default.VisibilityOff else Icons.Default.Visibility, contentDescription = null, tint = settings.accentColor)
                    }
                }
            )
            Spacer(Modifier.height(6.dp))
            GlassInputField(
                value = newBaseUrl,
                onValueChange = { newBaseUrl = it },
                placeholder = selectedProvider.defaultBaseUrl,
                settings = settings,
                monospace = true
            )
            Spacer(Modifier.height(8.dp))
            GlassPillChip(
                label = "Add Key",
                selected = true,
                settings = settings,
                onClick = {
                    val k = newKeyValue.trim()
                    if (k.isNotBlank()) {
                        val cleanUrl = newBaseUrl.trim().trimEnd('/').ifBlank { selectedProvider.defaultBaseUrl }
                        keyDrafts.add(
                            ApiKeyEntry(
                                label = newKeyLabel.trim().ifBlank { "${selectedProvider.label} ${keyDrafts.size + 1}" },
                                key = k,
                                provider = selectedProvider,
                                baseUrl = cleanUrl
                            )
                        )
                        newKeyLabel = ""
                        newKeyValue = ""
                        safeToast(context, "Key added (tap Save below)")
                    }
                }
            )

            Spacer(Modifier.height(14.dp))
            Text("GitHub PAT", color = GlassTextSecondary, fontSize = 11.sp)
            Spacer(Modifier.height(4.dp))
            GlassInputField(
                value = githubPatDraft,
                onValueChange = { githubPatDraft = it },
                placeholder = "ghp_... or github_pat_...",
                settings = settings,
                isSecret = !showPat,
                monospace = true,
                trailing = {
                    IconButton(onClick = { showPat = !showPat }, modifier = Modifier.size(26.dp)) {
                        Icon(if (showPat) Icons.Default.VisibilityOff else Icons.Default.Visibility, contentDescription = null, tint = settings.accentColor)
                    }
                }
            )
            Spacer(Modifier.height(8.dp))
            Text("GitHub Username", color = GlassTextSecondary, fontSize = 11.sp)
            Spacer(Modifier.height(4.dp))
            GlassInputField(value = githubUserDraft, onValueChange = { githubUserDraft = it }, placeholder = "e.g. ryzensmp99", settings = settings)

            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(modifier = Modifier.weight(1f)) {
                    GlassInputField(
                        value = timeoutDraft,
                        onValueChange = { timeoutDraft = it.filter { c -> c.isDigit() }.take(3) },
                        placeholder = "Timeout (min)",
                        settings = settings,
                        monospace = true
                    )
                }
                Box(modifier = Modifier.weight(1f)) {
                    GlassInputField(
                        value = attemptsDraft,
                        onValueChange = { attemptsDraft = it.filter { c -> c.isDigit() }.take(3) },
                        placeholder = "Max attempts",
                        settings = settings,
                        monospace = true
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            LiquidActionButton(
                text = "Save Keys, GitHub & Sync Models",
                settings = settings,
                onClick = {
                    val mins = (timeoutDraft.toIntOrNull() ?: 20).coerceIn(1, 120)
                    val att = (attemptsDraft.toIntOrNull() ?: 7).coerceIn(1, 100)
                    val effectiveKeys = if (keyDrafts.isNotEmpty()) {
                        keyDrafts.toList()
                    } else if (newKeyValue.trim().isNotBlank()) {
                        listOf(
                            ApiKeyEntry(
                                label = newKeyLabel.trim().ifBlank { "${selectedProvider.label} 1" },
                                key = newKeyValue.trim(),
                                provider = selectedProvider,
                                baseUrl = newBaseUrl.trim().trimEnd('/').ifBlank { selectedProvider.defaultBaseUrl }
                            )
                        )
                    } else {
                        emptyList()
                    }
                    val updated = settings.copy(
                        apiKeys = effectiveKeys,
                        geminiApiKey = effectiveKeys.firstOrNull { it.enabled && it.provider == ApiProvider.GEMINI }?.key
                            ?: effectiveKeys.firstOrNull { it.enabled }?.key.orEmpty(),
                        githubPat = githubPatDraft.trim(),
                        githubUsername = githubUserDraft.trim(),
                        githubOwnerHint = githubUserDraft.trim(),
                        requestTimeoutMinutes = mins,
                        maxAttempts = att
                    )
                    onSaveAllAndSync(updated)
                }
            )
        }

        GlassCard(settings = settings) {
            GlassSectionHeader("Models Box (${models.size})", "Right-end 3-dot: Move Up / Move Down / Delete", settings)
            Spacer(Modifier.height(8.dp))
            if (models.isEmpty()) {
                Text("No models available. Add an API key and tap Save above.", color = GlassTextSecondary, fontSize = 12.sp)
            } else {
                models.forEachIndexed { idx, model ->
                    var menuOpen by remember(model) { mutableStateOf(false) }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White.copy(alpha = if (idx == 0) 0.09f else 0.04f))
                            .padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${idx + 1}. $model",
                            color = GlassTextPrimary,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Box {
                            IconButton(onClick = { menuOpen = true }, modifier = Modifier.size(30.dp)) {
                                Icon(Icons.Default.MoreVert, contentDescription = "Model actions", tint = GlassTextPrimary, modifier = Modifier.size(18.dp))
                            }
                            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                                DropdownMenuItem(
                                    text = { Text("Move Up") },
                                    onClick = {
                                        menuOpen = false
                                        if (idx > 0) {
                                            val list = models.toMutableList()
                                            val item = list.removeAt(idx)
                                            list.add(idx - 1, item)
                                            onUpdateSettings(settings.copy(modelOrder = list, defaultModel = list.first()))
                                        }
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Move Down") },
                                    onClick = {
                                        menuOpen = false
                                        if (idx < models.lastIndex) {
                                            val list = models.toMutableList()
                                            val item = list.removeAt(idx)
                                            list.add(idx + 1, item)
                                            onUpdateSettings(settings.copy(modelOrder = list, defaultModel = list.first()))
                                        }
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Delete") },
                                    onClick = {
                                        menuOpen = false
                                        val nextList = models.filterNot { it.equals(model, ignoreCase = true) }
                                        val nextDeleted = (settings.deletedModels + model).distinctBy { it.lowercase() }
                                        onUpdateSettings(
                                            settings.copy(
                                                modelOrder = nextList,
                                                deletedModels = nextDeleted,
                                                defaultModel = nextList.firstOrNull().orEmpty()
                                            )
                                        )
                                        onLog(LogLevel.INFO, "Deleted model $model")
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        GlassCard(settings = settings) {
            GlassSectionHeader("Theme & Maintenance", "Presets, glow & storage", settings)
            Spacer(Modifier.height(8.dp))
            ScrollableChipRow(
                items = StudioThemePresets.PRESETS.map { it.id },
                selected = settings.themePresetId,
                settings = settings,
                onSelect = { presetId ->
                    val preset = StudioThemePresets.PRESETS.firstOrNull { it.id == presetId } ?: return@ScrollableChipRow
                    onUpdateSettings(
                        settings.copy(
                            themePresetId = preset.id,
                            accentHex = preset.accentHex,
                            liquidButtonHex = preset.liquidButtonHex,
                            secondaryHex = preset.secondaryHex,
                            bgTopHex = preset.bgTopHex,
                            bgBottomHex = preset.bgBottomHex
                        )
                    )
                },
                labelFor = { id ->
                    StudioThemePresets.PRESETS.firstOrNull { it.id == id }?.name ?: id
                }
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Glow Intensity: ${(settings.glowIntensity * 100).toInt()}%",
                color = GlassTextSecondary,
                fontSize = 11.sp
            )
            Slider(
                value = settings.glowIntensity,
                onValueChange = { value ->
                    onUpdateSettings(settings.copy(glowIntensity = value.coerceIn(0.25f, 1.0f)))
                },
                valueRange = 0.25f..1.0f,
                colors = SliderDefaults.colors(
                    thumbColor = settings.accentColor,
                    activeTrackColor = settings.accentColor
                )
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassPillChip(
                    label = "Replay Splash",
                    selected = false,
                    settings = settings,
                    onClick = onReplaySplash
                )
                GlassPillChip(
                    label = "Reset Theme",
                    selected = false,
                    settings = settings,
                    onClick = onResetTheme
                )
                GlassPillChip(
                    label = "Clear Projects",
                    selected = false,
                    settings = settings,
                    onClick = onClearProjects
                )
            }
        }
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
            .navigationBarsPadding()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        NavTab.entries.forEach { tab ->
            val selected = tab == activeTab
            val icon = when (tab) {
                NavTab.BUILD -> Icons.Default.Build
                NavTab.PROJECTS -> Icons.Default.Folder
                NavTab.LIVE -> Icons.Default.Terminal
                NavTab.SETTINGS -> Icons.Default.Settings
            }
            val tint by animateColorAsState(if (selected) settings.accentColor else GlassTextSecondary, label = "nav")
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (selected) settings.accentColor.copy(alpha = 0.14f) else Color.Transparent)
                    .clickable { onSelectTab(tab) }
                    .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(contentAlignment = Alignment.TopEnd) {
                    Icon(icon, contentDescription = tab.label, tint = tint, modifier = Modifier.size(22.dp))
                    if (tab == NavTab.PROJECTS && projectCount > 0) {
                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(settings.accentColor))
                    }
                }
                Spacer(Modifier.height(3.dp))
                Text(tab.label, color = tint, fontSize = 11.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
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
    onDownloadZip: () -> Unit,
    onPushGitHub: () -> Unit
) {
    var selectedIdx by remember(project.id) { mutableStateOf(0) }
    val currentFile = project.files.getOrNull(selectedIdx)

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        GlassCard(settings = settings, modifier = Modifier.fillMaxWidth(0.95f).height(600.dp), contentPadding = 14.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(project.name, color = GlassTextPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text("${project.files.size} files • ${project.modelUsed}", color = settings.accentColor, fontSize = 11.sp)
                }
                IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = null, tint = GlassTextSecondary) }
            }
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                project.files.forEachIndexed { i, f ->
                    GlassPillChip(
                        label = f.path.substringAfterLast('/'),
                        selected = i == selectedIdx,
                        settings = settings,
                        onClick = { selectedIdx = i }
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
                    .padding(10.dp)
            ) {
                if (currentFile != null) {
                    SelectionContainer {
                        Text(
                            text = currentFile.content,
                            color = Color(0xFFE2E8F0),
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).horizontalScroll(rememberScrollState())
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassPillChip(
                    label = "Copy All",
                    selected = false,
                    settings = settings,
                    onClick = onCopyAll
                )
                GlassPillChip(
                    label = "ZIP",
                    selected = false,
                    settings = settings,
                    onClick = onDownloadZip
                )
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

private fun exportProjectZipToDownloads(context: Context, project: SavedProject): String? {
    return try {
        val baos = ByteArrayOutputStream()
        ZipOutputStream(baos).use { zos ->
            project.files.forEach { file ->
                val clean = file.path.trim().trimStart('/').ifBlank { "file_${UUID.randomUUID()}.txt" }
                zos.putNextEntry(ZipEntry(clean))
                zos.write(file.content.toByteArray(Charsets.UTF_8))
                zos.closeEntry()
            }
        }
        val bytes = baos.toByteArray()
        val fileName = "${project.name.replace(Regex("[^a-zA-Z0-9._-]+"), "_")}.zip"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, "application/zip")
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: return null
            resolver.openOutputStream(uri)?.use { it.write(bytes) }
            values.clear()
            values.put(MediaStore.Downloads.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            "Downloads/$fileName"
        } else {
            val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            if (!dir.exists()) dir.mkdirs()
            val out = File(dir, fileName)
            FileOutputStream(out).use { it.write(bytes) }
            out.absolutePath
        }
    } catch (_: Throwable) {
        null
    }
}

private fun safeCopyText(context: Context, label: String, text: String) {
    try {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        cm?.setPrimaryClip(ClipData.newPlainText(label, text))
        safeToast(context, "Copied")
    } catch (_: Throwable) {
        safeToast(context, "Copy failed")
    }
}

private fun safeToast(context: Context, msg: String) {
    try {
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    } catch (_: Throwable) {
    }
}
