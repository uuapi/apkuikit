package com.uuapi.apkuikit

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.uuapi.apkuikit.theme.KeyColors
import com.uuapi.apkuikit.theme.LocalApkUiStyle
import com.uuapi.apkuikit.theme.styleShapeTile
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/** HSV components with unit-range saturation/value and a degree hue. */
internal data class HsvColor(val hue: Float, val saturation: Float, val value: Float)

/** Normalises any finite hue into `[0, 360)`; non-finite values fall back to 0. */
internal fun normalizeHue(hue: Float): Float {
    if (!hue.isFinite()) return 0f
    val wrapped = hue % 360f
    return if (wrapped < 0f) wrapped + 360f else wrapped
}

private fun Float.safeUnitOr(fallback: Float): Float =
    if (isFinite()) coerceIn(0f, 1f) else fallback

/**
 * Converts HSV + alpha to an ARGB integer. Non-finite channels fall back to safe defaults so a
 * bad drag coordinate or gesture value can never leak NaN into a colour.
 */
internal fun hsvToArgb(
    hue: Float,
    saturation: Float,
    value: Float,
    alpha: Float = 1f,
): Int {
    val h = normalizeHue(hue) / 60f
    val s = saturation.safeUnitOr(0f)
    val v = value.safeUnitOr(0f)
    val a = alpha.safeUnitOr(1f)
    val chroma = v * s
    val x = chroma * (1f - abs(h % 2f - 1f))
    val m = v - chroma
    val (r1, g1, b1) = when (h.toInt().coerceIn(0, 5)) {
        0 -> Triple(chroma, x, 0f)
        1 -> Triple(x, chroma, 0f)
        2 -> Triple(0f, chroma, x)
        3 -> Triple(0f, x, chroma)
        4 -> Triple(x, 0f, chroma)
        else -> Triple(chroma, 0f, x)
    }
    val r = ((r1 + m) * 255f).roundToInt().coerceIn(0, 255)
    val g = ((g1 + m) * 255f).roundToInt().coerceIn(0, 255)
    val b = ((b1 + m) * 255f).roundToInt().coerceIn(0, 255)
    val aByte = (a * 255f).roundToInt().coerceIn(0, 255)
    return (aByte shl 24) or (r shl 16) or (g shl 8) or b
}

/** Converts an ARGB integer into HSV; greys/black report hue 0 because no chroma is present. */
internal fun argbToHsv(argb: Int): HsvColor {
    val r = ((argb ushr 16) and 0xFF) / 255f
    val g = ((argb ushr 8) and 0xFF) / 255f
    val b = (argb and 0xFF) / 255f
    val hi = max(r, max(g, b))
    val lo = min(r, min(g, b))
    val delta = hi - lo
    val hue = when {
        delta <= 0.00001f -> 0f
        hi == r -> 60f * (((g - b) / delta) % 6f)
        hi == g -> 60f * (((b - r) / delta) + 2f)
        else -> 60f * (((r - g) / delta) + 4f)
    }
    return HsvColor(
        hue = normalizeHue(hue),
        saturation = if (hi <= 0.00001f) 0f else delta / hi,
        value = hi,
    )
}

/** Formats an ARGB integer as `#RRGGBB` (alpha is intentionally omitted in the label). */
internal fun formatRgbHex(argb: Int): String = String.format(Locale.US, "#%06X", argb and 0xFFFFFF)

/** Default presets mirror the 15 [KeyColors] seeds so the picker matches the appearance panel. */
val DefaultStyleColorPresets: List<Color> = KeyColors.all.map { Color(it.argb) }

/**
 * A skin-aware colour picker: preview + two-dimensional saturation/value pad + hue slider +
 * optional preset swatches. The component is fully controlled; keep the selected [Color] in
 * caller state and persist it when needed.
 *
 * The picker preserves the alpha channel of [color] while adjusting RGB. When [color] is grey
 * or black the last chosen hue is remembered locally, so dragging brightness to zero and back
 * does not snap the hue back to red.
 */
@Composable
fun StyleColorPicker(
    color: Color,
    onColorChange: (Color) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    presets: List<Color> = DefaultStyleColorPresets,
) {
    val style = LocalApkUiStyle.current
    val tileShape = styleShapeTile(style)
    val argb = color.toArgb()
    val hsv = remember(argb) { argbToHsv(argb) }
    val alpha = color.alpha.safeUnitOr(1f)
    var rememberedHue by remember { mutableFloatStateOf(hsv.hue) }
    LaunchedEffect(hsv.hue, hsv.saturation, hsv.value) {
        if (hsv.saturation > 0.0001f && hsv.value > 0.0001f) rememberedHue = hsv.hue
    }
    val hue = if (hsv.saturation > 0.0001f && hsv.value > 0.0001f) hsv.hue else rememberedHue
    val saturation = hsv.saturation
    val value = hsv.value
    val previewLabel = stringResource(R.string.apkuikit_color_picker_preview)
    val svLabel = stringResource(R.string.apkuikit_color_picker_saturation_value)
    val hueLabel = stringResource(R.string.apkuikit_color_picker_hue)
    val presetsLabel = stringResource(R.string.apkuikit_color_picker_presets)

    Column(
        modifier = modifier.fillMaxWidth().alpha(if (enabled) 1f else 0.55f),
        verticalArrangement = Arrangement.spacedBy(ApkUiTokens.Spacing.md),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(ApkUiTokens.Sizes.touchTarget)
                    .clip(CircleShape)
                    .background(Color(argb))
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant,
                        shape = CircleShape,
                    )
                    .semantics { contentDescription = previewLabel },
            )
            Spacer(Modifier.width(ApkUiTokens.Spacing.md))
            Column(Modifier.weight(1f)) {
                ApkUiKitText(
                    text = formatRgbHex(argb),
                    role = ApkUiTextRole.ActionLabel,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(2.dp))
                val r = (argb ushr 16) and 0xFF
                val g = (argb ushr 8) and 0xFF
                val b = argb and 0xFF
                ApkUiKitText(
                    text = "R $r · G $g · B $b",
                    role = ApkUiTextRole.ActionDescription,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Canvas(
            Modifier
                .fillMaxWidth()
                .height(156.dp)
                .clip(tileShape)
                .semantics { contentDescription = svLabel }
                .pointerInput(enabled, hue, alpha) {
                    if (!enabled) return@pointerInput
                    val w = size.width.coerceAtLeast(1)
                    val h = size.height.coerceAtLeast(1)
                    fun update(position: Offset) {
                        val s = (position.x / w).coerceIn(0f, 1f)
                        val v = (1f - position.y / h).coerceIn(0f, 1f)
                        rememberedHue = normalizeHue(hue)
                        onColorChange(Color(hsvToArgb(hue, s, v, alpha)))
                    }
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        update(down.position)
                        down.consume()
                        drag(down.id) { change ->
                            update(change.position)
                            change.consume()
                        }
                    }
                },
        ) {
            val pureHue = Color(hsvToArgb(hue, 1f, 1f))
            drawRect(brush = Brush.horizontalGradient(listOf(Color.White, pureHue)))
            drawRect(brush = Brush.verticalGradient(listOf(Color.Transparent, Color.Black)))
            val marker = Offset(saturation * size.width, (1f - value) * size.height)
            drawCircle(
                color = Color.Black.copy(alpha = 0.55f),
                radius = 11.dp.toPx(),
                center = marker,
                style = Stroke(width = 1.5.dp.toPx()),
            )
            drawCircle(
                color = Color.White,
                radius = 9.dp.toPx(),
                center = marker,
                style = Stroke(width = 2.5.dp.toPx()),
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            ApkUiKitText(
                text = hueLabel,
                role = ApkUiTextRole.ActionDescription,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            StyleSlider(
                value = hue,
                onValueChange = { nextHue ->
                    val normalized = normalizeHue(nextHue)
                    rememberedHue = normalized
                    onColorChange(Color(hsvToArgb(normalized, saturation, value, alpha)))
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = enabled,
                valueRange = 0f..360f,
            )
        }

        if (presets.isNotEmpty()) {
            ApkUiKitText(
                text = presetsLabel,
                role = ApkUiTextRole.ActionDescription,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            StyleColorSwatchGrid(
                colors = presets,
                selectedColor = Color(argb),
                onColorSelected = { picked ->
                    val pickedHsv = argbToHsv(picked.toArgb())
                    if (pickedHsv.saturation > 0.0001f && pickedHsv.value > 0.0001f) {
                        rememberedHue = pickedHsv.hue
                    }
                    onColorChange(Color(argbToArgbWithAlpha(picked.toArgb(), alpha)))
                },
                enabled = enabled,
            )
        }
    }
}

private fun argbToArgbWithAlpha(argb: Int, alpha: Float): Int =
    (argb and 0x00FFFFFF) or (hsvToArgb(0f, 0f, 0f, alpha) and 0xFF000000.toInt())

/**
 * A wrapping grid of colour swatches with 48dp touch targets, radio-button semantics and a
 * selected ring. Useful on its own for preset palettes; [StyleColorPicker] uses it internally.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StyleColorSwatchGrid(
    colors: List<Color>,
    selectedColor: Color,
    onColorSelected: (Color) -> Unit,
    modifier: Modifier = Modifier,
    columns: Int = 6,
    enabled: Boolean = true,
) {
    val selectedArgb = selectedColor.toArgb()
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        maxItemsInEachRow = columns.coerceAtLeast(1),
        horizontalArrangement = Arrangement.spacedBy(ApkUiTokens.Spacing.xs),
        verticalArrangement = Arrangement.spacedBy(ApkUiTokens.Spacing.xs),
    ) {
        colors.forEach { swatch ->
            val swatchArgb = swatch.toArgb()
            val selected = swatchArgb == selectedArgb
            Box(
                modifier = Modifier
                    .size(ApkUiTokens.Sizes.touchTarget)
                    .alpha(if (enabled) 1f else 0.55f)
                    .clip(CircleShape)
                    .selectable(
                        selected = selected,
                        enabled = enabled,
                        role = Role.RadioButton,
                        onClick = { onColorSelected(swatch) },
                    )
                    .semantics { contentDescription = formatRgbHex(swatchArgb) },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .border(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            },
                            shape = CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(swatch),
                    )
                }
            }
        }
    }
}
