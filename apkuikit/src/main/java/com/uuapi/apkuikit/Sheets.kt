package com.uuapi.apkuikit

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.itos.coui.sheet.BottomSheet as CouiBottomSheet
import com.uuapi.apkuikit.theme.ApkUiStyle
import com.uuapi.apkuikit.theme.LocalApkUiStyle
import com.uuapi.apkuikit.theme.styleDialogShape
import top.yukonga.miuix.kmp.window.WindowBottomSheet
import ui.feice.mochi.basic.MochiSheet
import ui.feice.mochi.basic.MochiSheetHeader
import ui.feice.mochi.basic.MochiSheetScaffold
import ui.feice.mochi.basic.rememberMochiSheetState

/**
 * A general-purpose, skin-aware bottom sheet for arbitrary content.
 *
 * Each skin uses its real sheet host: COUI `CouiBottomSheet`, MIUIX `WindowBottomSheet`,
 * Mochi `MochiSheet` and Material 3 `ModalBottomSheet`. The title is rendered by the native
 * header on native skins and by the kit on Material, so content should start directly with
 * its own rows/fields and does not need to repeat the title.
 *
 * [skipPartiallyExpanded] is honoured by the Material 3 skin; native skins keep their own
 * expand/dismiss behaviour. The sheet is shown while this composable is in composition; call
 * [onDismissRequest] from the parent to remove it when the user swipes/back-dismisses.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StyleBottomSheet(
    title: String,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    skipPartiallyExpanded: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val style = LocalApkUiStyle.current
    when (style) {
        ApkUiStyle.MOCHI -> {
            val sheetState = rememberMochiSheetState()
            LaunchedEffect(Unit) { sheetState.show() }
            MochiSheet(state = sheetState, onDismiss = onDismissRequest) {
                MochiSheetScaffold(header = { MochiSheetHeader(title = title) }) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(modifier)
                            .padding(start = 16.dp, end = 16.dp, bottom = 20.dp),
                        content = content,
                    )
                }
            }
        }
        ApkUiStyle.COUI -> {
            val visible = remember { mutableStateOf(true) }
            CouiBottomSheet(
                visible = visible,
                onDismissRequest = {
                    visible.value = false
                    onDismissRequest()
                },
                titleContent = {
                    ApkUiKitText(
                        text = title,
                        role = ApkUiTextRole.SheetTitle,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
                    )
                },
                content = {
                    // CouiBottomSheet already measures its content inside a vertical scroller;
                    // adding another verticalScroll here crashes with infinite-height constraints.
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(modifier)
                            .padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
                        content = content,
                    )
                },
            )
        }
        ApkUiStyle.MIUIX -> {
            WindowBottomSheet(
                show = true,
                title = title,
                onDismissRequest = onDismissRequest,
                content = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(modifier)
                            .padding(bottom = 12.dp),
                        content = content,
                    )
                },
            )
        }
        ApkUiStyle.MATERIAL -> {
            val sheetState = rememberModalBottomSheetState(
                skipPartiallyExpanded = skipPartiallyExpanded,
            )
            ModalBottomSheet(
                onDismissRequest = onDismissRequest,
                sheetState = sheetState,
                shape = styleDialogShape(style),
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(modifier)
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
                    content()
                }
            }
        }
    }
}
