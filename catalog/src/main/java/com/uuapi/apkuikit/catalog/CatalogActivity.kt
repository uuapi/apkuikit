package com.uuapi.apkuikit.catalog

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.uuapi.apkuikit.ApkUiKit
import com.uuapi.apkuikit.theme.ApkUiKitTheme
import com.uuapi.apkuikit.theme.LocalAppDark

/**
 * Standalone material picker that a host app can launch without writing any Compose code:
 *
 *     startActivity(ApkUiCatalogActivity.intent(context))
 *     startActivity(ApkUiCatalogActivity.intent(context, category = "界面框架"))
 *
 * It initializes ApkUiKit itself and wraps the screen in the default ApkUiKitTheme.
 */
class ApkUiCatalogActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        ApkUiKit.initialize()
        val category = intent?.getStringExtra(EXTRA_CATEGORY)
        setContent {
            ApkUiKitTheme {
                val dark = LocalAppDark.current
                val view = LocalView.current
                SideEffect {
                    WindowCompat.getInsetsController(window, view).apply {
                        isAppearanceLightStatusBars = !dark
                        isAppearanceLightNavigationBars = !dark
                    }
                }
                ApkUiCatalogScreen(
                    initialCategory = category,
                    onBack = { finish() },
                )
            }
        }
    }

    companion object {
        const val EXTRA_CATEGORY = "com.uuapi.apkuikit.catalog.extra.CATEGORY"

        /** Build an intent for the standalone picker, optionally opening a category. */
        fun intent(context: Context, category: String? = null): Intent =
            Intent(context, ApkUiCatalogActivity::class.java).apply {
                if (category != null) putExtra(EXTRA_CATEGORY, category)
            }
    }
}
