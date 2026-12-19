package com.uuapi.uikit

import android.animation.ValueAnimator
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode

/**
 * Global motion switch for every UiKit animation (skeleton shimmer, toast springs, segmented
 * indicator, motion backgrounds, etc.). Follows the system "Remove animations" setting by
 * default; hosts can override it with `CompositionLocalProvider(LocalMotionEnabled provides false)`.
 */
val LocalMotionEnabled = compositionLocalOf { true }

/** Reads whether system animator duration scale is non-zero. Preview always assumes enabled. */
@Composable
fun rememberSystemMotionEnabled(): Boolean {
    if (LocalInspectionMode.current) return true
    val context = LocalContext.current
    return remember(context) {
        val scale = runCatching {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
        }.getOrDefault(1f)
        scale != 0f && ValueAnimator.areAnimatorsEnabled()
    }
}

/** True when animations should run, combining the system setting with a local override. */
@Composable
fun motionEnabled(override: Boolean? = null): Boolean =
    override ?: (LocalMotionEnabled.current && rememberSystemMotionEnabled())

/** Scales a duration to zero when motion is disabled so callers can keep one timing table. */
@Composable
fun motionDuration(millis: Int, override: Boolean? = null): Int =
    if (motionEnabled(override)) millis else 0
