package com.minxaistudio.app

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Base64
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.BufferedReader
import java.io.File
import java.io.FileOutputStream
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipInputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        setContent {
            MinxStudioRoot()
        }
    }
}

private enum class StudioTab(val label: String) {
    BUILD("Build"),
    PROJECTS("Projects"),
    LIVE("Live"),
    SETTINGS("Settings")
}

private enum class ThemeAccent(
    val id: String,
    val label: String,
    val primary: Color,
    val secondary: Color
) {
    CYAN("cyan", "Cyan", Color(0xFF00E5FF), Color(0xFF38BDF8)),
    VIOLET("violet", "Violet", Color(0xFFA855F7), Color(0xFF818CF8)),
    EMERALD("emerald", "Emerald", Color(0xFF10B981), Color(0xFF34D399)),
    AMBER("amber", "Amber", Color(0xFFF59E0B), Color(0xFFFBBF24)),
    ROSE("rose", "Rose", Color(0xFFF43F5E), Color(0xFFFB7185)),
    BLUE("blue", "Blue", Color(0xFF3B82F6), Color(0xFF60A5FA));

    companion object {
        fun fromId(id: String?): ThemeAccent =
            entries.firstOrNull { it.id == id } ?: CYAN
    }
}

private data class GitHubRepo(
    val fullName: String,
    val name: String,
    val description: String,
    val language: String,
    val defaultBranch: String,
    val isPrivate: Boolean,
    val updatedAt: String
)

private data class WorkflowRunInfo(
    val id: Long,
    val name: String,
    val status: String,
    val conclusion: String,
    val htmlUrl: String,
    val createdAt: String
)

private data class GeneratedFile(
    val path: String,
    val content: String
)

private class StudioPrefs(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("minx_ai_studio_prefs", Context.MODE_PRIVATE)

    var geminiApiKey: String
        get() = prefs.getString("gemini_api_key", "") ?: ""
        set(value) = prefs.edit().putString("gemini_api_key", value.trim()).apply()

    var githubPat: String
        get() = prefs.getString("github_pat", "") ?: ""
        set(value) = prefs.edit().putString("github_pat", value.trim()).apply()

    var themeAccent: ThemeAccent
        get() = ThemeAccent.fromId(prefs.getString("theme_id", ThemeAccent.CYAN.id))
        set(value) = prefs.edit().putString("theme_id", value.id).apply()

    var selectedRepo: String
        get() = prefs.getString("selected_repo", "ryzensmp99/Minx-AI-Studio") ?: "ryzensmp99/Minx-AI-Studio"
        set(value) = prefs.edit().putString("selected_repo", value.trim()).apply()

    var selectedTarget: String
        get() = prefs.getString("selected_target", "Android App") ?: "Android App"
        set(value) = prefs.edit().putString("selected_target", value).apply()

    var lastPrompt: String
        get() = prefs.getString("last_prompt", "") ?: ""
        set(value) = prefs.edit().putString("last_prompt", value).apply()

    var activeModel: String
        get() = prefs.getString("active_model", "gemini-4-hydrogen") ?: "gemini-4-hydrogen"
        set(value) = prefs.edit().putString("active_model", value).apply()
}

private val TARGET_OPTIONS = listOf(
    "Android App",
    "Minecraft Mod",
    "Minecraft Plugin",
    "Script (install.sh)",
    "Launcher (Mojo/Custom)"
)

private val MODEL_CHAIN = listOf(
    "gemini-4-hydrogen",
    "gemini-4-helium",
    "gemini-2.5-flash"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MinxStudioRoot() {
    val context = LocalContext.current
    val studioPrefs = remember { StudioPrefs(context) }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var currentTab by remember { mutableStateOf(StudioTab.BUILD) }
    var themeAccent by remember { mutableStateOf(studioPrefs.themeAccent) }

    var geminiApiKey by remember { mutableStateOf(studioPrefs.geminiApiKey) }
    var githubPat by remember { mutableStateOf(studioPrefs.githubPat) }

    var projectRepo by remember { mutableStateOf(studioPrefs.selectedRepo) }
    var selectedTarget by remember { mutableStateOf(studioPrefs.selectedTarget) }
    var promptText by remember { mutableStateOf(studioPrefs.lastPrompt) }

    var activeModel by remember { mutableStateOf(studioPrefs.activeModel) }
    var retryCount by remember { mutableIntStateOf(0) }
    var isBuilding by remember { mutableStateOf(false) }
    var isFetchingRepos by remember { mutableStateOf(false) }
    var isFetchingLogs by remember { mutableStateOf(false) }
    var isDownloadingApk by remember { mutableStateOf(false) }

    val repos = remember { mutableStateListOf<GitHubRepo>() }
    var reposError by remember { mutableStateOf<String?>(null) }

    var latestRun by remember { mutableStateOf<WorkflowRunInfo?>(null) }
    val logLines = remember { mutableStateListOf<String>() }

    fun appendLog(message: String) {
        val stamp = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        logLines.add("[$stamp] $message")
        if (logLines.size > 400) {
            logLines.removeAt(0)
        }
    }

    suspend fun refreshRepos() {
        if (githubPat.isBlank()) {
            reposError = "Save your GitHub Personal Access Token in Settings to load repositories."
            return
        }
        isFetchingRepos = true
        reposError = null
        val result = withContext(Dispatchers.IO) {
            fetchGitHubRepos(githubPat)
        }
        isFetchingRepos = false
        result.fold(
            onSuccess = { fetched ->
                repos.clear()
                repos.addAll(fetched)
            },
            onFailure = { err ->
                reposError = err.message ?: "Failed to fetch repositories."
            }
        )
    }

    suspend fun refreshLiveLogs(repoFullName: String) {
        val cleanedRepo = repoFullName.trim()
        if (!cleanedRepo.contains("/")) {
            appendLog("Specify repository as owner/repo (for example: ryzensmp99/Minx-AI-Studio).")
            return
        }
        isFetchingLogs = true
        val result = withContext(Dispatchers.IO) {
            fetchLatestActionsRunAndLogs(cleanedRepo, githubPat)
        }
        isFetchingLogs = false
        result.fold(
            onSuccess = { (runInfo, lines) ->
                latestRun = runInfo
                logLines.clear()
                if (lines.isEmpty()) {
                    appendLog("No workflow log lines available yet for $cleanedRepo.")
                } else {
                    logLines.addAll(lines)
                }
            },
            onFailure = { err ->
                appendLog("Error loading GitHub Actions logs: ${err.message}")
            }
        )
    }

    fun startRealBuild() {
        val targetRepoInput = projectRepo.trim()
        val prompt = promptText.trim()
        if (targetRepoInput.isBlank()) {
            scope.launch { snackbarHostState.showSnackbar("Enter a project name or GitHub repo.") }
            return
        }
        if (githubPat.isBlank()) {
            scope.launch { snackbarHostState.showSnackbar("Enter and save your GitHub PAT in Settings first.") }
            currentTab = StudioTab.SETTINGS
            return
        }
        if (prompt.isNotBlank() && geminiApiKey.isBlank()) {
            scope.launch { snackbarHostState.showSnackbar("Enter and save your Gemini API Key in Settings first.") }
            currentTab = StudioTab.SETTINGS
            return
        }

        studioPrefs.selectedRepo = targetRepoInput
        studioPrefs.selectedTarget = selectedTarget
        studioPrefs.lastPrompt = prompt

        currentTab = StudioTab.LIVE
        isBuilding = true
        retryCount = 0
        logLines.clear()
        appendLog("Starting build pipeline for '$targetRepoInput' [$selectedTarget]")

        scope.launch {
            try {
                val resolvedRepoResult = withContext(Dispatchers.IO) {
                    resolveOrCreateRepo(targetRepoInput, githubPat)
                }
                val resolvedRepo = resolvedRepoResult.getOrElse { err ->
                    appendLog("Repository resolution failed: ${err.message}")
                    isBuilding = false
                    return@launch
                }
                projectRepo = resolvedRepo
                studioPrefs.selectedRepo = resolvedRepo
                appendLog("Target repository: $resolvedRepo")

                if (prompt.isNotBlank()) {
                    var generatedFiles: List<GeneratedFile>? = null
                    var lastModelError: String? = null
                    val startIdx = MODEL_CHAIN.indexOf(activeModel).coerceAtLeast(0)
                    val orderedModels = MODEL_CHAIN.drop(startIdx) + MODEL_CHAIN.take(startIdx)

                    for ((attemptIdx, modelName) in orderedModels.withIndex()) {
                        activeModel = modelName
                        studioPrefs.activeModel = modelName
                        retryCount = attemptIdx
                        appendLog("Calling model '$modelName' (attempt ${attemptIdx + 1}/${orderedModels.size})...")
                        val genResult = withContext(Dispatchers.IO) {
                            generateFilesWithGemini(
                                apiKey = geminiApiKey,
                                model = modelName,
                                repo = resolvedRepo,
                                target = selectedTarget,
                                prompt = prompt
                            )
                        }
                        if (genResult.isSuccess) {
                            generatedFiles = genResult.getOrNull()
                            appendLog("Model '$modelName' generated ${generatedFiles?.size ?: 0} file(s).")
                            break
                        } else {
                            lastModelError = genResult.exceptionOrNull()?.message ?: "Unknown Gemini API error"
                            appendLog("Model '$modelName' failed: $lastModelError")
                        }
                    }

                    if (generatedFiles.isNullOrEmpty()) {
                        appendLog("Build aborted: ${lastModelError ?: "No files generated."}")
                        isBuilding = false
                        return@launch
                    }

                    for (file in generatedFiles) {
                        appendLog("Pushing ${file.path} to $resolvedRepo...")
                        val pushRes = withContext(Dispatchers.IO) {
                            upsertGitHubFile(resolvedRepo, githubPat, file.path, file.content, "Update ${file.path} via Minx AI Studio")
                        }
                        if (pushRes.isFailure) {
                            appendLog("Failed pushing ${file.path}: ${pushRes.exceptionOrNull()?.message}")
                            isBuilding = false
                            return@launch
                        }
                    }
                    appendLog("All files committed and pushed to $resolvedRepo.")
                } else {
                    appendLog("No prompt entered; dispatching existing GitHub Actions workflow on $resolvedRepo...")
                    val dispatchRes = withContext(Dispatchers.IO) {
                        triggerWorkflowDispatch(resolvedRepo, githubPat)
                    }
                    if (dispatchRes.isFailure) {
                        appendLog("Workflow dispatch notice: ${dispatchRes.exceptionOrNull()?.message}")
                    } else {
                        appendLog("GitHub Actions workflow dispatched.")
                    }
                }

                appendLog("Waiting for GitHub Actions run status...")
                repeat(18) { poll ->
                    delay(5000)
                    val runRes = withContext(Dispatchers.IO) {
                        fetchLatestActionsRunAndLogs(resolvedRepo, githubPat)
                    }
                    if (runRes.isSuccess) {
                        val (runInfo, lines) = runRes.getOrThrow()
                        latestRun = runInfo
                        if (lines.isNotEmpty()) {
                            logLines.clear()
                            logLines.addAll(lines)
                        }
                        if (runInfo != null && runInfo.status.equals("completed", ignoreCase = true)) {
                            appendLog("Workflow finished with conclusion: ${runInfo.conclusion}")
                            isBuilding = false
                            return@launch
                        }
                    } else if (poll == 0) {
                        appendLog("Polling Actions: ${runRes.exceptionOrNull()?.message}")
                    }
                }
                appendLog("Stopped auto-polling; tap Refresh Logs to check continued progress.")
            } finally {
                isBuilding = false
            }
        }
    }

    fun downloadLatestApk() {
        val cleanedRepo = projectRepo.trim()
        if (!cleanedRepo.contains("/")) {
            scope.launch { snackbarHostState.showSnackbar("Select a valid owner/repo first.") }
            return
        }
        isDownloadingApk = true
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                downloadApkArtifact(context, cleanedRepo, githubPat, latestRun?.id)
            }
            isDownloadingApk = false
            result.fold(
                onSuccess = { message ->
                    appendLog(message)
                    snackbarHostState.showSnackbar(message)
                },
                onFailure = { err ->
                    val fallbackUrl = latestRun?.htmlUrl ?: "https://github.com/$cleanedRepo/actions"
                    appendLog("APK download failed: ${err.message}. Opening $fallbackUrl")
                    snackbarHostState.showSnackbar(err.message ?: "Failed to download APK.")
                    runCatching {
                        context.startActivity(
                            Intent(Intent.ACTION_VIEW, Uri.parse(fallbackUrl))
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        )
                    }
                }
            )
        }
    }

    val colorScheme = darkColorScheme(
        primary = themeAccent.primary,
        onPrimary = Color(0xFF041018),
        secondary = themeAccent.secondary,
        onSecondary = Color(0xFF041018),
        background = Color(0xFF070B14),
        onBackground = Color(0xFFE6EDF7),
        surface = Color(0xFF0E1525),
        onSurface = Color(0xFFE6EDF7),
        surfaceVariant = Color(0xFF17223B),
        onSurfaceVariant = Color(0xFFA7B7D3),
        outline = Color(0xFF2B3A5C)
    )

    MaterialTheme(colorScheme = colorScheme) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = "Minx AI Studio",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                            Text(
                                text = projectRepo.ifBlank { "No project selected" },
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface
                    )
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    StudioTab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = currentTab == tab,
                            onClick = {
                                currentTab = tab
                                if (tab == StudioTab.PROJECTS && repos.isEmpty() && githubPat.isNotBlank() && !isFetchingRepos) {
                                    scope.launch { refreshRepos() }
                                } else if (tab == StudioTab.LIVE && logLines.isEmpty() && projectRepo.contains("/") && !isFetchingLogs) {
                                    scope.launch { refreshLiveLogs(projectRepo) }
                                }
                            },
                            icon = {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (currentTab == tab) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                                        )
                                )
                            },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (currentTab) {
                    StudioTab.BUILD -> BuildTabContent(
                        projectRepo = projectRepo,
                        onProjectRepoChange = {
                            projectRepo = it
                            studioPrefs.selectedRepo = it
                        },
                        repos = repos,
                        promptText = promptText,
                        onPromptChange = {
                            promptText = it
                            studioPrefs.lastPrompt = it
                        },
                        selectedTarget = selectedTarget,
                        onTargetSelect = {
                            selectedTarget = it
                            studioPrefs.selectedTarget = it
                        },
                        isBuilding = isBuilding,
                        onStartBuild = { startRealBuild() }
                    )

                    StudioTab.PROJECTS -> ProjectsTabContent(
                        repos = repos,
                        isLoading = isFetchingRepos,
                        errorMessage = reposError,
                        selectedRepo = projectRepo,
                        onRefresh = { scope.launch { refreshRepos() } },
                        onUpdateRepo = { repo ->
                            projectRepo = repo.fullName
                            studioPrefs.selectedRepo = repo.fullName
                            currentTab = StudioTab.BUILD
                        },
                        onViewLogs = { repo ->
                            projectRepo = repo.fullName
                            studioPrefs.selectedRepo = repo.fullName
                            currentTab = StudioTab.LIVE
                            scope.launch { refreshLiveLogs(repo.fullName) }
                        }
                    )

                    StudioTab.LIVE -> LiveTabContent(
                        repo = projectRepo,
                        activeModel = activeModel,
                        onToggleModel = {
                            if (!isBuilding) {
                                activeModel = if (activeModel == "gemini-4-hydrogen") "gemini-4-helium" else "gemini-4-hydrogen"
                                studioPrefs.activeModel = activeModel
                            }
                        },
                        retryCount = retryCount,
                        latestRun = latestRun,
                        logLines = logLines,
                        isFetchingLogs = isFetchingLogs,
                        isDownloadingApk = isDownloadingApk,
                        onRefreshLogs = { scope.launch { refreshLiveLogs(projectRepo) } },
                        onDownloadApk = { downloadLatestApk() }
                    )

                    StudioTab.SETTINGS -> SettingsTabContent(
                        geminiApiKey = geminiApiKey,
                        githubPat = githubPat,
                        selectedTheme = themeAccent,
                        onSaveKeys = { newGemini, newPat ->
                            geminiApiKey = newGemini.trim()
                            githubPat = newPat.trim()
                            studioPrefs.geminiApiKey = geminiApiKey
                            studioPrefs.githubPat = githubPat
                            scope.launch {
                                snackbarHostState.showSnackbar("API key and GitHub PAT saved.")
                            }
                        },
                        onSelectTheme = { accent ->
                            themeAccent = accent
                            studioPrefs.themeAccent = accent
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BuildTabContent(
    projectRepo: String,
    onProjectRepoChange: (String) -> Unit,
    repos: List<GitHubRepo>,
    promptText: String,
    onPromptChange: (String) -> Unit,
    selectedTarget: String,
    onTargetSelect: (String) -> Unit,
    isBuilding: Boolean,
    onStartBuild: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Project Name / Repository",
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OutlinedTextField(
            value = projectRepo,
            onValueChange = onProjectRepoChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("owner/repo or new project name") },
            placeholder = { Text("ryzensmp99/Minx-AI-Studio") }
        )

        if (repos.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                repos.take(12).forEach { repo ->
                    FilterChip(
                        selected = projectRepo.equals(repo.fullName, ignoreCase = true),
                        onClick = { onProjectRepoChange(repo.fullName) },
                        label = { Text(repo.name) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                            selectedLabelColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }
        }

        Text(
            text = "Target Platform",
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TARGET_OPTIONS.forEach { target ->
                FilterChip(
                    selected = selectedTarget == target,
                    onClick = { onTargetSelect(target) },
                    label = { Text(target) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                        selectedLabelColor = MaterialTheme.colorScheme.primary
                    )
                )
            }
        }

        Text(
            text = "Build Prompt",
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OutlinedTextField(
            value = promptText,
            onValueChange = onPromptChange,
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp),
            label = { Text("Prompt") },
            placeholder = { Text("Describe the feature, fix, mod, plugin, script, or launcher to build...") }
        )

        Button(
            onClick = onStartBuild,
            enabled = !isBuilding,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            if (isBuilding) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text("Building...", fontWeight = FontWeight.Bold)
            } else {
                Text("Start Build", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

@Composable
private fun ProjectsTabContent(
    repos: List<GitHubRepo>,
    isLoading: Boolean,
    errorMessage: String?,
    selectedRepo: String,
    onRefresh: () -> Unit,
    onUpdateRepo: (GitHubRepo) -> Unit,
    onViewLogs: (GitHubRepo) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "GitHub Repositories (${repos.size})",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            OutlinedButton(onClick = onRefresh, enabled = !isLoading) {
                Text(if (isLoading) "Loading..." else "Refresh")
            }
        }

        if (!errorMessage.isNullOrBlank()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = errorMessage,
                    modifier = Modifier.padding(14.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp
                )
            }
        }

        if (isLoading && repos.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (repos.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "No repositories loaded. Tap Refresh after saving your GitHub PAT in Settings.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 14.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(repos, key = { it.fullName }) { repo ->
                    val isSelected = selectedRepo.equals(repo.fullName, ignoreCase = true)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                shape = RoundedCornerShape(12.dp)
                            ),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = repo.fullName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (repo.isPrivate) "Private" else "Public",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            if (repo.description.isNotBlank()) {
                                Text(
                                    text = repo.description,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Text(
                                text = "${repo.language.ifBlank { "Unknown" }} • branch: ${repo.defaultBranch} • updated ${repo.updatedAt.take(10)}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { onUpdateRepo(repo) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Update")
                                }
                                OutlinedButton(
                                    onClick = { onViewLogs(repo) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Live Logs")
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
private fun LiveTabContent(
    repo: String,
    activeModel: String,
    onToggleModel: () -> Unit,
    retryCount: Int,
    latestRun: WorkflowRunInfo?,
    logLines: List<String>,
    isFetchingLogs: Boolean,
    isDownloadingApk: Boolean,
    onRefreshLogs: () -> Unit,
    onDownloadApk: () -> Unit
) {
    val scrollState = rememberScrollState()
    LaunchedEffect(logLines.size) {
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.clickable { onToggleModel() },
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
            ) {
                Text(
                    text = activeModel,
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    text = "Retries: $retryCount",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            if (latestRun != null) {
                val statusColor = when (latestRun.conclusion.lowercase(Locale.US)) {
                    "success" -> Color(0xFF10B981)
                    "failure", "cancelled" -> Color(0xFFF43F5E)
                    else -> MaterialTheme.colorScheme.primary
                }
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = statusColor.copy(alpha = 0.18f)
                ) {
                    Text(
                        text = latestRun.conclusion.ifBlank { latestRun.status },
                        color = statusColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onRefreshLogs,
                enabled = !isFetchingLogs,
                modifier = Modifier.weight(1f)
            ) {
                Text(if (isFetchingLogs) "Refreshing..." else "Refresh Logs")
            }
            Button(
                onClick = onDownloadApk,
                enabled = !isDownloadingApk,
                modifier = Modifier.weight(1f)
            ) {
                Text(if (isDownloadingApk) "Downloading..." else "Download APK")
            }
        }

        Text(
            text = if (latestRun != null) "Run #${latestRun.id}: ${latestRun.name}" else "GitHub Actions Logs ($repo)",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF04070E))
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                .padding(12.dp)
        ) {
            if (logLines.isEmpty()) {
                Text(
                    text = "No logs loaded yet. Tap Refresh Logs or run a build from the Build tab.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp
                )
            } else {
                SelectionContainer {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState)
                    ) {
                        Text(
                            text = logLines.joinToString("\n"),
                            color = Color(0xFFD6E2F5),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SettingsTabContent(
    geminiApiKey: String,
    githubPat: String,
    selectedTheme: ThemeAccent,
    onSaveKeys: (String, String) -> Unit,
    onSelectTheme: (ThemeAccent) -> Unit
) {
    var geminiInput by remember(geminiApiKey) { mutableStateOf(geminiApiKey) }
    var patInput by remember(githubPat) { mutableStateOf(githubPat) }
    var showGemini by remember { mutableStateOf(false) }
    var showPat by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "API Credentials",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )

        OutlinedTextField(
            value = geminiInput,
            onValueChange = { geminiInput = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("Gemini API Key") },
            placeholder = { Text("AIza...") },
            visualTransformation = if (showGemini) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                TextButton(onClick = { showGemini = !showGemini }) {
                    Text(if (showGemini) "Hide" else "Show")
                }
            }
        )

        OutlinedTextField(
            value = patInput,
            onValueChange = { patInput = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("GitHub Personal Access Token (PAT)") },
            placeholder = { Text("ghp_... or github_pat_...") },
            visualTransformation = if (showPat) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                TextButton(onClick = { showPat = !showPat }) {
                    Text(if (showPat) "Hide" else "Show")
                }
            }
        )

        Button(
            onClick = { onSaveKeys(geminiInput, patInput) },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Save Credentials", fontWeight = FontWeight.Bold)
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(MaterialTheme.colorScheme.outline)
        )

        Text(
            text = "Theme Color",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ThemeAccent.entries.forEach { accent ->
                val isSelected = selectedTheme == accent
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) accent.primary else MaterialTheme.colorScheme.outline,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { onSelectTheme(accent) }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(accent.primary)
                    )
                    Text(
                        text = accent.label,
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }
}

private fun httpRequest(
    urlString: String,
    method: String = "GET",
    headers: Map<String, String> = emptyMap(),
    body: String? = null,
    followRedirects: Boolean = true
): Pair<Int, String> {
    val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
        requestMethod = method
        connectTimeout = 20000
        readTimeout = 30000
        instanceFollowRedirects = followRedirects
        headers.forEach { (k, v) -> setRequestProperty(k, v) }
        if (body != null) {
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
        }
    }
    val code = conn.responseCode
    val stream = if (code in 200..299) conn.inputStream else (conn.errorStream ?: conn.inputStream)
    val text = stream?.use { s ->
        BufferedReader(InputStreamReader(s, Charsets.UTF_8)).readText()
    } ?: ""
    conn.disconnect()
    return code to text
}

private fun githubHeaders(pat: String): Map<String, String> {
    val map = mutableMapOf(
        "Accept" to "application/vnd.github+json",
        "User-Agent" to "MinxAIStudio-Android"
    )
    if (pat.isNotBlank()) {
        map["Authorization"] = "Bearer $pat"
    }
    return map
}

private fun fetchGitHubRepos(pat: String): Result<List<GitHubRepo>> = runCatching {
    val (code, body) = httpRequest(
        urlString = "https://api.github.com/user/repos?sort=updated&per_page=50",
        headers = githubHeaders(pat)
    )
    if (code !in 200..299) {
        error("GitHub API error ($code): $body")
    }
    val arr = JSONArray(body)
    buildList {
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            add(
                GitHubRepo(
                    fullName = obj.optString("full_name"),
                    name = obj.optString("name"),
                    description = obj.optString("description", "").let { if (it == "null") "" else it },
                    language = obj.optString("language", "").let { if (it == "null") "" else it },
                    defaultBranch = obj.optString("default_branch", "main"),
                    isPrivate = obj.optBoolean("private", false),
                    updatedAt = obj.optString("updated_at", "")
                )
            )
        }
    }
}

private fun resolveOrCreateRepo(input: String, pat: String): Result<String> = runCatching {
    val cleaned = input.trim()
    if (cleaned.contains("/")) {
        return@runCatching cleaned
    }
    val (userCode, userBody) = httpRequest(
        urlString = "https://api.github.com/user",
        headers = githubHeaders(pat)
    )
    if (userCode !in 200..299) {
        error("Unable to resolve GitHub user ($userCode): $userBody")
    }
    val owner = JSONObject(userBody).getString("login")
    val fullName = "$owner/$cleaned"
    val (checkCode, _) = httpRequest(
        urlString = "https://api.github.com/repos/$fullName",
        headers = githubHeaders(pat)
    )
    if (checkCode == 404) {
        val createPayload = JSONObject().apply {
            put("name", cleaned)
            put("auto_init", true)
        }.toString()
        val (createCode, createBody) = httpRequest(
            urlString = "https://api.github.com/user/repos",
            method = "POST",
            headers = githubHeaders(pat),
            body = createPayload
        )
        if (createCode !in 200..299) {
            error("Failed creating repo '$fullName' ($createCode): $createBody")
        }
    }
    fullName
}

private fun generateFilesWithGemini(
    apiKey: String,
    model: String,
    repo: String,
    target: String,
    prompt: String
): Result<List<GeneratedFile>> = runCatching {
    val systemPrompt = """
        You are a senior software engineer building for repository '$repo' targeting '$target'.
        Return ONLY a valid JSON object with no markdown fences and no extra text:
        {"files":[{"path":"relative/path/to/file","content":"complete file content"}]}
    """.trimIndent()

    val payload = JSONObject().apply {
        put(
            "contents",
            JSONArray().put(
                JSONObject().put(
                    "parts",
                    JSONArray().put(
                        JSONObject().put("text", "$systemPrompt\n\nUser request:\n$prompt")
                    )
                )
            )
        )
    }.toString()

    val encodedModel = URLEncoder.encode(model, "UTF-8")
    val encodedKey = URLEncoder.encode(apiKey, "UTF-8")
    val url = "https://generativelanguage.googleapis.com/v1beta/models/$encodedModel:generateContent?key=$encodedKey"
    val (code, body) = httpRequest(urlString = url, method = "POST", body = payload)
    if (code !in 200..299) {
        val msg = runCatching {
            JSONObject(body).getJSONObject("error").getString("message")
        }.getOrDefault(body)
        error("HTTP $code: $msg")
    }

    val root = JSONObject(body)
    val candidates = root.optJSONArray("candidates") ?: error("No candidates in Gemini response.")
    if (candidates.length() == 0) error("Empty candidates in Gemini response.")
    val parts = candidates.getJSONObject(0).getJSONObject("content").getJSONArray("parts")
    val rawText = buildString {
        for (i in 0 until parts.length()) {
            append(parts.getJSONObject(i).optString("text", ""))
        }
    }.trim()

    val jsonStart = rawText.indexOf('{')
    val jsonEnd = rawText.lastIndexOf('}')
    if (jsonStart < 0 || jsonEnd <= jsonStart) {
        error("Model output did not contain valid JSON.")
    }
    val parsed = JSONObject(rawText.substring(jsonStart, jsonEnd + 1))
    val filesArr = parsed.getJSONArray("files")
    buildList {
        for (i in 0 until filesArr.length()) {
            val f = filesArr.getJSONObject(i)
            add(GeneratedFile(path = f.getString("path"), content = f.getString("content")))
        }
    }
}

private fun upsertGitHubFile(
    repoFullName: String,
    pat: String,
    path: String,
    content: String,
    message: String
): Result<Unit> = runCatching {
    val cleanPath = path.trimStart('/')
    val url = "https://api.github.com/repos/$repoFullName/contents/$cleanPath"
    val (getCode, getBody) = httpRequest(urlString = url, headers = githubHeaders(pat))
    val existingSha = if (getCode in 200..299) {
        runCatching { JSONObject(getBody).optString("sha", "") }.getOrDefault("")
    } else ""

    val encodedContent = Base64.encodeToString(content.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
    val bodyJson = JSONObject().apply {
        put("message", message)
        put("content", encodedContent)
        if (existingSha.isNotBlank()) put("sha", existingSha)
    }.toString()

    val (putCode, putBody) = httpRequest(
        urlString = url,
        method = "PUT",
        headers = githubHeaders(pat),
        body = bodyJson
    )
    if (putCode !in 200..299) {
        error("GitHub PUT $cleanPath failed ($putCode): $putBody")
    }
}

private fun triggerWorkflowDispatch(repoFullName: String, pat: String): Result<Unit> = runCatching {
    val (wfCode, wfBody) = httpRequest(
        urlString = "https://api.github.com/repos/$repoFullName/actions/workflows",
        headers = githubHeaders(pat)
    )
    if (wfCode !in 200..299) error("Unable to list workflows ($wfCode): $wfBody")
    val workflows = JSONObject(wfBody).optJSONArray("workflows") ?: error("No workflows found.")
    if (workflows.length() == 0) error("No GitHub Actions workflows found in $repoFullName.")
    val workflowId = workflows.getJSONObject(0).getLong("id")

    val (repoCode, repoBody) = httpRequest(
        urlString = "https://api.github.com/repos/$repoFullName",
        headers = githubHeaders(pat)
    )
    val defaultBranch = if (repoCode in 200..299) {
        JSONObject(repoBody).optString("default_branch", "main")
    } else "main"

    val (dispCode, dispBody) = httpRequest(
        urlString = "https://api.github.com/repos/$repoFullName/actions/workflows/$workflowId/dispatches",
        method = "POST",
        headers = githubHeaders(pat),
        body = JSONObject().put("ref", defaultBranch).toString()
    )
    if (dispCode !in 200..299) {
        error("Dispatch failed ($dispCode): $dispBody")
    }
}

private fun fetchLatestActionsRunAndLogs(
    repoFullName: String,
    pat: String
): Result<Pair<WorkflowRunInfo?, List<String>>> = runCatching {
    val (runsCode, runsBody) = httpRequest(
        urlString = "https://api.github.com/repos/$repoFullName/actions/runs?per_page=5",
        headers = githubHeaders(pat)
    )
    if (runsCode !in 200..299) {
        error("HTTP $runsCode: $runsBody")
    }
    val runs = JSONObject(runsBody).optJSONArray("workflow_runs") ?: JSONArray()
    if (runs.length() == 0) {
        return@runCatching null to listOf("No GitHub Actions runs found for $repoFullName.")
    }
    val runObj = runs.getJSONObject(0)
    val runInfo = WorkflowRunInfo(
        id = runObj.getLong("id"),
        name = runObj.optString("name", "Workflow"),
        status = runObj.optString("status", "unknown"),
        conclusion = runObj.optString("conclusion", "").let { if (it == "null") "" else it },
        htmlUrl = runObj.optString("html_url", ""),
        createdAt = runObj.optString("created_at", "")
    )

    val lines = mutableListOf<String>()
    lines.add("=== Run #${runInfo.id} | ${runInfo.name} | ${runInfo.status} ${runInfo.conclusion} ===")

    val (jobsCode, jobsBody) = httpRequest(
        urlString = "https://api.github.com/repos/$repoFullName/actions/runs/${runInfo.id}/jobs",
        headers = githubHeaders(pat)
    )
    if (jobsCode in 200..299) {
        val jobs = JSONObject(jobsBody).optJSONArray("jobs") ?: JSONArray()
        for (j in 0 until jobs.length()) {
            val jobObj = jobs.getJSONObject(j)
            val jobId = jobObj.getLong("id")
            val jobName = jobObj.optString("name", "Job")
            val jobStatus = jobObj.optString("status", "")
            val jobConclusion = jobObj.optString("conclusion", "").let { if (it == "null") "" else it }
            lines.add("")
            lines.add("--- Job: $jobName [$jobStatus${if (jobConclusion.isNotBlank()) " / $jobConclusion" else ""}] ---")

            val steps = jobObj.optJSONArray("steps") ?: JSONArray()
            for (s in 0 until steps.length()) {
                val step = steps.getJSONObject(s)
                val sName = step.optString("name", "Step")
                val sConc = step.optString("conclusion", "").let { if (it == "null") step.optString("status", "") else it }
                lines.add("  [$sConc] $sName")
            }

            if (pat.isNotBlank() && jobStatus.equals("completed", ignoreCase = true)) {
                val logFetch = runCatching {
                    downloadTextFollowingRedirect(
                        "https://api.github.com/repos/$repoFullName/actions/jobs/$jobId/logs",
                        githubHeaders(pat)
                    )
                }.getOrNull()
                if (!logFetch.isNullOrBlank()) {
                    lines.add("  --- Job Log Tail ---")
                    logFetch.lineSequence().toList().takeLast(60).forEach { l ->
                        lines.add("  $l")
                    }
                }
            }
        }
    }
    runInfo to lines
}

private fun downloadTextFollowingRedirect(urlString: String, headers: Map<String, String>): String? {
    val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
        requestMethod = "GET"
        connectTimeout = 15000
        readTimeout = 20000
        instanceFollowRedirects = false
        headers.forEach { (k, v) -> setRequestProperty(k, v) }
    }
    val code = conn.responseCode
    val result = if (code in 300..399) {
        val location = conn.getHeaderField("Location")
        conn.disconnect()
        if (location.isNullOrBlank()) null
        else httpRequest(urlString = location, method = "GET", followRedirects = true).second
    } else if (code in 200..299) {
        val text = conn.inputStream.use { BufferedReader(InputStreamReader(it, Charsets.UTF_8)).readText() }
        conn.disconnect()
        text
    } else {
        conn.disconnect()
        null
    }
    return result
}

private fun downloadApkArtifact(
    context: Context,
    repoFullName: String,
    pat: String,
    preferredRunId: Long?
): Result<String> = runCatching {
    if (pat.isBlank()) {
        error("GitHub PAT required to download Actions APK artifact.")
    }
    val runId = preferredRunId ?: run {
        val (runsCode, runsBody) = httpRequest(
            urlString = "https://api.github.com/repos/$repoFullName/actions/runs?status=success&per_page=1",
            headers = githubHeaders(pat)
        )
        if (runsCode !in 200..299) error("Failed fetching runs ($runsCode).")
        val runs = JSONObject(runsBody).optJSONArray("workflow_runs") ?: JSONArray()
        if (runs.length() == 0) error("No successful workflow runs found.")
        runs.getJSONObject(0).getLong("id")
    }

    val (artCode, artBody) = httpRequest(
        urlString = "https://api.github.com/repos/$repoFullName/actions/runs/$runId/artifacts",
        headers = githubHeaders(pat)
    )
    if (artCode !in 200..299) error("Failed fetching artifacts ($artCode): $artBody")
    val artifacts = JSONObject(artBody).optJSONArray("artifacts") ?: JSONArray()
    if (artifacts.length() == 0) error("No artifacts found for run #$runId.")

    var chosen = artifacts.getJSONObject(0)
    for (i in 0 until artifacts.length()) {
        val obj = artifacts.getJSONObject(i)
        if (obj.optString("name", "").contains("apk", ignoreCase = true)) {
            chosen = obj
            break
        }
    }
    val archiveUrl = chosen.getString("archive_download_url")
    val artifactName = chosen.optString("name", "Minx-AI-Studio.apk")

    val firstConn = (URL(archiveUrl).openConnection() as HttpURLConnection).apply {
        requestMethod = "GET"
        connectTimeout = 20000
        readTimeout = 60000
        instanceFollowRedirects = false
        githubHeaders(pat).forEach { (k, v) -> setRequestProperty(k, v) }
    }
    val firstCode = firstConn.responseCode
    val downloadConn = if (firstCode in 300..399) {
        val redirectUrl = firstConn.getHeaderField("Location")
        firstConn.disconnect()
        if (redirectUrl.isNullOrBlank()) error("Missing redirect Location for artifact.")
        (URL(redirectUrl).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 20000
            readTimeout = 60000
            instanceFollowRedirects = true
        }
    } else if (firstCode in 200..299) {
        firstConn
    } else {
        firstConn.disconnect()
        error("Artifact download failed with HTTP $firstCode")
    }

    var savedFileName = ""
    downloadConn.inputStream.use { rawStream ->
        ZipInputStream(rawStream).use { zip ->
            var entry = zip.nextEntry
            while (entry != null) {
                if (!entry.isDirectory && entry.name.endsWith(".apk", ignoreCase = true)) {
                    val fileName = File(entry.name).name.ifBlank { "Minx-AI-Studio.apk" }
                    savedFileName = saveBytesToDownloads(context, fileName, "application/vnd.android.package-archive", zip.readBytes())
                    break
                }
                entry = zip.nextEntry
            }
        }
    }
    downloadConn.disconnect()

    if (savedFileName.isBlank()) {
        error("Downloaded '$artifactName' but no .apk entry was found inside.")
    }
    "Saved APK to Downloads: $savedFileName"
}

private fun saveBytesToDownloads(
    context: Context,
    fileName: String,
    mimeType: String,
    bytes: ByteArray
): String {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, fileName)
            put(MediaStore.Downloads.MIME_TYPE, mimeType)
            put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
        }
        val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            ?: error("Unable to create Downloads entry.")
        context.contentResolver.openOutputStream(uri)?.use { out ->
            out.write(bytes)
        } ?: error("Unable to open output stream for $fileName.")
        return fileName
    } else {
        val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.filesDir
        val outFile = File(dir, fileName)
        FileOutputStream(outFile).use { it.write(bytes) }
        return outFile.absolutePath
    }
}
