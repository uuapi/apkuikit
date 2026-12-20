package com.uuapi.apkuikit

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.uuapi.apkuikit.templates.AboutLink
import com.uuapi.apkuikit.templates.AboutTemplate
import com.uuapi.apkuikit.templates.ListDetailEntry
import com.uuapi.apkuikit.templates.ListDetailTemplate
import com.uuapi.apkuikit.templates.LoginTemplate
import com.uuapi.apkuikit.templates.SettingsTemplate
import com.uuapi.apkuikit.templates.TemplateSetting
import com.uuapi.apkuikit.templates.TemplateSettingSection
import com.uuapi.apkuikit.templates.VerifyCodeTemplate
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
class TemplateSemanticsTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private fun content(block: @androidx.compose.runtime.Composable () -> Unit) {
        composeTestRule.setContent {
            ApkUiKitTheme(
                appearance = AppearanceSettings(apkUiStyle = ApkUiStyle.MATERIAL, colorMode = ColorMode.LIGHT),
                content = block,
            )
        }
    }

    @Test
    fun loginTemplateSubmitsAndShowsError() {
        var submitted = 0
        content {
            LoginTemplate(
                username = "ada@example.com",
                onUsernameChange = {},
                password = "secret1",
                onPasswordChange = {},
                onSubmit = { submitted++ },
                submitLabel = "Sign in",
                errorMessage = "Invalid credentials",
            )
        }
        composeTestRule.onNodeWithText("Invalid credentials").assertExists()
        composeTestRule.onNodeWithText("Sign in").performClick()
        composeTestRule.runOnIdle { assertEquals(1, submitted) }
    }

    @Test
    fun verifyCodeTemplateSubmitsCompleteCode() {
        var submitted = 0
        content {
            VerifyCodeTemplate(
                code = "123456",
                onCodeChange = {},
                onSubmit = { submitted++ },
                submitLabel = "Verify",
                resendRemainingSeconds = 30,
                onResend = {},
            )
        }
        composeTestRule.onNodeWithText("Verify").performClick()
        composeTestRule.runOnIdle { assertEquals(1, submitted) }
    }

    @Test
    fun listDetailTemplateSelectsEntry() {
        var selected by mutableStateOf<String?>(null)
        val entries = listOf(
            ListDetailEntry("a", "Device A", "Online"),
            ListDetailEntry("b", "Device B", "Offline"),
        )
        content {
            ListDetailTemplate(
                entries = entries,
                selectedId = selected,
                onSelect = { selected = it },
                detail = { entry -> ApkUiKitText(entry?.title ?: "", ApkUiTextRole.PageTitle) },
                title = "Devices",
            )
        }
        composeTestRule.onNodeWithText("Device A").performClick()
        composeTestRule.runOnIdle { assertEquals("a", selected) }
    }

    @Test
    fun settingsTemplateTogglesRows() {
        var wifi by mutableStateOf(true)
        var toggledId = ""
        content {
            SettingsTemplate(
                title = "Settings",
                sections = listOf(
                    TemplateSettingSection(
                        title = "Network",
                        items = listOf(
                            TemplateSetting(
                                id = "wifi",
                                title = "Wi-Fi only",
                                checked = wifi,
                            ),
                        ),
                    ),
                ),
                onItemClick = {},
                onToggle = { id, value ->
                    toggledId = id
                    wifi = value
                },
            )
        }
        composeTestRule.onNodeWithText("Wi-Fi only").performClick()
        composeTestRule.runOnIdle {
            assertEquals("wifi", toggledId)
            assertEquals(false, wifi)
        }
    }

    @Test
    fun aboutTemplateOpensLicensesAndLinks() {
        var links = 0
        var licenses = 0
        content {
            AboutTemplate(
                appName = "Demo",
                version = "1.0.0",
                links = listOf(AboutLink("Website", "Homepage") { links++ }),
                onLicenses = { licenses++ },
                licensesLabel = "Licenses",
            )
        }
        composeTestRule.onNodeWithText("Website").performClick()
        composeTestRule.onNodeWithText("Licenses").performClick()
        composeTestRule.runOnIdle {
            assertEquals(1, links)
            assertEquals(1, licenses)
        }
    }
}
