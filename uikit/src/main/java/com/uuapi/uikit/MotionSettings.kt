package com.uuapi.uikit

import android.animation.ValueAnimator
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode

/**
 * Global motion switch for every UiKit animation (skeleton shimmer, toast springs, segmented
 * indicator, motion backgrounds, etc.). Follows the system "Remove animations" setting by
 * default; hosts can override it with `CompositionLocalProvider(LocalMotionEnabled provides false)`.
 */
val LocalMotionEnabled = compositionLocalOf { true }

private fun readSystemMotionEnabled(context: android.content.Context): Boolean {
    val scale = runCatching {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
    }.getOrDefault(1f)
    return scale != 0f && ValueAnimator.areAnimatorsEnabled()
}

/**
 * Reads whether system animator duration scale is non-zero and keeps observing changes, so
 * toggling "Remove animations" in system settings updates the UI without recreating it.
 * Preview always assumes enabled.
 */
@Composable
fun rememberSystemMotionEnabled(): Boolean {
    if (LocalInspectionMode.current) return true
    val context = LocalContext.current
    var enabled by remember(context) { mutableStateOf(readSystemMotionEnabled(context)) }
    DisposableEffect(context) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                enabled = readSystemMotionEnabled(context)
            }
        }
        val registered = runCatching {
            context.contentResolver.registerContentObserver(
                Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE),
                false,
                observer,
            )
            true
        }.getOrDefault(false)
        onDispose {
            if (registered) {
                runCatching { context.contentResolver.unregisterContentObserver(observer) }
            }
        }
    }
    return enabled
}

/** True when animations should run, combining the system setting with a local override. */
@Composable
fun motionEnabled(override: Boolean? = null): Boolean =
    override ?: (LocalMotionEnabled.current && rememberSystemMotionEnabled())

/** Scales a duration to zero when motion is disabled so callers can keep one timing table. */
@Composable
fun motionDuration(millis: Int, override: Boolean? = null): Int =
    if (motionEnabled(override)) millis else 0
