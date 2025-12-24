package com.github.kingseast.myideaplugin.navigation

import com.intellij.openapi.diagnostic.Logger
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.psi.PsiClass
import com.intellij.psi.PsiMethod
import java.nio.file.Paths

/**
 * Utility class for bidirectional path mapping between Java test methods and YAML configuration files.
 */
object PathMapper {
    private val LOG = Logger.getInstance(PathMapper::class.java)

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
            
            // Validate package path follows the convention
            if (!qualifiedName.startsWith(PathMappingConfig.PACKAGE_PREFIX)) {
                LOG.debug("Package path does not match convention: $qualifiedName")
                return null
            }

            // Extract module path after the fixed prefix
            val modulePath = qualifiedName
                .removePrefix(PathMappingConfig.PACKAGE_PREFIX)
                .removePrefix(".")
                .replace(".", "/")

            val className = containingClass.name ?: return null
            val methodName = psiMethod.name

            // Construct YAML file path
            // Format: {project-root}/{YAML_ROOT_DIR}/{modulePath}/{ClassName}/{MethodName}.yaml
            val yamlRelativePath = if (modulePath.isEmpty()) {
                "${PathMappingConfig.YAML_ROOT_DIR}/$className/$methodName${PathMappingConfig.YAML_FILE_EXTENSION}"
            } else {
                "${PathMappingConfig.YAML_ROOT_DIR}/$modulePath/$className/$methodName${PathMappingConfig.YAML_FILE_EXTENSION}"
            }

            // Check if file exists
            val projectBasePath = project.basePath ?: return null
            val yamlFile = Paths.get(projectBasePath, yamlRelativePath).toFile()
            
            return JavaToYamlResult(
                yamlPath = yamlRelativePath,
                fileExists = yamlFile.exists()
            )
        } catch (e: Exception) {
            LOG.error("Error mapping Java to YAML", e)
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
            // Expected format: */src/test/resources/case/{module}/{ClassName}/{MethodName}.yaml
            val caseIndex = filePath.indexOf("/src/test/resources/case/")
            if (caseIndex == -1) {
                LOG.debug("YAML path does not match convention: $filePath")
                return null
            }

            // Extract path after "case/"
            val relativePath = filePath.substring(caseIndex + "/src/test/resources/case/".length)
            
            // Remove file extension
            val pathWithoutExtension = when {
                relativePath.endsWith(PathMappingConfig.YAML_FILE_EXTENSION) -> 
                    relativePath.removeSuffix(PathMappingConfig.YAML_FILE_EXTENSION)
                relativePath.endsWith(PathMappingConfig.YML_FILE_EXTENSION) -> 
                    relativePath.removeSuffix(PathMappingConfig.YML_FILE_EXTENSION)
                else -> return null
            }

            // Split path to extract components
            // Format: {module}/{ClassName}/{MethodName}
            val pathParts = pathWithoutExtension.split("/")
            if (pathParts.size < 2) {
                LOG.debug("Invalid YAML path structure: $pathWithoutExtension")
                return null
            }

            // Last part is method name, second to last is class name, rest is module path
            val methodName = pathParts.last()
            val className = pathParts[pathParts.size - 2]
            val modulePath = pathParts.dropLast(2).joinToString("/")

            // Construct package name
            val packageName = if (modulePath.isEmpty()) {
                PathMappingConfig.PACKAGE_PREFIX
            } else {
                "${PathMappingConfig.PACKAGE_PREFIX}.${modulePath.replace("/", ".")}"
            }

            // Construct Java file path
            val javaFilePath = if (modulePath.isEmpty()) {
                "${PathMappingConfig.JAVA_SOURCE_DIR}/${PathMappingConfig.PACKAGE_PREFIX.replace(".", "/")}/$className.java"
            } else {
                "${PathMappingConfig.JAVA_SOURCE_DIR}/${PathMappingConfig.PACKAGE_PREFIX.replace(".", "/")}/$modulePath/$className.java"
            }

            return YamlToJavaResult(
                packageName = packageName,
                className = className,
                methodName = methodName,
                javaFilePath = javaFilePath
            )
        } catch (e: Exception) {
            LOG.error("Error mapping YAML to Java", e)
            return null
        }
    }

    /**
     * Checks if a Java class follows the expected path convention.
     */
    fun isValidTestClass(psiClass: PsiClass): Boolean {
        val qualifiedName = psiClass.qualifiedName ?: return false
        return qualifiedName.startsWith(PathMappingConfig.PACKAGE_PREFIX)
    }

    /**
     * Checks if a YAML file follows the expected path convention.
     */
    fun isValidYamlConfigFile(virtualFile: VirtualFile): Boolean {
        val filePath = virtualFile.path
        return filePath.contains("/src/test/resources/case/") &&
               (filePath.endsWith(PathMappingConfig.YAML_FILE_EXTENSION) || 
                filePath.endsWith(PathMappingConfig.YML_FILE_EXTENSION))
    }
}
