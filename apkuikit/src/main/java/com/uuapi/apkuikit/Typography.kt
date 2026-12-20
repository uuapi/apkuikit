package com.uuapi.apkuikit

import androidx.compose.foundation.text.BasicText
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text as CouiText
import com.itos.coui.text.rememberCouiTextStyle
import com.itos.coui.theme.CouiTheme
import com.uuapi.apkuikit.theme.LocalApkUiStyle
import com.uuapi.apkuikit.theme.ApkUiStyle
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.theme.MiuixTheme
import ui.feice.mochi.basic.Text as MochiText
import ui.feice.mochi.theme.MochiTheme as MochiDesignTheme

/** Semantic text roles used by shared components so each skin can supply its own type ramp. */
enum class ApkUiTextRole {
    PageTitle,
    PageSubtitle,
    SectionHeader,
    Note,
    Pill,
    StatusTag,
    EmptyTitle,
    EmptyDescription,
    SheetTitle,
    ActionLabel,
    ActionDescription,
    GuideTitle,
    GuideBody,
    GridLabel,
    ChartValue,
    ChartLabel,
    NavLabel,
}

internal fun ApkUiTextRole.couiKind(): CouiTextKind = when (this) {
    ApkUiTextRole.PageTitle -> CouiTextKind.TopBar
    ApkUiTextRole.PageSubtitle -> CouiTextKind.GroupFooter
    ApkUiTextRole.SectionHeader -> CouiTextKind.GroupTitle
    ApkUiTextRole.Note -> CouiTextKind.GroupFooter
    ApkUiTextRole.Pill, ApkUiTextRole.StatusTag -> CouiTextKind.ItemSummary
    ApkUiTextRole.EmptyTitle -> CouiTextKind.HomeTitle
    ApkUiTextRole.EmptyDescription -> CouiTextKind.GroupFooter
    ApkUiTextRole.SheetTitle -> CouiTextKind.SheetTitle
    ApkUiTextRole.ActionLabel -> CouiTextKind.ItemTitle
    ApkUiTextRole.ActionDescription -> CouiTextKind.ItemSummary
    ApkUiTextRole.GuideTitle -> CouiTextKind.HomeTitle
    ApkUiTextRole.GuideBody -> CouiTextKind.GroupFooter
    ApkUiTextRole.GridLabel -> CouiTextKind.ItemTitle
    ApkUiTextRole.ChartValue -> CouiTextKind.ItemValue
    ApkUiTextRole.ChartLabel -> CouiTextKind.GroupFooter
    ApkUiTextRole.NavLabel -> CouiTextKind.ItemSummary
}

@Composable
internal fun ApkUiTextRole.miuixStyle(): TextStyle = with(MiuixTheme.textStyles) {
    when (this@miuixStyle) {
        ApkUiTextRole.PageTitle -> title1
        ApkUiTextRole.PageSubtitle -> footnote1
        ApkUiTextRole.SectionHeader -> title4
        ApkUiTextRole.Note -> footnote1
        ApkUiTextRole.Pill, ApkUiTextRole.StatusTag -> footnote2
        ApkUiTextRole.EmptyTitle -> title3
        ApkUiTextRole.EmptyDescription -> body2
        ApkUiTextRole.SheetTitle -> title3
        ApkUiTextRole.ActionLabel -> body1
        ApkUiTextRole.ActionDescription -> footnote1
        ApkUiTextRole.GuideTitle -> title2
        ApkUiTextRole.GuideBody -> body2
        ApkUiTextRole.GridLabel -> title4
        ApkUiTextRole.ChartValue -> title4
        ApkUiTextRole.ChartLabel -> footnote1
        ApkUiTextRole.NavLabel -> footnote2
    }
}

@Composable
internal fun ApkUiTextRole.mochiStyle(): TextStyle = with(MochiDesignTheme.textStyles) {
    when (this@mochiStyle) {
        ApkUiTextRole.PageTitle -> titleLarge
        ApkUiTextRole.PageSubtitle -> labelSmall
        ApkUiTextRole.SectionHeader -> labelLarge
        ApkUiTextRole.Note -> bodySmall
        ApkUiTextRole.Pill, ApkUiTextRole.StatusTag -> labelSmall
        ApkUiTextRole.EmptyTitle -> titleMedium
        ApkUiTextRole.EmptyDescription -> bodyMedium
        ApkUiTextRole.SheetTitle -> titleMedium
        ApkUiTextRole.ActionLabel -> labelLarge
        ApkUiTextRole.ActionDescription -> labelSmall
        ApkUiTextRole.GuideTitle -> headlineSmall
        ApkUiTextRole.GuideBody -> bodyMedium
        ApkUiTextRole.GridLabel -> labelLarge
        ApkUiTextRole.ChartValue -> titleMedium
        ApkUiTextRole.ChartLabel -> bodySmall
        ApkUiTextRole.NavLabel -> labelSmall
    }
}

@Composable
internal fun ApkUiTextRole.materialStyle(): TextStyle = with(MaterialTheme.typography) {
    when (this@materialStyle) {
        ApkUiTextRole.PageTitle -> titleLarge
        ApkUiTextRole.PageSubtitle -> labelSmall
        ApkUiTextRole.SectionHeader -> labelLarge
        ApkUiTextRole.Note -> bodySmall
        ApkUiTextRole.Pill, ApkUiTextRole.StatusTag -> labelSmall
        ApkUiTextRole.EmptyTitle -> titleMedium
        ApkUiTextRole.EmptyDescription -> bodyMedium
        ApkUiTextRole.SheetTitle -> titleMedium
        ApkUiTextRole.ActionLabel -> labelLarge
        ApkUiTextRole.ActionDescription -> labelSmall
        ApkUiTextRole.GuideTitle -> headlineSmall
        ApkUiTextRole.GuideBody -> bodyMedium
        ApkUiTextRole.GridLabel -> labelLarge
        ApkUiTextRole.ChartValue -> titleMedium
        ApkUiTextRole.ChartLabel -> bodySmall
        ApkUiTextRole.NavLabel -> labelSmall
    }
}

/**
 * Shared text primitive that resolves [role] through the active design language: real COUI
 * `CouiText` kinds, Miuix `TextStyles`, Mochi `TextStyles` or Material
 * typography. Pass `Color.Unspecified` to inherit the skin-aware content colour.
 */
@Composable
fun ApkUiKitText(
    text: String,
    role: ApkUiTextRole,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontWeight: FontWeight? = null,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
) {
    when (LocalApkUiStyle.current) {
        ApkUiStyle.COUI -> {
            val kind = role.couiKind()
            if (fontWeight == null) {
                // Use the real COUI renderer whenever its supported parameters are enough.
                CouiText(
                    text = text,
                    kind = kind,
                    modifier = modifier,
                    color = color,
                    textAlign = textAlign,
                    maxLines = maxLines,
                    overflow = overflow,
                )
            } else {
                // COUI Text has no fontWeight parameter; merge the caller's weight into the
                // measured COUI style and render with BasicText only for that case.
                val base = rememberCouiTextStyle(kind)
                BasicText(
                    text = text,
                    modifier = modifier,
                    style = base.copy(
                        color = color.takeOrElse { CouiTheme.contentColor },
                        fontWeight = fontWeight,
                        textAlign = textAlign ?: base.textAlign,
                    ),
                    maxLines = maxLines,
                    overflow = overflow,
                )
            }
        }
        ApkUiStyle.MIUIX -> MiuixText(
            text = text,
            modifier = modifier,
            color = color,
            fontWeight = fontWeight,
            textAlign = textAlign,
            overflow = overflow,
            maxLines = maxLines,
            style = role.miuixStyle(),
        )
        ApkUiStyle.MOCHI -> {
            val base = role.mochiStyle()
            val style = if (fontWeight != null || textAlign != null) {
                base.copy(
                    fontWeight = fontWeight ?: base.fontWeight,
                    textAlign = textAlign ?: base.textAlign,
                )
            } else {
                base
            }
            MochiText(
                text = text,
                modifier = modifier,
                color = color,
                style = style,
                maxLines = maxLines,
                overflow = overflow,
            )
        }
        ApkUiStyle.MATERIAL -> Text(
            text = text,
            modifier = modifier,
            color = color,
            fontWeight = fontWeight,
            textAlign = textAlign,
            overflow = overflow,
            maxLines = maxLines,
            style = role.materialStyle(),
        )
    }
}

/**
 * Skin-styled single text node for animated counters such as [MorphDigits]. Preserves the
 * caller's size/weight while picking up the active skin's text renderer.
 */
@Composable
internal fun ApkUiKitStyledText(
    text: String,
    style: TextStyle,
    color: Color,
    maxLines: Int = 1,
) {
    when (LocalApkUiStyle.current) {
        ApkUiStyle.COUI -> BasicText(
            text = text,
            style = rememberCouiTextStyle(CouiTextKind.ItemValue).merge(style).copy(color = color),
            maxLines = maxLines,
        )
        ApkUiStyle.MIUIX -> MiuixText(
            text = text,
            color = color,
            maxLines = maxLines,
            style = MiuixTheme.textStyles.title4.merge(style),
        )
        ApkUiStyle.MOCHI -> MochiText(
            text = text,
            color = color,
            maxLines = maxLines,
            style = MochiDesignTheme.textStyles.titleMedium.merge(style),
        )
        ApkUiStyle.MATERIAL -> Text(
            text = text,
            style = style,
            color = color,
            maxLines = maxLines,
        )
    }
}
