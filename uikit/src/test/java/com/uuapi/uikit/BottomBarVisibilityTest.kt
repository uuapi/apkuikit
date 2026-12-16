package com.uuapi.uikit

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BottomBarVisibilityTest {
    private fun state() = BottomBarVisibility(thresholdPx = 18f, flingThresholdPxPerSecond = 180f)

    @Test
    fun smallDragDoesNotHideBar() {
        val state = state()
        state.accumulate(-17f)
        assertTrue(state.visible)
    }

    @Test
    fun accumulatedDragHidesBarAtThreshold() {
        val state = state()
        state.accumulate(-10f)
        state.accumulate(-8f)
        assertFalse(state.visible)
    }

    @Test
    fun reverseDragRevealsBar() {
        val state = state()
        state.accumulate(-30f)
        state.accumulate(18f)
        assertTrue(state.visible)
    }

    @Test
    fun consumedFlingCanHideBarWithoutExtraDrag() {
        val state = state()
        state.onFling(consumedVelocityY = -500f)
        assertFalse(state.visible)
    }

    @Test
    fun availableFlingVelocityAlsoCounts() {
        val state = state()
        state.onFling(consumedVelocityY = 0f, availableVelocityY = -500f)
        assertFalse(state.visible)
    }

    @Test
    fun splitFlingVelocityUsesCombinedMagnitude() {
        val state = state()
        state.onFling(consumedVelocityY = -100f, availableVelocityY = -100f)
        assertFalse(state.visible)
    }

    @Test
    fun downwardFlingRevealsBar() {
        val state = state()
        state.onFling(consumedVelocityY = -500f)
        assertFalse(state.visible)
        state.onFling(consumedVelocityY = 500f)
        assertTrue(state.visible)
    }

    @Test
    fun slowFlingDoesNotOverrideDistanceThreshold() {
        val state = state()
        state.accumulate(-10f)
        state.onFling(consumedVelocityY = -40f)
        assertTrue(state.visible)
    }

    @Test
    fun nonFiniteFlingIsIgnored() {
        val state = state()
        state.onFling(consumedVelocityY = Float.NaN)
        assertTrue(state.visible)
        state.accumulate(-500f)
        assertFalse(state.visible)
        state.onFling(consumedVelocityY = Float.NEGATIVE_INFINITY)
        assertFalse(state.visible)
    }

    @Test
    fun resetRestoresVisibilityAndClearsAccumulation() {
        val state = state()
        state.accumulate(-17f)
        state.accumulate(-30f)
        state.reset()
        state.accumulate(-17f)
        assertTrue(state.visible)
    }
}
