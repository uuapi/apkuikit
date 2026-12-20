package com.uuapi.apkuikit

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PrimitivesTest {
    @Test
    fun positiveIntegerDirection() {
        assertTrue(numericTextRises("9", "10"))
        assertFalse(numericTextRises("10", "9"))
    }

    @Test
    fun negativeNumberDirectionUsesNumericValue() {
        assertFalse(numericTextRises("-9", "-10"))
        assertTrue(numericTextRises("-10", "-9"))
    }

    @Test
    fun decimalDirectionUsesNumericValue() {
        assertFalse(numericTextRises("9.10", "9.09"))
        assertTrue(numericTextRises("1.9", "2.0"))
    }

    @Test
    fun nonNumericLabelsUseLengthThenLexicographicOrder() {
        assertTrue(numericTextRises("A", "AB"))
        assertTrue(numericTextRises("A", "B"))
        assertFalse(numericTextRises("B", "A"))
    }
}
