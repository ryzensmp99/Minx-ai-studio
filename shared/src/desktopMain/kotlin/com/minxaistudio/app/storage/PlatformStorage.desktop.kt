package com.minxaistudio.app.storage

import java.util.prefs.Preferences

actual class PlatformStorage {
    private val prefs: Preferences = Preferences.userNodeForPackage(PlatformStorage::class.java)

    actual fun getGitHubToken(): String = prefs.get(KEY_GITHUB_TOKEN, "")

    actual fun setGitHubToken(token: String) {
        prefs.put(KEY_GITHUB_TOKEN, token.trim())
    }

    actual fun getGeminiApiKey(): String = prefs.get(KEY_GEMINI_API_KEY, "")

    actual fun setGeminiApiKey(key: String) {
        prefs.put(KEY_GEMINI_API_KEY, key.trim())
    }

    actual fun getSelectedThemeId(): String =
        prefs.get(KEY_SELECTED_THEME, DEFAULT_THEME_ID)

    actual fun setSelectedThemeId(themeId: String) {
        prefs.put(KEY_SELECTED_THEME, themeId)
    }

    actual fun clearCredentials() {
        prefs.remove(KEY_GITHUB_TOKEN)
        prefs.remove(KEY_GEMINI_API_KEY)
    }

    private companion object {
        const val KEY_GITHUB_TOKEN = "github_token"
        const val KEY_GEMINI_API_KEY = "gemini_api_key"
        const val KEY_SELECTED_THEME = "selected_theme_id"
        const val DEFAULT_THEME_ID = "neon_purple"
    }
}
