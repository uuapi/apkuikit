package com.uuapi.apkuikit.sample

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.uuapi.apkuikit.LocalBottomContentInset
import com.uuapi.apkuikit.SegmentedTabs
import com.uuapi.apkuikit.ApkUiKitText
import com.uuapi.apkuikit.ApkUiTextRole
import com.uuapi.apkuikit.templates.AboutLink
import com.uuapi.apkuikit.templates.AboutTemplate
import com.uuapi.apkuikit.templates.DashboardItem
import com.uuapi.apkuikit.templates.DashboardMetric
import com.uuapi.apkuikit.templates.DashboardTemplate
import com.uuapi.apkuikit.templates.ListDetailEntry
import com.uuapi.apkuikit.templates.ListDetailTemplate
import com.uuapi.apkuikit.templates.LoginTemplate
import com.uuapi.apkuikit.templates.SettingsTemplate
import com.uuapi.apkuikit.templates.TemplateSetting
import com.uuapi.apkuikit.templates.TemplateSettingSection
import com.uuapi.apkuikit.templates.VerifyCodeTemplate
import kotlinx.coroutines.delay

private val TEMPLATE_TABS = listOf("登录", "验证码", "仪表盘", "详情", "设置", "关于")

/** How long the code template waits before its resend action becomes available again. */
private const val RESEND_COOLDOWN_SECONDS = 30

/** Version shown by the sample's About / Settings templates, read from the installed package. */
@Composable
private fun rememberAppVersionName(): String {
    val context = LocalContext.current
    return remember(context) {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }
            .getOrNull() ?: ""
    }
}

@Composable
fun TemplatesTab() {
    val appVersion = rememberAppVersionName()
    val toastState = LocalSampleToast.current
    // Pages scroll behind the floating capsule bar; every template keeps its last rows above it.
    val contentPadding = PaddingValues(bottom = LocalBottomContentInset.current)
    var selected by rememberSaveable { mutableIntStateOf(0) }
    var username by rememberSaveable { mutableStateOf("dev@example.com") }
    var password by rememberSaveable { mutableStateOf("secret") }
    var loginError by remember { mutableStateOf<String?>(null) }
    var code by rememberSaveable { mutableStateOf("123456") }
    var resendRemaining by rememberSaveable { mutableIntStateOf(0) }
    var selectedEntry by rememberSaveable { mutableStateOf<String?>(null) }
    var wifiOnly by rememberSaveable { mutableStateOf(true) }
    var notifications by rememberSaveable { mutableStateOf(false) }

    // Stands in for a network call: a short busy state on the form, then a toast from the host
    // SampleApp places at the window root.
    var busy by remember { mutableStateOf(false) }
    var pendingMessage by remember { mutableStateOf("") }
    LaunchedEffect(busy) {
        if (busy) {
            delay(900)
            busy = false
            toastState.success(pendingMessage)
        }
    }
    LaunchedEffect(resendRemaining) {
        while (resendRemaining > 0) {
            delay(1_000)
            resendRemaining--
        }
    }

    val metrics = listOf(
        DashboardMetric("在线设备", "12", "+2 今日"),
        DashboardMetric("同步成功率", "99.2%", "过去 24 小时"),
        DashboardMetric("平均延迟", "42 ms", "较昨日 -6 ms"),
        DashboardMetric("待处理", "3", "需要检查"),
    )
    val recentItems = listOf(
        DashboardItem("推送服务已恢复", "2 分钟前"),
        DashboardItem("新设备已加入", "1 小时前"),
        DashboardItem("配置已备份", "昨天"),
    )
    val entries = listOf(
        ListDetailEntry("1", "设备 A", "已连接 · 延迟 42 ms", "在线"),
        ListDetailEntry("2", "设备 B", "离线 3 小时", "离线"),
        ListDetailEntry("3", "设备 C", "已连接 · 延迟 88 ms", "在线"),
    )

    Column(Modifier.fillMaxSize()) {
        SegmentedTabs(
            options = TEMPLATE_TABS,
            selectedIndex = selected,
            onSelect = { selected = it },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        )
        // The login and code templates take text input, so their area stays above the keyboard.
        Box(Modifier.weight(1f).fillMaxWidth().imePadding(), contentAlignment = Alignment.TopCenter) {
            when (selected) {
                0 -> LoginTemplate(
                    username = username,
                    onUsernameChange = { username = it },
                    password = password,
                    // The message answered the last submit; editing is the way out of it.
                    onPasswordChange = {
                        password = it
                        loginError = null
                    },
                    onSubmit = {
                        if (password.length < 6) {
                            loginError = "密码至少 6 位"
                        } else {
                            pendingMessage = "登录成功（演示）"
                            busy = true
                        }
                    },
                    errorMessage = loginError,
                    loading = busy,
                    onForgot = { toastState.info("演示：打开找回密码流程") },
                    contentPadding = contentPadding,
                )
                1 -> VerifyCodeTemplate(
                    code = code,
                    onCodeChange = { code = it },
                    onSubmit = {
                        pendingMessage = "验证通过（演示）"
                        busy = true
                    },
                    resendRemainingSeconds = resendRemaining,
                    onResend = {
                        resendRemaining = RESEND_COOLDOWN_SECONDS
                        toastState.info("验证码已重新发送（演示）")
                    },
                    loading = busy,
                    contentPadding = contentPadding,
                )
                2 -> DashboardTemplate(
                    greeting = "下午好，开发者",
                    subtitle = "今天的构建与同步状态一览",
                    metrics = metrics,
                    recentItems = recentItems,
                    onItemClick = { toastState.info("打开：${recentItems[it].title}") },
                    contentPadding = contentPadding,
                )
                3 -> ListDetailTemplate(
                    entries = entries,
                    selectedId = selectedEntry,
                    onSelect = { selectedEntry = it },
                    title = "我的设备",
                    detail = { entry ->
                        Column(Modifier.fillMaxSize().padding(20.dp)) {
                            ApkUiKitText(
                                text = entry?.title ?: "未选择",
                                role = ApkUiTextRole.PageTitle,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            ApkUiKitText(
                                text = entry?.subtitle ?: "",
                                role = ApkUiTextRole.PageSubtitle,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    },
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = contentPadding,
                )
                4 -> SettingsTemplate(
                    title = "设置",
                    subtitle = "模板示例 · 分组开关与跳转行",
                    // The page has already cleared the status bar and the sides, so the scaffold
                    // only adds the navigation bar beneath the capsule bar's band.
                    contentWindowInsets = WindowInsets.navigationBars.only(WindowInsetsSides.Bottom),
                    contentPadding = contentPadding,
                    sections = listOf(
                        TemplateSettingSection(
                            "网络",
                            listOf(
                                TemplateSetting(
                                    id = "wifi",
                                    title = "仅 Wi-Fi 同步",
                                    summary = "移动网络下暂停大文件同步",
                                    icon = R.drawable.ic_settings,
                                    checked = wifiOnly,
                                ),
                            ),
                        ),
                        TemplateSettingSection(
                            "通知",
                            listOf(
                                TemplateSetting(
                                    id = "notify",
                                    title = "推送通知",
                                    summary = "接收关键事件提醒",
                                    icon = R.drawable.ic_notifications,
                                    checked = notifications,
                                ),
                                TemplateSetting(
                                    id = "about",
                                    title = "关于",
                                    summary = "版本与开源许可",
                                    icon = R.drawable.ic_report,
                                    trailingText = appVersion,
                                ),
                            ),
                        ),
                    ),
                    onItemClick = { id ->
                        if (id == "about") selected = TEMPLATE_TABS.lastIndex else toastState.info("打开：$id")
                    },
                    onToggle = { id, checked ->
                        if (id == "wifi") wifiOnly = checked else if (id == "notify") notifications = checked
                    },
                    modifier = Modifier.fillMaxSize(),
                )
                else -> AboutTemplate(
                    appName = "ApkUiKit Sample",
                    version = appVersion,
                    description = "四套真实皮肤的 Jetpack Compose 组件库示例，包含动效、P0 输入反馈与页面模板。",
                    links = listOf(
                        AboutLink("项目主页", "GitHub 仓库", R.drawable.ic_open_in_new) {
                            toastState.info("演示：打开 GitHub 仓库")
                        },
                        AboutLink("问题反馈", "提交 Issue", R.drawable.ic_report) {
                            toastState.info("演示：打开 Issue 页面")
                        },
                    ),
                    onLicenses = { toastState.info("演示：打开开源许可页面") },
                    contentPadding = contentPadding,
                )
            }
        }
    }
}
