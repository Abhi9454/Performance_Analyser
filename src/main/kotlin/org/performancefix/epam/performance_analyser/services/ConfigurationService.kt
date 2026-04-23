package org.performancefix.epam.performance_analyser.services

import com.intellij.credentialStore.CredentialAttributes
import com.intellij.credentialStore.generateServiceName
import com.intellij.ide.passwordSafe.PasswordSafe
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.*

@Service(Service.Level.APP)
@State(
        name = "PerformanceAnalyzerSettings",
        storages = [Storage("performanceAnalyzerSettings.xml")]
)
class ConfigurationService : PersistentStateComponent<ConfigurationService.State> {

    companion object {
        private const val OPENAI_KEY_SERVICE = "PerformanceAnalyzer.OpenAI"
        private const val CLAUDE_KEY_SERVICE = "PerformanceAnalyzer.Claude"

        fun getInstance(): ConfigurationService {
            return ApplicationManager.getApplication().getService(ConfigurationService::class.java)
        }
    }

    data class State(
            var defaultAIProvider: String = "openai",
            var enableRealTimeAnalysis: Boolean = true,
            var showDetailedMetrics: Boolean = true,
            var analysisTimeout: Int = 30,
            var enableMemoryAnalysis: Boolean = true,
            var enableComplexityAnalysis: Boolean = true,
            var enableAIAnalysis: Boolean = true
    )

    private var state = State()

    override fun getState(): State? = state

    override fun loadState(state: State) {
        this.state = state
    }

    // Secure API key storage using IntelliJ's credential store
    var openAIApiKey: String
        get() {
            val credentialAttributes = CredentialAttributes(
                    generateServiceName("PerformanceAnalyzer", OPENAI_KEY_SERVICE)
            )
            return PasswordSafe.instance.getPassword(credentialAttributes) ?: ""
        }
        set(value) {
            val credentialAttributes = CredentialAttributes(
                    generateServiceName("PerformanceAnalyzer", OPENAI_KEY_SERVICE)
            )
            if (value.isBlank()) {
                PasswordSafe.instance.setPassword(credentialAttributes, null)
            } else {
                PasswordSafe.instance.setPassword(credentialAttributes, value)
            }
        }

    var claudeApiKey: String
        get() {
            val credentialAttributes = CredentialAttributes(
                    generateServiceName("PerformanceAnalyzer", CLAUDE_KEY_SERVICE)
            )
            return PasswordSafe.instance.getPassword(credentialAttributes) ?: ""
        }
        set(value) {
            val credentialAttributes = CredentialAttributes(
                    generateServiceName("PerformanceAnalyzer", CLAUDE_KEY_SERVICE)
            )
            if (value.isBlank()) {
                PasswordSafe.instance.setPassword(credentialAttributes, null)
            } else {
                PasswordSafe.instance.setPassword(credentialAttributes, value)
            }
        }

    // Other properties with proper getters and setters
    var defaultAIProvider: String
        get() = state.defaultAIProvider
        set(value) {
            state.defaultAIProvider = value
            // Force state save
            ApplicationManager.getApplication().saveSettings()
        }

    var enableRealTimeAnalysis: Boolean
        get() = state.enableRealTimeAnalysis
        set(value) {
            state.enableRealTimeAnalysis = value
            ApplicationManager.getApplication().saveSettings()
        }

    var showDetailedMetrics: Boolean

        get() = state.showDetailedMetrics
        set(value) {
            state.showDetailedMetrics = value
            ApplicationManager.getApplication().saveSettings()
        }

    var analysisTimeout: Int
        get() = state.analysisTimeout
        set(value) {
            state.analysisTimeout = value
            ApplicationManager.getApplication().saveSettings()
        }

    var enableMemoryAnalysis: Boolean
        get() = state.enableMemoryAnalysis
        set(value) {
            state.enableMemoryAnalysis = value
            ApplicationManager.getApplication().saveSettings()
        }

    var enableComplexityAnalysis: Boolean
        get() = state.enableComplexityAnalysis
        set(value) {
            state.enableComplexityAnalysis = value
            ApplicationManager.getApplication().saveSettings()
        }

    var enableAIAnalysis: Boolean
        get() = state.enableAIAnalysis
        set(value) {
            state.enableAIAnalysis = value
            ApplicationManager.getApplication().saveSettings()
        }
}