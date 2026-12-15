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

/**
 * Floating bar visibility: hides the bar while the page is scrolled forward (finger
 * swiping up, reading further down) and brings it back as soon as the page scrolls back or the
 * bar is reset (tab switch, returning to the app). Only real scroll consumption counts, so a page
 * shorter than the screen never hides the bar by accident. A small threshold filters jitter.
 */
@Stable
class BottomBarVisibility internal constructor(private val thresholdPx: Float) {
    var visible by mutableStateOf(true)
        private set

    /** Signed scroll accumulated in the direction opposite to the current state. */
    private var accumulated = 0f

    val connection: NestedScrollConnection = object : NestedScrollConnection {
        override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
            val dy = consumed.y
            if (dy == 0f) return Offset.Zero
            if (dy < 0f) {
                // Content moved up (reading further): hide after the threshold.
                accumulated = if (visible) accumulated + dy else 0f
                if (visible && -accumulated >= thresholdPx) {
                    visible = false
                    accumulated = 0f
                }
            } else {
                // Content moved down (back towards the top): reveal again.
                accumulated = if (!visible) accumulated + dy else 0f
                if (!visible && accumulated >= thresholdPx) {
                    visible = true
                    accumulated = 0f
                }
            }
            return Offset.Zero
        }

        override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
            // A fling should not carry partial accumulation into the next gesture.
            accumulated = 0f
            return Velocity.Zero
        }
    }

    /** Forces the bar fully visible immediately; called on tab switches and resume. */
    fun reset() {
        visible = true
        accumulated = 0f
    }
}

@Composable
fun rememberBottomBarVisibility(threshold: Dp = 18.dp): BottomBarVisibility {
    val density = LocalDensity.current
    return remember(density) { BottomBarVisibility(with(density) { threshold.toPx() }) }
}
