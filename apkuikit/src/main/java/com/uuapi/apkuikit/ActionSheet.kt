package com.uuapi.apkuikit

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.uuapi.apkuikit.theme.LocalApkUiStyle
import com.uuapi.apkuikit.theme.folkPressScale
import com.uuapi.apkuikit.theme.styleDialogShape
import com.uuapi.apkuikit.theme.ApkUiStyle
import com.itos.coui.sheet.BottomSheet as CouiBottomSheet
import top.yukonga.miuix.kmp.window.WindowBottomSheet
import ui.feice.mochi.basic.MochiButton
import ui.feice.mochi.basic.MochiButtonStyle
import ui.feice.mochi.basic.MochiSheet
import ui.feice.mochi.basic.MochiSheetHeader
import ui.feice.mochi.basic.MochiSheetScaffold
import ui.feice.mochi.basic.rememberMochiSheetState

private const val MaxActionsPerRow = 4

/** One large-icon action inside [ActionBottomSheet]. */
data class SheetAction(
    val icon: Int,
    val label: String,
    val description: String? = null,
    val primary: Boolean = false,
    val onClick: () -> Unit,
)

/**
 * A compact action-sheet pattern: a bottom sheet with large tonal icon buttons instead of
 * stacking several text buttons inside a card.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActionBottomSheet(
    title: String,
    actions: List<SheetAction>,
    onDismiss: () -> Unit,
) {
    val style = LocalApkUiStyle.current
    if (style == ApkUiStyle.MOCHI) {
        val sheetState = rememberMochiSheetState()
        LaunchedEffect(Unit) { sheetState.show() }
        MochiSheet(state = sheetState, onDismiss = onDismiss) {
            MochiSheetScaffold(header = { MochiSheetHeader(title = title) }) {
                SheetActionRows(
                    actions = actions,
                    onAction = { action ->
                        sheetState.hide()
                        onDismiss()
                        action.onClick()
                    },
                )
            }
        }
        return
    }
    if (style == ApkUiStyle.COUI) {
        val visible = remember { mutableStateOf(true) }
        CouiBottomSheet(
            visible = visible,
            onDismissRequest = onDismiss,
            titleContent = {
                ApkUiKitText(
                    text = title,
                    role = ApkUiTextRole.SheetTitle,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
                )
            },
            content = {
                SheetActionRows(
                    actions = actions,
                    modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
                    onAction = { action ->
                        visible.value = false
                        onDismiss()
                        action.onClick()
                    },
                )
            },
        )
        return
    }
    if (style == ApkUiStyle.MIUIX) {
        WindowBottomSheet(
            show = true,
            title = title,
            onDismissRequest = onDismiss,
            content = {
                SheetActionRows(
                    actions = actions,
                    modifier = Modifier.fillMaxWidth(),
                    onAction = { action ->
                        onDismiss()
                        action.onClick()
                    },
                )
            },
        )
        return
    }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        shape = styleDialogShape(style),
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 30.dp),
        ) {
            ApkUiKitText(
                text = title,
                role = ApkUiTextRole.SheetTitle,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
            )
            Spacer(Modifier.height(8.dp))
            SheetActionRows(
                actions = actions,
                onAction = { action ->
                    onDismiss()
                    action.onClick()
                },
            )
        }
    }
}

@Composable
private fun SheetActionRows(
    actions: List<SheetAction>,
    onAction: (SheetAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        // Lay actions out four per row; extra actions wrap instead of squeezing every cell.
        actions.chunked(MaxActionsPerRow).forEachIndexed { rowIndex, rowActions ->
            if (rowIndex > 0) Spacer(Modifier.height(12.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                rowActions.forEach { action ->
                    SheetActionCell(
                        action = action,
                        modifier = Modifier.weight(1f),
                        onClick = { onAction(action) },
                    )
                }
                repeat(MaxActionsPerRow - rowActions.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun SheetActionCell(
    action: SheetAction,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val style = LocalApkUiStyle.current
    if (style == ApkUiStyle.MOCHI) {
        MochiButton(
            onClick = onClick,
            modifier = modifier.clip(RoundedCornerShape(18.dp)),
            style = if (action.primary) MochiButtonStyle.Filled else MochiButtonStyle.Tonal,
            cornerRadius = 18.dp,
            contentPadding = PaddingValues(vertical = 8.dp, horizontal = 4.dp),
            minHeight = 112.dp,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                    StyleIcon(
                        icon = action.icon,
                        contentDescription = null,
                        tint = LocalContentColor.current,
                        modifier = Modifier.size(26.dp),
                    )
                }
                Spacer(Modifier.height(6.dp))
                ApkUiKitText(
                    text = action.label,
                    role = ApkUiTextRole.ActionLabel,
                    color = LocalContentColor.current,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!action.description.isNullOrBlank()) {
                    Spacer(Modifier.height(2.dp))
                    ApkUiKitText(
                        text = action.description,
                        role = ApkUiTextRole.ActionDescription,
                        color = LocalContentColor.current.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        return
    }
    val interaction = remember { MutableInteractionSource() }
    val haptic = LocalHapticFeedback.current
    val container = if (action.primary) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.secondaryContainer
    }
    val content = if (action.primary) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSecondaryContainer
    }
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .folkPressScale(interaction)
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                },
            )
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.size(60.dp).clip(CircleShape).background(container),
            contentAlignment = Alignment.Center,
        ) {
            StyleIcon(
                icon = action.icon,
                contentDescription = null,
                tint = content,
                modifier = Modifier.size(26.dp),
            )
        }
        Spacer(Modifier.height(8.dp))
        ApkUiKitText(
            text = action.label,
            role = ApkUiTextRole.ActionLabel,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        if (!action.description.isNullOrBlank()) {
            Spacer(Modifier.height(2.dp))
            ApkUiKitText(
                text = action.description,
                role = ApkUiTextRole.ActionDescription,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
