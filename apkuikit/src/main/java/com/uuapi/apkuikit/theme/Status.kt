package com.uuapi.apkuikit.theme

import androidx.annotation.StringRes
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.uuapi.apkuikit.R

/** Semantic result levels shown by status tags, icons and charts. */
enum class StatusLevel { OK, WARN, FAIL, UNKNOWN, INFO }

/** Check results keep their meaning under any wallpaper colour, so they are not themed. */
@Immutable
data class StatusColors(
    val ok: Color = Color(0xFF15803D),
    val warn: Color = Color(0xFFB45309),
    val fail: Color = Color(0xFFB91C1C),
    val neutral: Color = Color(0xFF64748B),
)

val DefaultStatusLight = StatusColors()
val DefaultStatusDark = StatusColors(
    ok = Color(0xFF4ADE80),
    warn = Color(0xFFFBBF24),
    fail = Color(0xFFF87171),
    neutral = Color(0xFF9CA3AF),
)

val LocalStatusColors = staticCompositionLocalOf { DefaultStatusLight }

/** The resolved light/dark decision (may be forced by [ColorMode]); surfaces read this, not the system. */
val LocalAppDark = staticCompositionLocalOf { false }

@Composable
@ReadOnlyComposable
fun isAppDarkTheme(): Boolean = LocalAppDark.current

@Composable
fun statusColor(level: StatusLevel): Color {
    val colors = LocalStatusColors.current
    return when (level) {
        StatusLevel.OK -> colors.ok
        StatusLevel.WARN -> colors.warn
        StatusLevel.FAIL -> colors.fail
        else -> colors.neutral
    }
}

/** Short Chinese label kept for source compatibility; prefer [statusLabelRes] for UI. */
fun statusLabel(level: StatusLevel): String = when (level) {
    StatusLevel.OK -> "正常"
    StatusLevel.WARN -> "注意"
    StatusLevel.FAIL -> "异常"
    StatusLevel.UNKNOWN -> "无法检测"
    StatusLevel.INFO -> "说明"
}

/** Localizable resource for a status level. */
@StringRes
fun statusLabelRes(level: StatusLevel): Int = when (level) {
    StatusLevel.OK -> R.string.apkuikit_status_ok
    StatusLevel.WARN -> R.string.apkuikit_status_warn
    StatusLevel.FAIL -> R.string.apkuikit_status_fail
    StatusLevel.UNKNOWN -> R.string.apkuikit_status_unknown
    StatusLevel.INFO -> R.string.apkuikit_status_info
}

/** Theme-aware accent for a status tag: INFO follows primary, others use the semantic colour. */
@Composable
fun statusTagAccent(level: StatusLevel): Color =
    if (level == StatusLevel.INFO) androidx.compose.material3.MaterialTheme.colorScheme.primary else statusColor(level)
