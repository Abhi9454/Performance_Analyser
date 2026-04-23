package org.performancefix.epam.performance_analyser.startup

import com.intellij.openapi.project.Project
import com.intellij.openapi.startup.StartupActivity
import com.intellij.openapi.wm.ToolWindowManager

class PerformanceAnalyzerStartupActivity : StartupActivity {

    override fun runActivity(project: Project) {
        // Ensure tool window is visible on startup
        val toolWindowManager = ToolWindowManager.getInstance(project)
        val toolWindow = toolWindowManager.getToolWindow("Performance Analyzer")

        toolWindow?.let {
            // Show the tool window stripe button
            it.show()

            // Set as available
            it.setAvailable(true, null)

            // Ensure stripe button is visible
            it.isShowStripeButton = true
        }
    }
}