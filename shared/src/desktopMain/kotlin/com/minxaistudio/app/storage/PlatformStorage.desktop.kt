package com.minxaistudio.app.storage

import java.io.File
import java.util.Properties
import java.util.prefs.Preferences

actual class PlatformStorage {
    private val prefs: Preferences = Preferences.userRoot().node("com.minxaistudio.app")
    private val configFile: File = File(System.getProperty("user.home"), ".minxaistudio/studio.properties")

    init {
        runCatching {
            configFile.parentFile?.mkdirs()
            if (!configFile.exists()) {
                configFile.createNewFile()
            }
        }
    }

    actual fun getGitHubToken(): String = readValue(KEY_GITHUB_TOKEN, "")

    actual fun setGitHubToken(token: String) {
        writeValue(KEY_GITHUB_TOKEN, token.trim())
    }

    actual fun getGeminiApiKey(): String = readValue(KEY_GEMINI_API_KEY, "")

    actual fun setGeminiApiKey(key: String) {
        writeValue(KEY_GEMINI_API_KEY, key.trim())
    }

    actual fun getSelectedThemeId(): String = readValue(KEY_SELECTED_THEME, DEFAULT_THEME_ID)

    actual fun setSelectedThemeId(themeId: String) {
        writeValue(KEY_SELECTED_THEME, themeId)
    }

    actual fun clearCredentials() {
        writeValue(KEY_GITHUB_TOKEN, "")
        writeValue(KEY_GEMINI_API_KEY, "")
    }

    private fun readValue(key: String, default: String): String {
        val fromPrefs = runCatching { prefs.get(key, null) }.getOrNull()
        if (!fromPrefs.isNullOrEmpty()) return fromPrefs
        val props = loadProperties()
        return props.getProperty(key, default) ?: default
    }

    private fun writeValue(key: String, value: String) {
        runCatching {
            if (value.isEmpty()) {
                prefs.remove(key)
            } else {
                prefs.put(key, value)
            }
            prefs.flush()
        }
        runCatching {
            val props = loadProperties()
            if (value.isEmpty()) {
                props.remove(key)
            } else {
                props.setProperty(key, value)
            }
            configFile.outputStream().use { out ->
                props.store(out, "Minx AI Studio Local Configuration")
            }
        }
    }

    private fun loadProperties(): Properties {
        val props = Properties()
        runCatching {
            if (configFile.exists()) {
                configFile.inputStream().use { input ->
                    props.load(input)
                }
            }
        }
        return props
    }

    private companion object {
        const val KEY_GITHUB_TOKEN = "github_token"
        const val KEY_GEMINI_API_KEY = "gemini_api_key"
        const val KEY_SELECTED_THEME = "selected_theme_id"
        const val DEFAULT_THEME_ID = "obsidian_neon"
    }
}
