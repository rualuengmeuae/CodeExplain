package com.github.rualuengmeuae.codeexplain.toolWindow

import com.intellij.openapi.project.Project
import java.io.File
import java.io.IOException

data class LlmSettings(
    val baseUrl: String = "http://localhost:11434",
    val modelName: String = "codellama",
    val apiKey: String = "your-api-key"
)

class SettingsManager(private val project: Project) {

    val settingsFile: File

    init {
        val configDir = File(project.basePath, ".codeexplain")
        if (!configDir.exists()) {
            configDir.mkdir()
        }
        settingsFile = File(configDir, "settings.yaml")
        if (!settingsFile.exists()) {
            saveSettings(LlmSettings())
        }
    }

    fun loadSettings(): LlmSettings {
        val lines = settingsFile.readLines()
        val baseUrl = lines.firstOrNull { it.startsWith("baseUrl:") }?.substringAfter(":")?.trim() ?: ""
        val modelName = lines.firstOrNull { it.startsWith("modelName:") }?.substringAfter(":")?.trim() ?: ""
        val apiKey = lines.firstOrNull { it.startsWith("apiKey:") }?.substringAfter(":")?.trim() ?: ""
        return LlmSettings(baseUrl, modelName, apiKey)
    }

    fun saveSettings(settings: LlmSettings) {
        try {
            settingsFile.writeText("baseUrl: ${settings.baseUrl}\nmodelName: ${settings.modelName}\napiKey: ${settings.apiKey}")
        } catch (e: IOException) {
            // Handle exception
        }
    }
}
