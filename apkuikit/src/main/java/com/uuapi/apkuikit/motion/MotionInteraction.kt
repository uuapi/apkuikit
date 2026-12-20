package com.uuapi.apkuikit.motion

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput

/**
 * Observes pointer down / move / up without consuming events, so parent scroll containers and
 * clickable children keep working. Used by spotlight, magnetic and tilt effects.
 */
@Composable
internal fun Modifier.rememberPointerTracker(
    onDown: (Offset) -> Unit = {},
    onMove: (Offset) -> Unit = {},
    onUp: () -> Unit = {},
): Modifier {
    val down by rememberUpdatedState(onDown)
    val move by rememberUpdatedState(onMove)
    val up by rememberUpdatedState(onUp)
    return this.pointerInput(Unit) {
        awaitEachGesture {
            val first = awaitFirstDown(requireUnconsumed = false)
            down(first.position)
            while (true) {
                val event = awaitPointerEvent()
                val change = event.changes.firstOrNull { it.id == first.id } ?: break
                if (!change.pressed) break
                move(change.position)
            }
            // Released, cancelled or taken over by a parent: always spring back.
            up()
        }
    }
}
