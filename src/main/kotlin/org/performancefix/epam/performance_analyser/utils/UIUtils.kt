package org.performancefix.epam.performance_analyser.utils

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.Messages
import javax.swing.SwingUtilities

object UIUtils {

    /**
     * Safely show error dialog on EDT
     */
    fun showErrorDialog(project: Project, message: String, title: String) {
        if (SwingUtilities.isEventDispatchThread()) {
            Messages.showErrorDialog(project, message, title)
        } else {
            ApplicationManager.getApplication().invokeLater {
                Messages.showErrorDialog(project, message, title)
            }
        }
    }

    /**
     * Safely show info dialog on EDT
     */
    fun showInfoDialog(project: Project, message: String, title: String) {
        if (SwingUtilities.isEventDispatchThread()) {
            Messages.showInfoMessage(project, message, title)
        } else {
            ApplicationManager.getApplication().invokeLater {
                Messages.showInfoMessage(project, message, title)
            }
        }
    }

    /**
     * Safely show warning dialog on EDT
     */
    fun showWarningDialog(project: Project, message: String, title: String) {
        if (SwingUtilities.isEventDispatchThread()) {
            Messages.showWarningDialog(project, message, title)
        } else {
            ApplicationManager.getApplication().invokeLater {
                Messages.showWarningDialog(project, message, title)
            }
        }
    }

    /**
     * Safely show yes/no dialog on EDT
     */
    fun showYesNoDialog(project: Project, message: String, title: String, yesText: String, noText: String): Boolean {
        if (SwingUtilities.isEventDispatchThread()) {
            return Messages.showYesNoDialog(project, message, title, yesText, noText, Messages.getQuestionIcon()) == Messages.YES
        } else {
            var result = false
            ApplicationManager.getApplication().invokeAndWait {
                result = Messages.showYesNoDialog(project, message, title, yesText, noText, Messages.getQuestionIcon()) == Messages.YES
            }
            return result
        }
    }

    /**
     * Execute UI operation safely on EDT
     */
    fun runOnEDT(operation: () -> Unit) {
        if (SwingUtilities.isEventDispatchThread()) {
            operation()
        } else {
            ApplicationManager.getApplication().invokeLater(operation)
        }
    }

    /**
     * Execute UI operation safely on EDT and wait for completion
     */
    fun runOnEDTAndWait(operation: () -> Unit) {
        if (SwingUtilities.isEventDispatchThread()) {
            operation()
        } else {
            ApplicationManager.getApplication().invokeAndWait(operation)
        }
    }
}