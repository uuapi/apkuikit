package com.uuapi.uikit

import com.itos.coui.material3.CouiMaterial3Style
import com.itos.coui.theme.Coui

/**
 * Library bootstrap. COUI-Kit must be initialised exactly once, before any Compose UI is created;
 * call this from `Application.onCreate()`.
 */
object UiKit {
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
