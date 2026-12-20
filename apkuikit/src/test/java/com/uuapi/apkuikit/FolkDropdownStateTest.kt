package com.uuapi.apkuikit

import org.junit.Assert.assertThrows
import org.junit.Test

class FolkDropdownStateTest {
    @Test
    fun acceptsValidSelection() {
        validateDropdownState(optionCount = 3, selectedIndex = 2)
    }

    @Test
    fun rejectsEmptyOptions() {
        assertThrows(IllegalArgumentException::class.java) {
            validateDropdownState(optionCount = 0, selectedIndex = 0)
        }
    }

    @Test
    fun rejectsNegativeSelection() {
        assertThrows(IllegalArgumentException::class.java) {
            validateDropdownState(optionCount = 3, selectedIndex = -1)
        }
    }

    @Test
    fun rejectsOutOfRangeSelection() {
        assertThrows(IllegalArgumentException::class.java) {
            validateDropdownState(optionCount = 3, selectedIndex = 3)
        }
    }
}
