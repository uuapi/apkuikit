package com.uuapi.uikit

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import kotlin.math.abs

/**
 * Floating bar visibility: hides the bar while the page is scrolled forward (finger
 * swiping up, reading further down) and brings it back as soon as the page scrolls back or the
 * bar is reset (tab switch, returning to the app). Only real scroll consumption counts, so a page
 * shorter than the screen never hides the bar by accident. A small threshold filters jitter.
 */
@Stable
class BottomBarVisibility internal constructor(
    private val thresholdPx: Float,
    private val flingThresholdPxPerSecond: Float,
) {
    var visible by mutableStateOf(true)
        private set

    /** Signed scroll accumulated in the direction opposite to the current state. */
    private var accumulated = 0f

    val connection: NestedScrollConnection = object : NestedScrollConnection {
        override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
            accumulate(consumed.y)
            return Offset.Zero
        }

        override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
            // `consumed` is the velocity consumed below this connection and `available` is what
            // remains for ancestors. Their sum is the fling velocity that actually happened;
            // treating either as a distance or inspecting only one side mis-detects flings.
            onFling(consumed.y, available.y)
            return Velocity.Zero
        }
    }

    internal fun accumulate(dy: Float) {
        if (dy == 0f || !dy.isFinite()) return
        if (dy < 0f) {
            accumulated = if (visible) accumulated + dy else 0f
            if (visible && -accumulated >= thresholdPx) applyVisibility(false)
        } else {
            accumulated = if (!visible) accumulated + dy else 0f
            if (!visible && accumulated >= thresholdPx) applyVisibility(true)
        }
    }

    /**
     * Reacts to a completed fling using velocity (px/s), never the drag-distance threshold.
     * A decisive fling wins over any partial drag accumulation in the opposite direction.
     */
    internal fun onFling(consumedVelocityY: Float, availableVelocityY: Float = 0f) {
        val velocityY = consumedVelocityY + availableVelocityY
        if (!velocityY.isFinite() || abs(velocityY) < flingThresholdPxPerSecond) {
            accumulated = 0f
            return
        }
        applyVisibility(velocityY > 0f)
        accumulated = 0f
    }

    private fun applyVisibility(next: Boolean) {
        visible = next
        accumulated = 0f
    }

    /** Forces the bar fully visible immediately; called on tab switches and resume. */
    fun reset() {
        visible = true
        accumulated = 0f
    }
}

@Composable
fun rememberBottomBarVisibility(
    threshold: Dp = 18.dp,
    /** Minimum fling speed expressed as the equivalent dp/s at the current density. */
    flingThreshold: Dp = 180.dp,
): BottomBarVisibility {
    val density = LocalDensity.current
    return remember(density, threshold, flingThreshold) {
        BottomBarVisibility(
            thresholdPx = with(density) { threshold.toPx() },
            flingThresholdPxPerSecond = with(density) { flingThreshold.toPx() },
        )
    }
}
