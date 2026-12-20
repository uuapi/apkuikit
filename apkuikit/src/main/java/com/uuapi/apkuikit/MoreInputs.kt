package com.uuapi.apkuikit

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.uuapi.apkuikit.R
import com.uuapi.apkuikit.theme.LocalApkUiStyle
import com.uuapi.apkuikit.theme.styleShapeLg
import com.uuapi.apkuikit.theme.styleShapeTile

/**
 * Read-only select field backed by a dropdown menu. Keeps the same outline/shape language as
 * [StyleTextField] while avoiding the focus/keyboard quirks of a disabled text input.
 */
@Composable
fun StyleDropdownField(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    enabled: Boolean = true,
) {
    val scheme = MaterialTheme.colorScheme
    val style = LocalApkUiStyle.current
    val shape = styleShapeLg(style)
    val safeSelected = selectedIndex.takeIf { it in options.indices }
    var expanded by remember { mutableStateOf(false) }
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = androidx.compose.animation.core.tween(motionDuration(160)),
        label = "dropdownChevron",
    )
    val hint = placeholder ?: stringResource(R.string.apkuikit_dropdown_placeholder)
    val alpha = if (enabled) 1f else 0.5f
    var anchorSize by remember { mutableStateOf(IntSize.Zero) }
    val density = LocalDensity.current
    val expandedText = stringResource(R.string.apkuikit_dropdown_expanded)
    val collapsedText = stringResource(R.string.apkuikit_dropdown_collapsed)
    val menuModifier = if (anchorSize.width > 0) {
        Modifier.width(with(density) { anchorSize.width.toDp() }).background(scheme.surfaceContainerHigh)
    } else {
        Modifier.background(scheme.surfaceContainerHigh)
    }
    Box(modifier.fillMaxWidth().onSizeChanged { anchorSize = it }) {
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .clip(shape)
                .background(scheme.surfaceContainerHigh.copy(alpha = alpha))
                .border(1.dp, if (expanded) scheme.primary else scheme.outlineVariant, shape)
                .clickable(enabled = enabled, role = Role.DropdownList) { expanded = true }
                .semantics { stateDescription = if (expanded) expandedText else collapsedText }
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                if (!label.isNullOrEmpty()) {
                    ApkUiKitText(
                        text = label,
                        role = ApkUiTextRole.Note,
                        color = scheme.onSurfaceVariant.copy(alpha = alpha),
                        maxLines = 1,
                    )
                }
                ApkUiKitText(
                    text = safeSelected?.let { options.getOrNull(it) } ?: hint,
                    role = ApkUiTextRole.ActionLabel,
                    color = (if (safeSelected != null) scheme.onSurface else scheme.onSurfaceVariant.copy(alpha = 0.7f))
                        .copy(alpha = alpha),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(8.dp))
            Box(
                Modifier
                    .size(28.dp)
                    .graphicsLayer { rotationZ = rotation },
                contentAlignment = Alignment.Center,
            ) {
                ChevronGlyph(color = scheme.onSurfaceVariant.copy(alpha = alpha))
            }
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = menuModifier,
        ) {
            options.forEachIndexed { index, option ->
                DropdownMenuItem(
                    text = {
                        ApkUiKitText(
                            text = option,
                            role = ApkUiTextRole.ActionLabel,
                            color = if (index == safeSelected) scheme.primary else scheme.onSurface,
                            fontWeight = if (index == safeSelected) FontWeight.SemiBold else FontWeight.Normal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    onClick = {
                        expanded = false
                        onSelect(index)
                    },
                    trailingIcon = if (index == safeSelected) {
                        {
                            Text(
                                text = "✓",
                                color = scheme.primary,
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                    } else {
                        null
                    },
                )
            }
        }
    }
}

@Composable
private fun ChevronGlyph(color: Color) {
    androidx.compose.foundation.Canvas(Modifier.size(14.dp)) {
        val w = size.width
        val h = size.height
        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(w * 0.15f, h * 0.36f),
            end = androidx.compose.ui.geometry.Offset(w * 0.5f, h * 0.70f),
            strokeWidth = 1.8.dp.toPx(),
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(w * 0.5f, h * 0.70f),
            end = androidx.compose.ui.geometry.Offset(w * 0.85f, h * 0.36f),
            strokeWidth = 1.8.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
}

/**
 * Wrapping row of [StyleChip]s for filters and multi-select tags. [multiSelect] = false replaces
 * the selection with the tapped chip; multi-select toggles membership.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StyleFilterChipRow(
    options: List<String>,
    selected: Set<String>,
    onSelectionChange: (Set<String>) -> Unit,
    modifier: Modifier = Modifier,
    multiSelect: Boolean = true,
    allowDeselect: Boolean = false,
    enabled: Boolean = true,
) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.forEach { option ->
            val isSelected = option in selected
            StyleChip(
                text = option,
                selected = isSelected,
                enabled = enabled,
                onClick = {
                    if (multiSelect) {
                        onSelectionChange(if (isSelected) selected - option else selected + option)
                    } else {
                        onSelectionChange(
                            if (isSelected && allowDeselect) emptySet() else setOf(option),
                        )
                    }
                },
            )
        }
    }
}

/**
 * Compact numeric stepper for quantities and step values. Clamps to [min]..[max] and disables
 * the corresponding button at the boundary.
 */
@Composable
fun StyleStepper(
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    min: Int = 0,
    max: Int = Int.MAX_VALUE,
    step: Int = 1,
    enabled: Boolean = true,
    valueFormatter: (Int) -> String = { it.toString() },
) {
    val scheme = MaterialTheme.colorScheme
    val shape = styleShapeTile(LocalApkUiStyle.current)
    val safeStep = step.coerceAtLeast(1)
    val safeMin = minOf(min, max)
    val safeMax = maxOf(min, max)
    // Clamp the displayed value too: a caller passing an out-of-range value must not break
    // the boundary checks or jump far past max when stepping down.
    val shown = value.coerceIn(safeMin, safeMax)
    val canDecrease = enabled && shown > safeMin
    val canIncrease = enabled && shown < safeMax
    val decreaseDesc = stringResource(R.string.apkuikit_stepper_decrease)
    val increaseDesc = stringResource(R.string.apkuikit_stepper_increase)
    Row(
        modifier
            .clip(shape)
            .background(scheme.surfaceContainerHigh)
            .border(1.dp, scheme.outlineVariant.copy(alpha = 0.6f), shape)
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StepperButton(
            label = "−",
            description = decreaseDesc,
            enabled = canDecrease,
            container = scheme.secondaryContainer,
            content = scheme.onSecondaryContainer,
            onClick = {
                val next = (shown.toLong() - safeStep).coerceAtLeast(safeMin.toLong()).toInt()
                onValueChange(next)
            },
        )
        ApkUiKitText(
            text = valueFormatter(shown),
            role = ApkUiTextRole.ActionLabel,
            color = if (enabled) scheme.onSurface else scheme.onSurface.copy(alpha = 0.38f),
            fontWeight = FontWeight.SemiBold,
            // Grow with the value so long numbers or large font scales are not clipped.
            modifier = Modifier.widthIn(min = 52.dp).padding(horizontal = 6.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
        StepperButton(
            label = "+",
            description = increaseDesc,
            enabled = canIncrease,
            container = scheme.secondaryContainer,
            content = scheme.onSecondaryContainer,
            onClick = {
                val next = (shown.toLong() + safeStep).coerceAtMost(safeMax.toLong()).toInt()
                onValueChange(next)
            },
        )
    }
}

@Composable
private fun StepperButton(
    label: String,
    description: String,
    enabled: Boolean,
    container: Color,
    content: Color,
    onClick: () -> Unit,
) {
    // 48dp touch target wrapping a 36dp visual capsule.
    Box(
        Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics {
                contentDescription = description
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(if (enabled) container else container.copy(alpha = 0.4f)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                color = if (enabled) content else content.copy(alpha = 0.38f),
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}
