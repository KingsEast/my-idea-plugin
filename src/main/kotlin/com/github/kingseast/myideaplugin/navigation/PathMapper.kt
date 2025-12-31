package com.github.kingseast.myideaplugin.navigation

import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.psi.PsiClass
import com.intellij.psi.PsiMethod
import java.nio.file.Paths

/**
 * Utility class for bidirectional path mapping between Java test methods and YAML configuration files.
 */
object PathMapper {

    /**
     * Result of path mapping from Java to YAML.
     */
    data class JavaToYamlResult(
        val yamlPath: String,
        val fileExists: Boolean
    )

    /**
     * Result of path mapping from YAML to Java.
     */
    data class YamlToJavaResult(
        val packageName: String,
        val className: String,
        val methodName: String,
        val javaFilePath: String
    )

    /**
     * Maps a Java test method to its corresponding YAML configuration file.
     *
     * @param psiMethod The Java method with @Test annotation
     * @param project The current project
     * @return JavaToYamlResult containing the YAML file path and existence status, or null if mapping fails
     */
    fun mapJavaToYaml(psiMethod: PsiMethod, project: Project): JavaToYamlResult? {
        try {
            val containingClass = psiMethod.containingClass ?: return null
            val qualifiedName = containingClass.qualifiedName ?: return null
            
            val className = containingClass.name ?: return null
            val methodName = psiMethod.name
            
            // Extract module path after the PACKAGE_PREFIX
            var modulePath = ""
            if (qualifiedName.startsWith(PathMappingConfig.PACKAGE_PREFIX)) {
                val pathAfterPrefix = qualifiedName.substring(PathMappingConfig.PACKAGE_PREFIX.length)
                val normalizedPath = if (pathAfterPrefix.startsWith(".")) pathAfterPrefix.substring(1) else pathAfterPrefix
                val segments = normalizedPath.split(".")
                if (segments.size > 1) {
                    modulePath = segments.dropLast(1).joinToString("/")
                }
            } else {
                // For classes not matching the PACKAGE_PREFIX
                val packageName = qualifiedName.substringBeforeLast(".")
                if (packageName.isNotEmpty()) {
                    modulePath = packageName.replace(".", "/")
                }
            }

            // Get the module name from the file path
            val javaFile = containingClass.containingFile
            val virtualFile = javaFile.virtualFile
            val projectBasePath = project.basePath ?: return null
            
            val moduleName = virtualFile?.let {
                val relativePath = it.path.substring(projectBasePath.length + 1)
                relativePath.split("/")?.firstOrNull() ?: ""
            } ?: ""

            // Construct YAML file path
            val yamlRelativePath = if (modulePath.isEmpty()) {
                "$moduleName/${PathMappingConfig.YAML_ROOT_DIR}/$className/$methodName${PathMappingConfig.YAML_FILE_EXTENSION}"
            } else {
                "$moduleName/${PathMappingConfig.YAML_ROOT_DIR}/$modulePath/$className/$methodName${PathMappingConfig.YAML_FILE_EXTENSION}"
            }

            // Check if file exists
            val yamlFile = Paths.get(projectBasePath, yamlRelativePath).toFile()
            
            return JavaToYamlResult(
                yamlPath = yamlRelativePath,
                fileExists = yamlFile.exists()
            )
        } catch (e: com.intellij.openapi.progress.ProcessCanceledException) {
            // Rethrow control-flow exceptions
            throw e
        } catch (e: Exception) {
            return null
        }
    }

    /**
     * Maps a YAML configuration file to its corresponding Java test method.
     *
     * @param virtualFile The YAML file
     * @param project The current project
     * @return YamlToJavaResult containing Java class and method information, or null if mapping fails
     */
    fun mapYamlToJava(virtualFile: VirtualFile, project: Project): YamlToJavaResult? {
        try {
            val filePath = virtualFile.path
            
            // Validate the YAML path follows the convention
            val caseIndex = when {
                filePath.contains("/src/test/resources/case/") -> filePath.indexOf("/src/test/resources/case/")
                filePath.contains("/case/") -> filePath.indexOf("/case/")
                else -> -1
            }
            
            if (caseIndex == -1) return null

            // Get the module name from the file path
            var moduleName = ""
            
            // Try to find the src directory in the path
            val srcIndex = filePath.indexOf("/src/")
            if (srcIndex > 0) {
                val pathBeforeSrc = filePath.substring(0, srcIndex)
                moduleName = pathBeforeSrc.split("/")?.lastOrNull() ?: ""
            } else if (filePath.contains("/case/")) {
                // Fallback: Find the directory before /case/
                val caseIndex = filePath.indexOf("/case/")
                val pathBeforeCase = filePath.substring(0, caseIndex)
                moduleName = pathBeforeCase.split("/")?.lastOrNull() ?: ""
            }
            
            // If we still don't have a module name, try to extract it from the project path
            if (moduleName.isBlank() && filePath.contains("-case/")) {
                val caseModuleIndex = filePath.indexOf("-case/")
                moduleName = filePath.substring(0, caseModuleIndex + 5).split("/")?.lastOrNull() ?: ""
            }

            // Extract path after "case/"
            val relativePath = when {
                filePath.contains("/src/test/resources/case/") -> 
                    filePath.substring(caseIndex + "/src/test/resources/case/".length)
                filePath.contains("/case/") -> 
                    filePath.substring(caseIndex + "/case/".length)
                else -> ""
            }
            
            // Remove file extension
            val pathWithoutExtension = when {
                relativePath.endsWith(PathMappingConfig.YAML_FILE_EXTENSION) -> 
                    relativePath.removeSuffix(PathMappingConfig.YAML_FILE_EXTENSION)
                relativePath.endsWith(PathMappingConfig.YML_FILE_EXTENSION) -> 
                    relativePath.removeSuffix(PathMappingConfig.YML_FILE_EXTENSION)
                else -> return null
            }

            // Split path to extract components
            val pathParts = pathWithoutExtension.split("/")
            if (pathParts.size < 2) return null

            // Last part is method name, second to last is class name, rest is module path
            val methodName = pathParts.last()
            val className = pathParts[pathParts.size - 2]
            val modulePath = pathParts.dropLast(2).joinToString("/")

            // Construct package name using the configured prefix
            val packageName = if (modulePath.isEmpty()) {
                PathMappingConfig.PACKAGE_PREFIX
            } else {
                "${PathMappingConfig.PACKAGE_PREFIX}.${modulePath.replace("/", ".")}"
            }

            // Construct Java file path with module name
            val javaFilePath = "$moduleName/${PathMappingConfig.JAVA_SOURCE_DIR}/${packageName.replace(".", "/")}/$className.java"

            return YamlToJavaResult(
                packageName = packageName,
                className = className,
                methodName = methodName,
                javaFilePath = javaFilePath
            )
        } catch (e: com.intellij.openapi.progress.ProcessCanceledException) {
            // Rethrow control-flow exceptions
            throw e
        } catch (e: Exception) {
            return null
        }
    }

    /**
     * Checks if a Java class is a valid test class.
     * Any non-null qualified name is considered valid.
     */
    fun isValidTestClass(psiClass: PsiClass): Boolean {
        return psiClass.qualifiedName != null
    }

    /**
     * Checks if a YAML file follows the expected path convention.
     */
    fun isValidYamlConfigFile(virtualFile: VirtualFile): Boolean {
        val filePath = virtualFile.path
        return (filePath.contains("/src/test/resources/case/") || filePath.contains("/case/") || filePath.startsWith("case/")) &&
               (filePath.endsWith(PathMappingConfig.YAML_FILE_EXTENSION) || 
                filePath.endsWith(PathMappingConfig.YML_FILE_EXTENSION))
    }
}
