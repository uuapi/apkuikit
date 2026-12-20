package com.uuapi.apkuikit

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
    fun splitFlingVelocityUsesCombinedMagnitude() {
        val state = state()
        state.onFling(consumedVelocityY = -100f, availableVelocityY = -100f)
        assertFalse(state.visible)
    }

    @Test
    fun flingThePageScrolledWithUsesItsFullMagnitude() {
        // Each half is below the 180 px/s threshold; together they are a real 500 px/s fling the
        // page scrolled with (it consumed 60% before running out of content).
        val state = state()
        state.onFling(consumedVelocityY = -300f, availableVelocityY = -200f)
        assertFalse(state.visible)
    }

    @Test
    fun flingOnAPageThatCannotScrollIsIgnored() {
        // Nothing to scroll: the scrollable cancels at once and hands (almost) everything back.
        val state = state()
        state.onFling(consumedVelocityY = 0f, availableVelocityY = -500f)
        assertTrue(state.visible)
        state.onFling(consumedVelocityY = -50f, availableVelocityY = -4950f)
        assertTrue(state.visible)
    }

    @Test
    fun flingWithAlmostNoContentLeftDoesNotToggleBar() {
        val state = state()
        state.onFling(consumedVelocityY = -300f, availableVelocityY = -2700f)
        assertTrue(state.visible)
        state.accumulate(-40f)
        assertFalse(state.visible)
        state.onFling(consumedVelocityY = 300f, availableVelocityY = 2700f)
        assertFalse(state.visible)
    }

    @Test
    fun unavailableVelocityAloneNeverHidesBar() {
        val state = state()
        state.onFling(consumedVelocityY = 0f, availableVelocityY = -5000f)
        assertTrue(state.visible)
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
