package org.performancefix.epam.performance_analyser.services

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.Service
import com.intellij.openapi.project.Project
import org.performancefix.epam.performance_analyser.ai.AIPerformanceAnalyzer
import org.performancefix.epam.performance_analyser.ai.ClaudePerformanceAnalyzer
import org.performancefix.epam.performance_analyser.ai.OpenAIPerformanceAnalyzer
import org.performancefix.epam.performance_analyser.models.*
import kotlinx.coroutines.*
import org.performancefix.epam.performance_analyser.analyzers.StaticCodeAnalyzer
import java.nio.file.Files
import java.nio.file.Path
import java.time.LocalDateTime

@Service(Service.Level.PROJECT)
class PerformanceAnalysisService(private val project: Project) {

    private val staticAnalyzer = StaticCodeAnalyzer()
    private val aiAnalyzers = mutableMapOf<String, AIPerformanceAnalyzer>()
    private val serviceScope = CoroutineScope(Dispatchers.Default + SupervisorJob())

    init {
        initializeAIAnalyzers()
    }

    private fun initializeAIAnalyzers() {
        val configService = ApplicationManager.getApplication().getService(ConfigurationService::class.java)

        configService.openAIApiKey.takeIf { it.isNotBlank() }?.let { apiKey ->
            aiAnalyzers["openai"] = OpenAIPerformanceAnalyzer(apiKey)
        }

        configService.claudeApiKey.takeIf { it.isNotBlank() }?.let { apiKey ->
            aiAnalyzers["claude"] = ClaudePerformanceAnalyzer(apiKey)
        }
    }

    suspend fun analyzeFile(filePath: String, aiProvider: String? = null): PerformanceAnalysis {
        // Refresh AI analyzers in case keys were updated
        initializeAIAnalyzers()

        return withContext(Dispatchers.IO) {
            try {
                // Perform comprehensive static analysis
                val complexityMetrics = staticAnalyzer.analyzeComplexity(filePath)
                val memoryAnalysis = staticAnalyzer.analyzeMemoryUsage(filePath)
                val codeSummary = staticAnalyzer.analyzeCodeSummary(filePath)
                val basicOptimizations = staticAnalyzer.generateBasicOptimizations(filePath)

                // Calculate performance scores
                val memoryScore = calculateMemoryScore(memoryAnalysis)
                val complexityScore = complexityMetrics.complexityScore
                val efficiencyScore = calculateEfficiencyScore(complexityMetrics, memoryAnalysis)

                val performanceScore = PerformanceScore.calculate(memoryScore, complexityScore, efficiencyScore)

                // Generate score breakdown
                val scoreBreakdown = generateScoreBreakdown(performanceScore, complexityMetrics, memoryAnalysis, codeSummary)

                // Create initial analysis with basic optimizations
                val fileName = Path.of(filePath).fileName.toString()
                val analysis = PerformanceAnalysis(
                        fileName = fileName,
                        filePath = filePath,
                        overallScore = performanceScore,
                        memoryAnalysis = memoryAnalysis,
                        complexityMetrics = complexityMetrics,
                        codeSummary = codeSummary,
                        suggestions = basicOptimizations,
                        scoreBreakdown = scoreBreakdown,
                        additionalMetrics = generateAdditionalMetrics(complexityMetrics, memoryAnalysis),
                        analyzedAt = LocalDateTime.now(),
                        aiProvider = aiProvider
                )

                // Enhance with AI analysis if provider is specified
                if (aiProvider != null && aiAnalyzers.containsKey(aiProvider)) {
                    enhanceWithAIAnalysis(analysis, aiProvider)
                } else {
                    analysis
                }
            } catch (e: Exception) {
                throw RuntimeException("Failed to analyze file: $filePath", e)
            }
        }
    }

    private suspend fun enhanceWithAIAnalysis(
            analysis: PerformanceAnalysis,
            aiProvider: String
    ): PerformanceAnalysis {
        val aiAnalyzer = aiAnalyzers[aiProvider]
        if (aiAnalyzer == null || !aiAnalyzer.isAvailable()) {
            return analysis
        }

        return try {
            val code = Files.readString(Path.of(analysis.filePath))
            val aiSuggestions = aiAnalyzer.analyzePerformance(code, analysis.fileName, analysis)

            // Combine basic and AI suggestions
            val allSuggestions = analysis.suggestions + aiSuggestions

            analysis.copy(suggestions = allSuggestions)
        } catch (e: Exception) {
            analysis
        }
    }

    private fun generateScoreBreakdown(
            score: PerformanceScore,
            complexity: ComplexityMetrics,
            memory: MemoryAnalysis,
            codeSummary: CodeSummary
    ): ScoreBreakdown {
        val issues = mutableListOf<ScoreIssue>()
        val strengths = mutableListOf<String>()
        val improvementAreas = mutableListOf<String>()

        // Analyze complexity issues
        if (complexity.cyclomaticComplexity > 10) {
            issues.add(ScoreIssue(
                    category = "Complexity",
                    description = "High cyclomatic complexity (${complexity.cyclomaticComplexity})",
                    impact = (complexity.cyclomaticComplexity - 10) * 2.0,
                    severity = if (complexity.cyclomaticComplexity > 20) IssueSeverity.HIGH else IssueSeverity.MEDIUM,
                    suggestion = "Break down complex methods into smaller, focused functions"
            ))
            improvementAreas.add("Method complexity reduction")
        } else {
            strengths.add("Good cyclomatic complexity")
        }

        if (complexity.nestingDepth > 3) {
            issues.add(ScoreIssue(
                    category = "Readability",
                    description = "Deep nesting levels (${complexity.nestingDepth})",
                    impact = (complexity.nestingDepth - 3) * 5.0,
                    severity = if (complexity.nestingDepth > 5) IssueSeverity.HIGH else IssueSeverity.MEDIUM,
                    suggestion = "Use early returns and guard clauses to reduce nesting"
            ))
            improvementAreas.add("Code structure simplification")
        } else {
            strengths.add("Well-structured code with appropriate nesting")
        }

        // Analyze memory issues
        if (memory.hotspots.isNotEmpty()) {
            val criticalHotspots = memory.hotspots.count { it.severity == HotspotSeverity.CRITICAL }
            if (criticalHotspots > 0) {
                issues.add(ScoreIssue(
                        category = "Memory",
                        description = "$criticalHotspots critical memory hotspots detected",
                        impact = criticalHotspots * 15.0,
                        severity = IssueSeverity.CRITICAL,
                        suggestion = "Address critical memory hotspots immediately"
                ))
                improvementAreas.add("Memory optimization")
            }
        } else {
            strengths.add("No critical memory hotspots detected")
        }

        // Analyze maintainability
        if (codeSummary.maintainability < 70) {
            issues.add(ScoreIssue(
                    category = "Maintainability",
                    description = "Low maintainability score (${codeSummary.maintainability.toInt()}%)",
                    impact = (70 - codeSummary.maintainability),
                    severity = IssueSeverity.MEDIUM,
                    suggestion = "Improve code organization and reduce complexity"
            ))
            improvementAreas.add("Code maintainability")
        } else {
            strengths.add("Good maintainability score")
        }

        // Add general improvement areas
        if (complexity.numberOfMethods > 15) {
            improvementAreas.add("Consider splitting large classes")
        }
        if (complexity.linesOfCode > 500) {
            improvementAreas.add("Large file - consider modularization")
        }

        return ScoreBreakdown(
                overallScore = score.overall,
                issues = issues,
                strengths = strengths,
                improvementAreas = improvementAreas
        )
    }

    private fun generateAdditionalMetrics(
            complexity: ComplexityMetrics,
            memory: MemoryAnalysis
    ): Map<String, Any> {
        return mapOf(
                "averageMethodComplexity" to if (complexity.numberOfMethods > 0)
                    complexity.cyclomaticComplexity.toDouble() / complexity.numberOfMethods else 0.0,
                "memoryEfficiencyRating" to memory.efficiency.displayName,
                "codeToCommentRatio" to "Not available", // Could be enhanced
                "testCoverage" to "Not available", // Could be enhanced
                "technicalDebtRatio" to calculateTechnicalDebtRatio(complexity, memory)
        )
    }

    private fun calculateTechnicalDebtRatio(
            complexity: ComplexityMetrics,
            memory: MemoryAnalysis
    ): String {
        var debtScore = 0

        if (complexity.cyclomaticComplexity > 15) debtScore += 3
        if (complexity.nestingDepth > 4) debtScore += 2
        if (memory.hotspots.size > 3) debtScore += 2
        if (complexity.numberOfMethods > 20) debtScore += 1

        return when (debtScore) {
            0 -> "Low"
            in 1..3 -> "Medium"
            in 4..6 -> "High"
            else -> "Critical"
        }
    }

    fun getAvailableAIProviders(): List<String> {
        initializeAIAnalyzers()
        return aiAnalyzers.entries
                .filter { it.value.isAvailable() }
                .map { it.key }
    }

    fun registerAIAnalyzer(name: String, analyzer: AIPerformanceAnalyzer) {
        aiAnalyzers[name] = analyzer
    }

    private fun calculateMemoryScore(memoryAnalysis: MemoryAnalysis): Double {
        var baseScore = 100.0

        val totalUsage = memoryAnalysis.totalEstimatedUsage
        when {
            totalUsage > 1024 * 1024 -> baseScore -= 30 // > 1MB
            totalUsage > 512 * 1024 -> baseScore -= 15  // > 512KB
        }

        memoryAnalysis.hotspots.forEach { hotspot ->
            baseScore -= when (hotspot.severity) {
                HotspotSeverity.CRITICAL -> 20
                HotspotSeverity.HIGH -> 15
                HotspotSeverity.MEDIUM -> 10
                HotspotSeverity.LOW -> 5
            }
        }

        return maxOf(0.0, baseScore)
    }

    private fun calculateEfficiencyScore(
            complexity: ComplexityMetrics,
            memory: MemoryAnalysis
    ): Double {
        var baseScore = 100.0

        when {
            complexity.cyclomaticComplexity > 20 -> baseScore -= 25
            complexity.cyclomaticComplexity > 10 -> baseScore -= 15
        }

        when {
            complexity.nestingDepth > 5 -> baseScore -= 20
            complexity.nestingDepth > 3 -> baseScore -= 10
        }

        baseScore -= when (memory.efficiency) {
            MemoryEfficiencyRating.EXCELLENT -> 0
            MemoryEfficiencyRating.GOOD -> 5
            MemoryEfficiencyRating.AVERAGE -> 15
            MemoryEfficiencyRating.POOR -> 25
            MemoryEfficiencyRating.CRITICAL -> 40
        }

        return maxOf(0.0, baseScore)
    }
}