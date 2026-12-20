package com.uuapi.apkuikit

import android.animation.ValueAnimator
import android.content.ContentResolver
import android.content.Context
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode

/**
 * Global motion switch for every ApkUiKit animation (skeleton shimmer, toast springs, segmented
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
 * Process-wide observer of the system animator setting. Every call site of
 * [rememberSystemMotionEnabled] shares it, so a screen with dozens of animated components
 * registers one ContentObserver and makes one binder read instead of one per component.
 * Main-thread only: composition, effects and the observer callback all run there.
 */
private object SystemMotionObserver {
    val enabled = mutableStateOf(true)
    private var clients = 0
    private var fresh = false
    private var resolver: ContentResolver? = null
    private var observer: ContentObserver? = null

    /**
     * Current value. With no live observer it reads the setting synchronously without mutating
     * snapshot state during composition; [start] publishes the observed value from an effect.
     */
    fun current(context: Context): Boolean {
        if (!fresh) return readSystemMotionEnabled(context)
        return enabled.value
    }

    fun start(context: Context) {
        if (clients == 0) {
            // The setting may have changed while nobody was observing it.
            enabled.value = readSystemMotionEnabled(context)
            fresh = true
            val created = object : ContentObserver(Handler(Looper.getMainLooper())) {
                override fun onChange(selfChange: Boolean) {
                    enabled.value = readSystemMotionEnabled(context)
                }
            }
            val registered = runCatching {
                context.contentResolver.registerContentObserver(
                    Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE),
                    false,
                    created,
                )
                true
            }.getOrDefault(false)
            observer = if (registered) created else null
            resolver = context.contentResolver
        }
        clients++
    }

    fun stop() {
        clients--
        if (clients <= 0) {
            clients = 0
            // Without an observer the cached value can go stale, so the next reader re-reads.
            fresh = false
            val registered = observer
            val registeredWith = resolver
            if (registered != null && registeredWith != null) {
                runCatching { registeredWith.unregisterContentObserver(registered) }
            }
            observer = null
            resolver = null
        }
    }
}

/**
 * Reads whether system animator duration scale is non-zero and keeps observing changes, so
 * toggling "Remove animations" in system settings updates the UI without recreating it.
 * Preview always assumes enabled.
 */
@Composable
fun rememberSystemMotionEnabled(): Boolean {
    if (LocalInspectionMode.current) return true
    val context = LocalContext.current.applicationContext
    DisposableEffect(Unit) {
        SystemMotionObserver.start(context)
        onDispose { SystemMotionObserver.stop() }
    }
    return SystemMotionObserver.current(context)
}

/** True when animations should run, combining the system setting with a local override. */
@Composable
fun motionEnabled(override: Boolean? = null): Boolean =
    override ?: (LocalMotionEnabled.current && rememberSystemMotionEnabled())

/** Scales a duration to zero when motion is disabled so callers can keep one timing table. */
@Composable
fun motionDuration(millis: Int, override: Boolean? = null): Int =
    if (motionEnabled(override)) millis else 0
