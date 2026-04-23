package org.performancefix.epam.performance_analyser.ai

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.performancefix.epam.performance_analyser.models.PerformanceAnalysis
import org.performancefix.epam.performance_analyser.models.PerformanceSuggestion
import org.performancefix.epam.performance_analyser.models.SuggestionPriority
import org.performancefix.epam.performance_analyser.models.SuggestionType
import java.io.IOException
import java.util.concurrent.TimeUnit

class OpenAIPerformanceAnalyzer(
        private val apiKey: String,
        private val model: String = "gpt-4"
) : AIPerformanceAnalyzer {

    companion object {
        private const val BASE_URL = "https://api.openai.com/v1"
        private val JSON = "application/json; charset=utf-8".toMediaType()
    }

    private val client = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(120, TimeUnit.SECONDS)
            .build()

    private val objectMapper: ObjectMapper = jacksonObjectMapper()

    override suspend fun analyzePerformance(
            code: String,
            fileName: String,
            staticAnalysis: PerformanceAnalysis
    ): List<PerformanceSuggestion> = withContext(Dispatchers.IO) {
        try {
            val prompt = buildPerformanceAnalysisPrompt(code, fileName, staticAnalysis)
            val response = callOpenAI(prompt)
            parsePerformanceSuggestions(response)
        } catch (e: Exception) {
            throw RuntimeException("Failed to analyze performance", e)
        }
    }

    override suspend fun explainPerformanceIssue(
            code: String,
            issue: String
    ): String = withContext(Dispatchers.IO) {
        try {
            val prompt = """
                Explain the following performance issue in the given code:
                
                Issue: $issue
                
                Code:
                ```java
                $code
                ```
                
                Provide a detailed explanation of why this is a performance issue and how it impacts the application.
            """.trimIndent()

            callOpenAI(prompt)
        } catch (e: Exception) {
            throw RuntimeException("Failed to explain performance issue", e)
        }
    }

    override suspend fun generateOptimizedCode(
            originalCode: String,
            suggestions: List<PerformanceSuggestion>
    ): String = withContext(Dispatchers.IO) {
        try {
            val suggestionsText = suggestions.joinToString("\n") { "- ${it.title}: ${it.description}" }

            val prompt = """
                Optimize the following Java code based on these performance suggestions:
                
                Suggestions:
                $suggestionsText
                
                Original Code:
                ```java
                $originalCode
                ```
                
                Provide the optimized code with comments explaining
 the improvements.
            """.trimIndent()

            callOpenAI(prompt)
        } catch (e: Exception) {
            throw RuntimeException("Failed to generate optimized code", e)
        }
    }

    override fun isAvailable(): Boolean = apiKey.isNotBlank()

    override val providerName: String = "OpenAI ($model)"

    private fun buildPerformanceAnalysisPrompt(
            code: String,
            fileName: String,
            staticAnalysis: PerformanceAnalysis
    ): String = """
        Analyze the following Java code for performance issues and provide specific suggestions:
        
        File: $fileName
        
        Static Analysis Results:
        - Cyclomatic Complexity: ${staticAnalysis.complexityMetrics.cyclomaticComplexity}
        - Cognitive Complexity: ${staticAnalysis.complexityMetrics.cognitiveComplexity}
        - Lines of Code: ${staticAnalysis.complexityMetrics.linesOfCode}
        - Estimated Memory Usage: ${staticAnalysis.memoryAnalysis.totalEstimatedUsage} bytes
        - Overall Score: ${String.format("%.1f", staticAnalysis.overallScore.overall)}/100
        
        Code:
        ```java
        $code
        ```
        
        Please provide performance suggestions in the following JSON format:
        {
            "suggestions": [
                {
                    "title": "Suggestion title",
                    "description": "Detailed description",
                    "type": "MEMORY_OPTIMIZATION|ALGORITHM_IMPROVEMENT|etc",
                    "priority": "CRITICAL|HIGH|MEDIUM|LOW",
                    "codeExample": "Example of improved code",
                    "location": "Method or line reference",
                    "estimatedImpact": 85.5
                }
            ]
        }
        
        Focus on:
        1. Memory optimization opportunities
        2. Algorithm improvements
        3. Data structure optimizations
        4. Loop optimizations
        5. Resource management issues
    """.trimIndent()

    private suspend fun callOpenAI(prompt: String): String = withContext(Dispatchers.IO) {
        val requestBody = createRequestBody(prompt)

        val request = Request.Builder()
                .url("$BASE_URL/chat/completions")
                .header("Authorization", "Bearer $apiKey")
                .header("Content-Type", "application/json")
                .post(requestBody)
                .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IOException("Unexpected response: $response")
            }

            val responseJson = objectMapper.readTree(response.body?.string())
            responseJson.path("choices").get(0).path("message").path("content").asText()
        }
    }

    private fun createRequestBody(prompt: String): RequestBody {
        val json = objectMapper.createObjectNode().apply {
            put("model", model)
            put("max_tokens", 4000)
            put("temperature", 0.3)

            val messagesArray = putArray("messages")
            messagesArray.addObject().apply {
                put("role", "user")
                put("content", prompt)
            }
        }

        return json.toString().toRequestBody(JSON)
    }

    private fun parsePerformanceSuggestions(response: String): List<PerformanceSuggestion> {
        return try {
            // Try to extract JSON from response
            val jsonStart = response.indexOf("{")
            val jsonEnd = response.lastIndexOf("}") + 1

            if (jsonStart >= 0 && jsonEnd > jsonStart) {
                val jsonStr = response.substring(jsonStart, jsonEnd)
                val jsonNode = objectMapper.readTree(jsonStr)
                val suggestionsNode = jsonNode.path("suggestions")

                if (suggestionsNode.isArray) {
                    suggestionsNode.map { suggestionNode ->
                        PerformanceSuggestion(
                                title = suggestionNode.path("title").asText(),
                                description = suggestionNode.path("description").asText(),
                                type = try {
                                    SuggestionType.valueOf(suggestionNode.path("type").asText("ALGORITHM_IMPROVEMENT"))
                                } catch (e: IllegalArgumentException) {
                                    SuggestionType.ALGORITHM_IMPROVEMENT
                                },
                                priority = try {
                                    SuggestionPriority.valueOf(suggestionNode.path("priority").asText("MEDIUM"))
                                } catch (e: IllegalArgumentException) {
                                    SuggestionPriority.MEDIUM
                                },
                                codeExample = suggestionNode.path("codeExample").asText().takeIf { it.isNotBlank() },
                                location = suggestionNode.path("location").asText().takeIf { it.isNotBlank() },
                                estimatedImpact = suggestionNode.path("estimatedImpact").asDouble(50.0)
                        )
                    }
                } else {
                    emptyList()
                }
            } else {
                emptyList()
            }
        } catch (e: Exception) {

// Fallback: create a generic suggestion from the response
            listOf(
                    PerformanceSuggestion(
                            title = "AI Analysis",
                            description = response,
                            type = SuggestionType.ALGORITHM_IMPROVEMENT,
                            priority = SuggestionPriority.MEDIUM,
                            codeExample = null,
                            location = null,
                            estimatedImpact = 70.0
                    )
            )
        }
    }
}