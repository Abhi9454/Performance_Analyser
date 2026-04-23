package org.performancefix.epam.performance_analyser.actions

import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.options.ShowSettingsUtil

class OpenSettingsAction : AnAction(
        "Configure Performance Analyzer",
        "Open Performance Analyzer settings",
        null
) {

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return

        // Open settings directly to Performance Analyzer page
        ShowSettingsUtil.getInstance().showSettingsDialog(
                project,
                "Performance Analyzer"
        )
    }
}