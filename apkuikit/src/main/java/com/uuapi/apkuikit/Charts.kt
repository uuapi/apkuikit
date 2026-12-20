package com.uuapi.apkuikit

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
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.uuapi.apkuikit.R
import kotlin.math.abs

internal data class ChartPoint(val x: Float, val y: Float)

internal enum class ChartTrend {
    Insufficient,
    Rising,
    Falling,
    Steady,
    Fluctuating,
}

/**
 * Overridable accessibility wording. The constructor defaults are Chinese; composables default to
 * [chartAccessibilityLabels], which resolves the same wording from string resources.
 */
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

/** [ChartAccessibilityLabels] resolved from the library's string resources for the current locale. */
@Composable
fun chartAccessibilityLabels(): ChartAccessibilityLabels {
    val resources = LocalResources.current
    val descriptionTemplate = stringResource(R.string.apkuikit_chart_description)
    val rangeTemplate = stringResource(R.string.apkuikit_chart_range)
    return ChartAccessibilityLabels(
        insufficientSamples = stringResource(R.string.apkuikit_chart_trend_insufficient),
        rising = stringResource(R.string.apkuikit_chart_trend_rising),
        falling = stringResource(R.string.apkuikit_chart_trend_falling),
        steady = stringResource(R.string.apkuikit_chart_trend_steady),
        fluctuating = stringResource(R.string.apkuikit_chart_trend_fluctuating),
        descriptionFormat = { label, value, count, trend ->
            val samples = resources.getQuantityString(R.plurals.apkuikit_chart_samples, count, count)
            String.format(descriptionTemplate, label, value, samples, trend)
        },
        rangeFormat = { min, max -> String.format(rangeTemplate, min, max) },
    )
}

/**
 * Classifies the overall direction while ignoring reversals smaller than 2% of the sample range.
 * A net move with meaningful reversals is reported as fluctuation instead of a false straight line,
 * and so is a flat series that swings in both directions (a spike and its recovery).
 */
internal fun sampleTrend(samples: List<Float>): ChartTrend {
    val finite = samples.filter { it.isFinite() }
    if (finite.size < 2) return ChartTrend.Insufficient
    val min = finite.min()
    val max = finite.max()
    val epsilon = maxOf((max - min) * 0.02f, 0.0001f)
    val delta = finite.last() - finite.first()
    val netMove = abs(delta) > epsilon
    // Without a net move there is no single direction, so a meaningful swing either way counts.
    val direction = if (delta > 0f) 1 else -1
    val hasReversal = finite.zipWithNext().any { (first, second) ->
        val step = second - first
        if (netMove) step * direction < -epsilon else abs(step) > epsilon
    }
    if (hasReversal) return ChartTrend.Fluctuating
    if (!netMove) return ChartTrend.Steady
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

/**
 * Re-samples [previous] at the x positions of [target]. Normalised snapshots share the 0..1 x
 * axis, so two of them with different sample counts line up point for point.
 */
internal fun resamplePoints(previous: List<ChartPoint>, target: List<ChartPoint>): List<ChartPoint> {
    if (previous.isEmpty() || target.isEmpty()) return previous
    if (previous.size == 1) return target.map { previous[0].copy(x = it.x) }
    return target.map { point ->
        val next = previous.indexOfFirst { it.x >= point.x }
        val y = when {
            next <= 0 -> previous.first().y
            previous[next].x == point.x -> previous[next].y
            else -> {
                val from = previous[next - 1]
                val to = previous[next]
                val fraction = (point.x - from.x) / (to.x - from.x)
                from.y + (to.y - from.y) * fraction
            }
        }
        ChartPoint(x = point.x, y = y)
    }
}

/**
 * Blends [previous] into [current] at [progress]. Snapshots of different lengths are re-sampled
 * first, so every point keeps a fixed x and the curve never folds back while it moves.
 */
internal fun interpolatePoints(
    previous: List<ChartPoint>,
    current: List<ChartPoint>,
    progress: Float,
): List<ChartPoint> {
    if (current.isEmpty()) return emptyList()
    if (previous.isEmpty()) return current
    val from = if (previous.size == current.size) previous else resamplePoints(previous, current)
    return current.mapIndexed { index, point ->
        val start = from.getOrNull(index) ?: return@mapIndexed point
        ChartPoint(
            x = start.x + (point.x - start.x) * progress,
            y = start.y + (point.y - start.y) * progress,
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
 * from the points currently on screen instead of jumping, even when updates arrive faster than
 * the spring settles, and nothing animates while the global motion switch is off.
 */
@Composable
fun WaveChart(
    label: String,
    value: String,
    samples: List<Float>,
    color: Color,
    modifier: Modifier = Modifier,
    height: Dp = 72.dp,
    accessibilityLabels: ChartAccessibilityLabels = chartAccessibilityLabels(),
) {
    val animatable = remember { Animatable(0f) }
    var previous by remember { mutableStateOf<List<ChartPoint>>(emptyList()) }
    // Seed the first frame from the initial samples so the chart never flashes a flat line while
    // the animation effect is being scheduled.
    var current by remember { mutableStateOf(normalizePoints(samples)) }
    val motion = motionEnabled()

    LaunchedEffect(samples) {
        val next = normalizePoints(samples)
        // Start from what is on screen right now, not from the previous target: an interrupted
        // transition would otherwise jump to its end before animating on to the new samples.
        previous = interpolatePoints(previous, current, animatable.value)
        current = next
        animatable.snapTo(0f)
        if (motion) {
            animatable.animateTo(1f, animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow))
        } else {
            animatable.snapTo(1f)
        }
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
            ApkUiKitText(
                text = label,
                role = ApkUiTextRole.ChartLabel,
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
