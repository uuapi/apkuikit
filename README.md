# UI Kit · `uikit`

面向 Android Jetpack Compose 的多设计语言 UI 组件库：把 **ColorOS / HyperOS / iOS 26 液态玻璃 / Material 3** 四种真实设计体系整合在同一套主题、列表、底栏、弹层与可复用组件之下。

- **不是简单换色**：每套皮肤都接入对应的真实组件库，并保持自己的控件、字体与手感
- **统一外观模型**：一套 `AppearanceSettings` + MaterialKolor 配色引擎管理四套皮肤
- **状态不丢失**：切换皮肤时保留当前页签、弹窗、滚动位置与可保存状态
- **12 个现代动效组件**：极光/流星/点阵背景、聚光卡片、移动描边、磁吸、3D 倾斜、点击火花、渐变/微光文字、滚动计数与跑马灯
- **完整示例 App**：所有截图与用法都来自 `sample` 可运行工程

| 组件页 | Mochi / iOS 液态玻璃 |
|---|---|
| ![组件页](docs/components.png) | ![Mochi](docs/mochi.png) |

---

## 一、四套真实组件皮肤

`UiStyle` 是一个可枚举、可持久化的皮肤维度；切换后整棵页面树立即换用对应组件库与主题 Provider。

| key | 皮肤 | 组件实现 | 配色引擎 | 视觉要点 |
|---|---|---|---|---|
| `coui` | COUI | **COUI-Kit 17.0.1**：`CouiItem` / `CouiSwitch` / `CouiButton` / `CouiText` / `CouiIcon` / `CouiDivider` / `CouiShape` | MaterialKolor → `CouiMaterial3Style` 桥接 | ColorOS 连续圆角、凝光表面、弹性按压 |
| `miuix` | MIUIX | **Miuix 0.9.4**：`BasicComponent` / `Switch` / `Button` / `RadioButton` / `Text` / `Icon` / `Card` / `HorizontalDivider` | MaterialKolor → `MiuixTheme` 的 `Colors` token 映射 | HyperOS 大圆角卡片、响应曲线与触感 |
| `mochi` | Mochi | **Mochi Compose 0.5.3**：`MochiButton` / `MochiSwitch` / `MochiTheme` / `MochiListRow` / `MochiListCard` + `mochi-ios` 材质 | MaterialKolor → `MochiColorScheme` 映射 | iOS 26 液态玻璃、弹簧跟手形变、G2 连续圆角 |
| `material` | Material | AndroidX **Material 3 1.5.0** 原生控件 | MaterialKolor | 原生 `ListItem` / `Switch` / `FilledTonalButton` / `OutlinedButton` |

### 皮肤切换如何保持页面状态

不同皮肤的 Theme Provider 形成不同的组合树。`UiKitTheme` 用 `movableContentOf` 把调用方内容作为可移动节点在不同 Provider 之间搬迁，因此切换皮肤不会重建宿主页面，`rememberSaveable` 的页签、引导状态、弹窗与列表滚动位置都会保留。

### 组件桥接层

`CouiControls.kt` 把同一组高层 API 映射到四套真实实现：

| 高层 API | COUI | MIUIX | MOCHI | MATERIAL |
|---|---|---|---|---|
| `RowTitle` / `RowSummary` | `CouiText(ItemTitle/ItemSummary)` | `MiuixText` | Mochi `Text` + `MochiTheme.textStyles` | Material `Text` |
| `ListRow` | 真实 `CouiItem` | 真实 `MiuixBasicComponent` | 弹簧按压行 + Mochi 排版 | `ListItem` + 按压缩放 |
| `SettingsSwitchRow` / `SettingsActionRow` / `FolkDropdownRow` | 真实 `CouiMenu` 下拉 | 真实 Miuix `BasicComponent` + `WindowDropdownPopup` 下拉 | **真实 `MochiListRow` + `MochiDropdown`**（含 iOS 图标块、chevron 与下拉锚点） | 通用列表行 + Material `DropdownMenu` |
| `StyleSwitch` | `CouiSwitch` | `MiuixSwitch` | `MochiSwitch` | Material 3 `Switch` |
| `StyleButton` | `CouiButton` | `MiuixButton` | `MochiButton`（玻璃 / 实色降级） | `FilledTonalButton` / `OutlinedButton` |
| `StyleRadioButton` | `CouiRadioButton` | `MiuixRadioButton` | Mochi 配色圆点指示器（上游无原生 Radio） | Material 3 RadioButton |
| `StyleIcon` / `StyleRowIcon` | `CouiIcon` | `MiuixIcon` | `MochiIcon` + Lucide；宿主自定义 drawable 使用着色 `Image` | Material `Icon` |
| `UiKitText` / `UiTextRole` | COUI `CouiText`（自定义字重时用 COUI 度量 + `BasicText`） | `MiuixText(TextStyles)` | `MochiText(TextStyles)` | Material typography |
| `GroupCard` | `CouiPageDefaults.shape` 表面 | 真实 `MiuixCard`（内容进入其 Column） | **真实 `MochiListCard`**（内容作为直接子项，自动绘制按压联动分隔线） | 自绘 M3 圆角表面 |
| `RowDivider` | `CouiDivider` | `MiuixHorizontalDivider` | `MochiListCard` 自动分隔线；非卡片上下文使用 `HorizontalDivider` | `HorizontalDivider` |

> `ListRow` 接受任意 `@Composable` 标题/说明，适合通用页面；字符串型设置项通过 `SettingsSwitchRow` / `SettingsActionRow` / `FolkDropdownRow` 在 Mochi 皮肤下落到真实 `MochiListRow`。
>
> **0.3.x 变更**：`GroupCard` 的 `content` 接收者现在为 `GroupCardScope`。直接写 `GroupCard { Row(...) / SettingsSwitchRow(...) }` 无需修改；如果要放块级内容，请用 `GroupBlock { ... }` 或 `GroupBlockColumn { ... }`。在 `GroupCard` 内写 `Column { ... }` 会得到**编译错误**而不是运行时静默失效，因为 Mochi 皮肤需要把行作为 `MochiListCard` 的直接子项才能测量圆角与自动分隔线。

---

## 二、主题与配色管线

### 数据模型

`AppearanceSettings` 是唯一的外观状态源：

```kotlin
data class AppearanceSettings(
    val uiStyle: UiStyle = UiStyle.COUI,
    val colorMode: ColorMode = ColorMode.MONET_SYSTEM,
    val keyColor: Int = KeyColors.DEFAULT_SEED,
    val paletteStyle: PaletteStyleOption = PaletteStyleOption.TONAL_SPOT,
    val colorSpec: ColorSpecOption = ColorSpecOption.SPEC_2025,
    val contrast: ContrastOption = ContrastOption.STANDARD,
)
```

- **配色模式**：跟随系统 / 浅色 / 深色 / 壁纸取色 × 3 / AMOLED 纯黑
- **主色种子**：15 个 Material Key Color
- **调色板样式**：TonalSpot / Neutral / Vibrant / Expressive / Rainbow / FruitSalad / Monochrome / Fidelity / Content
- **颜色规格**：MD3 2021 / M3e 2025（不支持的样式自动回退 2021）
- **对比度**：Standard / Medium / High

### 管线

```text
AppearanceSettings
   │
   ▼  MaterialKolor（seed / style / spec / contrast / Monet / AMOLED）
Material ColorScheme
   ├─ COUI    → LocalCouiDarkTheme 桥接 ColorOS 组件
   ├─ MIUIX   → toMiuixColors()   → MiuixTheme(colors)
   └─ MOCHI   → toMochiColors()   → MochiTheme(colors, iosMaterials(glass=true, blur=true))
```

- `MOCHI` 的 `iosMaterials(glass = true, blur = true)` 启用 iOS 浮动栏、菜单、控件与滚动边缘的真实玻璃材质。
- 所有皮肤共享语义状态色（正常 / 注意 / 异常 / 中立）与深浅色决策；语义色不随壁纸偏色。

### 初始化

COUI-Kit 要求全局初始化一次：

```kotlin
class App : Application() {
    override fun onCreate() {
        super.onCreate()
        UiKit.initialize()
    }
}
```

```kotlin
var appearance by remember { mutableStateOf(AppearanceSettings()) }

UiKitTheme(appearance = appearance) {
    AppContent()
}
```

`UiKit.initialize()` 内部幂等，重复调用安全；`UiKitTheme` 不需要 `CouiTheme` 包裹。

---

## 三、快速开始

### 1. 依赖

```kotlin
// settings.gradle.kts
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
}

// app/build.gradle.kts
dependencies {
    implementation("com.github.uuapi:uikit:0.6.0")

    // 或直接克隆仓库作为本地模块
    // implementation(project(":uikit"))
}
```

> 本库要求 **minSdk 31、compileSdk 37.2、Kotlin 2.4、JDK 17+**。0.6.0 为新增动效组件的版本；如果云端构建暂时不可用，可改用本地模块，或执行 `./gradlew :uikit:publishToMavenLocal -PuikitVersion=0.6.0` 后从 `mavenLocal()` 获取。首次 JitPack 构建可能较慢。
>
> **0.5.3 迁移**：Nothing 皮肤已移除，`UiStyle` 仅保留 `COUI / MIUIX / MOCHI / MATERIAL`；旧持久化值 `"nothing"` 会自动回退到 `MOCHI`。
>
> **0.6.0 变更**：纯新增 `com.uuapi.uikit.motion` 包，既有 API 与数据类无破坏性修改。

### 2. 最小页面

```kotlin
var appearance by remember { mutableStateOf(AppearanceSettings()) }

UiKitTheme(appearance = appearance) {
    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceContainer),
    ) {
        CompositionLocalProvider(LocalBottomContentInset provides 92.dp) {
            PageColumn(Modifier.fillMaxSize()) {
                item {
                    Column(Modifier.padding(24.dp)) {
                        TopBarTitle("我的应用", "四套设计皮肤 · 可组合组件")
                    }
                }
                item { SectionHeader("设置分类") }
                item {
                    SettingsCategoryGrid(
                        entries = listOf(
                            SettingsCategoryEntry("appearance", "外观", R.drawable.ic_palette),
                            SettingsCategoryEntry("push", "通知", R.drawable.ic_notifications),
                            SettingsCategoryEntry("network", "网络", R.drawable.ic_refresh),
                        ),
                        onOpen = { entry -> /* 导航到分类页 */ },
                    )
                }
            }
        }
    }
}
```

### 3. 持久化外观设置

`AppearanceSettings` 是纯数据类，库不强制存储方案。推荐写入 `SharedPreferences` / DataStore，只保存 `uiStyle.key`、`colorMode.key`、`paletteStyle.key`、`colorSpec.key`、`contrast.key`、`keyColor` 等字段，再还原为 `AppearanceSettings`。

---

## 四、组件速查

### 列表与设置

| API | 说明 |
|---|---|
| `GroupCard` / `RowDivider` / `SectionHeader` / `NoteText` | 分组列表骨架；各皮肤自动映射到对应 Card / Divider |
| `ListRow` / `RowTitle` / `RowSummary` | 通用列表行，接受可组合标题、说明、前后插槽 |
| `StyleIcon` / `StyleRowIcon` | 皮肤感知图标：COUI `CouiIcon`、MIUIX `MiuixIcon`、Mochi `MochiIcon` + Lucide、Material `Icon` |
| `SettingsCategoryGrid` | 4 列（可调）图标分类网格，短行自动补齐权重 |
| `SettingsSwitchRow` / `SettingsActionRow` | 设置开关行 / 动作行；Mochi 下使用真实 `MochiListRow` |
| `FolkDropdownRow` | 左侧标题+说明，右侧当前值；COUI 使用原生 `Menu`，MIUIX 使用 `WindowDropdownPreference`，Mochi 使用 `MochiDropdown`，Material 使用 `DropdownMenu` |
| `KeyColorSwatch` / `KeyColors` | 15 个主色种子色板 |

```kotlin
GroupCard {
    SettingsSwitchRow(
        icon = R.drawable.ic_notifications,
        title = "自动同步",
        summary = "在 Wi-Fi 下自动同步数据",
        checked = autoSync,
        onChange = { autoSync = it },
    )
    RowDivider()
    FolkDropdownRow(
        title = "皮肤",
        value = appearance.uiStyle.label,
        summary = appearance.uiStyle.description,
        options = UiStyle.entries.map { it.label },
        selectedIndex = appearance.uiStyle.ordinal,
        onSelect = { appearance = appearance.copy(uiStyle = UiStyle.entries[it]) },
    )
}
```

### 反馈与状态

| API | 说明 |
|---|---|
| `StatusTag(text, level)` | 正常 / 注意 / 异常 / 无法检测 / 说明的语义标签 |
| `Pill(text, container, content)` | 紧凑胶囊属性标签 |
| `MorphDigits` | 指标变化时逐位上下滑动 |
| `EmptyState` | 图标 + 标题 + 说明 + 可选操作按钮 |
| `ActionBottomSheet` / `SheetAction` | 大号 tonal 图标按钮的底部操作面板 |
| `WaveChart` | 平滑波线 + 渐变填充 + 插值动画 |
| `FirstRunGuide` / `GuideStep` | 可跳过的多步骤滑动引导 |
| `stylePress` / `folkPressScale` | 按压缩放 + 径向光效 / 弹簧回弹 |

```kotlin
StatusTag("正常", StatusLevel.OK)
StatusTag("注意", StatusLevel.WARN)

WaveChart(
    label = "按小时分布 · 全天",
    value = "42 条",
    samples = hourlyCounts,
    color = MaterialTheme.colorScheme.primary,
)

EmptyState(
    icon = R.drawable.ic_search,
    title = "没有找到匹配内容",
    description = "试试更短的关键词，或清除筛选条件。",
    actionLabel = "清除筛选",
    onAction = { query = "" },
)
```

### 悬浮底栏与玻璃

```kotlin
val visibility = rememberBottomBarVisibility()
val liquid = rememberGlassLiquidState()
val liquidAvailable = isRealTimeBlurAvailable()

Box(
    Modifier
        .fillMaxSize()
        .nestedScroll(visibility.connection),
) {
    // 背景采样源：Liquid 模糊从这里取样
    Box(Modifier.fillMaxSize().liquefiableBackdrop(if (frosted && liquidAvailable) liquid else null)) {
        CompositionLocalProvider(LocalBottomContentInset provides 92.dp) {
            PageColumn(Modifier.fillMaxSize()) { /* 内容 */ }
        }
    }
    AnimatedVisibility(
        visible = visibility.visible,
        modifier = Modifier.align(Alignment.BottomCenter),
        enter = slideInVertically(tween(240)) { it } + fadeIn(tween(200)),
        exit = slideOutVertically(tween(200)) { it } + fadeOut(tween(160)),
    ) {
        FloatingCapsuleBar(
            items = listOf(
                FloatingNavItem(R.drawable.ic_nav_status, "组件"),
                FloatingNavItem(R.drawable.ic_nav_apps, "设置", badge = 2),
                FloatingNavItem(R.drawable.ic_palette, "外观"),
            ),
            selectedIndex = tab,
            onSelect = { tab = it },
            frosted = frosted,
            liquidState = if (liquidAvailable) liquid else null,
        )
    }
}
```

- 默认是 72dp 实底胶囊 + 滑动 `secondaryContainer` 指示器
- `frosted = true` 时调用 `Modifier.glassEffect()`（Liquid 实时模糊 + 膜层/高光/镜面光条/内发光/描边）
- `BottomBarVisibility` 只在真实滚动消费时触发：上滑隐藏、下滑恢复，切页时 `reset()`

### 操作弹层与引导

```kotlin
ActionBottomSheet(
    title = "更多操作",
    actions = listOf(
        SheetAction(R.drawable.ic_copy, "复制结果", "写入剪贴板") { copy() },
        SheetAction(R.drawable.ic_report, "导出报告", "生成完整文件", primary = true) { export() },
        SheetAction(R.drawable.ic_code, "查看日志", "打开模块日志") { openLogs() },
    ),
    onDismiss = { showSheet = false },
)

FirstRunGuide(
    steps = listOf(
        GuideStep(R.drawable.ic_nav_status, "欢迎", listOf("第一行说明", "第二行说明")),
        GuideStep(R.drawable.ic_palette, "选择皮肤", listOf("在四套组件体系之间切换")),
    ),
    onDismiss = { showGuide = false },
)
```

COUI 皮肤下 `FolkDropdownRow` 使用真实 `CouiMenu` 并按触点定位，`ActionBottomSheet` 使用真实 `BottomSheet`，`FirstRunGuide` 使用真实 `Dialog`；MIUIX 使用原生 `BasicComponent` + `WindowDropdownPopup`、`WindowBottomSheet` 与 `WindowDialog`；Mochi 皮肤下 `StyleButton` 自动使用真实 `MochiButton` 的玻璃/实色回退样式，`StyleSwitch` 使用真实 `MochiSwitch`，`Settings*Row` 与 `FolkDropdownRow` 使用真实 `MochiListRow`，操作弹层、引导和下拉菜单分别使用 `MochiSheet`、`MochiDialog` 与 `MochiDropdown`；`StyleIcon` 使用 `MochiIcon` + Lucide，自定义宿主 drawable 使用着色 `Image`。

### 动效与微交互（0.6.0 新增）

`com.uuapi.uikit.motion` 把截图里 React Bits / Aceternity UI / Motion Primitives / Cult UI / Animate UI 这类现代 Web 动效的交互模式，做成 **纯 Jetpack Compose 的原创实现**（不引入 WebView、JS 或额外第三方依赖，颜色默认跟随 Material 主题与四套皮肤）。所有装饰画布对无障碍隐藏，交互组件保留按钮语义与点击动作。

| API | 类别 | 说明 |
|---|---|---|
| `AuroraBackground` | 背景 | 4 团基于主题色的极光光斑缓慢漂移；可放任意内容 |
| `MeteorShower` | 背景 | 确定性种子驱动的斜向流星雨，支持 0–48 颗 |
| `DotGridBackground` | 背景 | 点阵网格 + 移动光晕，邻近圆点亮起并放大 |
| `SpotlightCard` | 卡片 | 按住/拖动时径向聚光灯与渐变描边跟随触点，松手淡出；支持 `onClick` |
| `MovingBorderBox` | 卡片 | 旋转 sweep 渐变描边包裹任意内容，形状跟随皮肤 |
| `MagneticBox` | 微交互 | 按压时内容向触点磁吸，半径外回落，松手弹簧复位；支持 `onClick` |
| `TiltCard3D` | 微交互 | 拖动产生 X/Y 轴 3D 倾斜与跟随高光，弹簧回弹 |
| `ClickSparkBox` | 微交互 | 点击/轻触从触点发射 4–24 条火花；不消费事件，可包在按钮或列表外 |
| `ShimmerText` | 文字 | 按实际文本宽度扫过的高光带，可关闭动画 |
| `GradientText` | 文字 | 主题色循环渐变文字，支持自定义色板 |
| `AnimatedNumber` | 文字 | 数值变化滚动计数（Count Up），读屏只播报最终值 |
| `MarqueeText` | 文字 | 无缝跑马灯，支持速度/间距/反向，整体只读一次读屏 |

```kotlin
AuroraBackground(Modifier.fillMaxWidth().height(168.dp).clip(styleShapeLg(LocalUiStyle.current))) {
    Column(Modifier.padding(18.dp)) {
        GradientText("Aurora Gradient", style = MaterialTheme.typography.titleLarge)
        ShimmerText("Shimmer 扫描高亮", style = MaterialTheme.typography.bodyMedium)
        AnimatedNumber(counter.toFloat(), prefix = "计数 ", suffix = " 次")
    }
}

SpotlightCard(onClick = { counter++ }) {
    Text("按住拖动，聚光灯跟随手指", Modifier.padding(18.dp))
}

MovingBorderBox(shape = styleShapeLg(LocalUiStyle.current)) {
    Row(Modifier.padding(16.dp)) { Text("Moving Border") }
}

MagneticBox(onClick = { counter++ }) {
    Text("Magnetic", Modifier.padding(14.dp))
}

ClickSparkBox(onClick = { sparks++ }) {
    Text("Click Spark · $sparks", Modifier.padding(14.dp))
}

Box(Modifier.height(112.dp).clip(RoundedCornerShape(20.dp))) {
    DotGridBackground(Modifier.matchParentSize()) {
        MarqueeText("Dot Grid + MarqueeText · 无缝滚动", Modifier.fillMaxWidth())
    }
    MeteorShower(Modifier.matchParentSize(), meteorCount = 12)
}
```

> 动效均可在无 GPU 的 JVM 单测中验证数学部分（`MotionMath`），Compose UI 测试验证按钮/语义行为。动画时长与数量均做了范围收敛，`NaN`/`Infinity` 输入会回退到安全值；`animate = false` 可关闭背景、文字循环等无限动画，适合低功耗或静态截图场景。

---

## 五、工程结构

```text
uikit/
├── uikit/                               Android Library（com.uuapi.uikit）
│   ├── build.gradle                     依赖、maven-publish 配置
│   └── src/main/java/com/uuapi/uikit/
│       ├── UiKit.kt                     库初始化入口（COUI-Kit）
│       ├── theme/
│       │   ├── Appearance.kt            外观模型、调色板/对比度/配色模式枚举、15 主色
│       │   ├── CuiTheme.kt              UiStyle 四种皮肤、形状、表面、按压反馈
│       │   ├── Theme.kt                 色板管线、Miuix/Mochi Provider 切换
│       │   └── Status.kt                状态等级与语义色
│       ├── CouiControls.kt              四皮肤控件桥接（行/按钮/开关/图标/单选）
│       ├── Typography.kt                UiTextRole 与 UiKitText 四皮肤排版桥接
│       ├── Primitives.kt                GroupCardScope、卡片、标题、MorphDigits、StatusTag、EmptyState 等
│       ├── SettingsRows.kt              设置开关行/动作行
│       ├── SettingsHub.kt               设置分类网格
│       ├── FolkDropdownRow.kt           下拉设置行与主色块
│       ├── FloatingCapsuleBar.kt        悬浮胶囊底栏
│       ├── BarVisibility.kt             滚动隐藏控制
│       ├── GlassEffect.kt               Liquid 模糊与玻璃膜
│       ├── Charts.kt                    WaveChart
│       ├── ActionSheet.kt               底部操作面板
│       ├── FirstRunGuide.kt             首次引导
│       └── motion/                      动效组件（0.6.0 新增）
│           ├── MotionMath.kt            纯曲线、循环渐变、流星/磁吸/倾斜/火花数学
│           ├── MotionInteraction.kt     不消费事件的指针追踪
│           ├── MotionBackgrounds.kt     AuroraBackground / MeteorShower / DotGridBackground
│           ├── MotionSurfaces.kt        SpotlightCard / MovingBorderBox / MagneticBox / TiltCard3D / ClickSparkBox
│           └── MotionText.kt            ShimmerText / GradientText / AnimatedNumber / MarqueeText
│   └── src/test/java/com/uuapi/uikit/  42 项单测：外观、色板、图表、手势、参数边界、API、动效数学
│   └── src/androidTest/...             9 项 Compose UI 语义测试（需真机/模拟器执行）
├── sample/                              示例 App（com.uuapi.uikit.sample）
├── docs/                                README 截图
├── LICENSE                              GPL-3.0
├── NOTICE                               作者与第三方许可说明
└── README.md
```

核心分层：

```text
AppearanceSettings + MaterialKolor
          │
          ▼
   UiKitTheme（色板与状态色）
          │
          ├── 皮肤 Provider：COUI / Miuix / Mochi / Material
          │
          ▼
   CouiControls / Primitives / SettingsRows（统一 API）
          │
          ▼
   业务页面：列表 · 设置 · 图表 · 弹层 · 引导
```

---

## 六、构建与发布

```bash
./gradlew :uikit:assembleDebug            # 编译库 Debug
./gradlew :uikit:assembleRelease          # 编译库 Release
./gradlew :sample:assembleDebug           # 构建示例 APK
adb install -r sample/build/outputs/apk/debug/sample-debug.apk

ANDROID_SERIAL=<serial> ./gradlew :uikit:connectedDebugAndroidTest  # 真机执行 Compose UI 测试
./gradlew :uikit:publishToMavenLocal -PuikitVersion=0.6.0
```

发布坐标：

```text
JitPack（推荐）：       com.github.uuapi:uikit:0.6.0
Maven Local：         com.github.uuapi.uikit:uikit:0.6.0
```

JitPack 会按 `com.github.<owner>:<repository>:<tag>` 规范化坐标，因此云端依赖与本地 `maven-publish` 的 `groupId` 不同。

GitHub：<https://github.com/uuapi/uikit>  
Release：<https://github.com/uuapi/uikit/releases/tag/0.6.0>

---

## 七、兼容性与注意事项

- **Android**：minSdk 31（Android 12），compileSdk 37.2；COUI-Kit 与 Miuix 的底层要求抬高了编译 SDK。
- **Kotlin**：2.4.x；AGP 9.1.0 + 内置 Kotlin，配合 `org.jetbrains.kotlin.plugin.compose`。
- **Mochi 液态玻璃**：依赖 AGSL / RuntimeShader，Android 13+ 效果最完整；低版本由 Mochi 自身分级回退。Mochi 0.5.3 要求 Kotlin 2.3+、minSdk 23，本库 minSdk 31 满足。
- **Mochi 状态栏/窗口效果**：`MochiTheme` / `MochiTheme` 自带窗口效果处理；如果宿主自行管理 edge-to-edge 与系统栏，请在宿主层统一处理 insets，避免重复。
- **COUI-Kit 初始化**：`UiKit.initialize()` 只能通过 Application 调用一次，不要在 Activity 重建时再次初始化。
- **Mochi `Glass` 按钮**：在未提供玻璃材质时自动回退为 Tonal/Filled，不会出现空按钮。
- **Mochi 分组列表**：`GroupCard` 会把子项直接交给 `MochiListCard`。`GroupCardScope` 把 `Column` 标成编译期错误以阻止包住行；块级内容请用 `GroupBlock { ... }`（Box 容器）或 `GroupBlockColumn { ... }`（Column 容器）。
- **系统栏**：库不接管宿主 Activity 的窗口样式；示例 App 在 `MainActivity` 中调用 `enableEdgeToEdge()` 并按 `LocalAppDark` 同步状态栏/导航栏图标明暗，宿主可照此实现。
- **R8 / 压缩**：示例 `release` 已开启 `minifyEnabled = true`，`:sample:assembleRelease` 构建通过；宿主若自定义混淆规则，仍需按实际依赖复核。
- **JitPack**：0.6.0 通过 tag 构建；仓库通过独立 Maven Central 镜像解析 Mochi 0.5.3 等依赖。云端服务异常时，本地模块 / Maven Local 是备选路径。

---

## 八、变更记录

### 0.6.0

- **整合现代 Web 动效到 Compose**：新增 `com.uuapi.uikit.motion` 包，参考 React Bits / Aceternity UI / Motion Primitives / Cult UI / Animate UI 的交互模式，原创实现 12 个组件：`AuroraBackground`、`MeteorShower`、`DotGridBackground`、`SpotlightCard`、`MovingBorderBox`、`MagneticBox`、`TiltCard3D`、`ClickSparkBox`、`ShimmerText`、`GradientText`、`AnimatedNumber`、`MarqueeText`；不引入 WebView/JS 或新增第三方依赖，默认跟随主题与四套皮肤。
- **主题与无障碍**：装饰性 Canvas 统一 `clearAndSetSemantics`；`AnimatedNumber` 读屏只播报最终数值；`MarqueeText` 只读一次完整文案；`ClickSparkBox` 合并按钮语义与点击动作；指针追踪不消费事件，兼容滚动容器与嵌套按钮。
- **健壮性**：`MotionMath` 封装全部曲线/种子/插值，`NaN`/`Infinity` 与越界参数收敛到安全范围；`animate = false` 可关闭无限背景与文字循环；流星和火花使用确定性种子，不在绘制帧内分配随机源。
- **示例与测试**：示例 App「组件」页新增动效展示（极光、聚光卡片、移动描边、3D 倾斜、磁吸、点击火花、点阵 + 跑马灯、流星雨）；新增 7 项动效数学单测（累计 42 项）与 4 项 Compose UI 语义测试（累计 9 项）。
- **文档**：README 新增「动效与微交互」章节与代码示例，NOTICE 注明动效灵感来源但不含其代码。

### 0.5.3

- **引导页版式**：图标缩到 64dp、正文居中并增加水平留白、页码点与内容统一间距；COUI 操作合并为单行，其余皮肤统一为等宽原生按钮行，避免纵向堆叠与长文案被裁切。

### 0.5.2

- **Mochi 下拉勾选**：移除 `FolkDropdownRow` Mochi 项自定义的左侧勾选图标，避免与 `MochiDropdown` 自带选中勾重复。

### 0.5.1

- **Mochi 行图标尺寸**：`StyleRowIcon` 默认提供 24dp 尺寸，修复 Mochi 下 `MochiIcon` 用 `fillMaxSize()` 占满整行、把列表文字挤成竖排的问题。

### 0.5.0

- **COUI 原生容器**：`ActionBottomSheet` 改用真实 COUI `BottomSheet`，`FirstRunGuide` 改用真实 COUI `Dialog` + `CouiDialogAction` 操作区。
- **MIUIX 原生容器**：`ActionBottomSheet` 改用真实 `WindowBottomSheet`，`FirstRunGuide` 改用真实 `WindowDialog`，补上统一翻页动画与页码语义。
- **Compose UI 测试**：新增深色 + RTL 底栏语义回归；当前 5 项 UI 测试覆盖底栏、色板、图表、MIUIX 自定义值与 RTL/深色。
- **测试基线**：35 项单元测试 + 5 项 Compose UI 测试；Compose UI 测试在 OPD2415（API 36）实际执行。

### 0.4.0

- **破坏性变更**：移除 Nothing 皮肤，`UiStyle` 从五项收敛为 `COUI / MIUIX / MOCHI / MATERIAL` 四项；删除 `MochiNothingTheme` 分支、`mochi-nothing` 依赖、Nothing 色板测试、示例入口、截图与文档。
- **迁移兼容**：旧持久化 key `"nothing"` 由 `UiStyle.from()` 自动回退到 `MOCHI`，避免升级后回落到默认 COUI。
- **依赖收敛**：`mochi-nothing` 不再出现在 `api` 依赖和 NOTICE 中，宿主传递依赖随之减少。
- **MIUIX 下拉**：`FolkDropdownRow` 改用原生 `BasicComponent` + `WindowDropdownPopup`，右侧明确显示调用方传入的 `value`，不再被 `options[selectedIndex]` 覆盖。
- **测试**：删除 2 项 Nothing 色板测试，剩余 35 项单元测试；Compose UI 测试增至 4 项，补充 MIUIX 自定义 `value` 回归。

### 0.3.9

- **资源化文案**：为配色模式、调色板说明、颜色规格、对比度、四套皮肤说明、状态等级与 15 个主色新增中英文 Android 字符串资源，并提供稳定资源 ID；旧 `label` / `description` 属性保留兼容。
- **读屏标签**：`KeyColorSwatch` 默认读取本地化主色名称；示例状态标签与外观选项改用资源文案。
- **Compose UI 测试**：新增仪器化语义测试，覆盖底栏页签、主色色板与图表读屏；已在 OPD2415（API 36）通过 `am instrument` 实际执行，3 项全部通过。
- **CI**：CI 构建并校验 Compose UI 测试 APK；连接设备后可运行 `ANDROID_SERIAL=<serial> ./gradlew :uikit:connectedDebugAndroidTest`。云 Runner 无硬件虚拟化，不再强行启动模拟器。
- **原生导航评估**：COUI / MIUIX / Mochi / Material 均有原生导航组件，但依赖宿主 Scaffold/Backdrop 或固定 ImageVector 图标，无法在当前公开 API 下无破坏替换，继续保留统一自定义胶囊栏。

### 0.3.8

- **COUI 文本**：`UiKitText` 在不需要自定义字重时直接调用真实 `CouiText(Text)`；仅调用方传入字重时，才用 COUI 度量后的样式交给 `BasicText`，以保留 API 参数。
- **Mochi 操作格**：`ActionBottomSheet` 在 Mochi 下改用真实 `MochiButton` 承载整个操作格，获得原生按压、圆角与玻璃/实色样式。
- **验证**：单元测试 37 项；Lint、AAR、示例 Debug/Release 与 R8 构建通过。

### 0.3.7

- **数字动画**：`MorphDigits` 改用数值比较判断升降，负数、小数和带符号数值不再按字符串误判方向。
- **图表读屏**：`WaveChart` 增加波动趋势识别与采样范围描述，不再仅凭首尾值判断趋势；描述模板和范围格式均可覆盖。
- **引导**：Mochi 引导补齐与其他皮肤一致的横向翻页动画；页码指示器增加读屏描述并可自定义文案。
- **主色色板**：选中点按种子色亮度自动选黑/白，浅色主色上不再出现低对比度指示点。
- **原生下拉**：COUI 接入真实 `Menu`，MIUIX 接入真实 `WindowDropdownPreference`；Material 仍使用 `DropdownMenu`，Mochi 继续使用 `MochiDropdown`。
- **验证**：单元测试增至 37 项；Lint、AAR、示例 Debug/Release 与 R8 构建通过。

### 0.3.6

- **底栏手势**：fling 改为按独立速度阈值判断，并合并 `consumed` / `available` 速度；不再把 px/s 当作 px 距离参与拖拽阈值，避免轻扫误隐藏。
- **玻璃参数**：`glassEffect` 对 NaN / Infinity 使用安全默认值，再将所有强度限制到 `[0, 1]`；新增单元测试覆盖非有限输入。
- **API 边界**：`FolkDropdownRow` 明确拒绝空选项和越界 `selectedIndex`；`KeyColorSwatch` 默认提供颜色标签的读屏描述。
- **国际化**：`FirstRunGuide` 的上一步/跳过/下一步/开始按钮文案可覆盖；`WaveChart` 的 `ChartAccessibilityLabels` 可覆盖完整读屏描述模板和趋势词。
- **仓库工程化**：新增 GitHub Actions，自动运行单测、Lint、UiKit Release 与示例 R8 构建；第三方镜像仅解析 `io.github.feice11`，其余依赖继续走 Maven Central。
- **验证**：单元测试增至 32 项，全部通过；Lint、AAR、示例 Debug/Release 与 R8 构建通过。

### 0.3.5

- **Mochi 原生整合**：`StyleIcon` 接入 `mochi-icons` / Lucide 符号渲染；`ActionBottomSheet` 使用 `MochiSheet` / `MochiSheetScaffold`；`FirstRunGuide` 使用 `MochiDialog`；`FolkDropdownRow` 使用可控制展开状态的 `MochiDropdown`，不再回退 Material 容器、菜单或图标。
- **COUI 排版**：`UiKitText` 与 `UiKitStyledText` 基于 COUI 字体度量生成样式，保留调用方传入的字重、对齐和自定义文本样式。
- **引导适配**：引导内容支持纵向滚动，大字体、小屏和横屏下按钮保持可访问；页面索引在引导步骤变化时自动纠正。
- **底栏手势**：快速 fling 参与隐藏阈值（0.3.6 已改用正确的速度语义）。
- **API 与无障碍**：图表忽略 NaN / Infinity 并提供趋势内容描述；颜色色板补充单选语义；底栏越界索引改为明确报错。
- **验证**：新增底栏手势与图表健壮性测试，共 19 项单元测试；OPD2415 真机验证 Mochi 引导翻页、原生弹层、原生下拉菜单及 1.5 倍字体下 COUI 引导。

### 0.3.4

- **发布构建**：加入独立 Central 公共镜像，避免 JitPack 改写后的内置镜像尚未同步 Mochi 0.5.3 时误报依赖缺失。
- **示例持久化**：`MainActivity` 用 `rememberSaveable` + `SharedPreferences` 保存外观六项、磨砂底栏开关与引导已读状态，配置变更和进程重启后不再丢失。
- **GroupCard 防护**：新增 `GroupCardScope`，`Column` 在 `GroupCard` 内变为编译期错误；提供 `GroupBlock` / `GroupBlockColumn` 用于块级内容。
- **多操作弹层**：`ActionBottomSheet` 每行 4 项自动换行并支持纵向滚动，不再挤压成窄条。
- **底栏溢出**：`FloatingCapsuleBar` 超过可用宽度时改为横向滚动，保持 56dp 触控区并自动滚动到选中项。
- **玻璃形状**：`glassEffect` 使用外层 `clip(shape)` 约束全层填充与高光，描边改用 `Modifier.border(shape)`，支持任意形状。
- **排版桥接**：新增 `UiKitText` / `UiTextRole`，标题、分组标题、说明、标签、空状态、弹层、引导、分类网格、波线图与底栏标签分别落到 COUI / Miuix / Mochi / Material 的真实文字样式；`MochiStyleRadioButton` 补上 Mochi 的单选指示器；弹层与引导容器形状按皮肤适配。
- **质量**：修复全部 3 个 Lint 警告（`@ChecksSdkIntAtLeast`、`Modifier` 参数顺序、冗余 SDK 判断）；新增外观、图表单测；示例 release 开启 R8 并构建通过。

### 0.3.1

- **完全移除 Material 3 Adaptive**：删除 `androidx.compose.material3.adaptive:*` 依赖及其布局代码与示例分支，设置页统一为单栏「分类网格 + 分组列表」。
- **修复 Mochi 分组卡片整合**：`GroupCard` 将子项直接交给 `MochiListCard`（原实现用 `Column` 包裹导致行几何信息丢失、圆角与按压联动分隔线失效）；`FolkDropdownRow` 在 Mochi 皮肤下改用真实 `MochiListRow`；`RowDivider` 在 Mochi 卡片内不再重复绘制。
- **统一图标桥接**：新增 `StyleIcon`，`EmptyState`、`ActionBottomSheet`、`FirstRunGuide`、`FloatingCapsuleBar`、`SettingsCategoryGrid` 均改用皮肤真实图标组件；`StyleRowIcon` 改用 `Color.Unspecified` 作为默认值，避免用颜色比较判断调用方意图。
- **深色模式内容色**：`UiKitTheme` 显式提供 `LocalContentColor = colorScheme.onBackground`，修复未显式指定颜色的文本（页面标题、弹层标题、空状态标题、引导标题等）在深色主题下变黑不可读的问题。
- **初始化失败不再静默**：`UiKit.initialize()` 不再用 `runCatching` 吞掉 COUI 初始化异常，首次失败会抛出并保持可重试。
- **组件细节**：`MorphDigits` 使用 `clearAndSetSemantics` 提供给读屏并稳定滚动方向；`WaveChart` 首帧直接使用初始数据避免闪一条直线；`FloatingCapsuleBar` 修复 RTL 指示器方向并补充 `Role.Tab` / `selected` 语义；Material `ListItem` 迁移到非弃用重载；示例接入 `enableEdgeToEdge()` 并按 `LocalAppDark` 同步系统栏图标明暗。
- **构建**：Compose 依赖版本统一交给 BOM 管理。

---

## 九、许可证与第三方组件

本项目以 **GNU General Public License v3.0** 发布，详见 [LICENSE](LICENSE) 与 [NOTICE](NOTICE)。

运行时依赖及其许可：

| 依赖 | 用途 | 许可 |
|---|---|---|
| COUI-Kit `coui-material3` / `coui-icons` | ColorOS / COUI 皮肤 | MPL-2.0 |
| Miuix `miuix-ui` / `miuix-preference` / `miuix-icons` | HyperOS / MIUIX 皮肤 | Apache-2.0 |
| Mochi `mochi-compose` / `mochi-ios` / `mochi-icons` | iOS 液态玻璃与 Lucide 符号 | Apache-2.0 / ISC |
| MaterialKolor | 动态配色管线 | Apache-2.0 |
| Liquid | 实时模糊玻璃 | Apache-2.0 |
| AndroidX Compose / Material 3 | 基础 UI | Apache-2.0 |

动效组件的交互概念受 React Bits、Aceternity UI、Motion Primitives、Cult UI 与 Animate UI 等公开项目启发，但本仓库只包含原创 Jetpack Compose 实现，不包含上述项目的代码、脚本或运行时依赖。