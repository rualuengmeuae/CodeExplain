package com.github.rualuengmeuae.codeexplain.toolWindow

import com.intellij.openapi.fileEditor.FileEditorManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.LocalFileSystem
import com.intellij.openapi.wm.ToolWindow
import com.intellij.openapi.wm.ToolWindowFactory
import com.intellij.ui.components.JBScrollPane
import com.intellij.ui.components.JBTextArea
import com.intellij.ui.content.ContentFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.swing.Swing
import java.awt.BorderLayout
import java.awt.event.ActionEvent
import javax.swing.*

class MyToolWindowFactory : ToolWindowFactory {

    override fun createToolWindowContent(project: Project, toolWindow: ToolWindow) {
        val codeExplainToolWindow = CodeExplainToolWindow(project)
        val content = ContentFactory.getInstance().createContent(codeExplainToolWindow.content, null, false)
        toolWindow.contentManager.addContent(content)
    }

    override fun shouldBeAvailable(project: Project) = true
}

class CodeExplainToolWindow(private val project: Project) {

    private val promptManager = PromptManager(project)
    private val settingsManager = SettingsManager(project)
    private val llmService = LlmService(project)
    private val markdownRenderer = MarkdownRenderer()

    private val promptButton = JButton("Edit Prompt")
    private val settingsButton = JButton("LLM Settings")
    private val userInputArea = JBTextArea(10, 80)
    private val responsePane = JEditorPane("text/html", "<html><body>Waiting for response...</body></html>")

    val content: JComponent = JPanel(BorderLayout()).apply {
        // Top panel for buttons
        val topPanel = JPanel()
        topPanel.layout = BoxLayout(topPanel, BoxLayout.X_AXIS)
        topPanel.add(promptButton)
        topPanel.add(Box.createHorizontalStrut(5))
        topPanel.add(settingsButton)
        add(topPanel, BorderLayout.NORTH)

        // Center panel for input and output
        val centerPanel = JSplitPane(JSplitPane.VERTICAL_SPLIT)
        centerPanel.isContinuousLayout = true
        centerPanel.resizeWeight = 0.5

        val inputScrollPane = JBScrollPane(userInputArea)
        centerPanel.leftComponent = inputScrollPane // Top component

        responsePane.isEditable = false
        val responseScrollPane = JBScrollPane(responsePane)
        centerPanel.rightComponent = responseScrollPane // Bottom component

        add(centerPanel, BorderLayout.CENTER)

        // Add action listeners
        promptButton.addActionListener {
            val virtualFile = LocalFileSystem.getInstance().refreshAndFindFileByIoFile(promptManager.promptFile)
            if (virtualFile != null) {
                FileEditorManager.getInstance(project).openFile(virtualFile, true)
            }
        }

        settingsButton.addActionListener {
            val virtualFile = LocalFileSystem.getInstance().refreshAndFindFileByIoFile(settingsManager.settingsFile)
            if (virtualFile != null) {
                FileEditorManager.getInstance(project).openFile(virtualFile, true)
            }
        }

        // Handle Ctrl+Enter for submission
        userInputArea.inputMap.put(KeyStroke.getKeyStroke("ctrl ENTER"), "submit")
        userInputArea.actionMap.put("submit", object : AbstractAction() {
            override fun actionPerformed(e: ActionEvent?) {
                responsePane.text = "<html><body>Thinking...</body></html>"
                val userInput = userInputArea.text
                GlobalScope.launch(Dispatchers.IO) {
                    val response = llmService.explainCode(userInput)
                    launch(Dispatchers.Swing) {
                        responsePane.text = markdownRenderer.render(response)
                    }
                }
            }
        })
    }
}
