package com.minxaistudio.app.storage

import android.content.Context
import android.content.SharedPreferences

actual class PlatformStorage(context: Context) {
    private val prefs: SharedPreferences = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    actual fun getGitHubToken(): String = prefs.getString(KEY_GITHUB_TOKEN, "") ?: ""

    actual fun setGitHubToken(token: String) {
        prefs.edit().putString(KEY_GITHUB_TOKEN, token.trim()).apply()
    }

    actual fun getGeminiApiKey(): String = prefs.getString(KEY_GEMINI_API_KEY, "") ?: ""

    actual fun setGeminiApiKey(key: String) {
        prefs.edit().putString(KEY_GEMINI_API_KEY, key.trim()).apply()
    }

    actual fun getSelectedThemeId(): String =
        prefs.getString(KEY_SELECTED_THEME, DEFAULT_THEME_ID) ?: DEFAULT_THEME_ID

    actual fun setSelectedThemeId(themeId: String) {
        prefs.edit().putString(KEY_SELECTED_THEME, themeId).apply()
    }

    actual fun clearCredentials() {
        prefs.edit()
            .remove(KEY_GITHUB_TOKEN)
            .remove(KEY_GEMINI_API_KEY)
            .apply()
    }

    private companion object {
        const val PREFS_NAME = "minx_ai_studio_prefs"
        const val KEY_GITHUB_TOKEN = "github_token"
        const val KEY_GEMINI_API_KEY = "gemini_api_key"
        const val KEY_SELECTED_THEME = "selected_theme_id"
        const val DEFAULT_THEME_ID = "obsidian_neon"
    }
}
