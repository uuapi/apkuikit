package com.uuapi.apkuikit

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.uuapi.apkuikit.theme.KeyColor
import com.uuapi.apkuikit.theme.LocalApkUiStyle
import com.uuapi.apkuikit.theme.ApkUiStyle
import com.itos.coui.menu.CouiMenuItem
import com.itos.coui.menu.Menu as CouiMenu
import com.itos.coui.menu.couiMenuAnchor
import com.itos.coui.menu.rememberCouiMenuAnchor
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.DropdownArrowEndAction
import top.yukonga.miuix.kmp.basic.DropdownColors
import top.yukonga.miuix.kmp.basic.DropdownDefaults
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.popup.WindowDropdownPopup
import top.yukonga.miuix.kmp.theme.MiuixTheme
import com.uuapi.apkuikit.theme.styleShapeTile
import com.uuapi.apkuikit.R
import ui.feice.mochi.basic.MochiDropdown
import ui.feice.mochi.basic.MochiItem
import kotlinx.collections.immutable.toImmutableList
import ui.feice.mochi.list.MochiListLeadingStyle
import ui.feice.mochi.list.MochiListRow

/**
 * Dropdown settings row: title and explanatory summary on the leading side, current
 * value in primary on the trailing side, tap opens a menu anchored at that trailing value.
 * [leadingSize] is honoured on every skin: rows without a leading-size slot centre the leading
 * content in a box of that size.
 *
 * @throws IllegalArgumentException if [options] is empty or [selectedIndex] is out of range.
 * Unlike [StyleDropdownField], which clamps silently, this row treats both as caller bugs.
 */
@Composable
fun FolkDropdownRow(
    title: String,
    value: String,
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    icon: Int? = null,
    leading: (@Composable () -> Unit)? = null,
    leadingSize: Dp = 24.dp,
) {
    validateDropdownState(options.size, selectedIndex)
    var expanded by remember { mutableStateOf(false) }
    val style = LocalApkUiStyle.current
    val leadingSlot: (@Composable () -> Unit)? = leading ?: icon?.let { { StyleRowIcon(it) } }
    val sizedLeading: (@Composable () -> Unit)? = leadingSlot?.let { slot ->
        { Box(Modifier.size(leadingSize), contentAlignment = Alignment.Center) { slot() } }
    }
    if (style == ApkUiStyle.MIUIX) {
        val interaction = remember { MutableInteractionSource() }
        val haptics = LocalHapticFeedback.current
        val dropdownColors = DropdownDefaults.dropdownColors()
        val currentOnSelect by rememberUpdatedState(onSelect)
        val entry = remember(options, selectedIndex) {
            DropdownEntry(
                options.mapIndexed { index, label ->
                    DropdownItem(
                        text = label,
                        selected = index == selectedIndex,
                        onClick = { if (index != selectedIndex) currentOnSelect(index) },
                    )
                },
            )
        }
        BasicComponent(
            modifier = modifier,
            title = title,
            summary = summary,
            startAction = sizedLeading,
            interactionSource = interaction,
            onClick = {
                val opening = !expanded
                expanded = opening
                if (opening) haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
            },
            endActions = {
                if (value.isNotEmpty()) {
                    MiuixText(
                        text = value,
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .align(Alignment.CenterVertically)
                            .weight(1f, fill = false),
                        fontSize = MiuixTheme.textStyles.body2.fontSize,
                        color = MiuixTheme.colorScheme.onSurfaceVariantActions,
                        textAlign = TextAlign.End,
                    )
                }
                DropdownArrowEndAction(actionColor = MiuixTheme.colorScheme.onSurfaceVariantActions)
                WindowDropdownPopup(
                    entry = entry,
                    show = expanded,
                    onDismiss = { expanded = false },
                    onDismissFinished = {},
                    maxHeight = null,
                    dropdownColors = dropdownColors,
                    collapseOnSelection = true,
                )
            },
        )
        return
    }
    if (style == ApkUiStyle.COUI) {
        val anchor = rememberCouiMenuAnchor()
        val items = options.mapIndexed { index, label ->
            CouiMenuItem(value = index, text = label, selected = index == selectedIndex)
        }
        CouiMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            items = items,
            onItemClick = { item ->
                expanded = false
                if (item.value != selectedIndex) onSelect(item.value)
            },
            showSelectionCheckmark = true,
            anchor = anchor,
        )
        ListRow(
            modifier = modifier.couiMenuAnchor(anchor),
            leading = leadingSlot,
            leadingSize = leadingSize,
            headline = { RowTitle(title) },
            supporting = summary?.let { { RowSummary(it) } },
            trailing = { DropdownValueText(value) },
            onClick = { anchor.open { expanded = true } },
        )
        return
    }
    if (style == ApkUiStyle.MOCHI) {
        val items = options.mapIndexed { index, label ->
            MochiItem(
                label = label,
                checked = index == selectedIndex,
            )
        }.toImmutableList()
        MochiListRow(
            title = title,
            modifier = modifier,
            subtitle = summary,
            leading = sizedLeading,
            leadingStyle = MochiListLeadingStyle.Tile,
            trailing = {
                MochiDropdown(
                    expanded = expanded,
                    onExpandedChange = { expanded = it },
                    items = items,
                    selectedIndex = selectedIndex,
                    onItemClick = { if (it != selectedIndex) onSelect(it) },
                    buttonPadding = PaddingValues(0.dp),
                    buttonCornerRadius = 12.dp,
                ) {
                    ApkUiKitText(
                        text = value,
                        role = ApkUiTextRole.ActionLabel,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            },
            onClick = { expanded = true },
        )
        return
    }
    Box(modifier) {
        ListRow(
            leading = leadingSlot,
            leadingSize = leadingSize,
            headline = { RowTitle(title) },
            supporting = summary?.let { { RowSummary(it) } },
            trailing = {
                // Anchored to the trailing value so the menu opens where the user is looking.
                DropdownValueAnchor(
                    value = value,
                    options = options,
                    selectedIndex = selectedIndex,
                    expanded = expanded,
                    onExpandedChange = { expanded = it },
                    onSelect = onSelect,
                )
            },
            onClick = { expanded = true },
        )
    }
}

internal fun validateDropdownState(optionCount: Int, selectedIndex: Int) {
    require(optionCount > 0) { "options must not be empty" }
    require(selectedIndex in 0 until optionCount) { "selectedIndex must be within options.indices" }
}

@Composable
private fun DropdownValueText(value: String) {
    ApkUiKitText(
        text = value,
        role = ApkUiTextRole.ActionLabel,
        color = MaterialTheme.colorScheme.primary,
        textAlign = TextAlign.End,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.widthIn(max = 150.dp),
    )
}

@Composable
private fun DropdownValueAnchor(
    value: String,
    options: List<String>,
    selectedIndex: Int,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onSelect: (Int) -> Unit,
) {
    Box {
        Text(
            text = value,
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.End,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.widthIn(max = 150.dp),
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { onExpandedChange(false) },
            shape = styleShapeTile(LocalApkUiStyle.current),
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            options.forEachIndexed { index, label ->
                val selected = index == selectedIndex
                DropdownMenuItem(
                    text = {
                        Text(
                            text = label,
                            color = if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                        )
                    },
                    onClick = {
                        onExpandedChange(false)
                        if (!selected) onSelect(index)
                    },
                    leadingIcon = if (selected) {
                        {
                            Icon(
                                painterResource(R.drawable.ic_check),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    } else {
                        null
                    },
                    modifier = Modifier.widthIn(min = 180.dp),
                )
            }
        }
    }
}

/** Picks a high-contrast selection dot for both light and dark seed colours. */
internal fun keySwatchIndicatorColor(color: Color): Color =
    if (color.luminance() > 0.5f) Color.Black.copy(alpha = 0.88f) else Color.White.copy(alpha = 0.9f)

/** A seed colour swatch with a selection ring. */
@Composable
fun KeyColorSwatch(
    option: KeyColor,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
) {
    val resolvedDescription = contentDescription
        ?: if (option.labelRes != 0) stringResource(option.labelRes) else option.label
    val ring = if (selected) MaterialTheme.colorScheme.onSurface else Color.Transparent
    Box(
        modifier
        .size(44.dp)
        .semantics {
            role = Role.RadioButton
            this.selected = selected
            this.contentDescription = resolvedDescription
        }
        .border(2.dp, ring, CircleShape)
            .padding(4.dp)
            .clip(CircleShape)
            .background(option.color)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) {
            Box(
                Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(keySwatchIndicatorColor(option.color)),
            )
        }
    }
}
