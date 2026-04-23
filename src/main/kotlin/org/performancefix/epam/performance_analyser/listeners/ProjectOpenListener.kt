package org.performancefix.epam.performance_analyser.listeners

import com.intellij.openapi.project.Project
import com.intellij.openapi.project.ProjectManagerListener
import com.intellij.openapi.wm.ToolWindowManager

class ProjectOpenListener : ProjectManagerListener {

    override fun projectOpened(project: Project) {
        // Auto-show the tool window when project opens
        val toolWindowManager = ToolWindowManager.getInstance(project)
        val toolWindow = toolWindowManager.getToolWindow("Performance Analyzer")

        toolWindow?.let {
            // Make the tool window visible in sidebar
            it.show()
            // Set as available
            it.setAvailable(true, null)
        }
    }
}