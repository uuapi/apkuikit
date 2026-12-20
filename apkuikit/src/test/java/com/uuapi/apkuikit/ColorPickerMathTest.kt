package com.uuapi.apkuikit

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ColorPickerMathTest {
    @Test
    fun hsvConvertsPrimaryAndNeutralColors() {
        assertEquals(0xFFFF0000.toInt(), hsvToArgb(0f, 1f, 1f))
        assertEquals(0xFF00FF00.toInt(), hsvToArgb(120f, 1f, 1f))
        assertEquals(0xFF0000FF.toInt(), hsvToArgb(240f, 1f, 1f))
        assertEquals(0xFFFFFF00.toInt(), hsvToArgb(60f, 1f, 1f))
        assertEquals(0xFF000000.toInt(), hsvToArgb(320f, 0.9f, 0f))
        assertEquals(0xFFFFFFFF.toInt(), hsvToArgb(320f, 0f, 1f))
        assertEquals(0xFF808080.toInt(), hsvToArgb(30f, 0f, 0.5019608f))
    }

    @Test
    fun hsvWrapsHueAndClampsChannels() {
        assertEquals(0xFF0000FF.toInt(), hsvToArgb(-120f, 1f, 1f))
        assertEquals(0xFFFF0000.toInt(), hsvToArgb(720f, 1f, 1f))
        assertEquals(0xFFFF0000.toInt(), hsvToArgb(360f, 5f, 5f))
        // NaN hue falls back to 0 (red); NaN saturation/value fall back to 0.
        assertEquals(0xFFFF0000.toInt(), hsvToArgb(Float.NaN, 1f, 1f))
        assertEquals(0xFF000000.toInt(), hsvToArgb(120f, Float.NaN, Float.NaN))
    }

    @Test
    fun hsvEncodesAlpha() {
        assertEquals(0x80FF0000.toInt(), hsvToArgb(0f, 1f, 1f, 0.5f))
        assertEquals(0xFF00FF00.toInt(), hsvToArgb(120f, 1f, 1f, Float.NaN))
        assertEquals(0x0000FF00, hsvToArgb(120f, 1f, 1f, 0f))
    }

    @Test
    fun argbToHsvRoundTripsSaturatedColors() {
        val samples = listOf(0xFFFF0000.toInt(), 0xFF00FF00.toInt(), 0xFF0000FF.toInt(), 0xFF3F51B5.toInt(), 0xFF00BCD4.toInt(), 0xFFFF9800.toInt())
        samples.forEach { argb ->
            val hsv = argbToHsv(argb)
            assertEquals(argb, hsvToArgb(hsv.hue, hsv.saturation, hsv.value))
        }
    }

    @Test
    fun argbToHsvHandlesNeutralsAndKnownHues() {
        assertEquals(HsvColor(0f, 0f, 0f), argbToHsv(0xFF000000.toInt()))
        assertEquals(0f, argbToHsv(0xFFFFFFFF.toInt()).saturation, 0f)
        assertEquals(1f, argbToHsv(0xFFFFFFFF.toInt()).value, 0f)
        val cyan = argbToHsv(0xFF00FFFF.toInt())
        assertEquals(180f, cyan.hue, 0.001f)
        val magenta = argbToHsv(0xFFFF00FF.toInt())
        assertEquals(300f, magenta.hue, 0.001f)
    }

    @Test
    fun normalizeHueAndHexFormattingAreDeterministic() {
        assertEquals(10f, normalizeHue(370f), 0f)
        assertEquals(330f, normalizeHue(-30f), 0f)
        assertEquals(0f, normalizeHue(Float.NaN), 0f)
        assertEquals(0f, normalizeHue(Float.POSITIVE_INFINITY), 0f)
        assertEquals("#0A0B0C", formatRgbHex(0xFF0A0B0C.toInt()))
        assertEquals("#FFFFFF", formatRgbHex(0xFFFFFFFF.toInt()))
    }

    @Test
    fun defaultPresetsMatchKeyColors() {
        assertTrue(DefaultStyleColorPresets.isNotEmpty())
        assertEquals(DefaultStyleColorPresets.size, DefaultStyleColorPresets.map { it.value }.toSet().size)
    }
}
