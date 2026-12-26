package com.minxaistudio.app.engine

import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

/**
 * Exact Gemini model fallback order as required:
 * 1. gemini-4-helium
 * 2. gemini-3.8-flash
 * 3. gemini-4-hydrogen
 * 4. gemini-3.5-flash-lite
 * 5. gemini-4-neon
 * 6. gemini-3.1-pro-preview
 */
val GEMINI_FALLBACK_MODELS = listOf(
    "gemini-4-helium",
    "gemini-3.8-flash",
    "gemini-4-hydrogen",
    "gemini-3.5-flash-lite",
    "gemini-4-neon",
    "gemini-3.1-pro-preview"
)

sealed class GeminiResult {
    data class Success(val modelUsed: String, val content: String) : GeminiResult()
    data class Error(val message: String) : GeminiResult()
}

object GeminiEngine {
    private const val REQUEST_TIMEOUT_MS = 140_000

    suspend fun executeAutonomousGeneration(
        apiKey: String,
        prompt: String,
        onLog: (message: String) -> Unit,
        onModelSwitched: (model: String) -> Unit
    ): GeminiResult {
        if (apiKey.isBlank()) {
            onLog("[ENGINE] No Gemini API key provided. Running autonomous local mock pipeline.")
            delay(1200)
            return GeminiResult.Success("local-synthetic-engine", "Synthetic scaffold generated.")
        }

        for ((index, model) in GEMINI_FALLBACK_MODELS.withIndex()) {
            onModelSwitched(model)
            onLog("[GEMINI] [Candidate ${index + 1}/${GEMINI_FALLBACK_MODELS.size}] Invoking $model...")

            var attemptResult: GeminiResult? = null
            val completedInTime = withTimeoutOrNull(REQUEST_TIMEOUT_MS.toLong()) {
                attemptResult = callModelApi(apiKey, model, prompt, onLog)
            }

            if (completedInTime == null) {
                onLog("[GEMINI] Timeout on $model after ${REQUEST_TIMEOUT_MS / 1000}s. Short backoff (2s)...")
                delay(2000)
                continue
            }

            when (val res = attemptResult) {
                is GeminiResult.Success -> {
                    onLog("[GEMINI] Received valid response from $model!")
                    return res
                }
                is GeminiResult.Error -> {
                    onLog("[GEMINI] $model failed: ${res.message}. Short backoff (2.5s) to next candidate.")
                    delay(2500)
                }
                null -> {}
            }
        }

        return GeminiResult.Error("All 6 Gemini fallback models exhausted without valid output.")
    }

    private fun callModelApi(
        apiKey: String,
        model: String,
        prompt: String,
        onLog: (String) -> Unit
    ): GeminiResult {
        var connection: HttpURLConnection? = null
        return try {
            val endpoint = "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$apiKey"
            val url = URL(endpoint)
            connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.connectTimeout = 30_000
            connection.readTimeout = REQUEST_TIMEOUT_MS
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            connection.doOutput = true

            val sanitizedPrompt = prompt
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\r", "\\r")
                .replace("\n", "\\n")
                .replace("\t", "\\t")
            val requestBody = """{"contents":[{"parts":[{"text":"$sanitizedPrompt"}]}]}"""

            OutputStreamWriter(connection.outputStream, "UTF-8").use { writer ->
                writer.write(requestBody)
                writer.flush()
            }

            val responseCode = connection.responseCode
            if (responseCode in 200..299) {
                val resp = BufferedReader(InputStreamReader(connection.inputStream, "UTF-8")).use { it.readText() }
                GeminiResult.Success(model, resp)
            } else {
                val errorText = connection.errorStream?.let { stream ->
                    BufferedReader(InputStreamReader(stream, "UTF-8")).use { it.readText() }
                } ?: "HTTP $responseCode"
                onLog("[GEMINI] HTTP $responseCode from $model")
                GeminiResult.Error("HTTP $responseCode: ${errorText.take(240)}")
            }
        } catch (e: Exception) {
            GeminiResult.Error(e.message ?: e::class.simpleName ?: "Unknown network error")
        } finally {
            connection?.disconnect()
        }
    }
}
