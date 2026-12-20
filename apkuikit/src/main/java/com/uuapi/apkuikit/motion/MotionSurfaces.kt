package com.uuapi.apkuikit.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.uuapi.apkuikit.motionEnabled
import com.uuapi.apkuikit.safeUnit
import com.uuapi.apkuikit.theme.LocalApkUiStyle
import com.uuapi.apkuikit.theme.stylePress
import com.uuapi.apkuikit.theme.styleShapeLg
import kotlin.math.max

/**
 * Surface card with a pointer-following radial spotlight and gradient border, in the spirit of
 * Aceternity UI's "Card Spotlight". The spotlight follows touch/drag inside the card and fades
 * out on release; the card still scrolls normally because pointer tracking never consumes events.
 */
@Composable
fun SpotlightCard(
    modifier: Modifier = Modifier,
    shape: Shape = styleShapeLg(LocalApkUiStyle.current),
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    spotlightColor: Color = MaterialTheme.colorScheme.primary,
    spotlightRadius: Dp = 280.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    var active by remember { mutableStateOf(false) }
    var pointer by remember { mutableStateOf(Offset.Unspecified) }
    val glow = remember { Animatable(0f) }
    val runMotion = motionEnabled()
    val borderColor = MaterialTheme.colorScheme.outlineVariant
    val interaction = remember { MutableInteractionSource() }

    LaunchedEffect(active) {
        val target = if (active) 1f else 0f
        if (runMotion) glow.animateTo(target, tween(durationMillis = 220)) else glow.snapTo(target)
    }

    val pointerTracker = Modifier.rememberPointerTracker(
        onDown = {
            pointer = it
            active = true
        },
        onMove = { pointer = it },
        onUp = { active = false },
    )
    val clickModifier = if (onClick != null) {
        Modifier
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .stylePress(interaction, shape)
    } else {
        Modifier
    }

    Box(
        modifier
            .clip(shape)
            .background(containerColor)
            .drawBehind {
                val current = glow.value
                val center = pointer.takeIf { it.isFinitePosition() && it != Offset.Unspecified }
                if (current > 0.001f && center != null) {
                    val radius = max(1f, spotlightRadius.toPx())
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                spotlightColor.copy(alpha = 0.34f * current),
                                spotlightColor.copy(alpha = 0.10f * current),
                                Color.Transparent,
                            ),
                            center = center,
                            radius = radius,
                        ),
                    )
                }
                val outline = shape.createOutline(size, layoutDirection, this)
                val edge = Brush.linearGradient(
                    colors = listOf(
                        spotlightColor.copy(alpha = 0.55f * (0.25f + 0.75f * current)),
                        borderColor.copy(alpha = 0.55f),
                        Color.Transparent,
                    ),
                    start = Offset.Zero,
                    end = Offset(size.width, size.height),
                )
                drawOutline(outline, edge, style = Stroke(width = 1.dp.toPx()))
            }
            .then(pointerTracker)
            .then(clickModifier),
    ) {
        content()
    }
}

/**
 * Rotating gradient border around any content, inspired by Aceternity UI's "Moving Border".
 * The sweep palette shifts every frame by [durationMillis]; the content is clipped to [shape].
 */
@Composable
fun MovingBorderBox(
    modifier: Modifier = Modifier,
    shape: Shape = styleShapeLg(LocalApkUiStyle.current),
    borderWidth: Dp = 2.dp,
    colors: List<Color> = emptyList(),
    durationMillis: Int = 4_000,
    content: @Composable BoxScope.() -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val palette = if (colors.isEmpty()) {
        listOf(scheme.primary, scheme.tertiary, scheme.secondary, scheme.primary)
    } else {
        colors
    }
    val runMotion = motionEnabled()
    val phase: State<Float> = if (runMotion) {
        val transition = androidx.compose.animation.core.rememberInfiniteTransition(label = "movingBorder")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = androidx.compose.animation.core.infiniteRepeatable(
                animation = tween(
                    durationMillis = durationMillis.coerceIn(800, 20_000),
                    easing = LinearEasing,
                ),
                repeatMode = androidx.compose.animation.core.RepeatMode.Restart,
            ),
            label = "movingBorderPhase",
        )
    } else {
        remember { mutableFloatStateOf(0.25f) }
    }
    val stroke = borderWidth.coerceIn(0.5.dp, 8.dp)

    Box(
        modifier
            .clip(shape)
            .background(scheme.surfaceContainer)
            .drawBehind {
                val brush = Brush.sweepGradient(
                    colors = loopGradient(palette, phase.value, steps = 24),
                    center = Offset(size.width / 2f, size.height / 2f),
                )
                val outline = shape.createOutline(size, layoutDirection, this)
                drawOutline(outline, brush, style = Stroke(width = stroke.toPx()))
            },
    ) {
        content()
    }
}

/**
 * Magnet-style container inspired by React Bits "Magnet": while a finger is down inside it, the
 * content drifts toward the pointer with a radius falloff and springs back on release.
 */
@Composable
fun MagneticBox(
    modifier: Modifier = Modifier,
    shape: Shape = styleShapeLg(LocalApkUiStyle.current),
    strength: Float = 0.35f,
    activeDistance: Dp = 140.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    var pointer by remember { mutableStateOf<Offset?>(null) }
    var boxSize by remember { mutableStateOf(IntSize.Zero) }
    val radiusPx = with(LocalDensity.current) { activeDistance.toPx() }
    val safeStrength = strength.safeUnit(0.35f)
    val center = Offset(boxSize.width / 2f, boxSize.height / 2f)
    val target = magneticOffset(pointer, center, radiusPx, safeStrength)
    val runMotion = motionEnabled()
    val offsetSpec = if (runMotion) spring<Float>(dampingRatio = 0.45f, stiffness = Spring.StiffnessMediumLow) else snap<Float>()
    val offsetX by animateFloatAsState(
        targetValue = if (runMotion) target.x else 0f,
        animationSpec = offsetSpec,
        label = "magneticX",
    )
    val offsetY by animateFloatAsState(
        targetValue = if (runMotion) target.y else 0f,
        animationSpec = offsetSpec,
        label = "magneticY",
    )
    val interaction = remember { MutableInteractionSource() }
    val pointerTracker = Modifier.rememberPointerTracker(
        onDown = { pointer = it },
        onMove = { pointer = it },
        onUp = { pointer = null },
    )
    val clickModifier = if (onClick != null) {
        Modifier
            .clip(shape)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .stylePress(interaction, shape)
    } else {
        Modifier
    }

    Box(
        modifier
            .onSizeChanged { boxSize = it }
            .then(pointerTracker)
            .graphicsLayer {
                translationX = offsetX
                translationY = offsetY
            }
            .then(clickModifier),
    ) {
        content()
    }
}

/**
 * 3D tilt card inspired by Aceternity UI's 3D card and React Bits' tilted card: dragging inside
 * rotates the card around X/Y with spring return and a soft glare where the finger sits.
 */
@Composable
fun TiltCard3D(
    modifier: Modifier = Modifier,
    shape: Shape = styleShapeLg(LocalApkUiStyle.current),
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    maxTiltDegrees: Float = 12f,
    glareColor: Color = MaterialTheme.colorScheme.primary,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    var pointer by remember { mutableStateOf<Offset?>(null) }
    var boxSize by remember { mutableStateOf(IntSize.Zero) }
    val center = Offset(boxSize.width / 2f, boxSize.height / 2f)
    // 220px on a 3x screen, expressed in dp so the tilt reach is the same on every density.
    val reachPx = with(LocalDensity.current) { 73.dp.toPx() }
    val angles = tiltAngles(pointer, center, maxTiltDegrees, reachPx)
    val runMotion = motionEnabled()
    val tiltSpec = if (runMotion) spring<Float>(dampingRatio = 0.55f, stiffness = Spring.StiffnessMediumLow) else snap<Float>()
    val tiltX by animateFloatAsState(
        targetValue = if (runMotion) angles.first else 0f,
        animationSpec = tiltSpec,
        label = "tiltX",
    )
    val tiltY by animateFloatAsState(
        targetValue = if (runMotion) angles.second else 0f,
        animationSpec = tiltSpec,
        label = "tiltY",
    )
    val glare = remember { Animatable(0f) }
    LaunchedEffect(pointer != null) {
        val target = if (pointer != null) 1f else 0f
        if (runMotion) glare.animateTo(target, tween(durationMillis = 220)) else glare.snapTo(target)
    }
    val density = LocalDensity.current.density
    val interaction = remember { MutableInteractionSource() }
    val pointerTracker = Modifier.rememberPointerTracker(
        onDown = { pointer = it },
        onMove = { pointer = it },
        onUp = { pointer = null },
    )
    val clickModifier = if (onClick != null) {
        Modifier
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .stylePress(interaction, shape)
    } else {
        Modifier
    }

    Box(
        modifier
            .onSizeChanged { boxSize = it }
            .then(pointerTracker)
            .graphicsLayer {
                rotationX = tiltX
                rotationY = tiltY
                cameraDistance = 12f * density
                transformOrigin = TransformOrigin.Center
            }
            .clip(shape)
            .background(containerColor)
            .drawBehind {
                val position = pointer?.takeIf { it.isFinitePosition() && it != Offset.Unspecified } ?: return@drawBehind
                val current = glare.value
                if (current <= 0.001f) return@drawBehind
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            glareColor.copy(alpha = 0.30f * current),
                            Color.Transparent,
                        ),
                        center = position,
                        radius = max(size.width, size.height) * 0.85f,
                    ),
                )
            }
            .then(clickModifier),
    ) {
        content()
    }
}

/**
 * Tap feedback that emits short rays from the touch point, inspired by React Bits "Click Spark".
 * Taps are detected without consuming pointer events, so nested buttons and scrolling keep working.
 */
@Composable
fun ClickSparkBox(
    modifier: Modifier = Modifier,
    sparkColor: Color = MaterialTheme.colorScheme.primary,
    sparkCount: Int = 8,
    sparkLength: Dp = 16.dp,
    durationMillis: Int = 420,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    var burstId by remember { mutableIntStateOf(0) }
    var burstOrigin by remember { mutableStateOf(Offset.Unspecified) }
    val progress = remember { Animatable(1f) }
    val currentOnClick by rememberUpdatedState(onClick)
    val safeDuration = durationMillis.coerceIn(120, 2_000)
    val rays = sparkCount.coerceIn(4, 24)

    val runMotion = motionEnabled()
    LaunchedEffect(burstId) {
        if (burstId == 0) return@LaunchedEffect
        if (!runMotion) {
            progress.snapTo(1f)
            return@LaunchedEffect
        }
        progress.snapTo(0f)
        progress.animateTo(1f, tween(durationMillis = safeDuration, easing = LinearEasing))
    }

    val tapTracker = Modifier.pointerInput(Unit) {
        awaitEachGesture {
            val first = awaitFirstDown(requireUnconsumed = false)
            val start = first.position
            var last = start
            var dragged = false
            while (true) {
                val event = awaitPointerEvent()
                val change = event.changes.firstOrNull { it.id == first.id } ?: break
                last = change.position
                if ((last - start).getDistance() > viewConfiguration.touchSlop) dragged = true
                if (!change.pressed) break
            }
            if (!dragged) {
                burstOrigin = last
                burstId += 1
                currentOnClick?.invoke()
            }
        }
    }
    val semanticsModifier = if (onClick != null) {
        Modifier.semantics(mergeDescendants = true) {
            role = Role.Button
            onClick(label = null) {
                currentOnClick?.invoke()
                true
            }
        }
    } else {
        Modifier
    }

    Box(modifier.then(tapTracker).then(semanticsModifier)) {
        content()
        Canvas(Modifier.matchParentSize().clearAndSetSemantics {}) {
            val origin = burstOrigin
            val p = progress.value
            if (origin == Offset.Unspecified || p >= 1f) return@Canvas
            val fade = (1f - p).coerceIn(0f, 1f)
            val reach = sparkLength.toPx().coerceAtLeast(1f) * (0.55f + 0.45f * easeOutCubic(p))
            val tail = sparkLength.toPx() * (1f - p) * 0.5f
            val width = 2.dp.toPx()
            for (index in 0 until rays) {
                val direction = sparkDirection(index, rays)
                val inner = Offset(
                    origin.x + direction.x * reach,
                    origin.y + direction.y * reach,
                )
                val outer = Offset(
                    origin.x + direction.x * (reach + tail),
                    origin.y + direction.y * (reach + tail),
                )
                drawLine(
                    color = sparkColor.copy(alpha = sparkColor.alpha * fade),
                    start = inner,
                    end = outer,
                    strokeWidth = width,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round,
                )
            }
        }
    }
}
