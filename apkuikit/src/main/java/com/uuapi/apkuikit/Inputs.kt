package com.uuapi.apkuikit

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.uuapi.apkuikit.R
import com.uuapi.apkuikit.theme.LocalAppDark
import com.uuapi.apkuikit.theme.LocalApkUiStyle
import com.uuapi.apkuikit.theme.ApkUiStyle
import com.uuapi.apkuikit.theme.styleShapeLg
import com.itos.coui.checkbox.Checkbox as CouiCheckbox
import com.itos.coui.segmentbutton.SegmentedControl as CouiSegmentedControl
import com.itos.coui.slider.Slider as CouiSlider
import kotlinx.collections.immutable.toImmutableList
import top.yukonga.miuix.kmp.basic.Checkbox as MiuixCheckbox
import top.yukonga.miuix.kmp.basic.Slider as MiuixSlider
import top.yukonga.miuix.kmp.basic.TabRow as MiuixTabRow
import ui.feice.mochi.basic.MochiCheckbox
import ui.feice.mochi.basic.MochiSegmentedControl
import ui.feice.mochi.basic.MochiSlider

private val FieldShape get() = RoundedCornerShape(50)

/**
 * Clips [text] to at most [limit] UTF-16 units for a `maxLength` bound. A surrogate pair that
 * straddles the cut is dropped whole, so an emoji never leaves a lone half in the caller's state
 * (which would render as a broken glyph and corrupt on UTF-8 encoding).
 */
internal fun clipToMaxLength(text: String, limit: Int): String {
    if (text.length <= limit) return text
    var end = limit.coerceAtLeast(0)
    if (end in 1 until text.length && text[end - 1].isHighSurrogate() && text[end].isLowSurrogate()) end--
    return text.substring(0, end)
}

/**
 * Normalises a slider's [valueRange] and [value] for every skin: a reversed range is swapped
 * instead of throwing from `coerceIn`, non-finite bounds fall back to 0..1 and a non-finite
 * value lands on the range start.
 */
internal fun safeSliderArgs(
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
): Pair<ClosedFloatingPointRange<Float>, Float> {
    val range = if (valueRange.start.isFinite() && valueRange.endInclusive.isFinite()) {
        minOf(valueRange.start, valueRange.endInclusive)..maxOf(valueRange.start, valueRange.endInclusive)
    } else {
        0f..1f
    }
    val clamped = if (value.isFinite()) value.coerceIn(range.start, range.endInclusive) else range.start
    return range to clamped
}

/**
 * Material 3 fallback implementation of [StyleTextField]. Kept internal so the public
 * composable can dispatch to each skin's native text field first.
 */
@Composable
internal fun MaterialStyleTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    helperText: String? = null,
    errorText: String? = null,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    singleLine: Boolean = true,
    minLines: Int = 1,
    isPassword: Boolean = false,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    shape: Shape? = null,
    prefix: String? = null,
    suffix: String? = null,
    maxLength: Int? = null,
    showCounter: Boolean = false,
    clearable: Boolean = false,
    onClear: (() -> Unit)? = null,
    clearContentDescription: String? = null,
    focusRequester: FocusRequester? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    val style = LocalApkUiStyle.current
    val scheme = MaterialTheme.colorScheme
    val shapeOrPill = shape ?: if (singleLine && label == null) FieldShape else styleShapeLg(style)
    val options = if (isPassword) {
        keyboardOptions.copy(keyboardType = KeyboardType.Password)
    } else {
        keyboardOptions
    }
    val limit = maxLength?.takeIf { it > 0 }
    val handleChange: (String) -> Unit = { next ->
        onValueChange(if (limit == null || next.length <= limit) next else clipToMaxLength(next, limit))
    }
    val clearDescription = clearContentDescription ?: stringResource(R.string.apkuikit_action_clear)
    // A read-only field cannot be edited, so it must not be clearable either.
    val showClear = clearable && !readOnly && value.isNotEmpty()
    val hasSupporting = errorText != null || helperText != null || (showCounter && limit != null)
    val effectiveTrailing: (@Composable () -> Unit)? = if (trailingIcon != null || showClear) {
        {
            Row(verticalAlignment = Alignment.CenterVertically) {
                trailingIcon?.invoke()
                if (showClear) {
                    FieldClearButton(
                        description = clearDescription,
                        enabled = enabled,
                        onClick = { if (onClear != null) onClear() else onValueChange("") },
                    )
                }
            }
        }
    } else {
        null
    }
    OutlinedTextField(
        value = value,
        onValueChange = handleChange,
        modifier = modifier
            .fillMaxWidth()
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier),
        enabled = enabled,
        readOnly = readOnly,
        textStyle = skinInputTextStyle().copy(color = scheme.onSurface),
        label = label?.let { text ->
            { Text(text, style = skinCaptionTextStyle(), maxLines = 1, overflow = TextOverflow.Ellipsis) }
        },
        placeholder = placeholder?.let { text ->
            {
                Text(
                    text = text,
                    style = skinCaptionTextStyle(),
                    color = scheme.onSurfaceVariant.copy(alpha = 0.7f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        },
        supportingText = if (hasSupporting) {
            {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        text = errorText ?: helperText ?: "",
                        style = skinCaptionTextStyle(),
                        color = if (errorText != null) scheme.error else scheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                    if (showCounter && limit != null) {
                        Text(
                            text = "${value.length}/$limit",
                            style = skinCaptionTextStyle(),
                            color = if (value.length >= limit) scheme.error else scheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }
        } else {
            null
        },
        isError = errorText != null,
        leadingIcon = leadingIcon,
        trailingIcon = effectiveTrailing,
        prefix = prefix?.let { text -> { Text(text, style = skinCaptionTextStyle(), color = scheme.onSurfaceVariant) } },
        suffix = suffix?.let { text -> { Text(text, style = skinCaptionTextStyle(), color = scheme.onSurfaceVariant) } },
        singleLine = singleLine,
        minLines = if (singleLine) 1 else minLines.coerceAtLeast(1),
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = options,
        keyboardActions = keyboardActions,
        shape = shapeOrPill,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = scheme.onSurface,
            unfocusedTextColor = scheme.onSurface,
            disabledTextColor = scheme.onSurface.copy(alpha = 0.38f),
            focusedContainerColor = if (style == ApkUiStyle.MATERIAL) Color.Transparent else scheme.surfaceContainerHigh,
            unfocusedContainerColor = if (style == ApkUiStyle.MATERIAL) Color.Transparent else scheme.surfaceContainerHigh,
            disabledContainerColor = if (style == ApkUiStyle.MATERIAL) Color.Transparent else scheme.surfaceContainerHigh.copy(alpha = 0.6f),
            errorContainerColor = if (style == ApkUiStyle.MATERIAL) Color.Transparent else scheme.errorContainer.copy(alpha = 0.35f),
            focusedBorderColor = scheme.primary,
            unfocusedBorderColor = scheme.outlineVariant,
            disabledBorderColor = scheme.outlineVariant.copy(alpha = 0.5f),
            errorBorderColor = scheme.error,
            cursorColor = scheme.primary,
            focusedLabelColor = scheme.primary,
            unfocusedLabelColor = scheme.onSurfaceVariant,
            errorLabelColor = scheme.error,
            focusedLeadingIconColor = scheme.onSurfaceVariant,
            unfocusedLeadingIconColor = scheme.onSurfaceVariant,
            focusedTrailingIconColor = scheme.onSurfaceVariant,
            unfocusedTrailingIconColor = scheme.onSurfaceVariant,
        ),
    )
}

/** Convenience search field: pill shape, search IME action and a clear button. */
@Composable
fun StyleSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    enabled: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null,
    onSearch: (() -> Unit)? = null,
) {
    val hint = placeholder ?: stringResource(R.string.apkuikit_search_placeholder)
    StyleTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier,
        placeholder = hint,
        enabled = enabled,
        singleLine = true,
        shape = RoundedCornerShape(50),
        leadingIcon = leadingIcon,
        trailingIcon = null,
        clearable = true,
        onClear = { onQueryChange("") },
        clearContentDescription = stringResource(R.string.apkuikit_search_clear),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = androidx.compose.ui.text.input.ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearch?.invoke() }),
    )
}

@Composable
internal fun FieldClearButton(
    description: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Box(
        Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(50))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .clearAndSetSemantics {
                contentDescription = description
                role = Role.Button
                if (!enabled) disabled()
            },
        contentAlignment = Alignment.Center,
    ) {
        Text("×", style = skinInputTextStyle(), color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/**
 * Skin-aware checkbox with optional label. The whole row is the toggle target so it stays
 * reachable with TalkBack and large font scales.
 */
@Composable
fun StyleCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    label: String? = null,
) {
    val scheme = MaterialTheme.colorScheme
    val duration = motionDuration(180)
    val fill by animateColorAsState(
        targetValue = when {
            checked -> if (enabled) scheme.primary else scheme.onSurface.copy(alpha = 0.12f)
            else -> Color.Transparent
        },
        animationSpec = tween(duration),
        label = "checkboxFill",
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            checked -> if (enabled) scheme.primary else scheme.onSurface.copy(alpha = 0.28f)
            else -> if (enabled) scheme.outline else scheme.outline.copy(alpha = 0.5f)
        },
        animationSpec = tween(duration),
        label = "checkboxBorder",
    )
    val checkAlpha by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = if (motionEnabled()) spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMediumLow) else tween(0),
        label = "checkboxCheck",
    )
    val shape = RoundedCornerShape(6.dp)
    val interaction = remember { MutableInteractionSource() }
    val toggle = Modifier.toggleable(
        value = checked,
        enabled = enabled,
        role = Role.Checkbox,
        interactionSource = interaction,
        indication = null,
        onValueChange = onCheckedChange,
    )
    val markColor = if (enabled) scheme.onPrimary else scheme.onSurface.copy(alpha = 0.38f)
    val content: @Composable () -> Unit = {
        when (LocalApkUiStyle.current) {
            ApkUiStyle.COUI -> CouiCheckbox(
                modifier = Modifier.size(24.dp),
                checked = checked,
                enabled = enabled,
            )
            ApkUiStyle.MIUIX -> MiuixCheckbox(
                state = ToggleableState(checked),
                onClick = null,
                modifier = Modifier.size(24.dp),
                enabled = enabled,
            )
            ApkUiStyle.MOCHI -> MochiCheckbox(
                checked = checked,
                onCheckedChange = null,
                modifier = Modifier.size(24.dp),
                enabled = enabled,
            )
            ApkUiStyle.MATERIAL -> Box(
                Modifier
                    .size(24.dp)
                    .clip(shape)
                    .background(fill)
                    .border(1.5.dp, borderColor, shape),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(Modifier.size(16.dp)) {
                    val path = Path().apply {
                        moveTo(size.width * 0.12f, size.height * 0.52f)
                        lineTo(size.width * 0.40f, size.height * 0.78f)
                        lineTo(size.width * 0.90f, size.height * 0.22f)
                    }
                    drawPath(
                        path = path,
                        color = markColor.copy(alpha = checkAlpha),
                        style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round),
                    )
                }
            }
        }
        if (label != null) {
            Spacer(Modifier.width(10.dp))
            ApkUiKitText(
                text = label,
                role = ApkUiTextRole.ActionLabel,
                color = if (enabled) scheme.onSurface else scheme.onSurface.copy(alpha = 0.38f),
            )
        }
    }
    if (label != null) {
        Row(
            modifier = modifier
                .heightIn(min = 48.dp)
                .clip(styleShapeLg(LocalApkUiStyle.current))
                .toggleable(
                    value = checked,
                    enabled = enabled,
                    role = Role.Checkbox,
                    interactionSource = interaction,
                    indication = null,
                    onValueChange = onCheckedChange,
                )
                .semantics(mergeDescendants = true) {}
                .padding(horizontal = 4.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) { content() }
    } else {
        // Keep a 48dp touch target even without a label.
        Box(
            modifier = modifier.then(toggle).size(48.dp),
            contentAlignment = Alignment.Center,
        ) { content() }
    }
}

/**
 * Selectable filter chip. Uses one style for single- and multi-select; the caller owns state.
 */
@Composable
fun StyleChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    val scheme = MaterialTheme.colorScheme
    val style = LocalApkUiStyle.current
    val shape = RoundedCornerShape(50)
    val container by animateColorAsState(
        targetValue = when {
            selected -> if (enabled) scheme.secondaryContainer else scheme.onSurface.copy(alpha = 0.08f)
            else -> if (enabled) scheme.surfaceContainerHigh else scheme.surfaceContainerHigh.copy(alpha = 0.5f)
        },
        animationSpec = tween(motionDuration(160)),
        label = "chipContainer",
    )
    val contentColor by animateColorAsState(
        targetValue = when {
            selected -> if (enabled) scheme.onSecondaryContainer else scheme.onSurface.copy(alpha = 0.38f)
            else -> if (enabled) scheme.onSurfaceVariant else scheme.onSurface.copy(alpha = 0.38f)
        },
        animationSpec = tween(motionDuration(160)),
        label = "chipContent",
    )
    val borderColor = if (selected) Color.Transparent else scheme.outlineVariant
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && motionEnabled()) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
        label = "chipScale",
    )
    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .graphicsLayerScale(scale)
            .heightIn(min = 36.dp)
            .clip(shape)
            .background(container)
            .then(if (borderColor != Color.Transparent) Modifier.border(1.dp, borderColor, shape) else Modifier)
            .selectable(
                selected = selected,
                enabled = enabled,
                role = Role.Checkbox,
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 14.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (leadingIcon != null) {
            leadingIcon()
            Spacer(Modifier.width(6.dp))
        }
        ApkUiKitText(
            text = text,
            role = ApkUiTextRole.Pill,
            color = contentColor,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Small helper so chip press feedback stays independent of modifier order. */
private fun Modifier.graphicsLayerScale(scale: Float): Modifier =
    this.then(Modifier.graphicsLayer { scaleX = scale; scaleY = scale })

/**
 * Segmented control. COUI and Mochi use their native controls; MIUIX does too while enabled,
 * because its TabRow has no disabled state. Everything else (Material, and MIUIX when
 * disabled) draws the shared implementation below: a spring indicator sliding between
 * equal-width segments. Works for 2–5 short labels such as "全部 / 推送 / 连接 / 断线".
 */
@Composable
fun SegmentedTabs(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    if (options.isEmpty()) return
    val selected = selectedIndex.coerceIn(0, options.lastIndex)
    val style = LocalApkUiStyle.current
    when (style) {
        ApkUiStyle.COUI -> {
            CouiSegmentedControl(
                modifier = modifier.fillMaxWidth(),
                labels = options,
                selectedIndex = selected,
                onSelected = onSelect,
                enabled = enabled,
            )
            return
        }
        ApkUiStyle.MIUIX -> if (enabled) {
            MiuixTabRow(
                tabs = options,
                selectedTabIndex = selected,
                onTabSelected = onSelect,
                modifier = modifier,
            )
            return
        }
        ApkUiStyle.MOCHI -> {
            MochiSegmentedControl(
                selectedIndex = selected,
                onSelect = onSelect,
                items = remember(options) { options.toImmutableList() },
                modifier = modifier.fillMaxWidth(),
                enabled = enabled,
            )
            return
        }
        ApkUiStyle.MATERIAL -> Unit
    }
    val scheme = MaterialTheme.colorScheme
    val pill = RoundedCornerShape(50)
    val containerShape = if (style == ApkUiStyle.MIUIX) RoundedCornerShape(14.dp) else pill
    val indicatorShape = if (style == ApkUiStyle.MIUIX) RoundedCornerShape(10.dp) else pill
    val safeSelected = selected
    val motion = motionEnabled()
    val animatedFraction by animateFloatAsState(
        targetValue = safeSelected.toFloat(),
        animationSpec = if (motion) {
            spring(dampingRatio = 0.78f, stiffness = 420f)
        } else {
            tween(0)
        },
        label = "segmentedIndicator",
    )
    // One motion lookup for every segment instead of one inside the loop.
    val textDuration = motionDuration(180)
    val pad = 4.dp
    BoxWithConstraints(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(containerShape)
            .background(scheme.surfaceContainerHigh)
            .border(1.dp, scheme.outlineVariant.copy(alpha = 0.6f), containerShape)
            .padding(pad)
            .selectableGroup(),
    ) {
        // maxWidth already excludes the outer horizontal padding; each segment owns 1/n of it.
        val segmentWidth = maxWidth / options.size
        val indicatorOffset = segmentWidth * animatedFraction
        val segmentHeight = 40.dp
        Box(
            Modifier
                .offset(x = indicatorOffset)
                .width(segmentWidth)
                .height(segmentHeight)
                .clip(indicatorShape)
                .background(if (enabled) scheme.primary else scheme.onSurface.copy(alpha = 0.12f)),
        )
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            options.forEachIndexed { index, label ->
                val selected = index == safeSelected
                Box(
                    Modifier
                        .weight(1f)
                        .height(segmentHeight)
                        .clip(indicatorShape)
                        .selectable(
                            selected = selected,
                            enabled = enabled,
                            role = Role.Tab,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onSelect(index) },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    val color by animateColorAsState(
                        targetValue = when {
                            selected && enabled -> scheme.onPrimary
                            selected -> scheme.onSurface.copy(alpha = 0.5f)
                            enabled -> scheme.onSurfaceVariant
                            else -> scheme.onSurface.copy(alpha = 0.38f)
                        },
                        animationSpec = tween(textDuration),
                        label = "segmentText",
                    )
                    ApkUiKitText(
                        text = label,
                        role = ApkUiTextRole.ActionLabel,
                        color = color,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 4.dp),
                    )
                }
            }
        }
    }
}

/**
 * Skin-aware slider with optional value label helper left to the caller. A reversed or
 * non-finite [valueRange] is normalised (see [safeSliderArgs]) instead of crashing.
 */
@Composable
fun StyleSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    onValueChangeFinished: (() -> Unit)? = null,
) {
    val scheme = MaterialTheme.colorScheme
    val dark = LocalAppDark.current
    val (safeRange, clamped) = safeSliderArgs(value, valueRange)
    val safeSteps = steps.coerceAtLeast(0)
    when (LocalApkUiStyle.current) {
        ApkUiStyle.COUI -> CouiSlider(
            modifier = modifier.fillMaxWidth(),
            value = clamped,
            onValueChange = onValueChange,
            dark = dark,
            valueRange = safeRange,
            steps = safeSteps,
            enabled = enabled,
            onValueChangeFinished = { onValueChangeFinished?.invoke() },
        )
        ApkUiStyle.MIUIX -> MiuixSlider(
            value = clamped,
            onValueChange = onValueChange,
            modifier = modifier.fillMaxWidth(),
            enabled = enabled,
            valueRange = safeRange,
            steps = safeSteps,
            onValueChangeFinished = onValueChangeFinished,
        )
        ApkUiStyle.MOCHI -> MochiSlider(
            value = clamped,
            onValueChange = onValueChange,
            modifier = modifier.fillMaxWidth(),
            enabled = enabled,
            valueRange = safeRange,
            steps = safeSteps,
            onValueChangeFinished = onValueChangeFinished,
        )
        ApkUiStyle.MATERIAL -> Slider(
            value = clamped,
            onValueChange = onValueChange,
            modifier = modifier.fillMaxWidth(),
            enabled = enabled,
            valueRange = safeRange,
            steps = safeSteps,
            onValueChangeFinished = onValueChangeFinished,
            colors = SliderDefaults.colors(
                thumbColor = if (enabled) scheme.primary else scheme.onSurface.copy(alpha = 0.38f),
                activeTrackColor = if (enabled) scheme.primary else scheme.onSurface.copy(alpha = 0.24f),
                inactiveTrackColor = if (dark) scheme.surfaceContainerHighest else scheme.surfaceVariant,
                activeTickColor = scheme.onPrimary.copy(alpha = 0.7f),
                inactiveTickColor = scheme.onSurfaceVariant.copy(alpha = 0.4f),
                disabledThumbColor = scheme.onSurface.copy(alpha = 0.38f),
                disabledActiveTrackColor = scheme.onSurface.copy(alpha = 0.24f),
                disabledInactiveTrackColor = scheme.onSurface.copy(alpha = 0.12f),
            ),
        )
    }
}

/** Small label + trailing value shown above a [StyleSlider]. */
@Composable
fun StyleSliderRow(
    label: String,
    valueText: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
) {
    Column(modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            ApkUiKitText(label, ApkUiTextRole.ActionLabel, color = MaterialTheme.colorScheme.onSurface)
            ApkUiKitText(valueText, ApkUiTextRole.ActionDescription, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(2.dp))
        StyleSlider(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            valueRange = valueRange,
            steps = steps,
        )
    }
}
