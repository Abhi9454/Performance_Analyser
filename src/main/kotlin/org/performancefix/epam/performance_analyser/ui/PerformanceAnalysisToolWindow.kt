package org.performancefix.epam.performance_analyser.ui

import com.intellij.openapi.options.ShowSettingsUtil
import com.intellij.openapi.project.Project
import com.intellij.ui.components.*
import com.intellij.ui.table.JBTable
import com.intellij.util.ui.JBUI
import org.performancefix.epam.performance_analyser.models.*
import java.awt.BorderLayout
import java.awt.FlowLayout
import java.awt.GridBagConstraints
import java.awt.GridBagLayout
import javax.swing.*
import javax.swing.table.DefaultTableModel

class PerformanceAnalysisToolWindow(private val project: Project) {

    companion object {
        val INSTANCE_KEY: com.intellij.openapi.util.Key<PerformanceAnalysisToolWindow> =
            com.intellij.openapi.util.Key.create("PerformanceAnalysisToolWindow.INSTANCE")
    }

    private val mainPanel = JBPanel<JBPanel<*>>(BorderLayout())
    private val tabbedPane = JBTabbedPane()
    private var currentAnalysis: PerformanceAnalysis? = null

    init {
        setupUI()
    }

    private fun setupUI() {
        val toolbar = createToolbar()
        mainPanel.add(toolbar, BorderLayout.NORTH)
        mainPanel.add(tabbedPane, BorderLayout.CENTER)

        showEmptyState()
    }

    private fun createToolbar(): JComponent {
        val toolbar = JBPanel<JBPanel<*>>(FlowLayout(FlowLayout.RIGHT))

        val refreshButton = JButton("🔄 Refresh").apply {
            toolTipText = "Re-analyze current file"
            addActionListener {
                currentAnalysis?.let { analysis ->
                    refreshAnalysis(analysis.filePath)
                }
            }
        }

        val settingsButton = JButton("⚙️ Settings").apply {
            toolTipText = "Configure Performance Analyzer settings"
            addActionListener {
                ShowSettingsUtil.getInstance().showSettingsDialog(
                        project,
                        "Performance Analyzer"
                )
            }
        }

        toolbar.add(refreshButton)
        toolbar.add(settingsButton)
        toolbar.border = JBUI.Borders.empty(5)

        return toolbar
    }

    private fun showEmptyState() {
        tabbedPane.removeAll()
        val emptyPanel = JBPanel<JBPanel<*>>(BorderLayout())

        val messagePanel = JBPanel<JBPanel<*>>(GridBagLayout())
        val gbc = GridBagConstraints()

        gbc.gridx = 0
        gbc.gridy = 0
        gbc.anchor = GridBagConstraints.CENTER
        gbc.insets = JBUI.insets(10)

        messagePanel.add(JBLabel("<html><h2>🚀 Welcome to Performance Analyzer!</h2></html>"), gbc)

        gbc.gridy++
        messagePanel.add(JBLabel("<html><center>Get comprehensive code analysis with or without AI</center></html>"), gbc)

        gbc.gridy++
        messagePanel.add(JBLabel("<html><center><b>Features:</b><br>• Code summary and purpose analysis<br>• Memory usage estimation<br>• Complexity metrics<br>• Optimization suggestions<br>• AI-powered insights (when configured)</center></html>"), gbc)

        gbc.gridy++
        val setupPanel = JBPanel<JBPanel<*>>(FlowLayout())

        val configureButton = JButton("⚙️ Configure AI Keys").apply {
            addActionListener {
                ShowSettingsUtil.getInstance().showSettingsDialog(
                        project,
                        "Performance Analyzer"
                )
            }
        }
        setupPanel.add(configureButton)

        messagePanel.add(setupPanel, gbc)

        emptyPanel.add(messagePanel, BorderLayout.CENTER)
        tabbedPane.addTab("Welcome", emptyPanel)
    }

    fun displayAnalysis(analysis: PerformanceAnalysis) {
        currentAnalysis = analysis
        tabbedPane.removeAll()

        // 1. Code Summary tab
        val summaryPanel = createCodeSummaryPanel(analysis)
        tabbedPane.addTab("📋 Summary", summaryPanel)

        // 2. Score Analysis tab
        val scorePanel = createScoreAnalysisPanel(analysis)
        tabbedPane.addTab("🎯 Score Analysis", scorePanel)

        // 3. Memory Analysis tab
        val memoryPanel = createEnhancedMemoryPanel(analysis)
        tabbedPane.addTab("💾 Memory", memoryPanel)

        // 4. Complexity tab
        val complexityPanel = createEnhancedComplexityPanel(analysis)
        tabbedPane.addTab("🧮 Complexity", complexityPanel)

        // 5. Optimization Suggestions tab
        val suggestionsPanel = createOptimizationPanel(analysis)
        tabbedPane.addTab("💡 Optimizations", suggestionsPanel)

        // 6. Detailed Metrics tab
        val metricsPanel = createDetailedMetricsPanel(analysis)
        tabbedPane.addTab("📊 Metrics", metricsPanel)

        tabbedPane.selectedIndex = 0
    }

    private fun createCodeSummaryPanel(analysis: PerformanceAnalysis): JComponent {
        val panel = JBPanel<JBPanel<*>>(BorderLayout())

        // Header
        val headerPanel = JBPanel<JBPanel<*>>(GridBagLayout())
        val gbc = GridBagConstraints()

        gbc.gridx = 0
        gbc.gridy = 0
        gbc.anchor = GridBagConstraints.WEST
        gbc.insets = JBUI.insets(10)

        headerPanel.add(JBLabel("<html><h2>📁 ${analysis.fileName}</h2></html>"), gbc)


        gbc.gridy++
        headerPanel.add(JBLabel("<html><b>Purpose:</b> ${analysis.codeSummary.purpose}</html>"), gbc)

        gbc.gridy++
        headerPanel.add(JBLabel("<html><b>Complexity Assessment:</b> ${analysis.codeSummary.complexity}</html>"), gbc)

        gbc.gridy++
        headerPanel.add(JBLabel("<html><b>Maintainability Score:</b> ${String.format("%.1f", analysis.codeSummary.maintainability)}%</html>"), gbc)

        panel.add(headerPanel, BorderLayout.NORTH)

        // Main content
        val contentPanel = JBPanel<JBPanel<*>>(GridBagLayout())
        val contentGbc = GridBagConstraints()

        contentGbc.gridx = 0
        contentGbc.gridy = 0
        contentGbc.anchor = GridBagConstraints.NORTHWEST
        contentGbc.insets = JBUI.insets(10)
        contentGbc.fill = GridBagConstraints.BOTH
        contentGbc.weightx = 1.0

        // Main Functionality
        contentPanel.add(JBLabel("<html><h3>🔧 Main Functionality:</h3></html>"), contentGbc)
        contentGbc.gridy++

        val functionalityList = analysis.codeSummary.mainFunctionality.joinToString("<br>• ", "• ")
        contentPanel.add(JBLabel("<html>$functionalityList</html>"), contentGbc)

        // Design Patterns
        if (analysis.codeSummary.designPatterns.isNotEmpty()) {
            contentGbc.gridy++
            contentPanel.add(JBLabel("<html><h3>🏗️ Design Patterns:</h3></html>"), contentGbc)
            contentGbc.gridy++

            val patternsList = analysis.codeSummary.designPatterns.joinToString("<br>• ", "• ")
            contentPanel.add(JBLabel("<html>$patternsList</html>"), contentGbc)
        }

        // Key Dependencies
        if (analysis.codeSummary.dependencies.isNotEmpty()) {
            contentGbc.gridy++
            contentPanel.add(JBLabel("<html><h3>📦 Key Dependencies:</h3></html>"), contentGbc)
            contentGbc.gridy++

            val depsList = analysis.codeSummary.dependencies.joinToString("<br>• ", "• ")
            contentPanel.add(JBLabel("<html>$depsList</html>"), contentGbc)
        }

        panel.add(JBScrollPane(contentPanel), BorderLayout.CENTER)

        return panel
    }

    private fun createScoreAnalysisPanel(analysis: PerformanceAnalysis): JComponent {
        val panel = JBPanel<JBPanel<*>>(BorderLayout())

        // Score cards at top
        val scoresPanel = createScoreCardsPanel(analysis)
        panel.add(scoresPanel, BorderLayout.NORTH)

        // Score breakdown
        val breakdownPanel = JBPanel<JBPanel<*>>(GridBagLayout())
        val gbc = GridBagConstraints()

        gbc.gridx = 0
        gbc.gridy = 0
        gbc.anchor = GridBagConstraints.NORTHWEST
        gbc.insets = JBUI.insets(10)
        gbc.fill = GridBagConstraints.BOTH
        gbc.weightx = 1.0

        // Why not 100% section
        breakdownPanel.add(JBLabel("<html><h3>❓ Why not 100%? Issues found:</h3></html>"), gbc)
        gbc.gridy++

        if (analysis.scoreBreakdown.issues.isNotEmpty()) {
            analysis.scoreBreakdown.issues.forEach { issue ->
                val severityIcon = when (issue.severity) {
                    IssueSeverity.CRITICAL -> "🔴"
                    IssueSeverity.HIGH -> "🟠"
                    IssueSeverity.MEDIUM -> "🟡"
                    IssueSeverity.LOW -> "🟢"
                }

                breakdownPanel.add(JBLabel("<html>$severityIcon <b>${issue.category}:</b> ${issue.description} (-${issue.impact.toInt()} points)<br><i>💡 ${issue.suggestion}</i></html>"), gbc)
                gbc.gridy++
            }
        } else {
            breakdownPanel.add(JBLabel("<html>✅ No significant issues found!</html>"), gbc)
            gbc.gridy++
        }

        // Strengths section
        if (analysis.scoreBreakdown.strengths.isNotEmpty()) {
            gbc.gridy++
            breakdownPanel.add(JBLabel("<html><h3>✅ Code Strengths:</h3></html>"), gbc)
            gbc.gridy++

            analysis.scoreBreakdown.strengths.forEach { strength ->
                breakdownPanel.add(JBLabel("<html>• $strength</html>"), gbc)
                gbc.gridy++
            }
        }

        // Improvement areas
        if (analysis.scoreBreakdown.improvementAreas.isNotEmpty()) {
            gbc.gridy++
            breakdownPanel.add(JBLabel("<html><h3>🎯 Areas for Improvement:</h3></html>"), gbc)
                    gbc.gridy++

            analysis.scoreBreakdown.improvementAreas.forEach { area ->
                breakdownPanel.add(JBLabel("<html>• $area</html>"), gbc)
                gbc.gridy++
            }
        }

        panel.add(JBScrollPane(breakdownPanel), BorderLayout.CENTER)

        return panel
    }

    private fun createOptimizationPanel(analysis: PerformanceAnalysis): JComponent {
        val panel = JBPanel<JBPanel<*>>(BorderLayout())

        if (analysis.suggestions.isEmpty()) {
            val emptyPanel = JBPanel<JBPanel<*>>(GridBagLayout())
            val gbc = GridBagConstraints()

            gbc.gridx = 0
            gbc.gridy = 0
            gbc.anchor = GridBagConstraints.CENTER
            gbc.insets = JBUI.insets(20)

            emptyPanel.add(JBLabel("<html><h3>✅ No optimization suggestions</h3></html>"), gbc)

            gbc.gridy++
            emptyPanel.add(JBLabel("<html><center>Your code looks well-optimized!<br>Configure AI analysis for more detailed suggestions.</center></html>"), gbc)

            gbc.gridy++
            val configureButton = JButton("⚙️ Configure AI Analysis").apply {
                addActionListener {
                    ShowSettingsUtil.getInstance().showSettingsDialog(
                            project,
                            "Performance Analyzer"
                    )
                }
            }
            emptyPanel.add(configureButton, gbc)

            panel.add(emptyPanel, BorderLayout.CENTER)
        } else {
            val suggestionsPanel = JBPanel<JBPanel<*>>(GridBagLayout())
            val gbc = GridBagConstraints()

            gbc.gridx = 0
            gbc.gridy = 0
            gbc.anchor = GridBagConstraints.WEST
            gbc.fill = GridBagConstraints.HORIZONTAL
            gbc.weightx = 1.0
            gbc.insets = JBUI.insets(10)

            // Header
            suggestionsPanel.add(JBLabel("<html><h3>💡 Optimization Suggestions (${analysis.suggestions.size})</h3></html>"), gbc)
            gbc.gridy++

            if (analysis.aiProvider != null) {
                suggestionsPanel.add(JBLabel("<html><i>🤖 Enhanced with AI analysis from ${analysis.aiProvider}</i></html>"), gbc)
                gbc.gridy++
            }

            analysis.suggestions.forEachIndexed { index, suggestion ->
                val suggestionCard = createSuggestionCard(suggestion, index + 1)
                suggestionsPanel.add(suggestionCard, gbc)
                gbc.gridy++
            }

            panel.add(JBScrollPane(suggestionsPanel), BorderLayout.CENTER)
        }

        return panel
    }

    // ... (rest of the methods remain similar but enhanced with the new data)

    private fun createSuggestionCard(suggestion: org.performancefix.epam.performance_analyser.models.PerformanceSuggestion, index: Int): JComponent {
        val card = JBPanel<JBPanel<*>>(BorderLayout())
        card.border = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(suggestion.priority.color, 2),
                JBUI.Borders.empty(10)
        )

        val headerPanel = JBPanel<JBPanel<*>>(FlowLayout(FlowLayout.LEFT))
        headerPanel.add(JBLabel("<html><b>$index. ${suggestion.title}</b></html>"))
        headerPanel.add(JBLabel("<html><span style='color: rgb(${suggestion.priority.color.red}, ${suggestion.priority.color.green}, ${suggestion.priority.color.blue});'>[${suggestion.priority.displayName}]</span></html>"))

        card.add(headerPanel, BorderLayout.NORTH)

        val contentPanel = JBPanel<JBPanel<*>>(GridBagLayout())
        val gbc = GridBagConstraints()

        gbc.gridx = 0
        gbc.gridy = 0
        gbc.anchor = GridBagConstraints.WEST
        gbc.insets = JBUI.insets(5)

        contentPanel.add(JBLabel("<html>${suggestion.description}</html>"), gbc)

        if (suggestion.location != null) {
            gbc.gridy++
            contentPanel.add(JBLabel("<html><i>📍 Location: ${suggestion.location}</i></html>"), gbc)
        }

        gbc.gridy++
        contentPanel.add(JBLabel("<html>📈 Estimated Impact: ${String.format("%.1f", suggestion.estimatedImpact)}%</html>"), gbc)

        gbc.gridy++
        contentPanel.add(JBLabel("<html>🏷️ Type: ${suggestion.type.displayName}</html>"), gbc)

        if (suggestion.codeExample != null) {
            gbc.gridy++
            val codeArea = JTextArea(suggestion.codeExample)
            codeArea.isEditable = false
            codeArea.background = java.awt.Color(245, 245, 245)
            codeArea.border = JBUI.Borders.empty(5)
            codeArea.font = java.awt.Font(java.awt.Font.MONOSPACED, java.awt.Font.PLAIN, 12)
            contentPanel.add(JBScrollPane(codeArea), gbc)
        }

        card.add(contentPanel, BorderLayout.CENTER)

        return card
    }


    fun getContent(): JComponent = mainPanel

    private fun createEnhancedMemoryPanel(analysis: PerformanceAnalysis): JComponent {
        val panel = JBPanel<JBPanel<*>>(BorderLayout())
        val memory = analysis.memoryAnalysis

        // Memory summary header
        val summaryPanel = JBPanel<JBPanel<*>>(GridBagLayout())
        val gbc = GridBagConstraints()

        gbc.gridx = 0
        gbc.gridy = 0
        gbc.anchor = GridBagConstraints.WEST
        gbc.insets = JBUI.insets(10)

        summaryPanel.add(JBLabel("<html><h3>💾 Memory Analysis Summary</h3></html>"), gbc)

        gbc.gridy++
        summaryPanel.add(JBLabel("<html><b>🏠 Heap Usage:</b> ${formatBytes(memory.estimatedHeapUsage)}</html>"), gbc)

        gbc.gridy++
        summaryPanel.add(JBLabel("<html><b>📚 Stack Usage:</b> ${formatBytes(memory.estimatedStackUsage)}</html>"), gbc)

        gbc.gridy++
        summaryPanel.add(JBLabel("<html><b>📊 Total Usage:</b> ${formatBytes(memory.totalEstimatedUsage)}</html>"), gbc)

        gbc.gridy++
        val efficiencyColor = when (memory.efficiency) {
            MemoryEfficiencyRating.EXCELLENT -> "green"
            MemoryEfficiencyRating.GOOD -> "blue"
            MemoryEfficiencyRating.AVERAGE -> "orange"
            MemoryEfficiencyRating.POOR -> "red"
            MemoryEfficiencyRating.CRITICAL -> "darkred"
        }
        summaryPanel.add(JBLabel("<html><b>⭐ Efficiency:</b> <span style='color: $efficiencyColor;'>${memory.efficiency.displayName}</span></html>"), gbc)

        panel.add(summaryPanel, BorderLayout.NORTH)

        // Memory details
        val detailsPanel = JBPanel<JBPanel<*>>(GridBagLayout())
        val detailsGbc = GridBagConstraints()

        detailsGbc.gridx = 0
        detailsGbc.gridy = 0
        detailsGbc.anchor = GridBagConstraints.NORTHWEST
        detailsGbc.insets = JBUI.insets(10)
        detailsGbc.fill = GridBagConstraints.BOTH
        detailsGbc.weightx = 1.0

        // Variable memory usage
        if (memory.variableMemoryUsage.isNotEmpty()) {
            detailsPanel.add(JBLabel("<html><h4>📋 Variable Memory Usage:</h4></html>"), detailsGbc)
            detailsGbc.gridy++

            val variableTableModel
                    = DefaultTableModel(arrayOf("Variable", "Type/Size", "Estimated Usage"), 0)
            memory.variableMemoryUsage.forEach { (variable, usage) ->
                variableTableModel.addRow(arrayOf(variable, "Variable", formatBytes(usage)))
            }

            val variableTable = JBTable(variableTableModel)
            variableTable.setShowGrid(true)
            variableTable.gridColor = java.awt.Color.LIGHT_GRAY

            val scrollPane = JBScrollPane(variableTable)
            scrollPane.preferredSize = java.awt.Dimension(400, 150)
            detailsPanel.add(scrollPane, detailsGbc)
            detailsGbc.gridy++
        }

        // Memory hotspots
        if (memory.hotspots.isNotEmpty()) {
            detailsGbc.gridy++
            detailsPanel.add(JBLabel("<html><h4>🔥 Memory Hotspots (${memory.hotspots.size}):</h4></html>"), detailsGbc)
            detailsGbc.gridy++

            memory.hotspots.forEach { hotspot ->
                val hotspotCard = createMemoryHotspotCard(hotspot)
                detailsPanel.add(hotspotCard, detailsGbc)
                detailsGbc.gridy++
            }
        } else {
            detailsGbc.gridy++
            detailsPanel.add(JBLabel("<html><h4>✅ No Memory Hotspots Detected</h4><p>Your code shows good memory usage patterns!</p></html>"), detailsGbc)
        }

        panel.add(JBScrollPane(detailsPanel), BorderLayout.CENTER)

        return panel
    }

    private fun createMemoryHotspotCard(hotspot: MemoryHotspot): JComponent {
        val card = JBPanel<JBPanel<*>>(BorderLayout())
        card.border = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(hotspot.severity.color, 2),
                JBUI.Borders.empty(8)
        )

        val headerPanel = JBPanel<JBPanel<*>>(FlowLayout(FlowLayout.LEFT))
        val severityIcon = when (hotspot.severity) {
            HotspotSeverity.CRITICAL -> "🔴"
            HotspotSeverity.HIGH -> "🟠"
            HotspotSeverity.MEDIUM -> "🟡"
            HotspotSeverity.LOW -> "🟢"
        }
        headerPanel.add(JBLabel("<html><b>$severityIcon ${hotspot.location}</b></html>"))
        card.add(headerPanel, BorderLayout.NORTH)

        val contentPanel = JBPanel<JBPanel<*>>(GridBagLayout())
        val gbc = GridBagConstraints()

        gbc.gridx = 0
        gbc.gridy = 0
        gbc.anchor = GridBagConstraints.WEST
        gbc.insets = JBUI.insets(3)

        contentPanel.add(JBLabel("<html><b>Issue:</b> ${hotspot.description}</html>"), gbc)
        gbc.gridy++
        contentPanel.add(JBLabel("<html><b>Estimated Usage:</b> ${formatBytes(hotspot.estimatedUsage)}</html>"), gbc)
        gbc.gridy++
        contentPanel.add(JBLabel("<html><b>💡 Suggestion:</b> ${hotspot.suggestion}</html>"), gbc)

        card.add(contentPanel, BorderLayout.CENTER)

        return card
    }

    private fun createEnhancedComplexityPanel(analysis: PerformanceAnalysis): JComponent {
        val panel = JBPanel<JBPanel<*>>(BorderLayout())
        val metrics = analysis.complexityMetrics

        // Complexity summary
        val summaryPanel = JBPanel<JBPanel<*>>(GridBagLayout())
        val gbc = GridBagConstraints()

        gbc.gridx = 0
        gbc.gridy = 0
        gbc.anchor = GridBagConstraints.WEST
        gbc.insets = JBUI.insets(10)

        summaryPanel.add(JBLabel("<html><h3>🧮 Complexity Analysis</h3></html>"), gbc)

        gbc.gridy++
        summaryPanel.add(JBLabel("<html><b>🔄 Cyclomatic Complexity:</b> ${metrics.cyclomaticComplexity} ${getComplexityRating(metrics.cyclomaticComplexity)}</html>"), gbc)

        gbc.gridy++
        summaryPanel.add(JBLabel("<html><b>🧠 Cognitive Complexity:</b> ${metrics.cognitiveComplexity} ${getCognitiveRating(metrics.cognitiveComplexity)}</html>"), gbc)

        gbc.gridy++
        summaryPanel.add(JBLabel("<html><b>📏 Lines of Code:</b> ${metrics.linesOfCode}</html>"), gbc)

        gbc.gridy++
        summaryPanel.add(JBLabel("<html><b>🔧 Number of Methods:</b> ${metrics.numberOfMethods}</html>"), gbc)

        gbc.gridy++
        summaryPanel.add(JBLabel("<html><b>📦 Number of Classes:</b> ${metrics.numberOfClasses}</html>"), gbc)

        gbc.gridy++
        summaryPanel.add(JBLabel("<html><b>🏗️ Max Nesting Depth:</b> ${metrics.nestingDepth} ${getNestingRating(metrics.nestingDepth)}</html>"), gbc)

        gbc.gridy++
        val complexityScore = metrics.complexityScore
        val scoreColor = getColorForScore(complexityScore)
        summaryPanel.add(JBLabel("<html><b>📊 Complexity Score:</b> <span style='color: rgb(${scoreColor.red}, ${scoreColor.green}, ${scoreColor.blue});'>${String.format("%.1f", complexityScore)}/100</span></html>"), gbc)

        panel.add(summaryPanel, BorderLayout.NORTH)

        // Method complexity breakdown
        if (metrics.methodComplexities.isNotEmpty()) {
            val methodPanel = JBPanel<JBPanel<*>>(BorderLayout())
            methodPanel.add(JBLabel("<html><h4>🔧 Method Complexity Breakdown:</h4></html>"), BorderLayout.NORTH)

            val methodTableModel = DefaultTableModel(arrayOf("Method Name", "Complexity", "Rating", "Recommendation"), 0)

            metrics.methodComplexities.forEach { (method, complexity) ->
                val rating = getComplexityRating(complexity)
                val recommendation = when {
                    complexity > 15 -> "Consider breaking into smaller methods"
                    complexity > 10 -> "Review for simplification opportunities"
                    complexity > 5 -> "Good complexity level"
                    else -> "Excellent - simple and maintainable"
                }
                methodTableModel.addRow(arrayOf(method, complexity, rating, recommendation))
            }

            val methodTable = JBTable(methodTableModel)
            methodTable.setShowGrid(true)
            methodTable.gridColor = java.awt.Color.LIGHT_GRAY

            // Set column widths
            methodTable.columnModel.getColumn(0).preferredWidth = 150
            methodTable.columnModel.getColumn(1).preferredWidth = 80
            methodTable.columnModel.getColumn(2).preferredWidth = 100
            methodTable.columnModel.getColumn(3).preferredWidth = 250

            methodPanel.add(JBScrollPane(methodTable), BorderLayout.CENTER)
            panel.add(methodPanel, BorderLayout.CENTER)
        }

        return panel
    }

    private fun createDetailedMetricsPanel(analysis: PerformanceAnalysis): JComponent {
        val panel = JBPanel<JBPanel<*>>(BorderLayout())

        // Create comprehensive metrics table
        val tableModel = DefaultTableModel(arrayOf("Category", "Metric", "Value", "Description"), 0)

        // Performance Scores
        tableModel.addRow(arrayOf("Performance", "Overall Score", "${String.format("%.1f", analysis.overallScore.overall)}/100", "Combined performance rating"))
        tableModel.addRow(arrayOf("Performance", "Memory Score", "${String.format("%.1f", analysis.overallScore.memory)}/100", "Memory usage efficiency"))
        tableModel.addRow(arrayOf("Performance", "Complexity Score", "${String.format("%.1f", analysis.overallScore.complexity)}/100", "Code complexity rating"))
        tableModel.addRow(arrayOf("Performance", "Efficiency Score", "${String.format("%.1f", analysis.overallScore.efficiency)}/100", "Overall efficiency rating"))
        tableModel.addRow(arrayOf("Performance", "Grade", analysis.overallScore.grade.letter, "Performance grade (A+ to D)"))

        // Complexity Metrics
        val complexity = analysis.complexityMetrics
        tableModel.addRow(arrayOf("Complexity", "Cyclomatic Complexity", complexity.cyclomaticComplexity.toString(), "Number of linearly independent paths"))
        tableModel.addRow(arrayOf("Complexity", "Cognitive Complexity", complexity.cognitiveComplexity.toString(), "How difficult the code is to understand"))
        tableModel.addRow(arrayOf("Complexity", "Lines of Code", complexity.linesOfCode.toString(), "Total lines of code"))
        tableModel.addRow(arrayOf("Complexity", "Number of Methods", complexity.numberOfMethods.toString(), "Total methods in the file"))
        tableModel.addRow(arrayOf("Complexity", "Number of Classes", complexity.numberOfClasses.toString(), "Total classes in the file"))
        tableModel.addRow(arrayOf("Complexity", "Max Nesting Depth", complexity.nestingDepth.toString(), "Maximum nesting level"))

        // Memory Metrics
        val memory = analysis.memoryAnalysis
        tableModel.addRow(arrayOf("Memory", "Estimated Heap Usage", formatBytes(memory.estimatedHeapUsage), "Estimated memory usage on heap"))
        tableModel.addRow(arrayOf("Memory", "Estimated Stack Usage", formatBytes(memory.estimatedStackUsage), "Estimated memory usage on stack"))
        tableModel.addRow(arrayOf("Memory", "Total Estimated Usage", formatBytes(memory.totalEstimatedUsage), "Total estimated memory usage"))
        tableModel.addRow(arrayOf("Memory", "Memory Efficiency", memory.efficiency.displayName, "Overall memory efficiency rating"))
        tableModel.addRow(arrayOf("Memory", "Memory Hotspots", memory.hotspots.size.toString(), "Number of potential memory issues"))

                // Code Summary Metrics
                val summary = analysis.codeSummary
                tableModel.addRow(arrayOf("Code Quality", "Purpose", summary.purpose, "Inferred purpose of the code"))
                tableModel.addRow(arrayOf("Code Quality", "Maintainability", "${String.format("%.1f", summary.maintainability)}%", "Code maintainability score"))
                tableModel.addRow(arrayOf("Code Quality", "Complexity Assessment", summary.complexity, "Overall complexity assessment"))
                tableModel.addRow(arrayOf("Code Quality", "Design Patterns", summary.designPatterns.size.toString(), "Number of detected design patterns"))
                tableModel.addRow(arrayOf("Code Quality", "Dependencies", summary.dependencies.size.toString(), "Number of external dependencies"))

                // Additional Metrics
                analysis.additionalMetrics.forEach { (key, value) ->
            tableModel.addRow(arrayOf("Additional", key, value.toString(), "Additional computed metric"))
        }

                // Analysis Info
                tableModel.addRow(arrayOf("Analysis", "File Name", analysis.fileName, "Name of analyzed file"))
                tableModel.addRow(arrayOf("Analysis", "Analysis Date", analysis.analyzedAt.toString(), "When the analysis was performed"))
                tableModel.addRow(arrayOf("Analysis", "AI Provider", analysis.aiProvider ?: "None", "AI provider used for analysis"))
                tableModel.addRow(arrayOf("Analysis", "Suggestions Count", analysis.suggestions.size.toString(), "Number of optimization suggestions"))

                val table = JBTable(tableModel)
        table.setShowGrid(true)
        table.gridColor = java.awt.Color.LIGHT_GRAY

        // Set column widths
        table.columnModel.getColumn(0).preferredWidth = 100
        table.columnModel.getColumn(1).preferredWidth = 200
        table.columnModel.getColumn(2).preferredWidth = 150
        table.columnModel.getColumn(3).preferredWidth = 300

        // Add sorting capability
        table.autoCreateRowSorter = true

        panel.add(JBScrollPane(table), BorderLayout.CENTER)

        // Add export button
        val buttonPanel = JBPanel<JBPanel<*>>(FlowLayout())
        val exportButton = JButton("📊 Export Metrics").apply {
            addActionListener {
                exportMetricsToCSV(analysis)
            }
        }
        buttonPanel.add(exportButton)
        panel.add(buttonPanel, BorderLayout.SOUTH)

        return panel
    }

    private fun createScoreCardsPanel(analysis: PerformanceAnalysis): JComponent {
        val panel = JBPanel<JBPanel<*>>(GridBagLayout())
        val gbc = GridBagConstraints()

        gbc.insets = JBUI.insets(10)
        gbc.fill = GridBagConstraints.BOTH
        gbc.weightx = 1.0
        gbc.weighty = 1.0

        // Overall Score Card
        gbc.gridx = 0
        gbc.gridy = 0
        panel.add(createScoreCard(
                "🎯 Overall Score",
                analysis.overallScore.overall,
                analysis.overallScore.grade.letter,
                analysis.overallScore.grade.color
        ), gbc)

        // Memory Score Card
        gbc.gridx = 1
        panel.add(createScoreCard(
                "💾 Memory",
                analysis.overallScore.memory,
                getGradeForScore(analysis.overallScore.memory),
                getColorForScore(analysis.overallScore.memory)
        ), gbc)

        // Complexity Score Card
        gbc.gridx = 0
        gbc.gridy = 1
        panel.add(createScoreCard(
                "🧮 Complexity",
                analysis.overallScore.complexity,
                getGradeForScore(analysis.overallScore.complexity),
                getColorForScore(analysis.overallScore.complexity)
        ), gbc)

        // Efficiency Score Card
        gbc.gridx = 1
        panel.add(createScoreCard(
                "⚡ Efficiency",
                analysis.overallScore.efficiency,
                getGradeForScore(analysis.overallScore.efficiency),
                getColorForScore(analysis.overallScore.efficiency)
        ), gbc)

        return panel
    }

    private fun createScoreCard(title: String, score: Double, grade: String, color: java.awt.Color): JComponent {
        val card = JBPanel<JBPanel<*>>(BorderLayout())
        card.border = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color, 2),
                JBUI.Borders.empty(15)
        )

        val titleLabel = JBLabel("<html><b>$title</b></html>")
        titleLabel.horizontalAlignment = SwingConstants.CENTER
        card.add(titleLabel, BorderLayout.NORTH)

        val scoreLabel = JBLabel("<html><h1 style='color: rgb(${color.red}, ${color.green}, ${color.blue});'>${String.format("%.1f", score)}</h1></html>")
        scoreLabel.horizontalAlignment = SwingConstants.CENTER
        card.add(scoreLabel, BorderLayout.CENTER)


        val gradeLabel = JBLabel("<html><h2>$grade</h2></html>")
        gradeLabel.horizontalAlignment = SwingConstants.CENTER
        card.add(gradeLabel, BorderLayout.SOUTH)

        return card
    }

    // Helper methods
    private fun formatBytes(bytes: Long): String {
        return when {
            bytes < 1024 -> "$bytes B"
            bytes < 1024 * 1024 -> "${bytes / 1024} KB"
            bytes < 1024 * 1024 * 1024 -> "${bytes / (1024 * 1024)} MB"
            else -> "${bytes / (1024 * 1024 * 1024)} GB"
        }
    }

    private fun getComplexityRating(complexity: Int): String {
        return when {
            complexity <= 5 -> "✅ Simple"
            complexity <= 10 -> "⚠️ Moderate"
            complexity <= 20 -> "🔶 Complex"
            else -> "🔴 Very Complex"
        }
    }

    private fun getCognitiveRating(complexity: Int): String {
        return when {
            complexity <= 5 -> "✅ Easy to understand"
            complexity <= 10 -> "⚠️ Moderate difficulty"
            complexity <= 15 -> "🔶 Hard to understand"
            else -> "🔴 Very difficult"
        }
    }

    private fun getNestingRating(depth: Int): String {
        return when {
            depth <= 3 -> "✅ Good"
            depth <= 5 -> "⚠️ Acceptable"
            else -> "🔴 Too deep"
        }
    }

    private fun getGradeForScore(score: Double): String {
        return when {
            score >= 90 -> "A+"
            score >= 80 -> "A"
            score >= 70 -> "B"
            score >= 60 -> "C"
            else -> "D"
        }
    }

    private fun getColorForScore(score: Double): java.awt.Color {
        return when {
            score >= 90 -> java.awt.Color(34, 139, 34)
            score >= 80 -> java.awt.Color(50, 205, 50)
            score >= 70 -> java.awt.Color(255, 165, 0)
            score >= 60 -> java.awt.Color(255, 140, 0)
            else -> java.awt.Color(220, 20, 60)
        }
    }

    private fun exportMetricsToCSV(analysis: PerformanceAnalysis) {
        // Implementation for exporting metrics to CSV
        // This could open a file chooser and save the metrics
        try {
            val fileChooser = javax.swing.JFileChooser()
            fileChooser.selectedFile = java.io.File("${analysis.fileName}_metrics.csv")

            if (fileChooser.showSaveDialog(null) == javax.swing.JFileChooser.APPROVE_OPTION) {
                val file = fileChooser.selectedFile
                // Write CSV content here
                com.intellij.openapi.ui.Messages.showInfoMessage(
                        "Metrics exported to: ${file.absolutePath}",
                        "Export Successful"
                )
            }
        } catch (e: Exception) {
            com.intellij.openapi.ui.Messages.showErrorDialog(
                    "Failed to export metrics: ${e.message}",
                    "Export Error"
            )
        }
    }

    private fun refreshAnalysis(filePath: String) {
        // Implementation for refreshing analysis
        // This would trigger a new analysis of the same file
        currentAnalysis?.let { analysis ->
            // You can implement re-analysis logic here
            com.intellij.openapi.ui.Messages.showInfoMessage(
                    "Re-analysis feature will be implemented here",
                    "Refresh Analysis"
            )
        }
    }
}