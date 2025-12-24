package com.github.kingseast.myideaplugin.navigation

import com.intellij.navigation.GotoRelatedItem
import com.intellij.navigation.GotoRelatedProvider
import com.intellij.openapi.diagnostic.Logger
import com.intellij.openapi.ui.Messages
import com.intellij.openapi.vfs.LocalFileSystem
import com.intellij.psi.*
import com.intellij.psi.search.GlobalSearchScope
import java.nio.file.Paths

/**
 * Provides "Go to Related" functionality from YAML configuration files to corresponding Java test methods.
 * Users can navigate from a YAML file back to the Java test method that uses it.
 */
class YamlToTestGotoRelatedProvider : GotoRelatedProvider() {
    
    private val LOG = Logger.getInstance(YamlToTestGotoRelatedProvider::class.java)

    override fun getItems(psiElement: PsiElement): List<GotoRelatedItem> {
        val psiFile = psiElement.containingFile ?: return emptyList()
        val virtualFile = psiFile.virtualFile ?: return emptyList()

        // Check if this is a valid YAML configuration file
        if (!PathMapper.isValidYamlConfigFile(virtualFile)) {
            return emptyList()
        }

        val project = psiElement.project
        val mappingResult = PathMapper.mapYamlToJava(virtualFile, project) ?: return emptyList()

        // Find the Java class
        val javaClass = findJavaClass(project, mappingResult) ?: run {
            LOG.debug("Java class not found: ${mappingResult.packageName}.${mappingResult.className}")
            return emptyList()
        }

        // Find the test method in the class
        val testMethod = findTestMethod(javaClass, mappingResult.methodName) ?: run {
            LOG.debug("Test method not found: ${mappingResult.methodName} in ${javaClass.qualifiedName}")
            return emptyList()
        }

        // Create a GotoRelatedItem for the test method
        return listOf(
            GotoRelatedItem(
                testMethod,
                "Test Method: ${mappingResult.methodName}"
            )
        )
    }

    /**
     * Finds the Java class based on the mapping result.
     */
    private fun findJavaClass(
        project: com.intellij.openapi.project.Project,
        result: PathMapper.YamlToJavaResult
    ): PsiClass? {
        val psiManager = PsiManager.getInstance(project)
        val projectBasePath = project.basePath ?: return null
        
        // Construct full Java file path
        val javaFilePath = Paths.get(projectBasePath, result.javaFilePath)
        val virtualFile = LocalFileSystem.getInstance().findFileByPath(javaFilePath.toString()) 
            ?: return null

        val psiFile = psiManager.findFile(virtualFile) as? PsiJavaFile ?: return null
        
        // Find the class with matching name
        return psiFile.classes.firstOrNull { it.name == result.className }
    }

    /**
     * Finds the test method with @Test annotation in the given class.
     */
    private fun findTestMethod(psiClass: PsiClass, methodName: String): PsiMethod? {
        return psiClass.methods
            .filter { it.name == methodName }
            .firstOrNull { hasTestAnnotation(it) }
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
