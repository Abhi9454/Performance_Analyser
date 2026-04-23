package org.performancefix.epam.performance_analyser.models

data class ComplexityMetrics(
        val cyclomaticComplexity: Int,
        val cognitiveComplexity: Int,
        val linesOfCode: Int,
        val numberOfMethods: Int,
        val numberOfClasses: Int,
        val nestingDepth: Int,
        val methodComplexities: Map<String, Int> = emptyMap()
) {
    val complexityScore: Double
        get() {
            val cyclomaticScore = maxOf(0.0, 100.0 - (cyclomaticComplexity * 2))
            val cognitiveScore = maxOf(0.0, 100.0 - (cognitiveComplexity * 1.5))
            val nestingScore = maxOf(0.0, 100.0 - (nestingDepth * 10))

            return (cyclomaticScore + cognitiveScore + nestingScore) / 3.0
        }
}