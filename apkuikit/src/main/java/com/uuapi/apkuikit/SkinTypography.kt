package com.uuapi.apkuikit

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.rememberCouiTextStyle
import com.uuapi.apkuikit.theme.LocalApkUiStyle
import com.uuapi.apkuikit.theme.ApkUiStyle
import top.yukonga.miuix.kmp.theme.MiuixTheme
import ui.feice.mochi.theme.MochiTheme as MochiDesignTheme

/** Resolves any [ApkUiTextRole] to the active skin's [TextStyle] without drawing text. */
@Composable
fun apkUiKitTextStyle(role: ApkUiTextRole): TextStyle = when (LocalApkUiStyle.current) {
    ApkUiStyle.COUI -> rememberCouiTextStyle(role.couiKind())
    ApkUiStyle.MIUIX -> role.miuixStyle()
    ApkUiStyle.MOCHI -> role.mochiStyle()
    ApkUiStyle.MATERIAL -> role.materialStyle()
}

/**
 * Body text style used by editable/value fields so input text uses the same font ramp as the
 * surrounding skin instead of stock Material typography.
 */
@Composable
fun skinInputTextStyle(): TextStyle = when (LocalApkUiStyle.current) {
    ApkUiStyle.COUI -> rememberCouiTextStyle(CouiTextKind.ItemTitle)
    ApkUiStyle.MIUIX -> MiuixTheme.textStyles.body1
    ApkUiStyle.MOCHI -> MochiDesignTheme.textStyles.bodyLarge
    ApkUiStyle.MATERIAL -> MaterialTheme.typography.bodyLarge
}

/** Secondary style for field labels, placeholders, helper/error text and counters. */
@Composable
fun skinCaptionTextStyle(): TextStyle = when (LocalApkUiStyle.current) {
    ApkUiStyle.COUI -> rememberCouiTextStyle(CouiTextKind.ItemSummary)
    ApkUiStyle.MIUIX -> MiuixTheme.textStyles.footnote1
    ApkUiStyle.MOCHI -> MochiDesignTheme.textStyles.bodySmall
    ApkUiStyle.MATERIAL -> MaterialTheme.typography.bodySmall
}
