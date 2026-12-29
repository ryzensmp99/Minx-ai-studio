package com.minxaistudio.app

import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class GenerationOutcome(
    val success: Boolean,
    val project: SavedProject? = null,
    val modelUsed: String = "",
    val attemptedModels: List<String> = emptyList(),
    val errorMessage: String = ""
)

data class ApiCheckResult(
    val success: Boolean,
    val message: String,
    val detail: String = ""
)

data class ModelDiscoveryResult(
    val success: Boolean,
    val models: List<String> = emptyList(),
    val message: String = ""
)

data class GitHubPushResult(
    val success: Boolean,
    val repoUrl: String = "",
    val message: String = ""
)

object GeminiClient {

    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta"
    private const val CONNECT_TIMEOUT_MS = 15_000
    private const val DEFAULT_READ_TIMEOUT_MS = 20 * 60_000

    private data class AttemptResult(
        val ok: Boolean,
        val text: String? = null,
        val errorMessage: String = "",
        val retryable: Boolean = true
    )

    suspend fun generateProject(
        config: BuildConfigState,
        settings: StudioSettingsState,
        onLog: (LogLevel, String) -> Unit,
        onModelChanged: (String) -> Unit
    ): GenerationOutcome = withContext(Dispatchers.IO) {
        val apiKey = settings.geminiApiKey.trim()
        if (apiKey.isEmpty()) {
            return@withContext GenerationOutcome(
                success = false,
                errorMessage = "Gemini API key is empty. Add it in the Settings tab first."
            )
        }

        val chain = GeminiModels.buildFallbackChain(
            selectedModel = settings.defaultModel,
            smartFallbackEnabled = settings.smartFallbackEnabled,
            extraModels = settings.extraModels
        )

        val timeoutMinutes = settings.requestTimeoutMinutes.coerceIn(1, 120)
        val timeoutMs = timeoutMinutes * 60_000

        val fullPrompt = buildGenerationPrompt(config)
        val attempted = mutableListOf<String>()
        val errors = mutableListOf<String>()

        onLog(
            LogLevel.INFO,
            "Build queue ready | Mode: ${config.mode.title} | Smart Fallback: ${if (settings.smartFallbackEnabled) "ON" else "OFF"} | Timeout: ${timeoutMinutes}m/model"
        )
        onLog(LogLevel.INFO, "Priority chain (${chain.size}): ${chain.joinToString(" -> ")}")

        for ((index, model) in chain.withIndex()) {
            attempted.add(model)
            onModelChanged(model)
            onLog(LogLevel.MODEL, "Attempt ${index + 1}/${chain.size}: Calling $model (timeout ${timeoutMinutes}m)...")

            val attempt = callGenerateContent(
                apiKey = apiKey,
                model = model,
                prompt = fullPrompt,
                readTimeoutMs = timeoutMs
            )
            if (attempt.ok && !attempt.text.isNullOrBlank()) {
                onLog(LogLevel.SUCCESS, "$model responded successfully (${attempt.text.length} chars)")
                val parsed = parseProjectOutput(rawText = attempt.text, config = config, modelUsed = model)
                onLog(
                    LogLevel.SUCCESS,
                    "Generated ${parsed.files.size} file(s) for '${parsed.name}' using $model"
                )
                return@withContext GenerationOutcome(
                    success = true,
                    project = parsed,
                    modelUsed = model,
                    attemptedModels = attempted
                )
            }

            val reason = attempt.errorMessage.ifBlank { "Empty response" }
            errors.add("$model: $reason")

            if (!attempt.retryable) {
                onLog(LogLevel.ERROR, "Fatal error on $model (stopping fallback): $reason")
                return@withContext GenerationOutcome(
                    success = false,
                    attemptedModels = attempted,
                    errorMessage = reason
                )
            }

            if (index < chain.lastIndex && settings.smartFallbackEnabled) {
                val nextModel = chain[index + 1]
                onLog(LogLevel.FALLBACK, "$model failed ($reason). Auto-switching to $nextModel (${timeoutMinutes}m timeout)...")
            } else {
                onLog(LogLevel.ERROR, "$model failed ($reason). No more fallback models.")
            }
        }

        GenerationOutcome(
            success = false,
            attemptedModels = attempted,
            errorMessage = "All ${attempted.size} model(s) failed. Last error: ${errors.lastOrNull().orEmpty()}"
        )
    }

    suspend fun checkApiKey(apiKey: String): ApiCheckResult = withContext(Dispatchers.IO) {
        val cleanKey = apiKey.trim()
        if (cleanKey.isEmpty()) {
            return@withContext ApiCheckResult(
                success = false,
                message = "API key is empty"
            )
        }
        try {
            val encodedKey = URLEncoder.encode(cleanKey, "UTF-8")
            val conn = (URL("$BASE_URL/models?key=$encodedKey").openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = 20_000
            }
            val code = conn.responseCode
            val body = readStream(if (code in 200..299) conn.inputStream else conn.errorStream)
            conn.disconnect()
            if (code in 200..299) {
                val modelsArr = JSONObject(body).optJSONArray("models") ?: JSONArray()
                ApiCheckResult(
                    success = true,
                    message = "Gemini API key is valid",
                    detail = "${modelsArr.length()} model(s) visible | Default: ${GeminiModels.DEFAULT_MODEL}"
                )
            } else {
                ApiCheckResult(
                    success = false,
                    message = "HTTP $code: ${extractApiError(body)}"
                )
            }
        } catch (t: Throwable) {
            ApiCheckResult(
                success = false,
                message = t.message ?: "Network error"
            )
        }
    }

    suspend fun discoverModels(apiKey: String): ModelDiscoveryResult = withContext(Dispatchers.IO) {
        val cleanKey = apiKey.trim()
        if (cleanKey.isEmpty()) {
            return@withContext ModelDiscoveryResult(
                success = false,
                message = "Add a Gemini API key first."
            )
        }
        try {
            val encodedKey = URLEncoder.encode(cleanKey, "UTF-8")
            val conn = (URL("$BASE_URL/models?key=$encodedKey").openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = 25_000
            }
            val code = conn.responseCode
            val body = readStream(if (code in 200..299) conn.inputStream else conn.errorStream)
            conn.disconnect()

            if (code !in 200..299) {
                return@withContext ModelDiscoveryResult(
                    success = false,
                    message = "HTTP $code: ${extractApiError(body)}"
                )
            }

            val discovered = mutableListOf<String>()
            val modelsArr = JSONObject(body).optJSONArray("models") ?: JSONArray()
            for (i in 0 until modelsArr.length()) {
                val obj = modelsArr.optJSONObject(i) ?: continue
                val rawName = obj.optString("name", "").removePrefix("models/").trim()
                if (!rawName.startsWith("gemini", ignoreCase = true)) continue
                val methods = obj.optJSONArray("supportedGenerationMethods")
                var supportsGenerate = methods == null
                if (methods != null) {
                    for (m in 0 until methods.length()) {
                        if (methods.optString(m) == "generateContent") {
                            supportsGenerate = true
                            break
                        }
                    }
                }
                if (supportsGenerate) discovered.add(rawName)
            }

            val ordered = GeminiModels.buildOrderedList(discovered)
            ModelDiscoveryResult(
                success = true,
                models = ordered,
                message = "Discovered ${discovered.size} Gemini model(s). Priority chain locked to ${GeminiModels.PRIORITY_MODELS.size} default model(s)."
            )
        } catch (t: Throwable) {
            ModelDiscoveryResult(
                success = false,
                message = t.message ?: "Model discovery failed"
            )
        }
    }

    suspend fun pushProjectToGitHub(
        project: SavedProject,
        token: String,
        ownerHint: String,
        onLog: (LogLevel, String) -> Unit
    ): GitHubPushResult = withContext(Dispatchers.IO) {
        val cleanToken = token.trim()
        if (cleanToken.isEmpty()) {
            return@withContext GitHubPushResult(
                success = false,
                message = "GitHub Personal Access Token is empty."
            )
        }
        try {
            onLog(LogLevel.INFO, "Verifying GitHub token...")
            val userConn = (URL("https://api.github.com/user").openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("Authorization", "Bearer $cleanToken")
                setRequestProperty("Accept", "application/vnd.github+json")
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = 20_000
            }
            val userCode = userConn.responseCode
            val userBody = readStream(if (userCode in 200..299) userConn.inputStream else userConn.errorStream)
            userConn.disconnect()
            if (userCode !in 200..299) {
                return@withContext GitHubPushResult(
                    success = false,
                    message = "GitHub auth failed (HTTP $userCode): ${extractApiError(userBody)}"
                )
            }

            val login = JSONObject(userBody).optString("login", "").ifBlank { ownerHint.trim() }
            val repoName = sanitizeRepoName(project.name)
            onLog(LogLevel.INFO, "Preparing repository $login/$repoName...")

            val createPayload = JSONObject().apply {
                put("name", repoName)
                put("description", project.summary.ifBlank { "Generated by Minx AI Studio" })
                put("private", false)
                put("auto_init", true)
            }
            val createConn = (URL("https://api.github.com/user/repos").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                setRequestProperty("Authorization", "Bearer $cleanToken")
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("Content-Type", "application/json")
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = 25_000
                outputStream.use { it.write(createPayload.toString().toByteArray(Charsets.UTF_8)) }
            }
            val createCode = createConn.responseCode
            val createBody = readStream(if (createCode in 200..299) createConn.inputStream else createConn.errorStream)
            createConn.disconnect()
            if (createCode !in 200..299 && createCode != 422) {
                return@withContext GitHubPushResult(
                    success = false,
                    message = "Repo create failed (HTTP $createCode): ${extractApiError(createBody)}"
                )
            }

            val encodedOwner = URLEncoder.encode(login, "UTF-8")
            val encodedRepo = URLEncoder.encode(repoName, "UTF-8")
            for (file in project.files) {
                val cleanPath = file.path.trim().trimStart('/')
                if (cleanPath.isEmpty()) continue
                val encodedContent = Base64.encodeToString(file.content.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
                val filePayload = JSONObject().apply {
                    put("message", "Add $cleanPath via Minx AI Studio")
                    put("content", encodedContent)
                }
                val putUrl = "https://api.github.com/repos/$encodedOwner/$encodedRepo/contents/$cleanPath"
                val putConn = (URL(putUrl).openConnection() as HttpURLConnection).apply {
                    requestMethod = "PUT"
                    doOutput = true
                    setRequestProperty("Authorization", "Bearer $cleanToken")
                    setRequestProperty("Accept", "application/vnd.github+json")
                    setRequestProperty("Content-Type", "application/json")
                    connectTimeout = CONNECT_TIMEOUT_MS
                    readTimeout = 25_000
                    outputStream.use { it.write(filePayload.toString().toByteArray(Charsets.UTF_8)) }
                }
                val putCode = putConn.responseCode
                if (putCode !in 200..299) {
                    val err = readStream(putConn.errorStream)
                    onLog(LogLevel.WARN, "Skipped $cleanPath (HTTP $putCode): ${extractApiError(err)}")
                }
                putConn.disconnect()
            }

            val repoUrl = "https://github.com/$login/$repoName"
            onLog(LogLevel.SUCCESS, "Pushed project to $repoUrl")
            GitHubPushResult(
                success = true,
                repoUrl = repoUrl,
                message = "Pushed ${project.files.size} file(s) to $login/$repoName"
            )
        } catch (t: Throwable) {
            GitHubPushResult(
                success = false,
                message = t.message ?: "GitHub push failed"
            )
        }
    }

    fun nowTimestamp(): String = currentTimestamp()

    fun createDemoProject(config: BuildConfigState): SavedProject {
        val projectName = config.projectName.trim().ifBlank { "${config.mode.shortLabel}Demo" }
        val file = when (config.mode) {
            BuildMode.PLUGIN -> GeneratedFile(
                path = "src/main/java/com/minx/demo/DemoPlugin.java",
                content = """
                    package com.minx.demo;

                    import org.bukkit.plugin.java.JavaPlugin;

                    public class DemoPlugin extends JavaPlugin {
                        @Override
                        public void onEnable() {
                            getLogger().info("$projectName enabled on ${config.pluginPlatform}");
                        }
                    }
                """.trimIndent()
            )
            BuildMode.MOD -> GeneratedFile(
                path = "src/main/java/com/minx/demo/DemoMod.java",
                content = "// Demo ${config.modLoader} mod for Minecraft ${config.modVersion}\n"
            )
            BuildMode.APP -> GeneratedFile(
                path = "app/src/main/kotlin/Main.kt",
                content = "// Demo ${config.appTarget} (${config.appStack}): $projectName\n"
            )
            BuildMode.SCRIPT -> GeneratedFile(
                path = "install.sh",
                content = "#!/usr/bin/env bash\necho \"Setting up $projectName on ${config.scriptEnv}\"\n"
            )
            BuildMode.LAUNCHER -> GeneratedFile(
                path = "src/main/kotlin/LauncherApp.kt",
                content = "// Demo ${config.launcherEdition} (${config.launcherPlatform}) for MC ${config.launcherVersion}\n"
            )
        }
        return SavedProject(
            name = projectName,
            mode = config.mode,
            summary = "Sample blueprint (${config.summaryLine()})",
            modelUsed = "local-demo",
            createdAt = currentTimestamp(),
            prompt = config.prompt.trim().ifBlank { "Sample project blueprint" },
            files = listOf(file)
        )
    }

    suspend fun testGeminiKey(
        settings: StudioSettingsState,
        onLog: (LogLevel, String) -> Unit
    ): ApiCheckResult {
        onLog(LogLevel.INFO, "Testing Gemini API key...")
        val res = checkApiKey(settings.geminiApiKey)
        onLog(if (res.success) LogLevel.SUCCESS else LogLevel.ERROR, res.message)
        return res
    }

    suspend fun fetchAvailableModels(
        apiKey: String,
        onLog: (LogLevel, String) -> Unit
    ): ModelDiscoveryResult {
        onLog(LogLevel.INFO, "Fetching available Gemini models...")
        val res = discoverModels(apiKey)
        onLog(if (res.success) LogLevel.SUCCESS else LogLevel.ERROR, res.message)
        return res
    }

    suspend fun verifyGitHubToken(
        pat: String,
        onLog: (LogLevel, String) -> Unit
    ): ApiCheckResult = withContext(Dispatchers.IO) {
        val cleanToken = pat.trim()
        if (cleanToken.isEmpty()) {
            val res = ApiCheckResult(false, "GitHub PAT is empty")
            onLog(LogLevel.ERROR, res.message)
            return@withContext res
        }
        try {
            onLog(LogLevel.INFO, "Verifying GitHub token...")
            val conn = (URL("https://api.github.com/user").openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("Authorization", "Bearer $cleanToken")
                setRequestProperty("Accept", "application/vnd.github+json")
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = 20_000
            }
            val code = conn.responseCode
            val body = readStream(if (code in 200..299) conn.inputStream else conn.errorStream)
            conn.disconnect()
            if (code in 200..299) {
                val login = JSONObject(body).optString("login", "")
                val res = ApiCheckResult(true, "GitHub connected: @$login", detail = login)
                onLog(LogLevel.SUCCESS, res.message)
                res
            } else {
                val res = ApiCheckResult(false, "HTTP $code: ${extractApiError(body)}")
                onLog(LogLevel.ERROR, res.message)
                res
            }
        } catch (t: Throwable) {
            val res = ApiCheckResult(false, t.message ?: "GitHub verification failed")
            onLog(LogLevel.ERROR, res.message)
            res
        }
    }

    suspend fun pushProjectToGitHub(
        pat: String,
        project: SavedProject,
        onLog: (LogLevel, String) -> Unit
    ): GitHubPushResult = pushProjectToGitHub(
        project = project,
        token = pat,
        ownerHint = "",
        onLog = onLog
    )

    private fun callGenerateContent(
        apiKey: String,
        model: String,
        prompt: String,
        readTimeoutMs: Int = DEFAULT_READ_TIMEOUT_MS
    ): AttemptResult {
        var conn: HttpURLConnection? = null
        return try {
            val encodedModel = URLEncoder.encode(model.trim().removePrefix("models/"), "UTF-8")
            val encodedKey = URLEncoder.encode(apiKey.trim(), "UTF-8")
            val endpoint = "$BASE_URL/models/$encodedModel:generateContent?key=$encodedKey"

            val partObj = JSONObject().put("text", prompt)
            val contentObj = JSONObject().apply {
                put("role", "user")
                put("parts", JSONArray().put(partObj))
            }
            val payload = JSONObject().apply {
                put("contents", JSONArray().put(contentObj))
                put(
                    "generationConfig",
                    JSONObject().apply {
                        put("temperature", 0.7)
                        put("maxOutputTokens", 8192)
                    }
                )
            }

            conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = readTimeoutMs
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
            }

            val code = conn.responseCode
            val body = readStream(if (code in 200..299) conn.inputStream else conn.errorStream)

            if (code in 200..299) {
                val text = extractGeneratedText(body)
                if (text.isBlank()) {
                    AttemptResult(
                        ok = false,
                        errorMessage = "Empty candidate text returned",
                        retryable = true
                    )
                } else {
                    AttemptResult(ok = true, text = text, retryable = false)
                }
            } else {
                val errMsg = extractApiError(body)
                val retryable = isRetryableError(code, errMsg)
                AttemptResult(
                    ok = false,
                    errorMessage = "HTTP $code: $errMsg",
                    retryable = retryable
                )
            }
        } catch (_: SocketTimeoutException) {
            AttemptResult(
                ok = false,
                errorMessage = "Request timed out after ${readTimeoutMs / 60_000} min",
                retryable = true
            )
        } catch (t: Throwable) {
            AttemptResult(
                ok = false,
                errorMessage = t.message ?: t.javaClass.simpleName,
                retryable = true
            )
        } finally {
            conn?.disconnect()
        }
    }

    private fun isRetryableError(httpCode: Int, message: String): Boolean {
        val lower = message.lowercase(Locale.US)
        if (lower.contains("api_key_invalid") || lower.contains("api key not valid") || lower.contains("invalid api key")) {
            return false
        }
        return when (httpCode) {
            401 -> false
            403 -> lower.contains("model") || lower.contains("quota") || lower.contains("rate")
            404, 408, 429, 500, 502, 503, 504 -> true
            400 -> lower.contains("model") || lower.contains("not supported") || lower.contains("deprecated") || lower.contains("unavailable")
            else -> httpCode >= 500
        }
    }

    private fun buildGenerationPrompt(config: BuildConfigState): String {
        val titleHint = config.projectName.trim().ifBlank { "MinxProject" }
        val specs = when (config.mode) {
            BuildMode.PLUGIN -> "Platform: ${config.pluginPlatform} | MC Version: ${config.pluginVersion} | Java: ${config.pluginJava} | Legacy Support: ${config.legacySupport}"
            BuildMode.MOD -> "Loader: ${config.modLoader} | MC Version: ${config.modVersion} | Java: ${config.modJava} | Legacy Support: ${config.modLegacySupport}"
            BuildMode.APP -> "Target: ${config.appTarget} | Stack: ${config.appStack}"
            BuildMode.SCRIPT -> "Type: ${config.scriptType} | Env: ${config.scriptEnv}"
            BuildMode.LAUNCHER -> "Edition: ${config.launcherEdition} | Platform: ${config.launcherPlatform} | Version: ${config.launcherVersion} | Branding: ${config.launcherCustomBranding} | ModManager: ${config.launcherModManager} | AutoUpdater: ${config.launcherAutoUpdater}"
        }
        return """
            You are Minx AI Studio code generator.
            Build Mode: ${config.mode.title}
            Project Name: $titleHint
            Specs: $specs

            User Request:
            ${config.prompt.trim()}

            Return ONLY a valid JSON object matching this exact schema (no markdown fences):
            {
              "name": "$titleHint",
              "summary": "Short summary of the generated project",
              "files": [
                {
                  "path": "relative/path/File.ext",
                  "content": "full compilable file content"
                }
              ]
            }
        """.trimIndent()
    }

    private fun parseProjectOutput(
        rawText: String,
        config: BuildConfigState,
        modelUsed: String
    ): SavedProject {
        val fallbackName = config.projectName.trim().ifBlank { "${config.mode.shortLabel}Project" }
        val cleaned = stripCodeFences(rawText)
        val files = mutableListOf<GeneratedFile>()
        var name = fallbackName
        var summary = "Generated with $modelUsed (${config.mode.title})"

        try {
            val jsonStart = cleaned.indexOf('{')
            val jsonEnd = cleaned.lastIndexOf('}')
            if (jsonStart >= 0 && jsonEnd > jsonStart) {
                val obj = JSONObject(cleaned.substring(jsonStart, jsonEnd + 1))
                name = obj.optString("name", fallbackName).trim().ifBlank { fallbackName }
                summary = obj.optString("summary", summary).trim().ifBlank { summary }
                val arr = obj.optJSONArray("files")
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val fObj = arr.optJSONObject(i) ?: continue
                        val path = fObj.optString("path", "").trim()
                        val content = fObj.optString("content", "")
                        if (path.isNotEmpty()) {
                            files.add(GeneratedFile(path = path, content = content))
                        }
                    }
                }
            }
        } catch (_: Throwable) {
        }

        if (files.isEmpty()) {
            val ext = when (config.mode) {
                BuildMode.SCRIPT -> "sh"
                BuildMode.PLUGIN, BuildMode.MOD -> "java"
                BuildMode.APP -> "kt"
                BuildMode.LAUNCHER -> "kt"
            }
            files.add(
                GeneratedFile(
                    path = "README_OUTPUT.$ext",
                    content = rawText.trim()
                )
            )
        }

        return SavedProject(
            name = name,
            mode = config.mode,
            summary = summary,
            modelUsed = modelUsed,
            createdAt = currentTimestamp(),
            prompt = config.prompt.trim(),
            files = files
        )
    }

    private fun stripCodeFences(text: String): String {
        val trimmed = text.trim()
        if (trimmed.startsWith("```")) {
            val firstNewline = trimmed.indexOf('\n')
            val withoutOpen = if (firstNewline >= 0) trimmed.substring(firstNewline + 1) else trimmed
            return withoutOpen.removeSuffix("```").trim()
        }
        return trimmed
    }

    private fun extractGeneratedText(body: String): String {
        return try {
            val root = JSONObject(body)
            val candidates = root.optJSONArray("candidates") ?: return ""
            if (candidates.length() == 0) return ""
            val content = candidates.optJSONObject(0)?.optJSONObject("content") ?: return ""
            val parts = content.optJSONArray("parts") ?: return ""
            buildString {
                for (i in 0 until parts.length()) {
                    val partText = parts.optJSONObject(i)?.optString("text", "").orEmpty()
                    if (partText.isNotEmpty()) append(partText)
                }
            }
        } catch (_: Throwable) {
            ""
        }
    }

    private fun extractApiError(body: String): String {
        if (body.isBlank()) return "Unknown error"
        return try {
            val root = JSONObject(body)
            root.optJSONObject("error")?.optString("message", "")
                ?.takeIf { it.isNotBlank() }
                ?: root.optString("message", body.take(240))
        } catch (_: Throwable) {
            body.take(240).replace('\n', ' ').trim()
        }
    }

    private fun readStream(stream: InputStream?): String {
        if (stream == null) return ""
        return try {
            BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { it.readText() }
        } catch (_: Throwable) {
            ""
        }
    }

    private fun sanitizeRepoName(raw: String): String {
        val cleaned = raw.trim()
            .lowercase(Locale.US)
            .replace(Regex("[^a-z0-9._-]+"), "-")
            .trim('-')
        return cleaned.ifBlank { "minx-ai-project" }
    }

    private fun currentTimestamp(): String {
        return SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
    }
}
