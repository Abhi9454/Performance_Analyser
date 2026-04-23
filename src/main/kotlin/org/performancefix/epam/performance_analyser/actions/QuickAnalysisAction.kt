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
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.openapi.wm.ToolWindowManager
import kotlinx.coroutines.runBlocking
import org.performancefix.epam.performance_analyser.services.PerformanceAnalysisService
import org.performancefix.epam.performance_analyser.ui.PerformanceAnalysisToolWindow

class QuickAnalysisAction : AnAction() {

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val virtualFile = e.getData(CommonDataKeys.VIRTUAL_FILE) ?: return

        if (!virtualFile.name.endsWith(".java")) {
            Messages.showWarningDialog(
                    project,
                    "Quick Analysis is only available for Java files.",
                    "Unsupported File Type"
            )
            return
        }

        runQuickAnalysis(project, virtualFile)
    }

    override fun update(e: AnActionEvent) {
        val virtualFile = e.getData(CommonDataKeys.VIRTUAL_FILE)
        val isJavaFile = virtualFile?.name?.endsWith(".java") == true
        e.presentation.isEnabledAndVisible = isJavaFile

        if (isJavaFile) {
            e.presentation.text = "⚡ Quick Analysis"
            e.presentation.description = "Quick performance analysis of ${virtualFile?.name} (no AI)"
        }
    }

    private fun runQuickAnalysis(project: Project, virtualFile: VirtualFile) {
        val analysisService = project.getService(PerformanceAnalysisService::class.java)

        ProgressManager.getInstance().run(object : Task.Backgroundable(
                project,
                "⚡ Quick Analysis: ${virtualFile.name}",
                true
        ) {
            override fun run(indicator: ProgressIndicator) {
                indicator.text = "Performing quick analysis..."
                indicator.isIndeterminate = true

                try {
                    val analysis = runBlocking {
                        analysisService.analyzeFile(virtualFile.path, null) // No AI provider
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

                // Show success message with score breakdown
                val issuesSummary = if (analysis.scoreBreakdown.issues.isNotEmpty()) {
                    "\n\nScore deductions:\n" + analysis.scoreBreakdown.issues.joinToString("\n") {
                        "• ${it.category}: ${it.description} (−${it.impact.toInt()} pts)"
                    }
                } else {
                    "\n\n✅ No significant issues found!"
                }
                Messages.showInfoMessage(
                        project,
                        "Quick analysis completed!\n\nOverall Score: ${String.format("%.1f", analysis.overallScore.overall)}/100$issuesSummary\n\nSee the tool window for full details.",
                        "Analysis Complete"
                )
            }
        }
    }
}