package com.uuapi.apkuikit.catalog

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogDataTest {
    @Test
    fun catalogExposesExpectedInventory() {
        assertEquals(118, ApkUiCatalog.entries.size)
        assertEquals(13, ApkUiCatalog.categories.size)
        assertEquals(CatalogCategory.all, ApkUiCatalog.categories)
    }

    @Test
    fun entryIdsAreUnique() {
        val ids = ApkUiCatalog.entries.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun everyEntryBelongsToADeclaredCategory() {
        val known = ApkUiCatalog.categories.toSet()
        ApkUiCatalog.entries.forEach { entry ->
            assertTrue("unknown category: " + entry.category, entry.category in known)
        }
        val used = ApkUiCatalog.entries.map { it.category }.toSet()
        assertEquals(known, used)
    }

    @Test
    fun entryFieldsAreFilledAndSnippetsAvoidDollarTemplates() {
        ApkUiCatalog.entries.forEach { entry ->
            assertTrue("empty id", entry.id.isNotBlank())
            assertTrue("empty name: " + entry.id, entry.name.isNotBlank())
            assertTrue("empty description: " + entry.id, entry.description.isNotBlank())
            assertTrue("empty code: " + entry.id, entry.code.isNotBlank())
            assertFalse("dollar template in snippet: " + entry.id, entry.code.contains('$'))
        }
    }
}

class CatalogSelectionCodeTest {
    @Test
    fun emptySelectionStillProducesHeader() {
        assertEquals("// ApkUiKit 素材库 · 已选 0 项", buildSelectionCode(emptyList()))
    }

    @Test
    fun mergedCodeKeepsOrderAndComments() {
        val first = ApkUiCatalog.entries[0]
        val second = ApkUiCatalog.entries[1]
        val expected = "// ApkUiKit 素材库 · 已选 2 项" +
            "\n\n// ── " + first.name + " · " + first.category + " ──" +
            "\n// " + first.description + "\n" + first.code +
            "\n\n// ── " + second.name + " · " + second.category + " ──" +
            "\n// " + second.description + "\n" + second.code
        assertEquals(expected, buildSelectionCode(listOf(first, second)))
    }

    @Test
    fun mergingEveryEntryIncludesAllSnippets() {
        val entries = ApkUiCatalog.entries
        val merged = buildSelectionCode(entries)
        assertTrue(merged.startsWith("// ApkUiKit 素材库 · 已选 118 项"))
        entries.forEach { entry ->
            assertTrue("missing snippet: " + entry.id, merged.contains(entry.code))
        }
    }
}
