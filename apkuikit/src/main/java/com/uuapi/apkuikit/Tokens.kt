package com.uuapi.apkuikit

import androidx.compose.ui.unit.dp

/**
 * Shared spacing, sizing and motion tokens used by P0 components. Centralising them keeps
 * visual density consistent across skins and makes future density adjustments a single edit.
 */
object ApkUiTokens {
    object Spacing {
        val xs = 4.dp
        val sm = 8.dp
        val md = 12.dp
        val lg = 16.dp
        val xl = 24.dp
        val xxl = 32.dp
    }

    object Sizes {
        /** Minimum accessible touch target (Material / WCAG guidance). */
        val touchTarget = 48.dp
        val buttonHeight = 40.dp
        val fieldMinHeight = 56.dp
        val checkboxSize = 24.dp
        val stepperVisualSize = 36.dp
        val dialogMaxWidth = 440.dp
        val dialogMaxHeight = 560.dp
    }

    object Radius {
        val sm = 8.dp
        val md = 16.dp
        val lg = 24.dp
        val pill = 50
    }

    object Durations {
        const val fast = 140
        const val medium = 220
        const val slow = 320
        const val skeleton = 1_200
        const val toastDefault = 2_800L
        const val toastMin = 800L
    }
}
