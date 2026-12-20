package com.uuapi.apkuikit

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.uuapi.apkuikit.theme.LocalApkUiStyle
import com.uuapi.apkuikit.theme.ApkUiStyle
import ui.feice.mochi.list.MochiListLeadingStyle
import ui.feice.mochi.list.MochiListRow

/** Settings row with a leading icon, title/summary and a [StyleSwitch]. */
@Composable
fun SettingsSwitchRow(
    icon: Int,
    title: String,
    summary: String,
    checked: Boolean,
    enabled: Boolean = true,
    onChange: (Boolean) -> Unit,
) {
    val style = LocalApkUiStyle.current
    if (style == ApkUiStyle.MOCHI) {
        // Real Mochi inset-grouped row: iOS-style leading tile + MochiSwitch + native tap haptic.
        MochiListRow(
            title = title,
            subtitle = summary,
            leading = { StyleRowIcon(icon) },
            leadingStyle = MochiListLeadingStyle.Tile,
            trailing = { StyleSwitch(checked = checked, onCheckedChange = onChange, enabled = enabled) },
            onClick = { onChange(!checked) },
            enabled = enabled,
        )
        return
    }
    ListRow(
        leading = { StyleRowIcon(icon) },
        headline = { RowTitle(title) },
        supporting = { RowSummary(summary) },
        trailing = { StyleSwitch(checked = checked, onCheckedChange = onChange, enabled = enabled) },
        onClick = { onChange(!checked) },
        enabled = enabled,
    )
}

/** Tappable settings/action row with optional trailing chevron or open icon. */
@Composable
fun SettingsActionRow(
    icon: Int,
    title: String,
    summary: String,
    enabled: Boolean = true,
    trailingIcon: Int? = null,
    onClick: () -> Unit,
) {
    val style = LocalApkUiStyle.current
    if (style == ApkUiStyle.MOCHI) {
        MochiListRow(
            title = title,
            subtitle = summary,
            leading = { StyleRowIcon(icon) },
            leadingStyle = MochiListLeadingStyle.Tile,
            // Draw the caller's icon; a chevron, an "open" glyph and so on are all meaningful,
            // so Mochi's built-in chevron must not replace whatever was passed in.
            trailing = trailingIcon?.let { { StyleRowIcon(it) } },
            onClick = onClick,
            enabled = enabled,
        )
        return
    }
    val alpha = if (enabled) 1f else 0.38f
    ListRow(
        leading = { StyleRowIcon(icon) },
        headline = { RowTitle(title, color = MaterialTheme.colorScheme.onSurface.copy(alpha = alpha)) },
        supporting = {
            RowSummary(summary, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = alpha))
        },
        trailing = trailingIcon?.let { { StyleRowIcon(it) } },
        onClick = onClick,
        enabled = enabled,
    )
}

/** Small heading used inside a settings page. */
@Composable
fun SettingsSection(text: String, modifier: Modifier = Modifier) {
    SectionHeader(text, modifier)
}

/** Convenience spacer for grouped card spacing. */
val SettingsCardSpacing = Modifier.padding(top = 8.dp)
