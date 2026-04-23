package org.performancefix.epam.performance_analyser.ui

import com.intellij.ide.BrowserUtil
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.options.Configurable
import com.intellij.openapi.ui.ComboBox
import com.intellij.openapi.ui.Messages
import com.intellij.ui.components.*
import com.intellij.util.ui.JBUI
import kotlinx.coroutines.runBlocking
import org.performancefix.epam.performance_analyser.services.ApiKeyValidator
import org.performancefix.epam.performance_analyser.services.ConfigurationService
import java.awt.GridBagConstraints
import java.awt.GridBagLayout
import javax.swing.JButton
import javax.swing.JComponent
import javax.swing.JPanel

class PerformanceAnalyzerConfigurable : Configurable {

    private val configService: ConfigurationService by lazy {
        ApplicationManager.getApplication().getService(ConfigurationService::class.java)
    }
    private val apiKeyValidator = ApiKeyValidator()

    private val openAIKeyField = JBPasswordField()
    private val claudeKeyField = JBPasswordField()
    private val defaultProviderCombo = ComboBox(arrayOf("openai", "claude"))
    private val enableRealTimeCheckBox = JBCheckBox("Enable real-time analysis")
    private val enableAICheckBox = JBCheckBox("Enable AI analysis")
    private val showDetailedMetricsCheckBox = JBCheckBox("Show detailed metrics")

    override fun getDisplayName(): String = "Performance Analyzer"

    override fun createComponent(): JComponent {
        val panel = JPanel(GridBagLayout())
        val gbc = GridBagConstraints()

        gbc.gridx = 0
        gbc.gridy = 0
        gbc.anchor = GridBagConstraints.WEST
        gbc.insets = JBUI.insets(5)

        // Title
        panel.add(JBLabel("<html><h2>AI Provider Configuration</h2></html>"), gbc)

        // OpenAI Section
        gbc.gridy++
        panel.add(JBLabel("<html><h3>🤖 OpenAI Configuration</h3></html>"), gbc)

        gbc.gridy++
        panel.add(JBLabel("API Key:"), gbc)
        gbc.gridx = 1
        gbc.fill = GridBagConstraints.HORIZONTAL
        gbc.weightx = 1.0
        openAIKeyField.toolTipText = "Enter your OpenAI API key (starts with sk-)"
        panel.add(openAIKeyField, gbc)

        gbc.gridx = 2
        gbc.fill = GridBagConstraints.NONE
        gbc.weightx = 0.0
        val getOpenAIKeyButton = JButton("Get API Key").apply {
            toolTipText = "Open OpenAI platform to get API key"
            addActionListener {
                BrowserUtil.browse("https://platform.openai.com/api-keys")
            }
        }
        panel.add(getOpenAIKeyButton, gbc)

        gbc.gridx = 3
        val testOpenAIButton = JButton("Test").apply {
            toolTipText = "Test OpenAI API key"
            addActionListener {
                testOpenAIConnection()
            }
        }
        panel.add(testOpenAIButton, gbc)

        // OpenAI Instructions
        gbc.gridx = 0
        gbc.gridy++
        gbc.gridwidth = 4
        panel.add(JBLabel("<html><div style='background-color: #f5f5f5; padding: 10px; border-radius: 5px;'>" +
                "<b>How to get OpenAI API Key:</b><br>" +
                "1. 🌐 Go to <a href='https://platform.openai.com'>platform.openai.com</a><br>" +
                "2. 📝 Sign up or log in to your account<br>" +
                "3. 🔑 Navigate to 'API Keys' section<br>" +
                "4. ➕ Click 'Create new secret key'<br>" +
                        "5. 📋 Copy the key (starts with 'sk-')<br>" +
                        "6. 💳 Add billing information to activate the key<br>" +
                        "<b>💰 Pricing:</b> ~$0.002 per 1K tokens (very affordable for code analysis)" +
                        "</div></html>"), gbc)

        // Claude Section
        gbc.gridy++
        gbc.gridwidth = 1
        panel.add(JBLabel("<html><h3>🧠 Claude (Anthropic) Configuration</h3></html>"), gbc)

        gbc.gridy++
        panel.add(JBLabel("API Key:"), gbc)
        gbc.gridx = 1
        gbc.fill = GridBagConstraints.HORIZONTAL
        gbc.weightx = 1.0
        claudeKeyField.toolTipText = "Enter your Claude API key (starts with sk-ant-)"
        panel.add(claudeKeyField, gbc)

        gbc.gridx = 2
        gbc.fill = GridBagConstraints.NONE
        gbc.weightx = 0.0
        val getClaudeKeyButton = JButton("Get API Key").apply {
            toolTipText = "Open Anthropic console to get API key"
            addActionListener {
                BrowserUtil.browse("https://console.anthropic.com")
            }
        }
        panel.add(getClaudeKeyButton, gbc)

        gbc.gridx = 3
        val testClaudeButton = JButton("Test").apply {
            toolTipText = "Test Claude API key"
            addActionListener {
                testClaudeConnection()
            }
        }
        panel.add(testClaudeButton, gbc)

        // Claude Instructions
        gbc.gridx = 0
        gbc.gridy++
        gbc.gridwidth = 4
        panel.add(JBLabel("<html><div style='background-color: #f0f8ff; padding: 10px; border-radius: 5px;'>" +
                "<b>How to get Claude API Key:</b><br>" +
                "1. 🌐 Go to <a href='https://console.anthropic.com'>console.anthropic.com</a><br>" +
                "2. 📝 Create an account or log in<br>" +
                "3. ✉️ Verify your email address<br>" +
                "4. 🔑 Navigate to 'API Keys' in the left sidebar<br>" +
                "5. ➕ Click 'Create Key'<br>" +
                "6. 📝 Give it a name (e.g., 'Performance Analyzer')<br>" +
                "7. 📋 Copy the key (starts with 'sk-ant-')<br>" +
                "8. 💳 Add billing information if required<br>" +
                "<b>💰 Pricing:</b> ~$0.25 per 1M tokens (very cost-effective)" +
                "</div></html>"), gbc)

        // Provider Selection
        gbc.gridy++
        gbc.gridwidth = 1
        gbc.fill = GridBagConstraints.NONE
        gbc.weightx = 0.0
        panel.add(JBLabel("Default AI Provider:"), gbc)
        gbc.gridx = 1
        defaultProviderCombo.toolTipText = "Choose which AI provider to use by default"
        panel.add(defaultProviderCombo, gbc)

        // Settings Section
        gbc.gridx = 0
        gbc.gridy++
        gbc.gridwidth = 4
        panel.add(JBLabel("<html><h3>⚙️ Analysis Settings</h3></html>"), gbc)

        // Checkboxes
        gbc.gridy++
        enableAICheckBox.toolTipText = "Enable AI-powered analysis and suggestions"
        panel.add(enableAICheckBox, gbc)

        gbc.gridy++
        enableRealTimeCheckBox.toolTipText = "Analyze code as you type (may impact performance)"
        panel.add(enableRealTimeCheckBox, gbc)

        gbc.gridy++
        showDetailedMetricsCheckBox.toolTipText = "Show detailed complexity and memory metrics"
        panel.add(showDetailedMetricsCheckBox, gbc)

        // Test All Button
        gbc.gridy++
        gbc.gridwidth = 2
        val testAllButton = JButton("🧪 Test All Configured Keys").apply {
            toolTipText = "Test all configured API keys"
            addActionListener {
                testAllConnections()
            }
        }
        panel.add(testAllButton, gbc)

        // Debug info button (remove in production)
        gbc.gridy++
        val debugButton = JButton("🐛 Debug Settings").apply {
            addActionListener {
                showDebugInfo()
            }
        }
        panel.add(debugButton, gbc)

        // Load current values when component is created
        reset()

        return panel
    }

    private fun showDebugInfo() {
        val openAIKey = configService.openAIApiKey
        val claudeKey = configService.claudeApiKey
        val provider = configService.defaultAIProvider

        val debugInfo = """
            Current Settings:
            OpenAI Key: ${if (openAIKey.isBlank()) "Not set" else "Set (${openAIKey.length} chars)"}
            Claude Key: ${if (claudeKey.isBlank()) "Not set" else "Set (${claudeKey.length} chars)"}
            Default Provider: $provider
            AI Analysis Enabled: ${configService.enableAIAnalysis}
            
            UI Values:
            OpenAI Field: ${if (openAIKeyField.password.isEmpty()) "Empty" else "Has value (${openAIKeyField.password.size} chars)"}
            Claude Field: ${if (claudeKeyField.password.isEmpty()) "Empty" else "Has value (${claudeKeyField.password.size} chars)"}
            Provider Combo: ${defaultProviderCombo.selectedItem}
        """.trimIndent()

        Messages.showInfoMessage(debugInfo, "Debug Information")
    }

    private fun testOpenAIConnection() {
        val apiKey = openAIKeyField.password.concatToString()
        if (apiKey.isBlank()) {
            Messages.showWarningDialog("Please enter an OpenAI API key first.", "No API Key")
            return
        }

        try {
            val result = runBlocking { apiKeyValidator.validateOpenAIKey(apiKey) }
            when (result) {
                is ApiKeyValidator.ValidationResult.Success -> {
                    Messages.showInfoMessage(result.message, "✅ OpenAI Connection Successful")
                }
                is ApiKeyValidator.ValidationResult.Error -> {
                    Messages.showErrorDialog(result.message, "❌ OpenAI Connection Failed")
                }
            }
        } catch (e: Exception) {
            Messages.showErrorDialog("Failed to test connection: ${e.message}", "Connection Error")
        }
    }

    private fun testClaudeConnection() {
        val apiKey = claudeKeyField.password.concatToString()
        if (apiKey.isBlank()) {
            Messages.showWarningDialog("Please enter a Claude API key first.", "No API Key")
            return
        }

        try {
            val result = runBlocking { apiKeyValidator.validateClaudeKey(apiKey) }
            when (result) {
                is ApiKeyValidator.ValidationResult.Success -> {
                    Messages.showInfoMessage(result.message, "✅ Claude Connection Successful")
                }
                is ApiKeyValidator.ValidationResult.Error -> {
                    Messages.showErrorDialog(result.message, "❌ Claude Connection Failed")
                }
            }
        } catch (e: Exception) {
            Messages.showErrorDialog("Failed to test connection: ${e.message}", "Connection Error")
        }
    }

    private fun testAllConnections() {
        val openAIKey = openAIKeyField.password.concatToString()
        val claudeKey = claudeKeyField.password.concatToString()

        if (openAIKey.isBlank() && claudeKey.isBlank()) {
            Messages.showWarningDialog("Please configure at least one API key.", "No API Keys")
            return
        }

        val results = mutableListOf<String>()

        if (openAIKey.isNotBlank()) {
            try {
                val result = runBlocking { apiKeyValidator.validateOpenAIKey(openAIKey) }
                results.add("OpenAI: ${if (result is ApiKeyValidator.ValidationResult.Success) "✅ Valid" else "❌ Invalid"}")
            } catch (e: Exception) {
                results.add("OpenAI: ❌ Error - ${e.message}")
            }
        }

        if (claudeKey.isNotBlank()) {
            try {
                val result = runBlocking { apiKeyValidator.validateClaudeKey(claudeKey) }
                results.add("Claude: ${if (result is ApiKeyValidator.ValidationResult.Success) "✅ Valid" else "❌ Invalid"}")
            } catch (e: Exception) {
                results.add("Claude: ❌ Error - ${e.message}")
            }
        }

        Messages.showInfoMessage(results.joinToString("\n"), "API Key Test Results")
    }

    override fun isModified(): Boolean {
        val currentOpenAI = openAIKeyField.password.concatToString()
        val currentClaude = claudeKeyField.password.concatToString()
        val currentProvider = defaultProviderCombo.selectedItem as String

        return currentOpenAI != configService.openAIApiKey ||
                currentClaude != configService.claudeApiKey ||
                currentProvider != configService.defaultAIProvider ||
                enableAICheckBox.isSelected != configService.enableAIAnalysis ||
                enableRealTimeCheckBox.isSelected != configService.enableRealTimeAnalysis ||
                showDetailedMetricsCheckBox.isSelected != configService.showDetailedMetrics
    }

    override fun apply() {
        // Save API keys
        configService.openAIApiKey = openAIKeyField.password.concatToString()
        configService.claudeApiKey = claudeKeyField.password.concatToString()

        // Save other settings
        configService.defaultAIProvider = defaultProviderCombo.selectedItem as String
        configService.enableAIAnalysis = enableAICheckBox.isSelected
        configService.enableRealTimeAnalysis = enableRealTimeCheckBox.isSelected
        configService.showDetailedMetrics = showDetailedMetricsCheckBox.isSelected

        // Force save
        ApplicationManager.getApplication().saveSettings()

        Messages.showInfoMessage("Settings saved successfully!", "Settings Saved")
    }

    override fun reset() {
        // Load values from service
        val openAIKey = configService.openAIApiKey
        val claudeKey = configService.claudeApiKey

        // Set UI values
        openAIKeyField.text = openAIKey
        claudeKeyField.text = claudeKey
        defaultProviderCombo.selectedItem = configService.defaultAIProvider
        enableAICheckBox.isSelected = configService.enableAIAnalysis
        enableRealTimeCheckBox.isSelected = configService.enableRealTimeAnalysis
        showDetailedMetricsCheckBox.isSelected = configService.showDetailedMetrics
    }

    override fun cancel() {
        // Reset to original values
        reset()
    }
}