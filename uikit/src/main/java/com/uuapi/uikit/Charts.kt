package com.uuapi.uikit

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.abs

internal data class ChartPoint(val x: Float, val y: Float)

internal enum class ChartTrend {
    Insufficient,
    Rising,
    Falling,
    Steady,
    Fluctuating,
}

/** Overridable accessibility wording so the library is not locked to Chinese screen readers. */
data class ChartAccessibilityLabels(
    val insufficientSamples: String = "样本不足",
    val rising: String = "上升",
    val falling: String = "下降",
    val steady: String = "持平",
    val fluctuating: String = "波动",
    val descriptionFormat: (label: String, value: String, sampleCount: Int, trend: String) -> String =
        { label, value, count, trend -> "$label：$value，$count 个有效采样点，趋势$trend" },
    val rangeFormat: (min: Float, max: Float) -> String =
        { min, max -> "，范围 $min–$max" },
)

/**
 * Classifies the overall direction while ignoring reversals smaller than 2% of the sample range.
 * A net move with meaningful reversals is reported as fluctuation instead of a false straight line.
 */
internal fun sampleTrend(samples: List<Float>): ChartTrend {
    val finite = samples.filter { it.isFinite() }
    if (finite.size < 2) return ChartTrend.Insufficient
    val min = finite.min()
    val max = finite.max()
    val epsilon = maxOf((max - min) * 0.02f, 0.0001f)
    val delta = finite.last() - finite.first()
    if (abs(delta) <= epsilon) return ChartTrend.Steady
    val direction = if (delta > 0f) 1 else -1
    val hasReversal = finite.zipWithNext().any { (first, second) -> (second - first) * direction < -epsilon }
    if (hasReversal) return ChartTrend.Fluctuating
    return if (direction > 0) ChartTrend.Rising else ChartTrend.Falling
}

internal fun chartContentDescription(
    label: String,
    value: String,
    samples: List<Float>,
    labels: ChartAccessibilityLabels = ChartAccessibilityLabels(),
): String {
    val finite = samples.filter { it.isFinite() }
    val trend = when (sampleTrend(finite)) {
        ChartTrend.Insufficient -> labels.insufficientSamples
        ChartTrend.Rising -> labels.rising
        ChartTrend.Falling -> labels.falling
        ChartTrend.Steady -> labels.steady
        ChartTrend.Fluctuating -> labels.fluctuating
    }
    val base = labels.descriptionFormat(label, value, finite.size, trend)
    if (finite.isEmpty()) return base
    return base + labels.rangeFormat(finite.min(), finite.max())
}

private const val WaveHeightFraction = 0.85f
private const val WaveAlpha = 0.35f
private const val WaveStrokeWidth = 2.5f

internal fun normalizePoints(samples: List<Float>): List<ChartPoint> {
    val finite = samples.filter { it.isFinite() }
    if (finite.isEmpty()) return emptyList()
    val min = finite.min()
    val max = finite.max()
    val range = max - min
    return finite.mapIndexed { index, value ->
        val x = if (finite.size <= 1) 0.5f else index.toFloat() / (finite.size - 1)
        val y = if (range < 0.0001f) 0.5f else (value - min) / range
        ChartPoint(x = x, y = y)
    }
}

internal fun interpolatePoints(
    previous: List<ChartPoint>,
    current: List<ChartPoint>,
    progress: Float,
): List<ChartPoint> {
    if (current.isEmpty()) return emptyList()
    if (previous.isEmpty()) return current
    return current.mapIndexed { index, point ->
        val from = previous.getOrNull(index) ?: return@mapIndexed point
        ChartPoint(
            x = from.x + (point.x - from.x) * progress,
            y = from.y + (point.y - from.y) * progress,
        )
    }
}

private fun buildWavePath(path: Path, points: List<ChartPoint>, size: Size) {
    val height = size.height * WaveHeightFraction
    path.reset()
    if (points.isEmpty()) return
    path.moveTo(points[0].x * size.width, height - points[0].y * height)
    for (index in 1 until points.size - 1) {
        val point = points[index]
        val next = points[index + 1]
        path.quadraticTo(
            point.x * size.width,
            height - point.y * height,
            (point.x + next.x) / 2f * size.width,
            height - (point.y + next.y) / 2f * height,
        )
    }
    path.lineTo(points.last().x * size.width, height - points.last().y * height)
}

private fun buildFillPath(path: Path, line: Path, size: Size) {
    path.reset()
    path.addPath(line)
    path.lineTo(size.width, size.height)
    path.lineTo(0f, size.height)
    path.close()
}

/**
 * A lightweight `WaveChart`: a smoothed sparkline over a fading gradient fill. Samples are
 * normalised to their own range so sparse data still reads as a curve; a new snapshot animates
 * from the previous points instead of jumping.
 */
@Composable
fun WaveChart(
    label: String,
    value: String,
    samples: List<Float>,
    color: Color,
    modifier: Modifier = Modifier,
    height: Dp = 72.dp,
    accessibilityLabels: ChartAccessibilityLabels = ChartAccessibilityLabels(),
) {
    val animatable = remember { Animatable(0f) }
    var previous by remember { mutableStateOf<List<ChartPoint>>(emptyList()) }
    // Seed the first frame from the initial samples so the chart never flashes a flat line while
    // the animation effect is being scheduled.
    var current by remember { mutableStateOf(normalizePoints(samples)) }

    LaunchedEffect(samples) {
        val next = normalizePoints(samples)
        previous = current
        current = next
        animatable.snapTo(0f)
        animatable.animateTo(1f, animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow))
    }

    Column(
        modifier.fillMaxWidth().clearAndSetSemantics {
            contentDescription = chartContentDescription(label, value, samples, accessibilityLabels)
        },
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MorphDigits(
                value = value,
                style = MaterialTheme.typography.titleMedium,
                color = color,
                fontWeight = FontWeight.SemiBold,
            )
            UiKitText(
                text = label,
                role = UiTextRole.ChartLabel,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(8.dp))
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .drawWithCache {
                    val line = Path()
                    val fill = Path()
                    val stroke = Stroke(
                        width = WaveStrokeWidth,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                    )
                    val brush = Brush.verticalGradient(
                        colors = listOf(color.copy(alpha = WaveAlpha), color.copy(alpha = 0f)),
                        startY = 0f,
                        endY = size.height,
                    )
                    onDrawBehind {
                        val points = interpolatePoints(previous, current, animatable.value)
                        if (points.size < 2) {
                            drawLine(
                                color = color.copy(alpha = WaveAlpha),
                                start = Offset(0f, size.height / 2f),
                                end = Offset(size.width, size.height / 2f),
                                strokeWidth = WaveStrokeWidth,
                                cap = StrokeCap.Round,
                            )
                            return@onDrawBehind
                        }
                        buildWavePath(line, points, size)
                        buildFillPath(fill, line, size)
                        drawPath(path = fill, brush = brush)
                        drawPath(path = line, color = color, style = stroke)
                    }
                },
        )
    }
}
