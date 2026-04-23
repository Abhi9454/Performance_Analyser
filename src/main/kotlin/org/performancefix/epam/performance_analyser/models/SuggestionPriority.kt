package org.performancefix.epam.performance_analyser.models

import java.awt.Color

enum class SuggestionPriority(
        val displayName: String,
        val color: Color
) {
    CRITICAL("Critical", Color(220, 20, 60)),
    HIGH("High", Color(255, 69, 0)),
    MEDIUM("Medium", Color(255, 165, 0)),
    LOW("Low", Color(50, 205, 50))
}