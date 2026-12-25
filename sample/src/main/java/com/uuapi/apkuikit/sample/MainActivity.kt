package com.uuapi.apkuikit.sample

import android.app.Activity
import android.content.Context
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.IntState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.uuapi.apkuikit.catalog.ApkUiCatalogContent
import com.uuapi.apkuikit.ActionBottomSheet
import com.uuapi.apkuikit.EmptyState
import com.uuapi.apkuikit.FirstRunGuide
import com.uuapi.apkuikit.FloatingCapsuleBar
import com.uuapi.apkuikit.FloatingNavItem
import com.uuapi.apkuikit.FolkDropdownRow
import com.uuapi.apkuikit.GuideStep
import com.uuapi.apkuikit.GroupCard
import com.uuapi.apkuikit.KeyColorSwatch
import com.uuapi.apkuikit.LocalBottomContentInset
import com.uuapi.apkuikit.MorphDigits
import com.uuapi.apkuikit.NoteText
import com.uuapi.apkuikit.PageColumn
import com.uuapi.apkuikit.Pill
import com.uuapi.apkuikit.RowDivider
import com.uuapi.apkuikit.SectionHeader
import com.uuapi.apkuikit.SettingsActionRow
import com.uuapi.apkuikit.SettingsCategoryEntry
import com.uuapi.apkuikit.SettingsCategoryGrid
import com.uuapi.apkuikit.SettingsSwitchRow
import com.uuapi.apkuikit.SheetAction
import com.uuapi.apkuikit.StatusTag
import com.uuapi.apkuikit.StyleButton
import com.uuapi.apkuikit.TopBarTitle
import com.uuapi.apkuikit.WaveChart
import com.uuapi.apkuikit.AsyncContent
import com.uuapi.apkuikit.ConfirmDialog
import com.uuapi.apkuikit.SegmentedTabs
import com.uuapi.apkuikit.SkeletonBlock
import com.uuapi.apkuikit.StyleBottomSheet
import com.uuapi.apkuikit.StyleCheckbox
import com.uuapi.apkuikit.StyleColorPicker
import com.uuapi.apkuikit.StyleChip
import com.uuapi.apkuikit.NoticeTone
import com.uuapi.apkuikit.StyleDropdownField
import com.uuapi.apkuikit.StyleFilterChipRow
import com.uuapi.apkuikit.StyleStepper
import com.uuapi.apkuikit.ApkUiBadge
import com.uuapi.apkuikit.ApkUiLinearProgress
import com.uuapi.apkuikit.ApkUiNotice
import com.uuapi.apkuikit.ApkUiAvatar
import com.uuapi.apkuikit.ApkUiAvatarGroup
import com.uuapi.apkuikit.ApkUiLoadMoreFooter
import com.uuapi.apkuikit.ApkUiStepIndicator
import com.uuapi.apkuikit.StyleSearchField
import com.uuapi.apkuikit.StyleSliderRow
import com.uuapi.apkuikit.StyleTextField
import com.uuapi.apkuikit.ToastHost
import com.uuapi.apkuikit.ToastHostState
import com.uuapi.apkuikit.ToastTone
import com.uuapi.apkuikit.ApkUiState
import com.uuapi.apkuikit.rememberToastHostState
import com.uuapi.apkuikit.motion.AnimatedNumber
import com.uuapi.apkuikit.motion.AuroraBackground
import com.uuapi.apkuikit.motion.ClickSparkBox
import com.uuapi.apkuikit.motion.DotGridBackground
import com.uuapi.apkuikit.motion.GradientText
import com.uuapi.apkuikit.motion.MagneticBox
import com.uuapi.apkuikit.motion.MarqueeText
import com.uuapi.apkuikit.motion.MeteorShower
import com.uuapi.apkuikit.motion.MovingBorderBox
import com.uuapi.apkuikit.motion.ShimmerText
import com.uuapi.apkuikit.motion.SpotlightCard
import com.uuapi.apkuikit.motion.TiltCard3D
import com.uuapi.apkuikit.isRealTimeBlurAvailable
import com.uuapi.apkuikit.liquefiableBackdrop
import com.uuapi.apkuikit.rememberBottomBarVisibility
import com.uuapi.apkuikit.rememberGlassLiquidState
import com.uuapi.apkuikit.theme.AppearanceSettings
import com.uuapi.apkuikit.theme.ColorMode
import com.uuapi.apkuikit.theme.ColorSpecOption
import com.uuapi.apkuikit.theme.ContrastOption
import com.uuapi.apkuikit.theme.ApkUiKitTheme
import com.uuapi.apkuikit.theme.KeyColors
import com.uuapi.apkuikit.theme.LocalAppDark
import com.uuapi.apkuikit.theme.LocalApkUiStyle
import com.uuapi.apkuikit.theme.PaletteStyleOption
import com.uuapi.apkuikit.theme.StatusLevel
import com.uuapi.apkuikit.theme.ApkUiStyle
import com.uuapi.apkuikit.theme.folkPressScale
import com.uuapi.apkuikit.theme.statusColor
import com.uuapi.apkuikit.theme.statusLabelRes
import com.uuapi.apkuikit.theme.stylePress
import com.uuapi.apkuikit.theme.styleShapeLg
import com.uuapi.apkuikit.theme.styleShapeTile
import com.uuapi.apkuikit.theme.styleSurface

private const val SAMPLE_PREFS = "apkuikit_sample"
private const val PREF_STYLE = "apkUiStyle"
private const val PREF_COLOR_MODE = "colorMode"
private const val PREF_KEY_COLOR = "keyColor"
private const val PREF_PALETTE = "paletteStyle"
private const val PREF_SPEC = "colorSpec"
private const val PREF_CONTRAST = "contrast"
private const val PREF_FROSTED = "frosted"
private const val PREF_GUIDE_SEEN = "guideSeen"

private fun loadAppearance(context: Context): AppearanceSettings {
    val p = context.getSharedPreferences(SAMPLE_PREFS, Context.MODE_PRIVATE)
    return AppearanceSettings(
        apkUiStyle = ApkUiStyle.from(p.getString(PREF_STYLE, null)),
        colorMode = ColorMode.from(p.getString(PREF_COLOR_MODE, null)),
        keyColor = p.getInt(PREF_KEY_COLOR, KeyColors.DEFAULT_SEED),
        paletteStyle = PaletteStyleOption.from(p.getString(PREF_PALETTE, null)),
        colorSpec = ColorSpecOption.from(p.getString(PREF_SPEC, null)),
        contrast = ContrastOption.from(p.getString(PREF_CONTRAST, null)),
    )
}

private fun saveAppearance(context: Context, appearance: AppearanceSettings) {
    context.getSharedPreferences(SAMPLE_PREFS, Context.MODE_PRIVATE).edit()
        .putString(PREF_STYLE, appearance.apkUiStyle.key)
        .putString(PREF_COLOR_MODE, appearance.colorMode.key)
        .putInt(PREF_KEY_COLOR, appearance.keyColor)
        .putString(PREF_PALETTE, appearance.paletteStyle.key)
        .putString(PREF_SPEC, appearance.colorSpec.key)
        .putString(PREF_CONTRAST, appearance.contrast.key)
        .apply()
}

private fun loadFrosted(context: Context): Boolean =
    context.getSharedPreferences(SAMPLE_PREFS, Context.MODE_PRIVATE).getBoolean(PREF_FROSTED, false)

private fun saveFrosted(context: Context, frosted: Boolean) {
    context.getSharedPreferences(SAMPLE_PREFS, Context.MODE_PRIVATE).edit()
        .putBoolean(PREF_FROSTED, frosted)
        .apply()
}

private fun loadGuideSeen(context: Context): Boolean =
    context.getSharedPreferences(SAMPLE_PREFS, Context.MODE_PRIVATE).getBoolean(PREF_GUIDE_SEEN, false)

private fun markGuideSeen(context: Context) {
    context.getSharedPreferences(SAMPLE_PREFS, Context.MODE_PRIVATE).edit()
        .putBoolean(PREF_GUIDE_SEEN, true)
        .apply()
}

private val AppearanceSaver = listSaver<AppearanceSettings, Any>(
    save = {
        listOf(
            it.apkUiStyle.key,
            it.colorMode.key,
            it.keyColor,
            it.paletteStyle.key,
            it.colorSpec.key,
            it.contrast.key,
        )
    },
    restore = {
        AppearanceSettings(
            apkUiStyle = ApkUiStyle.from(it[0] as String),
            colorMode = ColorMode.from(it[1] as String),
            keyColor = it[2] as Int,
            paletteStyle = PaletteStyleOption.from(it[3] as String),
            colorSpec = ColorSpecOption.from(it[4] as String),
            contrast = ContrastOption.from(it[5] as String),
        )
    },
)

/**
 * Space the floating capsule bar takes above the navigation bar: its 72dp body plus the 14dp
 * margins [FloatingCapsuleBar] draws around itself.
 */
private val CapsuleBarSpace = 100.dp

/** The sample's single toast host, owned by [SampleApp] and anchored to the window. */
internal val LocalSampleToast = compositionLocalOf<ToastHostState> { error("ToastHostState is not provided") }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // The manifest theme only follows the system. When the app itself forces dark mode, paint
        // the launch window dark too, so no light flash precedes the first Compose frame.
        val initial = loadAppearance(applicationContext)
        if (initial.colorMode.forcedDark) {
            window.setBackgroundDrawable(
                ColorDrawable(if (initial.colorMode.amoled) android.graphics.Color.BLACK else 0xFF111318.toInt()),
            )
        }
        setContent {
            val context = LocalContext.current.applicationContext
            var appearance by rememberSaveable(stateSaver = AppearanceSaver) {
                mutableStateOf(loadAppearance(context))
            }
            var frosted by rememberSaveable { mutableStateOf(loadFrosted(context)) }
            LaunchedEffect(appearance, frosted) {
                saveAppearance(context, appearance)
                saveFrosted(context, frosted)
            }
            ApkUiKitTheme(appearance = appearance) {
                SampleApp(
                    appearance = appearance,
                    onAppearanceChange = { appearance = it },
                    frosted = frosted,
                    onFrostedChange = { frosted = it },
                )
            }
        }
    }
}

private val sampleGuide = listOf(
    GuideStep(
        icon = R.drawable.ic_nav_status,
        title = "欢迎使用 UI Kit",
        lines = listOf(
            "这是一套整合多种设计体系的 Jetpack Compose 组件库。",
            "主题、控件、悬浮底栏、设置网格、趋势图、操作弹层与引导页都可以直接复用。",
        ),
    ),
    GuideStep(
        icon = R.drawable.ic_palette,
        title = "四套真实组件皮肤",
        lines = listOf(
            "COUI / MIUIX / Mochi / Material：分别接入真实 COUI-Kit、Miuix、Mochi 与 Material 3。",
            "Mochi 皮肤使用 iOS 液态玻璃材质与 Expressive 动效。",
        ),
    ),
    GuideStep(
        icon = R.drawable.ic_nav_apps,
        title = "可组合的页面组件",
        lines = listOf(
            "设置分类网格、统一列表行、语义状态标签、空状态、数字滚动、波线图与操作弹层。",
            "设置页按分类切换分组列表；上滑时胶囊底栏自动隐藏。",
        ),
    ),
)

@Composable
private fun SampleApp(
    appearance: AppearanceSettings,
    onAppearanceChange: (AppearanceSettings) -> Unit,
    frosted: Boolean,
    onFrostedChange: (Boolean) -> Unit,
) {
    // The app can force dark/light independently of the system, so keep system bar icons in
    // sync with the resolved appearance instead of the activity theme.
    val dark = LocalAppDark.current
    val view = LocalView.current
    SideEffect {
        val window = (view.context as? Activity)?.window ?: return@SideEffect
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = !dark
            isAppearanceLightNavigationBars = !dark
        }
    }
    val context = LocalContext.current.applicationContext
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var showGuide by rememberSaveable { mutableStateOf(!loadGuideSeen(context)) }
    var showSheet by remember { mutableStateOf(false) }
    var taps by remember { mutableIntStateOf(3) }
    var message by remember { mutableStateOf("") }
    val barVisibility = rememberBottomBarVisibility()
    val toastState = rememberToastHostState()
    // Tab content is disposed once the switch animation ends; keep each tab's saved state anyway.
    val tabStateHolder = rememberSaveableStateHolder()
    val liquidState = rememberGlassLiquidState()
    val liquidAvailable = isRealTimeBlurAvailable()
    // Pages scroll behind the capsule bar, so the band kept clear of it starts at the window
    // bottom and has to include the navigation bar; a fixed height leaves the last rows under
    // the bar on three-button navigation.
    val bottomInset = with(LocalDensity.current) {
        WindowInsets.navigationBars.getBottom(this).toDp()
    } + CapsuleBarSpace
    LaunchedEffect(tab) { barVisibility.reset() }

    val items = listOf(
        FloatingNavItem(R.drawable.ic_dashboard, "素材"),
        FloatingNavItem(R.drawable.ic_nav_status, "组件", R.drawable.ic_nav_status_filled, badge = 2),
        FloatingNavItem(R.drawable.ic_nav_apps, "设置"),
        FloatingNavItem(R.drawable.ic_palette, "外观"),
        FloatingNavItem(R.drawable.ic_nav_timeline, "模板"),
    )

    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceContainer)
            // Edge-to-edge on targetSdk 35: keep page content clear of the status bar while the
            // floating capsule bar handles its own navigation-bar inset.
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
            .nestedScroll(barVisibility.connection),
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .liquefiableBackdrop(if (frosted && liquidAvailable) liquidState else null),
        ) {
            CompositionLocalProvider(
                LocalBottomContentInset provides bottomInset,
                LocalSampleToast provides toastState,
            ) {
                AnimatedContent(
                    targetState = tab,
                    transitionSpec = {
                        val forward = targetState >= initialState
                        (
                            slideInHorizontally(spring(stiffness = Spring.StiffnessMediumLow)) { full ->
                                if (forward) full / 3 else -full / 3
                            } + fadeIn(tween(220))
                            ) togetherWith (
                            slideOutHorizontally(tween(180)) { full ->
                                if (forward) -full / 4 else full / 4
                            } + fadeOut(tween(150))
                            )
                    },
                    label = "sampleTab",
                ) { current ->
                    tabStateHolder.SaveableStateProvider(current) {
                        when (current) {
                            0 -> ApkUiCatalogContent(Modifier.fillMaxSize())
                            1 -> ComponentsTab(
                                taps = taps,
                                onTap = { taps++ },
                                message = message,
                                onOpenSheet = { showSheet = true },
                                onOpenGuide = { showGuide = true },
                                onResetEmpty = { taps = 3 },
                            )
                            2 -> SettingsTab(onOpenAppearance = { tab = 3 })
                            3 -> AppearanceTab(
                                appearance = appearance,
                                onAppearanceChange = onAppearanceChange,
                                frosted = frosted,
                                onFrostedChange = onFrostedChange,
                            )
                            else -> TemplatesTab()
                        }
                    }
                }
            }
        }
        AnimatedVisibility(
            visible = barVisibility.visible,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = slideInVertically(tween(240)) { it } + fadeIn(tween(200)),
            exit = slideOutVertically(tween(200)) { it } + fadeOut(tween(160)),
        ) {
            FloatingCapsuleBar(
                items = items,
                selectedIndex = tab,
                onSelect = { tab = it },
                frosted = frosted,
                liquidState = if (liquidAvailable) liquidState else null,
            )
        }
        // One toast host for the whole app, anchored to the window rather than to a list item that
        // scrolls away, and lifted above the floating bar and an open keyboard alike.
        ToastHost(
            state = toastState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime)),
            bottomPadding = CapsuleBarSpace,
        )
    }

    if (showGuide) {
        FirstRunGuide(
            steps = sampleGuide,
            onDismiss = {
                markGuideSeen(context)
                showGuide = false
            },
        )
    }
    if (showSheet) {
        ActionBottomSheet(
            title = "操作示例",
            actions = listOf(
                SheetAction(
                    icon = R.drawable.ic_copy,
                    label = "复制结果",
                    description = "复制到剪贴板",
                    onClick = { message = "已执行：复制结果" },
                ),
                SheetAction(
                    icon = R.drawable.ic_report,
                    label = "导出报告",
                    description = "主操作示例",
                    primary = true,
                    onClick = { message = "已执行：导出报告" },
                ),
                SheetAction(
                    icon = R.drawable.ic_code,
                    label = "查看日志",
                    description = "次级入口示例",
                    onClick = { message = "已执行：查看日志" },
                ),
                SheetAction(
                    icon = R.drawable.ic_refresh,
                    label = "重新检测",
                    description = "第五项自动换行",
                    onClick = { message = "已执行：重新检测" },
                ),
                SheetAction(
                    icon = R.drawable.ic_report,
                    label = "分享报告",
                    description = "多操作不再挤压",
                    onClick = { message = "已执行：分享报告" },
                ),
            ),
            onDismiss = { showSheet = false },
        )
    }
}

@Composable
private fun ComponentsTab(
    taps: Int,
    onTap: () -> Unit,
    message: String,
    onOpenSheet: () -> Unit,
    onOpenGuide: () -> Unit,
    onResetEmpty: () -> Unit,
) {
    var pickedColor by remember { mutableStateOf(Color(0xFF3F51B5)) }
    var showStyleSheet by remember { mutableStateOf(false) }
    // Hosts the text fields, so the list has to stay above the keyboard.
    PageColumn(Modifier.fillMaxSize(), imePadding = true) {
        item {
            Column(Modifier.padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 4.dp)) {
                TopBarTitle("UI Kit", "四套设计皮肤 · 可组合组件")
            }
        }
        item {
            val style = LocalApkUiStyle.current
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .styleSurface(
                        shape = styleShapeLg(style),
                        containerColor = MaterialTheme.colorScheme.surfaceBright,
                        style = style,
                    ),
            ) {
                Row(
                    Modifier.padding(22.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier.size(56.dp).clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painterResource(R.drawable.ic_nav_status_filled),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "组件已就绪",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "点击下方计数瓦片看数字滚动；页面上滑时胶囊底栏自动隐藏。",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        item {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                DemoTile(
                    label = "演示计数",
                    value = "$taps 次",
                    detail = "点击 +1",
                    modifier = Modifier.weight(1f),
                    onClick = onTap,
                )
                DemoTile(
                    label = "通过检查",
                    value = "3 / 4",
                    detail = "75%",
                    modifier = Modifier.weight(1f),
                )
            }
        }

        item { SectionHeader("状态标签与胶囊") }
        item {
            GroupCard {
                Row(
                    Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    StatusTag(stringResource(statusLabelRes(StatusLevel.OK)), StatusLevel.OK)
                    StatusTag(stringResource(statusLabelRes(StatusLevel.WARN)), StatusLevel.WARN)
                    StatusTag(stringResource(statusLabelRes(StatusLevel.FAIL)), StatusLevel.FAIL)
                    StatusTag(stringResource(statusLabelRes(StatusLevel.UNKNOWN)), StatusLevel.UNKNOWN)
                }
                RowDivider()
                Row(
                    Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Pill("COUI / MIUIX / Material", MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.onTertiaryContainer)
                    Pill("Pill", MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
                }
            }
        }

        item { SectionHeader("输入、反馈与状态 · P0") }
        item {
            GroupCard {
                GroupBlock(Modifier.padding(16.dp)) {
                    P0Showcase()
                }
            }
        }

        item { SectionHeader("动效组件 · Motion") }
        item {
            GroupCard {
                GroupBlock(Modifier.padding(16.dp)) {
                    MotionShowcase()
                }
            }
        }

        item { SectionHeader("轻量波线图") }
        item {
            GroupCard {
                GroupBlock(Modifier.padding(18.dp)) {
                    WaveChart(
                        label = "示例样本 · 12 个点，按自身范围拟合",
                        value = "24 次",
                        samples = listOf(3f, 5f, 4f, 7f, 6f, 9f, 8f, 12f, 10f, 14f, 11f, 16f),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        item { SectionHeader("颜色选择与通用底部面板") }
        item {
            GroupCard {
                GroupBlock(Modifier.padding(16.dp)) {
                    StyleColorPicker(
                        color = pickedColor,
                        onColorChange = { pickedColor = it },
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StyleButton(
                            text = "打开底部面板",
                            onClick = { showStyleSheet = true },
                            primary = true,
                        )
                        StyleButton(
                            text = "恢复默认色",
                            onClick = { pickedColor = Color(0xFF3F51B5) },
                        )
                    }
                }
            }
        }

        item { SectionHeader("交互组件") }
        item {
            GroupCard {
                SettingsActionRow(
                    R.drawable.ic_report, "操作底部弹层",
                    "大号 tonal 图标按钮：复制 / 导出 / 日志",
                    trailingIcon = R.drawable.ic_chevron_right,
                    onClick = onOpenSheet,
                )
                RowDivider()
                SettingsActionRow(
                    R.drawable.ic_guide, "首次运行引导",
                    "可跳过的三页滑动引导",
                    trailingIcon = R.drawable.ic_chevron_right,
                    onClick = onOpenGuide,
                )
            }
        }
        if (message.isNotEmpty()) {
            item { NoteText(message) }
        }

        item { SectionHeader("空状态") }
        item {
            GroupCard {
                EmptyState(
                    icon = R.drawable.ic_search,
                    title = "没有找到匹配内容",
                    description = "空状态由图标、标题、说明和可选操作组成，告诉用户下一步可以做什么。",
                    actionLabel = "重置示例计数",
                    onAction = onResetEmpty,
                )
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }
    if (showStyleSheet) {
        StyleBottomSheet(
            title = "通用底部面板",
            onDismissRequest = { showStyleSheet = false },
        ) {
            Text(
                "StyleBottomSheet 按皮肤分发到 COUI / MIUIX / Mochi / Material 3 原生底部面板。",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(16.dp))
            StyleButton(text = "完成", onClick = { showStyleSheet = false }, primary = true)
        }
    }
}

@Composable
private fun DemoTile(
    label: String,
    value: String,
    detail: String?,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val style = LocalApkUiStyle.current
    val shape = styleShapeTile(style)
    val tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
        .compositeOver(MaterialTheme.colorScheme.surfaceBright)
    val interaction = remember { MutableInteractionSource() }
    val clickModifier = if (onClick != null) {
        Modifier
            .clickable(role = Role.Button, interactionSource = interaction, indication = null, onClick = onClick)
            .stylePress(interaction, shape, style = style)
    } else {
        Modifier
    }
    Box(
        modifier
            .heightIn(min = 104.dp)
            .styleSurface(shape = shape, containerColor = tint, style = style)
            .then(clickModifier)
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Column {
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
            MorphDigits(
                value = value,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
            )
            if (detail != null) {
                Spacer(Modifier.height(4.dp))
                Text(
                    detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = statusColor(StatusLevel.INFO),
                )
            }
        }
    }
}

@Composable
private fun SettingsTab(onOpenAppearance: () -> Unit) {
    var selectedKey by rememberSaveable { mutableStateOf("appearance") }
    var switchA by rememberSaveable { mutableStateOf(true) }
    var switchB by rememberSaveable { mutableStateOf(false) }
    val entries = remember {
        listOf(
            SettingsCategoryEntry("appearance", "外观", R.drawable.ic_palette),
            SettingsCategoryEntry("push", "通知", R.drawable.ic_notifications),
            SettingsCategoryEntry("network", "网络", R.drawable.ic_refresh),
            SettingsCategoryEntry("backup", "备份", R.drawable.ic_report),
            SettingsCategoryEntry("guide", "引导", R.drawable.ic_guide),
            SettingsCategoryEntry("about", "关于", R.drawable.ic_level_info),
        )
    }
    val selectedLabel = entries.firstOrNull { it.key == selectedKey }?.label ?: "外观"

    PageColumn(Modifier.fillMaxSize()) {
        item {
            Column(Modifier.padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 4.dp)) {
                TopBarTitle("设置中心", "分类网格 + 分组列表")
            }
        }
        item { SectionHeader("设置分类") }
        item {
            SettingsCategoryGrid(entries = entries, onOpen = { selectedKey = it.key })
        }
        item { SectionHeader("当前分类：$selectedLabel") }
        item {
            SettingsDetailCard(
                selectedLabel = selectedLabel,
                switchA = switchA,
                switchB = switchB,
                onSwitchA = { switchA = it },
                onSwitchB = { switchB = it },
                onOpenAppearance = onOpenAppearance,
            )
        }
        item { NoteText("点击网格中的分类会更新当前卡片；分组列表在 Mochi 下使用真实 MochiListRow 与 MochiListCard。") }
        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun SettingsDetailCard(
    selectedLabel: String,
    switchA: Boolean,
    switchB: Boolean,
    onSwitchA: (Boolean) -> Unit,
    onSwitchB: (Boolean) -> Unit,
    onOpenAppearance: () -> Unit,
) {
    GroupCard {
        SettingsActionRow(
            R.drawable.ic_palette, "打开外观设置",
            "切换皮肤、配色模式、主色与调色板样式",
            trailingIcon = R.drawable.ic_chevron_right,
            onClick = onOpenAppearance,
        )
        RowDivider()
        SettingsSwitchRow(
            R.drawable.ic_notifications, "示例开关 A · $selectedLabel",
            "开关状态由宿主应用维护，库只负责一致的视觉与触感",
            checked = switchA,
            onChange = onSwitchA,
        )
        RowDivider()
        SettingsSwitchRow(
            R.drawable.ic_refresh, "示例开关 B",
            "Miuix / Mochi / COUI / Material 皮肤下使用各自真实控件",
            checked = switchB,
            onChange = onSwitchB,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AppearanceTab(
    appearance: AppearanceSettings,
    onAppearanceChange: (AppearanceSettings) -> Unit,
    frosted: Boolean,
    onFrostedChange: (Boolean) -> Unit,
) {
    val sampleToast = LocalSampleToast.current
    PageColumn(Modifier.fillMaxSize()) {
        item {
            Column(Modifier.padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 4.dp)) {
                TopBarTitle("外观", "皮肤 · 配色 · 调色板 · 底栏")
            }
        }
        item { SectionHeader("皮肤与配色") }
        item {
            GroupCard {
                FolkDropdownRow(
                    title = "皮肤",
                    value = appearance.apkUiStyle.label,
                    summary = stringResource(appearance.apkUiStyle.descriptionRes),
                    icon = R.drawable.ic_palette,
                    options = ApkUiStyle.entries.map { it.label },
                    selectedIndex = appearance.apkUiStyle.ordinal,
                    onSelect = { onAppearanceChange(appearance.copy(apkUiStyle = ApkUiStyle.entries[it])) },
                )
                RowDivider()
                FolkDropdownRow(
                    title = "配色模式",
                    value = stringResource(appearance.colorMode.labelRes),
                    summary = if (appearance.colorMode.monet) {
                        "从系统壁纸取色" + if (appearance.colorMode.followsSystem) "并跟随系统深浅色" else ""
                    } else {
                        "用主色种子生成配色"
                    },
                    icon = R.drawable.ic_brightness,
                    options = ColorMode.entries.map { stringResource(it.labelRes) },
                    selectedIndex = appearance.colorMode.ordinal,
                    onSelect = { onAppearanceChange(appearance.copy(colorMode = ColorMode.entries[it])) },
                )
            }
        }

        item { SectionHeader("主色种子") }
        item {
            GroupCard {
                GroupBlock(Modifier.padding(16.dp)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        KeyColors.all.forEach { option ->
                            KeyColorSwatch(
                                option = option,
                                selected = appearance.keyColor == option.argb,
                                onClick = {
                                    // Wallpaper colours ignore the seed, so picking a seed also
                                    // leaves the Monet modes; otherwise the tap would do nothing.
                                    val mode = appearance.colorMode
                                    val nextMode = when (mode) {
                                        ColorMode.MONET_SYSTEM -> ColorMode.SYSTEM
                                        ColorMode.MONET_LIGHT -> ColorMode.LIGHT
                                        ColorMode.MONET_DARK -> ColorMode.DARK
                                        else -> mode
                                    }
                                    if (mode.monet) {
                                        sampleToast.info("已切换到主色种子配色：壁纸取色不使用主色")
                                    }
                                    onAppearanceChange(appearance.copy(keyColor = option.argb, colorMode = nextMode))
                                },
                            )
                        }
                    }
                }
            }
        }

        item { SectionHeader("调色板") }
        item {
            GroupCard {
                FolkDropdownRow(
                    title = "调色板样式",
                    value = appearance.paletteStyle.label,
                    summary = stringResource(appearance.paletteStyle.descriptionRes),
                    icon = R.drawable.ic_palette,
                    options = PaletteStyleOption.entries.map { it.label },
                    selectedIndex = appearance.paletteStyle.ordinal,
                    onSelect = { onAppearanceChange(appearance.copy(paletteStyle = PaletteStyleOption.entries[it])) },
                )
                RowDivider()
                FolkDropdownRow(
                    title = "颜色规格",
                    value = stringResource(appearance.colorSpec.labelRes),
                    summary = if (appearance.colorSpec == ColorSpecOption.SPEC_2025 && !appearance.paletteStyle.supportsSpec2025) {
                        "M3e 2025 仅支持 TonalSpot / Neutral / Vibrant / Expressive；当前样式会自动回退到 MD3 2021"
                    } else {
                        stringResource(appearance.colorSpec.descriptionRes)
                    },
                    options = ColorSpecOption.entries.map { stringResource(it.labelRes) },
                    selectedIndex = appearance.colorSpec.ordinal,
                    onSelect = { onAppearanceChange(appearance.copy(colorSpec = ColorSpecOption.entries[it])) },
                )
                RowDivider()
                FolkDropdownRow(
                    title = "对比度",
                    value = stringResource(appearance.contrast.labelRes),
                    summary = "对比度越高，文字与控件的明暗差越大",
                    options = ContrastOption.entries.map { stringResource(it.labelRes) },
                    selectedIndex = appearance.contrast.ordinal,
                    onSelect = { onAppearanceChange(appearance.copy(contrast = ContrastOption.entries[it])) },
                )
            }
        }

        item { SectionHeader("悬浮底栏") }
        item {
            GroupCard {
                SettingsSwitchRow(
                    R.drawable.ic_dashboard, "磨砂玻璃底栏",
                    "默认是干净实底胶囊；开启后叠加磨砂玻璃 / Liquid 实时模糊（Android 13+）",
                    checked = frosted,
                    onChange = onFrostedChange,
                )
            }
        }
        item { NoteText("底栏在页面上滑时自动隐藏，向下滑或切换页签时重新出现。外观、底栏开关与引导已读状态会持久化保存。") }
        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun MotionShowcase() {
    var counter by rememberSaveable { mutableIntStateOf(128) }
    var sparks by rememberSaveable { mutableIntStateOf(0) }
    val style = LocalApkUiStyle.current
    val tileShape = styleShapeTile(style)
    val cardShape = styleShapeLg(style)

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(168.dp)
                .clip(cardShape),
        ) {
            AuroraBackground(Modifier.matchParentSize()) {
                Column(
                    Modifier.fillMaxSize().padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        GradientText(
                            "Aurora Gradient",
                            style = MaterialTheme.typography.titleLarge,
                        )
                        ShimmerText(
                            "Shimmer 扫描高亮 · 12 个动效组件",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        AnimatedNumber(
                            value = counter.toFloat(),
                            prefix = "计数 ",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        StyleButton("+42", onClick = { counter += 42 }, primary = true)
                    }
                }
            }
        }

        SpotlightCard(
            modifier = Modifier.fillMaxWidth(),
            shape = tileShape,
            onClick = { counter += 1 },
        ) {
            Column(Modifier.fillMaxWidth().padding(18.dp)) {
                Text(
                    "Spotlight Card",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    "按住或拖动：聚光灯跟随手指，渐变描边点亮，列表滚动不受影响",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        MovingBorderBox(
            modifier = Modifier.fillMaxWidth(),
            shape = tileShape,
        ) {
            Row(
                Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "Moving Border",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        "旋转渐变描边，内容裁剪到任意皮肤形状",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                StyleButton("+10", onClick = { counter += 10 })
            }
        }

        TiltCard3D(
            modifier = Modifier.fillMaxWidth(),
            shape = tileShape,
            onClick = { counter += 5 },
        ) {
            Row(
                Modifier.fillMaxWidth().padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "3D Tilt Card",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        "按住拖动：弹簧倾斜 + 跟随高光（+5 / 次）",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    "$counter",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MagneticBox(
                shape = tileShape,
                onClick = { counter += 1 },
            ) {
                Box(
                    Modifier
                        .clip(tileShape)
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                ) {
                    Text(
                        "Magnetic",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }
            ClickSparkBox(
                modifier = Modifier.weight(1f),
                onClick = { sparks += 1 },
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(tileShape)
                        .background(MaterialTheme.colorScheme.secondaryContainer)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "Click Spark · $sparks",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
            }
        }

        Box(
            Modifier
                .fillMaxWidth()
                .height(112.dp)
                .clip(tileShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest),
        ) {
            DotGridBackground(Modifier.matchParentSize()) {
                Box(
                    Modifier.fillMaxSize().padding(horizontal = 18.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    MarqueeText(
                        "Dot Grid + MarqueeText · 无缝滚动 · 长文案与反向滚动均可配置",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }

        Box(
            Modifier
                .fillMaxWidth()
                .height(112.dp)
                .clip(tileShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest),
        ) {
            MeteorShower(
                modifier = Modifier.matchParentSize(),
                meteorCount = 12,
                color = MaterialTheme.colorScheme.primary,
            ) {
                Box(
                    Modifier.fillMaxSize().padding(16.dp),
                    contentAlignment = Alignment.BottomStart,
                ) {
                    Text(
                        "Meteor Shower",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

/**
 * Keeps a text field visible while the keyboard opens. Compose scrolls to a field when it gains
 * focus, which is before the keyboard starts rising and the list above it shrinks, so a field low
 * in the list would end up covered. [keyboardInset] is the keyboard's bottom inset in pixels.
 */
@Composable
private fun Modifier.keepAboveKeyboard(keyboardInset: IntState): Modifier {
    val requester = remember { BringIntoViewRequester() }
    var focused by remember { mutableStateOf(false) }
    LaunchedEffect(focused) {
        // Every animation frame of the keyboard resizes the list, so re-check after each one.
        if (focused) snapshotFlow { keyboardInset.intValue }.collect { requester.bringIntoView() }
    }
    return onFocusChanged { focused = it.hasFocus }.bringIntoViewRequester(requester)
}

@Composable
private fun P0Showcase() {
    var name by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var invalid by rememberSaveable { mutableStateOf("http://") }
    var search by rememberSaveable { mutableStateOf("") }
    var agreed by rememberSaveable { mutableStateOf(false) }
    var selectedFilter by rememberSaveable { mutableStateOf("全部") }
    var segment by rememberSaveable { mutableIntStateOf(1) }
    var volume by rememberSaveable { mutableFloatStateOf(0.4f) }
    var showConfirm by rememberSaveable { mutableStateOf(false) }
    var dropdownIndex by rememberSaveable { mutableIntStateOf(0) }
    var stepValue by rememberSaveable { mutableIntStateOf(2) }
    var submitting by remember { mutableStateOf(false) }
    var asyncState by remember { mutableStateOf<ApkUiState<String>>(ApkUiState.Content("已连接 · 延迟 42 ms")) }
    // Provided by SampleApp: the host sits at the window root, not in this scrolling item.
    val toastState = LocalSampleToast.current
    // Observed here rather than at the fields: the list's imePadding() consumes the inset inside.
    val keyboard = WindowInsets.ime
    val density = LocalDensity.current
    val keyboardInset = remember { mutableIntStateOf(0) }
    LaunchedEffect(keyboard, density) {
        snapshotFlow { keyboard.getBottom(density) }.collect { keyboardInset.intValue = it }
    }
    LaunchedEffect(submitting) {
        if (submitting) {
            kotlinx.coroutines.delay(900)
            submitting = false
            toastState.success("已提交")
        }
    }

    Box(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            StyleTextField(
                value = name,
                onValueChange = { name = it },
                label = "名称",
                placeholder = "输入设备名称",
                helperText = "用于区分多台设备",
                modifier = Modifier.keepAboveKeyboard(keyboardInset),
            )
            StyleTextField(
                value = invalid,
                onValueChange = { invalid = it },
                label = "服务地址",
                errorText = if (invalid.startsWith("http://")) "请使用 https:// 地址" else null,
                modifier = Modifier.keepAboveKeyboard(keyboardInset),
            )
            StyleSearchField(
                query = search,
                onQueryChange = { search = it },
                modifier = Modifier.keepAboveKeyboard(keyboardInset),
                leadingIcon = {
                    Icon(
                        painter = painterResource(R.drawable.ic_search),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
            )
            StyleTextField(
                value = password,
                onValueChange = { password = it },
                label = "密码",
                isPassword = true,
                singleLine = true,
                modifier = Modifier.keepAboveKeyboard(keyboardInset),
            )
            StyleTextField(
                value = name,
                onValueChange = { name = it },
                label = "设备名称",
                prefix = "FCM-",
                suffix = "号机",
                maxLength = 12,
                showCounter = true,
                clearable = true,
                helperText = "最多 12 个字符",
                modifier = Modifier.keepAboveKeyboard(keyboardInset),
            )
            StyleDropdownField(
                options = listOf("自动", "Wi-Fi 优先", "仅移动网络"),
                selectedIndex = dropdownIndex,
                onSelect = { dropdownIndex = it },
                label = "网络模式",
            )
            StyleFilterChipRow(
                options = listOf("全部", "推送", "连接", "断线"),
                selected = setOf(selectedFilter),
                onSelectionChange = { selection -> selection.firstOrNull()?.let { selectedFilter = it } },
                multiSelect = false,
            )
            StyleStepper(
                value = stepValue,
                onValueChange = { stepValue = it },
                min = 0,
                max = 10,
            )
            StyleCheckbox(
                checked = agreed,
                onCheckedChange = { agreed = it },
                label = if (agreed) "已记住这台设备" else "记住这台设备",
            )
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                listOf("全部", "推送", "连接", "断线").forEach { label ->
                    StyleChip(
                        text = label,
                        selected = selectedFilter == label,
                        onClick = { selectedFilter = label },
                    )
                }
            }
            SegmentedTabs(
                options = listOf("全部", "推送", "连接"),
                selectedIndex = segment,
                onSelect = { segment = it },
                modifier = Modifier.fillMaxWidth(),
            )
            StyleSliderRow(
                label = "通知音量",
                valueText = "${(volume * 100).toInt()}%",
                value = volume,
                onValueChange = { volume = it },
                valueRange = 0f..1f,
            )
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StyleButton(
                    text = "显示 Toast",
                    onClick = {
                        toastState.show(
                            message = "已复制诊断报告",
                            tone = ToastTone.SUCCESS,
                            actionLabel = "撤销",
                        )
                    },
                    primary = true,
                )
                StyleButton(text = "确认弹窗", onClick = { showConfirm = true })
                StyleButton(
                    text = if (submitting) "提交中" else "提交",
                    onClick = { submitting = true },
                    loading = submitting,
                )
            }
            ApkUiNotice(
                title = "网络提示",
                message = "当前 Google 443 不可达时，Firebase token 刷新会失败；开启 TUN 后即可恢复。",
                tone = NoticeTone.WARNING,
                actionLabel = "知道了",
                onAction = { toastState.info("已忽略提示") },
                onDismiss = { toastState.info("提示已关闭") },
            )
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ApkUiBadge("3")
                ApkUiLinearProgress(
                    progress = volume,
                    modifier = Modifier.weight(1f),
                    contentDescription = "通知音量进度",
                )
            }
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ApkUiAvatar("Ada Lovelace")
                ApkUiAvatar("张三", size = 34.dp)
                ApkUiAvatarGroup(names = listOf("A", "B", "C", "D", "E", "F"), size = 32.dp)
                Spacer(Modifier.weight(1f))
                ApkUiStepIndicator(
                    count = 3,
                    current = stepValue.coerceIn(0, 2),
                    // Matches what is drawn: the third step for any value from 2 up.
                    contentDescription = "步骤 ${stepValue.coerceIn(0, 2) + 1} / 3",
                )
            }
            ApkUiLoadMoreFooter(
                loadingMore = false,
                endReached = false,
                onLoadMore = { toastState.info("加载更多示例") },
            )
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SkeletonBlock(Modifier.size(44.dp), shape = CircleShape)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SkeletonBlock(Modifier.fillMaxWidth(0.7f).height(14.dp))
                    SkeletonBlock(Modifier.fillMaxWidth(0.45f).height(11.dp))
                }
            }
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                listOf(
                    "加载" to ApkUiState.Loading,
                    "内容" to ApkUiState.Content("已连接 · 延迟 42 ms"),
                    "空" to ApkUiState.Empty,
                    "错误" to ApkUiState.Error("请求超时"),
                    "离线" to ApkUiState.Offline,
                ).forEach { (label, state) ->
                    StyleChip(
                        text = label,
                        selected = asyncState == state || (state is ApkUiState.Content && asyncState is ApkUiState.Content),
                        onClick = { asyncState = state },
                    )
                }
            }
            Box(Modifier.fillMaxWidth().heightIn(min = 190.dp)) {
                AsyncContent(
                    state = asyncState,
                    onRetry = { asyncState = ApkUiState.Content("已连接 · 延迟 42 ms") },
                ) { data ->
                    Column(
                        Modifier.fillMaxWidth().padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(data, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "AsyncContent 直接接收 ApkUiState：加载骨架 / 内容 / 空 / 错误 / 离线。",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }

    ConfirmDialog(
        visible = showConfirm,
        title = "清除本地缓存？",
        message = "缓存清除后需要重新拉取数据，已保存的设置不会受影响。",
        confirmLabel = "清除",
        dismissLabel = "取消",
        destructive = true,
        onConfirm = { showConfirm = false },
        onDismiss = { showConfirm = false },
    )
}
