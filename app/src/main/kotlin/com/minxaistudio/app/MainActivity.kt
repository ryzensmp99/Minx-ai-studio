package com.minxaistudio.app

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.SharedPreferences
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import android.view.ViewGroup
import android.widget.Button as AndroidButton
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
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
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.atomic.AtomicLong
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

private object StudioColors {
    val Background = Color(0xFF070B14)
    val Surface = Color(0xFF0F1629)
    val SurfaceElevated = Color(0xFF161F38)
    val Terminal = Color(0xFF050810)
    val Border = Color(0xFF243252)
    val Primary = Color(0xFF22D3EE)
    val OnPrimary = Color(0xFF041016)
    val Secondary = Color(0xFFA855F7)
    val Success = Color(0xFF34D399)
    val Warning = Color(0xFFFBBF24)
    val Error = Color(0xFFFB7185)
    val TextPrimary = Color(0xFFF1F5F9)
    val TextSecondary = Color(0xFF94A3B8)
}

private val StudioDarkColorScheme = darkColorScheme(
    primary = StudioColors.Primary,
    onPrimary = StudioColors.OnPrimary,
    secondary = StudioColors.Secondary,
    onSecondary = Color.White,
    background = StudioColors.Background,
    onBackground = StudioColors.TextPrimary,
    surface = StudioColors.Surface,
    onSurface = StudioColors.TextPrimary,
    surfaceVariant = StudioColors.SurfaceElevated,
    onSurfaceVariant = StudioColors.TextSecondary,
    secondaryContainer = Color(0xFF16324A),
    onSecondaryContainer = StudioColors.Primary,
    outline = StudioColors.Border,
    error = StudioColors.Error,
    onError = Color.White
)

private enum class StudioTab(val label: String, val badge: String) {
    BUILD("Build", "+"),
    PROJECTS("Projects", "="),
    LIVE("Live", ">"),
    SETTINGS("Settings", "*")
}

private enum class LogLevel(val tag: String, val color: Color) {
    INFO("INFO", Color(0xFF94A3B8)),
    OK("OK", Color(0xFF34D399)),
    WARN("WARN", Color(0xFFFBBF24)),
    ERROR("ERR", Color(0xFFFB7185)),
    NET("NET", Color(0xFF22D3EE))
}

private data class GeminiModelOption(val id: String, val label: String, val note: String)

private val GEMINI_MODELS = listOf(
    GeminiModelOption("gemini-2.5-flash", "Gemini 2.5 Flash", "Fast default"),
    GeminiModelOption("gemini-2.5-pro", "Gemini 2.5 Pro", "Deep reasoning"),
    GeminiModelOption("gemini-2.0-flash", "Gemini 2.0 Flash", "Stable fallback")
)

private val PLATFORM_OPTIONS = listOf("Android", "Web", "Multiplatform", "Script")

private val QUICK_PROMPTS = listOf(
    "Modern habit tracker app with dark theme and streak stats",
    "Responsive portfolio landing page with project cards",
    "REST API task manager architecture in Kotlin"
)

private data class LogEntry(
    val id: Long,
    val timestamp: String,
    val level: LogLevel,
    val message: String
)

private data class SavedProject(
    val id: String,
    val name: String,
    val prompt: String,
    val platform: String,
    val modelId: String,
    val status: String,
    val updatedAt: String,
    val output: String
)

private data class StoreSnapshot(
    val geminiApiKey: String,
    val githubToken: String,
    val selectedModelId: String,
    val projects: List<SavedProject>,
    val lastCrashReport: String,
    val warnings: List<String>
)

private data class ApiResult(
    val success: Boolean,
    val statusCode: Int,
    val body: String,
    val errorMessage: String = ""
)

private val logSequence = AtomicLong(1L)

private fun formatTimestampNow(): String {
    return try {
        SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
    } catch (_: Throwable) {
        "--:--:--"
    }
}

private fun formatDateNow(): String {
    return try {
        SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
    } catch (_: Throwable) {
        "Just now"
    }
}

private fun formatThrowable(title: String, throwable: Throwable): String {
    val message = throwable.message ?: "No message"
    val trace = throwable.stackTraceToString().take(2500)
    return "$title\n\n${throwable.javaClass.name}: $message\n\n$trace"
}

private fun maskSecret(secret: String): String {
    val trimmed = secret.trim()
    if (trimmed.isEmpty()) return "Not set"
    if (trimmed.length <= 8) return "Saved (****)"
    return "Saved (${trimmed.take(4)}...${trimmed.takeLast(4)})"
}

private fun sanitizeForLog(text: String, secret: String): String {
    val trimmedSecret = secret.trim()
    return if (trimmedSecret.length >= 6) {
        text.replace(trimmedSecret, "[REDACTED]")
    } else {
        text
    }
}

private fun copyToClipboard(context: Context, label: String, text: String): Boolean {
    return try {
        val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            ?: return false
        manager.setPrimaryClip(ClipData.newPlainText(label, text))
        true
    } catch (_: Throwable) {
        false
    }
}

private fun deriveProjectName(rawName: String, prompt: String): String {
    val cleanName = rawName.trim()
    if (cleanName.isNotEmpty()) return cleanName.take(60)
    val words = prompt.trim()
        .split(Regex("\\s+"))
        .filter { it.isNotBlank() }
        .take(4)
        .joinToString(" ")
        .trim()
    return if (words.isNotEmpty()) words.take(48) else "Gemini Project"
}

private class SafeStore(context: Context) {
    private val prefs: SharedPreferences? = try {
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    } catch (_: Throwable) {
        null
    }

    fun loadSnapshot(): StoreSnapshot {
        val warnings = mutableListOf<String>()
        if (prefs == null) {
            warnings.add("SharedPreferences unavailable; using in-memory defaults.")
            return StoreSnapshot(
                geminiApiKey = "",
                githubToken = "",
                selectedModelId = DEFAULT_MODEL_ID,
                projects = emptyList(),
                lastCrashReport = "",
                warnings = warnings
            )
        }

        val geminiKey = readString(KEY_GEMINI_API_KEY, "", warnings)
        val githubToken = readString(KEY_GITHUB_TOKEN, "", warnings)
        val storedModel = readString(KEY_GEMINI_MODEL, DEFAULT_MODEL_ID, warnings)
        val validModel = GEMINI_MODELS.firstOrNull { it.id == storedModel }?.id ?: DEFAULT_MODEL_ID
        val projectsJson = readString(KEY_PROJECTS_JSON, "", warnings)
        val projects = parseProjectsSafely(projectsJson, warnings)
        val lastCrash = readString(KEY_LAST_CRASH, "", warnings)

        return StoreSnapshot(
            geminiApiKey = geminiKey,
            githubToken = githubToken,
            selectedModelId = validModel,
            projects = projects,
            lastCrashReport = lastCrash,
            warnings = warnings
        )
    }

    fun saveSettings(geminiKey: String, githubToken: String, modelId: String): Boolean {
        val target = prefs ?: return false
        return try {
            val safeModel = GEMINI_MODELS.firstOrNull { it.id == modelId }?.id ?: DEFAULT_MODEL_ID
            target.edit()
                .putString(KEY_GEMINI_API_KEY, geminiKey.trim())
                .putString(KEY_GITHUB_TOKEN, githubToken.trim())
                .putString(KEY_GEMINI_MODEL, safeModel)
                .apply()
            true
        } catch (_: Throwable) {
            false
        }
    }

    fun clearSecrets(): Boolean {
        val target = prefs ?: return false
        return try {
            target.edit()
                .remove(KEY_GEMINI_API_KEY)
                .remove(KEY_GITHUB_TOKEN)
                .apply()
            true
        } catch (_: Throwable) {
            false
        }
    }

    fun saveProjects(projects: List<SavedProject>): Boolean {
        val target = prefs ?: return false
        return try {
            val array = JSONArray()
            projects.take(MAX_SAVED_PROJECTS).forEach { project ->
                val obj = JSONObject()
                obj.put("id", project.id)
                obj.put("name", project.name.take(80))
                obj.put("prompt", project.prompt.take(4000))
                obj.put("platform", project.platform.take(40))
                obj.put("modelId", project.modelId.take(60))
                obj.put("status", project.status.take(40))
                obj.put("updatedAt", project.updatedAt.take(40))
                obj.put("output", project.output.take(MAX_SAVED_OUTPUT_CHARS))
                array.put(obj)
            }
            target.edit().putString(KEY_PROJECTS_JSON, array.toString()).apply()
            true
        } catch (_: Throwable) {
            false
        }
    }

    fun recordCrashSync(report: String) {
        val target = prefs ?: return
        try {
            target.edit().putString(KEY_LAST_CRASH, report.take(4000)).commit()
        } catch (_: Throwable) {
        }
    }

    fun clearLastCrash(): Boolean {
        val target = prefs ?: return false
        return try {
            target.edit().remove(KEY_LAST_CRASH).apply()
            true
        } catch (_: Throwable) {
            false
        }
    }

    private fun readString(key: String, defaultValue: String, warnings: MutableList<String>): String {
        val target = prefs ?: return defaultValue
        return try {
            target.getString(key, defaultValue) ?: defaultValue
        } catch (t: Throwable) {
            warnings.add("Failed reading '$key': ${t.javaClass.simpleName}")
            defaultValue
        }
    }

    private fun parseProjectsSafely(rawJson: String, warnings: MutableList<String>): List<SavedProject> {
        if (rawJson.isBlank()) return emptyList()
        return try {
            val array = JSONArray(rawJson)
            val result = mutableListOf<SavedProject>()
            val seenIds = mutableSetOf<String>()
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val rawId = obj.optString("id", "").trim()
                val safeId = if (rawId.isNotEmpty() && seenIds.add(rawId)) {
                    rawId
                } else {
                    val fallbackId = "proj_${System.currentTimeMillis()}_$i"
                    seenIds.add(fallbackId)
                    fallbackId
                }
                val rawModel = obj.optString("modelId", DEFAULT_MODEL_ID)
                val safeModel = GEMINI_MODELS.firstOrNull { it.id == rawModel }?.id ?: DEFAULT_MODEL_ID
                result.add(
                    SavedProject(
                        id = safeId,
                        name = obj.optString("name", "Untitled Project").ifBlank { "Untitled Project" },
                        prompt = obj.optString("prompt", ""),
                        platform = obj.optString("platform", "Android").ifBlank { "Android" },
                        modelId = safeModel,
                        status = obj.optString("status", "Ready").ifBlank { "Ready" },
                        updatedAt = obj.optString("updatedAt", ""),
                        output = obj.optString("output", "")
                    )
                )
            }
            result
        } catch (t: Throwable) {
            warnings.add("Saved project list was reset due to invalid JSON: ${t.javaClass.simpleName}")
            emptyList()
        }
    }

    companion object {
        private const val PREFS_NAME = "minx_ai_studio_prefs"
        private const val KEY_GEMINI_API_KEY = "gemini_api_key"
        private const val KEY_GITHUB_TOKEN = "github_token"
        private const val KEY_GEMINI_MODEL = "gemini_model"
        private const val KEY_PROJECTS_JSON = "saved_projects_json"
        private const val KEY_LAST_CRASH = "last_crash_report"
        private const val DEFAULT_MODEL_ID = "gemini-2.5-flash"
        private const val MAX_SAVED_PROJECTS = 40
        private const val MAX_SAVED_OUTPUT_CHARS = 50000
    }
}

private object StudioNetwork {
    suspend fun generateWithGemini(
        apiKey: String,
        modelId: String,
        projectName: String,
        platform: String,
        prompt: String
    ): ApiResult = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            val encodedKey = URLEncoder.encode(apiKey.trim(), "UTF-8")
            val safeModel = GEMINI_MODELS.firstOrNull { it.id == modelId }?.id ?: "gemini-2.5-flash"
            val endpoint = "https://generativelanguage.googleapis.com/v1beta/models/$safeModel:generateContent?key=$encodedKey"
            val fullPrompt = buildString {
                appendLine("You are Minx AI Studio's software architect and engineer.")
                appendLine("Project Name: $projectName")
                appendLine("Target Platform: $platform")
                appendLine("User Request: $prompt")
                appendLine()
                appendLine("Provide a concise, practical build plan including:")
                appendLine("1. Architecture overview")
                appendLine("2. Recommended file structure")
                appendLine("3. Key implementation code snippets")
                appendLine("4. Verification and build steps")
            }

            val payload = JSONObject().apply {
                put(
                    "contents",
                    JSONArray().put(
                        JSONObject().put(
                            "parts",
                            JSONArray().put(JSONObject().put("text", fullPrompt))
                        )
                    )
                )
                put(
                    "generationConfig",
                    JSONObject().apply {
                        put("temperature", 0.6)
                        put("maxOutputTokens", 4096)
                    }
                )
            }

            connection = (URL(endpoint).openConnection() as? HttpURLConnection)
                ?: return@withContext ApiResult(false, 0, "", "Unable to open HTTP connection")

            connection.requestMethod = "POST"
            connection.connectTimeout = 20000
            connection.readTimeout = 90000
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8")

            connection.outputStream.use { output ->
                output.write(payload.toString().toByteArray(Charsets.UTF_8))
                output.flush()
            }

            val code = connection.responseCode
            val rawBody = readHttpBody(connection, code in 200..299)
            if (code in 200..299) {
                val text = extractGeminiText(rawBody)
                if (text.isNotBlank()) {
                    ApiResult(true, code, text)
                } else {
                    ApiResult(false, code, rawBody, "Gemini returned an empty response body.")
                }
            } else {
                val errMsg = extractGeminiError(rawBody, code)
                ApiResult(false, code, rawBody, sanitizeForLog(errMsg, apiKey))
            }
        } catch (t: Throwable) {
            val safeMessage = sanitizeForLog(t.message ?: t.javaClass.simpleName, apiKey)
            ApiResult(false, 0, "", "Network error: $safeMessage")
        } finally {
            try {
                connection?.disconnect()
            } catch (_: Throwable) {
            }
        }
    }

    suspend fun testGeminiKey(apiKey: String): ApiResult = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            val encodedKey = URLEncoder.encode(apiKey.trim(), "UTF-8")
            val endpoint = "https://generativelanguage.googleapis.com/v1beta/models?key=$encodedKey"
            connection = (URL(endpoint).openConnection() as? HttpURLConnection)
                ?: return@withContext ApiResult(false, 0, "", "Unable to open HTTP connection")
            connection.requestMethod = "GET"
            connection.connectTimeout = 15000
            connection.readTimeout = 20000

            val code = connection.responseCode
            val rawBody = readHttpBody(connection, code in 200..299)
            if (code in 200..299) {
                val count = try {
                    JSONObject(rawBody).optJSONArray("models")?.length() ?: 0
                } catch (_: Throwable) {
                    0
                }
                ApiResult(true, code, "Gemini key valid ($count models accessible).")
            } else {
                ApiResult(false, code, rawBody, sanitizeForLog(extractGeminiError(rawBody, code), apiKey))
            }
        } catch (t: Throwable) {
            ApiResult(false, 0, "", sanitizeForLog(t.message ?: t.javaClass.simpleName, apiKey))
        } finally {
            try {
                connection?.disconnect()
            } catch (_: Throwable) {
            }
        }
    }

    suspend fun testGitHubToken(token: String): ApiResult = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            connection = (URL("https://api.github.com/user").openConnection() as? HttpURLConnection)
                ?: return@withContext ApiResult(false, 0, "", "Unable to open HTTP connection")
            connection.requestMethod = "GET"
            connection.connectTimeout = 15000
            connection.readTimeout = 20000
            connection.setRequestProperty("Authorization", "Bearer ${token.trim()}")
            connection.setRequestProperty("Accept", "application/vnd.github+json")
            connection.setRequestProperty("User-Agent", "Minx-AI-Studio-Android")

            val code = connection.responseCode
            val rawBody = readHttpBody(connection, code in 200..299)
            if (code in 200..299) {
                val login = try {
                    JSONObject(rawBody).optString("login", "authenticated")
                } catch (_: Throwable) {
                    "authenticated"
                }
                ApiResult(true, code, "Connected to GitHub as @$login")
            } else {
                val errMsg = try {
                    JSONObject(rawBody).optString("message", "HTTP $code")
                } catch (_: Throwable) {
                    "HTTP $code"
                }
                ApiResult(false, code, rawBody, sanitizeForLog(errMsg, token))
            }
        } catch (t: Throwable) {
            ApiResult(false, 0, "", sanitizeForLog(t.message ?: t.javaClass.simpleName, token))
        } finally {
            try {
                connection?.disconnect()
            } catch (_: Throwable) {
            }
        }
    }

    private fun readHttpBody(connection: HttpURLConnection, isSuccess: Boolean): String {
        val stream = (if (isSuccess) connection.inputStream else connection.errorStream) ?: return ""
        return try {
            BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { reader ->
                reader.readText()
            }
        } catch (_: Throwable) {
            ""
        }
    }

    private fun extractGeminiText(rawJson: String): String {
        return try {
            val root = JSONObject(rawJson)
            val candidates = root.optJSONArray("candidates") ?: return ""
            val first = candidates.optJSONObject(0) ?: return ""
            val content = first.optJSONObject("content") ?: return ""
            val parts = content.optJSONArray("parts") ?: return ""
            buildString {
                for (i in 0 until parts.length()) {
                    val partText = parts.optJSONObject(i)?.optString("text", "") ?: ""
                    if (partText.isNotEmpty()) {
                        if (isNotEmpty()) append("\n")
                        append(partText)
                    }
                }
            }.trim()
        } catch (_: Throwable) {
            ""
        }
    }

    private fun extractGeminiError(rawJson: String, code: Int): String {
        return try {
            val root = JSONObject(rawJson)
            val errorObj = root.optJSONObject("error")
            val message = errorObj?.optString("message", "") ?: ""
            if (message.isNotBlank()) "HTTP $code: $message" else "HTTP $code"
        } catch (_: Throwable) {
            "HTTP $code"
        }
    }
}

class MainActivity : ComponentActivity() {

    private var safeStore: SafeStore? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        try {
            val store = SafeStore(applicationContext)
            safeStore = store
            installSafeCrashHandler(store)
            val initialSnapshot = store.loadSnapshot()
            val versionLabel = readAppVersionName()

            setContent {
                MinxAIStudioApp(
                    store = store,
                    initialSnapshot = initialSnapshot,
                    appVersion = versionLabel,
                    onFatalError = { errorText ->
                        runOnUiThread { showFallbackErrorView(errorText) }
                    }
                )
            }
        } catch (t: Throwable) {
            showFallbackErrorView(formatThrowable("Minx AI Studio Startup Error", t))
        }
    }

    private fun readAppVersionName(): String {
        return try {
            packageManager.getPackageInfo(packageName, 0).versionName ?: "2.0"
        } catch (_: Throwable) {
            "2.0"
        }
    }

    private fun installSafeCrashHandler(store: SafeStore) {
        try {
            val previousHandler = Thread.getDefaultUncaughtExceptionHandler()
            Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
                val report = formatThrowable("Uncaught error on ${thread.name}", throwable)
                store.recordCrashSync(report)
                if (thread.name != "main" && !isFinishing && !isDestroyed) {
                    runOnUiThread { showFallbackErrorView(report) }
                } else {
                    previousHandler?.uncaughtException(thread, throwable)
                }
            }
        } catch (_: Throwable) {
        }
    }

    private fun showFallbackErrorView(errorText: String) {
        try {
            val scroll = ScrollView(this).apply {
                setBackgroundColor(AndroidColor.rgb(7, 11, 20))
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            }
            val container = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(48, 96, 48, 64)
            }
            val title = TextView(this).apply {
                text = "Minx AI Studio Recovery Screen"
                setTextColor(AndroidColor.rgb(251, 113, 133))
                textSize = 20f
            }
            val subtitle = TextView(this).apply {
                text = "An error was caught safely so you can inspect it instead of the app closing silently."
                setTextColor(AndroidColor.rgb(148, 163, 184))
                textSize = 14f
                setPadding(0, 16, 0, 24)
            }
            val details = TextView(this).apply {
                text = errorText
                setTextColor(AndroidColor.rgb(241, 245, 249))
                setBackgroundColor(AndroidColor.rgb(15, 22, 41))
                setTextIsSelectable(true)
                textSize = 12f
                setPadding(24, 24, 24, 24)
            }
            val copyButton = AndroidButton(this).apply {
                text = "Copy Error"
                setOnClickListener {
                    copyToClipboard(this@MainActivity, "Minx Error", errorText)
                }
            }
            val retryButton = AndroidButton(this).apply {
                text = "Reload App"
                setOnClickListener {
                    recreate()
                }
            }
            container.addView(title)
            container.addView(subtitle)
            container.addView(details)
            container.addView(copyButton)
            container.addView(retryButton)
            scroll.addView(container)
            setContentView(scroll)
        } catch (_: Throwable) {
        }
    }
}

@Composable
private fun MinxAIStudioApp(
    store: SafeStore,
    initialSnapshot: StoreSnapshot,
    appVersion: String,
    onFatalError: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var activeTab by remember { mutableStateOf(StudioTab.BUILD) }
    var geminiApiKey by remember { mutableStateOf(initialSnapshot.geminiApiKey) }
    var githubToken by remember { mutableStateOf(initialSnapshot.githubToken) }
    var selectedModelId by remember { mutableStateOf(initialSnapshot.selectedModelId) }
    var projectNameInput by remember { mutableStateOf("") }
    var promptInput by remember { mutableStateOf("") }
    var selectedPlatform by remember { mutableStateOf(PLATFORM_OPTIONS.first()) }
    var latestOutput by remember { mutableStateOf("") }
    var latestOutputTitle by remember { mutableStateOf("") }
    var isBuilding by remember { mutableStateOf(false) }
    var lastErrorScreenText by remember { mutableStateOf<String?>(null) }
    var previousCrashBanner by remember { mutableStateOf(initialSnapshot.lastCrashReport) }

    val projects = remember {
        mutableStateListOf<SavedProject>().apply { addAll(initialSnapshot.projects) }
    }
    val logs = remember { mutableStateListOf<LogEntry>() }

    fun addLog(level: LogLevel, message: String) {
        try {
            logs.add(
                0,
                LogEntry(
                    id = logSequence.getAndIncrement(),
                    timestamp = formatTimestampNow(),
                    level = level,
                    message = sanitizeForLog(sanitizeForLog(message, geminiApiKey), githubToken)
                )
            )
            if (logs.size > 200) {
                logs.removeRange(200, logs.size)
            }
        } catch (_: Throwable) {
        }
    }

    fun showNotice(message: String) {
        scope.launch {
            try {
                snackbarHostState.showSnackbar(message)
            } catch (_: Throwable) {
            }
        }
    }

    fun persistProjects() {
        val saved = store.saveProjects(projects.toList())
        if (!saved) {
            addLog(LogLevel.WARN, "Could not persist projects to SharedPreferences.")
        }
    }

    LaunchedEffect(Unit) {
        try {
            addLog(LogLevel.OK, "Minx AI Studio v$appVersion started cleanly.")
            addLog(LogLevel.INFO, "Active model: $selectedModelId | Saved projects: ${projects.size}")
            addLog(
                if (geminiApiKey.isNotBlank()) LogLevel.OK else LogLevel.WARN,
                if (geminiApiKey.isNotBlank()) "Gemini API key loaded from local storage." else "Gemini API key not configured yet. Open Settings to add it."
            )
            if (githubToken.isNotBlank()) {
                addLog(LogLevel.OK, "GitHub token loaded from local storage.")
            }
            initialSnapshot.warnings.forEach { warning ->
                addLog(LogLevel.WARN, warning)
            }
            if (previousCrashBanner.isNotBlank()) {
                addLog(LogLevel.WARN, "Previous session recorded a crash report (banner shown above).")
            }
        } catch (t: Throwable) {
            lastErrorScreenText = formatThrowable("Initialization Log Error", t)
        }
    }

    MaterialTheme(colorScheme = StudioDarkColorScheme) {
        val caughtError = lastErrorScreenText
        if (caughtError != null) {
            ErrorFallbackComposable(
                errorText = caughtError,
                onCopy = {
                    copyToClipboard(context, "Minx Error", caughtError)
                },
                onDismiss = { lastErrorScreenText = null },
                onOpenNativeFallback = { onFatalError(caughtError) }
            )
            return@MaterialTheme
        }

        Scaffold(
            containerColor = StudioColors.Background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                StudioTopHeader(
                    activeTab = activeTab,
                    selectedModelId = selectedModelId,
                    hasGeminiKey = geminiApiKey.isNotBlank(),
                    isBuilding = isBuilding
                )
            },
            bottomBar = {
                NavigationBar(containerColor = StudioColors.Surface) {
                    StudioTab.entries.forEach { tab ->
                        val selected = activeTab == tab
                        NavigationBarItem(
                            selected = selected,
                            onClick = { activeTab = tab },
                            icon = {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (selected) StudioColors.Primary.copy(alpha = 0.2f)
                                            else Color.Transparent
                                        )
                                        .border(
                                            width = 1.dp,
                                            color = if (selected) StudioColors.Primary.copy(alpha = 0.7f)
                                            else StudioColors.Border,
                                            shape = RoundedCornerShape(8.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = tab.badge,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) StudioColors.Primary else StudioColors.TextSecondary
                                    )
                                }
                            },
                            label = {
                                Text(
                                    text = tab.label,
                                    fontSize = 11.sp,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                    maxLines = 1
                                )
                            }
                        )
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(StudioColors.Background)
            ) {
                if (previousCrashBanner.isNotBlank()) {
                    PreviousCrashBanner(
                        crashText = previousCrashBanner,
                        onCopy = {
                            val ok = copyToClipboard(context, "Last Crash", previousCrashBanner)
                            showNotice(if (ok) "Crash report copied" else "Copy failed")
                        },
                        onDismiss = {
                            previousCrashBanner = ""
                            store.clearLastCrash()
                        }
                    )
                }

                when (activeTab) {
                    StudioTab.BUILD -> BuildTabScreen(
                        projectName = projectNameInput,
                        onProjectNameChange = { projectNameInput = it },
                        prompt = promptInput,
                        onPromptChange = { promptInput = it },
                        selectedPlatform = selectedPlatform,
                        onPlatformSelect = { selectedPlatform = it },
                        selectedModelId = selectedModelId,
                        onModelSelect = { modelId ->
                            selectedModelId = modelId
                            store.saveSettings(geminiApiKey, githubToken, modelId)
                            addLog(LogLevel.INFO, "Switched model to $modelId")
                        },
                        hasGeminiKey = geminiApiKey.isNotBlank(),
                        isBuilding = isBuilding,
                        latestOutputTitle = latestOutputTitle,
                        latestOutput = latestOutput,
                        onOpenSettings = { activeTab = StudioTab.SETTINGS },
                        onOpenLive = { activeTab = StudioTab.LIVE },
                        onClearOutput = {
                            latestOutput = ""
                            latestOutputTitle = ""
                        },
                        onCopyOutput = {
                            val ok = copyToClipboard(context, "Gemini Output", latestOutput)
                            showNotice(if (ok) "Output copied" else "Copy failed")
                        },
                        onBuildClick = {
                            if (isBuilding) return@BuildTabScreen
                            val trimmedPrompt = promptInput.trim()
                            if (trimmedPrompt.isEmpty()) {
                                showNotice("Enter a build prompt first.")
                                return@BuildTabScreen
                            }
                            if (geminiApiKey.isBlank()) {
                                addLog(LogLevel.WARN, "Build blocked: Gemini API key is missing.")
                                showNotice("Add your Gemini API key in Settings first.")
                                activeTab = StudioTab.SETTINGS
                                return@BuildTabScreen
                            }

                            val finalName = deriveProjectName(projectNameInput, trimmedPrompt)
                            val modelToUse = selectedModelId
                            val platformToUse = selectedPlatform
                            isBuilding = true
                            addLog(LogLevel.NET, "Calling $modelToUse for '$finalName' ($platformToUse)...")

                            scope.launch {
                                try {
                                    val result = StudioNetwork.generateWithGemini(
                                        apiKey = geminiApiKey,
                                        modelId = modelToUse,
                                        projectName = finalName,
                                        platform = platformToUse,
                                        prompt = trimmedPrompt
                                    )
                                    if (result.success) {
                                        latestOutputTitle = "$finalName ($modelToUse)"
                                        latestOutput = result.body
                                        val newProject = SavedProject(
                                            id = "proj_${System.currentTimeMillis()}",
                                            name = finalName,
                                            prompt = trimmedPrompt,
                                            platform = platformToUse,
                                            modelId = modelToUse,
                                            status = "Built",
                                            updatedAt = formatDateNow(),
                                            output = result.body
                                        )
                                        projects.add(0, newProject)
                                        persistProjects()
                                        addLog(LogLevel.OK, "Build succeeded (HTTP ${result.statusCode}). Saved '$finalName'.")
                                        showNotice("Build complete & saved to Projects.")
                                    } else {
                                        val err = result.errorMessage.ifBlank { "Unknown Gemini error" }
                                        latestOutputTitle = "Build Failed"
                                        latestOutput = err
                                        addLog(LogLevel.ERROR, "Gemini build failed: $err")
                                        showNotice("Build failed. Check Live logs.")
                                    }
                                } catch (t: Throwable) {
                                    val msg = formatThrowable("Build coroutine error", t)
                                    addLog(LogLevel.ERROR, t.message ?: t.javaClass.simpleName)
                                    lastErrorScreenText = msg
                                } finally {
                                    isBuilding = false
                                }
                            }
                        }
                    )

                    StudioTab.PROJECTS -> ProjectsTabScreen(
                        projects = projects,
                        onNewBuild = { activeTab = StudioTab.BUILD },
                        onLoadInBuild = { project ->
                            projectNameInput = project.name
                            promptInput = project.prompt
                            selectedPlatform = if (project.platform in PLATFORM_OPTIONS) project.platform else PLATFORM_OPTIONS.first()
                            selectedModelId = GEMINI_MODELS.firstOrNull { it.id == project.modelId }?.id ?: GEMINI_MODELS.first().id
                            latestOutputTitle = "${project.name} (${project.modelId})"
                            latestOutput = project.output
                            activeTab = StudioTab.BUILD
                            addLog(LogLevel.INFO, "Loaded project '${project.name}' into Build tab.")
                        },
                        onCopyProject = { project ->
                            val ok = copyToClipboard(context, project.name, project.output.ifBlank { project.prompt })
                            showNotice(if (ok) "Copied '${project.name}'" else "Copy failed")
                        },
                        onDeleteProject = { project ->
                            projects.removeAll { it.id == project.id }
                            persistProjects()
                            addLog(LogLevel.INFO, "Deleted project '${project.name}'.")
                            showNotice("Project deleted")
                        }
                    )

                    StudioTab.LIVE -> LiveTabScreen(
                        logs = logs,
                        onClearLogs = {
                            logs.clear()
                            addLog(LogLevel.INFO, "Console cleared.")
                        },
                        onCopyLogs = {
                            val text = logs.reversed().joinToString("\n") { entry ->
                                "[${entry.timestamp}] [${entry.level.tag}] ${entry.message}"
                            }
                            val ok = copyToClipboard(context, "Minx Live Logs", text)
                            showNotice(if (ok) "Logs copied" else "Copy failed")
                        },
                        onPingLog = {
                            addLog(LogLevel.OK, "Console check OK (${projects.size} projects, model=$selectedModelId).")
                        }
                    )

                    StudioTab.SETTINGS -> SettingsTabScreen(
                        savedGeminiKey = geminiApiKey,
                        savedGithubToken = githubToken,
                        selectedModelId = selectedModelId,
                        appVersion = appVersion,
                        projectCount = projects.size,
                        warningsCount = initialSnapshot.warnings.size,
                        onSaveSettings = { newGeminiKey, newGithubToken, newModelId ->
                            val ok = store.saveSettings(newGeminiKey, newGithubToken, newModelId)
                            if (ok) {
                                geminiApiKey = newGeminiKey.trim()
                                githubToken = newGithubToken.trim()
                                selectedModelId = GEMINI_MODELS.firstOrNull { it.id == newModelId }?.id ?: GEMINI_MODELS.first().id
                                addLog(LogLevel.OK, "Settings saved safely (model=$selectedModelId).")
                                showNotice("Settings saved")
                            } else {
                                addLog(LogLevel.ERROR, "Failed to save settings to SharedPreferences.")
                                showNotice("Failed to save settings")
                            }
                        },
                        onClearKeys = {
                            val ok = store.clearSecrets()
                            if (ok) {
                                geminiApiKey = ""
                                githubToken = ""
                                addLog(LogLevel.WARN, "Cleared stored Gemini key and GitHub token.")
                                showNotice("Saved tokens cleared")
                            } else {
                                showNotice("Could not clear tokens")
                            }
                        },
                        onTestGeminiKey = { keyToTest, onResult ->
                            if (keyToTest.isBlank()) {
                                onResult("Enter a Gemini API key first.", false)
                                return@SettingsTabScreen
                            }
                            addLog(LogLevel.NET, "Testing Gemini API key...")
                            scope.launch {
                                val res = StudioNetwork.testGeminiKey(keyToTest)
                                if (res.success) {
                                    addLog(LogLevel.OK, res.body)
                                    onResult(res.body, true)
                                } else {
                                    val err = res.errorMessage.ifBlank { "Key test failed" }
                                    addLog(LogLevel.ERROR, "Gemini test failed: $err")
                                    onResult(err, false)
                                }
                            }
                        },
                        onTestGitHubToken = { tokenToTest, onResult ->
                            if (tokenToTest.isBlank()) {
                                onResult("Enter a GitHub token (PAT) first.", false)
                                return@SettingsTabScreen
                            }
                            addLog(LogLevel.NET, "Testing GitHub token...")
                            scope.launch {
                                val res = StudioNetwork.testGitHubToken(tokenToTest)
                                if (res.success) {
                                    addLog(LogLevel.OK, res.body)
                                    onResult(res.body, true)
                                } else {
                                    val err = res.errorMessage.ifBlank { "Token test failed" }
                                    addLog(LogLevel.ERROR, "GitHub test failed: $err")
                                    onResult(err, false)
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun StudioTopHeader(
    activeTab: StudioTab,
    selectedModelId: String,
    hasGeminiKey: Boolean,
    isBuilding: Boolean
) {
    Surface(color = StudioColors.Surface) {
        Column(modifier = Modifier.fillMaxWidth().statusBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(StudioColors.Primary.copy(alpha = 0.16f))
                        .border(1.dp, StudioColors.Primary.copy(alpha = 0.65f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "M",
                        color = StudioColors.Primary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Minx AI Studio",
                        color = StudioColors.TextPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${activeTab.label}  •  $selectedModelId",
                        color = StudioColors.TextSecondary,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(StudioColors.SurfaceElevated)
                        .border(
                            1.dp,
                            if (hasGeminiKey) StudioColors.Success.copy(alpha = 0.55f)
                            else StudioColors.Warning.copy(alpha = 0.55f),
                            RoundedCornerShape(20.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    isBuilding -> StudioColors.Primary
                                    hasGeminiKey -> StudioColors.Success
                                    else -> StudioColors.Warning
                                }
                            )
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when {
                            isBuilding -> "Running"
                            hasGeminiKey -> "Gemini Ready"
                            else -> "No Key"
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = StudioColors.TextPrimary
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(StudioColors.Border)
            )
        }
    }
}

@Composable
private fun PreviousCrashBanner(
    crashText: String,
    onCopy: () -> Unit,
    onDismiss: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF2B1420)),
        border = BorderStroke(1.dp, StudioColors.Error.copy(alpha = 0.65f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "Previous Crash Captured",
                color = StudioColors.Error,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = crashText.take(260),
                color = StudioColors.TextPrimary,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onCopy) { Text("Copy") }
                TextButton(onClick = onDismiss) { Text("Dismiss") }
            }
        }
    }
}

@Composable
private fun BuildTabScreen(
    projectName: String,
    onProjectNameChange: (String) -> Unit,
    prompt: String,
    onPromptChange: (String) -> Unit,
    selectedPlatform: String,
    onPlatformSelect: (String) -> Unit,
    selectedModelId: String,
    onModelSelect: (String) -> Unit,
    hasGeminiKey: Boolean,
    isBuilding: Boolean,
    latestOutputTitle: String,
    latestOutput: String,
    onOpenSettings: () -> Unit,
    onOpenLive: () -> Unit,
    onClearOutput: () -> Unit,
    onCopyOutput: () -> Unit,
    onBuildClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (!hasGeminiKey) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF251E10)),
                border = BorderStroke(1.dp, StudioColors.Warning.copy(alpha = 0.6f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Gemini API Key Required",
                            color = StudioColors.Warning,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Save your key in Settings to run real Gemini builds.",
                            color = StudioColors.TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedButton(onClick = onOpenSettings) {
                        Text("Settings")
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = StudioColors.Surface),
            border = BorderStroke(1.dp, StudioColors.Border)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Build with Gemini",
                    color = StudioColors.TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = projectName,
                    onValueChange = onProjectNameChange,
                    label = { Text("Project name (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Platform",
                    color = StudioColors.TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PLATFORM_OPTIONS.forEach { platform ->
                        SelectablePill(
                            label = platform,
                            selected = selectedPlatform == platform,
                            onClick = { onPlatformSelect(platform) }
                        )
                    }
                }

                Text(
                    text = "Gemini Model",
                    color = StudioColors.TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GEMINI_MODELS.forEach { model ->
                        SelectablePill(
                            label = model.label,
                            selected = selectedModelId == model.id,
                            onClick = { onModelSelect(model.id) }
                        )
                    }
                }

                OutlinedTextField(
                    value = prompt,
                    onValueChange = onPromptChange,
                    label = { Text("Describe what you want to build") },
                    placeholder = { Text("Example: Expense tracker app in Kotlin Compose with charts") },
                    maxLines = 10,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(132.dp)
                )

                Text(
                    text = "Quick ideas",
                    color = StudioColors.TextSecondary,
                    fontSize = 11.sp
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QUICK_PROMPTS.forEach { idea ->
                        SelectablePill(
                            label = idea.take(32) + if (idea.length > 32) "..." else "",
                            selected = false,
                            onClick = { onPromptChange(idea) }
                        )
                    }
                }

                Button(
                    onClick = onBuildClick,
                    enabled = !isBuilding,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StudioColors.Primary,
                        contentColor = StudioColors.OnPrimary
                    )
                ) {
                    if (isBuilding) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = StudioColors.OnPrimary
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Building with Gemini...", fontWeight = FontWeight.SemiBold)
                    } else {
                        Text("Build with Gemini", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (latestOutput.isNotBlank()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = StudioColors.Surface),
                border = BorderStroke(1.dp, StudioColors.Border)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = latestOutputTitle.ifBlank { "Gemini Output" },
                        color = StudioColors.Primary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onCopyOutput) { Text("Copy") }
                        OutlinedButton(onClick = onOpenLive) { Text("Logs") }
                        TextButton(onClick = onClearOutput) { Text("Clear") }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(StudioColors.Terminal)
                            .border(1.dp, StudioColors.Border, RoundedCornerShape(10.dp))
                            .padding(12.dp)
                    ) {
                        SelectionContainer {
                            Text(
                                text = latestOutput,
                                color = StudioColors.TextPrimary,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun ProjectsTabScreen(
    projects: List<SavedProject>,
    onNewBuild: () -> Unit,
    onLoadInBuild: (SavedProject) -> Unit,
    onCopyProject: (SavedProject) -> Unit,
    onDeleteProject: (SavedProject) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var expandedId by remember { mutableStateOf<String?>(null) }

    val filtered = remember(projects, searchQuery) {
        val q = searchQuery.trim().lowercase(Locale.US)
        if (q.isEmpty()) projects
        else projects.filter {
            it.name.lowercase(Locale.US).contains(q) ||
                it.platform.lowercase(Locale.US).contains(q) ||
                it.prompt.lowercase(Locale.US).contains(q)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Saved Projects",
                    color = StudioColors.TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${projects.size} stored locally",
                    color = StudioColors.TextSecondary,
                    fontSize = 12.sp
                )
            }
            Button(
                onClick = onNewBuild,
                colors = ButtonDefaults.buttonColors(
                    containerColor = StudioColors.Primary,
                    contentColor = StudioColors.OnPrimary
                )
            ) {
                Text("+ New")
            }
        }

        if (projects.isNotEmpty()) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Search projects") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (filtered.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = StudioColors.Surface),
                border = BorderStroke(1.dp, StudioColors.Border)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (projects.isEmpty()) "No projects yet" else "No matching projects",
                        color = StudioColors.TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "Run a Gemini build in the Build tab and it will appear here automatically.",
                        color = StudioColors.TextSecondary,
                        fontSize = 13.sp
                    )
                    OutlinedButton(onClick = onNewBuild) {
                        Text("Open Build Tab")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(items = filtered, key = { it.id }) { project ->
                    val isExpanded = expandedId == project.id
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = StudioColors.Surface),
                        border = BorderStroke(1.dp, StudioColors.Border)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = project.name,
                                    color = StudioColors.TextPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(StudioColors.Primary.copy(alpha = 0.16f))
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = project.platform,
                                        color = StudioColors.Primary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }

                            Text(
                                text = "${project.modelId}  •  ${project.status}  •  ${project.updatedAt}",
                                color = StudioColors.TextSecondary,
                                fontSize = 11.sp
                            )

                            if (project.prompt.isNotBlank()) {
                                Text(
                                    text = project.prompt,
                                    color = StudioColors.TextPrimary,
                                    fontSize = 12.sp,
                                    maxLines = if (isExpanded) 12 else 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            if (isExpanded && project.output.isNotBlank()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(StudioColors.Terminal)
                                        .border(1.dp, StudioColors.Border, RoundedCornerShape(10.dp))
                                        .padding(10.dp)
                                ) {
                                    SelectionContainer {
                                        Text(
                                            text = project.output.take(4000),
                                            color = StudioColors.TextPrimary,
                                            fontSize = 11.sp,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(onClick = { onLoadInBuild(project) }) {
                                    Text("Load")
                                }
                                OutlinedButton(onClick = { expandedId = if (isExpanded) null else project.id }) {
                                    Text(if (isExpanded) "Hide" else "View")
                                }
                                OutlinedButton(onClick = { onCopyProject(project) }) {
                                    Text("Copy")
                                }
                                TextButton(onClick = { onDeleteProject(project) }) {
                                    Text("Delete", color = StudioColors.Error)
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
private fun LiveTabScreen(
    logs: List<LogEntry>,
    onClearLogs: () -> Unit,
    onCopyLogs: () -> Unit,
    onPingLog: () -> Unit
) {
    var filterTag by remember { mutableStateOf("ALL") }
    val filteredLogs = remember(logs.size, filterTag) {
        when (filterTag) {
            "ERR" -> logs.filter { it.level == LogLevel.ERROR || it.level == LogLevel.WARN }
            "OK" -> logs.filter { it.level == LogLevel.OK }
            "NET" -> logs.filter { it.level == LogLevel.NET }
            else -> logs
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Live Console",
                    color = StudioColors.TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${logs.size} events captured",
                    color = StudioColors.TextSecondary,
                    fontSize = 12.sp
                )
            }
            OutlinedButton(onClick = onPingLog) { Text("Ping") }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("ALL", "OK", "NET", "ERR").forEach { tag ->
                SelectablePill(
                    label = tag,
                    selected = filterTag == tag,
                    onClick = { filterTag = tag }
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            TextButton(onClick = onCopyLogs) { Text("Copy") }
            TextButton(onClick = onClearLogs) { Text("Clear", color = StudioColors.Error) }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = StudioColors.Terminal),
            border = BorderStroke(1.dp, StudioColors.Border)
        ) {
            if (filteredLogs.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No log entries for filter '$filterTag'.",
                        color = StudioColors.TextSecondary,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(items = filteredLogs, key = { it.id }) { entry ->
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "${entry.timestamp} ",
                                color = StudioColors.TextSecondary,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp
                            )
                            Text(
                                text = "[${entry.level.tag}] ",
                                color = entry.level.color,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                            Text(
                                text = entry.message,
                                color = StudioColors.TextPrimary,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsTabScreen(
    savedGeminiKey: String,
    savedGithubToken: String,
    selectedModelId: String,
    appVersion: String,
    projectCount: Int,
    warningsCount: Int,
    onSaveSettings: (String, String, String) -> Unit,
    onClearKeys: () -> Unit,
    onTestGeminiKey: (String, (String, Boolean) -> Unit) -> Unit,
    onTestGitHubToken: (String, (String, Boolean) -> Unit) -> Unit
) {
    var geminiInput by remember(savedGeminiKey) { mutableStateOf(savedGeminiKey) }
    var githubInput by remember(savedGithubToken) { mutableStateOf(savedGithubToken) }
    var modelDraft by remember(selectedModelId) { mutableStateOf(selectedModelId) }
    var showGeminiKey by remember { mutableStateOf(false) }
    var showGithubToken by remember { mutableStateOf(false) }
    var geminiStatusText by remember { mutableStateOf("") }
    var geminiStatusOk by remember { mutableStateOf(true) }
    var githubStatusText by remember { mutableStateOf("") }
    var githubStatusOk by remember { mutableStateOf(true) }
    var testingGemini by remember { mutableStateOf(false) }
    var testingGithub by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = StudioColors.Surface),
            border = BorderStroke(1.dp, StudioColors.Border)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "API Keys & Model",
                    color = StudioColors.TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Gemini API Key: ${maskSecret(savedGeminiKey)}",
                    color = if (savedGeminiKey.isNotBlank()) StudioColors.Success else StudioColors.Warning,
                    fontSize = 12.sp
                )
                OutlinedTextField(
                    value = geminiInput,
                    onValueChange = { geminiInput = it },
                    label = { Text("Gemini API Key") },
                    placeholder = { Text("AIza...") },
                    singleLine = true,
                    visualTransformation = if (showGeminiKey) VisualTransformation.None else PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { showGeminiKey = !showGeminiKey }) {
                        Text(if (showGeminiKey) "Hide Key" else "Show Key")
                    }
                    OutlinedButton(
                        enabled = !testingGemini,
                        onClick = {
                            testingGemini = true
                            geminiStatusText = "Testing..."
                            onTestGeminiKey(geminiInput) { msg, ok ->
                                testingGemini = false
                                geminiStatusText = msg
                                geminiStatusOk = ok
                            }
                        }
                    ) {
                        Text(if (testingGemini) "Testing..." else "Test Gemini")
                    }
                }
                if (geminiStatusText.isNotBlank()) {
                    Text(
                        text = geminiStatusText,
                        color = if (geminiStatusOk) StudioColors.Success else StudioColors.Error,
                        fontSize = 12.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(StudioColors.Border)
                )

                Text(
                    text = "GitHub Token (PAT): ${maskSecret(savedGithubToken)}",
                    color = if (savedGithubToken.isNotBlank()) StudioColors.Success else StudioColors.TextSecondary,
                    fontSize = 12.sp
                )
                OutlinedTextField(
                    value = githubInput,
                    onValueChange = { githubInput = it },
                    label = { Text("GitHub Personal Access Token") },
                    placeholder = { Text("ghp_... or github_pat_...") },
                    singleLine = true,
                    visualTransformation = if (showGithubToken) VisualTransformation.None else PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { showGithubToken = !showGithubToken }) {
                        Text(if (showGithubToken) "Hide Token" else "Show Token")
                    }
                    OutlinedButton(
                        enabled = !testingGithub,
                        onClick = {
                            testingGithub = true
                            githubStatusText = "Testing..."
                            onTestGitHubToken(githubInput) { msg, ok ->
                                testingGithub = false
                                githubStatusText = msg
                                githubStatusOk = ok
                            }
                        }
                    ) {
                        Text(if (testingGithub) "Testing..." else "Test GitHub")
                    }
                }
                if (githubStatusText.isNotBlank()) {
                    Text(
                        text = githubStatusText,
                        color = if (githubStatusOk) StudioColors.Success else StudioColors.Error,
                        fontSize = 12.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(StudioColors.Border)
                )

                Text(
                    text = "Default Gemini Model",
                    color = StudioColors.TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    GEMINI_MODELS.forEach { model ->
                        val selected = modelDraft == model.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (selected) StudioColors.Primary.copy(alpha = 0.14f)
                                    else StudioColors.SurfaceElevated
                                )
                                .border(
                                    1.dp,
                                    if (selected) StudioColors.Primary else StudioColors.Border,
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { modelDraft = model.id }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = model.label,
                                    color = StudioColors.TextPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "${model.id}  •  ${model.note}",
                                    color = StudioColors.TextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                            Text(
                                text = if (selected) "Active" else "Select",
                                color = if (selected) StudioColors.Primary else StudioColors.TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onSaveSettings(geminiInput, githubInput, modelDraft) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StudioColors.Primary,
                            contentColor = StudioColors.OnPrimary
                        )
                    ) {
                        Text("Save Settings", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            geminiInput = ""
                            githubInput = ""
                            geminiStatusText = ""
                            githubStatusText = ""
                            onClearKeys()
                        }
                    ) {
                        Text("Clear", color = StudioColors.Error)
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = StudioColors.Surface),
            border = BorderStroke(1.dp, StudioColors.Border)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Diagnostics",
                    color = StudioColors.TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Version: $appVersion  •  Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
                    color = StudioColors.TextSecondary,
                    fontSize = 12.sp
                )
                Text(
                    text = "Saved projects: $projectCount  •  Storage warnings: $warningsCount",
                    color = StudioColors.TextSecondary,
                    fontSize = 12.sp
                )
                Text(
                    text = "Engine: Google Gemini REST API only",
                    color = StudioColors.Primary,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun SelectablePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (selected) StudioColors.Primary.copy(alpha = 0.2f) else StudioColors.SurfaceElevated,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) StudioColors.Primary else StudioColors.Border
        ),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            color = if (selected) StudioColors.Primary else StudioColors.TextPrimary,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun ErrorFallbackComposable(
    errorText: String,
    onCopy: () -> Unit,
    onDismiss: () -> Unit,
    onOpenNativeFallback: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioColors.Background)
            .statusBarsPadding()
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Minx AI Studio Error Screen",
            color = StudioColors.Error,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "The app caught this error safely instead of closing:",
            color = StudioColors.TextSecondary,
            fontSize = 13.sp
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(StudioColors.Surface)
                .border(1.dp, StudioColors.Error.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                .padding(14.dp)
        ) {
            SelectionContainer {
                Text(
                    text = errorText,
                    color = StudioColors.TextPrimary,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = StudioColors.Primary,
                    contentColor = StudioColors.OnPrimary
                )
            ) {
                Text("Back to App")
            }
            OutlinedButton(onClick = onCopy) { Text("Copy Error") }
            TextButton(onClick = onOpenNativeFallback) { Text("Safe View") }
        }
    }
}
