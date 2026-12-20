package com.uuapi.apkuikit

import androidx.compose.material3.Text
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.uuapi.apkuikit.motion.AnimatedNumber
import com.uuapi.apkuikit.motion.ClickSparkBox
import com.uuapi.apkuikit.motion.MarqueeText
import com.uuapi.apkuikit.motion.SpotlightCard
import com.uuapi.apkuikit.theme.AppearanceSettings
import com.uuapi.apkuikit.theme.ColorMode
import com.uuapi.apkuikit.theme.ApkUiKitTheme
import com.uuapi.apkuikit.theme.ApkUiStyle
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import androidx.test.ext.junit.runners.AndroidJUnit4

@RunWith(AndroidJUnit4::class)
class MotionSemanticsTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private fun materialContent(content: @androidx.compose.runtime.Composable () -> Unit) {
        composeTestRule.setContent {
            ApkUiKitTheme(
                appearance = AppearanceSettings(
                    apkUiStyle = ApkUiStyle.MATERIAL,
                    colorMode = ColorMode.LIGHT,
                ),
                content = content,
            )
        }
    }

    @Test
    fun clickSparkBoxExposesButtonAction() {
        var clicks = 0
        materialContent {
            ClickSparkBox(onClick = { clicks++ }) {
                Text("Spark")
            }
        }
        composeTestRule.onNodeWithText("Spark").performClick()
        assertEquals(1, clicks)
    }

    @Test
    fun spotlightCardKeepsClickAction() {
        var clicks = 0
        materialContent {
            SpotlightCard(onClick = { clicks++ }) {
                Text("Spotlight")
            }
        }
        composeTestRule.onNodeWithText("Spotlight").performClick()
        assertEquals(1, clicks)
    }

    @Test
    fun animatedNumberReportsFinalValueOnly() {
        materialContent {
            AnimatedNumber(value = 42f, prefix = "共 ", suffix = " 次")
        }
        composeTestRule.onNodeWithContentDescription("共 42 次").assertExists()
    }

    @Test
    fun marqueeExposesFullTextOnceForAccessibility() {
        materialContent {
            MarqueeText("无缝滚动的一段长文案")
        }
        composeTestRule.onNodeWithContentDescription("无缝滚动的一段长文案").assertExists()
    }
}
