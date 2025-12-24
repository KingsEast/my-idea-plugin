package com.github.kingseast.myideaplugin.navigation

import com.intellij.codeInsight.daemon.LineMarkerInfo
import com.intellij.codeInsight.daemon.LineMarkerProvider
import com.intellij.codeInsight.navigation.NavigationGutterIconBuilder
import com.intellij.icons.AllIcons
import com.intellij.openapi.editor.markup.GutterIconRenderer
import com.intellij.openapi.fileEditor.FileEditorManager
import com.intellij.openapi.ui.Messages
import com.intellij.openapi.vfs.LocalFileSystem
import com.intellij.psi.*
import com.intellij.psi.util.PsiTreeUtil
import java.nio.file.Paths

/**
 * Provides line markers (gutter icons) for Java test methods that have corresponding YAML configuration files.
 * Clicking the icon navigates to the YAML file, or prompts to create it if it doesn't exist.
 */
class TestToYamlLineMarkerProvider : LineMarkerProvider {

    override fun getLineMarkerInfo(element: PsiElement): LineMarkerInfo<*>? {
        // Only process method identifiers
        if (element !is PsiIdentifier) return null

        // Get the parent method
        val method = element.parent as? PsiMethod ?: return null
        
        // Check if this is a test method with @Test annotation
        if (!hasTestAnnotation(method)) return null

        // Check if the method is in a valid test class
        val containingClass = method.containingClass ?: return null
        if (!PathMapper.isValidTestClass(containingClass)) return null

        val project = element.project
        val mappingResult = PathMapper.mapJavaToYaml(method, project) ?: return null

        // Create line marker with appropriate icon and tooltip
        val icon = if (mappingResult.fileExists) {
            AllIcons.Gutter.ImplementedMethod
        } else {
            AllIcons.Gutter.ImplementingMethod
        }

        val tooltipText = if (mappingResult.fileExists) {
            "Navigate to YAML configuration: ${mappingResult.yamlPath}"
        } else {
            "YAML configuration not found: ${mappingResult.yamlPath} (click to create)"
        }

        return NavigationGutterIconBuilder.create(icon)
            .setTarget(element)
            .setTooltipText(tooltipText)
            .setAlignment(GutterIconRenderer.Alignment.LEFT)
            .createLineMarkerInfo(element) { _, _ ->
                handleNavigation(project, mappingResult)
            }
    }

    /**
     * Handles navigation to YAML file or prompts to create it.
     */
    private fun handleNavigation(project: com.intellij.openapi.project.Project, result: PathMapper.JavaToYamlResult) {
        val projectBasePath = project.basePath ?: return
        val yamlFilePath = Paths.get(projectBasePath, result.yamlPath)

        if (result.fileExists) {
            // Navigate to existing file
            val virtualFile = LocalFileSystem.getInstance().findFileByPath(yamlFilePath.toString())
            if (virtualFile != null) {
                FileEditorManager.getInstance(project).openFile(virtualFile, true)
            } else {
                Messages.showErrorDialog(
                    project,
                    "无法打开配置文件: ${result.yamlPath}",
                    "文件打开失败"
                )
            }
        } else {
            // Prompt to create file
            val response = Messages.showYesNoDialog(
                project,
                "未找到对应的配置文件:\n${result.yamlPath}\n\n是否创建该文件?",
                "配置文件不存在",
                Messages.getQuestionIcon()
            )

            if (response == Messages.YES) {
                createYamlFile(project, yamlFilePath.toString())
            }
        }
    }

    /**
     * Creates a new YAML file with basic structure.
     */
    private fun createYamlFile(project: com.intellij.openapi.project.Project, filePath: String) {
        try {
            val file = Paths.get(filePath)
            
            // Create parent directories if they don't exist
            file.parent?.toFile()?.mkdirs()

            // Create file with basic YAML structure
            file.toFile().writeText("# YAML configuration file\n")

            // Refresh file system and open the file
            LocalFileSystem.getInstance().refreshAndFindFileByPath(filePath)?.let { virtualFile ->
                FileEditorManager.getInstance(project).openFile(virtualFile, true)
                Messages.showInfoMessage(
                    project,
                    "配置文件已创建: $filePath",
                    "创建成功"
                )
            }
        } catch (e: Exception) {
            Messages.showErrorDialog(
                project,
                "创建配置文件失败: ${e.message}",
                "创建失败"
            )
        }
    }

    /**
     * Checks if a method has @Test annotation from JUnit 4 or JUnit 5.
     */
    private fun hasTestAnnotation(method: PsiMethod): Boolean {
        return method.annotations.any { annotation ->
            val qualifiedName = annotation.qualifiedName
            qualifiedName == "org.junit.Test" ||  // JUnit 4
            qualifiedName == "org.junit.jupiter.api.Test"  // JUnit 5
        }
    }
}
package com.github.kingseast.myideaplugin.navigation

import com.intellij.codeInsight.daemon.LineMarkerInfo
import com.intellij.codeInsight.daemon.LineMarkerProvider
import com.intellij.codeInsight.navigation.NavigationGutterIconBuilder
import com.intellij.icons.AllIcons
import com.intellij.openapi.editor.markup.GutterIconRenderer
import com.intellij.openapi.fileEditor.FileEditorManager
import com.intellij.openapi.ui.Messages
import com.intellij.openapi.vfs.LocalFileSystem
import com.intellij.psi.*
import com.intellij.psi.util.PsiTreeUtil
import java.nio.file.Paths

/**
 * Provides line markers (gutter icons) for Java test methods that have corresponding YAML configuration files.
 * Clicking the icon navigates to the YAML file, or prompts to create it if it doesn't exist.
 */
class TestToYamlLineMarkerProvider : LineMarkerProvider {

    override fun getLineMarkerInfo(element: PsiElement): LineMarkerInfo<*>? {
        // Only process method identifiers
        if (element !is PsiIdentifier) return null

        // Get the parent method
        val method = element.parent as? PsiMethod ?: return null
        
        // Check if this is a test method with @Test annotation
        if (!hasTestAnnotation(method)) return null

        // Check if the method is in a valid test class
        val containingClass = method.containingClass ?: return null
        if (!PathMapper.isValidTestClass(containingClass)) return null

        val project = element.project
        val mappingResult = PathMapper.mapJavaToYaml(method, project) ?: return null

        // Create line marker with appropriate icon and tooltip
        val icon = if (mappingResult.fileExists) {
            AllIcons.Gutter.ImplementedMethod
        } else {
            AllIcons.Gutter.ImplementingMethod
        }

        val tooltipText = if (mappingResult.fileExists) {
            "Navigate to YAML configuration: ${mappingResult.yamlPath}"
        } else {
            "YAML configuration not found: ${mappingResult.yamlPath} (click to create)"
        }

        return NavigationGutterIconBuilder.create(icon)
            .setTarget(element)
            .setTooltipText(tooltipText)
            .setAlignment(GutterIconRenderer.Alignment.LEFT)
            .createLineMarkerInfo(element) { _, _ ->
                handleNavigation(project, mappingResult)
            }
    }

    /**
     * Handles navigation to YAML file or prompts to create it.
     */
    private fun handleNavigation(project: com.intellij.openapi.project.Project, result: PathMapper.JavaToYamlResult) {
        val projectBasePath = project.basePath ?: return
        val yamlFilePath = Paths.get(projectBasePath, result.yamlPath)

        if (result.fileExists) {
            // Navigate to existing file
            val virtualFile = LocalFileSystem.getInstance().findFileByPath(yamlFilePath.toString())
            if (virtualFile != null) {
                FileEditorManager.getInstance(project).openFile(virtualFile, true)
            } else {
                Messages.showErrorDialog(
                    project,
                    "无法打开配置文件: ${result.yamlPath}",
                    "文件打开失败"
                )
            }
        } else {
            // Prompt to create file
            val response = Messages.showYesNoDialog(
                project,
                "未找到对应的配置文件:\n${result.yamlPath}\n\n是否创建该文件?",
                "配置文件不存在",
                Messages.getQuestionIcon()
            )

            if (response == Messages.YES) {
                createYamlFile(project, yamlFilePath.toString())
            }
        }
    }

    /**
     * Creates a new YAML file with basic structure.
     */
    private fun createYamlFile(project: com.intellij.openapi.project.Project, filePath: String) {
        try {
            val file = Paths.get(filePath)
            
            // Create parent directories if they don't exist
            file.parent?.toFile()?.mkdirs()

            // Create file with basic YAML structure
            file.toFile().writeText("# YAML configuration file\n")

            // Refresh file system and open the file
            LocalFileSystem.getInstance().refreshAndFindFileByPath(filePath)?.let { virtualFile ->
                FileEditorManager.getInstance(project).openFile(virtualFile, true)
                Messages.showInfoMessage(
                    project,
                    "配置文件已创建: $filePath",
                    "创建成功"
                )
            }
        } catch (e: Exception) {
            Messages.showErrorDialog(
                project,
                "创建配置文件失败: ${e.message}",
                "创建失败"
            )
        }
    }

    /**
     * Checks if a method has @Test annotation from JUnit 4 or JUnit 5.
     */
    private fun hasTestAnnotation(method: PsiMethod): Boolean {
        return method.annotations.any { annotation ->
            val qualifiedName = annotation.qualifiedName
            qualifiedName == "org.junit.Test" ||  // JUnit 4
            qualifiedName == "org.junit.jupiter.api.Test"  // JUnit 5
        }
    }
}
