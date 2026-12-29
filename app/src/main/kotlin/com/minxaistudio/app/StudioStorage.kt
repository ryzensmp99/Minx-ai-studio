package com.minxaistudio.app

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class StudioStorage(context: Context) {

    private val prefs: SharedPreferences? = try {
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    } catch (t: Throwable) {
        Log.e(TAG, "Failed to open SharedPreferences", t)
        null
    }

    fun loadSettings(): StudioSettingsState {
        return try {
            val p = prefs ?: return StudioSettingsState()

            val legacyKey = p.getString(KEY_GEMINI_API_KEY, "")?.trim().orEmpty()
            val apiKeys = parseApiKeys(p.getString(KEY_API_KEYS, "[]") ?: "[]", legacyKey)

            val discoveredModels = GeminiModels.filterFallbackModels(
                parseStringList(p.getString(KEY_DISCOVERED_MODELS, "[]") ?: "[]")
            )
            val legacyExtras = GeminiModels.filterFallbackModels(
                parseStringList(p.getString(KEY_EXTRA_MODELS, "[]") ?: "[]")
            )
            val mergedDiscovered = if (discoveredModels.isNotEmpty()) discoveredModels else legacyExtras

            val modelOrder = GeminiModels.filterFallbackModels(
                parseStringList(p.getString(KEY_MODEL_ORDER, "[]") ?: "[]")
            )
            val deletedModels = parseStringList(p.getString(KEY_DELETED_MODELS, "[]") ?: "[]")

            val githubPat = p.getString(KEY_GITHUB_PAT, "")?.trim().orEmpty()
            val githubOwnerHint = p.getString(KEY_GITHUB_OWNER, "")?.trim().orEmpty()
            val githubUsername = p.getString(KEY_GITHUB_USERNAME, "")?.trim()
                ?.takeIf { it.isNotBlank() }
                ?: githubOwnerHint

            val savedModel = GeminiModels.normalizeId(p.getString(KEY_DEFAULT_MODEL, "")?.trim().orEmpty())
                .takeIf { it.isNotBlank() && !GeminiModels.isArgonExcluded(it) }
                .orEmpty()

            val base = StudioSettingsState(
                geminiApiKey = apiKeys.firstOrNull { it.enabled }?.key ?: legacyKey,
                apiKeys = apiKeys,
                githubPat = githubPat,
                githubUsername = githubUsername,
                githubOwnerHint = githubOwnerHint,
                defaultModel = savedModel,
                smartFallbackEnabled = p.getBoolean(KEY_SMART_FALLBACK, true),
                discoveredModels = mergedDiscovered,
                modelOrder = modelOrder,
                deletedModels = deletedModels,
                maxAttempts = p.getInt(KEY_MAX_ATTEMPTS, 7).coerceIn(1, 100),
                themePresetId = p.getString(KEY_THEME_PRESET, "cyber_void") ?: "cyber_void",
                accentHex = p.getString(KEY_ACCENT_HEX, "#00E5FF") ?: "#00E5FF",
                liquidButtonHex = p.getString(KEY_BUTTON_HEX, "#6366F1") ?: "#6366F1",
                secondaryHex = p.getString(KEY_SECONDARY_HEX, "#A855F7") ?: "#A855F7",
                bgTopHex = p.getString(KEY_BG_TOP_HEX, "#050918") ?: "#050918",
                bgBottomHex = p.getString(KEY_BG_BOTTOM_HEX, "#0D0720") ?: "#0D0720",
                glowIntensity = p.getFloat(KEY_GLOW_INTENSITY, 0.80f).coerceIn(0.25f, 1.0f),
                requestTimeoutMinutes = p.getInt(KEY_REQUEST_TIMEOUT_MINUTES, 20).coerceIn(1, 120)
            )

            val effective = base.effectiveModels
            val resolvedDefault = when {
                effective.isEmpty() -> ""
                base.defaultModel.isNotBlank() && effective.any { it.equals(base.defaultModel, ignoreCase = true) } ->
                    effective.first { it.equals(base.defaultModel, ignoreCase = true) }
                else -> effective.first()
            }
            base.copy(defaultModel = resolvedDefault)
        } catch (t: Throwable) {
            Log.e(TAG, "Failed to load settings, using defaults", t)
            StudioSettingsState()
        }
    }

    fun saveSettings(state: StudioSettingsState) {
        try {
            val normalizedKeys = state.apiKeys
                .map { entry ->
                    val provider = ApiProvider.fromId(entry.provider.id)
                    val cleanUrl = entry.baseUrl.trim().trimEnd('/').ifBlank { provider.defaultBaseUrl }
                    entry.copy(
                        id = entry.id.ifBlank { UUID.randomUUID().toString() },
                        label = entry.label.trim().ifBlank { "Key" },
                        key = entry.key.trim(),
                        provider = provider,
                        baseUrl = cleanUrl
                    )
                }
                .filter { it.key.isNotBlank() }

            val fallbackKey = normalizedKeys.firstOrNull { it.enabled }?.key
                ?: state.geminiApiKey.trim()

            val keysArr = JSONArray()
            normalizedKeys.forEach { entry ->
                keysArr.put(
                    JSONObject().apply {
                        put("id", entry.id)
                        put("label", entry.label)
                        put("key", entry.key)
                        put("enabled", entry.enabled)
                        put("provider", entry.provider.id)
                        put("baseUrl", entry.baseUrl)
                    }
                )
            }

            val username = state.githubUsername.trim().ifBlank { state.githubOwnerHint.trim() }
            val cleanDiscovered = GeminiModels.filterFallbackModels(state.discoveredModels)
            val cleanOrder = GeminiModels.filterFallbackModels(state.modelOrder)
            val cleanDefault = GeminiModels.normalizeId(state.defaultModel)
                .takeIf { it.isNotBlank() && !GeminiModels.isArgonExcluded(it) }
                .orEmpty()

            prefs?.edit()
                ?.putString(KEY_GEMINI_API_KEY, fallbackKey)
                ?.putString(KEY_API_KEYS, keysArr.toString())
                ?.putString(KEY_GITHUB_PAT, state.githubPat.trim())
                ?.putString(KEY_GITHUB_USERNAME, username)
                ?.putString(KEY_GITHUB_OWNER, username)
                ?.putString(KEY_DEFAULT_MODEL, cleanDefault)
                ?.putBoolean(KEY_SMART_FALLBACK, state.smartFallbackEnabled)
                ?.putString(KEY_DISCOVERED_MODELS, toJsonArray(cleanDiscovered).toString())
                ?.putString(KEY_EXTRA_MODELS, toJsonArray(cleanDiscovered).toString())
                ?.putString(KEY_MODEL_ORDER, toJsonArray(cleanOrder).toString())
                ?.putString(KEY_DELETED_MODELS, toJsonArray(state.deletedModels).toString())
                ?.putInt(KEY_MAX_ATTEMPTS, state.maxAttempts.coerceIn(1, 100))
                ?.putString(KEY_THEME_PRESET, state.themePresetId)
                ?.putString(KEY_ACCENT_HEX, state.accentHex)
                ?.putString(KEY_BUTTON_HEX, state.liquidButtonHex)
                ?.putString(KEY_SECONDARY_HEX, state.secondaryHex)
                ?.putString(KEY_BG_TOP_HEX, state.bgTopHex)
                ?.putString(KEY_BG_BOTTOM_HEX, state.bgBottomHex)
                ?.putFloat(KEY_GLOW_INTENSITY, state.glowIntensity.coerceIn(0.25f, 1.0f))
                ?.putInt(KEY_REQUEST_TIMEOUT_MINUTES, state.requestTimeoutMinutes.coerceIn(1, 120))
                ?.apply()
        } catch (t: Throwable) {
            Log.e(TAG, "Failed to save settings", t)
        }
    }

    fun loadProjects(): List<SavedProject> {
        return try {
            val raw = prefs?.getString(KEY_PROJECTS, "[]") ?: "[]"
            val arr = JSONArray(raw)
            val list = mutableListOf<SavedProject>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val modeName = obj.optString("mode", BuildMode.PLUGIN.name)
                val mode = BuildMode.entries.firstOrNull { it.name == modeName } ?: BuildMode.PLUGIN
                val filesArr = obj.optJSONArray("files") ?: JSONArray()
                val files = mutableListOf<GeneratedFile>()
                for (j in 0 until filesArr.length()) {
                    val fObj = filesArr.optJSONObject(j) ?: continue
                    val path = fObj.optString("path", "")
                    val content = fObj.optString("content", "")
                    if (path.isNotBlank()) {
                        files.add(GeneratedFile(path = path, content = content))
                    }
                }
                list.add(
                    SavedProject(
                        id = obj.optString("id", UUID.randomUUID().toString()),
                        name = obj.optString("name", "Untitled Project"),
                        mode = mode,
                        summary = obj.optString("summary", ""),
                        modelUsed = obj.optString("modelUsed", ""),
                        prompt = obj.optString("prompt", ""),
                        createdAt = obj.optString("createdAt", ""),
                        files = files,
                        repoUrl = obj.optString("repoUrl", ""),
                        lastBuildError = obj.optString("lastBuildError", "")
                    )
                )
            }
            list
        } catch (t: Throwable) {
            Log.e(TAG, "Failed to load projects", t)
            emptyList()
        }
    }

    fun saveProjects(projects: List<SavedProject>) {
        try {
            val arr = JSONArray()
            projects.take(MAX_SAVED_PROJECTS).forEach { project ->
                val obj = JSONObject()
                obj.put("id", project.id)
                obj.put("name", project.name)
                obj.put("mode", project.mode.name)
                obj.put("summary", project.summary)
                obj.put("modelUsed", project.modelUsed)
                obj.put("prompt", project.prompt)
                obj.put("createdAt", project.createdAt)
                obj.put("repoUrl", project.repoUrl)
                obj.put("lastBuildError", project.lastBuildError)
                val filesArr = JSONArray()
                project.files.forEach { file ->
                    val fObj = JSONObject()
                    fObj.put("path", file.path)
                    fObj.put("content", file.content)
                    filesArr.put(fObj)
                }
                obj.put("files", filesArr)
                arr.put(obj)
            }
            prefs?.edit()?.putString(KEY_PROJECTS, arr.toString())?.apply()
        } catch (t: Throwable) {
            Log.e(TAG, "Failed to save projects", t)
        }
    }

    fun resetThemeOnly(current: StudioSettingsState): StudioSettingsState {
        val updated = current.copy(
            themePresetId = "cyber_void",
            accentHex = "#00E5FF",
            liquidButtonHex = "#6366F1",
            secondaryHex = "#A855F7",
            bgTopHex = "#050918",
            bgBottomHex = "#0D0720",
            glowIntensity = 0.80f
        )
        saveSettings(updated)
        return updated
    }

    private fun parseApiKeys(rawJson: String, legacyKey: String): List<ApiKeyEntry> {
        val result = mutableListOf<ApiKeyEntry>()
        try {
            val arr = JSONArray(rawJson)
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val key = obj.optString("key", "").trim()
                if (key.isBlank()) continue
                val provider = ApiProvider.fromId(obj.optString("provider", ApiProvider.GEMINI.id))
                val baseUrl = obj.optString("baseUrl", provider.defaultBaseUrl).trim().trimEnd('/')
                    .ifBlank { provider.defaultBaseUrl }
                result.add(
                    ApiKeyEntry(
                        id = obj.optString("id", UUID.randomUUID().toString()),
                        label = obj.optString("label", "Key ${i + 1}").ifBlank { "Key ${i + 1}" },
                        key = key,
                        enabled = obj.optBoolean("enabled", true),
                        provider = provider,
                        baseUrl = baseUrl
                    )
                )
            }
        } catch (_: Throwable) {
        }
        if (result.isEmpty() && legacyKey.isNotBlank()) {
            result.add(
                ApiKeyEntry(
                    id = "legacy_primary",
                    label = "Primary",
                    key = legacyKey,
                    enabled = true,
                    provider = ApiProvider.GEMINI,
                    baseUrl = ApiProvider.GEMINI.defaultBaseUrl
                )
            )
        }
        return result.distinctBy { "${it.provider.id}:${it.baseUrl}:${it.key}" }
    }

    private fun parseStringList(rawJson: String): List<String> {
        val out = mutableListOf<String>()
        try {
            val arr = JSONArray(rawJson)
            for (i in 0 until arr.length()) {
                val item = GeminiModels.normalizeId(arr.optString(i, ""))
                if (item.isNotBlank() && out.none { it.equals(item, ignoreCase = true) }) {
                    out.add(item)
                }
            }
        } catch (_: Throwable) {
        }
        return out
    }

    private fun toJsonArray(items: List<String>): JSONArray {
        val arr = JSONArray()
        items.map { GeminiModels.normalizeId(it) }
            .filter { it.isNotBlank() }
            .distinctBy { it.lowercase() }
            .forEach { arr.put(it) }
        return arr
    }

    companion object {
        private const val TAG = "StudioStorage"
        private const val PREFS_NAME = "minx_ai_studio_prefs_v2"
        private const val MAX_SAVED_PROJECTS = 40

        private const val KEY_GEMINI_API_KEY = "gemini_api_key"
        private const val KEY_API_KEYS = "api_keys_vault"
        private const val KEY_GITHUB_PAT = "github_pat"
        private const val KEY_GITHUB_USERNAME = "github_username"
        private const val KEY_GITHUB_OWNER = "github_owner"
        private const val KEY_DEFAULT_MODEL = "default_model"
        private const val KEY_SMART_FALLBACK = "smart_fallback"
        private const val KEY_DISCOVERED_MODELS = "discovered_models"
        private const val KEY_EXTRA_MODELS = "extra_models"
        private const val KEY_MODEL_ORDER = "model_order"
        private const val KEY_DELETED_MODELS = "deleted_models"
        private const val KEY_MAX_ATTEMPTS = "max_attempts"
        private const val KEY_THEME_PRESET = "theme_preset"
        private const val KEY_ACCENT_HEX = "accent_hex"
        private const val KEY_BUTTON_HEX = "button_hex"
        private const val KEY_SECONDARY_HEX = "secondary_hex"
        private const val KEY_BG_TOP_HEX = "bg_top_hex"
        private const val KEY_BG_BOTTOM_HEX = "bg_bottom_hex"
        private const val KEY_GLOW_INTENSITY = "glow_intensity"
        private const val KEY_REQUEST_TIMEOUT_MINUTES = "request_timeout_minutes"
        private const val KEY_PROJECTS = "saved_projects"
    }
}
