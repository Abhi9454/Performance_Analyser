package org.performancefix.epam.performance_analyser.actions

import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.wm.ToolWindowManager

class ShowToolWindowAction : AnAction("Show Performance Analyzer", "Show Performance Analyzer tool window", null) {

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return

        val toolWindow = ToolWindowManager.getInstance(project)
                .getToolWindow("Performance Analyzer")

        toolWindow?.let {
            it.show()
            it.activate(null)
        }
    }

    override fun update(e: AnActionEvent) {
        val project = e.project
        e.presentation.isEnabledAndVisible = project != null
    }
}