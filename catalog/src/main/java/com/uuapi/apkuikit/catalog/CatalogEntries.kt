package com.uuapi.apkuikit.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.uuapi.apkuikit.ActionBottomSheet
import com.uuapi.apkuikit.ApkUiAdaptiveGrid
import com.uuapi.apkuikit.ApkUiAvatar
import com.uuapi.apkuikit.ApkUiAvatarGroup
import com.uuapi.apkuikit.ApkUiBadge
import com.uuapi.apkuikit.ApkUiErrorBlock
import com.uuapi.apkuikit.ApkUiImagePlaceholder
import com.uuapi.apkuikit.ApkUiKitText
import com.uuapi.apkuikit.ApkUiLinearProgress
import com.uuapi.apkuikit.ApkUiLoadMoreFooter
import com.uuapi.apkuikit.ApkUiNotice
import com.uuapi.apkuikit.ApkUiPullRefresh
import com.uuapi.apkuikit.ApkUiScaffold
import com.uuapi.apkuikit.ApkUiState
import com.uuapi.apkuikit.ApkUiStepIndicator
import com.uuapi.apkuikit.ApkUiTextRole
import com.uuapi.apkuikit.AsyncContent
import com.uuapi.apkuikit.ConfirmDialog
import com.uuapi.apkuikit.EmptyState
import com.uuapi.apkuikit.FirstRunGuide
import com.uuapi.apkuikit.FloatingCapsuleBar
import com.uuapi.apkuikit.FloatingNavItem
import com.uuapi.apkuikit.FolkDropdownRow
import com.uuapi.apkuikit.GroupCard
import com.uuapi.apkuikit.GuideStep
import com.uuapi.apkuikit.KeyColorSwatch
import com.uuapi.apkuikit.ListRow
import com.uuapi.apkuikit.MorphDigits
import com.uuapi.apkuikit.NoteText
import com.uuapi.apkuikit.NoticeTone
import com.uuapi.apkuikit.Pill
import com.uuapi.apkuikit.RowDivider
import com.uuapi.apkuikit.RowSummary
import com.uuapi.apkuikit.RowTitle
import com.uuapi.apkuikit.SectionHeader
import com.uuapi.apkuikit.SegmentedTabs
import com.uuapi.apkuikit.SettingsActionRow
import com.uuapi.apkuikit.SettingsCategoryEntry
import com.uuapi.apkuikit.SettingsCategoryGrid
import com.uuapi.apkuikit.SettingsSwitchRow
import com.uuapi.apkuikit.SheetAction
import com.uuapi.apkuikit.SkeletonBlock
import com.uuapi.apkuikit.SkeletonList
import com.uuapi.apkuikit.StatusTag
import com.uuapi.apkuikit.StyleBottomSheet
import com.uuapi.apkuikit.StyleButton
import com.uuapi.apkuikit.StyleCheckbox
import com.uuapi.apkuikit.StyleChip
import com.uuapi.apkuikit.StyleColorPicker
import com.uuapi.apkuikit.StyleColorSwatchGrid
import com.uuapi.apkuikit.StyleDropdownField
import com.uuapi.apkuikit.StyleFilterChipRow
import com.uuapi.apkuikit.StyleIcon
import com.uuapi.apkuikit.StyleRadioButton
import com.uuapi.apkuikit.StyleRowIcon
import com.uuapi.apkuikit.StyleSearchField
import com.uuapi.apkuikit.StyleSlider
import com.uuapi.apkuikit.StyleSliderRow
import com.uuapi.apkuikit.StyleStepper
import com.uuapi.apkuikit.StyleSwitch
import com.uuapi.apkuikit.StyleTextField
import com.uuapi.apkuikit.TopBarTitle
import com.uuapi.apkuikit.WaveChart
import com.uuapi.apkuikit.glassEffect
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
import com.uuapi.apkuikit.rememberWindowWidthClass
import com.uuapi.apkuikit.theme.AppearanceSettings
import com.uuapi.apkuikit.theme.KeyColors
import com.uuapi.apkuikit.theme.LocalApkUiStyle
import com.uuapi.apkuikit.theme.StatusLevel
import com.uuapi.apkuikit.theme.statusColor
import com.uuapi.apkuikit.theme.styleDialogShape
import com.uuapi.apkuikit.theme.styleShapeLg
import com.uuapi.apkuikit.theme.styleShapeTile

/** Category ids used by the catalog filters, in display order. */
object CatalogCategory {
    const val START = "快速开始"
    const val INPUT = "输入与选择"
    const val LIST = "列表与设置"
    const val FEEDBACK = "反馈与状态"
    const val MEDIA = "展示与媒体"
    const val ASSETS = "素材资源"
    const val LAYOUT = "布局与导航"
    const val THEME = "主题与配色"
    const val MOTION = "动效"
    const val OVERLAY = "弹层与引导"
    const val RECIPES = "成品区块"
    const val FRAMEWORKS = "界面框架"
    const val TEMPLATES = "页面模板"

    val all = listOf(START, INPUT, LIST, FEEDBACK, MEDIA, ASSETS, LAYOUT, THEME, MOTION, OVERLAY, RECIPES, FRAMEWORKS, TEMPLATES)
}

/**
 * One pickable component in the material library: what it is for, a live preview rendered in
 * the current skin, and the snippet to paste into a host app.
 */
data class CatalogEntry(
    val id: String,
    val name: String,
    val category: String,
    val description: String,
    val code: String,
    val preview: @Composable () -> Unit,
)

/** Every catalog entry, grouped by category order. */
val catalogEntries: List<CatalogEntry> = listOf(
    // ── 快速开始 ────────────────────────────────────────────────
    CatalogEntry(
        id = "quick-start",
        name = "三步接入",
        category = CatalogCategory.START,
        description = "在 JitPack 添加依赖，Application 初始化一次，用 ApkUiKitTheme 包住页面即可开始挑选组件。",
        code = """// 1. settings.gradle.kts
dependencyResolutionManagement {
    repositories {
        google(); mavenCentral(); maven("https://jitpack.io")
    }
}
// 2. app/build.gradle.kts
implementation("com.github.uuapi:apkuikit:0.12.1")
// 3. Application.onCreate()
ApkUiKit.initialize()
// 4. 页面入口
ApkUiKitTheme(appearance = appearance) { MyScreen() }""",
        preview = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickStartStep("1", "添加依赖", "com.github.uuapi:apkuikit:0.12.1")
                QuickStartStep("2", "初始化", "Application.onCreate() 调用 ApkUiKit.initialize()")
                QuickStartStep("3", "包住页面", "ApkUiKitTheme(appearance) { … } 后复制下方任意组件")
            }
        },
    ),

    // ── 输入与选择 ──────────────────────────────────────────────
    CatalogEntry(
        id = "style-button",
        name = "StyleButton",
        category = CatalogCategory.INPUT,
        description = "四皮肤统一按钮：主要 / 次要 / 图标 / 加载态，按压反馈自动跟随当前皮肤。",
        code = """StyleButton(text = "主要操作", onClick = { save() }, primary = true)
StyleButton(text = "次要操作", onClick = { cancel() })
StyleButton(text = "提交中", onClick = {}, loading = true)
StyleButton(text = "复制", icon = R.drawable.ic_copy, onClick = { copy() })""",
        preview = { StyleButtonPreview() },
    ),
    CatalogEntry(
        id = "style-text-field",
        name = "StyleTextField",
        category = CatalogCategory.INPUT,
        description = "统一输入框：标签、占位、辅助文案、错误态、清除按钮、字数统计与前后缀。",
        code = """var text by remember { mutableStateOf("") }
StyleTextField(
    value = text,
    onValueChange = { text = it },
    label = "邮箱",
    placeholder = "name@example.com",
    helperText = "用于接收通知",
    clearable = true,
)""",
        preview = { StyleTextFieldPreview() },
    ),
    CatalogEntry(
        id = "style-search-field",
        name = "StyleSearchField",
        category = CatalogCategory.INPUT,
        description = "胶囊搜索框：搜索 IME 动作，非空时显示清除按钮。",
        code = """var query by remember { mutableStateOf("") }
StyleSearchField(
    query = query,
    onQueryChange = { query = it },
    placeholder = "搜索组件 / 标签",
    onSearch = { submit(query) },
)""",
        preview = { StyleSearchFieldPreview() },
    ),
    CatalogEntry(
        id = "style-checkbox",
        name = "StyleCheckbox",
        category = CatalogCategory.INPUT,
        description = "带可选标签的整行复选目标，勾选动画尊重系统减弱动效设置。",
        code = """var checked by remember { mutableStateOf(true) }
StyleCheckbox(
    checked = checked,
    onCheckedChange = { checked = it },
    label = "记住登录状态",
)""",
        preview = { StyleCheckboxPreview() },
    ),
    CatalogEntry(
        id = "style-chip",
        name = "StyleChip",
        category = CatalogCategory.INPUT,
        description = "单选 / 多选筛选胶囊，按压与选中态随皮肤变化。",
        code = """var selected by remember { mutableStateOf(0) }
Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    listOf("全部", "未读", "已归档").forEachIndexed { index, label ->
        StyleChip(
            text = label,
            selected = selected == index,
            onClick = { selected = index },
        )
    }
}""",
        preview = { StyleChipPreview() },
    ),
    CatalogEntry(
        id = "style-filter-chip-row",
        name = "StyleFilterChipRow",
        category = CatalogCategory.INPUT,
        description = "自动换行的筛选胶囊组，支持单选或多选。",
        code = """var selected by remember { mutableStateOf(setOf("设计")) }
StyleFilterChipRow(
    options = listOf("设计", "开发", "产品", "运营"),
    selected = selected,
    onSelectionChange = { selected = it },
)""",
        preview = { StyleFilterChipRowPreview() },
    ),
    CatalogEntry(
        id = "segmented-tabs",
        name = "SegmentedTabs",
        category = CatalogCategory.INPUT,
        description = "2–5 段分段控件，弹簧指示器切换选中段。",
        code = """var index by remember { mutableIntStateOf(0) }
SegmentedTabs(
    options = listOf("日", "周", "月"),
    selectedIndex = index,
    onSelect = { index = it },
)""",
        preview = { SegmentedTabsPreview() },
    ),
    CatalogEntry(
        id = "style-slider-row",
        name = "StyleSliderRow",
        category = CatalogCategory.INPUT,
        description = "带标题与数值文本的皮肤色滑杆行。",
        code = """var value by remember { mutableFloatStateOf(0.4f) }
StyleSliderRow(
    label = "音量",
    valueText = (value * 100).toInt().toString() + "%",
    value = value,
    onValueChange = { value = it },
)""",
        preview = { StyleSliderRowPreview() },
    ),
    CatalogEntry(
        id = "style-dropdown-field",
        name = "StyleDropdownField",
        category = CatalogCategory.INPUT,
        description = "只读样式下拉选择框，四皮肤形状与主题色一致。",
        code = """var index by remember { mutableIntStateOf(0) }
StyleDropdownField(
    options = listOf("跟随系统", "浅色", "深色"),
    selectedIndex = index,
    onSelect = { index = it },
    label = "外观模式",
)""",
        preview = { StyleDropdownFieldPreview() },
    ),
    CatalogEntry(
        id = "style-stepper",
        name = "StyleStepper",
        category = CatalogCategory.INPUT,
        description = "数量 / 步进器，到达边界自动禁用对应按钮。",
        code = """var count by remember { mutableIntStateOf(1) }
StyleStepper(
    value = count,
    onValueChange = { count = it },
    min = 0,
    max = 10,
)""",
        preview = { StyleStepperPreview() },
    ),
    CatalogEntry(
        id = "style-switch",
        name = "StyleSwitch",
        category = CatalogCategory.INPUT,
        description = "皮肤化开关：COUI / MIUIX / Mochi 使用各自原生开关，Material 使用 M3 Switch。",
        code = """var on by remember { mutableStateOf(true) }
StyleSwitch(
    checked = on,
    onCheckedChange = { on = it },
)""",
        preview = { StyleSwitchPreview() },
    ),
    CatalogEntry(
        id = "style-radio-button",
        name = "StyleRadioButton",
        category = CatalogCategory.INPUT,
        description = "单选指示器，没有文字槽位，通常与可点击的 Row 或列表行组合使用。",
        code = """var selected by remember { mutableIntStateOf(0) }
Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
    listOf("标准", "高清", "原画").forEachIndexed { index, label ->
        Row(
            Modifier
                .fillMaxWidth()
                .clickable { selected = index }
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            StyleRadioButton(selected = selected == index)
            Text(label)
        }
    }
}""",
        preview = { StyleRadioButtonPreview() },
    ),
    CatalogEntry(
        id = "style-slider",
        name = "StyleSlider",
        category = CatalogCategory.INPUT,
        description = "皮肤色滑杆，支持取值区间、步进与取值完成回调。",
        code = """var value by remember { mutableFloatStateOf(0.3f) }
StyleSlider(
    value = value,
    onValueChange = { value = it },
    valueRange = 0f..1f,
)""",
        preview = { StyleSliderPreview() },
    ),
    CatalogEntry(
        id = "style-color-picker",
        name = "StyleColorPicker",
        category = CatalogCategory.INPUT,
        description = "受控 HSV 选色器：饱和度 / 明度面板 + 色相滑杆 + 预设色板，保留 alpha。",
        code = """var color by remember { mutableStateOf(Color(0xFF3F51B5)) }
StyleColorPicker(
    color = color,
    onColorChange = { color = it },
)""",
        preview = { StyleColorPickerPreview() },
    ),
    CatalogEntry(
        id = "style-color-swatch-grid",
        name = "StyleColorSwatchGrid",
        category = CatalogCategory.INPUT,
        description = "48dp 色块网格，单选语义、禁用态，适合主题色或标签色选择。",
        code = """var picked by remember { mutableStateOf(KeyColors.all.first().color) }
StyleColorSwatchGrid(
    colors = KeyColors.all.map { it.color },
    selectedColor = picked,
    onColorSelected = { picked = it },
)""",
        preview = { StyleColorSwatchGridPreview() },
    ),

    // ── 列表与设置 ──────────────────────────────────────────────
    CatalogEntry(
        id = "settings-rows",
        name = "GroupCard · SettingsSwitchRow / SettingsActionRow",
        category = CatalogCategory.LIST,
        description = "分组设置卡片骨架，开关行与动作行自动映射到当前皮肤的真实列表组件。",
        code = """var enabled by remember { mutableStateOf(true) }
GroupCard {
    SettingsSwitchRow(
        icon = R.drawable.ic_notifications,
        title = "通知",
        summary = "接收更新提醒",
        checked = enabled,
        onChange = { enabled = it },
    )
    RowDivider()
    SettingsActionRow(
        icon = R.drawable.ic_settings,
        title = "高级设置",
        summary = "网络、存储与权限",
        trailingIcon = R.drawable.ic_chevron_right,
        onClick = { openSettings() },
    )
}""",
        preview = { SettingsRowsPreview() },
    ),
    CatalogEntry(
        id = "folk-dropdown-row",
        name = "FolkDropdownRow",
        category = CatalogCategory.LIST,
        description = "设置项下拉行：左侧标题与说明，右侧当前值；各皮肤使用各自的原生下拉。",
        code = """var index by remember { mutableIntStateOf(0) }
val options = listOf("COUI", "MIUIX", "Mochi", "Material")
GroupCard {
    FolkDropdownRow(
        title = "皮肤",
        summary = "切换四套真实组件皮肤",
        value = options[index],
        options = options,
        selectedIndex = index,
        onSelect = { index = it },
    )
}""",
        preview = { FolkDropdownRowPreview() },
    ),
    CatalogEntry(
        id = "list-row",
        name = "ListRow",
        category = CatalogCategory.LIST,
        description = "通用设置列表行，可组合标题、说明、前导图标与尾部插槽。",
        code = """GroupCard {
    ListRow(
        headline = { RowTitle("深色模式") },
        supporting = { RowSummary("跟随系统自动切换") },
        leading = { StyleRowIcon(R.drawable.ic_brightness) },
        trailing = { StyleIcon(R.drawable.ic_chevron_right, null) },
        onClick = { openAppearance() },
    )
}""",
        preview = { ListRowPreview() },
    ),
    CatalogEntry(
        id = "settings-category-grid",
        name = "SettingsCategoryGrid",
        category = CatalogCategory.LIST,
        description = "图标分类网格，默认 4 列，短行自动补齐权重，适合设置首页入口。",
        code = """SettingsCategoryGrid(
    entries = listOf(
        SettingsCategoryEntry("wifi", "网络", R.drawable.ic_nav_status),
        SettingsCategoryEntry("display", "显示", R.drawable.ic_brightness),
        SettingsCategoryEntry("apps", "应用", R.drawable.ic_nav_apps),
        SettingsCategoryEntry("sound", "声音", R.drawable.ic_notifications),
    ),
    onOpen = { entry -> open(entry.key) },
)""",
        preview = { SettingsCategoryGridPreview() },
    ),

    // ── 反馈与状态 ──────────────────────────────────────────────
    CatalogEntry(
        id = "status-tag",
        name = "StatusTag",
        category = CatalogCategory.FEEDBACK,
        description = "正常 / 注意 / 异常 / 无法检测的语义状态标签，语义色不随壁纸偏色。",
        code = """Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    StatusTag("正常", StatusLevel.OK)
    StatusTag("注意", StatusLevel.WARN)
    StatusTag("异常", StatusLevel.FAIL)
    StatusTag("未知", StatusLevel.UNKNOWN)
}""",
        preview = { StatusTagPreview() },
    ),
    CatalogEntry(
        id = "pill",
        name = "Pill",
        category = CatalogCategory.FEEDBACK,
        description = "紧凑胶囊属性标签，容器色与内容色由调用方指定。",
        code = """Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    Pill(
        text = "四皮肤",
        container = MaterialTheme.colorScheme.tertiaryContainer,
        content = MaterialTheme.colorScheme.onTertiaryContainer,
    )
    Pill(
        text = "Pill",
        container = MaterialTheme.colorScheme.secondaryContainer,
        content = MaterialTheme.colorScheme.onSecondaryContainer,
    )
}""",
        preview = { PillPreview() },
    ),
    CatalogEntry(
        id = "apkui-notice",
        name = "ApkUiNotice",
        category = CatalogCategory.FEEDBACK,
        description = "页内常驻通知横幅，支持 INFO / SUCCESS / WARNING / ERROR、操作与关闭。",
        code = """ApkUiNotice(
    title = "同步完成",
    message = "配置已同步到云端",
    tone = NoticeTone.SUCCESS,
    actionLabel = "查看",
    onAction = { openDetails() },
    onDismiss = { hideNotice() },
)""",
        preview = { ApkUiNoticePreview() },
    ),
    CatalogEntry(
        id = "apkui-badge",
        name = "ApkUiBadge",
        category = CatalogCategory.FEEDBACK,
        description = "计数徽标，默认使用错误色容器，可自定义容器与内容色。",
        code = """ApkUiBadge("3")""",
        preview = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StyleIcon(R.drawable.ic_notifications, contentDescription = null, modifier = Modifier.size(28.dp))
                ApkUiBadge("3")
                ApkUiBadge("99+")
            }
        },
    ),
    CatalogEntry(
        id = "apkui-linear-progress",
        name = "ApkUiLinearProgress",
        category = CatalogCategory.FEEDBACK,
        description = "皮肤形进度条，支持确定进度与不确定动画。",
        code = """ApkUiLinearProgress(progress = 0.6f)
ApkUiLinearProgress(progress = 0f, indeterminate = true)""",
        preview = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ApkUiLinearProgress(progress = 0.6f)
                ApkUiLinearProgress(progress = 0f, indeterminate = true)
            }
        },
    ),
    CatalogEntry(
        id = "apkui-step-indicator",
        name = "ApkUiStepIndicator",
        category = CatalogCategory.FEEDBACK,
        description = "多步骤进度指示，适合引导页与表单分步。",
        code = """ApkUiStepIndicator(count = 4, current = 1)""",
        preview = { ApkUiStepIndicator(count = 4, current = 1) },
    ),
    CatalogEntry(
        id = "empty-state",
        name = "EmptyState",
        category = CatalogCategory.FEEDBACK,
        description = "图标 + 标题 + 说明 + 可选操作按钮的空状态面板。",
        code = """EmptyState(
    icon = R.drawable.ic_search,
    title = "没有找到匹配内容",
    description = "试试更短的关键词，或清除筛选条件。",
    actionLabel = "清除筛选",
    onAction = { query = "" },
)""",
        preview = { EmptyStatePreview() },
    ),
    CatalogEntry(
        id = "skeleton-block",
        name = "SkeletonBlock",
        category = CatalogCategory.FEEDBACK,
        description = "流光骨架占位块，关闭动效时保持静态。",
        code = """Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    SkeletonBlock(Modifier.fillMaxWidth().height(18.dp))
    SkeletonBlock(Modifier.fillMaxWidth(0.7f).height(18.dp))
    SkeletonBlock(Modifier.size(56.dp))
}""",
        preview = { SkeletonBlockPreview() },
    ),
    CatalogEntry(
        id = "apkui-error-block",
        name = "ApkUiErrorBlock",
        category = CatalogCategory.FEEDBACK,
        description = "页面内局部错误块，而非整屏错误，支持重试回调。",
        code = """ApkUiErrorBlock(
    message = "网络请求失败，请检查连接后重试",
    onRetry = { reload() },
)""",
        preview = { ApkUiErrorBlockPreview() },
    ),
    CatalogEntry(
        id = "confirm-dialog",
        name = "ConfirmDialog",
        category = CatalogCategory.FEEDBACK,
        description = "标题 / 正文 / 取消 / 确认；destructive 使用错误色确认胶囊，可禁用确认。",
        code = """var visible by remember { mutableStateOf(false) }
StyleButton(text = "删除项目", onClick = { visible = true })
if (visible) {
    ConfirmDialog(
        visible = true,
        title = "删除项目",
        message = "删除后无法恢复，确定继续吗？",
        destructive = true,
        confirmLabel = "删除",
        onConfirm = { visible = false; delete() },
        onDismiss = { visible = false },
    )
}""",
        preview = { ConfirmDialogPreview() },
    ),
    CatalogEntry(
        id = "toast",
        name = "ToastHost",
        category = CatalogCategory.FEEDBACK,
        description = "队列式底部提示：自动消失、可取消、支持撤销操作；宿主需在页面外层提供一次。",
        code = """// 页面外层提供一次宿主
val toast = rememberToastHostState()
Box(Modifier.fillMaxSize()) {
    Content()
    ToastHost(state = toast, modifier = Modifier.align(Alignment.BottomCenter))
}
// 任意位置触发
toast.success("已保存")
toast.show("已移到回收站", actionLabel = "撤销", onAction = { restore() })""",
        preview = { ToastPreview() },
    ),

    CatalogEntry(
        id = "skeleton-list",
        name = "SkeletonList",
        category = CatalogCategory.FEEDBACK,
        description = "默认列表骨架屏：头像圆 + 两行条，行数可调，关闭动效时保持静态。",
        code = """SkeletonList(rows = 4)""",
        preview = { SkeletonListPreview() },
    ),
    CatalogEntry(
        id = "apkui-load-more-footer",
        name = "ApkUiLoadMoreFooter",
        category = CatalogCategory.FEEDBACK,
        description = "列表底部加载更多页脚：加载按钮 / 加载中 / 已到末尾三种状态自动切换。",
        code = """ApkUiLoadMoreFooter(
    loadingMore = loadingMore,
    endReached = endReached,
    onLoadMore = { loadNextPage() },
)""",
        preview = { ApkUiLoadMoreFooterPreview() },
    ),
    CatalogEntry(
        id = "async-content",
        name = "AsyncContent · ApkUiState",
        category = CatalogCategory.FEEDBACK,
        description = "统一异步状态渲染：Loading / Content / Empty / Error / Offline，各分支可单独覆写。",
        code = """val state: ApkUiState<List<Item>> = uiState
AsyncContent(
    state = state,
    onRetry = { reload() },
) { data ->
    ItemList(data)
}""",
        preview = { AsyncContentPreview() },
    ),

    // ── 展示与媒体 ──────────────────────────────────────────────
    CatalogEntry(
        id = "apkui-avatar",
        name = "ApkUiAvatar / ApkUiAvatarGroup",
        category = CatalogCategory.MEDIA,
        description = "首字母头像与头像堆叠组，可传入自定义图片插槽。",
        code = """Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
    ApkUiAvatar(name = "林晓")
    ApkUiAvatar(name = "Chen Yu", size = 44.dp)
    ApkUiAvatarGroup(names = listOf("林晓", "Chen Yu", "王敏", "Alex", "赵磊"))
}""",
        preview = { ApkUiAvatarPreview() },
    ),
    CatalogEntry(
        id = "wave-chart",
        name = "WaveChart",
        category = CatalogCategory.MEDIA,
        description = "平滑波线 + 渐变填充 + 插值动画的数据图表，带无障碍描述。",
        code = """WaveChart(
    label = "按小时分布 · 全天",
    value = "24 条",
    samples = listOf(3f, 5f, 4f, 7f, 6f, 9f, 8f, 12f, 10f, 14f, 11f, 16f),
    color = MaterialTheme.colorScheme.primary,
)""",
        preview = { WaveChartPreview() },
    ),
    CatalogEntry(
        id = "morph-digits",
        name = "MorphDigits",
        category = CatalogCategory.MEDIA,
        description = "指标变化时逐位上下滑动切换数字，适合仪表盘与计数器。",
        code = """var value by remember { mutableIntStateOf(128) }
Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
    MorphDigits(
        value = value.toString(),
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.SemiBold,
    )
    StyleButton(text = "+1", onClick = { value++ })
}""",
        preview = { MorphDigitsPreview() },
    ),
    CatalogEntry(
        id = "animated-number",
        name = "AnimatedNumber",
        category = CatalogCategory.MEDIA,
        description = "数值平滑过渡动画，可设置小数位、前后缀与样式。",
        code = """var target by remember { mutableFloatStateOf(75f) }
Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
    AnimatedNumber(
        value = target,
        suffix = "%",
        style = MaterialTheme.typography.headlineMedium,
    )
    StyleButton(text = "切换", onClick = { target = if (target == 75f) 92f else 75f })
}""",
        preview = { AnimatedNumberPreview() },
    ),

    CatalogEntry(
        id = "apkui-kit-text",
        name = "ApkUiKitText · ApkUiTextRole",
        category = CatalogCategory.MEDIA,
        description = "角色化文本：把字重 / 字号 / 颜色交给皮肤排版，一套代码在四皮肤下都协调。",
        code = """ApkUiKitText("页面标题", ApkUiTextRole.PageTitle)
ApkUiKitText(
    "辅助说明",
    ApkUiTextRole.Note,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
)""",
        preview = { ApkUiKitTextPreview() },
    ),
    CatalogEntry(
        id = "apkui-image-placeholder",
        name = "ApkUiImagePlaceholder",
        category = CatalogCategory.MEDIA,
        description = "图片加载前的皮肤化占位块，尺寸由 modifier 决定。",
        code = """ApkUiImagePlaceholder(
    modifier = Modifier.fillMaxWidth().height(180.dp),
    contentDescription = "封面图占位",
)""",
        preview = { ApkUiImagePlaceholderPreview() },
    ),

    CatalogEntry(
        id = "style-icon",
        name = "StyleIcon · 图标",
        category = CatalogCategory.MEDIA,
        description = "皮肤感知图标：四皮肤各自的原生渲染，示例工程内置一组常用 drawable 可直接复制引用。",
        code = """StyleIcon(
    icon = R.drawable.ic_search,
    contentDescription = "搜索",
    modifier = Modifier.size(24.dp),
)
// 设置列表里的 24dp 前导图标
StyleRowIcon(R.drawable.ic_settings)""",
        preview = { StyleIconPreview() },
    ),

    // ── 布局与导航 ──────────────────────────────────────────────
    CatalogEntry(
        id = "apkui-scaffold",
        name = "ApkUiScaffold",
        category = CatalogCategory.LAYOUT,
        description = "页面壳：导航图标 + 标题/副标题 + actions + 限宽居中内容 + 可选底栏，安全区只应用一次。",
        code = """ApkUiScaffold(
    title = "详情",
    subtitle = "副标题",
    navigationIcon = {
        IconButton(onClick = { back() }) {
            Icon(
                painterResource(R.drawable.ic_arrow_back),
                contentDescription = "返回",
            )
        }
    },
) { padding ->
    PageColumn(Modifier.fillMaxSize().padding(padding)) {
        // 页面内容
    }
}""",
        preview = { ApkUiScaffoldPreview() },
    ),
    CatalogEntry(
        id = "floating-capsule-bar",
        name = "FloatingCapsuleBar",
        category = CatalogCategory.LAYOUT,
        description = "悬浮胶囊底栏：滑动指示器、徽标与可选毛玻璃；配合滚动自动显隐。",
        code = """val visibility = rememberBottomBarVisibility()
Box(Modifier.fillMaxSize().nestedScroll(visibility.connection)) {
    Content()
    AnimatedVisibility(
        visible = visibility.visible,
        modifier = Modifier.align(Alignment.BottomCenter),
    ) {
        FloatingCapsuleBar(
            items = listOf(
                FloatingNavItem(R.drawable.ic_nav_status, "状态"),
                FloatingNavItem(R.drawable.ic_nav_apps, "应用", badge = 2),
                FloatingNavItem(R.drawable.ic_palette, "外观"),
            ),
            selectedIndex = tab,
            onSelect = { tab = it },
        )
    }
}""",
        preview = { FloatingCapsuleBarPreview() },
    ),
    CatalogEntry(
        id = "apkui-pull-refresh",
        name = "ApkUiPullRefresh",
        category = CatalogCategory.LAYOUT,
        description = "下拉刷新手势封装，和 ApkUiState.Content.refreshing 配合使用。",
        code = """ApkUiPullRefresh(
    isRefreshing = state.refreshing,
    onRefresh = { viewModel.refresh() },
) {
    PageColumn(Modifier.fillMaxSize()) { /* 列表内容 */ }
}""",
        preview = { ApkUiPullRefreshPreview() },
    ),
    CatalogEntry(
        id = "apkui-adaptive-grid",
        name = "ApkUiAdaptiveGrid",
        category = CatalogCategory.LAYOUT,
        description = "自适应网格：按单元格最小宽度自动决定列数，手机单列、平板多列。",
        code = """ApkUiAdaptiveGrid(minCellWidth = 180.dp) {
    items(cards) { card ->
        CardTile(card)
    }
}""",
        preview = { ApkUiAdaptiveGridPreview() },
    ),
    CatalogEntry(
        id = "window-width-class",
        name = "WindowWidthClass",
        category = CatalogCategory.LAYOUT,
        description = "响应式断点：compact / medium / expanded / large / xlarge，并提供列数、边距与分栏数。",
        code = """val widthClass = rememberWindowWidthClass()
val columns = widthClass.gridColumns        // 4 / 8 / 12
val margin = widthClass.horizontalMarginDp  // 页面左右边距
val panes = widthClass.paneCount            // 列表-详情是否分栏""",
        preview = { WindowWidthClassPreview() },
    ),
    CatalogEntry(
        id = "liquid-glass",
        name = "毛玻璃材质 · glassEffect",
        category = CatalogCategory.LAYOUT,
        description = "液态玻璃材质：实时模糊（Android 13+）+ 膜层高光 / 镜面光条 / 内发光 / 描边。",
        code = """val liquid = rememberGlassLiquidState()
val blurAvailable = isRealTimeBlurAvailable()
Box(
    Modifier
        .fillMaxSize()
        .liquefiableBackdrop(if (blurAvailable) liquid else null),
) {
    Content()
    FloatingCapsuleBar(
        items = items,
        selectedIndex = tab,
        onSelect = { tab = it },
        frosted = true,
        liquidState = if (blurAvailable) liquid else null,
    )
}""",
        preview = { LiquidGlassPreview() },
    ),
    CatalogEntry(
        id = "top-bar-title",
        name = "TopBarTitle · SectionHeader · NoteText",
        category = CatalogCategory.LAYOUT,
        description = "页面标题、分组标题与说明文字三个基础排版件，字号与间距随皮肤变化。",
        code = """TopBarTitle("页面标题", "顶部标题与副标题")
SectionHeader("分组标题")
NoteText("分组说明或页脚提示文字。")""",
        preview = { TopBarTextPreview() },
    ),

    // ── 主题与配色 ──────────────────────────────────────────────
    CatalogEntry(
        id = "apkui-kit-theme",
        name = "ApkUiKitTheme · 四皮肤",
        category = CatalogCategory.THEME,
        description = "一个主题入口管理四套真实皮肤：同一份页面代码切换皮肤不丢状态。",
        code = """var appearance by remember { mutableStateOf(AppearanceSettings()) }
ApkUiKitTheme(appearance = appearance) {
    MyScreen(
        onSwitchStyle = { style ->
            appearance = appearance.copy(apkUiStyle = style)
        },
    )
}""",
        preview = { ThemeSkinsPreview() },
    ),
    CatalogEntry(
        id = "appearance-settings",
        name = "AppearanceSettings · 配色引擎",
        category = CatalogCategory.THEME,
        description = "唯一外观状态：皮肤、深浅色 / 壁纸取色 / AMOLED、主色种子、调色板样式、颜色规范与对比度。",
        code = """AppearanceSettings(
    apkUiStyle = ApkUiStyle.MOCHI,
    colorMode = ColorMode.MONET_SYSTEM,
    keyColor = KeyColors.DEFAULT_SEED,
    paletteStyle = PaletteStyleOption.TONAL_SPOT,
    colorSpec = ColorSpecOption.SPEC_2025,
    contrast = ContrastOption.STANDARD,
)""",
        preview = { AppearanceSettingsPreview() },
    ),
    CatalogEntry(
        id = "key-colors",
        name = "KeyColorSwatch · 主色种子",
        category = CatalogCategory.THEME,
        description = "15 个 Material 主色种子色板，点选后整棵页面树按新种子重新配色。",
        code = """KeyColors.all.forEach { option ->
    KeyColorSwatch(
        option = option,
        selected = keyColor == option.argb,
        onClick = { keyColor = option.argb },
    )
}""",
        preview = { KeyColorsPreview() },
    ),
    CatalogEntry(
        id = "color-tokens",
        name = "配色令牌 · colorScheme / 状态色",
        category = CatalogCategory.THEME,
        description = "语义化颜色令牌：主题色、容器色与不随壁纸偏色的状态色，深浅色自动切换。",
        code = """MaterialTheme.colorScheme.primary
MaterialTheme.colorScheme.primaryContainer
MaterialTheme.colorScheme.surfaceContainer
MaterialTheme.colorScheme.onSurfaceVariant

// 语义状态色：OK / WARN / FAIL / UNKNOWN / INFO
statusColor(StatusLevel.OK)
statusColor(StatusLevel.FAIL)""",
        preview = { ColorTokensPreview() },
    ),

    CatalogEntry(
        id = "style-shapes",
        name = "皮肤形状 · styleShapeLg / styleShapeTile",
        category = CatalogCategory.THEME,
        description = "当前皮肤对应的圆角形状：大卡片、方块与弹窗各有独立形状，按压反馈也随之变化。",
        code = """val shapeLg = styleShapeLg(LocalApkUiStyle.current)
val shapeTile = styleShapeTile(LocalApkUiStyle.current)
val shapeDialog = styleDialogShape(LocalApkUiStyle.current)

Box(
    Modifier
        .clip(shapeLg)
        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
) { /* 卡片内容 */ }""",
        preview = { StyleShapesPreview() },
    ),

    // ── 动效 ────────────────────────────────────────────────────
    CatalogEntry(
        id = "spotlight-card",
        name = "SpotlightCard",
        category = CatalogCategory.MOTION,
        description = "聚光卡片：按压 / 划过时高光跟随触点，适合强调入口与卡片。",
        code = """SpotlightCard(onClick = { open() }) {
    Column(Modifier.padding(18.dp)) {
        Text("聚光卡片", style = MaterialTheme.typography.titleMedium)
        Text("高光跟随触点移动", style = MaterialTheme.typography.bodySmall)
    }
}""",
        preview = { SpotlightCardPreview() },
    ),
    CatalogEntry(
        id = "tilt-card-3d",
        name = "TiltCard3D",
        category = CatalogCategory.MOTION,
        description = "3D 倾斜卡片，随触点产生透视倾斜与反光，适合精品展示位。",
        code = """TiltCard3D(onClick = { open() }) {
    Column(Modifier.padding(18.dp)) {
        Text("3D 倾斜卡片", style = MaterialTheme.typography.titleMedium)
        Text("按住并滑动查看效果", style = MaterialTheme.typography.bodySmall)
    }
}""",
        preview = { TiltCard3DPreview() },
    ),
    CatalogEntry(
        id = "magnetic-box",
        name = "MagneticBox",
        category = CatalogCategory.MOTION,
        description = "磁吸容器：靠近触点时会轻微跟随位移，并弹簧回弹。",
        code = """MagneticBox(onClick = { open() }) {
    Box(Modifier.padding(horizontal = 22.dp, vertical = 16.dp)) {
        Text("磁吸按钮", style = MaterialTheme.typography.titleMedium)
    }
}""",
        preview = { MagneticBoxPreview() },
    ),
    CatalogEntry(
        id = "gradient-text",
        name = "GradientText",
        category = CatalogCategory.MOTION,
        description = "渐变动画文字，颜色默认取当前主题的主色与三级色。",
        code = """GradientText(
    text = "渐变文字 Gradient",
    style = MaterialTheme.typography.titleLarge,
)""",
        preview = { GradientTextPreview() },
    ),
    CatalogEntry(
        id = "shimmer-text",
        name = "ShimmerText",
        category = CatalogCategory.MOTION,
        description = "微光扫过文字，适合加载提示与 AI 生成状态。",
        code = """ShimmerText(
    text = "正在生成中…",
    style = MaterialTheme.typography.titleMedium,
)""",
        preview = { ShimmerTextPreview() },
    ),
    CatalogEntry(
        id = "marquee-text",
        name = "MarqueeText",
        category = CatalogCategory.MOTION,
        description = "横向滚动跑马灯文字，超出宽度时循环滚动，支持反向。",
        code = """MarqueeText(
    text = "这是一段很长很长、会自动横向滚动的跑马灯文字",
    style = MaterialTheme.typography.bodyMedium,
)""",
        preview = { MarqueeTextPreview() },
    ),

    CatalogEntry(
        id = "aurora-background",
        name = "AuroraBackground",
        category = CatalogCategory.MOTION,
        description = "极光流动背景，颜色默认取主题色，可在 content 里叠放页面内容。",
        code = """AuroraBackground(
    modifier = Modifier.fillMaxWidth().height(160.dp),
) {
    // 叠放在极光之上的内容
}""",
        preview = { AuroraBackgroundPreview() },
    ),
    CatalogEntry(
        id = "meteor-shower",
        name = "MeteorShower",
        category = CatalogCategory.MOTION,
        description = "流星划过背景，颗数与颜色可调，适合登录页 / 空状态 / 启动页。",
        code = """MeteorShower(
    modifier = Modifier.fillMaxWidth().height(160.dp),
    meteorCount = 12,
)""",
        preview = { MeteorShowerPreview() },
    ),
    CatalogEntry(
        id = "dot-grid-background",
        name = "DotGridBackground",
        category = CatalogCategory.MOTION,
        description = "点阵 + 光晕背景，间距与点半径可调，适合引导页与卡片底色。",
        code = """DotGridBackground(
    modifier = Modifier.fillMaxWidth().height(160.dp),
    spacing = 22.dp,
)""",
        preview = { DotGridBackgroundPreview() },
    ),
    CatalogEntry(
        id = "moving-border-box",
        name = "MovingBorderBox",
        category = CatalogCategory.MOTION,
        description = "流动渐变描边容器，适合强调按钮、升级入口与当前选中卡片。",
        code = """MovingBorderBox(Modifier.fillMaxWidth()) {
    Column(Modifier.padding(18.dp)) {
        Text("移动描边容器", style = MaterialTheme.typography.titleMedium)
    }
}""",
        preview = { MovingBorderBoxPreview() },
    ),
    CatalogEntry(
        id = "click-spark-box",
        name = "ClickSparkBox",
        category = CatalogCategory.MOTION,
        description = "点击迸发火花的容器，提供 onClick 时自动带点击语义与按压反馈。",
        code = """ClickSparkBox(onClick = { save() }) {
    Box(Modifier.padding(horizontal = 22.dp, vertical = 16.dp)) {
        Text("点击火花", style = MaterialTheme.typography.titleMedium)
    }
}""",
        preview = { ClickSparkBoxPreview() },
    ),

    // ── 弹层与引导 ──────────────────────────────────────────────
    CatalogEntry(
        id = "style-bottom-sheet",
        name = "StyleBottomSheet",
        category = CatalogCategory.OVERLAY,
        description = "四皮肤通用底部面板，可承载任意内容；COUI / MIUIX / Mochi 用原生宿主。",
        code = """var open by remember { mutableStateOf(false) }
StyleButton(text = "打开底部面板", onClick = { open = true })
if (open) {
    StyleBottomSheet(title = "选择操作", onDismissRequest = { open = false }) {
        Text("任意内容都可以放进 StyleBottomSheet")
        Spacer(Modifier.height(16.dp))
        StyleButton(text = "确定", onClick = { open = false }, primary = true)
    }
}""",
        preview = { StyleBottomSheetPreview() },
    ),
    CatalogEntry(
        id = "action-bottom-sheet",
        name = "ActionBottomSheet",
        category = CatalogCategory.OVERLAY,
        description = "大号 tonal 图标按钮的底部操作面板，适合分享、导出等多项操作。",
        code = """var open by remember { mutableStateOf(false) }
StyleButton(text = "更多操作", onClick = { open = true })
if (open) {
    ActionBottomSheet(
        title = "更多操作",
        actions = listOf(
            SheetAction(R.drawable.ic_copy, "复制结果", "写入剪贴板") { copy() },
            SheetAction(R.drawable.ic_report, "导出报告", "生成完整文件", primary = true) { export() },
            SheetAction(R.drawable.ic_code, "查看日志", "打开模块日志") { openLogs() },
        ),
        onDismiss = { open = false },
    )
}""",
        preview = { ActionBottomSheetPreview() },
    ),
    CatalogEntry(
        id = "first-run-guide",
        name = "FirstRunGuide",
        category = CatalogCategory.OVERLAY,
        description = "可跳过的多步骤滑动引导，COUI / MIUIX / Mochi 使用各自的原生对话框。",
        code = """var show by remember { mutableStateOf(false) }
StyleButton(text = "打开引导", onClick = { show = true })
if (show) {
    FirstRunGuide(
        steps = listOf(
            GuideStep(R.drawable.ic_nav_status, "欢迎", listOf("第一行说明", "第二行说明")),
            GuideStep(R.drawable.ic_palette, "选择皮肤", listOf("在四套组件体系之间切换")),
        ),
        onDismiss = { show = false },
    )
}""",
        preview = { FirstRunGuidePreview() },
    ),

    // ── 页面模板 ────────────────────────────────────────────────
    CatalogEntry(
        id = "template-login",
        name = "LoginTemplate",
        category = CatalogCategory.TEMPLATES,
        description = "登录页整页模板：用户名 / 密码 / 加载态 / 错误提示 / 忘记密码入口。",
        code = """LoginTemplate(
    username = username,
    onUsernameChange = { username = it },
    password = password,
    onPasswordChange = { password = it },
    onSubmit = { login() },
    loading = loading,
    errorMessage = error,
)""",
        preview = { TemplateHintPreview() },
    ),
    CatalogEntry(
        id = "template-verify-code",
        name = "VerifyCodeTemplate",
        category = CatalogCategory.TEMPLATES,
        description = "验证码页整页模板：分格输入、重发倒计时、提交与错误态。",
        code = """VerifyCodeTemplate(
    code = code,
    onCodeChange = { code = it },
    onSubmit = { verify() },
    resendRemainingSeconds = remaining,
    onResend = { resend() },
)""",
        preview = { TemplateHintPreview() },
    ),
    CatalogEntry(
        id = "template-dashboard",
        name = "DashboardTemplate",
        category = CatalogCategory.TEMPLATES,
        description = "仪表盘整页模板：问候语、指标卡片、最近记录列表与点击回调。",
        code = """DashboardTemplate(
    greeting = "下午好，林晓",
    metrics = listOf(DashboardMetric("待办", "12", "+3")),
    recentItems = listOf(DashboardItem("今日记录", "09:41")),
    onItemClick = { index -> open(index) },
)""",
        preview = { TemplateHintPreview() },
    ),
    CatalogEntry(
        id = "template-list-detail",
        name = "ListDetailTemplate",
        category = CatalogCategory.TEMPLATES,
        description = "列表-详情双栏模板：自动适配宽屏分栏与窄屏返回，保持选中位置。",
        code = """ListDetailTemplate(
    entries = entries,
    selectedId = selectedId,
    onSelect = { selectedId = it },
    detail = { entry -> EntryDetail(entry) },
)""",
        preview = { TemplateHintPreview() },
    ),
    CatalogEntry(
        id = "template-settings",
        name = "SettingsTemplate",
        category = CatalogCategory.TEMPLATES,
        description = "设置页整页模板：分组卡片、开关行与动作行，统一处理点击与开关回调。",
        code = """SettingsTemplate(
    title = "设置",
    sections = listOf(
        TemplateSettingSection(
            title = "通用",
            items = listOf(
                TemplateSetting(id = "sync", title = "自动同步", summary = "Wi-Fi 下同步", checked = sync),
                TemplateSetting(id = "about", title = "关于", trailingText = "v1.0"),
            ),
        ),
    ),
    onItemClick = { id -> open(id) },
    onToggle = { id, checked -> toggle(id, checked) },
)""",
        preview = { TemplateHintPreview() },
    ),
    CatalogEntry(
        id = "template-about",
        name = "AboutTemplate",
        category = CatalogCategory.TEMPLATES,
        description = "关于页整页模板：应用图标、版本、简介、外部链接与开源许可入口。",
        code = """AboutTemplate(
    appName = "MyApp",
    version = "1.0.0",
    description = "一句话介绍你的应用",
    links = listOf(
        AboutLink("官网", "myapp.example.com") { openUrl() },
    ),
    onLicenses = { openLicenses() },
)""",
        preview = { TemplateHintPreview() },
    ),
) + recipeEntries + kitEntries + frameworkEntries

// ── Previews ────────────────────────────────────────────────────

@Composable
private fun StyleButtonPreview() {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StyleButton(text = "主要操作", onClick = {}, primary = true)
            StyleButton(text = "次要操作", onClick = {})
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StyleButton(text = "复制", icon = R.drawable.ic_copy, onClick = {})
            StyleButton(text = "提交中", onClick = {}, loading = true, primary = true)
        }
    }
}

@Composable
private fun StyleTextFieldPreview() {
    var text by remember { mutableStateOf("") }
    StyleTextField(
        value = text,
        onValueChange = { text = it },
        label = "邮箱",
        placeholder = "name@example.com",
        helperText = "用于接收通知",
        clearable = true,
    )
}

@Composable
private fun StyleSearchFieldPreview() {
    var query by remember { mutableStateOf("") }
    StyleSearchField(
        query = query,
        onQueryChange = { query = it },
        placeholder = "搜索组件 / 标签",
    )
}

@Composable
private fun StyleCheckboxPreview() {
    var checked by remember { mutableStateOf(true) }
    StyleCheckbox(
        checked = checked,
        onCheckedChange = { checked = it },
        label = "记住登录状态",
    )
}

@Composable
private fun StyleChipPreview() {
    var selected by remember { mutableIntStateOf(0) }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("全部", "未读", "已归档").forEachIndexed { index, label ->
            StyleChip(text = label, selected = selected == index, onClick = { selected = index })
        }
    }
}

@Composable
private fun StyleFilterChipRowPreview() {
    var selected by remember { mutableStateOf(setOf("设计")) }
    StyleFilterChipRow(
        options = listOf("设计", "开发", "产品", "运营"),
        selected = selected,
        onSelectionChange = { selected = it },
    )
}

@Composable
private fun SegmentedTabsPreview() {
    var index by remember { mutableIntStateOf(0) }
    SegmentedTabs(
        options = listOf("日", "周", "月"),
        selectedIndex = index,
        onSelect = { index = it },
    )
}

@Composable
private fun StyleSliderRowPreview() {
    var value by remember { mutableFloatStateOf(0.4f) }
    StyleSliderRow(
        label = "音量",
        valueText = (value * 100).toInt().toString() + "%",
        value = value,
        onValueChange = { value = it },
    )
}

@Composable
private fun StyleDropdownFieldPreview() {
    var index by remember { mutableIntStateOf(0) }
    StyleDropdownField(
        options = listOf("跟随系统", "浅色", "深色"),
        selectedIndex = index,
        onSelect = { index = it },
        label = "外观模式",
    )
}

@Composable
private fun StyleStepperPreview() {
    var count by remember { mutableIntStateOf(1) }
    StyleStepper(value = count, onValueChange = { count = it }, min = 0, max = 10)
}

@Composable
private fun StyleColorPickerPreview() {
    var color by remember { mutableStateOf(Color(0xFF3F51B5)) }
    StyleColorPicker(color = color, onColorChange = { color = it })
}

@Composable
private fun StyleColorSwatchGridPreview() {
    var picked by remember { mutableStateOf(KeyColors.all.first().color) }
    StyleColorSwatchGrid(
        colors = KeyColors.all.map { it.color },
        selectedColor = picked,
        onColorSelected = { picked = it },
    )
}

@Composable
private fun SettingsRowsPreview() {
    var enabled by remember { mutableStateOf(true) }
    GroupCard {
        SettingsSwitchRow(
            icon = R.drawable.ic_notifications,
            title = "通知",
            summary = "接收更新提醒",
            checked = enabled,
            onChange = { enabled = it },
        )
        RowDivider()
        SettingsActionRow(
            icon = R.drawable.ic_settings,
            title = "高级设置",
            summary = "网络、存储与权限",
            trailingIcon = R.drawable.ic_chevron_right,
            onClick = {},
        )
    }
}

@Composable
private fun FolkDropdownRowPreview() {
    var index by remember { mutableIntStateOf(0) }
    val options = listOf("COUI", "MIUIX", "Mochi", "Material")
    GroupCard {
        FolkDropdownRow(
            title = "皮肤",
            summary = "切换四套真实组件皮肤",
            value = options[index],
            options = options,
            selectedIndex = index,
            onSelect = { index = it },
        )
    }
}

@Composable
private fun ListRowPreview() {
    GroupCard {
        ListRow(
            headline = { RowTitle("深色模式") },
            supporting = { RowSummary("跟随系统自动切换") },
            leading = { StyleRowIcon(R.drawable.ic_brightness) },
            trailing = { StyleIcon(R.drawable.ic_chevron_right, null) },
            onClick = {},
        )
        RowDivider()
        ListRow(
            headline = { RowTitle("通知") },
            supporting = { RowSummary("接收更新提醒") },
            leading = { StyleRowIcon(R.drawable.ic_notifications) },
            trailing = { StyleIcon(R.drawable.ic_chevron_right, null) },
            onClick = {},
        )
    }
}

@Composable
private fun SettingsCategoryGridPreview() {
    SettingsCategoryGrid(
        entries = listOf(
            SettingsCategoryEntry("wifi", "网络", R.drawable.ic_nav_status),
            SettingsCategoryEntry("display", "显示", R.drawable.ic_brightness),
            SettingsCategoryEntry("apps", "应用", R.drawable.ic_nav_apps),
            SettingsCategoryEntry("sound", "声音", R.drawable.ic_notifications),
        ),
        onOpen = {},
    )
}

@Composable
private fun StatusTagPreview() {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StatusTag("正常", StatusLevel.OK)
        StatusTag("注意", StatusLevel.WARN)
        StatusTag("异常", StatusLevel.FAIL)
        StatusTag("未知", StatusLevel.UNKNOWN)
    }
}

@Composable
private fun PillPreview() {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Pill(
            text = "四皮肤",
            container = MaterialTheme.colorScheme.tertiaryContainer,
            content = MaterialTheme.colorScheme.onTertiaryContainer,
        )
        Pill(
            text = "Pill",
            container = MaterialTheme.colorScheme.secondaryContainer,
            content = MaterialTheme.colorScheme.onSecondaryContainer,
        )
    }
}

@Composable
private fun ApkUiNoticePreview() {
    ApkUiNotice(
        title = "同步完成",
        message = "配置已同步到云端",
        tone = NoticeTone.SUCCESS,
    )
}

@Composable
private fun EmptyStatePreview() {
    GroupCard {
        EmptyState(
            icon = R.drawable.ic_search,
            title = "没有找到匹配内容",
            description = "试试更短的关键词，或清除筛选条件。",
            actionLabel = "清除筛选",
            onAction = {},
        )
    }
}

@Composable
private fun SkeletonBlockPreview() {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SkeletonBlock(Modifier.fillMaxWidth().height(18.dp))
        SkeletonBlock(Modifier.fillMaxWidth(0.7f).height(18.dp))
        SkeletonBlock(Modifier.size(56.dp))
    }
}

@Composable
private fun ApkUiErrorBlockPreview() {
    ApkUiErrorBlock(
        message = "网络请求失败，请检查连接后重试",
        onRetry = {},
    )
}

@Composable
private fun ConfirmDialogPreview() {
    var visible by remember { mutableStateOf(false) }
    StyleButton(text = "删除项目", onClick = { visible = true })
    if (visible) {
        ConfirmDialog(
            visible = true,
            title = "删除项目",
            message = "删除后无法恢复，确定继续吗？",
            destructive = true,
            confirmLabel = "删除",
            onConfirm = { visible = false },
            onDismiss = { visible = false },
        )
    }
}

@Composable
private fun ToastPreview() {
    val toast = LocalCatalogToast.current
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        StyleButton(text = "成功提示", onClick = { toast.success("已保存") })
        StyleButton(
            text = "撤销提示",
            onClick = {
                toast.show(
                    message = "已移到回收站",
                    actionLabel = "撤销",
                    onAction = { toast.info("已恢复") },
                )
            },
        )
    }
}

@Composable
private fun ApkUiAvatarPreview() {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        ApkUiAvatar(name = "林晓")
        ApkUiAvatar(name = "Chen Yu", size = 44.dp)
        ApkUiAvatarGroup(names = listOf("林晓", "Chen Yu", "王敏", "Alex", "赵磊"))
    }
}

@Composable
private fun WaveChartPreview() {
    WaveChart(
        label = "按小时分布 · 全天",
        value = "24 条",
        samples = listOf(3f, 5f, 4f, 7f, 6f, 9f, 8f, 12f, 10f, 14f, 11f, 16f),
        color = MaterialTheme.colorScheme.primary,
    )
}

@Composable
private fun MorphDigitsPreview() {
    var value by remember { mutableIntStateOf(128) }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        MorphDigits(
            value = value.toString(),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.SemiBold,
        )
        StyleButton(text = "+1", onClick = { value++ })
    }
}

@Composable
private fun AnimatedNumberPreview() {
    var target by remember { mutableFloatStateOf(75f) }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        AnimatedNumber(
            value = target,
            suffix = "%",
            style = MaterialTheme.typography.headlineMedium,
        )
        StyleButton(text = "切换", onClick = { target = if (target == 75f) 92f else 75f })
    }
}

@Composable
private fun SpotlightCardPreview() {
    SpotlightCard(onClick = {}) {
        Column(Modifier.fillMaxWidth().padding(18.dp)) {
            Text("聚光卡片", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            Text(
                "高光跟随触点移动",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun TiltCard3DPreview() {
    TiltCard3D(onClick = {}) {
        Column(Modifier.fillMaxWidth().padding(18.dp)) {
            Text("3D 倾斜卡片", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            Text(
                "按住并滑动查看效果",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun MagneticBoxPreview() {
    MagneticBox(onClick = {}) {
        Box(Modifier.padding(horizontal = 22.dp, vertical = 16.dp)) {
            Text("磁吸按钮", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun GradientTextPreview() {
    GradientText(
        text = "渐变文字 Gradient",
        style = MaterialTheme.typography.titleLarge,
    )
}

@Composable
private fun ShimmerTextPreview() {
    ShimmerText(
        text = "正在生成中…",
        style = MaterialTheme.typography.titleMedium,
    )
}

@Composable
private fun MarqueeTextPreview() {
    MarqueeText(
        text = "这是一段很长很长、会自动横向滚动的跑马灯文字 · ApkUiKit",
        style = MaterialTheme.typography.bodyMedium,
    )
}

@Composable
private fun StyleBottomSheetPreview() {
    var open by remember { mutableStateOf(false) }
    StyleButton(text = "打开底部面板", onClick = { open = true })
    if (open) {
        StyleBottomSheet(title = "选择操作", onDismissRequest = { open = false }) {
            Text(
                "任意内容都可以放进 StyleBottomSheet，四套皮肤统一样式。",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(16.dp))
            StyleButton(text = "确定", onClick = { open = false }, primary = true)
        }
    }
}

@Composable
private fun ActionBottomSheetPreview() {
    var open by remember { mutableStateOf(false) }
    StyleButton(text = "更多操作", onClick = { open = true })
    if (open) {
        ActionBottomSheet(
            title = "更多操作",
            actions = listOf(
                SheetAction(R.drawable.ic_copy, "复制结果", "写入剪贴板") { open = false },
                SheetAction(R.drawable.ic_report, "导出报告", "生成完整文件", primary = true) { open = false },
                SheetAction(R.drawable.ic_code, "查看日志", "打开模块日志") { open = false },
            ),
            onDismiss = { open = false },
        )
    }
}

@Composable
private fun FirstRunGuidePreview() {
    var show by remember { mutableStateOf(false) }
    StyleButton(text = "打开引导", onClick = { show = true })
    if (show) {
        FirstRunGuide(
            steps = listOf(
                GuideStep(R.drawable.ic_nav_status, "欢迎", listOf("第一行说明", "第二行说明")),
                GuideStep(R.drawable.ic_palette, "选择皮肤", listOf("在四套组件体系之间切换")),
            ),
            onDismiss = { show = false },
        )
    }
}

@Composable
private fun QuickStartStep(index: String, title: String, detail: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = index,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimary,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(
                text = detail,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun TemplateHintPreview() {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("整页模板", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        Text(
            text = "包含完整的状态与交互，实时效果请到「模板」页查看；复制代码即可接入你的导航入口。",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun StyleSwitchPreview() {
    var on by remember { mutableStateOf(true) }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        StyleSwitch(checked = on, onCheckedChange = { on = it })
        Text(if (on) "已开启" else "已关闭", style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun StyleRadioButtonPreview() {
    var selected by remember { mutableIntStateOf(0) }
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        listOf("标准", "高清", "原画").forEachIndexed { index, label ->
            Row(
                Modifier
                    .clip(styleShapeTile(LocalApkUiStyle.current))
                    .clickable { selected = index }
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                StyleRadioButton(selected = selected == index)
                Text(label, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun StyleSliderPreview() {
    var value by remember { mutableFloatStateOf(0.3f) }
    StyleSlider(value = value, onValueChange = { value = it })
}

@Composable
private fun SkeletonListPreview() {
    SkeletonList(rows = 2)
}

@Composable
private fun ApkUiLoadMoreFooterPreview() {
    ApkUiLoadMoreFooter(loadingMore = false, endReached = false, onLoadMore = {})
}

@Composable
private fun AsyncContentPreview() {
    var index by remember { mutableIntStateOf(1) }
    val options = listOf("加载", "内容", "空", "错误", "离线")
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SegmentedTabs(options = options, selectedIndex = index, onSelect = { index = it })
        Box(Modifier.fillMaxWidth().height(270.dp)) {
            val state: ApkUiState<String> = when (index) {
                0 -> ApkUiState.Loading
                2 -> ApkUiState.Empty
                3 -> ApkUiState.Error("加载失败，请重试")
                4 -> ApkUiState.Offline
                else -> ApkUiState.Content("列表数据")
            }
            AsyncContent(state = state, onRetry = { index = 1 }) { data ->
                Text(
                    text = "已加载：" + data,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(16.dp),
                )
            }
        }
    }
}

@Composable
private fun ApkUiKitTextPreview() {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        ApkUiKitText("页面标题", ApkUiTextRole.PageTitle)
        ApkUiKitText(
            "分组说明文字",
            ApkUiTextRole.SectionHeader,
            color = MaterialTheme.colorScheme.primary,
        )
        ApkUiKitText(
            "这是一段辅助说明文本，字号与间距随当前皮肤变化。",
            ApkUiTextRole.Note,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ApkUiImagePlaceholderPreview() {
    ApkUiImagePlaceholder(
        modifier = Modifier.fillMaxWidth().height(110.dp),
        contentDescription = "图片占位",
    )
}

@Composable
private fun ApkUiScaffoldPreview() {
    Box(
        Modifier
            .fillMaxWidth()
            .height(210.dp)
            .clip(styleShapeTile(LocalApkUiStyle.current)),
    ) {
        ApkUiScaffold(
            title = "详情",
            subtitle = "限宽居中的页面壳",
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets(0),
        ) { padding ->
            Text(
                text = "页面内容区域",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(padding).padding(horizontal = 24.dp, vertical = 8.dp),
            )
        }
    }
}

@Composable
private fun FloatingCapsuleBarPreview() {
    var selected by remember { mutableIntStateOf(0) }
    Box(Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
        FloatingCapsuleBar(
            items = listOf(
                FloatingNavItem(R.drawable.ic_nav_status, "状态"),
                FloatingNavItem(R.drawable.ic_nav_apps, "应用"),
                FloatingNavItem(R.drawable.ic_palette, "外观"),
            ),
            selectedIndex = selected,
            onSelect = { selected = it },
        )
    }
}

@Composable
private fun ApkUiPullRefreshPreview() {
    ApkUiPullRefresh(isRefreshing = false, onRefresh = {}) {
        Box(Modifier.fillMaxWidth().height(110.dp), contentAlignment = Alignment.Center) {
            Text(
                text = "下拉可触发刷新",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ApkUiAdaptiveGridPreview() {
    Box(Modifier.fillMaxWidth().height(190.dp)) {
        ApkUiAdaptiveGrid(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(12.dp),
        ) {
            items(listOf("今日", "本周", "本月", "全年")) { label ->
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .clip(styleShapeTile(LocalApkUiStyle.current))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(label, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun WindowWidthClassPreview() {
    val widthClass = rememberWindowWidthClass()
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("当前窗口宽度分级", style = MaterialTheme.typography.bodyMedium)
        Pill(
            text = widthClass.key,
            container = MaterialTheme.colorScheme.primaryContainer,
            content = MaterialTheme.colorScheme.onPrimaryContainer,
        )
    }
}

@Composable
private fun LiquidGlassPreview() {
    val shape = RoundedCornerShape(24.dp)
    Box(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.colorScheme.tertiaryContainer,
                    ),
                ),
            )
            .padding(18.dp),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .glassEffect(shape = shape)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StyleIcon(R.drawable.ic_palette, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                text = "毛玻璃材质",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun TopBarTextPreview() {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        TopBarTitle("页面标题", "顶部标题与副标题")
        SectionHeader("分组标题")
        NoteText("分组说明或页脚提示文字。")
    }
}

@Composable
private fun ThemeSkinsPreview() {
    val style = LocalApkUiStyle.current
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "当前皮肤",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Pill(
                text = style.label,
                container = MaterialTheme.colorScheme.primaryContainer,
                content = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
        Text(
            text = style.description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun AppearanceSettingsPreview() {
    val appearance = AppearanceSettings()
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "配色模式：" + appearance.colorMode.label,
            style = MaterialTheme.typography.bodyMedium,
        )
        Text(
            text = "调色板样式：" + appearance.paletteStyle.label + " · " + appearance.colorSpec.label,
            style = MaterialTheme.typography.bodyMedium,
        )
        Text(
            text = "对比度：" + appearance.contrast.label,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun KeyColorsPreview() {
    var selected by remember { mutableIntStateOf(KeyColors.DEFAULT_SEED) }
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        KeyColors.all.forEach { option ->
            KeyColorSwatch(
                option = option,
                selected = selected == option.argb,
                onClick = { selected = option.argb },
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColorTokensPreview() {
    val scheme = MaterialTheme.colorScheme
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        TokenSwatch("primary", scheme.primary, scheme.onPrimary)
        TokenSwatch("secondary", scheme.secondary, scheme.onSecondary)
        TokenSwatch("tertiary", scheme.tertiary, scheme.onTertiary)
        TokenSwatch("error", scheme.error, scheme.onError)
        TokenSwatch("primaryContainer", scheme.primaryContainer, scheme.onPrimaryContainer)
        TokenSwatch("surfaceContainer", scheme.surfaceContainer, scheme.onSurface)
        TokenSwatch("OK", statusColor(StatusLevel.OK), scheme.surface)
        TokenSwatch("WARN", statusColor(StatusLevel.WARN), scheme.surface)
        TokenSwatch("FAIL", statusColor(StatusLevel.FAIL), scheme.surface)
    }
}

@Composable
private fun TokenSwatch(label: String, container: Color, content: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .size(56.dp)
                .clip(styleShapeTile(LocalApkUiStyle.current))
                .background(container),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label.take(2),
                style = MaterialTheme.typography.labelSmall,
                color = content,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun BackgroundFrame(content: @Composable () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(120.dp)
            .clip(styleShapeTile(LocalApkUiStyle.current)),
    ) {
        content()
    }
}

@Composable
private fun AuroraBackgroundPreview() {
    BackgroundFrame {
        AuroraBackground(Modifier.fillMaxSize())
    }
}

@Composable
private fun MeteorShowerPreview() {
    BackgroundFrame {
        MeteorShower(Modifier.fillMaxSize())
    }
}

@Composable
private fun DotGridBackgroundPreview() {
    BackgroundFrame {
        DotGridBackground(Modifier.fillMaxSize())
    }
}

@Composable
private fun MovingBorderBoxPreview() {
    MovingBorderBox(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(18.dp)) {
            Text(
                text = "移动描边容器",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "描边沿圆角循环流动",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ClickSparkBoxPreview() {
    ClickSparkBox(onClick = {}) {
        Box(Modifier.padding(horizontal = 22.dp, vertical = 16.dp)) {
            Text(
                text = "点击火花",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StyleIconPreview() {
    val icons = listOf(
        R.drawable.ic_search,
        R.drawable.ic_settings,
        R.drawable.ic_notifications,
        R.drawable.ic_palette,
        R.drawable.ic_dashboard,
        R.drawable.ic_nav_apps,
        R.drawable.ic_copy,
        R.drawable.ic_check,
        R.drawable.ic_close,
        R.drawable.ic_refresh,
        R.drawable.ic_code,
        R.drawable.ic_guide,
    )
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        icons.forEach { icon ->
            StyleIcon(icon = icon, contentDescription = null, modifier = Modifier.size(24.dp))
        }
    }
}

@Composable
private fun StyleShapesPreview() {
    val style = LocalApkUiStyle.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ShapeDemo("大卡片", styleShapeLg(style))
        ShapeDemo("方块", styleShapeTile(style))
        ShapeDemo("弹窗", styleDialogShape(style))
    }
}

@Composable
private fun ShapeDemo(label: String, shape: Shape) {
    Box(
        Modifier
            .size(width = 84.dp, height = 56.dp)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerHighest),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium)
    }
}
