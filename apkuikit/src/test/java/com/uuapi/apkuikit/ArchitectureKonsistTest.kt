package com.uuapi.apkuikit

import com.lemonappdev.konsist.api.Konsist
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Architecture guard rails backed by Konsist. They complement unit behaviour tests by keeping
 * the public library source set inside its namespace and avoiding reverse dependencies on the
 * sample app or on optional motion internals inside page templates.
 */
class ArchitectureKonsistTest {
    @Test
    fun productionKotlinFilesStayInsideLibraryNamespace() {
        val files = Konsist.scopeFromProduction().files
        assertTrue("Expected production Kotlin files", files.isNotEmpty())
        files.forEach { file ->
            val packageName = file.packagee?.name.orEmpty()
            assertTrue(
                "Unexpected production package in ${file.name}: $packageName",
                packageName.startsWith("com.uuapi.apkuikit"),
            )
            assertFalse(
                "Production file ${file.name} must not import sample code",
                file.imports.any { it.name.startsWith("com.uuapi.apkuikit.sample") },
            )
        }
    }

    @Test
    fun templatesDoNotImportSampleOrMotionInternals() {
        val templateFiles = Konsist.scopeFromProduction()
            .files
            .filter { it.packagee?.name == "com.uuapi.apkuikit.templates" }
        assertTrue("Expected templates package files", templateFiles.isNotEmpty())
        templateFiles.forEach { file ->
            assertFalse(
                "Template ${file.name} must stay free of sample imports",
                file.imports.any { it.name.startsWith("com.uuapi.apkuikit.sample") },
            )
            assertFalse(
                "Template ${file.name} must not depend on optional motion internals",
                file.imports.any { it.name.contains(".motion.") },
            )
        }
    }
}
