package com.github.kingseast.myideaplugin.navigation

import com.intellij.codeInsight.daemon.LineMarkerInfo
import com.intellij.codeInsight.daemon.LineMarkerProvider
import com.intellij.codeInsight.navigation.NavigationGutterIconBuilder
import com.intellij.icons.AllIcons
import com.intellij.openapi.vfs.LocalFileSystem
import com.intellij.psi.PsiElement
import com.intellij.psi.search.GlobalSearchScope
import com.intellij.psi.search.PsiShortNamesCache
import com.intellij.psi.PsiFile
import java.nio.file.Paths

/**
 * Provides line markers (gutter icons) for YAML configuration files that have corresponding Java test methods.
 * Clicking the icon navigates to the Java test method.
 */
class YamlToTestLineMarkerProvider : LineMarkerProvider {

    override fun getLineMarkerInfo(element: PsiElement): LineMarkerInfo<*>? {
        // Disable this method to avoid creating multiple markers per file
        return null
    }

    /**
     * Finds the Java class based on the mapping result.
     */
    private fun findJavaClass(
        project: com.intellij.openapi.project.Project,
        result: PathMapper.YamlToJavaResult
    ): com.intellij.psi.PsiClass? {
        val psiManager = com.intellij.psi.PsiManager.getInstance(project)
        val projectBasePath = project.basePath ?: return null
        
        // Try two approaches: 1) by file path, 2) by class name search
        
        // Approach 1: Find by file path
        val javaFilePath = Paths.get(projectBasePath, result.javaFilePath)
        val virtualFile = LocalFileSystem.getInstance().findFileByPath(javaFilePath.toString()) 
        
        if (virtualFile != null) {
            val psiFile = psiManager.findFile(virtualFile) as? com.intellij.psi.PsiJavaFile 
            if (psiFile != null) {
                psiFile.classes.firstOrNull { it.name == result.className }?.let { return it }
            }
        }
        
        // Approach 2: Find by class name and package
        val cache = PsiShortNamesCache.getInstance(project)
        val classes = cache.getClassesByName(result.className, GlobalSearchScope.projectScope(project))
        return classes.firstOrNull { it.qualifiedName == "${result.packageName}.${result.className}" }
    }

    /**
     * Finds the test method with @Test annotation in the given class.
     */
    private fun findTestMethod(psiClass: com.intellij.psi.PsiClass, methodName: String): com.intellij.psi.PsiMethod? {
        return psiClass.methods
            .filter { it.name == methodName }
            .firstOrNull { hasTestAnnotation(it) }
    }

    /**
     * Checks if a method has @Test annotation from JUnit 4, JUnit 5, or TestNG.
     */
    private fun hasTestAnnotation(method: com.intellij.psi.PsiMethod): Boolean {
        return method.annotations.any { annotation ->
            val qualifiedName = annotation.qualifiedName
            qualifiedName == "org.junit.Test" ||
            qualifiedName == "org.junit.jupiter.api.Test" ||
            qualifiedName == "org.testng.annotations.Test"
        }
    }
    
    override fun collectSlowLineMarkers(elements: MutableList<out PsiElement>, result: MutableCollection<in LineMarkerInfo<*>>) {
        val processedFiles = mutableSetOf<String>()
        
        for (element in elements) {
            val psiFile = element.containingFile ?: continue
            val virtualFile = psiFile.virtualFile ?: continue
            
            // Skip if we've already processed this file
            if (processedFiles.contains(virtualFile.path)) continue
            processedFiles.add(virtualFile.path)
            
            // Check if this is a YAML file by extension
            val fileName = virtualFile.name.lowercase()
            if (!fileName.endsWith(".yaml") && !fileName.endsWith(".yml")) continue
            
            // Check if this is a valid YAML configuration file
            if (!PathMapper.isValidYamlConfigFile(virtualFile)) continue
            
            try {
                val project = element.project
                
                // Get mapping result
                val mappingResult = PathMapper.mapYamlToJava(virtualFile, project) ?: continue

                // Find the Java class
                val javaClass = findJavaClass(project, mappingResult) ?: continue

                // Find the test method in the class
                val testMethod = findTestMethod(javaClass, mappingResult.methodName) ?: continue

                // Create line marker with built-in icon
                val icon = AllIcons.Gutter.ImplementedMethod
                val tooltipText = "Navigate to Test Method: ${mappingResult.methodName}"

                // Create a navigation icon builder that works for YAML files
                val builder = NavigationGutterIconBuilder.create(icon)
                    .setTooltipText(tooltipText)
                    .setAlignment(com.intellij.openapi.editor.markup.GutterIconRenderer.Alignment.LEFT)
                    .setTargets(testMethod)

                // Get an appropriate element to attach the marker to
                val markerElement = findSuitableMarkerElement(element, elements)
                val marker = builder.createLineMarkerInfo(markerElement)
                
                if (marker != null) {
                    result.add(marker)
                }
            } catch (e: com.intellij.openapi.progress.ProcessCanceledException) {
                // Rethrow control-flow exceptions
                throw e
            }
        }
    }
    
    /**
     * Finds a suitable element in the YAML file to attach the line marker to.
     */
    private fun findSuitableMarkerElement(currentElement: PsiElement, allElements: List<PsiElement>): PsiElement {
        // Get the first child element of the file (this will be the first line)
        val file = currentElement.containingFile
        file.firstChild?.let { return it }
        
        // Fallback: Find the first element in the elements list that belongs to this file
        return allElements.firstOrNull { it.containingFile == file } ?: currentElement
    }
}