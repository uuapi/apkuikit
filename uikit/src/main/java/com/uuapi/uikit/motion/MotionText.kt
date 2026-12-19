package com.uuapi.uikit.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.uuapi.uikit.motionEnabled
import kotlin.math.ceil
import kotlin.math.roundToInt

/**
 * Sweeping highlight across text, inspired by Motion Primitives' "Text Shimmer". A translucent
 * highlight band travels over [baseColor]; the brush is measured from the actual text width so
 * the band always crosses the full label regardless of font size or locale.
 */
@Composable
fun ShimmerText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    baseColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    highlightColor: Color = MaterialTheme.colorScheme.primary,
    durationMillis: Int = 1_800,
    animate: Boolean = true,
) {
    var textWidth by remember { mutableIntStateOf(0) }
    val runMotion = animate && motionEnabled()
    val progress: Float = if (runMotion) {
        val transition = rememberInfiniteTransition(label = "shimmerText")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = durationMillis.coerceIn(400, 8_000),
                    easing = LinearEasing,
                ),
                repeatMode = RepeatMode.Restart,
            ),
            label = "shimmerTextPhase",
        ).value
    } else {
        0.38f
    }

    val width = textWidth.coerceAtLeast(1).toFloat()
    val band = width * 0.42f
    val centerX = -band + (width + band * 2f) * progress
    Text(
        text = text,
        modifier = modifier,
        style = if (runMotion) {
            style.copy(
                brush = Brush.linearGradient(
                    colors = listOf(baseColor, highlightColor, baseColor),
                    start = Offset(centerX - band, 0f),
                    end = Offset(centerX + band, 0f),
                ),
            )
        } else {
            style.copy(color = baseColor)
        },
        onTextLayout = { result -> textWidth = result.size.width },
    )
}

/**
 * Gradient-filled text with an optional colour loop, inspired by React Bits' "Gradient Text".
 * Colours default to the active Material palette; the loop shifts colour stops instead of
 * rotating the whole text box, so glyphs stay upright and readable.
 */
@Composable
fun GradientText(
    text: String,
    modifier: Modifier = Modifier,
    colors: List<Color> = emptyList(),
    style: TextStyle = LocalTextStyle.current,
    animated: Boolean = true,
    durationMillis: Int = 6_000,
) {
    val scheme = MaterialTheme.colorScheme
    val palette = if (colors.isEmpty()) {
        listOf(scheme.primary, scheme.tertiary, scheme.secondary, scheme.primary)
    } else {
        colors
    }
    val runMotion = animated && motionEnabled()
    val phase: Float = if (runMotion) {
        val transition = rememberInfiniteTransition(label = "gradientText")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = durationMillis.coerceIn(800, 20_000),
                    easing = LinearEasing,
                ),
                repeatMode = RepeatMode.Restart,
            ),
            label = "gradientTextPhase",
        ).value
    } else {
        0f
    }
    val stops = if (runMotion) loopGradient(palette, phase, steps = 18) else palette
    Text(
        text = text,
        modifier = modifier,
        style = style.copy(brush = Brush.linearGradient(colors = stops)),
    )
}

/**
 * Count-up / rolling numeric value, inspired by React Bits' "Count Up" and Motion Primitives'
 * animated numbers. The visible text animates toward [value] while accessibility reads the final
 * formatted number only, so TalkBack never announces intermediate frames.
 */
@Composable
fun AnimatedNumber(
    value: Float,
    modifier: Modifier = Modifier,
    decimals: Int = 0,
    prefix: String = "",
    suffix: String = "",
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    durationMillis: Int = 900,
) {
    val safeValue = if (value.isFinite()) value else 0f
    val runMotion = motionEnabled()
    val animated = remember { Animatable(0f) }
    LaunchedEffect(safeValue, decimals, prefix, suffix, runMotion) {
        if (!runMotion) {
            animated.snapTo(safeValue)
            return@LaunchedEffect
        }
        animated.animateTo(
            targetValue = safeValue,
            animationSpec = tween(
                durationMillis = durationMillis.coerceIn(0, 10_000),
                easing = FastOutSlowInEasing,
            ),
        )
    }
    val finalText = formatAnimatedNumber(safeValue, decimals, prefix, suffix)
    val visibleText = if (runMotion) formatAnimatedNumber(animated.value, decimals, prefix, suffix) else finalText
    Text(
        text = visibleText,
        modifier = modifier.clearAndSetSemantics { contentDescription = finalText },
        style = style,
        color = color,
    )
}

/**
 * Continuously scrolling single-line text, inspired by React Bits / Magic UI marquee. Copies are
 * tiled with [gap] and translated in a graphics layer so the loop is seamless and off the
 * composition path; drag/scroll gestures are untouched because the marquee is display-only.
 */
@Composable
fun MarqueeText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = MaterialTheme.colorScheme.onSurface,
    speedDpPerSecond: Dp = 42.dp,
    gap: Dp = 48.dp,
    reverse: Boolean = false,
    animate: Boolean = true,
) {
    var textWidth by remember { mutableIntStateOf(0) }
    var containerWidth by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current
    val gapPx = with(density) { gap.toPx().coerceIn(0f, 400f) }
    val speedPx = with(density) { speedDpPerSecond.toPx().coerceIn(1f, 2_000f) }
    val progress = remember { Animatable(0f) }
    val runMotion = animate && motionEnabled()

    LaunchedEffect(text, textWidth, gapPx, speedPx, runMotion) {
        if (!runMotion || textWidth <= 0) return@LaunchedEffect
        val cyclePx = (textWidth + gapPx).coerceAtLeast(1f)
        val durationMillis = ((cyclePx / speedPx) * 1_000f).roundToInt().coerceAtLeast(800)
        while (true) {
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = durationMillis, easing = LinearEasing),
            )
        }
    }

    val cyclePx = textWidth + gapPx
    val copies = if (textWidth > 0 && containerWidth > 0) {
        ceil((containerWidth + gapPx) / cyclePx.coerceAtLeast(1f)).toInt().coerceAtLeast(1) + 2
    } else {
        2
    }
    val gapWidth = with(density) { gapPx.toDp() }

    Box(
        modifier
            .clipToBounds()
            .onSizeChanged { containerWidth = it.width }
            .clearAndSetSemantics { contentDescription = text },
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(
            modifier = Modifier
                .wrapContentWidth(align = Alignment.Start, unbounded = true)
                .graphicsLayer {
                    val p = if (runMotion) progress.value else 0f
                    translationX = when {
                        !runMotion -> 0f
                        reverse -> (p - 1f) * cyclePx
                        else -> -p * cyclePx
                    }
                },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            repeat(copies) { index ->
                Text(
                    text = text,
                    style = style,
                    color = color,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Visible,
                    onTextLayout = { result ->
                        if (result.lineCount > 0 && result.size.width != textWidth) {
                            textWidth = result.size.width
                        }
                    },
                )
                if (index < copies - 1) {
                    Spacer(Modifier.width(gapWidth))
                }
            }
        }
    }
}
