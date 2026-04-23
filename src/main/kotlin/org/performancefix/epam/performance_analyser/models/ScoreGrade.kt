package org.performancefix.epam.performance_analyser.models

import java.awt.Color

enum class ScoreGrade(
        val letter: String,
        val minScore: Int,
        val maxScore: Int,
        val color: Color
) {
    EXCELLENT("A+", 90, 100, Color(34, 139, 34)),
    GOOD("A", 80, 89, Color(50, 205, 50)),
    AVERAGE("B", 70, 79, Color(255, 165, 0)),
    POOR("C", 60, 69, Color(255, 140, 0)),
    CRITICAL("D", 0, 59, Color(220, 20, 60));

    companion object {
        fun fromScore(score: Double): ScoreGrade {
            val intScore = score.toInt()
            return values().find { intScore in it.minScore..it.maxScore } ?: CRITICAL
        }
    }
}