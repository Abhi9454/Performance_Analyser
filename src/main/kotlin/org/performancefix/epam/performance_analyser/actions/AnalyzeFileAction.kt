package org.performancefix.epam.performance_analyser.actions

import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.progress.ProgressIndicator
import com.intellij.openapi.progress.ProgressManager
import com.intellij.openapi.progress.Task
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.Messages
import com.intellij.openapi.wm.ToolWindowManager
import kotlinx.coroutines.runBlocking
import org.performancefix.epam.performance_analyser.services.ConfigurationService
import org.performancefix.epam.performance_analyser.services.PerformanceAnalysisService
import org.performancefix.epam.performance_analyser.ui.PerformanceAnalysisToolWindow

class AnalyzeFileAction : AnAction("🚀 Analyze Performance", "Analyze file performance with AI", null) {

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val virtualFile = e.getData(CommonDataKeys.VIRTUAL_FILE) ?: return

        if (!virtualFile.name.endsWith(".java")) {
            Messages.showWarningDialog(
                    project,
                    "Performance analysis is only available for Java files.\n\nSelected: ${virtualFile.name}",
                    "Unsupported File Type"
            )
            return
        }

        val configService = ApplicationManager.getApplication().getService(ConfigurationService::class.java)

        // Check if AI analysis is enabled and API keys are configured
        if (configService.enableAIAnalysis) {
            val hasApiKey = when (configService.defaultAIProvider) {
                "openai" -> configService.openAIApiKey.isNotBlank()
                "claude" -> configService.claudeApiKey.isNotBlank()
                else -> false
            }

            if (!hasApiKey) {
                val result = Messages.showYesNoDialog(
                        project,
                        "AI analysis is enabled but no API key is configured for ${configService.defaultAIProvider}.\n\nWould you like to configure it now?",
                        "API Key Required",
                        "Configure",
                        "Continue without AI",
                        Messages.getQuestionIcon()
                )

                if (result == Messages.YES) {
                    com.intellij.openapi.options.ShowSettingsUtil.getInstance().showSettingsDialog(
                            project,
                            "Performance Analyzer"
                    )
                    return
                }
            }
        }

        val analysisService = project.getService(PerformanceAnalysisService::class.java)
        val aiProvider = if (configService.enableAIAnalysis) configService.defaultAIProvider else null

        ProgressManager.getInstance().run(object : Task.Backgroundable(project, "Analyzing Performance", true) {
            override fun run(indicator: ProgressIndicator) {
                indicator.text = "Analyzing file: ${virtualFile.name}"
                indicator.text2 = if (aiProvider != null) "Using AI provider: $aiProvider" else "Staticanalysis only"
                indicator.isIndeterminate = true

                try {
                    val analysis = runBlocking {
                        analysisService.analyzeFile(virtualFile.path, aiProvider)
                    }

                    // Switch to EDT for UI operations
                    ApplicationManager.getApplication().invokeLater {
                        showResults(project, analysis)
                    }
                } catch (ex: Exception) {
                    // Switch to EDT for error dialog
                    ApplicationManager.getApplication().invokeLater {
                        Messages.showErrorDialog(
                                project,
                                "Failed to analyze file: ${ex.message}",
                                "Analysis Error"
                        )
                    }
                }
            }
        })
    }

    override fun update(e: AnActionEvent) {
        val virtualFile = e.getData(CommonDataKeys.VIRTUAL_FILE)
        val isJavaFile = virtualFile?.name?.endsWith(".java") == true
        e.presentation.isEnabledAndVisible = isJavaFile
    }

    private fun showResults(project: Project, analysis: org.performancefix.epam.performance_analyser.models.PerformanceAnalysis) {
        val toolWindow = ToolWindowManager.getInstance(project)
                .getToolWindow("Performance Analyzer")

        toolWindow?.let { tw ->
            val content = tw.contentManager.getContent(0)
            content?.let { c ->
                val toolWindowComponent = c.getUserData(
                    org.performancefix.epam.performance_analyser.ui.PerformanceAnalysisToolWindow.INSTANCE_KEY
                )
                toolWindowComponent?.displayAnalysis(analysis)
                tw.activate(null)

                // Show success notification with score breakdown
                val issuesSummary = if (analysis.scoreBreakdown.issues.isNotEmpty()) {
                    "\n\nScore deductions:\n" + analysis.scoreBreakdown.issues.joinToString("\n") {
                        "• ${it.category}: ${it.description} (−${it.impact.toInt()} pts)"
                    }
                } else {
                    "\n\n✅ No significant issues found!"
                }
                Messages.showInfoMessage(
                        project,
                        "Analysis completed successfully!\n\nOverall Score: ${String.format("%.1f", analysis.overallScore.overall)}/100 (${analysis.overallScore.grade.letter})$issuesSummary\n\nSee the tool window for full details.",
                        "🎉 Analysis Complete"
                )
            }
        }
    }
}