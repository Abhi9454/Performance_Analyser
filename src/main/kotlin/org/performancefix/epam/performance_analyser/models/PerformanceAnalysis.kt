package org.performancefix.epam.performance_analyser.models

import java.time.LocalDateTime

data class PerformanceAnalysis(
        val fileName: String,
        val filePath: String,
        val overallScore: PerformanceScore,
        val memoryAnalysis: MemoryAnalysis,
        val complexityMetrics: ComplexityMetrics,
        val codeSummary: CodeSummary,
        val suggestions: List<PerformanceSuggestion> = emptyList(),
        val scoreBreakdown: ScoreBreakdown,
        val additionalMetrics: Map<String, Any> = emptyMap(),
        val analyzedAt: LocalDateTime = LocalDateTime.now(),
        val aiProvider: String? = null
) {
    init {
        require(fileName.isNotBlank()) { "File name cannot be blank" }
        require(filePath.isNotBlank()) { "File path cannot be blank" }
    }
}