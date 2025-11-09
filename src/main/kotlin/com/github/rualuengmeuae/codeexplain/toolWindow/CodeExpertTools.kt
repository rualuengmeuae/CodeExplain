package com.github.rualuengmeuae.codeexplain.toolWindow

import com.intellij.openapi.project.Project
import com.intellij.psi.search.FilenameIndex
import com.intellij.psi.search.GlobalSearchScope
import dev.langchain4j.agent.tool.Tool
import java.io.File

class CodeExpertTools(private val project: Project) {

    @Tool("Get source code for a list of fully qualified class names")
    fun getCodeByClassName(classNames: List<String>): String {
        val result = StringBuilder()
        for (className in classNames) {
            val simpleName = className.substringAfterLast('.')
            val packageName = className.substringBeforeLast('.')
            val files = FilenameIndex.getFilesByName(project, "$simpleName.java", GlobalSearchScope.projectScope(project))
            val file = files.firstOrNull {
                val text = it.text
                val packageLine = text.lines().firstOrNull { line -> line.trim().startsWith("package") }
                packageLine != null && packageLine.contains(packageName)
            }

            if (file != null) {
                result.append("# $className\n\n")
                result.append("```java\n")
                file.text.lines().forEachIndexed { index, line ->
                    result.append("${index + 1}: $line\n")
                }
                result.append("```\n\n")
            } else {
                result.append("# $className\n\nFile not found.\n\n")
            }
        }
        return result.toString()
    }

    @Tool("Get file content for a list of absolute file paths")
    fun getFileContentByPath(filePaths: List<String>): String {
        val result = StringBuilder()
        for (filePath in filePaths) {
            val file = File(filePath)
            if (file.exists()) {
                result.append("# $filePath\n\n")
                val extension = file.extension
                result.append("```$extension\n")
                file.readLines().forEachIndexed { index, line ->
                    result.append("${index + 1}: $line\n")
                }
                result.append("```\n\n")
            } else {
                result.append("# $filePath\n\nFile not found.\n\n")
            }
        }
        return result.toString()
    }
}
