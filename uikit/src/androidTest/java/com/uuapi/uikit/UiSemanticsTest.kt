package com.uuapi.uikit

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import com.uuapi.uikit.theme.AppearanceSettings
import com.uuapi.uikit.theme.ColorMode
import com.uuapi.uikit.theme.KeyColors
import com.uuapi.uikit.theme.UiKitTheme
import com.uuapi.uikit.theme.UiStyle
import org.junit.Rule
import org.junit.Test
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class UiSemanticsTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private fun materialContent(content: @Composable () -> Unit) {
        composeTestRule.setContent {
            UiKitTheme(
                appearance = AppearanceSettings(uiStyle = UiStyle.MATERIAL, colorMode = ColorMode.LIGHT),
                darkTheme = false,
                content = content,
            )
        }
    }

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
        materialContent {
            KeyColorSwatch(option = KeyColors.all.first(), selected = true, onClick = {})
        }
        composeTestRule.onNodeWithContentDescription("红").assertIsSelected()
    }

    @Test
    fun waveChartExposesTrendAndRange() {
        materialContent {
            WaveChart(
                label = "请求",
                value = "12",
                samples = listOf(1f, 2f, 3f),
                color = MaterialTheme.colorScheme.primary,
            )
        }
        composeTestRule
            .onNodeWithContentDescription("请求：12，3 个有效采样点，趋势上升，范围 1.0–3.0")
            .assertExists()
    }
}
