package com.uuapi.apkuikit.motion

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale
import kotlin.math.abs

class MotionMathTest {

    @Test
    fun wrapUnitNormalisesAndRejectsNonFiniteValues() {
        assertEquals(0.25f, wrapUnit(1.25f), 0.0001f)
        assertEquals(0.75f, wrapUnit(-0.25f), 0.0001f)
        assertEquals(0f, wrapUnit(Float.NaN), 0f)
        assertEquals(0f, wrapUnit(Float.POSITIVE_INFINITY), 0f)
    }

    @Test
    fun loopGradientLoopsWithoutChangingPaletteSize() {
        val palette = listOf(Color.Red, Color.Green, Color.Blue)
        val first = loopGradient(palette, phase = 0f, steps = 12)
        val shifted = loopGradient(palette, phase = 0.25f, steps = 12)
        val wrapped = loopGradient(palette, phase = 1f, steps = 12)
        assertEquals(13, first.size)
        assertEquals(first, wrapped)
        assertEquals(first.first(), first.last())
        assertNotEquals(first[3], shifted[3])
        assertTrue(loopGradient(emptyList(), 0.5f).isEmpty())
        assertEquals(5, loopGradient(listOf(Color.Black), 0.7f, steps = 4).size)
    }

    @Test
    fun loopGradientClampsStepsOnEveryPath() {
        val palette = listOf(Color.Red, Color.Green, Color.Blue)
        // Oversized, negative and zero step counts must neither overflow nor allocate wildly.
        assertEquals(181, loopGradient(listOf(Color.Black), 0f, steps = Int.MAX_VALUE).size)
        assertEquals(181, loopGradient(palette, 0f, steps = Int.MAX_VALUE).size)
        assertEquals(1, loopGradient(listOf(Color.Black), 0f, steps = -5).size)
        assertEquals(1, loopGradient(palette, 0f, steps = -5).size)
        assertEquals(1, loopGradient(palette, 0.3f, steps = 0).size)
        assertEquals(1, loopGradient(palette, Float.NaN, steps = 0).size)
    }

    @Test
    fun magneticOffsetPullsTowardPointerThenFadesAtTheEdge() {
        val center = Offset(100f, 100f)
        assertEquals(Offset.Zero, magneticOffset(null, center, 100f))
        assertEquals(Offset.Zero, magneticOffset(center, center, 100f))
        assertEquals(Offset.Zero, magneticOffset(Offset(100f, 100f), center, 0f))
        val near = magneticOffset(Offset(130f, 100f), center, 100f, strength = 0.5f)
        val far = magneticOffset(Offset(190f, 100f), center, 100f, strength = 0.5f)
        assertTrue("pull is rightward: $near", near.x > 0f && abs(near.y) < 0.001f)
        assertTrue("near pulls harder than near the edge", near.x > far.x)
        assertTrue("outside radius returns zero", magneticOffset(Offset(300f, 100f), center, 100f) == Offset.Zero)
        assertEquals(Offset.Zero, magneticOffset(Offset(Float.NaN, 0f), center, 100f))
    }

    @Test
    fun tiltAnglesMapPointerQuadrantsAndClampLimit() {
        val center = Offset(100f, 100f)
        val (rx, ry) = tiltAngles(Offset(200f, 50f), center, 12f)
        assertTrue("right side tilts toward Y: $ry", ry > 0f)
        assertTrue("top side tilts X upward: $rx", rx > 0f)
        assertEquals(0f to 0f, tiltAngles(null, center, 12f))
        val (clampedX, clampedY) = tiltAngles(Offset(10_000f, -10_000f), center, 12f)
        assertEquals(12f, clampedX, 0.001f)
        assertEquals(12f, clampedY, 0.001f)
        val (zeroX, zeroY) = tiltAngles(Offset(100f, 100f), center, 12f)
        assertEquals(0f, zeroX, 0f)
        assertEquals(0f, zeroY, 0f)
    }

    @Test
    fun tiltReachScalesTheSensitivityAndRejectsBadValues() {
        val center = Offset(100f, 100f)
        val pointer = Offset(150f, 100f)
        val halfReach = tiltAngles(pointer, center, 10f, reachPx = 100f).second
        assertEquals(5f, halfReach, 0.001f)
        val doubleReach = tiltAngles(pointer, center, 10f, reachPx = 400f).second
        assertEquals(1.25f, doubleReach, 0.001f)
        // Zero, negative and non-finite reach fall back to the default instead of dividing by it.
        assertEquals(tiltAngles(pointer, center, 10f).second, tiltAngles(pointer, center, 10f, 0f).second, 0f)
        assertEquals(tiltAngles(pointer, center, 10f).second, tiltAngles(pointer, center, 10f, Float.NaN).second, 0f)
    }

    @Test
    fun meteorStateIsDeterministicBoundedAndFadesAtCycleEdges() {
        val a = meteorState(3, 0.4f)
        val b = meteorState(3, 0.4f)
        assertEquals(a, b)
        for (index in 0 until 20) {
            for (step in 0..20) {
                val state = meteorState(index, step / 20f)
                assertTrue(state.alpha in 0f..1f)
                assertTrue(state.laneX in -0.16f..1.16f)
                assertTrue(state.lengthFraction > 0.05f)
                assertTrue(state.widthFraction > 0.5f)
            }
        }
        // Non-finite progress falls back to zero instead of leaking NaN into the canvas.
        val zero = meteorState(1, 0f)
        assertTrue(zero.alpha in 0f..1f)
        assertEquals(zero, meteorState(1, Float.NaN))

        // The animation restarts from just under 1 back to 0 every cycle, so the frame right
        // before the wrap and the first frame after it must match for every visible meteor. A
        // fractional lap count would teleport them here.
        for (index in 0 until 48) {
            val before = meteorState(index, 0.9999f)
            val after = meteorState(index, 0f)
            assertTrue("meteor $index pops at the loop seam", abs(before.alpha - after.alpha) < 0.05f)
            if (before.alpha > 0.05f || after.alpha > 0.05f) {
                assertTrue("meteor $index teleports at the loop seam", abs(before.headY - after.headY) < 0.01f)
            }
        }
    }

    @Test
    fun sparkDirectionsAreUnitLengthAndEvenlySpaced() {
        val first = sparkDirection(0, 8)
        assertEquals(0f, first.x, 0.001f)
        assertEquals(-1f, first.y, 0.001f)
        val opposite = sparkDirection(4, 8)
        assertEquals(0f, opposite.x, 0.0001f)
        assertEquals(1f, opposite.y, 0.0001f)
        for (index in 0 until 8) {
            val direction = sparkDirection(index, 8)
            assertEquals(1f, direction.getDistance(), 0.001f)
        }
        // Degenerate count still produces a finite unit vector.
        val single = sparkDirection(0, 0)
        assertEquals(1f, single.getDistance(), 0.001f)
    }

    @Test
    fun formatAnimatedNumberHandlesDecimalsPrefixAndInvalidValues() {
        assertEquals("1234", formatAnimatedNumber(1233.7f, 0, locale = Locale.US))
        assertEquals("42", formatAnimatedNumber(42.4f, 0))
        assertEquals("+3.14 s", formatAnimatedNumber(3.14159f, 2, prefix = "+", suffix = " s"))
        assertEquals("0.00", formatAnimatedNumber(Float.NaN, 2))
        assertEquals("7", formatAnimatedNumber(7f, decimals = -3))
        assertEquals("1.000000", formatAnimatedNumber(1f, decimals = 99))
        assertEquals("1,5", formatAnimatedNumber(1.5f, 1, locale = Locale.GERMANY))
    }
}
