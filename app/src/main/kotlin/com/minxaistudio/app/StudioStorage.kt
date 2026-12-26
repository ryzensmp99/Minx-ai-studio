package com.minxaistudio.app

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import org.json.JSONArray
import org.json.JSONObject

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
            val extrasJson = p.getString(KEY_EXTRA_MODELS, "[]") ?: "[]"
            val extras = mutableListOf<String>()
            try {
                val arr = JSONArray(extrasJson)
                for (i in 0 until arr.length()) {
                    val item = arr.optString(i, "").trim()
                    if (item.isNotEmpty()) extras.add(item)
                }
            } catch (_: Throwable) {
            }

            val savedModel = p.getString(KEY_DEFAULT_MODEL, GeminiModels.DEFAULT_MODEL)
                ?.trim()
                ?.takeIf { it.isNotEmpty() }
                ?: GeminiModels.DEFAULT_MODEL

            StudioSettingsState(
                geminiApiKey = p.getString(KEY_GEMINI_API_KEY, "") ?: "",
                githubPat = p.getString(KEY_GITHUB_PAT, "") ?: "",
                githubOwnerHint = p.getString(KEY_GITHUB_OWNER, "") ?: "",
                defaultModel = savedModel,
                smartFallbackEnabled = p.getBoolean(KEY_SMART_FALLBACK, true),
                extraModels = extras,
                themePresetId = p.getString(KEY_THEME_PRESET, "cyber_void") ?: "cyber_void",
                accentHex = p.getString(KEY_ACCENT_HEX, "#00E5FF") ?: "#00E5FF",
                liquidButtonHex = p.getString(KEY_BUTTON_HEX, "#6366F1") ?: "#6366F1",
                secondaryHex = p.getString(KEY_SECONDARY_HEX, "#A855F7") ?: "#A855F7",
                bgTopHex = p.getString(KEY_BG_TOP_HEX, "#050918") ?: "#050918",
                bgBottomHex = p.getString(KEY_BG_BOTTOM_HEX, "#0D0720") ?: "#0D0720",
                glowIntensity = p.getFloat(KEY_GLOW_INTENSITY, 0.80f).coerceIn(0.25f, 1.0f)
            )
        } catch (t: Throwable) {
            Log.e(TAG, "Failed to load settings, using defaults", t)
            StudioSettingsState()
        }
    }

    fun saveSettings(state: StudioSettingsState) {
        try {
            val arr = JSONArray()
            state.extraModels.forEach { arr.put(it) }
            prefs?.edit()
                ?.putString(KEY_GEMINI_API_KEY, state.geminiApiKey.trim())
                ?.putString(KEY_GITHUB_PAT, state.githubPat.trim())
                ?.putString(KEY_GITHUB_OWNER, state.githubOwnerHint.trim())
                ?.putString(KEY_DEFAULT_MODEL, state.defaultModel.trim().ifBlank { GeminiModels.DEFAULT_MODEL })
                ?.putBoolean(KEY_SMART_FALLBACK, state.smartFallbackEnabled)
                ?.putString(KEY_EXTRA_MODELS, arr.toString())
                ?.putString(KEY_THEME_PRESET, state.themePresetId)
                ?.putString(KEY_ACCENT_HEX, state.accentHex)
                ?.putString(KEY_BUTTON_HEX, state.liquidButtonHex)
                ?.putString(KEY_SECONDARY_HEX, state.secondaryHex)
                ?.putString(KEY_BG_TOP_HEX, state.bgTopHex)
                ?.putString(KEY_BG_BOTTOM_HEX, state.bgBottomHex)
                ?.putFloat(KEY_GLOW_INTENSITY, state.glowIntensity.coerceIn(0.25f, 1.0f))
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
                        id = obj.optString("id", java.util.UUID.randomUUID().toString()),
                        name = obj.optString("name", "Untitled Project"),
                        mode = mode,
                        summary = obj.optString("summary", ""),
                        modelUsed = obj.optString("modelUsed", GeminiModels.DEFAULT_MODEL),
                        prompt = obj.optString("prompt", ""),
                        description = obj.optString("description", ""),
                        createdAt = obj.optString("createdAt", ""),
                        files = files,
                        githubUrl = obj.optString("githubUrl", "")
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
                obj.put("description", project.description)
                obj.put("createdAt", project.createdAt)
                obj.put("githubUrl", project.githubUrl)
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
        val preset = ThemeCatalog.PRESETS.first()
        val updated = current.copy(
            themePresetId = preset.id,
            accentHex = preset.accentHex,
            liquidButtonHex = preset.liquidButtonHex,
            secondaryHex = preset.secondaryHex,
            bgTopHex = preset.bgTopHex,
            bgBottomHex = preset.bgBottomHex,
            glowIntensity = preset.glowIntensity
        )
        saveSettings(updated)
        return updated
    }

    companion object {
        private const val TAG = "StudioStorage"
        private const val PREFS_NAME = "minx_ai_studio_prefs_v2"
        private const val MAX_SAVED_PROJECTS = 40

        private const val KEY_GEMINI_API_KEY = "gemini_api_key"
        private const val KEY_GITHUB_PAT = "github_pat"
        private const val KEY_GITHUB_OWNER = "github_owner"
        private const val KEY_DEFAULT_MODEL = "default_model"
        private const val KEY_SMART_FALLBACK = "smart_fallback"
        private const val KEY_EXTRA_MODELS = "extra_models"
        private const val KEY_THEME_PRESET = "theme_preset"
        private const val KEY_ACCENT_HEX = "accent_hex"
        private const val KEY_BUTTON_HEX = "button_hex"
        private const val KEY_SECONDARY_HEX = "secondary_hex"
        private const val KEY_BG_TOP_HEX = "bg_top_hex"
        private const val KEY_BG_BOTTOM_HEX = "bg_bottom_hex"
        private const val KEY_GLOW_INTENSITY = "glow_intensity"
        private const val KEY_PROJECTS = "saved_projects"
    }
}
