package com.uuapi.apkuikit

import org.junit.Assert.assertEquals
import org.junit.Test

class InputSafetyTest {
    // ---- clipToMaxLength ----

    @Test
    fun clipKeepsTextWithinLimit() {
        assertEquals("abc", clipToMaxLength("abc", 4))
        assertEquals("abc", clipToMaxLength("abc", 3))
        assertEquals("", clipToMaxLength("abc", 0))
        assertEquals("", clipToMaxLength("abc", -3))
    }

    @Test
    fun clipCutsPlainCharsAtTheLimit() {
        assertEquals("abcd", clipToMaxLength("abcdef", 4))
    }

    @Test
    fun clipNeverSplitsASurrogatePair() {
        // "abc" + emoji (two UTF-16 units): the limit lands between the emoji's halves.
        assertEquals("abc", clipToMaxLength("abc\uD83D\uDE00", 4))
        // Emoji first: a limit of 1 falls between the halves of the emoji.
        assertEquals("", clipToMaxLength("\uD83D\uDE00ab", 1))
        // A limit right after a complete pair is untouched.
        assertEquals("\uD83D\uDE00", clipToMaxLength("\uD83D\uDE00ab", 2))
    }

    @Test
    fun clipLeavesAlreadyMalformedInputAlone() {
        // A lone high surrogate at the cut has no low surrogate after it, so nothing backs off.
        assertEquals("a\uD83D", clipToMaxLength("a\uD83Db", 2))
    }

    // ---- safeSliderArgs ----

    @Test
    fun sliderKeepsAValidRange() {
        val (range, value) = safeSliderArgs(0.4f, 0f..1f)
        assertEquals(0f..1f, range)
        assertEquals(0.4f, value, 0f)
    }

    @Test
    fun sliderClampsOutsideValues() {
        assertEquals(1f, safeSliderArgs(7f, 0f..1f).second, 0f)
        assertEquals(0f, safeSliderArgs(-7f, 0f..1f).second, 0f)
    }

    @Test
    fun sliderSwapsAReversedRangeInsteadOfThrowing() {
        val (range, value) = safeSliderArgs(3f, 10f..0f)
        assertEquals(0f..10f, range)
        assertEquals(3f, value, 0f)
    }

    @Test
    fun sliderReplacesNonFiniteBounds() {
        assertEquals(0f..1f, safeSliderArgs(0.5f, Float.NaN..1f).first)
        assertEquals(0f..1f, safeSliderArgs(0.5f, 0f..Float.POSITIVE_INFINITY).first)
    }

    @Test
    fun sliderMapsANonFiniteValueToTheRangeStart() {
        assertEquals(2f, safeSliderArgs(Float.NaN, 2f..8f).second, 0f)
    }
}
