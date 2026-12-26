package com.minxaistudio.app.storage

expect class PlatformStorage {
    fun getGitHubToken(): String
    fun setGitHubToken(token: String)
    fun getGeminiApiKey(): String
    fun setGeminiApiKey(key: String)
    fun getSelectedThemeId(): String
    fun setSelectedThemeId(themeId: String)
    fun clearCredentials()
}
