package org.performancefix.epam.performance_analyser.models

data class MemoryAnalysis(
        val estimatedHeapUsage: Long,
        val estimatedStackUsage: Long,
        val hotspots: List<MemoryHotspot> = emptyList(),
        val variableMemoryUsage: Map<String, Long> = emptyMap(),
        val efficiency: MemoryEfficiencyRating
) {
    val totalEstimatedUsage: Long
        get() = estimatedHeapUsage + estimatedStackUsage
}