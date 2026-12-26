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
    private const val READ_TIMEOUT_MS = 50_000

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

        val fullPrompt = buildGenerationPrompt(config)
        val attempted = mutableListOf<String>()
        val errors = mutableListOf<String>()

        onLog(
            LogLevel.INFO,
            "Build queue ready | Mode: ${config.mode.title} | Smart Fallback: ${if (settings.smartFallbackEnabled) "ON" else "OFF"}"
        )
        onLog(LogLevel.INFO, "Priority chain (${chain.size}): ${chain.joinToString(" -> ")}")

        for ((index, model) in chain.withIndex()) {
            attempted.add(model)
            onModelChanged(model)
            onLog(LogLevel.MODEL, "Attempt ${index + 1}/${chain.size}: Calling $model...")

            val attempt = callGenerateContent(apiKey = apiKey, model = model, prompt = fullPrompt)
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
                onLog(LogLevel.FALLBACK, "$model failed ($reason). Auto-switching to $nextModel...")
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

    suspend fun testGeminiKey(
        settings: StudioSettingsState,
        onLog: (LogLevel, String) -> Unit
    ): ApiCheckResult = withContext(Dispatchers.IO) {
        val apiKey = settings.geminiApiKey.trim()
        if (apiKey.isEmpty()) {
            return@withContext ApiCheckResult(false, "Please enter a Gemini API key first.")
        }
        val chain = GeminiModels.buildFallbackChain(
            selectedModel = settings.defaultModel,
            smartFallbackEnabled = settings.smartFallbackEnabled,
            extraModels = settings.extraModels
        )
        for ((idx, model) in chain.withIndex()) {
            onLog(LogLevel.MODEL, "Testing Gemini key with $model...")
            val res = callGenerateContent(
                apiKey = apiKey,
                model = model,
                prompt = "Reply with exactly: OK"
            )
            if (res.ok) {
                onLog(LogLevel.SUCCESS, "API key verified on $model")
                return@withContext ApiCheckResult(
                    success = true,
                    message = "Connected via $model",
                    detail = res.text.orEmpty().trim().take(80)
                )
            }
            if (!res.retryable) {
                onLog(LogLevel.ERROR, "Key test rejected on $model: ${res.errorMessage}")
                return@withContext ApiCheckResult(false, res.errorMessage)
            }
            if (idx < chain.lastIndex && settings.smartFallbackEnabled) {
                onLog(LogLevel.FALLBACK, "Test fallback: $model -> ${chain[idx + 1]} (${res.errorMessage})")
            }
        }
        ApiCheckResult(false, "Key could not reach any configured Gemini model.")
    }

    suspend fun fetchAvailableModels(
        apiKey: String,
        onLog: (LogLevel, String) -> Unit
    ): ModelDiscoveryResult = withContext(Dispatchers.IO) {
        val cleanKey = apiKey.trim()
        if (cleanKey.isEmpty()) {
            return@withContext ModelDiscoveryResult(false, message = "Enter a Gemini API key first.")
        }
        var conn: HttpURLConnection? = null
        try {
            val encodedKey = URLEncoder.encode(cleanKey, "UTF-8")
            val url = URL("$BASE_URL/models?key=$encodedKey")
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = 20_000
                setRequestProperty("Accept", "application/json")
            }
            val code = conn.responseCode
            val body = readStreamSafe(if (code in 200..299) conn.inputStream else conn.errorStream)
            if (code !in 200..299) {
                val err = extractGeminiError(body, code)
                onLog(LogLevel.ERROR, "Model discovery failed: $err")
                return@withContext ModelDiscoveryResult(false, message = err)
            }
            val root = JSONObject(body)
            val arr = root.optJSONArray("models") ?: JSONArray()
            val found = mutableListOf<String>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val name = obj.optString("name", "").removePrefix("models/").trim()
                val methods = obj.optJSONArray("supportedGenerationMethods")
                var supportsGen = methods == null
                if (methods != null) {
                    for (m in 0 until methods.length()) {
                        if (methods.optString(m) == "generateContent") {
                            supportsGen = true
                            break
                        }
                    }
                }
                if (supportsGen && name.startsWith("gemini", ignoreCase = true)) {
                    found.add(name)
                }
            }
            onLog(LogLevel.SUCCESS, "Discovered ${found.size} Gemini models from API")
            ModelDiscoveryResult(
                success = true,
                models = found,
                message = "Synced ${found.size} available models (priority order #1-#6 locked)."
            )
        } catch (t: Throwable) {
            val msg = t.message ?: t.javaClass.simpleName
            onLog(LogLevel.ERROR, "Model discovery error: $msg")
            ModelDiscoveryResult(false, message = msg)
        } finally {
            try { conn?.disconnect() } catch (_: Throwable) {}
        }
    }

    suspend fun verifyGitHubToken(
        pat: String,
        onLog: (LogLevel, String) -> Unit
    ): ApiCheckResult = withContext(Dispatchers.IO) {
        val token = pat.trim()
        if (token.isEmpty()) {
            return@withContext ApiCheckResult(false, "Please enter a GitHub PAT first.")
        }
        var conn: HttpURLConnection? = null
        try {
            val url = URL("https://api.github.com/user")
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = 20_000
                setRequestProperty("Authorization", "Bearer $token")
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "Minx-AI-Studio")
            }
            val code = conn.responseCode
            val body = readStreamSafe(if (code in 200..299) conn.inputStream else conn.errorStream)
            if (code in 200..299) {
                val login = JSONObject(body).optString("login", "GitHub User")
                onLog(LogLevel.GITHUB, "Verified GitHub PAT for @$login")
                ApiCheckResult(true, "Connected as @$login", login)
            } else {
                val msg = "HTTP $code: GitHub rejected token"
                onLog(LogLevel.ERROR, msg)
                ApiCheckResult(false, msg)
            }
        } catch (t: Throwable) {
            val msg = t.message ?: t.javaClass.simpleName
            onLog(LogLevel.ERROR, "GitHub check failed: $msg")
            ApiCheckResult(false, msg)
        } finally {
            try { conn?.disconnect() } catch (_: Throwable) {}
        }
    }

    suspend fun pushProjectToGitHub(
        pat: String,
        project: SavedProject,
        onLog: (LogLevel, String) -> Unit
    ): GitHubPushResult = withContext(Dispatchers.IO) {
        val token = pat.trim()
        if (token.isEmpty()) {
            return@withContext GitHubPushResult(false, message = "Add a GitHub PAT in Settings first.")
        }
        try {
            val userRes = githubRequest("GET", "https://api.github.com/user", token, null)
            if (userRes.first !in 200..299) {
                return@withContext GitHubPushResult(false, message = "GitHub auth failed (HTTP ${userRes.first}).")
            }
            val owner = JSONObject(userRes.second).optString("login", "")
            if (owner.isBlank()) {
                return@withContext GitHubPushResult(false, message = "Could not read GitHub username.")
            }

            val repoName = project.name
                .lowercase(Locale.ROOT)
                .replace(Regex("[^a-z0-9._-]+"), "-")
                .trim('-')
                .ifBlank { "minx-project" }

            onLog(LogLevel.GITHUB, "Checking repo $owner/$repoName...")
            val checkRepo = githubRequest("GET", "https://api.github.com/repos/$owner/$repoName", token, null)
            if (checkRepo.first == 404) {
                val createBody = JSONObject().apply {
                    put("name", repoName)
                    put("description", project.description.ifBlank { "Generated by Minx AI Studio" }.take(200))
                    put("private", false)
                    put("auto_init", true)
                }.toString()
                val created = githubRequest("POST", "https://api.github.com/user/repos", token, createBody)
                if (created.first !in 200..299) {
                    return@withContext GitHubPushResult(
                        false,
                        message = "Failed to create repo (HTTP ${created.first})."
                    )
                }
                onLog(LogLevel.GITHUB, "Created repository $owner/$repoName")
            }

            var uploaded = 0
            for (file in project.files) {
                val cleanPath = file.path.trim().trimStart('/')
                if (cleanPath.isBlank()) continue
                val encodedPath = cleanPath.split("/").joinToString("/") {
                    URLEncoder.encode(it, "UTF-8").replace("+", "%20")
                }
                val contentUrl = "https://api.github.com/repos/$owner/$repoName/contents/$encodedPath"
                val existing = githubRequest("GET", contentUrl, token, null)
                val sha = if (existing.first in 200..299) {
                    try { JSONObject(existing.second).optString("sha", "") } catch (_: Throwable) { "" }
                } else {
                    ""
                }
                val payload = JSONObject().apply {
                    put("message", "Minx AI Studio: update $cleanPath")
                    put(
                        "content",
                        Base64.encodeToString(file.content.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
                    )
                    if (sha.isNotBlank()) put("sha", sha)
                }.toString()
                val putRes = githubRequest("PUT", contentUrl, token, payload)
                if (putRes.first in 200..299) {
                    uploaded++
                    onLog(LogLevel.GITHUB, "Uploaded $cleanPath")
                } else {
                    onLog(LogLevel.WARN, "Skipped $cleanPath (HTTP ${putRes.first})")
                }
            }

            val repoUrl = "https://github.com/$owner/$repoName"
            if (uploaded > 0) {
                onLog(LogLevel.SUCCESS, "Pushed $uploaded/${project.files.size} file(s) to $repoUrl")
                GitHubPushResult(true, repoUrl, "Pushed $uploaded file(s) to GitHub.")
            } else {
                GitHubPushResult(false, repoUrl, "No files could be uploaded.")
            }
        } catch (t: Throwable) {
            val msg = t.message ?: t.javaClass.simpleName
            onLog(LogLevel.ERROR, "GitHub push error: $msg")
            GitHubPushResult(false, message = msg)
        }
    }

    fun createDemoProject(config: BuildConfigState): SavedProject {
        val name = config.projectName.trim().ifBlank {
            when (config.mode) {
                BuildMode.PLUGIN -> "MinxCorePlugin"
                BuildMode.MOD -> "MinxCraftMod"
                BuildMode.APP -> if (config.appTarget == "Mobile Game") "NeonRunnerGame" else "MinxPocketApp"
                BuildMode.SCRIPT -> "MinxInstaller"
                BuildMode.LAUNCHER -> "MinxEditionLauncher"
            }
        }
        val files = when (config.mode) {
            BuildMode.PLUGIN -> listOf(
                GeneratedFile(
                    "pom.xml",
                    """<project>
  <modelVersion>4.0.0</modelVersion>
  <groupId>com.minx.plugin</groupId>
  <artifactId>${name.lowercase(Locale.ROOT)}</artifactId>
  <version>1.0.0</version>
  <properties>
    <java.version>${config.pluginJava.substringAfter("Java ")}</java.version>
  </properties>
</project>"""
                ),
                GeneratedFile(
                    "src/main/resources/plugin.yml",
                    """name: $name
version: 1.0.0
main: com.minx.plugin.Main
api-version: '1.21'
# Target: ${config.pluginPlatform} | ${config.pluginVersion} | Legacy: ${config.legacySupport}"""
                ),
                GeneratedFile(
                    "src/main/java/com/minx/plugin/Main.java",
                    """package com.minx.plugin;

import org.bukkit.plugin.java.JavaPlugin;

public final class Main extends JavaPlugin {
    @Override
    public void onEnable() {
        getLogger().info("$name enabled for ${config.pluginPlatform} (${config.pluginVersion})");
    }
}"""
                )
            )
            BuildMode.MOD -> listOf(
                GeneratedFile(
                    "gradle.properties",
                    """mod_id=${name.lowercase(Locale.ROOT)}
mod_loader=${config.modLoader}
minecraft_version=${config.modVersion}
java_version=${config.modJava}"""
                ),
                GeneratedFile(
                    "README.md",
                    "# $name\n\nLoader: ${config.modLoader}\nVersion: ${config.modVersion}\nJava: ${config.modJava}\n"
                )
            )
            BuildMode.APP -> listOf(
                GeneratedFile(
                    "README.md",
                    "# $name\n\nTarget: ${config.appTarget}\nStack: ${config.appStack}\nPrompt: ${config.prompt.ifBlank { "Starter preview" }}\n"
                ),
                GeneratedFile(
                    "MainScreen.kt",
                    """// Starter template for $name (${config.appTarget})
// Stack: ${config.appStack}
fun launchApp() {
    println("Minx AI Studio preview ready!")
}"""
                )
            )
            BuildMode.SCRIPT -> listOf(
                GeneratedFile(
                    "install.sh",
                    """#!/usr/bin/env bash
set -euo pipefail
# $name - ${config.scriptType} (${config.scriptEnv})
echo "[Minx AI Studio] Starting ${config.scriptType}..."
echo "[OK] Environment ${config.scriptEnv} verified."
"""
                )
            )
            BuildMode.LAUNCHER -> listOf(
                GeneratedFile(
                    "launcher-config.json",
                    """{
  "edition": "$name",
  "type": "${config.launcherEdition}",
  "platform": "${config.launcherPlatform}",
  "mcVersion": "${config.launcherVersion}",
  "customBranding": ${config.launcherCustomBranding},
  "autoUpdater": ${config.launcherAutoUpdater},
  "modManager": ${config.launcherModManager},
  "dualAuth": ${config.launcherDualAuth}
}"""
                ),
                GeneratedFile(
                    "README.md",
                    "# $name (My Edition)\n\nStandalone launcher blueprint created with Minx AI Studio."
                )
            )
        }
        return SavedProject(
            name = name,
            mode = config.mode,
            summary = config.summaryLine(),
            modelUsed = "demo-template",
            prompt = config.prompt.ifBlank { "Sample preview generated locally" },
            description = "Local demo blueprint (${config.mode.title})",
            createdAt = nowTimestamp(),
            files = files
        )
    }

    private data class HttpAttempt(
        val ok: Boolean,
        val text: String? = null,
        val retryable: Boolean = true,
        val errorMessage: String = ""
    )

    private fun callGenerateContent(
        apiKey: String,
        model: String,
        prompt: String
    ): HttpAttempt {
        var conn: HttpURLConnection? = null
        return try {
            val encodedKey = URLEncoder.encode(apiKey, "UTF-8")
            val endpoint = "$BASE_URL/models/$model:generateContent?key=$encodedKey"
            val payload = JSONObject().apply {
                val contents = JSONArray().put(
                    JSONObject().apply {
                        put("role", "user")
                        put("parts", JSONArray().put(JSONObject().put("text", prompt)))
                    }
                )
                put("contents", contents)
                put("generationConfig", JSONObject().apply {
                    put("temperature", 0.35)
                    put("maxOutputTokens", 8192)
                })
            }.toString()

            conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                setRequestProperty("Accept", "application/json")
            }

            conn.outputStream.use { os ->
                os.write(payload.toByteArray(Charsets.UTF_8))
                os.flush()
            }

            val code = conn.responseCode
            val body = readStreamSafe(if (code in 200..299) conn.inputStream else conn.errorStream)

            if (code in 200..299) {
                val root = JSONObject(body)
                val candidates = root.optJSONArray("candidates")
                if (candidates == null || candidates.length() == 0) {
                    return HttpAttempt(false, retryable = true, errorMessage = "No candidates returned")
                }
                val parts = candidates.optJSONObject(0)?.optJSONObject("content")?.optJSONArray("parts")
                val textBuilder = StringBuilder()
                if (parts != null) {
                    for (i in 0 until parts.length()) {
                        textBuilder.append(parts.optJSONObject(i)?.optString("text", "").orEmpty())
                    }
                }
                val finalText = textBuilder.toString()
                if (finalText.isBlank()) {
                    HttpAttempt(false, retryable = true, errorMessage = "Blank response text")
                } else {
                    HttpAttempt(true, text = finalText)
                }
            } else {
                val errMsg = extractGeminiError(body, code)
                val retryable = code in setOf(404, 408, 429, 500, 502, 503, 504)
                HttpAttempt(false, retryable = retryable, errorMessage = errMsg)
            }
        } catch (e: SocketTimeoutException) {
            HttpAttempt(false, retryable = true, errorMessage = "Timeout (${READ_TIMEOUT_MS / 1000}s)")
        } catch (t: Throwable) {
            val msg = t.message?.take(140) ?: t.javaClass.simpleName
            HttpAttempt(false, retryable = true, errorMessage = "Network error: $msg")
        } finally {
            try { conn?.disconnect() } catch (_: Throwable) {}
        }
    }

    private fun githubRequest(
        method: String,
        urlStr: String,
        token: String,
        body: String?
    ): Pair<Int, String> {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                requestMethod = method
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = 25_000
                setRequestProperty("Authorization", "Bearer $token")
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "Minx-AI-Studio")
                if (body != null) {
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                }
            }
            if (body != null) {
                conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            }
            val code = conn.responseCode
            val resp = readStreamSafe(if (code in 200..299) conn.inputStream else conn.errorStream)
            code to resp
        } finally {
            try { conn?.disconnect() } catch (_: Throwable) {}
        }
    }

    private fun buildGenerationPrompt(config: BuildConfigState): String {
        val name = config.projectName.trim().ifBlank { "Minx${config.mode.shortLabel}Project" }
        val userIdea = config.prompt.trim().ifBlank { "Create a clean, production-ready starter project." }
        val specs = when (config.mode) {
            BuildMode.PLUGIN -> """Mode: Minecraft Plugin
- Platform: ${config.pluginPlatform} (if All-in-One, support Paper, Spigot, Purpur, Bukkit, and Velocity cleanly)
- Version target: ${config.pluginVersion}
- Java version: ${config.pluginJava}
- Old version / Legacy / ViaVersion-friendly support: ${if (config.legacySupport) "ENABLED" else "DISABLED"}"""
            BuildMode.MOD -> """Mode: Minecraft Mod
- Mod Loader: ${config.modLoader}
- Version target: ${config.modVersion}
- Java version: ${config.modJava}"""
            BuildMode.APP -> """Mode: Mobile Application
- App Type: ${config.appTarget}
- Tech Stack: ${config.appStack}"""
            BuildMode.SCRIPT -> """Mode: Shell Automation Script (install.sh)
- Script Type: ${config.scriptType}
- Target Environment: ${config.scriptEnv}"""
            BuildMode.LAUNCHER -> """Mode: Custom Standalone Minecraft Launcher (My Edition)
- Edition Type: ${config.launcherEdition}
- Target Platform: ${config.launcherPlatform}
- Minecraft Version: ${config.launcherVersion}
- Custom Branding & Splash: ${config.launcherCustomBranding}
- Auto-Updater: ${config.launcherAutoUpdater}
- Built-in Mod/Resource Manager: ${config.launcherModManager}
- Microsoft + Offline Auth Support: ${config.launcherDualAuth}"""
        }

        return """You are Minx AI Studio, a senior software engineer.
Generate a complete, clean, well-structured project matching the exact specifications below.

Project Name: $name
$specs

User Request:
$userIdea

STRICT OUTPUT FORMAT:
Respond with ONLY valid JSON (no markdown commentary outside JSON) in this exact format:
{
  "name": "$name",
  "description": "Short 1-line summary",
  "files": [
    {
      "path": "relative/path/to/file",
      "content": "complete file content"
    }
  ]
}
Include all core source, build/config files, and a concise README.md."""
    }

    private fun parseProjectOutput(
        rawText: String,
        config: BuildConfigState,
        modelUsed: String
    ): SavedProject {
        val fallbackName = config.projectName.trim().ifBlank { "Minx${config.mode.shortLabel}" }
        val files = mutableListOf<GeneratedFile>()
        var parsedName = fallbackName
        var parsedDesc = config.summaryLine()

        try {
            val jsonCandidate = extractJsonObject(rawText)
            if (jsonCandidate != null) {
                val obj = JSONObject(jsonCandidate)
                parsedName = obj.optString("name", fallbackName).ifBlank { fallbackName }
                parsedDesc = obj.optString("description", parsedDesc).ifBlank { parsedDesc }
                val arr = obj.optJSONArray("files")
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val fObj = arr.optJSONObject(i) ?: continue
                        val path = fObj.optString("path", "").trim()
                        val content = fObj.optString("content", "")
                        if (path.isNotBlank()) {
                            files.add(GeneratedFile(path = path, content = content))
                        }
                    }
                }
            }
        } catch (_: Throwable) {
        }

        if (files.isEmpty()) {
            val codeRegex = Regex("```([a-zA-Z0-9_.-]*)\\n([\\s\\S]*?)```")
            var counter = 1
            codeRegex.findAll(rawText).forEach { match ->
                val lang = match.groupValues[1].trim().ifBlank { "txt" }
                val body = match.groupValues[2]
                val ext = when (lang.lowercase(Locale.ROOT)) {
                    "kotlin", "kt" -> "kt"
                    "java" -> "java"
                    "bash", "sh", "shell" -> "sh"
                    "xml" -> "xml"
                    "yaml", "yml" -> "yml"
                    "json" -> "json"
                    "gradle" -> "gradle.kts"
                    "markdown", "md" -> "md"
                    else -> "txt"
                }
                files.add(GeneratedFile("generated/file_$counter.$ext", body))
                counter++
            }
        }

        if (files.isEmpty()) {
            files.add(GeneratedFile("OUTPUT.md", rawText))
        }

        return SavedProject(
            name = parsedName,
            mode = config.mode,
            summary = config.summaryLine(),
            modelUsed = modelUsed,
            prompt = config.prompt,
            description = parsedDesc,
            createdAt = nowTimestamp(),
            files = files
        )
    }

    private fun extractJsonObject(raw: String): String? {
        val trimmed = raw.trim()
            .removePrefix("```json")
            .removePrefix("```JSON")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
        val start = trimmed.indexOf('{')
        val end = trimmed.lastIndexOf('}')
        return if (start >= 0 && end > start) trimmed.substring(start, end + 1) else null
    }

    private fun extractGeminiError(body: String, code: Int): String {
        return try {
            val msg = JSONObject(body).optJSONObject("error")?.optString("message", "")
            if (!msg.isNullOrBlank()) "HTTP $code: $msg" else "HTTP $code"
        } catch (_: Throwable) {
            when (code) {
                429 -> "HTTP 429 (Rate limit / Quota exceeded)"
                503 -> "HTTP 503 (Service overloaded)"
                500, 502, 504 -> "HTTP $code (Server error)"
                else -> "HTTP $code"
            }
        }
    }

    private fun readStreamSafe(stream: InputStream?): String {
        if (stream == null) return ""
        return try {
            BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { it.readText() }
        } catch (_: Throwable) {
            ""
        }
    }

    fun nowTimestamp(): String = try {
        SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
    } catch (_: Throwable) {
        "00:00:00"
    }
}
