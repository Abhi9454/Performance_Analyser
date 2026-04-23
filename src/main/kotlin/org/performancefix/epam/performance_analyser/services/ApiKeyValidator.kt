package org.performancefix.epam.performance_analyser.services

import com.fasterxml.jackson.databind.ObjectMapper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

class ApiKeyValidator {

    private val client = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()

    private val objectMapper = ObjectMapper()

    suspend fun validateOpenAIKey(apiKey: String): ValidationResult = withContext(Dispatchers.IO) {
        try {
            // Use a simple models endpoint to validate the key
            val request = Request.Builder()
                    .url("https://api.openai.com/v1/models")
                    .header("Authorization", "Bearer $apiKey")
                    .get()
                    .build()

            client.newCall(request).execute().use { response ->
                when (response.code) {
                    200 -> ValidationResult.Success("✅ OpenAI API key is valid and active")
                    401 -> ValidationResult.Error("❌ Invalid OpenAI API key. Please check your key.")
                    429 -> ValidationResult.Success("⚠️ OpenAI API key is valid but rate limited")
                    403 -> ValidationResult.Error("❌ OpenAI API key lacks permissions or billing not set up")
                    else -> ValidationResult.Error("❌ OpenAI API error: HTTP ${response.code}")
                }
            }
        } catch (e: Exception) {
            ValidationResult.Error("❌ Failed to validate OpenAI key: ${e.message}")
        }
    }

    suspend fun validateClaudeKey(apiKey: String): ValidationResult = withContext(Dispatchers.IO) {
        try {
            // Use a minimal message to test the Claude API
            val json = objectMapper.createObjectNode().apply {
                put("model", "claude-3-haiku-20240307")
                put("max_tokens", 1)
                val messagesArray = putArray("messages")
                messagesArray.addObject().apply {
                    put("role", "user")
                    put("content", "Hi")
                }
            }

            val requestBody = json.toString().toRequestBody("application/json".toMediaType())

            val request = Request.Builder()
                    .url("https://api.anthropic.com/v1/messages")
                    .header("x-api-key", apiKey)
                    .header("anthropic-version", "2023-06-01")
                    .header("Content-Type", "application/json")
                    .post(requestBody)
                    .build()

            client.newCall(request).execute().use { response ->
                when (response.code) {
                    200 -> ValidationResult.Success("✅ Claude API key is valid and active")
                    401 -> ValidationResult.Error("❌ Invalid Claude API key. Please check your key.")
                    429 -> ValidationResult.Success("⚠️ Claude API key is valid but rate limited")
                    403 -> ValidationResult.Error("❌ Claude API key lacks permissions or billing not set up")
                    400 -> {
                        // Check if it's a billing issue
                        val responseBody = response.body?.string() ?: ""
                        if (responseBody.contains("credit") || responseBody.contains("billing")) {
                            ValidationResult.Error("❌ Claude API key is valid but billing is not set up")
                        } else {
                            ValidationResult.Success("✅ Claude API key is valid (minor request format issue)")
                        }
                    }
                    else -> ValidationResult.Error("❌ Claude API error: HTTP ${response.code}")
                }
            }
        } catch (e: Exception) {
            ValidationResult.Error("❌ Failed to validate Claude key: ${e.message}")
        }
    }

    sealed class ValidationResult {
        data class Success(val message: String) : ValidationResult()
        data class Error(val message: String) : ValidationResult()
    }
}