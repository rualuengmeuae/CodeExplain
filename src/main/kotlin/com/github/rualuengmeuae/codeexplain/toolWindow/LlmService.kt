package com.github.rualuengmeuae.codeexplain.toolWindow

import com.intellij.openapi.project.Project
import dev.langchain4j.model.chat.ChatLanguageModel
import dev.langchain4j.model.vertexai.VertexAiGeminiChatModel
import dev.langchain4j.service.AiServices
import dev.langchain4j.service.UserMessage

class LlmService(private val project: Project) {

    private val settingsManager = SettingsManager(project)

    interface CodeExpert {
        @UserMessage("{{it}}")
        fun explainCode(code: String): String
    }

    fun explainCode(userInput: String): String {
        val settings = settingsManager.loadSettings()
        val model = createChatModel(settings)
        val codeExpert = AiServices.builder(CodeExpert::class.java)
            .chatLanguageModel(model)
            .tools(CodeExpertTools(project))
            .build()

        val prompt = PromptManager(project).loadPrompt().replace("{userInput}", userInput)
        return codeExpert.explainCode(prompt)
    }

    private fun createChatModel(settings: LlmSettings): ChatLanguageModel {
        return VertexAiGeminiChatModel.builder()
            .baseUrl(settings.baseUrl)
            .apiKey(settings.apiKey)
            .modelName("gemini-1.5-flash")
            .build()
    }
}
