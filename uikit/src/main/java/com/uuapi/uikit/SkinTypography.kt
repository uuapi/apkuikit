package com.uuapi.uikit

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.rememberCouiTextStyle
import com.uuapi.uikit.theme.LocalUiStyle
import com.uuapi.uikit.theme.UiStyle
import top.yukonga.miuix.kmp.theme.MiuixTheme
import ui.feice.mochi.theme.MochiTheme as MochiDesignTheme

/** Resolves any [UiTextRole] to the active skin's [TextStyle] without drawing text. */
@Composable
fun uiKitTextStyle(role: UiTextRole): TextStyle = when (LocalUiStyle.current) {
    UiStyle.COUI -> rememberCouiTextStyle(role.couiKind())
    UiStyle.MIUIX -> role.miuixStyle()
    UiStyle.MOCHI -> role.mochiStyle()
    UiStyle.MATERIAL -> role.materialStyle()
}

/**
 * Body text style used by editable/value fields so input text uses the same font ramp as the
 * surrounding skin instead of stock Material typography.
 */
@Composable
fun skinInputTextStyle(): TextStyle = when (LocalUiStyle.current) {
    UiStyle.COUI -> rememberCouiTextStyle(CouiTextKind.ItemTitle)
    UiStyle.MIUIX -> MiuixTheme.textStyles.body1
    UiStyle.MOCHI -> MochiDesignTheme.textStyles.bodyLarge
    UiStyle.MATERIAL -> MaterialTheme.typography.bodyLarge
}

/** Secondary style for field labels, placeholders, helper/error text and counters. */
@Composable
fun skinCaptionTextStyle(): TextStyle = when (LocalUiStyle.current) {
    UiStyle.COUI -> rememberCouiTextStyle(CouiTextKind.ItemSummary)
    UiStyle.MIUIX -> MiuixTheme.textStyles.footnote1
    UiStyle.MOCHI -> MochiDesignTheme.textStyles.bodySmall
    UiStyle.MATERIAL -> MaterialTheme.typography.bodySmall
}
