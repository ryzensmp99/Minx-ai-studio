package com.minxaistudio.app

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.ViewGroup
import android.widget.Button as AndroidButton
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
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
import androidx.compose.material3.NavigationBarItemDefaults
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

private const val TAG = "MinxAIStudio"
private const val PREFS_NAME = "minx_ai_studio_prefs"
private const val KEY_GEMINI_API = "gemini_api_key"
private const val KEY_GITHUB_TOKEN = "github_token"
private const val KEY_GEMINI_MODEL = "gemini_model"
private const val KEY_PROJECTS_JSON = "saved_projects_json"
private const val DEFAULT_GEMINI_MODEL = "gemini-2.0-flash"
private const val MAX_LOG_ENTRIES = 250
private const val MAX_SAVED_PROJECTS = 40

private val AVAILABLE_GEMINI_MODELS = listOf(
    "gemini-2.0-flash",
    "gemini-1.5-flash",
    "gemini-1.5-pro"
)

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
    error = StudioColors.Error,
    onError = Color.Black,
    outline = StudioColors.Border
)

private enum class AppTab(val label: String, val badge: String) {
    BUILD("Build", "B"),
    PROJECTS("Projects", "P"),
    LIVE("Live", "L"),
    SETTINGS("Settings", "S")
}

private enum class LogLevel(val tag: String, val color: Color) {
    INFO("INFO", StudioColors.Primary),
    OK("OK", StudioColors.Success),
    WARN("WARN", StudioColors.Warning),
    ERR("ERR", StudioColors.Error)
}

private data class LogEntry(
    val id: Long,
    val timestamp: String,
    val level: LogLevel,
    val message: String
)

private data class ProjectRecord(
    val id: String,
    val title: String,
    val prompt: String,
    val output: String,
    val model: String,
    val createdAt: String
)

private data class StoredSettings(
    val geminiApiKey: String = "",
    val githubToken: String = "",
    val geminiModel: String = DEFAULT_GEMINI_MODEL
)

private data class ApiResult(
    val ok: Boolean,
    val message: String,
    val httpCode: Int = 0
)

private val logIdGenerator = AtomicLong(1L)

private fun currentTimeShort(): String {
    return try {
        SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
    } catch (_: Throwable) {
        "00:00:00"
    }
}

private fun currentDateTime(): String {
    return try {
        SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
    } catch (_: Throwable) {
        "Unknown"
    }
}

private fun sanitizeModel(model: String?): String {
    val candidate = model?.trim().orEmpty()
    return if (candidate in AVAILABLE_GEMINI_MODELS) candidate else DEFAULT_GEMINI_MODEL
}

private fun copyTextToClipboard(context: Context, label: String, text: String): Boolean {
    return try {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            ?: return false
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
        true
    } catch (_: Throwable) {
        false
    }
}

private fun loadSettingsSafely(context: Context): StoredSettings {
    return try {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        StoredSettings(
            geminiApiKey = prefs.getString(KEY_GEMINI_API, "").orEmpty().trim(),
            githubToken = prefs.getString(KEY_GITHUB_TOKEN, "").orEmpty().trim(),
            geminiModel = sanitizeModel(prefs.getString(KEY_GEMINI_MODEL, DEFAULT_GEMINI_MODEL))
        )
    } catch (t: Throwable) {
        Log.e(TAG, "Failed to load settings", t)
        StoredSettings()
    }
}

private fun saveSettingsSafely(context: Context, settings: StoredSettings): Boolean {
    return try {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(KEY_GEMINI_API, settings.geminiApiKey.trim())
            .putString(KEY_GITHUB_TOKEN, settings.githubToken.trim())
            .putString(KEY_GEMINI_MODEL, sanitizeModel(settings.geminiModel))
            .commit()
    } catch (t: Throwable) {
        Log.e(TAG, "Failed to save settings", t)
        false
    }
}

private fun clearCredentialsSafely(context: Context): Boolean {
    return try {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .remove(KEY_GEMINI_API)
            .remove(KEY_GITHUB_TOKEN)
            .commit()
    } catch (t: Throwable) {
        Log.e(TAG, "Failed to clear credentials", t)
        false
    }
}

private fun loadProjectsSafely(context: Context): List<ProjectRecord> {
    return try {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_PROJECTS_JSON, "").orEmpty()
        if (raw.isBlank()) return emptyList()

        val array = JSONArray(raw)
        val seenIds = mutableSetOf<String>()
        val results = mutableListOf<ProjectRecord>()
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val rawId = obj.optString("id", "").trim()
            val id = if (rawId.isNotEmpty() && seenIds.add(rawId)) {
                rawId
            } else {
                val generated = UUID.randomUUID().toString()
                seenIds.add(generated)
                generated
            }
            val title = obj.optString("title", "Untitled Project").ifBlank { "Untitled Project" }
            val prompt = obj.optString("prompt", "")
            val output = obj.optString("output", "")
            val model = sanitizeModel(obj.optString("model", DEFAULT_GEMINI_MODEL))
            val createdAt = obj.optString("createdAt", "")
            results.add(
                ProjectRecord(
                    id = id,
                    title = title,
                    prompt = prompt,
                    output = output,
                    model = model,
                    createdAt = createdAt
                )
            )
        }
        results
    } catch (t: Throwable) {
        Log.e(TAG, "Failed to load projects", t)
        emptyList()
    }
}

private fun saveProjectsSafely(context: Context, projects: List<ProjectRecord>): Boolean {
    return try {
        val trimmed = projects.take(MAX_SAVED_PROJECTS)
        val array = JSONArray()
        for (project in trimmed) {
            val obj = JSONObject()
            obj.put("id", project.id)
            obj.put("title", project.title)
            obj.put("prompt", project.prompt)
            obj.put("output", project.output)
            obj.put("model", sanitizeModel(project.model))
            obj.put("createdAt", project.createdAt)
            array.put(obj)
        }
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_PROJECTS_JSON, array.toString()).commit()
    } catch (t: Throwable) {
        Log.e(TAG, "Failed to save projects", t)
        false
    }
}

private fun readStreamSafely(stream: java.io.InputStream?): String {
    if (stream == null) return ""
    return try {
        BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { reader ->
            reader.readText()
        }
    } catch (_: Throwable) {
        ""
    }
}

private fun callGeminiGenerate(
    apiKey: String,
    model: String,
    prompt: String
): ApiResult {
    val safeKey = apiKey.trim()
    if (safeKey.isEmpty()) {
        return ApiResult(ok = false, message = "Gemini API key is missing. Add it in Settings.")
    }
    val safeModel = sanitizeModel(model)
    var conn: HttpURLConnection? = null
    return try {
        val encodedModel = URLEncoder.encode(safeModel, "UTF-8")
        val encodedKey = URLEncoder.encode(safeKey, "UTF-8")
        val endpoint = "https://generativelanguage.googleapis.com/v1beta/models/$encodedModel:generateContent?key=$encodedKey"
        val url = URL(endpoint)

        val requestJson = JSONObject().apply {
            put(
                "contents",
                JSONArray().put(
                    JSONObject().put(
                        "parts",
                        JSONArray().put(
                            JSONObject().put("text", prompt)
                        )
                    )
                )
            )
        }

        conn = (url.openConnection() as? HttpURLConnection)
            ?: return ApiResult(ok = false, message = "Unable to open HTTP connection.")
        conn.requestMethod = "POST"
        conn.connectTimeout = 15_000
        conn.readTimeout = 60_000
        conn.doOutput = true
        conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8")

        OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
            writer.write(requestJson.toString())
            writer.flush()
        }

        val code = conn.responseCode
        val body = readStreamSafely(if (code in 200..299) conn.inputStream else conn.errorStream)

        if (code !in 200..299) {
            val apiMessage = extractJsonErrorMessage(body)
            val detail = if (apiMessage.isNotBlank()) apiMessage else "HTTP $code"
            return ApiResult(ok = false, message = "Gemini API error ($code): $detail", httpCode = code)
        }

        val parsed = parseGeminiText(body)
        if (parsed.isNotBlank()) {
            ApiResult(ok = true, message = parsed, httpCode = code)
        } else {
            ApiResult(ok = false, message = "Gemini returned an empty response.", httpCode = code)
        }
    } catch (t: Throwable) {
        ApiResult(ok = false, message = "Request failed: ${t.message ?: t.javaClass.simpleName}")
    } finally {
        try {
            conn?.disconnect()
        } catch (_: Throwable) {
        }
    }
}

private fun testGeminiKey(apiKey: String): ApiResult {
    val safeKey = apiKey.trim()
    if (safeKey.isEmpty()) {
        return ApiResult(ok = false, message = "Enter a Gemini API key first.")
    }
    var conn: HttpURLConnection? = null
    return try {
        val encodedKey = URLEncoder.encode(safeKey, "UTF-8")
        val url = URL("https://generativelanguage.googleapis.com/v1beta/models?key=$encodedKey")
        conn = (url.openConnection() as? HttpURLConnection)
            ?: return ApiResult(ok = false, message = "Unable to open HTTP connection.")
        conn.requestMethod = "GET"
        conn.connectTimeout = 15_000
        conn.readTimeout = 20_000

        val code = conn.responseCode
        val body = readStreamSafely(if (code in 200..299) conn.inputStream else conn.errorStream)

        if (code in 200..299) {
            val json = JSONObject(body)
            val models = json.optJSONArray("models")
            val count = models?.length() ?: 0
            ApiResult(ok = true, message = "Gemini key valid ($count models accessible).", httpCode = code)
        } else {
            val apiMessage = extractJsonErrorMessage(body)
            val detail = if (apiMessage.isNotBlank()) apiMessage else "HTTP $code"
            ApiResult(ok = false, message = "Gemini key check failed ($code): $detail", httpCode = code)
        }
    } catch (t: Throwable) {
        ApiResult(ok = false, message = "Gemini test failed: ${t.message ?: t.javaClass.simpleName}")
    } finally {
        try {
            conn?.disconnect()
        } catch (_: Throwable) {
        }
    }
}

private fun testGitHubToken(token: String): ApiResult {
    val safeToken = token.trim()
    if (safeToken.isEmpty()) {
        return ApiResult(ok = false, message = "Enter a GitHub Token (PAT) first.")
    }
    var conn: HttpURLConnection? = null
    return try {
        val url = URL("https://api.github.com/user")
        conn = (url.openConnection() as? HttpURLConnection)
            ?: return ApiResult(ok = false, message = "Unable to open HTTP connection.")
        conn.requestMethod = "GET"
        conn.connectTimeout = 15_000
        conn.readTimeout = 20_000
        conn.setRequestProperty("Authorization", "Bearer $safeToken")
        conn.setRequestProperty("Accept", "application/vnd.github+json")
        conn.setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
        conn.setRequestProperty("User-Agent", "Minx-AI-Studio-Android")

        val code = conn.responseCode
        val body = readStreamSafely(if (code in 200..299) conn.inputStream else conn.errorStream)

        if (code in 200..299) {
            val login = JSONObject(body).optString("login", "unknown")
            ApiResult(ok = true, message = "GitHub token valid for @$login.", httpCode = code)
        } else {
            val apiMessage = extractJsonErrorMessage(body)
            val detail = if (apiMessage.isNotBlank()) apiMessage else "HTTP $code"
            ApiResult(ok = false, message = "GitHub check failed ($code): $detail", httpCode = code)
        }
    } catch (t: Throwable) {
        ApiResult(ok = false, message = "GitHub test failed: ${t.message ?: t.javaClass.simpleName}")
    } finally {
        try {
            conn?.disconnect()
        } catch (_: Throwable) {
        }
    }
}

private fun extractJsonErrorMessage(body: String): String {
    if (body.isBlank()) return ""
    return try {
        val root = JSONObject(body)
        val errorObj = root.optJSONObject("error")
        when {
            errorObj != null -> errorObj.optString("message", "")
            else -> root.optString("message", "")
        }
    } catch (_: Throwable) {
        body.take(180)
    }
}

private fun parseGeminiText(body: String): String {
    return try {
        val root = JSONObject(body)
        val candidates = root.optJSONArray("candidates")
        if (candidates == null || candidates.length() == 0) {
            val blockReason = root.optJSONObject("promptFeedback")?.optString("blockReason", "").orEmpty()
            return if (blockReason.isNotBlank()) "Blocked by safety filter: $blockReason" else ""
        }
        val parts = candidates.optJSONObject(0)
            ?.optJSONObject("content")
            ?.optJSONArray("parts") ?: return ""
        val sb = StringBuilder()
        for (i in 0 until parts.length()) {
            val text = parts.optJSONObject(i)?.optString("text", "").orEmpty()
            if (text.isNotEmpty()) {
                if (sb.isNotEmpty()) sb.append("\n")
                sb.append(text)
            }
        }
        sb.toString().trim()
    } catch (_: Throwable) {
        ""
    }
}

class MainActivity : ComponentActivity() {

    private val crashScreenShown = AtomicBoolean(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        installCrashHandler()
        super.onCreate(savedInstanceState)
        try {
            setContent {
                MaterialTheme(colorScheme = StudioDarkColorScheme) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = StudioColors.Background
                    ) {
                        MinxAIStudioApp()
                    }
                }
            }
        } catch (t: Throwable) {
            Log.e(TAG, "Startup crash captured in onCreate", t)
            showCrashScreen(t)
        }
    }

    private fun installCrashHandler() {
        try {
            Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
                Log.e(TAG, "Uncaught exception on thread ${thread.name}", throwable)
                try {
                    runOnUiThread {
                        showCrashScreen(throwable)
                    }
                } catch (_: Throwable) {
                }
            }
        } catch (t: Throwable) {
            Log.e(TAG, "Failed to install crash handler", t)
        }
    }

    private fun showCrashScreen(throwable: Throwable) {
        if (isFinishing || isDestroyed) return
        if (!crashScreenShown.compareAndSet(false, true)) return

        try {
            val stack = Log.getStackTraceString(throwable).ifBlank {
                throwable.message ?: throwable.toString()
            }
            val reportText = buildString {
                appendLine("Minx AI Studio caught an unexpected error.")
                appendLine("Device: ${Build.MANUFACTURER} ${Build.MODEL}")
                appendLine("Android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
                appendLine("Error: ${throwable.javaClass.name}: ${throwable.message.orEmpty()}")
                appendLine()
                append(stack.take(4000))
            }

            val density = resources.displayMetrics.density
            fun dp(value: Int): Int = (value * density).toInt()

            val root = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setBackgroundColor(AndroidColor.rgb(7, 11, 20))
                setPadding(dp(20), dp(42), dp(20), dp(24))
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            }

            val titleView = TextView(this).apply {
                text = "Recovery Mode"
                textSize = 22f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(AndroidColor.rgb(251, 113, 133))
            }
            root.addView(titleView)

            val subtitleView = TextView(this).apply {
                text = "An error occurred, but the app stayed open so you can inspect or copy the details below."
                textSize = 14f
                setTextColor(AndroidColor.rgb(203, 213, 225))
                setPadding(0, dp(8), 0, dp(14))
            }
            root.addView(subtitleView)

            val buttonRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(0, 0, 0, dp(12))
            }

            val copyButton = AndroidButton(this).apply {
                text = "Copy Error"
                setOnClickListener {
                    val copied = copyTextToClipboard(this@MainActivity, "Minx Crash Report", reportText)
                    Toast.makeText(
                        this@MainActivity,
                        if (copied) "Error copied to clipboard" else "Unable to copy",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            buttonRow.addView(copyButton)

            val restartButton = AndroidButton(this).apply {
                text = "Restart App"
                setOnClickListener {
                    try {
                        val launchIntent = packageManager.getLaunchIntentForPackage(packageName)?.apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                        }
                        if (launchIntent != null) {
                            startActivity(launchIntent)
                        }
                        finish()
                    } catch (_: Throwable) {
                    }
                }
            }
            val restartLp = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                leftMargin = dp(10)
            }
            buttonRow.addView(restartButton, restartLp)
            root.addView(buttonRow)

            val scrollView = ScrollView(this).apply {
                setBackgroundColor(AndroidColor.rgb(5, 8, 16))
                setPadding(dp(12), dp(12), dp(12), dp(12))
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    0,
                    1f
                )
            }

            val traceView = TextView(this).apply {
                text = reportText
                textSize = 12f
                typeface = Typeface.MONOSPACE
                setTextColor(AndroidColor.rgb(226, 232, 240))
                setTextIsSelectable(true)
            }
            scrollView.addView(traceView)
            root.addView(scrollView)

            setContentView(root)
        } catch (nested: Throwable) {
            Log.e(TAG, "Failed to render crash screen", nested)
        }
    }
}

@Composable
private fun MinxAIStudioApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var selectedTab by remember { mutableStateOf(AppTab.BUILD) }
    var settings by remember { mutableStateOf(StoredSettings()) }
    var settingsLoaded by remember { mutableStateOf(false) }

    var promptInput by remember { mutableStateOf("") }
    var buildOutput by remember { mutableStateOf("") }
    var buildError by remember { mutableStateOf("") }
    var isBuilding by remember { mutableStateOf(false) }

    var geminiKeyDraft by remember { mutableStateOf("") }
    var githubTokenDraft by remember { mutableStateOf("") }
    var modelDraft by remember { mutableStateOf(DEFAULT_GEMINI_MODEL) }
    var isTestingGemini by remember { mutableStateOf(false) }
    var isTestingGitHub by remember { mutableStateOf(false) }

    val projects = remember { mutableStateListOf<ProjectRecord>() }
    val logs = remember { mutableStateListOf<LogEntry>() }

    fun addLog(level: LogLevel, message: String) {
        try {
            val entry = LogEntry(
                id = logIdGenerator.getAndIncrement(),
                timestamp = currentTimeShort(),
                level = level,
                message = message
            )
            logs.add(0, entry)
            if (logs.size > MAX_LOG_ENTRIES) {
                logs.removeAt(logs.lastIndex)
            }
        } catch (_: Throwable) {
        }
    }

    fun showToastMessage(message: String) {
        scope.launch {
            try {
                snackbarHostState.showSnackbar(message)
            } catch (_: Throwable) {
            }
        }
    }

    LaunchedEffect(Unit) {
        addLog(LogLevel.INFO, "Minx AI Studio started safely.")
        val loadedSettings = withContext(Dispatchers.IO) {
            loadSettingsSafely(context)
        }
        val loadedProjects = withContext(Dispatchers.IO) {
            loadProjectsSafely(context)
        }
        settings = loadedSettings
        geminiKeyDraft = loadedSettings.geminiApiKey
        githubTokenDraft = loadedSettings.githubToken
        modelDraft = loadedSettings.geminiModel
        projects.clear()
        projects.addAll(loadedProjects)
        settingsLoaded = true
        addLog(
            level = LogLevel.OK,
            message = "Loaded settings (Gemini: ${if (loadedSettings.geminiApiKey.isNotBlank()) "configured" else "not set"}, GitHub: ${if (loadedSettings.githubToken.isNotBlank()) "configured" else "not set"}, Projects: ${loadedProjects.size})."
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = StudioColors.Background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            Surface(
                color = StudioColors.Surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(StudioColors.SurfaceElevated)
                                .border(1.dp, StudioColors.Primary, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "M",
                                color = StudioColors.Primary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Minx AI Studio",
                                color = StudioColors.TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp
                            )
                            Text(
                                text = "Gemini Engine • ${settings.geminiModel}",
                                color = StudioColors.TextSecondary,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    val ready = settings.geminiApiKey.isNotBlank()
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                if (ready) Color(0xFF0B2F26) else Color(0xFF332609)
                            )
                            .border(
                                1.dp,
                                if (ready) StudioColors.Success else StudioColors.Warning,
                                RoundedCornerShape(20.dp)
                            )
                            .clickable { selectedTab = AppTab.SETTINGS }
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (ready) "Key Ready" else "Setup Key",
                            color = if (ready) StudioColors.Success else StudioColors.Warning,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = StudioColors.Surface,
                contentColor = StudioColors.TextPrimary
            ) {
                AppTab.values().forEach { tab ->
                    val isSelected = selectedTab == tab
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { selectedTab = tab },
                        icon = {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) StudioColors.Primary else StudioColors.SurfaceElevated
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = tab.badge,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) StudioColors.OnPrimary else StudioColors.TextSecondary
                                )
                            }
                        },
                        label = {
                            Text(
                                text = tab.label,
                                fontSize = 12.sp,
                                maxLines = 1
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = StudioColors.OnPrimary,
                            selectedTextColor = StudioColors.Primary,
                            unselectedIconColor = StudioColors.TextSecondary,
                            unselectedTextColor = StudioColors.TextSecondary,
                            indicatorColor = Color(0xFF132E3C)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(StudioColors.Background)
        ) {
            when (selectedTab) {
                AppTab.BUILD -> BuildTabScreen(
                    promptInput = promptInput,
                    onPromptChange = { promptInput = it },
                    buildOutput = buildOutput,
                    buildError = buildError,
                    isBuilding = isBuilding,
                    hasApiKey = settings.geminiApiKey.isNotBlank(),
                    selectedModel = settings.geminiModel,
                    onGoToSettings = { selectedTab = AppTab.SETTINGS },
                    onClearOutput = {
                        buildOutput = ""
                        buildError = ""
                    },
                    onCopyOutput = {
                        val ok = copyTextToClipboard(context, "Gemini Output", buildOutput)
                        showToastMessage(if (ok) "Output copied" else "Failed to copy")
                    },
                    onBuildClick = {
                        val trimmedPrompt = promptInput.trim()
                        if (trimmedPrompt.isEmpty()) {
                            buildError = "Enter a build prompt first."
                            addLog(LogLevel.WARN, "Build skipped: prompt is empty.")
                            showToastMessage("Enter a prompt first")
                            return@BuildTabScreen
                        }
                        val activeKey = settings.geminiApiKey.trim()
                        if (activeKey.isEmpty()) {
                            buildError = "No Gemini API key saved. Open Settings to add your key."
                            addLog(LogLevel.WARN, "Build blocked: Gemini API key is not configured.")
                            showToastMessage("Add Gemini API Key in Settings")
                            return@BuildTabScreen
                        }
                        if (isBuilding) return@BuildTabScreen

                        val activeModel = sanitizeModel(settings.geminiModel)
                        isBuilding = true
                        buildError = ""
                        addLog(LogLevel.INFO, "Sending prompt to Gemini ($activeModel)...")

                        scope.launch {
                            val result = withContext(Dispatchers.IO) {
                                callGeminiGenerate(
                                    apiKey = activeKey,
                                    model = activeModel,
                                    prompt = trimmedPrompt
                                )
                            }
                            isBuilding = false
                            if (result.ok) {
                                buildOutput = result.message
                                buildError = ""
                                addLog(LogLevel.OK, "Gemini build complete (${result.message.length} chars).")

                                val title = trimmedPrompt
                                    .lineSequence()
                                    .firstOrNull()
                                    .orEmpty()
                                    .take(48)
                                    .ifBlank { "Gemini Build" }
                                val record = ProjectRecord(
                                    id = UUID.randomUUID().toString(),
                                    title = title,
                                    prompt = trimmedPrompt,
                                    output = result.message,
                                    model = activeModel,
                                    createdAt = currentDateTime()
                                )
                                projects.add(0, record)
                                val saved = withContext(Dispatchers.IO) {
                                    saveProjectsSafely(context, projects.toList())
                                }
                                if (saved) {
                                    addLog(LogLevel.OK, "Saved project: $title")
                                    showToastMessage("Build complete & saved to Projects")
                                } else {
                                    addLog(LogLevel.WARN, "Build succeeded, but failed to persist project.")
                                    showToastMessage("Build complete (save failed)")
                                }
                            } else {
                                buildError = result.message
                                addLog(LogLevel.ERR, result.message)
                                showToastMessage("Build failed — check Live console")
                            }
                        }
                    }
                )

                AppTab.PROJECTS -> ProjectsTabScreen(
                    projects = projects,
                    onGoToBuild = { selectedTab = AppTab.BUILD },
                    onLoadPrompt = { prompt ->
                        promptInput = prompt
                        selectedTab = AppTab.BUILD
                        showToastMessage("Prompt loaded in Build")
                    },
                    onCopyOutput = { output ->
                        val ok = copyTextToClipboard(context, "Project Output", output)
                        showToastMessage(if (ok) "Project output copied" else "Failed to copy")
                    },
                    onDeleteProject = { projectId ->
                        val index = projects.indexOfFirst { it.id == projectId }
                        if (index >= 0) {
                            val removed = projects.removeAt(index)
                            scope.launch {
                                val saved = withContext(Dispatchers.IO) {
                                    saveProjectsSafely(context, projects.toList())
                                }
                                addLog(
                                    if (saved) LogLevel.INFO else LogLevel.WARN,
                                    "Deleted project: ${removed.title}"
                                )
                                showToastMessage(if (saved) "Project deleted" else "Delete save failed")
                            }
                        }
                    },
                    onClearAll = {
                        projects.clear()
                        scope.launch {
                            val saved = withContext(Dispatchers.IO) {
                                saveProjectsSafely(context, emptyList())
                            }
                            addLog(LogLevel.INFO, "Cleared saved projects list.")
                            showToastMessage(if (saved) "All projects cleared" else "Clear failed")
                        }
                    }
                )

                AppTab.LIVE -> LiveConsoleTabScreen(
                    logs = logs,
                    onCopyLogs = {
                        val text = logs.joinToString("\n") { entry ->
                            "[${entry.timestamp}] [${entry.level.tag}] ${entry.message}"
                        }
                        val ok = copyTextToClipboard(context, "Minx Console Logs", text)
                        showToastMessage(if (ok) "Logs copied" else "Failed to copy")
                    },
                    onClearLogs = {
                        logs.clear()
                        addLog(LogLevel.INFO, "Console cleared.")
                    },
                    onAddTestLog = {
                        addLog(LogLevel.INFO, "Diagnostic ping OK on Android ${Build.VERSION.RELEASE}.")
                    }
                )

                AppTab.SETTINGS -> SettingsTabScreen(
                    settingsLoaded = settingsLoaded,
                    geminiKeyDraft = geminiKeyDraft,
                    onGeminiKeyChange = { geminiKeyDraft = it },
                    githubTokenDraft = githubTokenDraft,
                    onGithubTokenChange = { githubTokenDraft = it },
                    modelDraft = modelDraft,
                    onModelChange = { modelDraft = sanitizeModel(it) },
                    savedSettings = settings,
                    isTestingGemini = isTestingGemini,
                    isTestingGitHub = isTestingGitHub,
                    onSave = {
                        val updated = StoredSettings(
                            geminiApiKey = geminiKeyDraft.trim(),
                            githubToken = githubTokenDraft.trim(),
                            geminiModel = sanitizeModel(modelDraft)
                        )
                        scope.launch {
                            val saved = withContext(Dispatchers.IO) {
                                saveSettingsSafely(context, updated)
                            }
                            if (saved) {
                                settings = updated
                                geminiKeyDraft = updated.geminiApiKey
                                githubTokenDraft = updated.githubToken
                                modelDraft = updated.geminiModel
                                addLog(
                                    LogLevel.OK,
                                    "Settings saved (Gemini: ${if (updated.geminiApiKey.isNotBlank()) "set" else "empty"}, GitHub: ${if (updated.githubToken.isNotBlank()) "set" else "empty"}, Model: ${updated.geminiModel})."
                                )
                                showToastMessage("Settings saved safely")
                            } else {
                                addLog(LogLevel.ERR, "Failed to save settings to SharedPreferences.")
                                showToastMessage("Could not save settings")
                            }
                        }
                    },
                    onTestGemini = {
                        if (isTestingGemini) return@SettingsTabScreen
                        val keyToTest = geminiKeyDraft.trim()
                        if (keyToTest.isEmpty()) {
                            showToastMessage("Enter a Gemini API key first")
                            return@SettingsTabScreen
                        }
                        isTestingGemini = true
                        addLog(LogLevel.INFO, "Testing Gemini API key...")
                        scope.launch {
                            val result = withContext(Dispatchers.IO) {
                                testGeminiKey(keyToTest)
                            }
                            isTestingGemini = false
                            addLog(if (result.ok) LogLevel.OK else LogLevel.ERR, result.message)
                            showToastMessage(result.message)
                        }
                    },
                    onTestGitHub = {
                        if (isTestingGitHub) return@SettingsTabScreen
                        val tokenToTest = githubTokenDraft.trim()
                        if (tokenToTest.isEmpty()) {
                            showToastMessage("Enter a GitHub Token first")
                            return@SettingsTabScreen
                        }
                        isTestingGitHub = true
                        addLog(LogLevel.INFO, "Testing GitHub Token...")
                        scope.launch {
                            val result = withContext(Dispatchers.IO) {
                                testGitHubToken(tokenToTest)
                            }
                            isTestingGitHub = false
                            addLog(if (result.ok) LogLevel.OK else LogLevel.ERR, result.message)
                            showToastMessage(result.message)
                        }
                    },
                    onClearCredentials = {
                        scope.launch {
                            val cleared = withContext(Dispatchers.IO) {
                                clearCredentialsSafely(context)
                            }
                            if (cleared) {
                                geminiKeyDraft = ""
                                githubTokenDraft = ""
                                settings = settings.copy(geminiApiKey = "", githubToken = "")
                                addLog(LogLevel.WARN, "Saved API key and GitHub token cleared.")
                                showToastMessage("Credentials cleared")
                            } else {
                                addLog(LogLevel.ERR, "Failed to clear credentials.")
                                showToastMessage("Failed to clear credentials")
                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun BuildTabScreen(
    promptInput: String,
    onPromptChange: (String) -> Unit,
    buildOutput: String,
    buildError: String,
    isBuilding: Boolean,
    hasApiKey: Boolean,
    selectedModel: String,
    onGoToSettings: () -> Unit,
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
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = StudioColors.Surface),
            border = BorderStroke(1.dp, StudioColors.Border)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "Gemini Builder",
                    color = StudioColors.TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Connected to Google Gemini ($selectedModel). Generated results are saved automatically to Projects.",
                    color = StudioColors.TextSecondary,
                    fontSize = 13.sp
                )
                if (!hasApiKey) {
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onGoToSettings,
                        border = BorderStroke(1.dp, StudioColors.Warning)
                    ) {
                        Text(
                            text = "Add Gemini API Key in Settings",
                            color = StudioColors.Warning
                        )
                    }
                }
            }
        }

        OutlinedTextField(
            value = promptInput,
            onValueChange = onPromptChange,
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp),
            label = { Text("Build Prompt") },
            placeholder = { Text("Describe the screen, code, or feature you want Gemini to build...") }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onBuildClick,
                enabled = !isBuilding,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = StudioColors.Primary,
                    contentColor = StudioColors.OnPrimary
                )
            ) {
                if (isBuilding) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = StudioColors.OnPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Building...")
                } else {
                    Text("Build with Gemini", fontWeight = FontWeight.Bold)
                }
            }

            OutlinedButton(
                onClick = {
                    onPromptChange("")
                    onClearOutput()
                },
                enabled = !isBuilding,
                border = BorderStroke(1.dp, StudioColors.Border)
            ) {
                Text("Clear", color = StudioColors.TextSecondary)
            }
        }

        if (buildError.isNotBlank()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF2B121B)),
                border = BorderStroke(1.dp, StudioColors.Error)
            ) {
                Text(
                    text = buildError,
                    color = StudioColors.Error,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        if (buildOutput.isNotBlank()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = StudioColors.Terminal),
                border = BorderStroke(1.dp, StudioColors.Border)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Output",
                            color = StudioColors.Success,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                        TextButton(onClick = onCopyOutput) {
                            Text("Copy", color = StudioColors.Primary)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(StudioColors.Border)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SelectionContainer {
                        Text(
                            text = buildOutput,
                            color = StudioColors.TextPrimary,
                            fontSize = 13.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProjectsTabScreen(
    projects: List<ProjectRecord>,
    onGoToBuild: () -> Unit,
    onLoadPrompt: (String) -> Unit,
    onCopyOutput: (String) -> Unit,
    onDeleteProject: (String) -> Unit,
    onClearAll: () -> Unit
) {
    var expandedId by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Saved Projects",
                    color = StudioColors.TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
                Text(
                    text = "${projects.size} saved on device",
                    color = StudioColors.TextSecondary,
                    fontSize = 12.sp
                )
            }
            if (projects.isNotEmpty()) {
                TextButton(onClick = onClearAll) {
                    Text("Clear All", color = StudioColors.Error)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (projects.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = StudioColors.Surface),
                border = BorderStroke(1.dp, StudioColors.Border)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "No saved projects yet",
                        color = StudioColors.TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "Run a Gemini build in the Build tab and it will be saved here automatically.",
                        color = StudioColors.TextSecondary,
                        fontSize = 13.sp
                    )
                    Button(
                        onClick = onGoToBuild,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StudioColors.Primary,
                            contentColor = StudioColors.OnPrimary
                        )
                    ) {
                        Text("Open Build Tab", fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 12.dp)
            ) {
                items(items = projects, key = { it.id }) { project ->
                    val isExpanded = expandedId == project.id
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = StudioColors.Surface),
                        border = BorderStroke(1.dp, StudioColors.Border)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = project.title,
                                color = StudioColors.TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${project.model} • ${project.createdAt}",
                                color = StudioColors.Primary,
                                fontSize = 11.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            SelectionContainer {
                                Text(
                                    text = if (isExpanded) project.output else project.output.take(200),
                                    color = StudioColors.TextSecondary,
                                    fontSize = 12.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                TextButton(
                                    onClick = {
                                        expandedId = if (isExpanded) "" else project.id
                                    }
                                ) {
                                    Text(
                                        text = if (isExpanded) "Collapse" else "Expand",
                                        color = StudioColors.Primary
                                    )
                                }
                                TextButton(onClick = { onCopyOutput(project.output) }) {
                                    Text("Copy", color = StudioColors.TextPrimary)
                                }
                                TextButton(onClick = { onLoadPrompt(project.prompt) }) {
                                    Text("Reuse Prompt", color = StudioColors.Success)
                                }
                                TextButton(onClick = { onDeleteProject(project.id) }) {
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
private fun LiveConsoleTabScreen(
    logs: List<LogEntry>,
    onCopyLogs: () -> Unit,
    onClearLogs: () -> Unit,
    onAddTestLog: () -> Unit
) {
    var filterLevel by remember { mutableStateOf<LogLevel?>(null) }
    val filteredLogs = if (filterLevel == null) {
        logs
    } else {
        logs.filter { it.level == filterLevel }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Live Console",
                color = StudioColors.TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = onAddTestLog) {
                    Text("Ping", color = StudioColors.Primary)
                }
                TextButton(onClick = onCopyLogs) {
                    Text("Copy", color = StudioColors.TextPrimary)
                }
                TextButton(onClick = onClearLogs) {
                    Text("Clear", color = StudioColors.Warning)
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChipButton(
                label = "All (${logs.size})",
                selected = filterLevel == null,
                onClick = { filterLevel = null }
            )
            LogLevel.values().forEach { level ->
                val count = logs.count { it.level == level }
                FilterChipButton(
                    label = "${level.tag} ($count)",
                    selected = filterLevel == level,
                    onClick = { filterLevel = level }
                )
            }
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
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No log entries matching this filter.",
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
                        SelectionContainer {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "[${entry.timestamp}] ",
                                    color = StudioColors.TextSecondary,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp
                                )
                                Text(
                                    text = "${entry.level.tag} ",
                                    color = entry.level.color,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                                Text(
                                    text = entry.message,
                                    color = StudioColors.TextPrimary,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp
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
private fun FilterChipButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    if (selected) {
        Button(
            onClick = onClick,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = StudioColors.Primary,
                contentColor = StudioColors.OnPrimary
            )
        ) {
            Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            border = BorderStroke(1.dp, StudioColors.Border)
        ) {
            Text(text = label, fontSize = 12.sp, color = StudioColors.TextSecondary)
        }
    }
}

@Composable
private fun SettingsTabScreen(
    settingsLoaded: Boolean,
    geminiKeyDraft: String,
    onGeminiKeyChange: (String) -> Unit,
    githubTokenDraft: String,
    onGithubTokenChange: (String) -> Unit,
    modelDraft: String,
    onModelChange: (String) -> Unit,
    savedSettings: StoredSettings,
    isTestingGemini: Boolean,
    isTestingGitHub: Boolean,
    onSave: () -> Unit,
    onTestGemini: () -> Unit,
    onTestGitHub: () -> Unit,
    onClearCredentials: () -> Unit
) {
    var showGeminiKey by remember { mutableStateOf(false) }
    var showGithubToken by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = StudioColors.Surface),
            border = BorderStroke(1.dp, StudioColors.Border)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Credentials",
                    color = StudioColors.TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    text = if (settingsLoaded) {
                        "Keys are stored locally in SharedPreferences when you press Save."
                    } else {
                        "Loading saved settings..."
                    },
                    color = StudioColors.TextSecondary,
                    fontSize = 12.sp
                )

                OutlinedTextField(
                    value = geminiKeyDraft,
                    onValueChange = onGeminiKeyChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Gemini API Key") },
                    placeholder = { Text("AIza...") },
                    visualTransformation = if (showGeminiKey) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    trailingIcon = {
                        TextButton(onClick = { showGeminiKey = !showGeminiKey }) {
                            Text(
                                text = if (showGeminiKey) "Hide" else "Show",
                                color = StudioColors.Primary,
                                fontSize = 12.sp
                            )
                        }
                    }
                )

                OutlinedTextField(
                    value = githubTokenDraft,
                    onValueChange = onGithubTokenChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("GitHub Token (PAT)") },
                    placeholder = { Text("ghp_... or github_pat_...") },
                    visualTransformation = if (showGithubToken) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    trailingIcon = {
                        TextButton(onClick = { showGithubToken = !showGithubToken }) {
                            Text(
                                text = if (showGithubToken) "Hide" else "Show",
                                color = StudioColors.Primary,
                                fontSize = 12.sp
                            )
                        }
                    }
                )

                Text(
                    text = "Gemini Model",
                    color = StudioColors.TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AVAILABLE_GEMINI_MODELS.forEach { model ->
                        FilterChipButton(
                            label = model,
                            selected = modelDraft == model,
                            onClick = { onModelChange(model) }
                        )
                    }
                }

                Button(
                    onClick = onSave,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StudioColors.Primary,
                        contentColor = StudioColors.OnPrimary
                    )
                ) {
                    Text("Save Settings", fontWeight = FontWeight.Bold)
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = StudioColors.Surface),
            border = BorderStroke(1.dp, StudioColors.Border)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Connection Tests",
                    color = StudioColors.TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onTestGemini,
                        enabled = !isTestingGemini,
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, StudioColors.Primary)
                    ) {
                        Text(
                            text = if (isTestingGemini) "Testing..." else "Test Gemini",
                            color = StudioColors.Primary
                        )
                    }
                    OutlinedButton(
                        onClick = onTestGitHub,
                        enabled = !isTestingGitHub,
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, StudioColors.Secondary)
                    ) {
                        Text(
                            text = if (isTestingGitHub) "Testing..." else "Test GitHub",
                            color = StudioColors.Secondary
                        )
                    }
                }
                TextButton(onClick = onClearCredentials) {
                    Text("Clear Saved Credentials", color = StudioColors.Error)
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = StudioColors.Surface),
            border = BorderStroke(1.dp, StudioColors.Border)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Diagnostics",
                    color = StudioColors.TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Text(
                    text = "Package: com.minxaistudio.app",
                    color = StudioColors.TextSecondary,
                    fontSize = 12.sp
                )
                Text(
                    text = "Android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
                    color = StudioColors.TextSecondary,
                    fontSize = 12.sp
                )
                Text(
                    text = "Saved Gemini Key: ${if (savedSettings.geminiApiKey.isNotBlank()) "Configured" else "Not set"}",
                    color = if (savedSettings.geminiApiKey.isNotBlank()) StudioColors.Success else StudioColors.Warning,
                    fontSize = 12.sp
                )
                Text(
                    text = "Saved GitHub Token: ${if (savedSettings.githubToken.isNotBlank()) "Configured" else "Not set"}",
                    color = if (savedSettings.githubToken.isNotBlank()) StudioColors.Success else StudioColors.TextSecondary,
                    fontSize = 12.sp
                )
                Text(
                    text = "Active Model: ${savedSettings.geminiModel}",
                    color = StudioColors.TextSecondary,
                    fontSize = 12.sp
                )
            }
        }
    }
}
