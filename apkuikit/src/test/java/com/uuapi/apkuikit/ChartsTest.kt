package com.uuapi.apkuikit

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChartsTest {
    @Test
    fun emptySamplesProduceNoPoints() {
        assertTrue(normalizePoints(emptyList()).isEmpty())
    }

    @Test
    fun equalValuesSitOnTheMiddleLine() {
        val points = normalizePoints(listOf(4f, 4f, 4f))
        assertEquals(listOf(0.5f, 0.5f, 0.5f), points.map { it.y })
        assertEquals(listOf(0f, 0.5f, 1f), points.map { it.x })
    }

    @Test
    fun sparseSamplesNormalizeToTheirOwnRange() {
        val points = normalizePoints(listOf(2f, 6f, 4f))
        assertEquals(listOf(0f, 1f, 0.5f), points.map { it.y })
        assertEquals(1f, points.last().x)
    }

    @Test
    fun singleSampleIsCentered() {
        val points = normalizePoints(listOf(12f))
        assertEquals(1, points.size)
        assertEquals(0.5f, points[0].x)
        assertEquals(0.5f, points[0].y)
    }

    @Test
    fun nonFiniteSamplesAreIgnored() {
        val points = normalizePoints(listOf(0f, Float.NaN, 10f, Float.POSITIVE_INFINITY))
        assertEquals(2, points.size)
        assertEquals(listOf(0f, 1f), points.map { it.y })
        assertTrue(points.all { it.x.isFinite() && it.y.isFinite() })
    }

    @Test
    fun allNonFiniteSamplesProduceNoPoints() {
        assertTrue(normalizePoints(listOf(Float.NaN, Float.NEGATIVE_INFINITY)).isEmpty())
    }

    @Test
    fun accessibilityDescriptionIncludesValueCountTrendAndRange() {
        assertEquals("请求：12，3 个有效采样点，趋势上升，范围 1.0–3.0", chartContentDescription("请求", "12", listOf(1f, 2f, 3f)))
        assertEquals("请求：2，2 个有效采样点，趋势下降，范围 1.0–3.0", chartContentDescription("请求", "2", listOf(3f, 1f)))
        assertEquals("请求：2，1 个有效采样点，趋势样本不足，范围 1.0–1.0", chartContentDescription("请求", "2", listOf(1f)))
    }

    @Test
    fun trendIsClassifiedFromShapeNotOnlyEndpoints() {
        assertEquals(ChartTrend.Rising, sampleTrend(listOf(1f, 2f, 3f)))
        assertEquals(ChartTrend.Falling, sampleTrend(listOf(3f, 2f, 1f)))
        assertEquals(ChartTrend.Steady, sampleTrend(listOf(2f, 2f, 2f)))
        assertEquals(ChartTrend.Fluctuating, sampleTrend(listOf(1f, 3f, 2f, 4f)))
        assertEquals(ChartTrend.Insufficient, sampleTrend(listOf(1f)))
    }

    @Test
    fun trendReportsASpikeAndRecoveryAsFluctuatingNotSteady() {
        // Starts and ends on the same value, so the net move is zero.
        assertEquals(ChartTrend.Fluctuating, sampleTrend(listOf(20f, 20f, 95f, 20f, 20f)))
        assertEquals(ChartTrend.Fluctuating, sampleTrend(listOf(1f, 3f, 1f)))
    }

    @Test
    fun trendIgnoresAReversalBelowTwoPercentOfTheRange() {
        // Range 4, so reversals under 0.08 are noise: the 0.02 dip does not make it fluctuate.
        assertEquals(ChartTrend.Rising, sampleTrend(listOf(1f, 3f, 2.98f, 5f)))
        assertEquals(ChartTrend.Falling, sampleTrend(listOf(5f, 3f, 3.02f, 1f)))
        // Just past the tolerance it is a fluctuation again.
        assertEquals(ChartTrend.Fluctuating, sampleTrend(listOf(1f, 3f, 2.9f, 5f)))
    }

    @Test
    fun accessibilityDescriptionSupportsCustomWording() {
        val labels = ChartAccessibilityLabels(
            insufficientSamples = "Not enough",
            rising = "Up",
            falling = "Down",
            steady = "Flat",
            descriptionFormat = { label, value, count, trend -> "$label: $value, $count samples, $trend" },
            rangeFormat = { _, _ -> "" },
        )
        assertEquals("Requests: 12, 3 samples, Up", chartContentDescription("Requests", "12", listOf(1f, 2f, 3f), labels))
        assertEquals("Requests: 2, 1 samples, Not enough", chartContentDescription("Requests", "2", listOf(1f), labels))
    }

    @Test
    fun interpolationBlendsPreviousAndCurrentPoints() {
        val previous = normalizePoints(listOf(0f, 10f))
        val current = normalizePoints(listOf(10f, 0f))
        val mid = interpolatePoints(previous, current, 0.5f)
        assertEquals(0.5f, mid[0].y, 0f)
        assertEquals(0.5f, mid[1].y, 0f)
    }

    @Test
    fun interpolationNeverFoldsBackWhenTheSampleCountChanges() {
        // 2 samples become 12: without re-sampling, x of the second point would travel from 1.0
        // back to 0.09 while every later point already sits at its final x.
        val two = normalizePoints(listOf(0f, 10f))
        val twelve = normalizePoints(List(12) { it.toFloat() })
        for (step in 0..10) {
            val frame = interpolatePoints(two, twelve, step / 10f)
            assertEquals(12, frame.size)
            assertEquals(twelve.map { it.x }, frame.map { it.x })
        }
        // The y values start on the previous curve (here the diagonal y = x).
        val start = interpolatePoints(two, twelve, 0f)
        assertEquals(0f, start[0].y, 0f)
        assertEquals(6f / 11f, start[6].y, 0.0001f)
        assertEquals(1f, start[11].y, 0f)

        // 12 samples fall back to 3.
        val three = normalizePoints(listOf(0f, 5f, 10f))
        val shrunk = interpolatePoints(twelve, three, 1f)
        assertEquals(three, shrunk)

        // Empty snapshots hand over directly.
        assertEquals(twelve, interpolatePoints(emptyList(), twelve, 0.3f))
        assertTrue(interpolatePoints(twelve, emptyList(), 0.3f).isEmpty())
    }
}
