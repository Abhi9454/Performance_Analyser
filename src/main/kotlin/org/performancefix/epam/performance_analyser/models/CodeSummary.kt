package org.performancefix.epam.performance_analyser.models

data class CodeSummary(
        val purpose: String,
        val mainFunctionality: List<String>,
        val designPatterns: List<String>,
        val dependencies: List<String>,
        val complexity: String,
        val maintainability: Double
)