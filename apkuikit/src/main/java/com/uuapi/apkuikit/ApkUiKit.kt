package com.uuapi.apkuikit

import com.itos.coui.material3.CouiMaterial3Style
import com.itos.coui.theme.Coui

/**
 * Library bootstrap. COUI-Kit must be initialised before any Compose UI is created; call this
 * from `Application.onCreate()`. The call is idempotent, so a repeated call is harmless. A first
 * call that throws leaves the library uninitialised and the call retryable.
 */
object ApkUiKit {
    @Volatile
    private var couiInitialized = false

    @JvmStatic
    fun initialize() {
        if (couiInitialized) return
        synchronized(this) {
            if (!couiInitialized) {
                // Let failures surface on the first call and stay retryable instead of silently
                // marking COUI as ready and crashing later inside a COUI control.
                Coui.initialize(defaultStyle = CouiMaterial3Style())
                couiInitialized = true
            }
        }
    }
}
