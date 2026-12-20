package com.uuapi.apkuikit

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.isUnspecified
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.itos.coui.button.Button as CouiButton
import com.itos.coui.button.CouiButtonStyle
import com.itos.coui.icon.Icon as CouiIcon
import com.itos.coui.layout.Item as CouiItem
import com.itos.coui.radiobutton.RadioButton as CouiRadioButton
import com.itos.coui.switch.Switch as CouiSwitch
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.Text as CouiText
import com.uuapi.apkuikit.R
import com.uuapi.apkuikit.theme.LocalApkUiStyle
import com.uuapi.apkuikit.theme.ApkUiStyle
import com.uuapi.apkuikit.theme.folkPressScale
import top.yukonga.miuix.kmp.basic.BasicComponent as MiuixBasicComponent
import top.yukonga.miuix.kmp.basic.Button as MiuixButton
import top.yukonga.miuix.kmp.basic.ButtonDefaults as MiuixButtonDefaults
import top.yukonga.miuix.kmp.basic.Icon as MiuixIcon
import top.yukonga.miuix.kmp.basic.RadioButton as MiuixRadioButton
import top.yukonga.miuix.kmp.basic.Switch as MiuixSwitch
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.theme.MiuixTheme
import ui.feice.mochi.basic.MochiButton
import ui.feice.mochi.basic.MochiButtonStyle
import ui.feice.mochi.basic.MochiSwitch
import ui.feice.mochi.basic.Text as MochiText
import ui.feice.mochi.theme.LocalContentColor as MochiContentColor
import ui.feice.mochi.theme.MochiTheme as MochiDesignTheme
import ui.feice.mochi.theme.MochiIcon

/**
 * Bridging layer between the five design languages:
 *  - COUI    : real COUI-Kit components (CouiItem, CouiSwitch, CouiButton, CouiText, CouiIcon).
 *  - MIUIX   : real Miuix components (BasicComponent, Switch, Button, RadioButton, Text, Icon).
 *  - MOCHI   : real Mochi theme/components (iOS 26 liquid glass, spring buttons and switches).
 *  - MATERIAL: stock Material 3 controls styled by [com.uuapi.apkuikit.theme.ApkUiKitTheme].
 */

private fun ApkUiStyle.isMochiFamily(): Boolean = this == ApkUiStyle.MOCHI

/** List headline text per skin. */
@Composable
fun RowTitle(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
) {
    when (LocalApkUiStyle.current) {
        ApkUiStyle.COUI -> CouiText(
            modifier = modifier,
            text = text,
            kind = CouiTextKind.ItemTitle,
            color = color,
            maxLines = maxLines,
            overflow = overflow,
        )
        ApkUiStyle.MIUIX -> MiuixText(
            text = text,
            modifier = modifier,
            color = color,
            maxLines = maxLines,
            overflow = overflow,
            style = MiuixTheme.textStyles.title4,
            fontWeight = FontWeight.Medium,
        )
        ApkUiStyle.MOCHI -> MochiText(
            text = text,
            modifier = modifier,
            color = color,
            maxLines = maxLines,
            overflow = overflow,
            style = MochiDesignTheme.textStyles.titleMedium,
        )
        ApkUiStyle.MATERIAL -> Text(
            text = text,
            modifier = modifier,
            color = color,
            maxLines = maxLines,
            overflow = overflow,
            fontWeight = FontWeight.Medium,
        )
    }
}

/** List supporting text per skin. */
@Composable
fun RowSummary(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    small: Boolean = false,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
) {
    val style = LocalApkUiStyle.current
    val defaultColor = if (style.isMochiFamily()) {
        MochiDesignTheme.colorScheme.onSurfaceVariant
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    val resolved = if (color.isUnspecified) defaultColor else color
    when (style) {
        ApkUiStyle.COUI -> CouiText(
            modifier = modifier,
            text = text,
            kind = CouiTextKind.ItemSummary,
            color = resolved,
            maxLines = maxLines,
            overflow = overflow,
        )
        ApkUiStyle.MIUIX -> MiuixText(
            text = text,
            modifier = modifier,
            color = resolved,
            maxLines = maxLines,
            overflow = overflow,
            style = if (small) MiuixTheme.textStyles.footnote1 else MiuixTheme.textStyles.body2,
        )
        ApkUiStyle.MOCHI -> MochiText(
            text = text,
            modifier = modifier,
            color = resolved,
            maxLines = maxLines,
            overflow = overflow,
            style = if (small) MochiDesignTheme.textStyles.footnote else MochiDesignTheme.textStyles.bodyMedium,
        )
        ApkUiStyle.MATERIAL -> Text(
            text = text,
            modifier = modifier,
            color = resolved,
            maxLines = maxLines,
            overflow = overflow,
            style = if (small) MaterialTheme.typography.bodySmall else LocalTextStyle.current,
        )
    }
}

/**
 * One list row inside a [GroupCard]. COUI renders a real COUI `Item`, MIUIX a real Miuix
 * `BasicComponent`, Mochi skins a springy custom row with Mochi typography, and Material a
 * `ListItem` with press scale + haptics. String-based settings rows live in SettingsRows.kt.
 */
@Composable
fun ListRow(
    headline: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    supporting: (@Composable () -> Unit)? = null,
    leading: (@Composable () -> Unit)? = null,
    leadingSize: Dp = 24.dp,
    overline: (@Composable () -> Unit)? = null,
    trailing: (@Composable (() -> Unit)?)? = null,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
) {
    when (LocalApkUiStyle.current) {
        ApkUiStyle.COUI -> CouiItem(
            modifier = modifier,
            icon = leading,
            iconSize = leadingSize,
            title = {
                Column {
                    overline?.invoke()
                    headline()
                }
            },
            summary = supporting,
            trailing = { trailing?.invoke() },
            onClick = if (enabled) onClick else null,
            enabled = enabled,
        )
        ApkUiStyle.MIUIX -> MiuixBasicComponent(
            modifier = modifier,
            startAction = leading,
            endActions = trailing?.let { trail -> { trail.invoke() } },
            onClick = onClick,
            enabled = enabled,
        ) {
            overline?.invoke()
            headline()
            supporting?.invoke()
        }
        ApkUiStyle.MOCHI -> {
            val interaction = remember { MutableInteractionSource() }
            val haptic = LocalHapticFeedback.current
            val click = if (onClick != null) {
                Modifier
                    .folkPressScale(interaction, enabled)
                    .clickable(
                        interactionSource = interaction,
                        indication = null,
                        enabled = enabled,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onClick()
                        },
                    )
            } else {
                Modifier
            }
            Row(
                modifier = modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .then(click)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (leading != null) {
                    leading()
                    Spacer(Modifier.width(14.dp))
                }
                Column(Modifier.weight(1f)) {
                    overline?.invoke()
                    headline()
                    supporting?.invoke()
                }
                if (trailing != null) {
                    Spacer(Modifier.width(12.dp))
                    trailing.invoke()
                }
            }
        }
        ApkUiStyle.MATERIAL -> {
            val interaction = remember { MutableInteractionSource() }
            val haptic = LocalHapticFeedback.current
            val click = if (onClick != null) {
                Modifier
                    .folkPressScale(interaction, enabled)
                    .clickable(
                        interactionSource = interaction,
                        indication = null,
                        enabled = enabled,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onClick()
                        },
                    )
            } else {
                Modifier
            }
            ListItem(
                modifier = modifier.then(click),
                leadingContent = leading,
                overlineContent = overline,
                supportingContent = supporting,
                trailingContent = trailing,
                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            ) {
                headline()
            }
        }
    }
}

/** Real CouiSwitch / Miuix Switch / Mochi Switch / Material 3 Switch per skin. */
@Composable
fun StyleSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    when (LocalApkUiStyle.current) {
        ApkUiStyle.COUI -> CouiSwitch(
            modifier = modifier,
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
        )
        ApkUiStyle.MIUIX -> MiuixSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = modifier,
            enabled = enabled,
        )
        ApkUiStyle.MOCHI -> MochiSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = modifier,
            enabled = enabled,
        )
        ApkUiStyle.MATERIAL -> Switch(
            modifier = modifier,
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
        )
    }
}

/** Real CouiRadioButton / Miuix RadioButton / Material 3 RadioButton. */
@Composable
fun StyleRadioButton(selected: Boolean, modifier: Modifier = Modifier, enabled: Boolean = true) {
    when (LocalApkUiStyle.current) {
        ApkUiStyle.COUI -> CouiRadioButton(modifier = modifier, selected = selected, enabled = enabled)
        ApkUiStyle.MIUIX -> MiuixRadioButton(
            selected = selected,
            onClick = null,
            modifier = modifier,
            enabled = enabled,
        )
        ApkUiStyle.MOCHI -> MochiStyleRadioButton(
            selected = selected,
            modifier = modifier,
            enabled = enabled,
        )
        ApkUiStyle.MATERIAL -> androidx.compose.material3.RadioButton(
            selected = selected,
            onClick = null,
            enabled = enabled,
            modifier = modifier,
        )
    }
}

/**
 * The card action buttons: COUI Primary/Secondary capsule, real Miuix Button, real Mochi glass
 * button, or Material FilledTonalButton/OutlinedButton. [primary] picks the prominent variant.
 */
@Composable
fun StyleButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    primary: Boolean = false,
    icon: Int? = null,
    loading: Boolean = false,
) {
    val scheme = MaterialTheme.colorScheme
    val loadingLabel = stringResource(R.string.apkuikit_state_loading)
    val guardedClick: () -> Unit = { if (!loading) onClick() }
    val buttonModifier = modifier.semantics {
        if (loading) stateDescription = loadingLabel
    }
    when (LocalApkUiStyle.current) {
        ApkUiStyle.COUI -> CouiButton(
            modifier = buttonModifier,
            onClick = guardedClick,
            enabled = enabled,
            style = if (primary) CouiButtonStyle.Primary else CouiButtonStyle.Secondary,
        ) {
            if (loading) {
                LoadingGlyph(if (primary) scheme.onPrimary else scheme.primary)
                Spacer(Modifier.width(8.dp))
            } else if (icon != null) {
                CouiIcon(painter = painterResource(icon), contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
            }
            CouiText(text = text, kind = CouiTextKind.Button)
        }
        ApkUiStyle.MIUIX -> MiuixButton(
            onClick = guardedClick,
            modifier = buttonModifier,
            enabled = enabled,
            colors = if (primary) {
                MiuixButtonDefaults.buttonColorsPrimary()
            } else {
                MiuixButtonDefaults.buttonColors()
            },
        ) {
            if (loading) {
                LoadingGlyph(if (primary) scheme.onPrimary else scheme.primary)
                Spacer(Modifier.width(8.dp))
            } else if (icon != null) {
                MiuixIcon(
                    painter = painterResource(icon),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
            }
            MiuixText(text = text, style = MiuixTheme.textStyles.button)
        }
        ApkUiStyle.MOCHI -> MochiButton(
            onClick = guardedClick,
            modifier = buttonModifier,
            enabled = enabled,
            style = if (primary) MochiButtonStyle.ProminentGlass else MochiButtonStyle.Glass,
        ) {
            if (loading) {
                LoadingGlyph(MochiContentColor.current)
                Spacer(Modifier.width(8.dp))
            } else if (icon != null) {
                StyleIcon(
                    icon = icon,
                    contentDescription = null,
                    tint = MochiContentColor.current,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
            }
            MochiText(text = text, style = MochiDesignTheme.textStyles.labelLarge)
        }
        ApkUiStyle.MATERIAL -> {
            val content: @Composable RowScope.() -> Unit = {
                if (loading) {
                    LoadingGlyph(if (primary) scheme.onSecondaryContainer else scheme.primary)
                    Spacer(Modifier.width(8.dp))
                } else if (icon != null) {
                    Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                }
                Text(text)
            }
            if (primary) {
                FilledTonalButton(onClick = guardedClick, modifier = buttonModifier, enabled = enabled, content = content)
            } else {
                OutlinedButton(onClick = guardedClick, modifier = buttonModifier, enabled = enabled, content = content)
            }
        }
    }
}

@Composable
private fun LoadingGlyph(color: Color) {
    if (motionEnabled()) {
        CircularProgressIndicator(
            modifier = Modifier.size(16.dp),
            color = color,
            strokeWidth = 2.dp,
        )
    } else {
        // Static arc when motion is disabled, so the spinner does not keep rotating.
        Canvas(Modifier.size(16.dp)) {
            drawArc(
                color = color,
                startAngle = -90f,
                sweepAngle = 250f,
                useCenter = false,
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
            )
        }
    }
}

private fun mochiIconKey(resourceName: String): String {
    val name = resourceName.removePrefix("ic_").replace('_', '-')
    return when (name) {
        "brightness" -> "sun"
        "dashboard" -> "layout-dashboard"
        "apps" -> "grid-2x2"
        "timeline" -> "chart-no-axes-combined"
        "settings" -> "settings"
        "check" -> "check"
        else -> name
    }
}

/**
 * Skin-aware icon: COUI uses CouiIcon, MIUIX uses MiuixIcon, Mochi uses its real symbol renderer
 * with Lucide keys (custom host drawables use a tinted Image fallback), and Material uses Icon.
 * Passing [Color.Unspecified] picks the skin's natural row-icon tint.
 */
@Composable
fun StyleIcon(
    icon: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = Color.Unspecified,
) {
    val style = LocalApkUiStyle.current
    val defaultTint = if (style.isMochiFamily()) {
        MochiDesignTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    val resolved = if (tint.isUnspecified) defaultTint else tint
    when (style) {
        ApkUiStyle.COUI -> CouiIcon(
            painter = painterResource(icon),
            contentDescription = contentDescription,
            tint = resolved,
            modifier = modifier,
        )
        ApkUiStyle.MIUIX -> MiuixIcon(
            painter = painterResource(icon),
            contentDescription = contentDescription,
            tint = resolved,
            modifier = modifier,
        )
        ApkUiStyle.MOCHI -> {
            // LocalResources (not LocalContext.resources) so a configuration change re-resolves.
            val resources = LocalResources.current
            val resourceName = runCatching { resources.getResourceEntryName(icon) }.getOrDefault("")
            val key = mochiIconKey(resourceName)
            MochiIcon(
                key = key,
                contentDescription = contentDescription,
                tint = resolved,
                modifier = modifier,
            ) { fallbackModifier ->
                // Custom host drawables remain supported without falling back to a Material Icon.
                Image(
                    painter = painterResource(icon),
                    contentDescription = contentDescription,
                    colorFilter = ColorFilter.tint(resolved),
                    modifier = fallbackModifier,
                )
            }
        }
        ApkUiStyle.MATERIAL -> Icon(
            painter = painterResource(icon),
            contentDescription = contentDescription,
            tint = resolved,
            modifier = modifier,
        )
    }
}

/**
 * Leading/trailing row icon per skin. Defaults to 24dp; a caller's [modifier] wins when it also
 * sets a size, because outer size modifiers constrain the inner default.
 */
@Composable
fun StyleRowIcon(
    icon: Int,
    modifier: Modifier = Modifier,
    tint: Color = Color.Unspecified,
) {
    StyleIcon(icon = icon, contentDescription = null, tint = tint, modifier = modifier.size(24.dp))
}


/**
 * Mochi has no radio component, so this draws the small radio indicator with the Mochi colour
 * scheme instead of falling back to Material's radio in the Mochi skin.
 */
@Composable
private fun MochiStyleRadioButton(
    selected: Boolean,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val cs = MochiDesignTheme.colorScheme
    val alpha = if (enabled) 1f else 0.38f
    val ring = if (selected) cs.primary else cs.onSurfaceVariant
    Box(
        modifier
            .size(22.dp)
            .semantics {
                role = Role.RadioButton
                this.selected = selected
                if (!enabled) disabled()
            }
            .clip(CircleShape)
            .border(2.dp, ring.copy(alpha = alpha), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) {
            Box(
                Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(cs.primary.copy(alpha = alpha)),
            )
        }
    }
}
