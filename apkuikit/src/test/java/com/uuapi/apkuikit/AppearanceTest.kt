package com.uuapi.apkuikit

import com.uuapi.apkuikit.theme.ColorMode
import com.uuapi.apkuikit.theme.ColorSpecOption
import com.uuapi.apkuikit.theme.ContrastOption
import com.uuapi.apkuikit.theme.DefaultStatusDark
import com.uuapi.apkuikit.theme.DefaultStatusLight
import com.uuapi.apkuikit.theme.KeyColors
import com.uuapi.apkuikit.theme.PaletteStyleOption
import com.uuapi.apkuikit.theme.StatusLevel
import com.uuapi.apkuikit.theme.ApkUiStyle
import com.uuapi.apkuikit.theme.statusLabel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppearanceTest {
    @Test
    fun enumsRestoreFromPersistedKeysAndFallBackSafely() {
        assertEquals(ApkUiStyle.MOCHI, ApkUiStyle.from("nothing")) // legacy 0.3.x key
        assertEquals(4, ApkUiStyle.entries.size)
        assertEquals(ApkUiStyle.COUI, ApkUiStyle.from("missing"))
        assertEquals(ColorMode.DARK_AMOLED, ColorMode.from("dark_amoled"))
        assertEquals(ColorMode.MONET_SYSTEM, ColorMode.from(null))
        assertEquals(PaletteStyleOption.FRUIT_SALAD, PaletteStyleOption.from("FruitSalad"))
        assertEquals(PaletteStyleOption.TONAL_SPOT, PaletteStyleOption.from("unknown"))
        assertEquals(ColorSpecOption.SPEC_2021, ColorSpecOption.from("SPEC_2021"))
        assertEquals(ContrastOption.HIGH, ContrastOption.from("HIGH"))
        assertEquals(ContrastOption.STANDARD, ContrastOption.from("nope"))
    }

    @Test
    fun onlyFourPaletteStylesSupportSpec2025() {
        val supported = PaletteStyleOption.entries.filter { it.supportsSpec2025 }.map { it.key }
        assertEquals(listOf("TonalSpot", "Neutral", "Vibrant", "Expressive"), supported)
    }

    @Test
    fun monetAndAmoledFlagsStayConsistent() {
        assertTrue(ColorMode.MONET_DARK.monet)
        assertTrue(ColorMode.MONET_DARK.forcedDark)
        assertFalse(ColorMode.MONET_DARK.followsSystem)
        assertTrue(ColorMode.DARK_AMOLED.amoled)
        assertTrue(ColorMode.SYSTEM.followsSystem)
        assertNotEquals(KeyColors.DEFAULT_SEED, KeyColors.all.first().argb)
    }

    @Test
    fun statusSemanticColoursAndLabelsAreStable() {
        assertEquals("正常", statusLabel(StatusLevel.OK))
        assertEquals("注意", statusLabel(StatusLevel.WARN))
        assertEquals("异常", statusLabel(StatusLevel.FAIL))
        assertEquals("无法检测", statusLabel(StatusLevel.UNKNOWN))
        assertEquals("说明", statusLabel(StatusLevel.INFO))
        assertEquals(
            4,
            listOf(
                DefaultStatusLight.ok, DefaultStatusLight.warn, DefaultStatusLight.fail,
                DefaultStatusLight.neutral,
            ).distinct().size,
        )
        assertNotEquals(DefaultStatusLight.ok, DefaultStatusDark.ok)
    }
}
