package com.github.kingseast.myideaplugin.navigation

/**
 * Configuration for path mapping between Java test methods and YAML configuration files.
 */
object PathMappingConfig {
    /**
     * Fixed package prefix for Java test classes.
     * Example: com.nio.dd.naf.otdbff.cases.api
     */
    const val PACKAGE_PREFIX = "com.nio.dd.naf.otdbff.cases.api"

    /**
     * Source directory for Java test classes relative to module root.
     * Example: naf-xx-case/src/main/java
     */
    const val JAVA_SOURCE_DIR = "naf-xx-case/src/main/java"

    /**
     * Root directory for YAML configuration files relative to module root.
     * Example: naf-xx-case/src/test/resources/case
     */
    const val YAML_ROOT_DIR = "naf-xx-case/src/test/resources/case"

    /**
     * File extension for YAML configuration files.
     */
    const val YAML_FILE_EXTENSION = ".yaml"

    /**
     * Alternative file extension for YAML files.
     */
    const val YML_FILE_EXTENSION = ".yml"
}
