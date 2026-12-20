package com.uuapi.apkuikit

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.uuapi.apkuikit.theme.ApkUiKitTheme
import com.uuapi.apkuikit.theme.ApkUiStyle
import com.uuapi.apkuikit.theme.AppearanceSettings
import com.uuapi.apkuikit.theme.ColorMode
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NewComponentsSemanticsTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private fun materialContent(content: @Composable () -> Unit) {
        composeTestRule.setContent {
            ApkUiKitTheme(
                appearance = AppearanceSettings(
                    apkUiStyle = ApkUiStyle.MATERIAL,
                    colorMode = ColorMode.LIGHT,
                ),
                darkTheme = false,
                content = content,
            )
        }
    }

    @Test
    fun colorSwatchGridExposesHexAndSelectedState() {
        var selected by mutableStateOf(Color(0xFFFF0000))
        materialContent {
            StyleColorSwatchGrid(
                colors = listOf(Color(0xFFFF0000), Color(0xFF0000FF)),
                selectedColor = selected,
                onColorSelected = { selected = it },
            )
        }
        composeTestRule.onNodeWithContentDescription("#FF0000").assertIsSelected()
        composeTestRule.onNodeWithContentDescription("#0000FF").assertExists()
    }

    @Test
    fun styleBottomSheetShowsTitleAndCustomContent() {
        materialContent {
            StyleBottomSheet(
                title = "通用底部面板",
                onDismissRequest = {},
            ) {
                Text("自定义内容")
            }
        }
        composeTestRule.onNodeWithText("通用底部面板").assertExists()
        composeTestRule.onNodeWithText("自定义内容").assertExists()
    }
}
