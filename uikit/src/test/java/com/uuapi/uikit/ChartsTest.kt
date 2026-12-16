package com.uuapi.uikit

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
        assertEquals(0.5f, mid[0].y)
        assertEquals(0.5f, mid[1].y)
    }
}
