package com.uuapi.apkuikit

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.test.platform.app.InstrumentationRegistry
import com.uuapi.apkuikit.theme.AppearanceSettings
import com.uuapi.apkuikit.theme.ColorMode
import com.uuapi.apkuikit.theme.KeyColors
import com.uuapi.apkuikit.theme.ApkUiKitTheme
import com.uuapi.apkuikit.theme.ApkUiStyle
import org.junit.Rule
import org.junit.Test
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ApkUiSemanticsTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private fun themedContent(
        style: ApkUiStyle = ApkUiStyle.MATERIAL,
        dark: Boolean = false,
        rtl: Boolean = false,
        content: @Composable () -> Unit,
    ) {
        composeTestRule.setContent {
            CompositionLocalProvider(
                LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr,
            ) {
                ApkUiKitTheme(
                    appearance = AppearanceSettings(
                        apkUiStyle = style,
                        colorMode = if (dark) ColorMode.DARK else ColorMode.LIGHT,
                    ),
                    darkTheme = dark,
                    content = content,
                )
            }
        }
    }

    private fun materialContent(content: @Composable () -> Unit) =
        themedContent(style = ApkUiStyle.MATERIAL, content = content)

    @Test
    fun floatingCapsuleBarExposesTabsAndSelection() {
        materialContent {
            FloatingCapsuleBar(
                items = listOf(
                    FloatingNavItem(android.R.drawable.ic_menu_view, "组件"),
                    FloatingNavItem(android.R.drawable.ic_menu_manage, "设置"),
                ),
                selectedIndex = 0,
                onSelect = {},
            )
        }
        composeTestRule.onNodeWithText("组件").assertIsSelected()
        composeTestRule.onNodeWithText("设置").assertExists()
    }

    @Test
    fun keyColorSwatchExposesColorLabelAndSelectedState() {
        // The label comes from string resources, so resolve the expectation the same way instead
        // of assuming the device locale.
        val expected = InstrumentationRegistry.getInstrumentation().targetContext.getString(R.string.apkuikit_key_red)
        materialContent {
            KeyColorSwatch(option = KeyColors.all.first(), selected = true, onClick = {})
        }
        composeTestRule.onNodeWithContentDescription(expected).assertIsSelected()
    }

    @Test
    fun waveChartExposesTrendAndRange() {
        val labels = ChartAccessibilityLabels(
            insufficientSamples = "Not enough",
            rising = "Up",
            falling = "Down",
            steady = "Flat",
            descriptionFormat = { label, value, count, trend -> "$label: $value, $count samples, $trend" },
            rangeFormat = { min, max -> ", range $min–$max" },
        )
        materialContent {
            WaveChart(
                label = "Requests",
                value = "12",
                samples = listOf(1f, 2f, 3f),
                color = MaterialTheme.colorScheme.primary,
                accessibilityLabels = labels,
            )
        }
        composeTestRule
            .onNodeWithContentDescription("Requests: 12, 3 samples, Up, range 1.0–3.0")
            .assertExists()
    }

    @Test
    fun rtlDarkFloatingBarKeepsSelectionSemantics() {
        themedContent(dark = true, rtl = true) {
            FloatingCapsuleBar(
                items = listOf(
                    FloatingNavItem(android.R.drawable.ic_menu_view, "组件"),
                    FloatingNavItem(android.R.drawable.ic_menu_manage, "设置"),
                ),
                selectedIndex = 1,
                onSelect = {},
            )
        }
        composeTestRule.onNodeWithText("设置").assertIsSelected()
        composeTestRule.onNodeWithText("组件").assertExists()
    }

    @Test
    fun miuixDropdownShowsCallerProvidedValue() {
        themedContent(ApkUiStyle.MIUIX) {
            FolkDropdownRow(
                title = "皮肤",
                value = "自定义当前值",
                options = listOf("选项 A", "选项 B"),
                selectedIndex = 0,
                onSelect = {},
            )
        }
        composeTestRule.onNodeWithText("自定义当前值").assertExists()
    }
}
