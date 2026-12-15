package com.uuapi.uikit

import com.uuapi.uikit.theme.toMaterialScheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import ui.feice.mochi.nothing.nothingColorScheme

class NothingPaletteTest {
    @Test
    fun fixedRolesFollowTheNothingPaletteInsteadOfBaselinePurple() {
        val nothing = nothingColorScheme(isDark = false)
        val material = nothing.toMaterialScheme()
        assertEquals(nothing.primaryContainer, material.primaryFixed)
        assertEquals(nothing.primaryContainer, material.primaryFixedDim)
        assertEquals(nothing.onPrimaryContainer, material.onPrimaryFixed)
        assertEquals(nothing.secondaryContainer, material.secondaryFixed)
        assertEquals(nothing.tertiaryContainer, material.tertiaryFixed)
        assertNotEquals(material.primary, material.primaryFixed)
    }

    @Test
    fun darkNothingFixedRolesStayInTheMonochromeFamily() {
        val nothing = nothingColorScheme(isDark = true)
        val material = nothing.toMaterialScheme()
        assertEquals(nothing.primaryContainer, material.primaryFixed)
        assertEquals(nothing.onPrimaryContainer, material.onPrimaryFixedVariant)
        assertEquals(nothing.secondaryContainer, material.secondaryFixedDim)
        assertEquals(nothing.tertiaryContainer, material.tertiaryFixed)
    }
}
