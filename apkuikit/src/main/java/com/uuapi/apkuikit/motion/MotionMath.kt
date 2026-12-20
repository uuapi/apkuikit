package com.uuapi.apkuikit.motion

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Pure math behind the motion components. Keeping the curves, deterministic meteor seeds and
 * clamping here makes every effect testable on the JVM without a Compose renderer.
 */

/** True only when both coordinates are finite; Compose's Offset has no built-in isFinite. */
internal fun Offset.isFinitePosition(): Boolean = x.isFinite() && y.isFinite()

/** Wraps a value into [0, 1); NaN becomes 0 so bad input never poisons an animation. */
internal fun wrapUnit(value: Float): Float {
    if (!value.isFinite()) return 0f
    val wrapped = value % 1f
    return if (wrapped < 0f) wrapped + 1f else wrapped
}

/** Smooth 0..1 cubic falloff used by spotlight / spark reveals. */
internal fun easeOutCubic(t: Float): Float {
    val x = t.safeFraction()
    val inv = 1f - x
    return 1f - inv * inv * inv
}

private fun Float.safeFraction(): Float = if (isFinite()) coerceIn(0f, 1f) else 0f

/** Deterministic hash in [0, 1) derived from an index; avoids allocations inside draw frames. */
internal fun hashFraction(index: Int, salt: Float = 0f): Float {
    val raw = sin((index + 1) * 12.9898f + salt * 78.233f) * 43758.5453f
    return raw - floor(raw)
}

/**
 * Cyclic palette interpolation: shifts a colour loop by [phase] and returns at most
 * [steps] + 1 samples, so sweep gradients can rotate without allocating shaders or mutating the
 * caller's colours. [steps] is clamped to 0..180 on every path.
 */
internal fun loopGradient(
    colors: List<Color>,
    phase: Float,
    steps: Int = 24,
): List<Color> {
    if (colors.isEmpty()) return emptyList()
    val count = steps.coerceIn(0, 180)
    if (colors.size == 1) return List(count + 1) { colors[0] }
    val wrapped = wrapUnit(phase)
    return List(count + 1) { index ->
        val position = wrapUnit(if (count == 0) wrapped else index.toFloat() / count + wrapped)
        val scaled = position * colors.size
        val from = scaled.toInt() % colors.size
        val to = (from + 1) % colors.size
        lerp(colors[from], colors[to], scaled - floor(scaled))
    }
}

/**
 * Pointer-follow spotlight used by [SpotlightCard]. Returns [Offset.Zero] outside the active
 * radius, for non-finite input, or with a non-positive radius.
 */
internal fun magneticOffset(
    pointer: Offset?,
    center: Offset,
    radius: Float,
    strength: Float = 0.35f,
): Offset {
    if (pointer == null || !pointer.isFinitePosition() || !center.isFinitePosition()) return Offset.Zero
    if (!radius.isFinite() || radius <= 0f) return Offset.Zero
    val dx = pointer.x - center.x
    val dy = pointer.y - center.y
    val distance = sqrt(dx * dx + dy * dy)
    if (!distance.isFinite() || distance > radius) return Offset.Zero
    val pull = strength.safeFraction()
    if (pull == 0f) return Offset.Zero
    // Peak pull sits inside the radius and falls to zero at the edge, so the box settles back
    // smoothly when a finger nears the boundary and still starts at zero in the exact centre.
    val falloff = 1f - distance / radius
    val eased = pull * falloff
    return Offset(dx * eased, dy * eased)
}

/**
 * Converts a pointer position into 3D card tilt angles in degrees. Moving right rotates around
 * Y; moving down tilts around X with the negative sign so the touched edge dips toward the finger.
 * [reachPx] is the pointer distance (in pixels) that produces the full tilt; callers pass a
 * density-converted dp value so the sensitivity does not change between screens.
 */
internal fun tiltAngles(
    pointer: Offset?,
    center: Offset,
    maxTiltDegrees: Float,
    reachPx: Float = 220f,
): Pair<Float, Float> {
    if (pointer == null || !pointer.isFinitePosition() || !center.isFinitePosition()) return 0f to 0f
    val limit = if (maxTiltDegrees.isFinite()) maxTiltDegrees.coerceIn(0f, 45f) else 12f
    if (limit == 0f) return 0f to 0f
    val reach = if (reachPx.isFinite() && reachPx > 0f) reachPx else 220f
    val nx = ((pointer.x - center.x) / reach).coerceIn(-1f, 1f)
    val ny = ((pointer.y - center.y) / reach).coerceIn(-1f, 1f)
    return (-ny * limit) to (nx * limit)
}

/** One deterministic meteor in flight, in normalised screen coordinates. */
internal data class MeteorState(
    val laneX: Float,
    val headY: Float,
    val alpha: Float,
    val lengthFraction: Float,
    val widthFraction: Float,
)

/**
 * Deterministic meteor trajectory for any [index] at a shared [progress] in [0, 1). Each meteor
 * has its own lane, delay and lap count, and completes exactly one or two laps per cycle so the
 * phase at progress 1 equals the phase at progress 0: the loop seam is invisible. The head
 * crosses from above the top edge to below the bottom edge during the first 62% of its lap and
 * fades in/out instead of popping.
 */
internal fun meteorState(index: Int, progress: Float): MeteorState {
    val safeProgress = wrapUnit(progress)
    val lane = -0.15f + hashFraction(index, 1f) * 1.30f
    val delay = hashFraction(index, 2f)
    // Integer speeds only: a fractional one would jump by (speed mod 1) at every restart.
    val speed = if (hashFraction(index, 3f) < 0.5f) 1f else 2f
    val phase = wrapUnit(safeProgress * speed + delay)
    val travel = phase / 0.62f
    val head = travel * 1.30f - 0.15f
    val alpha = when {
        travel <= 0.08f -> travel / 0.08f
        travel >= 0.80f -> ((1f - travel) / 0.20f).coerceAtLeast(0f)
        else -> 1f
    }.coerceIn(0f, 1f)
    return MeteorState(
        laneX = lane,
        headY = head,
        alpha = alpha,
        lengthFraction = 0.09f + hashFraction(index, 4f) * 0.10f,
        widthFraction = 0.8f + hashFraction(index, 5f) * 0.9f,
    )
}

/** Unit direction for spark ray [index] out of [count]; first ray points up. */
internal fun sparkDirection(index: Int, count: Int): Offset {
    val safeCount = count.coerceAtLeast(1)
    val angle = (index.toDouble() / safeCount) * 2.0 * PI - PI / 2.0
    return Offset(cos(angle).toFloat(), sin(angle).toFloat())
}

/** Formats an animated counter deterministically (non-finite values become zero). */
internal fun formatAnimatedNumber(
    value: Float,
    decimals: Int,
    prefix: String = "",
    suffix: String = "",
    locale: Locale = Locale.US,
): String {
    val safe = if (value.isFinite()) value else 0f
    val digits = decimals.coerceIn(0, 6)
    return prefix + String.format(locale, "%.${digits}f", safe) + suffix
}
