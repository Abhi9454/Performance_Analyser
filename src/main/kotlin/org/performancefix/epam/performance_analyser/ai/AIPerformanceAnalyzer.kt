package org.performancefix.epam.performance_analyser.ai

import org.performancefix.epam.performance_analyser.models.PerformanceAnalysis

import kotlinx.coroutines.Deferred
import org.performancefix.epam.performance_analyser.models.PerformanceSuggestion

interface AIPerformanceAnalyzer {

    suspend fun analyzePerformance(
            code: String,
            fileName: String,
            staticAnalysis: PerformanceAnalysis
    ): List<PerformanceSuggestion>

    suspend fun explainPerformanceIssue(
            code: String,
            issue: String
    ): String

    suspend fun generateOptimizedCode(
            originalCode: String,
            suggestions: List<PerformanceSuggestion>
    ): String

    fun isAvailable(): Boolean

    val providerName: String
}