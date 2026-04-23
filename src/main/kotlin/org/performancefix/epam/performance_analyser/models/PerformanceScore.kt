package org.performancefix.epam.performance_analyser.models

data class PerformanceScore(
        val overall: Double,
        val memory: Double,
        val complexity: Double,
        val efficiency: Double,
        val grade: ScoreGrade
) {
    init {
        require(overall in 0.0..100.0) { "Overall score must be between 0 and 100" }
        require(memory in 0.0..100.0) { "Memory score must be between 0 and 100" }
        require(complexity in 0.0..100.0) { "Complexity score must be between 0 and 100" }
            require(efficiency in 0.0..100.0) { "Efficiency score must be between 0 and 100" }
        }

        companion object {
            fun calculate(memory: Double, complexity: Double, efficiency: Double): PerformanceScore {
                val overall = (memory * 0.4 + complexity * 0.3 + efficiency * 0.3)
                val grade = ScoreGrade.fromScore(overall)
                return PerformanceScore(overall, memory, complexity, efficiency, grade)
            }
        }
    }