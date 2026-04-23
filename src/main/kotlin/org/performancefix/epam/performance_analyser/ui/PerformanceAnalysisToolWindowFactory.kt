package org.performancefix.epam.performance_analyser.ui

import com.intellij.openapi.project.DumbAware
import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.ToolWindow
import com.intellij.openapi.wm.ToolWindowFactory
import com.intellij.ui.content.ContentFactory

class PerformanceAnalysisToolWindowFactory : ToolWindowFactory, DumbAware {

    override fun createToolWindowContent(project: Project, toolWindow: ToolWindow) {
        val performanceToolWindow = PerformanceAnalysisToolWindow(project)
        val content = ContentFactory.getInstance().createContent(
                performanceToolWindow.getContent(),
                "", // Empty title for main content
                false // Not closeable
        )

        // Store the PerformanceAnalysisToolWindow instance so actions can retrieve it
        content.putUserData(PerformanceAnalysisToolWindow.INSTANCE_KEY, performanceToolWindow)

        // Set content as pinned so it can't be closed
        content.isPinned = true

        toolWindow.contentManager.addContent(content)

        // Configure tool window properties
        toolWindow.setAvailable(true, null)
        toolWindow.show()

        // Set tool window title
        toolWindow.setTitle("Performance Analyzer")

        // Ensure stripe button is visible
        toolWindow.isShowStripeButton = true
    }

    override fun shouldBeAvailable(project: Project): Boolean {
        // Always available for projects
        return true
    }
}