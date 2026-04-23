package org.performancefix.epam.performance_analyser.models

data class ScoreBreakdown(
        val overallScore: Double,
        val issues: List<ScoreIssue>,
        val strengths: List<String>,
        val improvementAreas: List<String>
)

data class ScoreIssue(
        val category: String,
        val description: String,
        val impact: Double, // Points deducted
        val severity: IssueSeverity,
        val suggestion: String
)

enum class IssueSeverity {
    CRITICAL, HIGH, MEDIUM, LOW
}