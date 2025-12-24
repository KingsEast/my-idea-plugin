package com.github.kingseast.myideaplugin.navigation

import com.intellij.openapi.vfs.VirtualFile
import com.intellij.psi.PsiClass
import com.intellij.psi.PsiMethod
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import org.junit.Test
import org.mockito.Mockito.*

class PathMapperTest : BasePlatformTestCase() {

    fun testIsValidTestClass_ValidPackage() {
        val psiClass = mock(PsiClass::class.java)
        `when`(psiClass.qualifiedName).thenReturn("com.nio.dd.naf.otdbff.cases.api.cetus.V1InOrderDetailGetCase")
        
        assertTrue(PathMapper.isValidTestClass(psiClass))
    }

    fun testIsValidTestClass_InvalidPackage() {
        val psiClass = mock(PsiClass::class.java)
        `when`(psiClass.qualifiedName).thenReturn("com.example.test.MyTestCase")
        
        assertFalse(PathMapper.isValidTestClass(psiClass))
    }

    fun testIsValidYamlConfigFile_ValidPath() {
        val virtualFile = mock(VirtualFile::class.java)
        `when`(virtualFile.path).thenReturn("/project/naf-xx-case/src/test/resources/case/cetus/V1InOrderDetailGetCase/V1InOrderDetailGet.yaml")
        
        assertTrue(PathMapper.isValidYamlConfigFile(virtualFile))
    }

    fun testIsValidYamlConfigFile_ValidPathWithYmlExtension() {
        val virtualFile = mock(VirtualFile::class.java)
        `when`(virtualFile.path).thenReturn("/project/naf-xx-case/src/test/resources/case/cetus/V1InOrderDetailGetCase/V1InOrderDetailGet.yml")
        
        assertTrue(PathMapper.isValidYamlConfigFile(virtualFile))
    }

    fun testIsValidYamlConfigFile_InvalidPath() {
        val virtualFile = mock(VirtualFile::class.java)
        `when`(virtualFile.path).thenReturn("/project/src/test/resources/config/test.yaml")
        
        assertFalse(PathMapper.isValidYamlConfigFile(virtualFile))
    }

    fun testMapYamlToJava_ValidPath() {
        val virtualFile = mock(VirtualFile::class.java)
        `when`(virtualFile.path).thenReturn("/project/naf-xx-case/src/test/resources/case/cetus/V1InOrderDetailGetCase/V1InOrderDetailGet.yaml")
        
        val result = PathMapper.mapYamlToJava(virtualFile, project)
        
        assertNotNull(result)
        assertEquals("com.nio.dd.naf.otdbff.cases.api.cetus", result?.packageName)
        assertEquals("V1InOrderDetailGetCase", result?.className)
        assertEquals("V1InOrderDetailGet", result?.methodName)
        assertTrue(result?.javaFilePath?.contains("naf-xx-case/src/main/java") == true)
        assertTrue(result?.javaFilePath?.endsWith("V1InOrderDetailGetCase.java") == true)
    }

    fun testMapYamlToJava_NoModulePath() {
        val virtualFile = mock(VirtualFile::class.java)
        `when`(virtualFile.path).thenReturn("/project/naf-xx-case/src/test/resources/case/SimpleCase/simpleTest.yaml")
        
        val result = PathMapper.mapYamlToJava(virtualFile, project)
        
        assertNotNull(result)
        assertEquals("com.nio.dd.naf.otdbff.cases.api", result?.packageName)
        assertEquals("SimpleCase", result?.className)
        assertEquals("simpleTest", result?.methodName)
    }

    fun testMapYamlToJava_InvalidPath() {
        val virtualFile = mock(VirtualFile::class.java)
        `when`(virtualFile.path).thenReturn("/project/src/test/resources/config/test.yaml")
        
        val result = PathMapper.mapYamlToJava(virtualFile, project)
        
        assertNull(result)
    }

    fun testMapYamlToJava_NestedModulePath() {
        val virtualFile = mock(VirtualFile::class.java)
        `when`(virtualFile.path).thenReturn("/project/naf-xx-case/src/test/resources/case/module1/module2/TestCase/testMethod.yaml")
        
        val result = PathMapper.mapYamlToJava(virtualFile, project)
        
        assertNotNull(result)
        assertEquals("com.nio.dd.naf.otdbff.cases.api.module1.module2", result?.packageName)
        assertEquals("TestCase", result?.className)
        assertEquals("testMethod", result?.methodName)
    }

    override fun getTestDataPath(): String {
        return "src/test/testData"
    }
}
package com.github.kingseast.myideaplugin.navigation

import com.intellij.openapi.vfs.VirtualFile
import com.intellij.psi.PsiClass
import com.intellij.psi.PsiMethod
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import org.junit.Test
import org.mockito.Mockito.*

class PathMapperTest : BasePlatformTestCase() {

    fun testIsValidTestClass_ValidPackage() {
        val psiClass = mock(PsiClass::class.java)
        `when`(psiClass.qualifiedName).thenReturn("com.nio.dd.naf.otdbff.cases.api.cetus.V1InOrderDetailGetCase")
        
        assertTrue(PathMapper.isValidTestClass(psiClass))
    }

    fun testIsValidTestClass_InvalidPackage() {
        val psiClass = mock(PsiClass::class.java)
        `when`(psiClass.qualifiedName).thenReturn("com.example.test.MyTestCase")
        
        assertFalse(PathMapper.isValidTestClass(psiClass))
    }

    fun testIsValidYamlConfigFile_ValidPath() {
        val virtualFile = mock(VirtualFile::class.java)
        `when`(virtualFile.path).thenReturn("/project/naf-xx-case/src/test/resources/case/cetus/V1InOrderDetailGetCase/V1InOrderDetailGet.yaml")
        
        assertTrue(PathMapper.isValidYamlConfigFile(virtualFile))
    }

    fun testIsValidYamlConfigFile_ValidPathWithYmlExtension() {
        val virtualFile = mock(VirtualFile::class.java)
        `when`(virtualFile.path).thenReturn("/project/naf-xx-case/src/test/resources/case/cetus/V1InOrderDetailGetCase/V1InOrderDetailGet.yml")
        
        assertTrue(PathMapper.isValidYamlConfigFile(virtualFile))
    }

    fun testIsValidYamlConfigFile_InvalidPath() {
        val virtualFile = mock(VirtualFile::class.java)
        `when`(virtualFile.path).thenReturn("/project/src/test/resources/config/test.yaml")
        
        assertFalse(PathMapper.isValidYamlConfigFile(virtualFile))
    }

    fun testMapYamlToJava_ValidPath() {
        val virtualFile = mock(VirtualFile::class.java)
        `when`(virtualFile.path).thenReturn("/project/naf-xx-case/src/test/resources/case/cetus/V1InOrderDetailGetCase/V1InOrderDetailGet.yaml")
        
        val result = PathMapper.mapYamlToJava(virtualFile, project)
        
        assertNotNull(result)
        assertEquals("com.nio.dd.naf.otdbff.cases.api.cetus", result?.packageName)
        assertEquals("V1InOrderDetailGetCase", result?.className)
        assertEquals("V1InOrderDetailGet", result?.methodName)
        assertTrue(result?.javaFilePath?.contains("naf-xx-case/src/main/java") == true)
        assertTrue(result?.javaFilePath?.endsWith("V1InOrderDetailGetCase.java") == true)
    }

    fun testMapYamlToJava_NoModulePath() {
        val virtualFile = mock(VirtualFile::class.java)
        `when`(virtualFile.path).thenReturn("/project/naf-xx-case/src/test/resources/case/SimpleCase/simpleTest.yaml")
        
        val result = PathMapper.mapYamlToJava(virtualFile, project)
        
        assertNotNull(result)
        assertEquals("com.nio.dd.naf.otdbff.cases.api", result?.packageName)
        assertEquals("SimpleCase", result?.className)
        assertEquals("simpleTest", result?.methodName)
    }

    fun testMapYamlToJava_InvalidPath() {
        val virtualFile = mock(VirtualFile::class.java)
        `when`(virtualFile.path).thenReturn("/project/src/test/resources/config/test.yaml")
        
        val result = PathMapper.mapYamlToJava(virtualFile, project)
        
        assertNull(result)
    }

    fun testMapYamlToJava_NestedModulePath() {
        val virtualFile = mock(VirtualFile::class.java)
        `when`(virtualFile.path).thenReturn("/project/naf-xx-case/src/test/resources/case/module1/module2/TestCase/testMethod.yaml")
        
        val result = PathMapper.mapYamlToJava(virtualFile, project)
        
        assertNotNull(result)
        assertEquals("com.nio.dd.naf.otdbff.cases.api.module1.module2", result?.packageName)
        assertEquals("TestCase", result?.className)
        assertEquals("testMethod", result?.methodName)
    }

    override fun getTestDataPath(): String {
        return "src/test/testData"
    }
}
