package com.uuapi.apkuikit.motion

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.uuapi.apkuikit.motionEnabled
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

/**
 * Animated soft aurora field inspired by the "Aurora" background components in React Bits /
 * Aceternity UI. The palette defaults to the active Material theme (primary / tertiary /
 * secondary / primaryContainer) and the blobs drift on separate sine phases, so it adapts to
 * every skin and light/dark mode instead of shipping fixed neon colours.
 *
 * The canvas is purely decorative and hidden from accessibility services; [content] stays
 * interactive above it.
 */
@Composable
fun AuroraBackground(
    modifier: Modifier = Modifier,
    colors: List<Color> = emptyList(),
    animate: Boolean = true,
    content: @Composable BoxScope.() -> Unit = {},
) {
    val scheme = MaterialTheme.colorScheme
    val palette = if (colors.isEmpty()) {
        listOf(scheme.primary, scheme.tertiary, scheme.secondary, scheme.primaryContainer)
    } else {
        colors
    }
    val baseColor = scheme.surface
    val phase: State<Float> = if (animate && motionEnabled()) {
        rememberInfiniteTransition(label = "auroraBackground")
            .animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 18_000, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart,
                ),
                label = "auroraPhase",
            )
    } else {
        remember { mutableFloatStateOf(0.35f) }
    }

    Box(modifier) {
        Canvas(Modifier.matchParentSize().clearAndSetSemantics {}) {
            drawRect(color = baseColor)
            val progress = phase.value
            val blobCount = 4
            for (index in 0 until blobCount) {
                val color = palette[index % palette.size]
                // Every component is an integer multiple of theta, which runs exactly 0..2π per
                // cycle, so the field is continuous where the Restart loop wraps.
                val theta = progress * 2f * PI.toFloat() + index * 1.7f
                val center = Offset(
                    x = size.width * (0.5f + 0.34f * cos(theta)),
                    y = size.height * (0.5f + 0.28f * sin(theta + index)),
                )
                val radius = max(
                    1f,
                    size.maxDimension * (0.52f + 0.12f * sin(theta + index * 0.6f)),
                )
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            color.copy(alpha = 0.50f),
                            color.copy(alpha = 0.22f),
                            Color.Transparent,
                        ),
                        center = center,
                        radius = radius,
                    ),
                )
            }
        }
        content()
    }
}

/**
 * Diagonal meteor shower inspired by Aceternity UI "Meteors". Positions are deterministic per
 * index (no random draws), so recomposition never restarts the shower; gradient brushes are
 * rebuilt in the draw phase, not during composition.
 */
@Composable
fun MeteorShower(
    modifier: Modifier = Modifier,
    meteorCount: Int = 12,
    color: Color = MaterialTheme.colorScheme.primary,
    animate: Boolean = true,
    content: @Composable BoxScope.() -> Unit = {},
) {
    val count = meteorCount.coerceIn(0, 48)
    val phase: State<Float> = if (animate && motionEnabled()) {
        rememberInfiniteTransition(label = "meteorShower")
            .animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 7_500, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart,
                ),
                label = "meteorPhase",
            )
    } else {
        remember { mutableFloatStateOf(0.42f) }
    }

    Box(modifier) {
        Canvas(Modifier.matchParentSize().clearAndSetSemantics {}) {
            if (count == 0) return@Canvas
            val progress = phase.value
            for (index in 0 until count) {
                val meteor = meteorState(index, progress)
                if (meteor.alpha <= 0.01f) continue
                val headX = size.width * (meteor.laneX + meteor.headY * 0.34f)
                val headY = size.height * meteor.headY
                val length = size.maxDimension * meteor.lengthFraction
                val tail = Offset(headX - length * 0.78f, headY - length * 0.62f)
                val head = Offset(headX, headY)
                val alpha = (color.alpha * meteor.alpha).coerceIn(0f, 1f)
                drawLine(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            color.copy(alpha = 0.30f * alpha),
                            color.copy(alpha = 0.95f * alpha),
                        ),
                        start = tail,
                        end = head,
                    ),
                    start = tail,
                    end = head,
                    strokeWidth = meteor.widthFraction * 1.25.dp.toPx(),
                    cap = StrokeCap.Round,
                )
                drawCircle(
                    color = color.copy(alpha = alpha),
                    radius = 1.35.dp.toPx() * meteor.widthFraction,
                    center = head,
                )
            }
        }
        content()
    }
}

/**
 * Dot-grid backdrop with a slow glow sweeping across it (the "dot background" family from
 * Aceternity UI / Cult UI). Dots near the moving light brighten and grow slightly.
 */
@Composable
fun DotGridBackground(
    modifier: Modifier = Modifier,
    dotColor: Color = MaterialTheme.colorScheme.outlineVariant,
    glowColor: Color = MaterialTheme.colorScheme.primary,
    spacing: Dp = 22.dp,
    dotRadius: Dp = 1.5.dp,
    animate: Boolean = true,
    content: @Composable BoxScope.() -> Unit = {},
) {
    val baseColor = MaterialTheme.colorScheme.surface
    val phase: State<Float> = if (animate && motionEnabled()) {
        rememberInfiniteTransition(label = "dotGridBackground")
            .animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 9_000, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart,
                ),
                label = "dotGridPhase",
            )
    } else {
        remember { mutableFloatStateOf(0.25f) }
    }
    val step = spacing.coerceIn(12.dp, 48.dp)
    val radius = dotRadius.coerceIn(0.75.dp, 4.dp)

    Box(modifier) {
        Canvas(Modifier.matchParentSize().clearAndSetSemantics {}) {
            drawRect(color = baseColor)
            val gap = step.toPx().coerceAtLeast(1f)
            val baseRadius = radius.toPx().coerceAtLeast(0.5f)
            val progress = phase.value
            val theta = progress * 2f * PI.toFloat()
            // Integer multiple of theta keeps the glow continuous where the Restart loop wraps.
            val glowCenter = Offset(
                x = size.width * (0.5f + 0.38f * cos(theta)),
                y = size.height * (0.5f + 0.28f * sin(theta * 2f)),
            )
            val glowReach = max(size.width, size.height) * 0.42f
            var y = gap / 2f
            while (y < size.height) {
                var x = gap / 2f
                while (x < size.width) {
                    val dx = x - glowCenter.x
                    val dy = y - glowCenter.y
                    val distance = (dx * dx + dy * dy).let { kotlin.math.sqrt(it) }
                    val closeness = (1f - distance / glowReach).coerceIn(0f, 1f)
                    val highlight = easeOutCubic(closeness)
                    val alpha = (0.34f + 0.52f * highlight).coerceIn(0f, 1f)
                    val dot = if (highlight > 0.02f) {
                        androidx.compose.ui.graphics.lerp(dotColor, glowColor, highlight * 0.85f)
                    } else {
                        dotColor
                    }
                    drawCircle(
                        color = dot.copy(alpha = dot.alpha * alpha),
                        radius = baseRadius * (1f + 0.55f * highlight),
                        center = Offset(x, y),
                    )
                    x += gap
                }
                y += gap
            }
        }
        content()
    }
}
