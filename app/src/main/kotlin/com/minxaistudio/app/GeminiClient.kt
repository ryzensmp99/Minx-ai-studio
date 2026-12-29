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
    private const val BATCH_SIZE = 7
    private const val MAX_BATCHES_LARGE_PROJECT = 8

    private data class AttemptResult(
        val ok: Boolean,
        val text: String? = null,
        val errorMessage: String = "",
        val retryable: Boolean = true
    )

    private data class PlannedFile(
        val path: String,
        val purpose: String
    )

    private data class KeyModelSlot(
        val keyLabel: String,
        val apiKey: String,
        val provider: ApiProvider,
        val baseUrl: String,
        val model: String
    )

    suspend fun generateProject(
        config: BuildConfigState,
        settings: StudioSettingsState,
        onLog: (LogLevel, String) -> Unit,
        onModelChanged: (String) -> Unit,
        onAttemptsUpdated: (List<AttemptTrackerItem>) -> Unit = {}
    ): GenerationOutcome = withContext(Dispatchers.IO) {
        val activeKeys = settings.activeKeys
        if (activeKeys.isEmpty()) {
            return@withContext GenerationOutcome(
                success = false,
                errorMessage = "No API key configured. Add a key in Settings first."
            )
        }

        val effectiveModels = GeminiModels.filterFallbackModels(settings.effectiveModels)
        if (effectiveModels.isEmpty()) {
            return@withContext GenerationOutcome(
                success = false,
                errorMessage = "No models available for your API key(s). Save or sync keys in Settings."
            )
        }

        val chainModels = GeminiModels.buildFallbackChain(
            selectedModel = settings.defaultModel,
            smartFallbackEnabled = settings.smartFallbackEnabled,
            orderedModels = effectiveModels,
            deletedModels = settings.deletedModels,
            maxAttempts = settings.maxAttempts
        )
        if (chainModels.isEmpty()) {
            return@withContext GenerationOutcome(
                success = false,
                errorMessage = "All models are deleted or empty."
            )
        }

        val slots = buildKeyModelSlots(
            keys = activeKeys,
            models = chainModels,
            maxAttempts = settings.maxAttempts
        )

        val timeoutMinutes = settings.requestTimeoutMinutes.coerceIn(1, 120)
        val timeoutMs = timeoutMinutes * 60_000
        val wantsLargeProject = isLargeProjectRequest(config)

        val tracker = slots.mapIndexed { idx, slot ->
            AttemptTrackerItem(
                attemptNumber = idx + 1,
                model = slot.model,
                status = AttemptStatus.PENDING,
                detail = "${slot.keyLabel} (${slot.provider.label})"
            )
        }.toMutableList()
        onAttemptsUpdated(tracker.toList())

        val attempted = mutableListOf<String>()
        val errors = mutableListOf<String>()

        onLog(
            LogLevel.INFO,
            "Build queue ready | Mode: ${config.mode.title} | Keys: ${activeKeys.size} | Max Attempts: ${slots.size} | Timeout: ${timeoutMinutes}m | Multi-File: ${if (wantsLargeProject) "LARGE (25-60)" else "STANDARD"}"
        )

        val projectName = config.projectName.trim().ifBlank { "${config.mode.shortLabel}Project" }
        val singlePrompt = buildGenerationPrompt(
            config = config,
            projectName = projectName,
            targetFileHint = if (wantsLargeProject) "25-40" else "6-12"
        )

        var bestModelUsed = ""
        val collectedFiles = linkedMapOf<String, GeneratedFile>()
        var projectSummary = ""

        val firstPass = callSlotsWithFallback(
            slots = slots,
            tracker = tracker,
            prompt = singlePrompt,
            readTimeoutMs = timeoutMs,
            smartFallbackEnabled = settings.smartFallbackEnabled,
            attempted = attempted,
            errors = errors,
            onLog = onLog,
            onModelChanged = onModelChanged,
            onAttemptsUpdated = onAttemptsUpdated
        )

        if (firstPass != null) {
            val (usedModel, rawText) = firstPass
            bestModelUsed = usedModel
            val parsed = parseProjectOutput(
                rawText = rawText,
                config = config,
                modelUsed = usedModel,
                preferredName = projectName
            )
            projectSummary = parsed.summary
            parsed.files.forEach { collectedFiles[normalizePath(it.path)] = it }
            onLog(LogLevel.SUCCESS, "Pass 1 parsed ${collectedFiles.size} file(s) from $usedModel")
        }

        if (wantsLargeProject || collectedFiles.size <= 1) {
            val orderedChain = if (bestModelUsed.isNotBlank()) {
                GeminiModels.filterFallbackModels(
                    listOf(bestModelUsed) + chainModels.filterNot { it.equals(bestModelUsed, ignoreCase = true) }
                )
            } else {
                chainModels
            }
            val batchSlots = buildKeyModelSlots(
                keys = activeKeys,
                models = orderedChain,
                maxAttempts = settings.maxAttempts
            )

            val planTargetCount = if (wantsLargeProject) BATCH_SIZE * MAX_BATCHES_LARGE_PROJECT else 14
            onLog(LogLevel.INFO, "Planning multi-file manifest (target up to $planTargetCount files)...")

            val planPrompt = buildManifestPrompt(config, projectName, planTargetCount)
            val planResult = callSlotsWithFallback(
                slots = batchSlots,
                tracker = tracker,
                prompt = planPrompt,
                readTimeoutMs = timeoutMs,
                smartFallbackEnabled = settings.smartFallbackEnabled,
                attempted = attempted,
                errors = errors,
                onLog = onLog,
                onModelChanged = onModelChanged,
                onAttemptsUpdated = onAttemptsUpdated
            )

            val plannedFiles = if (planResult != null) {
                if (bestModelUsed.isBlank()) bestModelUsed = planResult.first
                parseManifest(planResult.second, config)
            } else {
                defaultManifestForMode(config, count = if (wantsLargeProject) 28 else 8)
            }

            val remaining = plannedFiles.filterNot { collectedFiles.containsKey(normalizePath(it.path)) }
            val batches = remaining.chunked(BATCH_SIZE).take(if (wantsLargeProject) MAX_BATCHES_LARGE_PROJECT else 2)

            onLog(LogLevel.INFO, "Generating ${remaining.size} additional file(s) across ${batches.size} batch(es)...")

            for ((batchIdx, batch) in batches.withIndex()) {
                val batchPrompt = buildBatchPrompt(
                    config = config,
                    projectName = projectName,
                    batch = batch,
                    existingPaths = collectedFiles.keys.take(40)
                )
                val batchResult = callSlotsWithFallback(
                    slots = batchSlots,
                    tracker = tracker,
                    prompt = batchPrompt,
                    readTimeoutMs = timeoutMs,
                    smartFallbackEnabled = settings.smartFallbackEnabled,
                    attempted = attempted,
                    errors = errors,
                    onLog = onLog,
                    onModelChanged = onModelChanged,
                    onAttemptsUpdated = onAttemptsUpdated
                )

                if (batchResult != null) {
                    bestModelUsed = batchResult.first
                    val parsedBatch = parseProjectOutput(
                        rawText = batchResult.second,
                        config = config,
                        modelUsed = batchResult.first,
                        preferredName = projectName
                    )
                    var addedInBatch = 0
                    parsedBatch.files.forEach { file ->
                        val norm = normalizePath(file.path)
                        if (norm.isNotBlank() && file.content.isNotBlank()) {
                            collectedFiles[norm] = GeneratedFile(path = norm, content = file.content)
                            addedInBatch++
                        }
                    }
                    onLog(LogLevel.SUCCESS, "Batch ${batchIdx + 1}/${batches.size} merged $addedInBatch file(s) (total: ${collectedFiles.size})")
                } else {
                    onLog(LogLevel.WARN, "Batch ${batchIdx + 1}/${batches.size} failed; keeping ${collectedFiles.size} file(s).")
                }
            }
        }

        if (collectedFiles.isEmpty()) {
            return@withContext GenerationOutcome(
                success = false,
                attemptedModels = attempted,
                errorMessage = "All ${attempted.size} attempt(s) failed. Last error: ${errors.lastOrNull().orEmpty()}"
            )
        }

        val finalProject = SavedProject(
            id = config.editingProjectId ?: java.util.UUID.randomUUID().toString(),
            name = projectName,
            mode = config.mode,
            summary = projectSummary.ifBlank { "Generated ${collectedFiles.size} files with $bestModelUsed" },
            modelUsed = bestModelUsed.ifBlank { chainModels.first() },
            createdAt = currentTimestamp(),
            prompt = config.prompt.trim(),
            files = collectedFiles.values.toList(),
            lastBuildError = ""
        )

        onLog(LogLevel.SUCCESS, "Build complete: '${finalProject.name}' (${finalProject.files.size} files) via ${finalProject.modelUsed}")
        GenerationOutcome(
            success = true,
            project = finalProject,
            modelUsed = finalProject.modelUsed,
            attemptedModels = attempted
        )
    }

    private fun buildKeyModelSlots(
        keys: List<ApiKeyEntry>,
        models: List<String>,
        maxAttempts: Int
    ): List<KeyModelSlot> {
        val validModels = GeminiModels.filterFallbackModels(models)
        if (validModels.isEmpty() || keys.isEmpty()) return emptyList()
        val limit = maxAttempts.coerceIn(1, 100)
        val out = mutableListOf<KeyModelSlot>()
        for (attemptIdx in 0 until limit) {
            val keyEntry = keys[attemptIdx % keys.size]
            val model = validModels[attemptIdx % validModels.size]
            val provider = ApiProvider.fromId(keyEntry.provider.id)
            val baseUrl = keyEntry.baseUrl.trim().trimEnd('/').ifBlank { provider.defaultBaseUrl }
            out.add(
                KeyModelSlot(
                    keyLabel = keyEntry.label.ifBlank { "Key ${(attemptIdx % keys.size) + 1}" },
                    apiKey = keyEntry.key.trim(),
                    provider = provider,
                    baseUrl = baseUrl,
                    model = GeminiModels.normalizeId(model)
                )
            )
        }
        return out
    }

    private fun callSlotsWithFallback(
        slots: List<KeyModelSlot>,
        tracker: MutableList<AttemptTrackerItem>,
        prompt: String,
        readTimeoutMs: Int,
        smartFallbackEnabled: Boolean,
        attempted: MutableList<String>,
        errors: MutableList<String>,
        onLog: (LogLevel, String) -> Unit,
        onModelChanged: (String) -> Unit,
        onAttemptsUpdated: (List<AttemptTrackerItem>) -> Unit
    ): Pair<String, String>? {
        if (slots.isEmpty()) return null
        val count = if (smartFallbackEnabled) slots.size else 1
        for (index in 0 until count) {
            val slot = slots[index]
            attempted.add(slot.model)
            onModelChanged(slot.model)

            if (index < tracker.size) {
                tracker[index] = tracker[index].copy(
                    model = slot.model,
                    status = AttemptStatus.RUNNING,
                    detail = slot.keyLabel
                )
                onAttemptsUpdated(tracker.toList())
            }
            onLog(LogLevel.MODEL, "Attempt ${index + 1}/${count}: Calling ${slot.model} via ${slot.provider.label} (${slot.keyLabel}, ${readTimeoutMs / 60_000}m)...")

            val attempt = callGenerateContent(
                slot = slot,
                prompt = prompt,
                readTimeoutMs = readTimeoutMs
            )

            if (attempt.ok && !attempt.text.isNullOrBlank()) {
                if (index < tracker.size) {
                    tracker[index] = tracker[index].copy(status = AttemptStatus.SUCCESS, detail = "OK")
                    onAttemptsUpdated(tracker.toList())
                }
                onLog(LogLevel.SUCCESS, "${slot.model} responded (${attempt.text.length} chars)")
                return slot.model to attempt.text
            }

            val reason = attempt.errorMessage.ifBlank { "Empty response" }
            errors.add("${slot.model}: $reason")
            if (index < tracker.size) {
                tracker[index] = tracker[index].copy(status = AttemptStatus.FAILED, detail = reason.take(40))
                onAttemptsUpdated(tracker.toList())
            }

            if (!attempt.retryable) {
                onLog(LogLevel.ERROR, "Fatal error on ${slot.model}: $reason")
                return null
            }

            if (index + 1 < count && smartFallbackEnabled) {
                val nextSlot = slots[index + 1]
                onLog(LogLevel.FALLBACK, "Attempt ${index + 1} failed ($reason) -> Auto-fallback to Attempt ${index + 2}: ${nextSlot.model} (${nextSlot.provider.label} / ${nextSlot.keyLabel})")
            } else {
                onLog(LogLevel.ERROR, "Attempt ${index + 1} failed ($reason).")
            }
        }
        return null
    }

    suspend fun discoverModelsForKeys(
        keys: List<ApiKeyEntry>,
        onLog: (LogLevel, String) -> Unit
    ): ModelDiscoveryResult = withContext(Dispatchers.IO) {
        val active = keys.filter { it.enabled && it.key.isNotBlank() }
        if (active.isEmpty()) {
            return@withContext ModelDiscoveryResult(
                success = false,
                models = emptyList(),
                message = "No API key added. Models remain empty."
            )
        }

        val merged = LinkedHashMap<String, String>()
        var successCount = 0
        val errList = mutableListOf<String>()

        for (entry in active) {
            val res = discoverModelsForEntry(entry)
            if (res.success) {
                successCount++
                res.models.forEach { m ->
                    val norm = GeminiModels.normalizeId(m)
                    val key = norm.lowercase()
                    if (norm.isNotBlank() && !GeminiModels.isArgonExcluded(norm) && !merged.containsKey(key)) {
                        merged[key] = norm
                    }
                }
                onLog(LogLevel.INFO, "Synced ${res.models.size} models from '${entry.label.ifBlank { "Key" }}' (${entry.provider.label})")
            } else {
                errList.add("${entry.label}: ${res.message}")
                onLog(LogLevel.WARN, "Sync failed for '${entry.label}': ${res.message}")
            }
        }

        if (successCount == 0) {
            return@withContext ModelDiscoveryResult(
                success = false,
                models = emptyList(),
                message = errList.firstOrNull() ?: "Failed to fetch models from API key(s)."
            )
        }

        val list = merged.values.toList()
        ModelDiscoveryResult(
            success = true,
            models = list,
            message = "Synced ${list.size} model(s) from $successCount key(s)."
        )
    }

    private fun discoverModelsForEntry(entry: ApiKeyEntry): ModelDiscoveryResult {
        val provider = ApiProvider.fromId(entry.provider.id)
        val baseUrl = entry.baseUrl.trim().trimEnd('/').ifBlank { provider.defaultBaseUrl }
        return if (provider == ApiProvider.GEMINI) {
            discoverGeminiModels(entry.key, baseUrl)
        } else {
            discoverOpenAiCompatibleModels(entry.key, baseUrl, provider)
        }
    }

    private fun discoverGeminiModels(apiKey: String, baseUrl: String): ModelDiscoveryResult {
        val cleanKey = apiKey.trim()
        if (cleanKey.isEmpty()) return ModelDiscoveryResult(false, message = "Add a Gemini API key first.")
        return try {
            val encodedKey = URLEncoder.encode(cleanKey, "UTF-8")
            val conn = (URL("$baseUrl/models?key=$encodedKey").openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = 25_000
            }
            val code = conn.responseCode
            val body = readStream(if (code in 200..299) conn.inputStream else conn.errorStream)
            conn.disconnect()
            if (code !in 200..299) {
                return ModelDiscoveryResult(false, message = "HTTP $code: ${extractApiError(body)}")
            }

            val discovered = mutableListOf<String>()
            val modelsArr = JSONObject(body).optJSONArray("models") ?: JSONArray()
            for (i in 0 until modelsArr.length()) {
                val obj = modelsArr.optJSONObject(i) ?: continue
                val rawName = GeminiModels.normalizeId(obj.optString("name", ""))
                if (rawName.isBlank() || GeminiModels.isArgonExcluded(rawName)) continue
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
                if (supportsGenerate && discovered.none { it.equals(rawName, ignoreCase = true) }) {
                    discovered.add(rawName)
                }
            }
            ModelDiscoveryResult(success = true, models = discovered, message = "Discovered ${discovered.size} model(s).")
        } catch (t: Throwable) {
            ModelDiscoveryResult(false, message = t.message ?: "Model discovery failed")
        }
    }

    private fun discoverOpenAiCompatibleModels(
        apiKey: String,
        baseUrl: String,
        provider: ApiProvider
    ): ModelDiscoveryResult {
        val cleanKey = apiKey.trim()
        if (cleanKey.isEmpty()) return ModelDiscoveryResult(false, message = "Add an API key first.")
        return try {
            val conn = (URL("$baseUrl/models").openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = 25_000
                setRequestProperty("Authorization", "Bearer $cleanKey")
                if (provider == ApiProvider.OPENROUTER) {
                    setRequestProperty("HTTP-Referer", "https://github.com/minxaistudio")
                    setRequestProperty("X-Title", "Minx AI Studio")
                }
            }
            val code = conn.responseCode
            val body = readStream(if (code in 200..299) conn.inputStream else conn.errorStream)
            conn.disconnect()
            if (code !in 200..299) {
                return ModelDiscoveryResult(false, message = "HTTP $code: ${extractApiError(body)}")
            }

            val discovered = mutableListOf<String>()
            val root = JSONObject(body)
            val arr = root.optJSONArray("data") ?: root.optJSONArray("models") ?: JSONArray()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val id = GeminiModels.normalizeId(obj.optString("id", obj.optString("name", "")))
                if (id.isNotBlank() && !GeminiModels.isArgonExcluded(id) && discovered.none { it.equals(id, ignoreCase = true) }) {
                    discovered.add(id)
                }
            }
            ModelDiscoveryResult(success = true, models = discovered, message = "Discovered ${discovered.size} model(s).")
        } catch (t: Throwable) {
            ModelDiscoveryResult(false, message = t.message ?: "Model discovery failed")
        }
    }

    suspend fun checkApiKey(apiKey: String): ApiCheckResult = withContext(Dispatchers.IO) {
        val cleanKey = apiKey.trim()
        if (cleanKey.isEmpty()) return@withContext ApiCheckResult(false, "API key is empty")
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
                ApiCheckResult(true, "Gemini API key valid", "${modelsArr.length()} model(s) available")
            } else {
                ApiCheckResult(false, "HTTP $code: ${extractApiError(body)}")
            }
        } catch (t: Throwable) {
            ApiCheckResult(false, t.message ?: "Network error")
        }
    }

    suspend fun discoverModels(apiKey: String): ModelDiscoveryResult =
        discoverGeminiModels(apiKey = apiKey, baseUrl = BASE_URL)

    suspend fun pushProjectToGitHub(
        project: SavedProject,
        token: String,
        usernameHint: String,
        onLog: (LogLevel, String) -> Unit
    ): GitHubPushResult = withContext(Dispatchers.IO) {
        val cleanToken = token.trim()
        if (cleanToken.isEmpty()) return@withContext GitHubPushResult(false, message = "GitHub PAT is empty.")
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
                return@withContext GitHubPushResult(false, message = "GitHub auth failed (HTTP $userCode): ${extractApiError(userBody)}")
            }

            val login = usernameHint.trim().ifBlank { JSONObject(userBody).optString("login", "") }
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
                return@withContext GitHubPushResult(false, message = "Repo create failed (HTTP $createCode): ${extractApiError(createBody)}")
            }

            val encodedOwner = URLEncoder.encode(login, "UTF-8")
            val encodedRepo = URLEncoder.encode(repoName, "UTF-8")
            for (file in project.files) {
                val cleanPath = normalizePath(file.path)
                if (cleanPath.isEmpty()) continue
                val existingSha = fetchExistingFileSha(
                    token = cleanToken,
                    encodedOwner = encodedOwner,
                    encodedRepo = encodedRepo,
                    cleanPath = cleanPath
                )
                val encodedContent = Base64.encodeToString(file.content.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
                val filePayload = JSONObject().apply {
                    put("message", "Update $cleanPath via Minx AI Studio")
                    put("content", encodedContent)
                    if (!existingSha.isNullOrBlank()) {
                        put("sha", existingSha)
                    }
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
            GitHubPushResult(true, repoUrl = repoUrl, message = "Pushed ${project.files.size} file(s) to $login/$repoName")
        } catch (t: Throwable) {
            GitHubPushResult(false, message = t.message ?: "GitHub push failed")
        }
    }

    private fun fetchExistingFileSha(
        token: String,
        encodedOwner: String,
        encodedRepo: String,
        cleanPath: String
    ): String? {
        return try {
            val url = "https://api.github.com/repos/$encodedOwner/$encodedRepo/contents/$cleanPath"
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("Authorization", "Bearer $token")
                setRequestProperty("Accept", "application/vnd.github+json")
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = 15_000
            }
            val code = conn.responseCode
            val body = readStream(if (code in 200..299) conn.inputStream else conn.errorStream)
            conn.disconnect()
            if (code in 200..299) {
                JSONObject(body).optString("sha", "").takeIf { it.isNotBlank() }
            } else {
                null
            }
        } catch (_: Throwable) {
            null
        }
    }

    suspend fun fetchLatestGitHubErrorLog(
        project: SavedProject,
        token: String,
        usernameHint: String
    ): ApiCheckResult = withContext(Dispatchers.IO) {
        val cleanToken = token.trim()
        if (cleanToken.isEmpty()) {
            return@withContext ApiCheckResult(false, "GitHub PAT is empty", project.lastBuildError)
        }
        try {
            var owner = usernameHint.trim()
            if (owner.isBlank()) {
                val uConn = (URL("https://api.github.com/user").openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    setRequestProperty("Authorization", "Bearer $cleanToken")
                    setRequestProperty("Accept", "application/vnd.github+json")
                    connectTimeout = CONNECT_TIMEOUT_MS
                    readTimeout = 15_000
                }
                val uCode = uConn.responseCode
                val uBody = readStream(if (uCode in 200..299) uConn.inputStream else uConn.errorStream)
                uConn.disconnect()
                if (uCode in 200..299) owner = JSONObject(uBody).optString("login", "")
            }

            val repo = if (project.repoUrl.contains("github.com/")) {
                project.repoUrl.substringAfter("github.com/").trim('/')
            } else {
                "$owner/${sanitizeRepoName(project.name)}"
            }

            val runsUrl = "https://api.github.com/repos/$repo/actions/runs?per_page=5"
            val conn = (URL(runsUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("Authorization", "Bearer $cleanToken")
                setRequestProperty("Accept", "application/vnd.github+json")
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = 20_000
            }
            val code = conn.responseCode
            val body = readStream(if (code in 200..299) conn.inputStream else conn.errorStream)
            conn.disconnect()

            if (code !in 200..299) {
                return@withContext ApiCheckResult(
                    false,
                    "HTTP $code fetching Actions runs",
                    project.lastBuildError.ifBlank { extractApiError(body) }
                )
            }

            val runs = JSONObject(body).optJSONArray("workflow_runs") ?: JSONArray()
            var failedRun: JSONObject? = null
            for (i in 0 until runs.length()) {
                val run = runs.optJSONObject(i) ?: continue
                if (run.optString("conclusion", "").equals("failure", ignoreCase = true)) {
                    failedRun = run
                    break
                }
            }
            if (failedRun == null) {
                return@withContext ApiCheckResult(true, "No failed workflow run found on $repo", project.lastBuildError)
            }

            val runId = failedRun.optLong("id", -1L)
            val runName = failedRun.optString("name", "Workflow")
            val htmlUrl = failedRun.optString("html_url", "")

            val jobsConn = (URL("https://api.github.com/repos/$repo/actions/runs/$runId/jobs").openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("Authorization", "Bearer $cleanToken")
                setRequestProperty("Accept", "application/vnd.github+json")
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = 20_000
            }
            val jobsCode = jobsConn.responseCode
            val jobsBody = readStream(if (jobsCode in 200..299) jobsConn.inputStream else jobsConn.errorStream)
            jobsConn.disconnect()

            val summary = buildString {
                appendLine("Repo: $repo")
                appendLine("Workflow: $runName (#$runId)")
                if (htmlUrl.isNotBlank()) appendLine("URL: $htmlUrl")
                if (project.lastBuildError.isNotBlank()) {
                    appendLine("Last Local Error: ${project.lastBuildError}")
                }
                appendLine("---")
                if (jobsCode in 200..299) {
                    val jobs = JSONObject(jobsBody).optJSONArray("jobs") ?: JSONArray()
                    for (j in 0 until jobs.length()) {
                        val job = jobs.optJSONObject(j) ?: continue
                        if (job.optString("conclusion") == "failure") {
                            appendLine("Job: ${job.optString("name")}")
                            val steps = job.optJSONArray("steps") ?: JSONArray()
                            for (s in 0 until steps.length()) {
                                val step = steps.optJSONObject(s) ?: continue
                                if (step.optString("conclusion") == "failure") {
                                    appendLine("  FAIL Step: ${step.optString("name")} (exit: ${step.optString("conclusion")})")
                                }
                            }
                        }
                    }
                }
            }.trim()

            ApiCheckResult(true, "Fetched failure log for $repo", summary)
        } catch (t: Throwable) {
            ApiCheckResult(false, t.message ?: "Error log fetch failed", project.lastBuildError)
        }
    }

    fun nowTimestamp(): String = currentTimestamp()

    fun createDemoProject(config: BuildConfigState): SavedProject {
        val projectName = config.projectName.trim().ifBlank { "${config.mode.shortLabel}Demo" }
        val file = GeneratedFile(
            path = "README.md",
            content = "# $projectName\nMode: ${config.mode.title}\nSpecs: ${config.summaryLine()}\n"
        )
        return SavedProject(
            id = config.editingProjectId ?: java.util.UUID.randomUUID().toString(),
            name = projectName,
            mode = config.mode,
            summary = "Sample blueprint (${config.summaryLine()})",
            modelUsed = "local-demo",
            createdAt = currentTimestamp(),
            prompt = config.prompt.trim().ifBlank { "Sample project blueprint" },
            files = listOf(file)
        )
    }

    suspend fun testGeminiKey(settings: StudioSettingsState, onLog: (LogLevel, String) -> Unit): ApiCheckResult {
        val key = settings.activeKeys.firstOrNull()?.key ?: settings.geminiApiKey
        onLog(LogLevel.INFO, "Testing Gemini API key...")
        val res = checkApiKey(key)
        onLog(if (res.success) LogLevel.SUCCESS else LogLevel.ERROR, res.message)
        return res
    }

    suspend fun verifyGitHubToken(pat: String, onLog: (LogLevel, String) -> Unit): ApiCheckResult = withContext(Dispatchers.IO) {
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

    private fun callGenerateContent(
        slot: KeyModelSlot,
        prompt: String,
        readTimeoutMs: Int = DEFAULT_READ_TIMEOUT_MS
    ): AttemptResult {
        return if (slot.provider == ApiProvider.GEMINI) {
            callGeminiGenerate(slot, prompt, readTimeoutMs)
        } else {
            callOpenAiCompatibleGenerate(slot, prompt, readTimeoutMs)
        }
    }

    private fun callGeminiGenerate(
        slot: KeyModelSlot,
        prompt: String,
        readTimeoutMs: Int
    ): AttemptResult {
        val tokenBudgets = listOf(16384, 8192)
        var lastAttempt = AttemptResult(ok = false, errorMessage = "Unknown error", retryable = true)

        for (budget in tokenBudgets) {
            var conn: HttpURLConnection? = null
            try {
                val encodedModel = URLEncoder.encode(GeminiModels.normalizeId(slot.model), "UTF-8")
                val encodedKey = URLEncoder.encode(slot.apiKey.trim(), "UTF-8")
                val endpoint = "${slot.baseUrl}/models/$encodedModel:generateContent?key=$encodedKey"

                val payload = JSONObject().apply {
                    put(
                        "contents",
                        JSONArray().put(
                            JSONObject().apply {
                                put("role", "user")
                                put("parts", JSONArray().put(JSONObject().put("text", prompt)))
                            }
                        )
                    )
                    put(
                        "generationConfig",
                        JSONObject().apply {
                            put("temperature", 0.65)
                            put("maxOutputTokens", budget)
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
                    return if (text.isBlank()) {
                        AttemptResult(ok = false, errorMessage = "Empty candidate text returned", retryable = true)
                    } else {
                        AttemptResult(ok = true, text = text, retryable = false)
                    }
                } else {
                    val errMsg = extractApiError(body)
                    val retryable = isRetryableError(code, errMsg)
                    lastAttempt = AttemptResult(ok = false, errorMessage = "HTTP $code: $errMsg", retryable = retryable)
                    if (code == 400 && budget > 8192) continue
                    return lastAttempt
                }
            } catch (_: SocketTimeoutException) {
                return AttemptResult(ok = false, errorMessage = "Timed out after ${readTimeoutMs / 60_000} min", retryable = true)
            } catch (t: Throwable) {
                return AttemptResult(ok = false, errorMessage = t.message ?: t.javaClass.simpleName, retryable = true)
            } finally {
                conn?.disconnect()
            }
        }
        return lastAttempt
    }

    private fun callOpenAiCompatibleGenerate(
        slot: KeyModelSlot,
        prompt: String,
        readTimeoutMs: Int
    ): AttemptResult {
        var conn: HttpURLConnection? = null
        return try {
            val endpoint = "${slot.baseUrl}/chat/completions"
            val payload = JSONObject().apply {
                put("model", GeminiModels.normalizeId(slot.model))
                put("temperature", 0.65)
                put("messages", JSONArray().put(JSONObject().put("role", "user").put("content", prompt)))
            }

            conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = readTimeoutMs
                setRequestProperty("Authorization", "Bearer ${slot.apiKey.trim()}")
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                if (slot.provider == ApiProvider.OPENROUTER) {
                    setRequestProperty("HTTP-Referer", "https://github.com/minxaistudio")
                    setRequestProperty("X-Title", "Minx AI Studio")
                }
                outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
            }

            val code = conn.responseCode
            val body = readStream(if (code in 200..299) conn.inputStream else conn.errorStream)
            if (code in 200..299) {
                val root = JSONObject(body)
                val choices = root.optJSONArray("choices") ?: JSONArray()
                val text = choices.optJSONObject(0)?.optJSONObject("message")?.optString("content", "").orEmpty()
                if (text.isBlank()) {
                    AttemptResult(ok = false, errorMessage = "Empty completion returned", retryable = true)
                } else {
                    AttemptResult(ok = true, text = text, retryable = false)
                }
            } else {
                val errMsg = extractApiError(body)
                AttemptResult(
                    ok = false,
                    errorMessage = "HTTP $code: $errMsg",
                    retryable = isRetryableError(code, errMsg)
                )
            }
        } catch (_: SocketTimeoutException) {
            AttemptResult(ok = false, errorMessage = "Timed out after ${readTimeoutMs / 60_000} min", retryable = true)
        } catch (t: Throwable) {
            AttemptResult(ok = false, errorMessage = t.message ?: t.javaClass.simpleName, retryable = true)
        } finally {
            conn?.disconnect()
        }
    }

    private fun isRetryableError(httpCode: Int, message: String): Boolean {
        val lower = message.lowercase(Locale.US)
        if (lower.contains("api_key_invalid") || lower.contains("api key not valid")) return false
        return when (httpCode) {
            401 -> false
            403 -> lower.contains("model") || lower.contains("quota") || lower.contains("rate")
            404, 408, 429, 500, 502, 503, 504 -> true
            400 -> lower.contains("model") || lower.contains("not supported") || lower.contains("deprecated") || lower.contains("unavailable")
            else -> httpCode >= 500
        }
    }

    private fun isLargeProjectRequest(config: BuildConfigState): Boolean {
        val p = config.prompt.lowercase(Locale.US)
        val num = Regex("\\b(2[0-9]|[3-9][0-9]|1[0-9]{2})\\b").findAll(p).mapNotNull { it.value.toIntOrNull() }.maxOrNull() ?: 0
        return num >= 20 || (p.contains("files") && (p.contains("large") || p.contains("huge") || p.contains("mega") || p.contains("multi")))
    }

    private fun buildGenerationPrompt(config: BuildConfigState, projectName: String, targetFileHint: String): String = """
        You are Minx AI Studio multi-file code generator.
        Build Mode: ${config.mode.title}
        Project Name: $projectName
        Specs: ${specsForConfig(config)}
        Target File Count: $targetFileHint modular files.

        User Request:
        ${config.prompt.trim()}

        Return ONLY a valid JSON object (no markdown fences):
        {
          "name": "$projectName",
          "summary": "Short summary",
          "files": [
            { "path": "relative/path/File.ext", "content": "full compilable content" }
          ]
        }
    """.trimIndent()

    private fun buildManifestPrompt(config: BuildConfigState, projectName: String, targetCount: Int): String = """
        Design a modular project file manifest for "$projectName" (${config.mode.title}, ${specsForConfig(config)}).
        Request: ${config.prompt.trim()}

        Return ONLY valid JSON (no markdown fences):
        { "files": [ { "path": "path/to/File.ext", "purpose": "short role" } ] }
        Include roughly $targetCount distinct files.
    """.trimIndent()

    private fun buildBatchPrompt(
        config: BuildConfigState,
        projectName: String,
        batch: List<PlannedFile>,
        existingPaths: Collection<String>
    ): String {
        val fileList = batch.joinToString("\n") { "- ${it.path}: ${it.purpose}" }
        return """
            Generate complete contents for ONLY these files of "$projectName" (${config.mode.title}, ${specsForConfig(config)}):
            $fileList

            Existing paths: ${existingPaths.take(25).joinToString(", ")}
            Request: ${config.prompt.trim()}

            Return ONLY valid JSON (no markdown fences):
            { "name": "$projectName", "files": [ { "path": "exact/path", "content": "full content" } ] }
        """.trimIndent()
    }

    private fun specsForConfig(config: BuildConfigState): String = when (config.mode) {
        BuildMode.PLUGIN -> "Platform: ${config.pluginPlatform} | MC: ${config.pluginVersion} | Java: ${config.pluginJava}"
        BuildMode.MOD -> "Loader: ${config.modLoader} | MC: ${config.modVersion} | Java: ${config.modJava}"
        BuildMode.APP -> "Target: ${config.appTarget} | Stack: ${config.appStack}"
        BuildMode.SCRIPT -> "Type: ${config.scriptType} | Env: ${config.scriptEnv}"
        BuildMode.LAUNCHER -> "Edition: ${config.launcherEdition} | Platform: ${config.launcherPlatform} | Version: ${config.launcherVersion}"
    }

    private fun parseManifest(rawText: String, config: BuildConfigState): List<PlannedFile> {
        val cleaned = stripCodeFences(rawText)
        val out = mutableListOf<PlannedFile>()
        try {
            val start = cleaned.indexOf('{')
            val end = cleaned.lastIndexOf('}')
            if (start >= 0 && end > start) {
                val arr = JSONObject(cleaned.substring(start, end + 1)).optJSONArray("files")
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val p = normalizePath(obj.optString("path", ""))
                        if (p.isNotBlank()) out.add(PlannedFile(p, obj.optString("purpose", "module")))
                    }
                }
            }
        } catch (_: Throwable) {
        }
        return if (out.isNotEmpty()) out.distinctBy { it.path } else defaultManifestForMode(config, 28)
    }

    private fun defaultManifestForMode(config: BuildConfigState, count: Int): List<PlannedFile> {
        val base = when (config.mode) {
            BuildMode.PLUGIN -> listOf(
                "pom.xml", "src/main/resources/plugin.yml", "src/main/resources/config.yml",
                "src/main/java/com/minx/plugin/CorePlugin.java",
                "src/main/java/com/minx/plugin/gui/GuiManager.java",
                "src/main/java/com/minx/plugin/gui/MainHubGui.java",
                "src/main/java/com/minx/plugin/gui/KitsGui.java",
                "src/main/java/com/minx/plugin/gui/HomesGui.java",
                "src/main/java/com/minx/plugin/gui/WarpsGui.java",
                "src/main/java/com/minx/plugin/gui/SettingsGui.java",
                "src/main/java/com/minx/plugin/listeners/InventoryClickListener.java",
                "src/main/java/com/minx/plugin/commands/MenuCommand.java",
                "src/main/java/com/minx/plugin/managers/PlayerDataManager.java",
                "src/main/java/com/minx/plugin/utils/ColorUtil.java",
                "README.md"
            )
            else -> listOf("README.md", "src/main/Main.kt", "config.json")
        }
        return base.take(count).map { PlannedFile(it, "module") }
    }

    private fun parseProjectOutput(
        rawText: String,
        config: BuildConfigState,
        modelUsed: String,
        preferredName: String
    ): SavedProject {
        val cleaned = stripCodeFences(rawText)
        val files = linkedMapOf<String, GeneratedFile>()
        var name = preferredName
        var summary = "Generated with $modelUsed (${config.mode.title})"

        try {
            val s = cleaned.indexOf('{')
            val e = cleaned.lastIndexOf('}')
            if (s >= 0 && e > s) {
                val obj = JSONObject(cleaned.substring(s, e + 1))
                name = obj.optString("name", preferredName).trim().ifBlank { preferredName }
                summary = obj.optString("summary", summary).trim().ifBlank { summary }
                val arr = obj.optJSONArray("files")
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val f = arr.optJSONObject(i) ?: continue
                        val p = normalizePath(f.optString("path", ""))
                        val c = f.optString("content", "")
                        if (p.isNotEmpty() && c.isNotBlank()) files[p] = GeneratedFile(p, c)
                    }
                }
            }
        } catch (_: Throwable) {
        }

        if (files.isEmpty()) {
            val fenceRegex = Regex("```([a-zA-Z0-9_-]*)\\s*\\n([\\s\\S]*?)```")
            var idx = 1
            for (m in fenceRegex.findAll(rawText)) {
                val lang = m.groupValues[1].lowercase(Locale.US)
                val body = m.groupValues[2].trim()
                if (body.isBlank()) continue
                val ext = when (lang) {
                    "java" -> "java"
                    "kt", "kotlin" -> "kt"
                    "xml" -> "xml"
                    "yml", "yaml" -> "yml"
                    "sh" -> "sh"
                    "json" -> "json"
                    else -> "txt"
                }
                val p = "module_$idx.$ext"
                files[p] = GeneratedFile(p, body)
                idx++
            }
        }

        if (files.isEmpty()) {
            files["README_OUTPUT.txt"] = GeneratedFile("README_OUTPUT.txt", rawText.trim())
        }

        return SavedProject(
            name = name,
            mode = config.mode,
            summary = summary,
            modelUsed = modelUsed,
            createdAt = currentTimestamp(),
            prompt = config.prompt.trim(),
            files = files.values.toList()
        )
    }

    private fun normalizePath(raw: String): String = raw.trim().replace('\\', '/').trimStart('/')

    private fun stripCodeFences(text: String): String {
        val trimmed = text.trim()
        if (trimmed.startsWith("```")) {
            val nl = trimmed.indexOf('\n')
            val withoutOpen = if (nl >= 0) trimmed.substring(nl + 1) else trimmed
            return withoutOpen.removeSuffix("```").trim()
        }
        return trimmed
    }

    private fun extractGeneratedText(body: String): String {
        return try {
            val root = JSONObject(body)
            val candidates = root.optJSONArray("candidates") ?: return ""
            if (candidates.length() == 0) return ""
            val parts = candidates.optJSONObject(0)?.optJSONObject("content")?.optJSONArray("parts") ?: return ""
            buildString {
                for (i in 0 until parts.length()) {
                    val t = parts.optJSONObject(i)?.optString("text", "").orEmpty()
                    if (t.isNotEmpty()) append(t)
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
            root.optJSONObject("error")?.optString("message", "")?.takeIf { it.isNotBlank() }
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
        val cleaned = raw.trim().lowercase(Locale.US).replace(Regex("[^a-z0-9._-]+"), "-").trim('-')
        return cleaned.ifBlank { "minx-ai-project" }
    }

    private fun currentTimestamp(): String = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
}
