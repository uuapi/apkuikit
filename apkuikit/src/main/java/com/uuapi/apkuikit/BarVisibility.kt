package com.uuapi.apkuikit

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
 * bar is reset (tab switch, returning to the app). Only real scrolling counts: drags accumulate
 * the pixels the page actually consumed, and a fling only counts when the page scrolled with the
 * bulk of its velocity, so a page shorter than the screen never hides the bar by accident. A
 * small threshold filters jitter.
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
            // `consumed` is the velocity the scrollable's own fling animation used up and
            // `available` is what it handed back because it had nothing left to scroll. Both are
            // velocities (px/s), never distances.
            onFling(consumed.y, available.y)
            return Velocity.Zero
        }
    };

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
     *
     * The fling only counts when the page really scrolled with it. A scrollable that cannot move
     * (a page shorter than the screen, or one already at its edge) cancels its fling on the first
     * frame and returns nearly all of the velocity, so [consumedVelocityY] is then a small
     * fraction of the total; such flings are ignored instead of toggling the bar.
     */
    internal fun onFling(consumedVelocityY: Float, availableVelocityY: Float = 0f) {
        val total = consumedVelocityY + availableVelocityY
        val scrolledShare = if (total.isFinite() && total != 0f && consumedVelocityY.isFinite()) {
            abs(consumedVelocityY) / abs(total)
        } else {
            0f
        }
        if (!total.isFinite() || abs(total) < flingThresholdPxPerSecond || scrolledShare < 0.5f) {
            accumulated = 0f
            return
        }
        applyVisibility(total > 0f)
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
