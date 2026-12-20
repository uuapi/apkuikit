package com.uuapi.apkuikit

import android.os.Build
import androidx.annotation.ChecksSdkIntAtLeast
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import io.github.fletchmckee.liquid.LiquidState
import io.github.fletchmckee.liquid.liquid
import io.github.fletchmckee.liquid.liquefiable
import io.github.fletchmckee.liquid.rememberLiquidState

/**
 * Frosted glass for the floating navigation bar, used only when the frosted switch
 * is on: real-time blur (frost 8–20 dp on Android 13+, translucent film on older releases) plus
 * light film, top highlight, specular streak, inner glow and hairline border. With the switch off
 * the bar is a plain opaque capsule and never calls this.
 */

private const val DEFAULT_BLUR_STRENGTH = 0.7f
private const val DEFAULT_TRANSPARENCY = 0.3f
private const val DEFAULT_HIGHLIGHT_STRENGTH = 0.5f

@ChecksSdkIntAtLeast(api = Build.VERSION_CODES.TIRAMISU)
fun isRealTimeBlurAvailable(): Boolean = Build.VERSION.SDK_INT >= 33

@Composable
fun rememberGlassLiquidState(): LiquidState = rememberLiquidState()

/** Marks a content layer as the backdrop that the glass bar refracts (Android 13+ only). */
fun Modifier.liquefiableBackdrop(state: LiquidState?): Modifier =
    if (isRealTimeBlurAvailable() && state != null) this.liquefiable(state) else this

@Composable
private fun glassFilmColor(transparency: Float): Color {
    val isDarkTheme = !(MaterialTheme.colorScheme.background.luminance() > 0.5f)
    // Dense enough that text scrolling under the bar never reads as crisp bleed-through, even on
    // devices where the real-time blur layer is unavailable or disabled.
    return if (isDarkTheme) {
        MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.88f + (1f - transparency) * 0.08f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.82f + (1f - transparency) * 0.10f)
    }
}

@Composable
fun Modifier.glassEffect(
    shape: Shape = CircleShape,
    blurStrength: Float = DEFAULT_BLUR_STRENGTH,
    transparency: Float = DEFAULT_TRANSPARENCY,
    highlightStrength: Float = DEFAULT_HIGHLIGHT_STRENGTH,
    enableSpecular: Boolean = true,
    enableInnerGlow: Boolean = true,
    enableBorder: Boolean = true,
    liquidState: LiquidState? = null,
    glassAlpha: Float = 1f,
): Modifier {
    val safeBlur = blurStrength.safeUnit(DEFAULT_BLUR_STRENGTH)
    val safeTransparency = transparency.safeUnit(DEFAULT_TRANSPARENCY)
    val safeHighlight = highlightStrength.safeUnit(DEFAULT_HIGHLIGHT_STRENGTH)
    val safeAlpha = glassAlpha.safeUnit(1f)
    val isDarkTheme = !(MaterialTheme.colorScheme.background.luminance() > 0.5f)
    val density = LocalDensity.current
    val oneDp = with(density) { 1.dp.toPx() }
    val twoDp = with(density) { 2.dp.toPx() }
    val oneAndHalfDp = with(density) { 1.5.dp.toPx() }
    val fourDp = with(density) { 4.dp.toPx() }
    val eightDp = with(density) { 8.dp.toPx() }
    val glassBaseColor = glassFilmColor(safeTransparency).let { it.copy(alpha = it.alpha * safeAlpha) }
    val borderColor = if (isDarkTheme) {
        Color.White.copy(alpha = 0.08f * safeHighlight * safeAlpha)
    } else {
        Color.White.copy(alpha = 0.25f * safeHighlight * safeAlpha)
    }

    var modifier: Modifier = this.clip(shape)
    if (isRealTimeBlurAvailable() && liquidState != null) {
        val blurAmount = (safeBlur * 20f).dp
        modifier = modifier.liquid(liquidState) {
            this.shape = shape
            this.frost = blurAmount.coerceIn(8.dp, 20.dp)
            this.curve = if (isDarkTheme) 0.34f + safeBlur * 0.10f else 0.40f + safeBlur * 0.10f
            this.refraction = if (isDarkTheme) 0.07f + safeBlur * 0.06f else 0.10f + safeBlur * 0.08f
            this.dispersion = if (isDarkTheme) 0.16f + safeBlur * 0.08f else 0.20f + safeBlur * 0.10f
            this.saturation = if (isDarkTheme) 0.38f + safeBlur * 0.12f else 0.48f + safeBlur * 0.14f
            this.contrast = if (isDarkTheme) 1.7f + safeBlur * 0.2f else 1.55f + safeBlur * 0.2f
        }
    }
    modifier = modifier.drawBehind {
        val w = size.width
        val h = size.height

        // The outer clip(shape) clips every layer below to the requested shape, so fills use
        // plain rects and stay correct for capsules, rounded rectangles and circles alike.
        drawRect(color = glassBaseColor, topLeft = Offset.Zero, size = Size(w, h))

        val glassHighAlpha = if (isDarkTheme) 0.05f + 0.10f * safeHighlight else 0.08f + 0.18f * safeHighlight
        val glassLowAlpha = if (isDarkTheme) 0.01f + 0.04f * safeHighlight else 0.03f + 0.08f * safeHighlight
        val baseAlpha = (0.45f + (1f - safeTransparency) * 0.35f) * safeAlpha
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = glassHighAlpha * baseAlpha),
                    Color.White.copy(alpha = glassLowAlpha * baseAlpha),
                ),
                startY = 0f,
                endY = h,
            ),
            topLeft = Offset.Zero,
            size = Size(w, h),
        )

        if (enableSpecular) {
            val specularAlpha = (if (isDarkTheme) 0.10f + 0.12f * safeHighlight else 0.25f + 0.25f * safeHighlight) * safeAlpha
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color.Transparent, Color.White.copy(alpha = specularAlpha), Color.Transparent),
                    startX = w * 0.15f,
                    endX = w * 0.85f,
                ),
                topLeft = Offset(w * 0.15f, twoDp),
                size = Size(w * 0.7f, oneAndHalfDp),
            )
        }

        if (enableInnerGlow) {
            val glowAlpha = (if (isDarkTheme) 0.02f + 0.04f * safeHighlight else 0.04f + 0.08f * safeHighlight) * safeAlpha
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, Color.White.copy(alpha = glowAlpha)),
                    startY = h - eightDp,
                    endY = h - fourDp,
                ),
                topLeft = Offset(fourDp, h - eightDp),
                size = Size((w - eightDp).coerceAtLeast(0f), fourDp),
            )
        }
    }
    if (enableBorder) {
        modifier = modifier.border(1.dp, borderColor, shape)
    }
    return modifier
}
