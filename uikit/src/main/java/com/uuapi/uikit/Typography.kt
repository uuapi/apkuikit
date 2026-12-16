package com.uuapi.uikit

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
import com.uuapi.uikit.theme.LocalUiStyle
import com.uuapi.uikit.theme.UiStyle
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.theme.MiuixTheme
import ui.feice.mochi.basic.Text as MochiText
import ui.feice.mochi.theme.MochiTheme as MochiDesignTheme

/** Semantic text roles used by shared components so each skin can supply its own type ramp. */
enum class UiTextRole {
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

private fun UiTextRole.couiKind(): CouiTextKind = when (this) {
    UiTextRole.PageTitle -> CouiTextKind.TopBar
    UiTextRole.PageSubtitle -> CouiTextKind.GroupFooter
    UiTextRole.SectionHeader -> CouiTextKind.GroupTitle
    UiTextRole.Note -> CouiTextKind.GroupFooter
    UiTextRole.Pill, UiTextRole.StatusTag -> CouiTextKind.ItemSummary
    UiTextRole.EmptyTitle -> CouiTextKind.HomeTitle
    UiTextRole.EmptyDescription -> CouiTextKind.GroupFooter
    UiTextRole.SheetTitle -> CouiTextKind.SheetTitle
    UiTextRole.ActionLabel -> CouiTextKind.ItemTitle
    UiTextRole.ActionDescription -> CouiTextKind.ItemSummary
    UiTextRole.GuideTitle -> CouiTextKind.HomeTitle
    UiTextRole.GuideBody -> CouiTextKind.GroupFooter
    UiTextRole.GridLabel -> CouiTextKind.ItemTitle
    UiTextRole.ChartValue -> CouiTextKind.ItemValue
    UiTextRole.ChartLabel -> CouiTextKind.GroupFooter
    UiTextRole.NavLabel -> CouiTextKind.ItemSummary
}

@Composable
private fun UiTextRole.miuixStyle(): TextStyle = with(MiuixTheme.textStyles) {
    when (this@miuixStyle) {
        UiTextRole.PageTitle -> title1
        UiTextRole.PageSubtitle -> footnote1
        UiTextRole.SectionHeader -> title4
        UiTextRole.Note -> footnote1
        UiTextRole.Pill, UiTextRole.StatusTag -> footnote2
        UiTextRole.EmptyTitle -> title3
        UiTextRole.EmptyDescription -> body2
        UiTextRole.SheetTitle -> title3
        UiTextRole.ActionLabel -> body1
        UiTextRole.ActionDescription -> footnote1
        UiTextRole.GuideTitle -> title2
        UiTextRole.GuideBody -> body2
        UiTextRole.GridLabel -> title4
        UiTextRole.ChartValue -> title4
        UiTextRole.ChartLabel -> footnote1
        UiTextRole.NavLabel -> footnote2
    }
}

@Composable
private fun UiTextRole.mochiStyle(): TextStyle = with(MochiDesignTheme.textStyles) {
    when (this@mochiStyle) {
        UiTextRole.PageTitle -> titleLarge
        UiTextRole.PageSubtitle -> labelSmall
        UiTextRole.SectionHeader -> labelLarge
        UiTextRole.Note -> bodySmall
        UiTextRole.Pill, UiTextRole.StatusTag -> labelSmall
        UiTextRole.EmptyTitle -> titleMedium
        UiTextRole.EmptyDescription -> bodyMedium
        UiTextRole.SheetTitle -> titleMedium
        UiTextRole.ActionLabel -> labelLarge
        UiTextRole.ActionDescription -> labelSmall
        UiTextRole.GuideTitle -> headlineSmall
        UiTextRole.GuideBody -> bodyMedium
        UiTextRole.GridLabel -> labelLarge
        UiTextRole.ChartValue -> titleMedium
        UiTextRole.ChartLabel -> bodySmall
        UiTextRole.NavLabel -> labelSmall
    }
}

@Composable
private fun UiTextRole.materialStyle(): TextStyle = with(MaterialTheme.typography) {
    when (this@materialStyle) {
        UiTextRole.PageTitle -> titleLarge
        UiTextRole.PageSubtitle -> labelSmall
        UiTextRole.SectionHeader -> labelLarge
        UiTextRole.Note -> bodySmall
        UiTextRole.Pill, UiTextRole.StatusTag -> labelSmall
        UiTextRole.EmptyTitle -> titleMedium
        UiTextRole.EmptyDescription -> bodyMedium
        UiTextRole.SheetTitle -> titleMedium
        UiTextRole.ActionLabel -> labelLarge
        UiTextRole.ActionDescription -> labelSmall
        UiTextRole.GuideTitle -> headlineSmall
        UiTextRole.GuideBody -> bodyMedium
        UiTextRole.GridLabel -> labelLarge
        UiTextRole.ChartValue -> titleMedium
        UiTextRole.ChartLabel -> bodySmall
        UiTextRole.NavLabel -> labelSmall
    }
}

/**
 * Shared text primitive that resolves [role] through the active design language: real COUI
 * `CouiText` kinds, Miuix `TextStyles`, Mochi `TextStyles` (including Nothing) or Material
 * typography. Pass `Color.Unspecified` to inherit the skin-aware content colour.
 */
@Composable
fun UiKitText(
    text: String,
    role: UiTextRole,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontWeight: FontWeight? = null,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
) {
    when (LocalUiStyle.current) {
        UiStyle.COUI -> {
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
        UiStyle.MIUIX -> MiuixText(
            text = text,
            modifier = modifier,
            color = color,
            fontWeight = fontWeight,
            textAlign = textAlign,
            overflow = overflow,
            maxLines = maxLines,
            style = role.miuixStyle(),
        )
        UiStyle.MOCHI, UiStyle.NOTHING -> {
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
        UiStyle.MATERIAL -> Text(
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
internal fun UiKitStyledText(
    text: String,
    style: TextStyle,
    color: Color,
    maxLines: Int = 1,
) {
    when (LocalUiStyle.current) {
        UiStyle.COUI -> BasicText(
            text = text,
            style = rememberCouiTextStyle(CouiTextKind.ItemValue).merge(style).copy(color = color),
            maxLines = maxLines,
        )
        UiStyle.MIUIX -> MiuixText(
            text = text,
            color = color,
            maxLines = maxLines,
            style = MiuixTheme.textStyles.title4.merge(style),
        )
        UiStyle.MOCHI, UiStyle.NOTHING -> MochiText(
            text = text,
            color = color,
            maxLines = maxLines,
            style = MochiDesignTheme.textStyles.titleMedium.merge(style),
        )
        UiStyle.MATERIAL -> Text(
            text = text,
            style = style,
            color = color,
            maxLines = maxLines,
        )
    }
}
