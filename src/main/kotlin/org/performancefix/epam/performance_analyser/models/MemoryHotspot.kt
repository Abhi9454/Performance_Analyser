package org.performancefix.epam.performance_analyser.models

data class MemoryHotspot(
        val location: String,
        val description: String,
        val estimatedUsage: Long,
        val severity: HotspotSeverity,
        val suggestion: String
) {
    init {
        require(location.isNotBlank()) { "Location cannot be blank" }
        require(description.isNotBlank()) { "Description cannot be blank" }
        require(suggestion.isNotBlank()) { "Suggestion cannot be blank" }
    }
}