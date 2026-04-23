package org.performancefix.epam.performance_analyser.models

data class PerformanceSuggestion(
        val title: String,
        val description: String,
        val type: SuggestionType,
        val priority: SuggestionPriority,
        val codeExample: String? = null,
        val location: String? = null,
        val estimatedImpact: Double
) {
    init {
        require(title.isNotBlank()) { "Title cannot be blank" }
        require(description.isNotBlank()) { "Description cannot be blank" }
        require(estimatedImpact in 0.0..100.0) { "Estimated impact must be between 0 and 100" }
    }
}