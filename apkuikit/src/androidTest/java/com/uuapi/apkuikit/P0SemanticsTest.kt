package com.uuapi.apkuikit

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.uuapi.apkuikit.theme.AppearanceSettings
import com.uuapi.apkuikit.theme.ColorMode
import com.uuapi.apkuikit.theme.ApkUiKitTheme
import com.uuapi.apkuikit.theme.ApkUiStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import androidx.test.ext.junit.runners.AndroidJUnit4

@RunWith(AndroidJUnit4::class)
class P0SemanticsTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private fun content(block: @androidx.compose.runtime.Composable () -> Unit) {
        composeTestRule.setContent {
            ApkUiKitTheme(
                appearance = AppearanceSettings(
                    apkUiStyle = ApkUiStyle.MATERIAL,
                    colorMode = ColorMode.LIGHT,
                ),
                content = block,
            )
        }
    }

    @Test
    fun checkboxWithLabelTogglesWholeRow() {
        var checked by mutableStateOf(false)
        content {
            StyleCheckbox(checked = checked, onCheckedChange = { checked = it }, label = "记住设备")
        }
        composeTestRule.onNodeWithText("记住设备").performClick()
        composeTestRule.runOnIdle { assertTrue(checked) }
        composeTestRule.onNodeWithText("记住设备").performClick()
        composeTestRule.runOnIdle { assertEquals(false, checked) }
    }

    @Test
    fun segmentedTabsSelectsTappedSegment() {
        var selected by mutableIntStateOf(0)
        content {
            SegmentedTabs(
                options = listOf("全部", "推送", "连接"),
                selectedIndex = selected,
                onSelect = { selected = it },
            )
        }
        composeTestRule.onNodeWithText("连接").performClick()
        composeTestRule.runOnIdle { assertEquals(2, selected) }
    }

    @Test
    fun chipRowSingleSelectReplacesSelection() {
        var selection by mutableStateOf(setOf("全部"))
        content {
            StyleFilterChipRow(
                options = listOf("全部", "推送", "连接"),
                selected = selection,
                onSelectionChange = { selection = it },
                multiSelect = false,
            )
        }
        composeTestRule.onNodeWithText("推送").performClick()
        composeTestRule.runOnIdle { assertEquals(setOf("推送"), selection) }
    }

    @Test
    fun confirmDialogInvokesConfirmAndDismiss() {
        var confirmed = 0
        var dismissed = 0
        content {
            ConfirmDialog(
                visible = true,
                title = "清除缓存？",
                message = "设置不会受影响",
                confirmLabel = "清除",
                dismissLabel = "取消",
                onConfirm = { confirmed++ },
                onDismiss = { dismissed++ },
            )
        }
        composeTestRule.onNodeWithText("清除").performClick()
        composeTestRule.onNodeWithText("取消").performClick()
        composeTestRule.runOnIdle {
            assertEquals(1, confirmed)
            assertEquals(1, dismissed)
        }
    }

    @Test
    fun toastHostDisplaysQueuedMessage() {
        val state = ToastHostState()
        content {
            Box { ToastHost(state = state, bottomPadding = 0.dp) }
        }
        composeTestRule.runOnIdle { state.show("已保存设置", durationMillis = 60_000L) }
        composeTestRule.onNodeWithText("已保存设置").assertExists()
    }

    @Test
    fun asyncContentShowsErrorAndContent() {
        var state by mutableStateOf<ApkUiState<String>>(ApkUiState.Error("请求超时"))
        content {
            AsyncContent(state = state) { data -> Text("内容：$data") }
        }
        composeTestRule.onNodeWithText("请求超时", substring = true).assertExists()
        composeTestRule.runOnIdle { state = ApkUiState.Content("设备 A") }
        composeTestRule.onNodeWithText("内容：设备 A").assertExists()
    }

    @Test
    fun textFieldShowsErrorText() {
        var value by mutableStateOf("http://")
        content {
            StyleTextField(value = value, onValueChange = { value = it }, errorText = "请使用 https://")
        }
        composeTestRule.onNodeWithText("请使用 https://").assertExists()
    }

    @Test
    fun stepperClampsDisplayedValue() {
        content {
            StyleStepper(value = 100, onValueChange = {}, min = 0, max = 5)
        }
        composeTestRule.onNodeWithText("5").assertExists()
    }

    @Test
    fun avatarShowsInitialsAndGroupOverflow() {
        var clicked = 0
        content {
            ApkUiAvatar(name = "Ada Lovelace", onClick = { clicked++ })
            ApkUiAvatarGroup(names = listOf("A", "B", "C"), maxVisible = 2)
        }
        composeTestRule.onNodeWithText("AL").performClick()
        composeTestRule.runOnIdle { assertEquals(1, clicked) }
        composeTestRule.onNodeWithText("+1").assertExists()
    }

    @Test
    fun noticeActionExecutes() {
        var clicked = 0
        content {
            ApkUiNotice(
                title = "网络异常",
                message = "当前无法连接 Google 服务",
                tone = NoticeTone.WARNING,
                actionLabel = "重试",
                onAction = { clicked++ },
            )
        }
        composeTestRule.onNodeWithText("重试").performClick()
        composeTestRule.runOnIdle { assertEquals(1, clicked) }
    }
}
