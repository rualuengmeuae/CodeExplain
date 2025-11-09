package com.github.rualuengmeuae.codeexplain.toolWindow

import com.intellij.openapi.project.Project
import java.io.File
import java.io.IOException

class PromptManager(private val project: Project) {

    val promptFile: File
    private val defaultPrompt = """
        You are a Java expert responsible for explaining code from a business perspective. Here is the code you need to explain (path):
        {userInput}
    """.trimIndent()

    init {
        val configDir = File(project.basePath, ".codeexplain")
        if (!configDir.exists()) {
            configDir.mkdir()
        }
        promptFile = File(configDir, "prompt.md")
        if (!promptFile.exists()) {
            savePrompt(defaultPrompt)
        }
    }

    fun loadPrompt(): String {
        return promptFile.readText()
    }

    fun savePrompt(prompt: String) {
        try {
            promptFile.writeText(prompt)
        } catch (e: IOException) {
            // Handle exception
        }
    }
}
