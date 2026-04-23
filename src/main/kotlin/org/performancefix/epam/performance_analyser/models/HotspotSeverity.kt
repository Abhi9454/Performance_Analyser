package org.performancefix.epam.performance_analyser.models

import java.awt.Color

enum class HotspotSeverity(
        val displayName: String,
        val color: Color
) {
    CRITICAL("Critical", Color(220, 20, 60)),
    HIGH("High", Color(255, 69, 0)),
    MEDIUM("Medium", Color(255, 165, 0)),
    LOW("Low", Color(255, 215, 0))
}