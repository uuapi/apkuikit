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
    fun interpolationBlendsPreviousAndCurrentPoints() {
        val previous = normalizePoints(listOf(0f, 10f))
        val current = normalizePoints(listOf(10f, 0f))
        val mid = interpolatePoints(previous, current, 0.5f)
        assertEquals(0.5f, mid[0].y)
        assertEquals(0.5f, mid[1].y)
    }
}
