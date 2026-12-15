package com.uuapi.uikit

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BottomBarVisibilityTest {
    @Test
    fun smallDragDoesNotHideBar() {
        val state = BottomBarVisibility(thresholdPx = 18f)
        state.accumulate(-17f)
        assertTrue(state.visible)
    }

    @Test
    fun accumulatedDragHidesBarAtThreshold() {
        val state = BottomBarVisibility(thresholdPx = 18f)
        state.accumulate(-10f)
        state.accumulate(-8f)
        assertFalse(state.visible)
    }

    @Test
    fun reverseDragRevealsBar() {
        val state = BottomBarVisibility(thresholdPx = 18f)
        state.accumulate(-30f)
        state.accumulate(18f)
        assertTrue(state.visible)
    }

    @Test
    fun consumedFlingCanHideBarWithoutExtraDrag() {
        val state = BottomBarVisibility(thresholdPx = 18f)
        state.accumulate(-40f)
        assertFalse(state.visible)
    }

    @Test
    fun resetRestoresVisibilityAndClearsAccumulation() {
        val state = BottomBarVisibility(thresholdPx = 18f)
        state.accumulate(-17f)
        state.accumulate(-30f)
        state.reset()
        state.accumulate(-17f)
        assertTrue(state.visible)
    }
}
