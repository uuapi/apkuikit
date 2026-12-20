package com.uuapi.apkuikit

import org.junit.Assert.assertEquals
import org.junit.Test

class ApkUiKitMathTest {
    @Test
    fun finiteValuesAreClampedToUnitRange() {
        assertEquals(0.7f, 0.7f.safeUnit(0.5f), 0f)
        assertEquals(0f, (-2f).safeUnit(0.5f), 0f)
        assertEquals(1f, 2f.safeUnit(0.5f), 0f)
    }

    @Test
    fun nonFiniteValuesFallBackBeforeClamping() {
        assertEquals(0.5f, Float.NaN.safeUnit(0.5f), 0f)
        assertEquals(0.5f, Float.NEGATIVE_INFINITY.safeUnit(0.5f), 0f)
        assertEquals(0.5f, Float.POSITIVE_INFINITY.safeUnit(0.5f), 0f)
    }

    @Test
    fun invalidFallbackIsAlsoClamped() {
        assertEquals(0f, Float.NaN.safeUnit(-1f), 0f)
        assertEquals(1f, Float.NaN.safeUnit(4f), 0f)
    }
}
