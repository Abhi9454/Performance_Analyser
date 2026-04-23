package org.performancefix.epam.performance_analyser.actions

import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.actionSystem.PlatformDataKeys
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.progress.ProgressIndicator
import com.intellij.openapi.progress.ProgressManager
import com.intellij.openapi.progress.Task
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.Messages
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.openapi.wm.ToolWindowManager
import kotlinx.coroutines.runBlocking
import org.performancefix.epam.performance_analyser.services.ConfigurationService
import org.performancefix.epam.performance_analyser.services.PerformanceAnalysisService
import org.performancefix.epam.performance_analyser.ui.PerformanceAnalysisToolWindow

class AnalyzeCurrentFileAction : AnAction() {

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val virtualFile = getTargetFile(e) ?: return

        if (!isJavaFile(virtualFile)) {
            Messages.showWarningDialog(
                    project,
                    "AI Analysis is only available for Java files.\n\nSelected file: ${virtualFile.name}",
                    "Unsupported File Type"
            )
            return
        }

        val configService = ApplicationManager.getApplication().getService(ConfigurationService::class.java)

        // Check if AI analysis is configured
        if (!configService.enableAIAnalysis) {
            val result = Messages.showYesNoDialog(
                    project,
                    "AI Analysis is disabled. Would you like to enable it and configure an AI provider?",
                    "AI Analysis Disabled",
                    "Configure Now",
                    "Cancel",
                    Messages.getQuestionIcon()
            )

            if (result == Messages.YES) {
                com.intellij.openapi.options.ShowSettingsUtil.getInstance().showSettingsDialog(
                        project,
                        "Performance Analyzer"
                )
            }
            return
        }

        // Check API keys
        val hasValidProvider = checkAndPromptForApiKeys(project, configService)
        if (!hasValidProvider) return

        // Run analysis
        runAnalysis(project, virtualFile, configService)
    }

    override fun update(e: AnActionEvent) {
        val project = e.project
        val virtualFile = getTargetFile(e)

        // Show action only for Java files
        val isVisible = project != null && virtualFile != null && isJavaFile(virtualFile)
        e.presentation.isEnabledAndVisible = isVisible

        if (isVisible) {
            e.presentation.text = "🤖 AI Analysis"
            e.presentation.description = "Analyze ${virtualFile?.name} with AI for performance insights"
        }
    }

    private fun getTargetFile(e: AnActionEvent): VirtualFile? {
        // Try to get file from different contexts
        return e.getData(CommonDataKeys.VIRTUAL_FILE)
                ?: e.getData(PlatformDataKeys.VIRTUAL_FILE_ARRAY)?.firstOrNull()
                ?: e.getData(CommonDataKeys.EDITOR)?.let { editor ->
                    com.intellij.openapi.fileEditor.FileDocumentManager.getInstance().getFile(editor.document)
                }
    }

    private fun isJavaFile(file: VirtualFile): Boolean {
        return file.extension?.lowercase() == "java"
    }

    private fun checkAndPromptForApiKeys(project: Project, configService: ConfigurationService): Boolean {
        val provider = configService.defaultAIProvider
        val hasApiKey = when (provider) {
            "openai" -> configService.openAIApiKey.isNotBlank()
                "claude" -> configService.claudeApiKey.isNotBlank()
            else -> false
        }

        if (!hasApiKey) {
            val result = Messages.showYesNoDialog(
                    project,
                    "No API key configured for $provider.\n\nWould you like to configure it now?",
                    "API Key Required",
                    "Configure",
                    "Cancel",
                    Messages.getQuestionIcon()
            )

            if (result == Messages.YES) {
                com.intellij.openapi.options.ShowSettingsUtil.getInstance().showSettingsDialog(
                        project,
                        "Performance Analyzer"
                )
            }
            return false
        }

        return true
    }

    private fun runAnalysis(project: Project, virtualFile: VirtualFile, configService: ConfigurationService) {
        val analysisService = project.getService(PerformanceAnalysisService::class.java)
        val aiProvider = if (configService.enableAIAnalysis) configService.defaultAIProvider else null

        ProgressManager.getInstance().run(object : Task.Backgroundable(
                project,
                "🤖 AI Analysis: ${virtualFile.name}",
                true
        ) {
            override fun run(indicator: ProgressIndicator) {
                indicator.text = "Analyzing ${virtualFile.name} with AI..."
                indicator.text2 = "This may take a few moments"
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
                                "Failed to analyze file: ${ex.message}\n\nPlease check your AI provider configuration.",
                                "Analysis Error"
                        )
                    }
                }
            }
        })
    }

    private fun showResults(project: Project, analysis: org.performancefix.epam.performance_analyser.models.PerformanceAnalysis) {
        val toolWindow = ToolWindowManager.getInstance(project)
                .getToolWindow("Performance Analyzer")

        if (toolWindow != null) {
            val content = toolWindow.contentManager.getContent(0)
            if (content != null) {
                val toolWindowComponent = content.getUserData(
                    org.performancefix.epam.performance_analyser.ui.PerformanceAnalysisToolWindow.INSTANCE_KEY
                )
                toolWindowComponent?.displayAnalysis(analysis)
                toolWindow.activate(null)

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