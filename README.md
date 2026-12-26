# ApkUiKit · `apkuikit`

面向 Android Jetpack Compose 的多设计语言 UI 组件库：把 **ColorOS / HyperOS / iOS 26 液态玻璃 / Material 3** 四种真实设计体系整合在同一套主题、列表、底栏、弹层与可复用组件之下。

- **不是简单换色**：每套皮肤都接入对应的真实组件库，并保持自己的控件、字体与手感
- **统一外观模型**：一套 `AppearanceSettings` + MaterialKolor 配色引擎管理四套皮肤
- **状态不丢失**：切换皮肤时保留当前页签、弹窗、滚动位置与可保存状态
- **12 个现代动效组件**：极光/流星/点阵背景、聚光卡片、移动描边、磁吸、3D 倾斜、点击火花、渐变/微光文字、滚动计数与跑马灯
- **P0 一条龙组件**：输入框/搜索框/复选框/筛选胶囊/分段控件/滑杆 + Toast/确认弹窗/骨架/下拉刷新 + `ApkUiState`/`AsyncContent`/`ApkUiScaffold`/`WindowWidthClass`
- **0.12.x 新增**：四皮肤通用 `StyleBottomSheet`（0.12.1 修复 COUI 面板内嵌套纵向滚动）、受控 HSV 选色器 `StyleColorPicker` / `StyleColorSwatchGrid`、独立素材库模块 `catalog`；工程加入 Kover 覆盖率、Konsist 架构单测与 tag 自动 Release 工作流
- **完整示例 App**：所有截图与用法都来自 `sample` 可运行工程
- **独立素材库模块**：`catalog` 模块可被任何新项目直接依赖，内置 118 个素材 / 13 个分类（覆盖输入选择、列表、反馈状态、媒体、布局导航、主题配色、动效、弹层、成品区块、界面框架与页面模板，另含图标包、渐变与配色预设）；支持搜索、分类筛选、四皮肤实时预览、展开代码、单条复制，并可勾选多条一键复制合并代码（示例 App 首页「素材」页即由它驱动，接入方式见 3.11）

| 组件页 | Mochi / iOS 液态玻璃 |
|---|---|
| ![组件页](docs/components.png) | ![Mochi](docs/mochi.png) |

---

## 一、四套真实组件皮肤

`ApkUiStyle` 是一个可枚举、可持久化的皮肤维度；切换后整棵页面树立即换用对应组件库与主题 Provider。

| key | 皮肤 | 组件实现 | 配色引擎 | 视觉要点 |
|---|---|---|---|---|
| `coui` | COUI | **COUI-Kit 17.0.1**：`CouiItem` / `CouiSwitch` / `CouiButton` / `CouiText` / `CouiIcon` / `CouiDivider` / `CouiShape` | MaterialKolor → `CouiMaterial3Style` 桥接 | ColorOS 连续圆角、凝光表面、弹性按压 |
| `miuix` | MIUIX | **Miuix 0.9.4**：`BasicComponent` / `Switch` / `Button` / `RadioButton` / `Text` / `Icon` / `Card` / `HorizontalDivider` | MaterialKolor → `MiuixTheme` 的 `Colors` token 映射 | HyperOS 大圆角卡片、响应曲线与触感 |
| `mochi` | Mochi | **Mochi Compose 0.5.0**：`MochiButton` / `MochiSwitch` / `MochiTheme` / `MochiListRow` / `MochiListCard` + `mochi-ios` 材质 | MaterialKolor → `MochiColorScheme` 映射 | iOS 26 液态玻璃、弹簧跟手形变、G2 连续圆角 |
| `material` | Material | AndroidX **Material 3 1.5.0** 原生控件 | MaterialKolor | 原生 `ListItem` / `Switch` / `FilledTonalButton` / `OutlinedButton` |

### 皮肤切换如何保持页面状态

不同皮肤的 Theme Provider 形成不同的组合树。`ApkUiKitTheme` 用 `movableContentOf` 把调用方内容作为可移动节点在不同 Provider 之间搬迁，因此切换皮肤不会重建宿主页面，`rememberSaveable` 的页签、引导状态、弹窗与列表滚动位置都会保留。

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
| `ApkUiKitText` / `ApkUiTextRole` | COUI `CouiText`（自定义字重时用 COUI 度量 + `BasicText`） | `MiuixText(TextStyles)` | `MochiText(TextStyles)` | Material typography |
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
    val apkUiStyle: ApkUiStyle = ApkUiStyle.COUI,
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
        ApkUiKit.initialize()
    }
}
```

```kotlin
var appearance by remember { mutableStateOf(AppearanceSettings()) }

ApkUiKitTheme(appearance = appearance) {
    AppContent()
}
```

`ApkUiKit.initialize()` 内部幂等，重复调用安全；`ApkUiKitTheme` 不需要 `CouiTheme` 包裹。

---

## 三、从零开始：新项目接入教程

> 本章面向第一次接触 ApkUiKit 的开发者：从 Android Studio 新建空工程开始，到第一个四皮肤页面、外观持久化、页面模板与异步状态，每一步都给出可直接复制的完整文件。已经建好工程、只想查依赖坐标的读者可直接跳到 **3.3**；想先看组件清单的可跳到[第四章组件速查](#四组件速查)。

### 3.1 环境与新建工程

| 项目 | 要求 |
|---|---|
| JDK | **17+**（建议 Android Studio 内置 JBR 17 或更高） |
| Android Studio | 支持 **AGP 9.1.0** 的版本（本库示例使用 AGP 内置 Kotlin 支持） |
| Gradle | 随 Android Studio 模板生成（本仓库验证版本 Gradle 9.7.1） |
| Kotlin | **2.4.20**，并应用 `org.jetbrains.kotlin.plugin.compose`（版本与 Kotlin 一致） |
| compileSdk | **37.2**（`compileSdk { version = release(37) { minorApiLevel = 2 } }`） |
| minSdk | **31**（Android 12） |
| Compose BOM | `androidx.compose:compose-bom:2026.09.00`，Material 3 `1.5.0` |

**新建空工程：**

1. Android Studio → **New Project** → 选择 **Empty Activity**（Jetpack Compose 模板）→ Next。
2. Name 填 `MyFirstApkUi`，Package name 填 `com.example.myfirstapkui`，Language 选 **Kotlin**，Minimum SDK 选 **API 31**（Android 12）→ Finish。
3. 等待首次 Gradle Sync 完成。随后按下面 3.2 / 3.3 替换仓库与构建配置（不同 Android Studio 版本生成的模板略有差异，以本仓库 `sample` 的配置为准）。

> 如果你是在已有工程里接入：确认 `minSdk >= 31`、已开启 `buildFeatures { compose = true }`、Kotlin 版本为 2.4.x 并应用了 Compose 编译器插件，然后直接看 3.2 与 3.3 的依赖部分。

### 3.2 配置仓库（`settings.gradle.kts`）

ApkUiKit 发布在 JitPack，必须让**所有模块**都能解析 `com.github.uuapi:apkuikit`。打开工程根目录的 `settings.gradle.kts`，替换为：

```kotlin
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS)
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
}

rootProject.name = "MyFirstApkUi"
include(":app")
```

要点：

- `maven("https://jitpack.io")` 必须在 `dependencyResolutionManagement.repositories` 里，否则 `com.github.uuapi:apkuikit` 会解析失败。
- 如果工程在 `settings.gradle.kts` 之外还在 `build.gradle(.kts)` 或 `allprojects {}` 里声明了仓库，请保持两处都包含 `google()`、`mavenCentral()`、`maven("https://jitpack.io")`，或统一切到上面的集中声明。
- 首次从 JitPack 拉取依赖可能较慢（JitPack 按需构建）；构建失败重试一次通常会命中已生成的缓存。

### 3.3 配置构建文件（`build.gradle.kts`、`gradle.properties`）

**根目录 `build.gradle.kts`：**

```kotlin
plugins {
    id("com.android.application") version "9.1.0" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.4.20" apply false
}
```

**`gradle.properties`：**

```properties
org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8
android.useAndroidX=true
android.suppressUnsupportedCompileSdk=37.2
```

**`app/build.gradle.kts`：**

```kotlin
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.example.myfirstapkui"
    compileSdk {
        version = release(37) { minorApiLevel = 2 }
    }
    buildToolsVersion = "37.0.0"

    defaultConfig {
        applicationId = "com.example.myfirstapkui"
        minSdk = 31
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }

    buildFeatures {
        compose = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlin {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        }
    }
}

dependencies {
    // ApkUiKit：四皮肤主题、控件、动效与页面模板
    implementation("com.github.uuapi:apkuikit:0.12.1")

    // Compose BOM + Material 3（ApkUiKit 也传递依赖它们，显式声明便于统一版本）
    implementation(platform("androidx.compose:compose-bom:2026.09.00"))
    implementation("androidx.compose.material3:material3:1.5.0")

    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.core:core-ktx:1.19.1")
}
```

> **旧模板兼容提示**：如果 Android Studio 模板还带有 `org.jetbrains.kotlin.android` 插件，可保留但版本需与 Kotlin 2.4.x 对齐；关键是**必须**应用 `org.jetbrains.kotlin.plugin.compose`。若依赖解析不到新版本 SDK，请在 Android Studio 的 SDK Manager 安装 **Android 15/16 对应平台**与 **Build-Tools 37.0.0**，并确认 `compileSdk` 为 37.2。
>
> **本地模块方式**（不需要 JitPack）：把仓库 `apkuikit/` 目录放到工程根目录，`settings.gradle.kts` 加 `include(":apkuikit")`，并把依赖改成 `implementation(project(":apkuikit"))`。
>
> **Maven Local 兜底**：在克隆的本仓库执行 `./gradlew :apkuikit:publishToMavenLocal -PapkuikitVersion=0.12.1`，然后 `settings.gradle.kts` 加 `mavenLocal()`，依赖改为 `implementation("com.github.uuapi.apkuikit:apkuikit:0.12.1")`。首次 JitPack 构建较慢时可用这条路径。

Sync 成功后，先跑一次空工程确认工具链正常：

```bash
./gradlew :app:assembleDebug
```

### 3.4 初始化：`Application` 里调用一次 `ApkUiKit.initialize()`

COUI-Kit 需要全局初始化，必须在任何 Compose UI 创建之前完成。新建 `app/src/main/java/com/example/myfirstapkui/MyApplication.kt`：

```kotlin
package com.example.myfirstapkui

import android.app.Application
import com.uuapi.apkuikit.ApkUiKit

class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // 幂等：重复调用安全；首次抛错后会保持可重试
        ApkUiKit.initialize()
    }
}
```

在 `AndroidManifest.xml` 的 `<application>` 上注册：

```xml
<application
    android:name=".MyApplication"
    android:label="@string/app_name"
    android:theme="@style/Theme.MyFirstApkUi">
    <!-- 保留模板里的 MainActivity 声明 -->
</application>
```

注意：

- 只在 `Application.onCreate()` 调用，不要在 Activity / Composable 里反复初始化。
- 不需要用 `CouiTheme` 包裹页面；`ApkUiKitTheme` 已经处理 COUI 的桥接。

### 3.5 第一屏：主题 + 皮肤切换 + 颜色选择器

替换 `MainActivity.kt` 为下面完整代码（先不持久化外观，3.6 再加）：

```kotlin
package com.example.myfirstapkui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import com.uuapi.apkuikit.ApkUiKitText
import com.uuapi.apkuikit.ApkUiTextRole
import com.uuapi.apkuikit.GroupBlock
import com.uuapi.apkuikit.GroupCard
import com.uuapi.apkuikit.PageColumn
import com.uuapi.apkuikit.RowDivider
import com.uuapi.apkuikit.SectionHeader
import com.uuapi.apkuikit.SettingsActionRow
import com.uuapi.apkuikit.StyleColorPicker
import com.uuapi.apkuikit.TopBarTitle
import com.uuapi.apkuikit.theme.ApkUiKitTheme
import com.uuapi.apkuikit.theme.ApkUiStyle
import com.uuapi.apkuikit.theme.AppearanceSettings
import com.uuapi.apkuikit.theme.ColorMode

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { FirstScreen() }
    }
}

@Composable
private fun FirstScreen() {
    // 3.6 会把这里换成带 Saver 的 rememberSaveable + 持久化
    var appearance by remember { mutableStateOf(AppearanceSettings()) }

    ApkUiKitTheme(appearance = appearance) {
        Box(
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surfaceContainer),
        ) {
            PageColumn(Modifier.fillMaxSize()) {
                item {
                    Column(Modifier.padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 8.dp)) {
                        TopBarTitle("我的第一个 ApkUiKit 应用", "四套皮肤 · 一套 API")
                        Spacer(Modifier.height(6.dp))
                        ApkUiKitText(
                            text = "当前皮肤：${appearance.apkUiStyle.label} · 配色模式：${appearance.colorMode.key}",
                            role = ApkUiTextRole.Note,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                item { SectionHeader("先跑起来") }
                item {
                    GroupCard {
                        SettingsActionRow(
                            icon = android.R.drawable.ic_menu_manage,
                            title = "切换皮肤",
                            summary = "COUI → MIUIX → Mochi → Material 循环切换",
                            trailingIcon = android.R.drawable.ic_media_next,
                            onClick = {
                                val styles = ApkUiStyle.entries
                                val next = styles[(appearance.apkUiStyle.ordinal + 1) % styles.size]
                                appearance = appearance.copy(apkUiStyle = next)
                            },
                        )
                        RowDivider()
                        SettingsActionRow(
                            icon = android.R.drawable.ic_menu_view,
                            title = "切换深浅色",
                            summary = "当前：${appearance.colorMode.key}",
                            onClick = {
                                val next = when (appearance.colorMode) {
                                    ColorMode.SYSTEM, ColorMode.MONET_SYSTEM -> ColorMode.LIGHT
                                    ColorMode.LIGHT, ColorMode.MONET_LIGHT -> ColorMode.DARK
                                    else -> ColorMode.SYSTEM
                                }
                                appearance = appearance.copy(colorMode = next)
                            },
                        )
                    }
                }

                item { SectionHeader("0.12.0 新增 · StyleColorPicker") }
                item {
                    GroupCard {
                        GroupBlock(Modifier.padding(16.dp)) {
                            StyleColorPicker(
                                color = Color(appearance.keyColor),
                                onColorChange = { picked ->
                                    // 壁纸取色模式会忽略主色种子，挑种子时顺手切回普通模式
                                    val nextMode = when (appearance.colorMode) {
                                        ColorMode.MONET_SYSTEM -> ColorMode.SYSTEM
                                        ColorMode.MONET_LIGHT -> ColorMode.LIGHT
                                        ColorMode.MONET_DARK -> ColorMode.DARK
                                        else -> appearance.colorMode
                                    }
                                    appearance = appearance.copy(
                                        keyColor = picked.toArgb(),
                                        colorMode = nextMode,
                                    )
                                },
                            )
                        }
                    }
                }

                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }
}
```

运行 `./gradlew :app:installDebug` 或点 Android Studio 的 Run：

- 点击「切换皮肤」应立刻在 COUI / MIUIX / Mochi / Material 四套真实皮肤间切换；页面滚动位置由 `movableContentOf` 保留。
- 拖拽 `StyleColorPicker` 的饱和度/明度面板或色相滑杆，整套主题色立即变化；底部预设色块对应 `KeyColors` 的 15 个种子。

> 第一次接入建议先保持 `enableEdgeToEdge()` 并在页面外层自行处理状态栏图标明暗（进一步可参考 `sample` 的 `SampleApp`：由 `LocalAppDark` 同步 `WindowCompat.getInsetsController`）。`ApkUiKitTheme` 只负责内容主题，不会接管 Activity 窗口。

### 3.6 外观持久化（切皮肤 / 选色不丢）

`AppearanceSettings` 是纯数据类，库不绑定存储方案。推荐保存 6 个字段并还原：`apkUiStyle.key`、`colorMode.key`、`keyColor`、`paletteStyle.key`、`colorSpec.key`、`contrast.key`。新建 `AppearanceStorage.kt`：

```kotlin
package com.example.myfirstapkui

import android.content.Context
import androidx.compose.runtime.saveable.listSaver
import com.uuapi.apkuikit.theme.AppearanceSettings
import com.uuapi.apkuikit.theme.ApkUiStyle
import com.uuapi.apkuikit.theme.ColorMode
import com.uuapi.apkuikit.theme.ColorSpecOption
import com.uuapi.apkuikit.theme.ContrastOption
import com.uuapi.apkuikit.theme.KeyColors
import com.uuapi.apkuikit.theme.PaletteStyleOption

private const val PREFS = "appearance"
private const val KEY_STYLE = "apkUiStyle"
private const val KEY_MODE = "colorMode"
private const val KEY_COLOR = "keyColor"
private const val KEY_PALETTE = "paletteStyle"
private const val KEY_SPEC = "colorSpec"
private const val KEY_CONTRAST = "contrast"

fun loadAppearance(context: Context): AppearanceSettings {
    val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    return AppearanceSettings(
        apkUiStyle = ApkUiStyle.from(p.getString(KEY_STYLE, null)),
        colorMode = ColorMode.from(p.getString(KEY_MODE, null)),
        keyColor = p.getInt(KEY_COLOR, KeyColors.DEFAULT_SEED),
        paletteStyle = PaletteStyleOption.from(p.getString(KEY_PALETTE, null)),
        colorSpec = ColorSpecOption.from(p.getString(KEY_SPEC, null)),
        contrast = ContrastOption.from(p.getString(KEY_CONTRAST, null)),
    )
}

fun saveAppearance(context: Context, settings: AppearanceSettings) {
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
        .putString(KEY_STYLE, settings.apkUiStyle.key)
        .putString(KEY_MODE, settings.colorMode.key)
        .putInt(KEY_COLOR, settings.keyColor)
        .putString(KEY_PALETTE, settings.paletteStyle.key)
        .putString(KEY_SPEC, settings.colorSpec.key)
        .putString(KEY_CONTRAST, settings.contrast.key)
        .apply()
}

/** 让 AppearanceSettings 直接用于 rememberSaveable（旋转 / 进程重建不丢外观状态）。 */
val AppearanceSaver = listSaver<AppearanceSettings, Any>(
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
```

然后在 `MainActivity.kt` 中替换 `FirstScreen()` 里的外观状态（注意补上 `LocalContext`、`LaunchedEffect`、`rememberSaveable` 导入）：

```kotlin
val context = LocalContext.current.applicationContext
var appearance by rememberSaveable(stateSaver = AppearanceSaver) {
    mutableStateOf(loadAppearance(context))
}
LaunchedEffect(appearance) { saveAppearance(context, appearance) }
```

现在切换皮肤、选择主色种子、改变深浅色或调色板后再杀掉进程重开，外观都会还原。

### 3.7 5 分钟搭业务页：六套页面模板

模板位于 `com.uuapi.apkuikit.templates`，会自动适配当前皮肤、主题色与中英文资源；它们只是普通 Composable，放进 `ApkUiKitTheme` 里即可。

**登录页 `LoginTemplate`：**

```kotlin
var username by remember { mutableStateOf("") }
var password by remember { mutableStateOf("") }
var loading by remember { mutableStateOf(false) }
var error by remember { mutableStateOf<String?>(null) }

LoginTemplate(
    username = username,
    onUsernameChange = { username = it },
    password = password,
    onPasswordChange = { password = it },
    onSubmit = {
        loading = true
        error = null
        // 调用你的 ViewModel / Repository；完成后更新 loading 与 error
    },
    loading = loading,
    errorMessage = error,
    onForgot = { /* 跳转找回密码 */ },
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(24.dp),
)
```

**验证码页 `VerifyCodeTemplate`：**

```kotlin
VerifyCodeTemplate(
    code = code,
    onCodeChange = { code = it.filter(Char::isDigit).take(6) },
    onSubmit = { viewModel.verify(code) },
    resendRemainingSeconds = countdown,
    onResend = { viewModel.sendCode() },
    loading = loading,
    errorMessage = error,
    modifier = Modifier.fillMaxSize(),
)
```

**自适应列表-详情页 `ListDetailTemplate`（窄屏列表↔详情，宽屏双栏）：**

```kotlin
val entries = listOf(
    ListDetailEntry(id = "1", title = "第一条消息", subtitle = "刚刚", badge = "2"),
    ListDetailEntry(id = "2", title = "第二条消息", subtitle = "10 分钟前"),
)
var selectedId by rememberSaveable { mutableStateOf<String?>(null) }

ListDetailTemplate(
    entries = entries,
    selectedId = selectedId,
    onSelect = { selectedId = it },
    title = "消息",
    modifier = Modifier.fillMaxSize(),
    detail = { entry ->
        if (entry == null) {
            // 宽屏未选择时显示占位；窄屏不会进入这里
            ApkUiKitText("选择一项查看详情", ApkUiTextRole.EmptyDescription)
        } else {
            Column(Modifier.fillMaxSize().padding(24.dp)) {
                TopBarTitle(entry.title, entry.subtitle)
                Spacer(Modifier.height(12.dp))
                ApkUiKitText("这里放详情内容，列表滚动位置会被保留。", ApkUiTextRole.Note)
            }
        }
    },
)
```

模板还包含 `DashboardTemplate`（仪表盘 + `DashboardMetric` / `DashboardItem`）、`SettingsTemplate`（`TemplateSettingSection` / `TemplateSetting`）与 `AboutTemplate`（`AboutLink`）；完整参数与示例见第四章「页面模板」与 `sample` 的「模板」页签。

### 3.8 异步状态、刷新、Toast 与通用底部面板

**统一异步状态 `ApkUiState` + `AsyncContent`：**

```kotlin
sealed interface OrdersState {
    data object Loading : OrdersState
    data class Ready(val items: List<String>, val refreshing: Boolean = false) : OrdersState
    data class Failed(val message: String?) : OrdersState
}

@Composable
fun OrdersScreen(
    state: ApkUiState<List<String>>,
    onRetry: () -> Unit,
    onRefresh: () -> Unit,
) {
    val toast = rememberToastHostState()
    Box(Modifier.fillMaxSize()) {
        ApkUiPullRefresh(
            isRefreshing = (state as? ApkUiState.Content)?.refreshing == true,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize(),
        ) {
            AsyncContent(
                state = state,
                onRetry = onRetry,
                modifier = Modifier.fillMaxSize(),
            ) { orders ->
                PageColumn(Modifier.fillMaxSize()) {
                    item {
                        Column(Modifier.padding(24.dp)) {
                            TopBarTitle("订单", "共 ${orders.size} 条 · 下拉刷新")
                        }
                    }
                    item {
                        GroupCard {
                            GroupBlock(Modifier.padding(16.dp)) {
                                orders.forEachIndexed { index, order ->
                                    ApkUiKitText(order, ApkUiTextRole.ActionLabel)
                                    if (index != orders.lastIndex) Spacer(Modifier.height(10.dp))
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(24.dp)) }
                }
            }
        }
        ToastHost(
            state = toast,
            modifier = Modifier.align(Alignment.BottomCenter),
            bottomPadding = 24.dp,
        )
    }
}
```

调用方只需把 `Loading / Content(data, refreshing=true) / Empty / Error / Offline` 映射为 `ApkUiState`；`AsyncContent` 会统一显示骨架、空状态、错误重试、离线与内容分支，各分支都可用 `loading = {} / empty = {} / error = {} / offline = {}` 覆写。想弹提示时调用 `toast.success("已保存")`、`toast.error("保存失败")`、`toast.info("已刷新", actionLabel = "撤销", onAction = { ... })`。

**通用底部面板 `StyleBottomSheet`（0.12.0 新增）：**

```kotlin
var showSheet by remember { mutableStateOf(false) }

if (showSheet) {
    StyleBottomSheet(
        title = "筛选条件",
        onDismissRequest = { showSheet = false },
        skipPartiallyExpanded = false, // 仅 Material 皮肤生效
    ) {
        ApkUiKitText("任意内容都可以放进这个四皮肤原生底部面板。", ApkUiTextRole.Note)
        Spacer(Modifier.height(16.dp))
        StyleButton(
            text = "完成",
            onClick = { showSheet = false },
            primary = true,
        )
    }
}
```

`StyleBottomSheet` 在 COUI / MIUIX / Mochi 下走各自真实底部面板宿主，Material 使用 Material 3 `ModalBottomSheet`；现有 `ActionBottomSheet`（大号 tonal 图标动作网格）仍适合快速操作菜单，两者按场景选择。

### 3.9 构建、测试、发布与问题排查

**常用命令（在新工程根目录执行）：**

```bash
./gradlew :app:assembleDebug                 # 编译 Debug APK
./gradlew :app:assembleRelease               # 编译 Release APK
./gradlew :app:installDebug                  # 安装到已连接设备
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

**如果你克隆了本仓库做二次开发 / 贡献：**

```bash
./gradlew :apkuikit:testDebugUnitTest        # 90 项 JVM 单测（含 Konsist 架构规则）
./gradlew :apkuikit:koverXmlReportDebug      # Kover 覆盖率报告（XML + HTML）
./gradlew :apkuikit:koverHtmlReportDebug
./gradlew :apkuikit:lintDebug                # Android Lint
./gradlew :apkuikit:assembleRelease          # 库 Release AAR
./gradlew :apkuikit:assembleDebugAndroidTest # 编译 26 项 Compose UI 测试 APK
ANDROID_SERIAL=<serial> ./gradlew :apkuikit:connectedDebugAndroidTest
./gradlew :catalog:assembleDebug             # 独立素材库模块
./gradlew :catalog:assembleRelease           # 素材库 Release AAR
./gradlew :catalog:testDebugUnitTest         # 素材库数据与合并代码单测
./gradlew :catalog:lintDebug                 # 素材库 Android Lint
./gradlew :catalog:publishToMavenLocal -PapkuikitVersion=0.12.1
./gradlew :sample:assembleDebug              # 示例 App
./gradlew :sample:assembleRelease            # 示例 Release（R8）
```

CI 与发布：

- `.github/workflows/android.yml`：push / PR 到 `main` 时跑 `apkuikit` 单测/Kover/Lint、`catalog` 单测/Lint、库与素材库 Release、UI 测试 APK 与示例 Release，并上传报告。
- `.github/workflows/release.yml`：推送 `x.y.z` 这类 tag 时构建并创建 GitHub Release，自动附带 `apkuikit-release.aar`、`catalog-release.aar` 与 `sample-release.apk`（由 `softprops/action-gh-release` 生成发布说明）。发布新版本：

```bash
# 先在 apkuikit/build.gradle、catalog/build.gradle、sample/build.gradle、README 更新版本号并提交
git tag 0.12.1 && git push origin main 0.12.1
```

**常见问题排查：**

| 现象 | 原因与处理 |
|---|---|
| 解析不到 `com.github.uuapi:apkuikit` | `settings.gradle.kts` 缺少 `maven("https://jitpack.io")`；或 JitPack 首次构建仍在进行，等待后重试 Sync |
| `Unsupported compileSdk 37.2` / 找不到平台 | 安装 Android SDK Platform 37.2 与 Build-Tools 37.0.0；`gradle.properties` 加 `android.suppressUnsupportedCompileSdk=37.2`；确认 AGP 9.1+ |
| 启动崩溃 / COUI 初始化异常 | 忘记在 `Application.onCreate()` 调 `ApkUiKit.initialize()`；`AndroidManifest` 的 `android:name` 没指向自定义 Application |
| 切换皮肤后页签 / 滚动位置重置 | 调用的页面状态必须用 `rememberSaveable`（或 ViewModel）保存；不要在每个皮肤分支各自 `remember` |
| `GroupCard` 内写 `Column { ... }` 编译报错 | Mochi 皮肤要求行作为 `GroupCard` 直接子项；块级内容用 `GroupBlock { ... }` 或 `GroupBlockColumn { ... }` |
| 输入框 / 列表被键盘遮挡 | 页面用 `PageColumn(Modifier.fillMaxSize(), imePadding = true)`，或 `ApkUiScaffold(imePadding = true)`；不要重复叠加 `imePadding` |
| 深色模式文字发黑 / 状态栏看不清 | 主题已提供 `LocalContentColor`；状态栏图标明暗由宿主根据 `LocalAppDark` 调 `WindowCompat.getInsetsController(...)` 同步 |
| Mochi 玻璃 / 模糊不显示 | AGSL / 实时模糊依赖 Android 13+ 且部分设备受限；库会自动降级为静态/半透明，不要静默假设实时模糊可用 |
| R8 后类缺失 | 宿主自定义混淆规则前先验证 `minifyEnabled=true` 的 Release 构建；ApkUiKit 自带 `consumer-rules.pro`，仍冲突时先看第四章兼容性说明 |
| 旧代码 `com.uuapi.uikit` 报红 | 0.11.0 起全量改名到 `com.uuapi.apkuikit`，公开 `Ui*` 符号统一为 `ApkUi*`；迁移表见 3.10 与第八章 |

### 3.10 版本与迁移速览

- **0.12.1**：修复 COUI 皮肤 `StyleBottomSheet` 面板内嵌套纵向滚动；素材库拆为独立 `catalog` 模块（可被新项目直接引入，支持多选合并复制）。
- **0.12.0 新增**：`StyleColorPicker` / `StyleColorSwatchGrid`（HSV 选色、保留 alpha、48dp 语义）、`StyleBottomSheet`（四皮肤通用底部面板）；工程加入 Kover 覆盖率、Konsist 架构单测、tag 自动 Release 工作流。
- **0.11.0 重命名迁移**（破坏性）：依赖坐标 `com.github.uuapi:apkuikit:0.11.0`（Maven Local `com.github.uuapi.apkuikit:apkuikit:0.11.0`）；包名 `com.uuapi.uikit` → `com.uuapi.apkuikit`；公开 API `UiKitTheme` → `ApkUiKitTheme`、`UiKit` → `ApkUiKit`、`UiKitText` → `ApkUiKitText`、`UiTokens` → `ApkUiTokens`、`UiStyle` → `ApkUiStyle`、`UiState` → `ApkUiState`、`UiScaffold` → `ApkUiScaffold`、`UiAvatar` → `ApkUiAvatar` 等（所有顶层 `Ui*` 符号同一规则）；`AppearanceSettings.uiStyle` → `apkUiStyle`，`LocalUiStyle` → `LocalApkUiStyle`，`uiKitTextStyle` → `apkUiKitTextStyle`，`toUiState` → `toApkUiState`。
- **0.10.x**：`StyleTextField` / `StyleCheckbox` / `SegmentedTabs` / `StyleSlider` 接入 COUI / Miuix / Mochi 原生控件；新增 `com.uuapi.apkuikit.templates` 六套页面模板与 `contentPadding` / IME 提交 / 返回手势。
- **0.9.0 / 0.8.0 / 0.7.x**：皮肤字体、头像/加载更多、下拉/筛选/步进器/Toast/确认弹窗/骨架/`ApkUiState`/`ApkUiScaffold`；`ApkUiTokens`、`ApkUiNotice`、`ApkUiBadge`、`ApkUiLinearProgress`、`ApkUiStepIndicator`、`ApkUiAdaptiveGrid`。
- **0.6.0**：新增 `com.uuapi.apkuikit.motion` 12 个现代动效组件；**0.5.3** 移除 Nothing 皮肤，旧持久化值 `"nothing"` 会自动回退到 `MOCHI`（`ApkUiStyle` 仅保留 `COUI / MIUIX / MOCHI / MATERIAL`）。

> 完整逐版本说明见[第八章 变更记录](#八变更记录)。

### 3.11 把素材库引入新项目（`catalog` 模块）

素材库不在示例 App 里，而是一个独立的 Android Library 模块 `catalog`（包名 `com.uuapi.apkuikit.catalog`，依赖 `apkuikit`）。新项目引入它，就得到一个可浏览、实时预览、勾选并复制素材代码的选择器。

**1）加依赖**

同一个仓库里直接依赖模块：

```groovy
// settings.gradle
include ':catalog'
// app/build.gradle（Kotlin DSL 写法：implementation(project(":catalog"))）
implementation project(':catalog')
```

发布到 Maven Local / 私有仓库时使用坐标 `com.github.uuapi.apkuikit:catalog:<版本>`（版本跟随 `apkuikitVersion`，先在仓库根目录执行 `gradlew :catalog:publishToMavenLocal`）。注意 `catalog` 模块目前只存在于 `main`，尚未随任何 tag 发布到 JitPack；在下一个 tag 发布前，请使用同仓库模块依赖或 Maven Local，JitPack 多模块的最终坐标以仓库页面为准。

**2）初始化一次**

`Application.onCreate()` 里照常调用 `ApkUiKit.initialize()`（见 3.4）。预览需要 `ApkUiKitTheme` 提供皮肤与配色，下面三种入口已内置或要求外层提供。

**3）三种接入方式**

```kotlin
// A. 零 Compose 代码：直接启动独立素材选择页（自带主题与返回键）
startActivity(ApkUiCatalogActivity.intent(context))
// 也可以直接打开某个分类：
startActivity(ApkUiCatalogActivity.intent(context, "界面框架"))

// B. 在自己的页面里整屏使用（外层需包 ApkUiKitTheme）
setContent {
    ApkUiKitTheme {
        ApkUiCatalogScreen(
            initialCategory = "输入选择",
            onBack = { finish() },
        )
    }
}

// C. 只嵌入内容，不接管标题栏（适合自己的 Scaffold / 底部导航 tab）
ApkUiCatalogContent(
    modifier = Modifier.fillMaxSize(),
    initialCategory = null,            // 默认全部分类
    toastBottomPadding = 96.dp,        // 底部有导航栏时抬高提示（或传 LocalBottomContentInset）
    onCopied = { label, code -> /* 可上报统计或做二次处理 */ },
)
```

| API | 说明 |
|---|---|
| `ApkUiCatalogActivity` | 独立 Activity（模块 manifest 已声明，`exported=false`），用 `ApkUiCatalogActivity.intent(context, category?)` 构造 Intent |
| `ApkUiCatalogScreen` | 基于 `ApkUiScaffold` 的整屏选择器，支持 `onBack`（含系统返回手势） |
| `ApkUiCatalogContent` | 可嵌入的内容体（`showHeader` 控制是否显示内置标题），自带 Toast 提示与底部定位 |
| `ApkUiCatalog.entries` / `.categories` | 素材数据：`CatalogEntry(id, name, category, description, code, preview)` 与分类名列表，可据此自建列表、搜索或内置清单 |
| `CatalogCategory` | 13 个分类常量（`INPUT`、`FRAMEWORKS` 等）与 `all` |

**选素材怎么用**：搜索或按分类筛选 → 在卡片上点「加入清单」勾选多个素材（底部会浮出已选操作条，显示已选数量与「复制所选代码」「清空」，滚动列表时始终可见）→ 点「复制所选代码」把合并好的 Kotlin 片段复制到剪贴板；也可以点单条卡片的「复制代码」，或展开「查看代码」局部选中。合并代码首行标注 `// ApkUiKit 素材库 · 已选 N 项`，每条带名称、分类与描述注释。部分素材示例引用了 `ic_*` 图标，`catalog/src/main/res/drawable` 与 `sample/src/main/res/drawable` 中都有对应矢量图，可直接复制到新项目的 `res/drawable`。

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
        value = appearance.apkUiStyle.label,
        summary = appearance.apkUiStyle.description,
        options = ApkUiStyle.entries.map { it.label },
        selectedIndex = appearance.apkUiStyle.ordinal,
        onSelect = { appearance = appearance.copy(apkUiStyle = ApkUiStyle.entries[it]) },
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
| `StyleBottomSheet` | 四皮肤通用底部面板，承载任意内容；COUI / MIUIX / Mochi 用原生宿主，Material 走 `ModalBottomSheet`（`skipPartiallyExpanded` 仅 Material 生效） |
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

### 输入、反馈与异步状态（0.7.0 新增，0.8.0 扩充）

这一组补齐「后端只写业务逻辑，前端直接拼页面」需要的 P0 拼图，全部是纯 Compose 自研、跟随四皮肤形状与主题色、不新增依赖：

| API | 类别 | 说明 |
|---|---|---|
| `StyleTextField` | 输入 | 标签 / 占位 / 辅助文案 / 错误态 / 密码 / 多行 / 图标槽 / 形状；校验由调用方持有 |
| `StyleSearchField` | 输入 | 胶囊搜索框，搜索 IME 动作、非空时清除按钮 |
| `StyleCheckbox` | 输入 | 可选 label 的整行开关目标，Checkbox 语义；勾选动画尊重减弱动效 |
| `StyleChip` | 筛选 | 单选/多选共用筛选胶囊，选中态与按压反馈 |
| `SegmentedTabs` | 筛选 | 2–5 段分段控件，弹簧指示器（`LocalMotionEnabled=false` 时瞬切） |
| `StyleSlider` / `StyleSliderRow` | 输入 | 皮肤色滑杆 + 带标题/数值的滑杆行 |
| `StyleColorPicker` / `StyleColorSwatchGrid` | 选色 | 受控 HSV 选色器（饱和度/明度面板 + 色相滑杆 + 预设色板），保留 alpha；48dp 色块、单选语义与禁用态；默认预设 `DefaultStyleColorPresets`（15 个 `KeyColors`） |
| `ToastHost` / `rememberToastHostState()` | 反馈 | 队列式底部提示：`show(message, tone, actionLabel, onAction)`，自动消失、可取消、支持撤销动作 |
| `ConfirmDialog` | 反馈 | 标题/正文/取消/确认；`destructive = true` 使用错误色确认胶囊 |
| `SkeletonBlock` / `SkeletonList` | 加载 | 流光骨架与默认列表骨架，关闭动效时静态 |
| `ApkUiState` / `AsyncContent` | 异步 | `Loading / Content(data, refreshing) / Empty / Error / Offline`，统一骨架、空、错误重试、离线与内容分支，各分支均可覆写 |
| `ApkUiErrorBlock` | 反馈 | 页面内局部错误块（非整屏） |
| `ApkUiScaffold` | 页面壳 | 导航图标 + 标题/副标题 + actions + 限宽居中内容（默认 900dp）+ 可选底栏，安全区只应用一次 |
| `ApkUiPullRefresh` | 手势 | Material 3 `PullToRefreshBox` 封装，配合 `Content.refreshing` |
| `WindowWidthClass` / `rememberWindowWidthClass()` | 自适应 | compact <600 / medium 600–839 / expanded 840–1199 / large 1200–1599 / xlarge ≥1600 |
| `LocalMotionEnabled` / `motionEnabled()` | 无障碍 | 默认跟随系统「移除动画」并监听变化热更新；按压反馈与全部动效组件统一遵循，可用 CompositionLocal 显式覆盖 |
| `StyleTextField` 扩展 | 输入 | `prefix` / `suffix` / `maxLength` / `showCounter` / `clearable` / `focusRequester` |
| `StyleDropdownField` | 输入 | 只读样式 + 下拉菜单选择，四皮肤形状与主题色 |
| `StyleFilterChipRow` | 筛选 | 自动换行的 `StyleChip` 组，支持单选/多选替换 |
| `StyleStepper` | 输入 | 数量/步进器，边界自动禁用 |
| `StyleButton(loading)` | 反馈 | 提交中状态：禁用点击并显示皮肤色进度环 |
| `ApkUiNotice` | 提示 | 页内常驻通知横幅（INFO/SUCCESS/WARNING/ERROR），支持操作与关闭 |
| `ApkUiBadge` / `ApkUiLinearProgress` / `ApkUiStepIndicator` | 展示 | 计数徽标、皮肤形进度条、多步骤指示 |
| `ApkUiAdaptiveGrid` | 布局 | `GridCells.Adaptive` 自适应网格 |
| `WindowWidthClass` 扩展 | 自适应 | `gridColumns`（4/8/12）、`horizontalMarginDp`、`paneCount` |
| `ApkUiState` 扩展 | 异步 | `dataOrNull`、`map`、`isLoading`、`isRefreshing`、`toApkUiState()` |
| `ConfirmDialog(confirmEnabled)` | 反馈 | 可禁用确认按钮（表单校验未通过等） |
| `ToastHostState` 便捷方法 | 反馈 | `success` / `error` / `warning` / `info` |
| `apkUiKitTextStyle` / `skinInputTextStyle` / `skinCaptionTextStyle` | 字体 | 把皮肤字体 ramp 暴露为 `TextStyle`，输入框/下拉/清除按钮统一使用 |
| `StyleFilterChipRow(allowDeselect)` | 筛选 | 单选模式可允许取消选中；`StyleStepper` 越界自动夹紧并保证 48dp 热区 |
| `StyleDropdownField` | 输入 | 下拉菜单与锚点等宽，`stateDescription` 报告展开/收起 |
| `StyleButton(loading)` | 反馈 | 保持启用观感、仅拦截点击、读屏报告加载中；关闭动效时显示静态弧 |
| `ApkUiLinearProgress(indeterminate)` / `ApkUiStepIndicator` | 展示 | 不确定进度条、步骤宽度动画与进度语义 |
| `ApkUiScaffold(imePadding)` | 页面壳 | 表单页可直接开启键盘避让 |
| `ApkUiTokens` | 设计 token | 间距 / 尺寸 / 圆角 / 时长统一入口 |
| `ApkUiAvatar` / `ApkUiAvatarGroup` / `ApkUiImagePlaceholder` | 媒体 | 无依赖首字母头像、头像组（+N 溢出）与图片占位；可传入 Coil 等任意图片内容 |
| `ApkUiLoadMoreFooter` | 分页 | 配合 `ApkUiState.Content(loadingMore, endReached)` 显示加载更多/加载中/没有更多 |

```kotlin
var query by rememberSaveable { mutableStateOf("") }
var volume by rememberSaveable { mutableFloatStateOf(0.4f) }
val toast = rememberToastHostState()

ApkUiScaffold(title = "设备", subtitle = "3 台在线") { padding ->
    PageColumn(Modifier.fillMaxSize(), contentPadding = padding) {
        item { StyleSearchField(query, { query = it }) }
        item { SegmentedTabs(listOf("全部", "推送", "连接"), selected = tab, onSelect = { tab = it }) }
        item { StyleCheckbox(remember, { remember = it }, label = "记住这台设备") }
        item { StyleSliderRow("通知音量", "${(volume * 100).toInt()}%", volume, { volume = it }) }
        item {
            AsyncContent(state, onRetry = vm::retry) { data -> DeviceList(data) }
        }
    }
}
ToastHost(toast, Modifier.align(Alignment.BottomCenter))
```

```kotlin
// 事件中
toast.show("已复制诊断报告", ToastTone.SUCCESS, actionLabel = "撤销") { undo() }
ConfirmDialog(visible = showClear, title = "清除本地缓存？", message = "设置不会受影响",
    confirmLabel = "清除", destructive = true, onConfirm = { clear(); showClear = false }, onDismiss = { showClear = false })

// 状态分支
sealed interface ApkUiState<out T> // Loading / Content(data, refreshing) / Empty / Error(message) / Offline
```

### 四皮肤原生输入桥接（0.10.0）

`StyleTextField`、`StyleCheckbox`、`SegmentedTabs`、`StyleSlider` 现在按 `LocalApkUiStyle` 分发到各皮肤真实控件，缺少的能力自动回落到统一 Material 实现：

| 控件 | COUI | Miuix | Mochi | Material 兜底条件 |
|---|---|---|---|---|
| `StyleTextField` | `CouiTextField`（title/placeholder/leading/prefix/trailing + 外框错误态） | `MiuixTextField`（String 重载，label/leading/trailing） | `MochiTextField`（error/supportingText/maxLength/clearButton/secure 全支持） | COUI：传 `focusRequester`；MIUIX：传 `prefix`/`suffix`；MOCHI：`prefix`/`suffix`/`focusRequester`/`readOnly`；`StyleSearchField` 复用 `StyleTextField` |
| `StyleCheckbox` | `CouiCheckbox` 视觉 + 外层整行 toggleable | `MiuixCheckbox`（`onClick = null`） | `MochiCheckbox`（`onCheckedChange = null`） | MATERIAL 使用自绘勾选动画；整行语义与 48dp 热区统一 |
| `SegmentedTabs` | `CouiSegmentedControl` | `MiuixTabRow` | `MochiSegmentedControl` | MATERIAL 使用自研弹簧指示器实现 |
| `StyleSlider` | `CouiSlider` | `MiuixSlider` | `MochiSlider` | MATERIAL 使用 Material 3 `Slider` |

> 原生控件的字体通过 `skinInputTextStyle()` / `skinCaptionTextStyle()` 对齐；辅助/错误/计数行在 COUI/MIUix 原生输入框下方统一渲染，Mochi 由 `MochiTextField` 自带。点击清除、`clearable` 与展开状态语义在三种原生实现中保持一致。

### 页面模板（`com.uuapi.apkuikit.templates`，0.10.0）

| 模板 | 用途 | 关键参数 / 数据 |
|---|---|---|
| `LoginTemplate` | 登录页：标题/副标题、账号密码、错误提示、加载提交、忘记密码 | `username/password`、`onSubmit`、`loading`、`errorMessage`、`onForgot` |
| `VerifyCodeTemplate` | 验证码页：纯数字过滤、长度限制、倒计时重发 | `code/codeLength`、`resendRemainingSeconds`、`onResend` |
| `DashboardTemplate` | 仪表盘：滚动容器、双列指标卡片、最近动态、骨架加载 | `DashboardMetric`、`DashboardItem`、`loading` |
| `ListDetailTemplate` | 自适应列表详情：宽屏双栏、窄屏列表↔详情切换 | `ListDetailEntry`、`selectedId/onSelect`、`detail` 槽 |
| `SettingsTemplate` | 设置页：`ApkUiScaffold` + 分组开关/跳转行 | `TemplateSettingSection` / `TemplateSetting`、`onToggle`、`onItemClick` |
| `AboutTemplate` | 关于页：头像、名称版本、描述、链接与开源许可入口 | `AboutLink`、`onLicenses`、`icon`（可传图片） |

```kotlin
// 登录示例
var user by rememberSaveable { mutableStateOf("") }
var pass by rememberSaveable { mutableStateOf("") }
LoginTemplate(
    username = user, onUsernameChange = { user = it },
    password = pass, onPasswordChange = { pass = it },
    onSubmit = viewModel::login,
    loading = ui.loading,
    errorMessage = ui.error,
)

// 列表详情
ListDetailTemplate(
    entries = entries, selectedId = selected, onSelect = { selected = it },
    detail = { entry -> DeviceDetail(entry) },
)
```

示例 App 新增「模板」页签，可在四皮肤下切换查看六套模板（SegmentedTabs 选择子页）。

### 动效与微交互（0.6.0 新增）

`com.uuapi.apkuikit.motion` 把截图里 React Bits / Aceternity UI / Motion Primitives / Cult UI / Animate UI 这类现代 Web 动效的交互模式，做成 **纯 Jetpack Compose 的原创实现**（不引入 WebView、JS 或额外第三方依赖，颜色默认跟随 Material 主题与四套皮肤）。所有装饰画布对无障碍隐藏，交互组件保留按钮语义与点击动作。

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
AuroraBackground(Modifier.fillMaxWidth().height(168.dp).clip(styleShapeLg(LocalApkUiStyle.current))) {
    Column(Modifier.padding(18.dp)) {
        GradientText("Aurora Gradient", style = MaterialTheme.typography.titleLarge)
        ShimmerText("Shimmer 扫描高亮", style = MaterialTheme.typography.bodyMedium)
        AnimatedNumber(counter.toFloat(), prefix = "计数 ", suffix = " 次")
    }
}

SpotlightCard(onClick = { counter++ }) {
    Text("按住拖动，聚光灯跟随手指", Modifier.padding(18.dp))
}

MovingBorderBox(shape = styleShapeLg(LocalApkUiStyle.current)) {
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
apkuikit/
├── apkuikit/                               Android Library（com.uuapi.apkuikit）
│   ├── build.gradle                     依赖、maven-publish 配置
│   └── src/main/java/com/uuapi/apkuikit/
│       ├── ApkUiKit.kt                     库初始化入口（COUI-Kit）
│       ├── theme/
│       │   ├── Appearance.kt            外观模型、调色板/对比度/配色模式枚举、15 主色
│       │   ├── CuiTheme.kt              ApkUiStyle 四种皮肤、形状、表面、按压反馈
│       │   ├── Theme.kt                 色板管线、Miuix/Mochi Provider 切换
│       │   └── Status.kt                状态等级与语义色
│       ├── CouiControls.kt              四皮肤控件桥接（行/按钮/开关/图标/单选）
│       ├── Typography.kt                ApkUiTextRole 与 ApkUiKitText 四皮肤排版桥接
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
│       ├── Inputs.kt                    0.7.0：StyleTextField/Search/Checkbox/Chip/SegmentedTabs/Slider
│       ├── MoreInputs.kt                0.8.0：StyleDropdownField/StyleFilterChipRow/StyleStepper
│       ├── Widgets.kt                   0.8.0：ApkUiNotice/ApkUiBadge/ApkUiLinearProgress/ApkUiStepIndicator/ApkUiState 扩展
│       ├── ColorPicker.kt               0.12.0：StyleColorPicker/StyleColorSwatchGrid/HSV 数学与预设
│       ├── Sheets.kt                    0.12.0：StyleBottomSheet 四皮肤通用底部面板
│       ├── Media.kt                     0.9.0：ApkUiAvatar/ApkUiAvatarGroup/ApkUiImagePlaceholder
│       ├── SkinTypography.kt            0.9.0：皮肤字体 TextStyle helper
│       ├── Tokens.kt                    0.9.0：ApkUiTokens 间距/尺寸/时长
│       ├── NativeInputs.kt              0.10.0：StyleTextField 三皮肤原生桥接与兜底
│       ├── templates/Templates.kt       0.10.0：登录/验证码/仪表盘/列表详情/设置/关于模板
│       ├── Feedback.kt                  0.7.0：ToastHost/ConfirmDialog/Skeleton/AsyncContent/ApkUiState
│       ├── Layout.kt                    0.7.0：ApkUiScaffold/ApkUiPullRefresh/WindowWidthClass
│       ├── MotionSettings.kt            0.7.0：LocalMotionEnabled 与系统动画缩放
│       └── motion/                      动效组件（0.6.0 新增）
│           ├── MotionMath.kt            纯曲线、循环渐变、流星/磁吸/倾斜/火花数学
│           ├── MotionInteraction.kt     不消费事件的指针追踪
│           ├── MotionBackgrounds.kt     AuroraBackground / MeteorShower / DotGridBackground
│           ├── MotionSurfaces.kt        SpotlightCard / MovingBorderBox / MagneticBox / TiltCard3D / ClickSparkBox
│           └── MotionText.kt            ShimmerText / GradientText / AnimatedNumber / MarqueeText
│   └── src/test/java/com/uuapi/apkuikit/  90 项单测：外观、色板、图表、手势、参数边界、API、动效数学、P0 状态、断点、扩展、HSV 颜色与 Konsist 架构规则
│   └── src/androidTest/...             26 项 Compose UI 语义测试（需真机/模拟器执行）
├── catalog/                              独立素材库模块（com.uuapi.apkuikit.catalog，依赖 apkuikit）
│   ├── build.gradle                     依赖、maven-publish 配置
│   └── src/main/
│       ├── AndroidManifest.xml          声明 ApkUiCatalogActivity
│       ├── res/drawable/                素材示例用到的 45 个矢量图标
│       ├── java/com/uuapi/apkuikit/catalog/
│       │   ├── CatalogTab.kt            ApkUiCatalog / ApkUiCatalogContent / ApkUiCatalogScreen
│       │   ├── CatalogActivity.kt       可单独启动的素材选择页（同步状态栏图标明暗）
│       │   ├── CatalogEntries.kt        CatalogCategory / CatalogEntry / 基础素材与预览
│       │   ├── CatalogRecipes.kt        成品区块与视觉资源素材
│       │   ├── CatalogKit.kt            图标包 / 渐变 / 配色等素材
│       │   └── CatalogFrameworks.kt     9 套整页界面框架素材与预览
│       └── test/.../CatalogTest.kt      素材清单/分类/字段完整性与合并代码格式单测
├── sample/                              示例 App（com.uuapi.apkuikit.sample，依赖 catalog）
├── docs/                                README 截图
├── .github/workflows/                   android.yml（CI + Kover）与 release.yml（tag 自动 Release）
├── LICENSE                              GPL-3.0
├── NOTICE                               作者与第三方许可说明
└── README.md
```

核心分层：

```text
AppearanceSettings + MaterialKolor
          │
          ▼
   ApkUiKitTheme（色板与状态色）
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
./gradlew :apkuikit:assembleDebug            # 编译库 Debug
./gradlew :apkuikit:assembleRelease          # 编译库 Release
./gradlew :sample:assembleDebug           # 构建示例 APK
adb install -r sample/build/outputs/apk/debug/sample-debug.apk

ANDROID_SERIAL=<serial> ./gradlew :apkuikit:testDebugUnitTest        # 90 项 JVM 单测
./gradlew :apkuikit:koverHtmlReportDebug     # Kover 覆盖率 HTML 报告
./gradlew :apkuikit:connectedDebugAndroidTest  # 真机执行 26 项 Compose UI 测试
./gradlew :catalog:testDebugUnitTest        # 素材库数据与合并代码单测
./gradlew :catalog:lintDebug                # 素材库 Android Lint
./gradlew :apkuikit:publishToMavenLocal -PapkuikitVersion=0.12.1
./gradlew :catalog:publishToMavenLocal -PapkuikitVersion=0.12.1
```

发布坐标：

```text
JitPack（推荐）：         com.github.uuapi:apkuikit:0.12.1
Maven Local：           com.github.uuapi.apkuikit:apkuikit:0.12.1
Maven Local（素材库）：   com.github.uuapi.apkuikit:catalog:0.12.1
JitPack（素材库）：       com.github.uuapi.apkuikit:catalog:<版本>（下一个 tag 起提供；当前请用模块依赖或 Maven Local）
```

JitPack 会按 `com.github.<owner>:<repository>:<tag>` 规范化坐标，因此云端依赖与本地 `maven-publish` 的 `groupId` 不同；多模块仓库的子模块坐标为 `com.github.<owner>.<repository>:<module>:<tag>`。

GitHub：<https://github.com/uuapi/apkuikit>  
Release：<https://github.com/uuapi/apkuikit/releases/tag/0.12.1>

---

## 七、兼容性与注意事项

- **Android**：minSdk 31（Android 12），compileSdk 37.2；COUI-Kit 与 Miuix 的底层要求抬高了编译 SDK。
- **Kotlin**：2.4.x；AGP 9.1.0 + 内置 Kotlin，配合 `org.jetbrains.kotlin.plugin.compose`。
- **Mochi 液态玻璃**：依赖 AGSL / RuntimeShader，Android 13+ 效果最完整；低版本由 Mochi 自身分级回退。Mochi 0.5.3 要求 Kotlin 2.3+、minSdk 23，本库 minSdk 31 满足。
- **Mochi 状态栏/窗口效果**：`MochiTheme` / `MochiTheme` 自带窗口效果处理；如果宿主自行管理 edge-to-edge 与系统栏，请在宿主层统一处理 insets，避免重复。
- **COUI-Kit 初始化**：`ApkUiKit.initialize()` 只能通过 Application 调用一次，不要在 Activity 重建时再次初始化。
- **Mochi `Glass` 按钮**：在未提供玻璃材质时自动回退为 Tonal/Filled，不会出现空按钮。
- **Mochi 分组列表**：`GroupCard` 会把子项直接交给 `MochiListCard`。`GroupCardScope` 把 `Column` 标成编译期错误以阻止包住行；块级内容请用 `GroupBlock { ... }`（Box 容器）或 `GroupBlockColumn { ... }`（Column 容器）。
- **系统栏**：库不接管宿主 Activity 的窗口样式；示例 App 在 `MainActivity` 中调用 `enableEdgeToEdge()` 并按 `LocalAppDark` 同步状态栏/导航栏图标明暗，宿主可照此实现。
- **R8 / 压缩**：示例 `release` 已开启 `minifyEnabled = true`，`:sample:assembleRelease` 构建通过；宿主若自定义混淆规则，仍需按实际依赖复核。
- **JitPack**：0.12.1 通过 tag 构建（推送 tag 后 `Release` 工作流自动附加 `apkuikit` / `catalog` 的 AAR 与示例 APK；`catalog` 模块自下一个 tag 起随仓库发布）；仓库通过独立 Maven Central 镜像解析 Mochi 0.5.0 等依赖。云端服务异常或使用未发布的 `catalog` 模块时，本地模块 / Maven Local 是备选路径。

---

## 八、变更记录

### 未发布（main）

- **独立素材库模块**：新增 Android Library 模块 `catalog`（`com.uuapi.apkuikit.catalog`，依赖 `apkuikit`），把原示例 App 内的 118 个素材 / 13 个分类迁出；公开 `ApkUiCatalogActivity`、`ApkUiCatalogScreen`、`ApkUiCatalogContent` 与 `ApkUiCatalog.entries` / `.categories`，支持搜索、分类筛选、四皮肤实时预览、展开/单条复制与多选合并复制；模块内自带 ToastHost 与 45 个矢量图标；README 新增 3.11 接入章节并同步工程结构、构建与发布说明。
- **示例 App**：`sample` 依赖 `catalog`，首页「素材」页改由 `ApkUiCatalogContent` 提供；`sample` 的 `versionName` 同步到 0.12.1。
- **测试与体验**：新增 `CatalogTest`（素材清单/分类/字段完整性、合并代码格式单测）；已选操作条改为底部悬浮条，滚动列表时始终可复制；独立素材页同步状态栏/导航栏图标明暗。
- **工程与 CI**：`settings.gradle` 增加 `include ':catalog'`；CI / Release 工作流增加 `:catalog:testDebugUnitTest`、`:catalog:lintDebug` 与 `:catalog:assembleRelease`，Release 附件增加 `catalog-release.aar`。

### 0.12.1

- **修复**：COUI 皮肤 `StyleBottomSheet` 在面板内列表滚动时出现嵌套纵向滚动冲突（`Sheets.kt`）；版本号更新为 0.12.1。

### 0.12.0

- **选色组件**：新增 `ColorPicker.kt`：`StyleColorPicker`（饱和度/明度二维面板 + 色相滑杆 + 预设色块，受控 API、保留 alpha、非有限输入安全回退、颜色变灰时保留色相）、`StyleColorSwatchGrid`（自动换行、48dp 热区、RadioButton 语义与选中描边）、`DefaultStyleColorPresets`；新增中英文无障碍资源 4 条，并补充 7 项 HSV 数学单测。
- **通用底部面板**：新增 `Sheets.kt` 的 `StyleBottomSheet`：按皮肤分发 `CouiBottomSheet` / `WindowBottomSheet` / `MochiSheet` / Material 3 `ModalBottomSheet`，支持标题、`modifier` 与 Material 侧 `skipPartiallyExpanded`，填补 `ActionBottomSheet` 只能放图标动作的空白。
- **工程与 CI**：接入 Kover 0.9.11（`koverXmlReportDebug` / `koverHtmlReportDebug`，排除 `R` / `BuildConfig`）与 Konsist 0.18.1 架构规则（生产代码留在 `com.uuapi.apkuikit` 命名空间、模板不依赖 sample / motion）；CI 上传覆盖率报告；新增 `.github/workflows/release.yml`，tag 触发构建并通过 `action-gh-release` 发布 AAR 与示例 APK。
- **示例与文档**：示例「组件」页新增 `StyleColorPicker` 与 `StyleBottomSheet` 演示；新增 2 项 Compose UI 语义测试（累计 26 项）；README 第三章重写为「从零开始：新项目接入教程」（环境、完整 Gradle 文件、初始化、第一屏、持久化、模板、异步状态、构建/排查/迁移）。
- **单测**：90 项 JVM 单测全过（81 + 7 颜色数学 + 2 Konsist 架构规则）；lint 零告警。

### 0.11.0

- **全量重命名**：库名与制品改为 `apkuikit`（Gradle 模块 `:apkuikit`、JitPack 坐标 `com.github.uuapi:apkuikit`、Maven Local `com.github.uuapi.apkuikit:apkuikit`）；Kotlin 包 `com.uuapi.uikit` → `com.uuapi.apkuikit`（`.theme` / `.motion` / `.templates` / `.sample` 同步）。
- **公开 API 统一 `ApkUi` 前缀**：`UiKit` → `ApkUiKit`、`UiKitTheme` → `ApkUiKitTheme`、`UiKitText` → `ApkUiKitText`、`UiTokens` → `ApkUiTokens`、`UiStyle` → `ApkUiStyle`、`UiState` → `ApkUiState`、`UiScaffold` → `ApkUiScaffold`、`UiAdaptiveGrid` / `UiAvatar` / `UiBadge` / `UiNotice` 等全部 `Ui*` 顶层符号；`AppearanceSettings.uiStyle` → `apkUiStyle`，`LocalUiStyle` → `LocalApkUiStyle`，`uiKitTextStyle` → `apkUiKitTextStyle`，`toUiState` → `toApkUiState`。
- **资源与示例**：字符串/图标资源前缀 `uikit_` → `apkuikit_`（`ic_uikit_*` → `ic_apkuikit_*`）；示例包名 `com.uuapi.apkuikit.sample`、主题 `Theme.ApkUiKitSample`、应用名 `ApkUiKit`。
- **构建与 CI**：发布属性 `uikitVersion` → `apkuikitVersion`，Gradle 任务 `:uikit:*` → `:apkuikit:*`，GitHub 仓库与 JitPack 仓库名改为 `apkuikit`。

### 0.10.1

- **本地化**：英语成为默认资源（`values/`），中文迁至 `values-zh/`，其他语言不再回退中文；`FirstRunGuide` 与图表无障碍文案全部资源化；UI 测试不再依赖设备语言。
- **输入健壮性与无障碍**：`StyleTextField` 的 `maxLength` 不再拆坏代理对、只读时禁止清除、Mochi 支持 `onClear` / 自定义清除描述、Miuix `label+placeholder` 与 Mochi `minLines > 1` 回退共享实现；`SegmentedTabs` 禁用 Miuix 回退共享实现；`StyleSlider` 归一化反向/非有限范围；`StyleStepper` 溢出改为增长；`ApkUiAvatar` 不可点时也播报名称；`SettingsActionRow` Mochi trailing 图标、`FolkDropdownRow` `leadingSize` 修正；`FloatingCapsuleBar` 索引夹紧并跟随减弱动效。
- **动效与图表**：`MotionSettings` 全进程共享一个 `ContentObserver` 且不在组合期写状态；`ShimmerText` / `GradientText` 绘制期动画；`MorphDigits` / `ApkUiStepIndicator` 跟随减弱动效；Aurora/DotGrid/Meteor 循环接缝连续、`loopGradient` 夹紧、倾斜与密度无关；`WaveChart` 过渡从当前帧重新采样；`sampleTrend` 识别突增回落；`BottomBarVisibility` fling 阈值按 KDoc 执行。
- **模板与布局**：`ListDetailTemplate` 支持系统返回手势并保留列表滚动位置；`LoginTemplate` 新增 `usernameKeyboardType` 与 IME Next/Done 提交；`VerifyCodeTemplate` IME Done 提交；各模板支持 `contentPadding`；`ApkUiScaffold` 延迟解析底部 inset、`imePadding` 不重复计算键盘、FAB 避开导航栏/键盘；`PageColumn(imePadding)`。
- **示例**：窗口级统一 `ToastHost`、页签状态保留、胶囊栏底部边界含导航栏、输入页随键盘上移并滚动获焦字段、强制深色启动不再闪白、选择主色种子时自动退出 Monet。
- **测试与依赖**：单测 81 项、Compose UI 测试 24 项（新增输入安全、动效数学、图表与模板用例）；`androidx.test:runner` 升至 1.7.0，库 lint 零告警。

### 0.10.0

- **原生输入桥接**：新增 `NativeInputs.kt`；`StyleTextField` 按皮肤分发 `CouiTextField` / `MiuixTextField` / `MochiTextField`，不支持的特性（前缀后缀、只读、外部 focusRequester 等组合）自动回落 Material 实现；`StyleCheckbox` 使用 `CouiCheckbox` / `MiuixCheckbox` / `MochiCheckbox` 视觉；`SegmentedTabs` 使用 `CouiSegmentedControl` / `MiuixTabRow` / `MochiSegmentedControl`；`StyleSlider` 使用 `CouiSlider` / `MiuixSlider` / `MochiSlider`；`StyleSearchField` 继承原生文本输入。
- **页面模板**：新增 `com.uuapi.apkuikit.templates` 包：`LoginTemplate`、`VerifyCodeTemplate`、`DashboardTemplate`、`ListDetailTemplate`、`SettingsTemplate`、`AboutTemplate` 及其数据类；统一使用 ApkUiTokens、皮肤形状与资源文案（中/英）。
- **示例与测试**：示例新增「模板」页签展示六套模板；新增 5 项模板 Compose UI 测试（累计 24 项）。

### 0.9.0

- **修复**：`StyleStepper` 越界值显示夹紧、步进基于夹紧值计算；`ApkUiNotice` 操作/关闭按钮 48dp 热区与关闭按钮 `clearAndSetSemantics`；`StyleTextField` 辅助行左侧 `weight(1f)` 防止挤爆计数；`StyleChip` 48dp 热区；`StyleFilterChipRow(allowDeselect)`；`StyleDropdownField` 菜单跟随锚点宽度并报告展开/收起状态；`StyleSearchField` 复用 `StyleTextField(clearable)` 的清除按钮实现。
- **皮肤字体**：新增 `apkUiKitTextStyle`、`skinInputTextStyle`、`skinCaptionTextStyle`；输入框文本、标签、占位、错误/辅助文案、计数、前后缀与清除按钮全部使用当前皮肤字体 ramp。
- **按钮与进度**：`StyleButton(loading)` 保持启用观感并拦截点击，读屏播报“加载中”，关闭动效时显示静态弧；`ApkUiLinearProgress` 支持 `indeterminate`；`ApkUiStepIndicator` 宽度动画 + `ProgressBarRangeInfo` 语义。
- **布局与媒体**：`ApkUiScaffold(imePadding)`；`ApkUiTokens` 统一定义间距/尺寸/圆角/时长；新增 `ApkUiAvatar`、`ApkUiAvatarGroup`、`ApkUiImagePlaceholder`。
- **分页**：`ApkUiState.Content` 增加 `loadingMore` / `endReached`，新增 `ApkUiLoadMoreFooter`。
- **示例与测试**：示例展示头像、头像组、步骤条、加载更多页脚；新增 3 项单测（累计 62 项）与 2 项 Compose UI 测试（累计 19 项）。

### 0.8.0

- **输入扩充**：`StyleTextField` 支持 `prefix`/`suffix`/`maxLength`/`showCounter`/`clearable`/`focusRequester`；新增 `StyleDropdownField`、`StyleFilterChipRow`、`StyleStepper`。
- **反馈扩充**：`StyleButton` 支持 `loading`；新增 `ApkUiNotice`（四语义色、操作与关闭）、`ApkUiBadge`、`ApkUiLinearProgress`、`ApkUiStepIndicator`；`ConfirmDialog` 支持 `confirmEnabled`；`ToastHostState` 新增 `success/error/warning/info`。
- **异步与布局**：`ApkUiState` 增加 `dataOrNull`/`map`/`isLoading`/`isRefreshing`/`toApkUiState()`；`ApkUiScaffold` 新增 `floatingActionButton`；新增 `ApkUiAdaptiveGrid`；`WindowWidthClass` 增加网格列数/边距/窗格数。
- **动效**：`rememberSystemMotionEnabled()` 用 `ContentObserver` 监听系统动画缩放热更新；`stylePress`/`folkPressScale` 在减弱动效下直接瞬切。
- **示例与测试**：示例 P0 展示区加入前后缀/计数/清除、下拉、筛选组、步进器、loading 按钮、通知横幅、徽标与进度条；新增 8 项 Compose UI 测试（累计 17 项）与 7 项单测（累计 59 项）。

### 0.7.1

- **修复 `SegmentedTabs` 布局**：内容宽度不再重复扣减 padding，指示器与分段等分对齐；段高提高到 40dp 以容纳大字号，最小高度 48dp。
- **全局减弱动效真正生效**：`StyleCheckbox`、`StyleChip`、`SegmentedTabs` 改走 `motionEnabled()`；`com.uuapi.apkuikit.motion` 全部组件（Aurora/Meteor/DotGrid、Shimmer/Gradient/AnimatedNumber/Marquee、Spotlight/MovingBorder/Magnetic/Tilt/ClickSpark）接入 `motionEnabled()`，系统关闭动画或 `LocalMotionEnabled=false` 时回到静态形态。
- **文案资源化**：搜索框占位/清除描述、状态默认标题与描述、确认/取消/重试按钮进入 `strings.xml`，组件参数改为可覆盖默认值。
- **`ConfirmDialog`**：内容区限高可滚动、表面使用 `styleSurface`（凝光/描边跟随皮肤）、危险确认按钮改用皮肤形状 + 按压反馈。
- **`ToastHost`**：队列上限 8 条并合并相邻相同文案；状态操作加同步保护；不再合并语义，保留“撤销”按钮独立可点。
- **`ApkUiScaffold`**：`contentPadding` 自动叠加底部安全区；顶栏跟随 `maxContentWidth` 居中，宽屏标题不再与内容错位。
- **`AsyncContent` / `ApkUiState`**：空/错/离线占位垂直居中；`ApkUiState.Error` 增加 `cause` 与 `retryable`；默认空/错/离线文案改读资源。
- **无障碍**：`SkeletonBlock` 清空语义、`StyleCheckbox` 合并 label 与勾选语义。
- **测试**：新增 3 项单测（累计 52 项）覆盖 Toast 重复合并、队列上限与错误态字段。

### 0.7.0

- **P0 输入体系**：新增 `StyleTextField`（标签/占位/辅助/错误/密码/多行/图标槽）、`StyleSearchField`、`StyleCheckbox`、`StyleChip`、`SegmentedTabs`（弹簧指示器）、`StyleSlider` / `StyleSliderRow`；统一 Capsule 形状、主题色与无障碍语义。
- **P0 反馈体系**：`ToastHost` + `ToastHostState`（队列、自动消失、可打断、支持动作）、`ConfirmDialog`（普通/危险操作）、`SkeletonBlock` / `SkeletonList`、`ApkUiErrorBlock`。
- **异步状态与页面壳**：`ApkUiState`（Loading / Content / Empty / Error / Offline）+ `AsyncContent` 统一各状态分支；`ApkUiScaffold` 统一 TopBar/安全区/限宽内容/底栏槽；`ApkUiPullRefresh` 封装 Material 3 下拉刷新；`WindowWidthClass` 五档断点与 `rememberWindowWidthClass()`。
- **减弱动效**：`LocalMotionEnabled` 默认跟随系统动画缩放，`motionEnabled()` / `motionDuration()` 统一读取；Toast、Segmented、Skeleton、Checkbox 等已接入。
- **示例与测试**：示例「组件」页新增「输入、反馈与状态 · P0」展示区（含五种 `ApkUiState` 切换与确认弹窗）；新增 7 项单测（累计 49 项）覆盖断点、Toast 队列/取消/空白与 `ApkUiState`。

### 0.6.0

- **整合现代 Web 动效到 Compose**：新增 `com.uuapi.apkuikit.motion` 包，参考 React Bits / Aceternity UI / Motion Primitives / Cult UI / Animate UI 的交互模式，原创实现 12 个组件：`AuroraBackground`、`MeteorShower`、`DotGridBackground`、`SpotlightCard`、`MovingBorderBox`、`MagneticBox`、`TiltCard3D`、`ClickSparkBox`、`ShimmerText`、`GradientText`、`AnimatedNumber`、`MarqueeText`；不引入 WebView/JS 或新增第三方依赖，默认跟随主题与四套皮肤。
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

- **破坏性变更**：移除 Nothing 皮肤，`ApkUiStyle` 从五项收敛为 `COUI / MIUIX / MOCHI / MATERIAL` 四项；删除 `MochiNothingTheme` 分支、`mochi-nothing` 依赖、Nothing 色板测试、示例入口、截图与文档。
- **迁移兼容**：旧持久化 key `"nothing"` 由 `ApkUiStyle.from()` 自动回退到 `MOCHI`，避免升级后回落到默认 COUI。
- **依赖收敛**：`mochi-nothing` 不再出现在 `api` 依赖和 NOTICE 中，宿主传递依赖随之减少。
- **MIUIX 下拉**：`FolkDropdownRow` 改用原生 `BasicComponent` + `WindowDropdownPopup`，右侧明确显示调用方传入的 `value`，不再被 `options[selectedIndex]` 覆盖。
- **测试**：删除 2 项 Nothing 色板测试，剩余 35 项单元测试；Compose UI 测试增至 4 项，补充 MIUIX 自定义 `value` 回归。

### 0.3.9

- **资源化文案**：为配色模式、调色板说明、颜色规格、对比度、四套皮肤说明、状态等级与 15 个主色新增中英文 Android 字符串资源，并提供稳定资源 ID；旧 `label` / `description` 属性保留兼容。
- **读屏标签**：`KeyColorSwatch` 默认读取本地化主色名称；示例状态标签与外观选项改用资源文案。
- **Compose UI 测试**：新增仪器化语义测试，覆盖底栏页签、主色色板与图表读屏；已在 OPD2415（API 36）通过 `am instrument` 实际执行，3 项全部通过。
- **CI**：CI 构建并校验 Compose UI 测试 APK；连接设备后可运行 `ANDROID_SERIAL=<serial> ./gradlew :apkuikit:connectedDebugAndroidTest`。云 Runner 无硬件虚拟化，不再强行启动模拟器。
- **原生导航评估**：COUI / MIUIX / Mochi / Material 均有原生导航组件，但依赖宿主 Scaffold/Backdrop 或固定 ImageVector 图标，无法在当前公开 API 下无破坏替换，继续保留统一自定义胶囊栏。

### 0.3.8

- **COUI 文本**：`ApkUiKitText` 在不需要自定义字重时直接调用真实 `CouiText(Text)`；仅调用方传入字重时，才用 COUI 度量后的样式交给 `BasicText`，以保留 API 参数。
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
- **仓库工程化**：新增 GitHub Actions，自动运行单测、Lint、ApkUiKit Release 与示例 R8 构建；第三方镜像仅解析 `io.github.feice11`，其余依赖继续走 Maven Central。
- **验证**：单元测试增至 32 项，全部通过；Lint、AAR、示例 Debug/Release 与 R8 构建通过。

### 0.3.5

- **Mochi 原生整合**：`StyleIcon` 接入 `mochi-icons` / Lucide 符号渲染；`ActionBottomSheet` 使用 `MochiSheet` / `MochiSheetScaffold`；`FirstRunGuide` 使用 `MochiDialog`；`FolkDropdownRow` 使用可控制展开状态的 `MochiDropdown`，不再回退 Material 容器、菜单或图标。
- **COUI 排版**：`ApkUiKitText` 与 `ApkUiKitStyledText` 基于 COUI 字体度量生成样式，保留调用方传入的字重、对齐和自定义文本样式。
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
- **排版桥接**：新增 `ApkUiKitText` / `ApkUiTextRole`，标题、分组标题、说明、标签、空状态、弹层、引导、分类网格、波线图与底栏标签分别落到 COUI / Miuix / Mochi / Material 的真实文字样式；`MochiStyleRadioButton` 补上 Mochi 的单选指示器；弹层与引导容器形状按皮肤适配。
- **质量**：修复全部 3 个 Lint 警告（`@ChecksSdkIntAtLeast`、`Modifier` 参数顺序、冗余 SDK 判断）；新增外观、图表单测；示例 release 开启 R8 并构建通过。

### 0.3.1

- **完全移除 Material 3 Adaptive**：删除 `androidx.compose.material3.adaptive:*` 依赖及其布局代码与示例分支，设置页统一为单栏「分类网格 + 分组列表」。
- **修复 Mochi 分组卡片整合**：`GroupCard` 将子项直接交给 `MochiListCard`（原实现用 `Column` 包裹导致行几何信息丢失、圆角与按压联动分隔线失效）；`FolkDropdownRow` 在 Mochi 皮肤下改用真实 `MochiListRow`；`RowDivider` 在 Mochi 卡片内不再重复绘制。
- **统一图标桥接**：新增 `StyleIcon`，`EmptyState`、`ActionBottomSheet`、`FirstRunGuide`、`FloatingCapsuleBar`、`SettingsCategoryGrid` 均改用皮肤真实图标组件；`StyleRowIcon` 改用 `Color.Unspecified` 作为默认值，避免用颜色比较判断调用方意图。
- **深色模式内容色**：`ApkUiKitTheme` 显式提供 `LocalContentColor = colorScheme.onBackground`，修复未显式指定颜色的文本（页面标题、弹层标题、空状态标题、引导标题等）在深色主题下变黑不可读的问题。
- **初始化失败不再静默**：`ApkUiKit.initialize()` 不再用 `runCatching` 吞掉 COUI 初始化异常，首次失败会抛出并保持可重试。
- **组件细节**：`MorphDigits` 使用 `clearAndSetSemantics` 提供给读屏并稳定滚动方向；`WaveChart` 首帧直接使用初始数据避免闪一条直线；`FloatingCapsuleBar` 修复 RTL 指示器方向并补充 `Role.Tab` / `selected` 语义；Material `ListItem` 迁移到非弃用重载；示例接入 `enableEdgeToEdge()` 并按 `LocalAppDark` 同步系统栏图标明暗。
- **构建**：Compose 依赖版本统一交给 BOM 管理。

---

## 九、设计资源库（Design Resource Library）

> 整理日期：**2026-12-19**（最近扩充 2026-12-21）。用于后续 UI 设计、组件选型、规范评审时直接抽取。
> 来源：① 用户提供的两张截图（Web 动效/UI 库清单、设计 Skills/工具清单、UI/UX Studio 36 微交互）；② 补充的开源 Android / Compose 布局、动效、测试、设计规范与参考工程。
>
> 状态图例：
> **[已落地]** 已在 ApkUiKit 中实现（0.7.0 起）　**[待做]** 已列入后续计划，尚未写代码　**[参考]** 只借规范/模式/思路，不引入代码　**[可引入]** Android/Compose 可直接评估的依赖或工具　**[慎用]** 有功能重叠、成本高或仅特定场景需要
>
> 选型原则：**Compose 原生/AndroidX 优先 → 一个能力一个依赖 → Web 库只借模式不搬代码 → 引入前核对许可证与维护状态**。

### 9.1 按设计任务快速抽取

| 要做的事 | 先看 | 再参考 |
|---|---|---|
| 设计评审 / 视觉规范 | Impeccable、UI UX Pro Max、Taste Skill | Material 3、Carbon、Primer、Apple HIG |
| 动效 / 微交互 | 本仓库 `com.uuapi.apkuikit.motion`、Emil Kowalski Skills、Motion Primitives、React Bits | Aceternity UI、Magic UI、Cult UI、Animate UI、Motion |
| 控件 / 弹层 / 表单 | COUI、MIUIX、Mochi、Material 原生组件、FlexibleBottomSheet | Radix UI、Floating UI、Sonner、shadcn/ui、compose-sonner（低星） |
| 布局 / 响应式 | `material3-adaptive`、WindowSizeClass、`FlowRow`、Lazy 网格、`graphics-shapes` | Carbon 2x Grid、Now in Android、Compose Samples |
| 图标 | Lucide（Mochi 内置）、Phosphor、Tabler、Fluent System Icons、Material Icons | Simple Icons（品牌图标）、Icon Monks（小众 Compose 图标） |
| 插画 / 空状态 | Open Doodles、unDraw、Storyset | — |
| 拖拽 / 滑动 | `saket/swipe`、`Calvin-LL/Reorderable`、compose-dnd（低星） | dnd-kit |
| 图表 | 现有 `WaveChart`、Vico | Recharts（思路）、KoalaPlot、tehras/charts |
| 验收 / 回归 | Compose Preview Screenshot Testing、Roborazzi、Paparazzi、Showkase、Kover（覆盖率） | Storybook、Playwright、Konsist、Compose Stability Analyzer、ComposablePreviewScanner |
| 线框 / 原型 | Penpot、Excalidraw、diagrams.net | — |
| 快速产出 APK（一条龙） | 见 9.10：ApkUiKit + 官方架构模板 + Hilt/Retrofit/Coil/AboutLibraries | 9.10 的补强清单与红线 |
| 配色 / 设计 Token | Open Props、Radix Colors、Adobe Leonardo、Realtime Colors | Catppuccin、Happy Hues、Poline、Color Names、DTCG 规范 |
| 字体 / 中文排版 | 四皮肤原生字体、LXGW WenKai、Noto CJK、Inter | google/fonts、Fontsource、Modern Font Stacks、Fontshare、fonttools |
| 头像 / 插画素材 | DiceBear（头像）、Open Peeps、unDraw、Open Doodles | Boring Avatars、DrawKit、Blush、ManyPixels（注意各自授权） |
| 架构 / 状态管理 | Slack Circuit、CashApp Molecule、官方 ViewModel + ApkUiState | Orbit MVI、MVIKotlin、Metro、kotlin-inject、Decompose、Voyager、FlowMVI |
| 工程规范 / 单测工具 | Detekt、ktlint、Spotless、Turbine、MockK、Robolectric | Kotest、Gradle Versions Plugin、Dependency Analysis、Renovate |
| 设计灵感 / 流程参考 | Mobbin、Refero、Page Flows（非开源） | Godly、Land-book、Dribbble、Figma Community、Pttrns、ScreensDesign、Collect UI、UI Goodies（X）；apkui.com 待复核 |

### 9.2 设计 / 评审 Skills（截图 2 清单）

| 名称 | 链接 | 能力要点 | ApkUiKit 用法 |
|---|---|---|---|
| **UI UX Pro Max** | <https://github.com/nextlevelbuilder/ui-ux-pro-max-skill> | MIT；自动生成设计系统：80 风格、194 产品类型、194 配色、74 字体搭配、141 条 UX 准则，覆盖 Jetpack Compose；CLI `ui-ux-pro-max-cli` 可导出 design tokens / 检查清单 | [参考] 新页面或新皮肤前先产出一份 token / checklist；框架数据可借，不直接绑进库 |
| **Taste Skill** | <https://github.com/Leonxlnx/taste-skill> | MIT；反模板化：从真实素材 Oklab 取色、字体/版式量化检查、多宽度真实浏览器核验 | [参考] 做视觉方案评审；其 Web 脚本不能直接跑 Compose，取其约束清单 |
| **Impeccable** | <https://github.com/pbakaus/impeccable> | Apache-2.0；界面质量检测：对比度、设计系统漂移、嵌套卡片、重复元素、AI slop、视觉权重热图；含 `/review` `/audit` 命令 | [参考] 每个页面的验收清单：层级、唯一主行动、对比度、无死路、少嵌套 |
| **Emil Kowalski Skills** | <https://github.com/emilkowalski/skills> | MIT；面向设计/工程的动效与交互规则：ease-out 进入、时长、可打断、transform/alpha 优先、手势、reduced-motion、移动原生 | [参考] `motion` 与新交互的动效验收基准；评审时逐条对照 |

### 9.3 Web 组件 / 动效灵感库（只借交互模式，不引入代码）

| 库 | 链接 | 代表能力 | 在 ApkUiKit 的位置 |
|---|---|---|---|
| **React Bits** | <https://reactbits.dev> | Split Text、Blur Text、Gradient/Shimmer Text、Aurora、Magnet、Click Spark、Tilted Card、Count Up | [已落地] `AuroraBackground`、`GradientText`、`ShimmerText`、`AnimatedNumber`、`MagneticBox`、`ClickSparkBox`、`TiltCard3D`；Split/Blur 待做 |
| **Aceternity UI** | <https://ui.aceternity.com> | Card Spotlight、Moving Border、Meteors、Dot/Grid Background、Background Beams、Text Generate、3D Card | [已落地] `SpotlightCard`、`MovingBorderBox`、`MeteorShower`、`DotGridBackground`、`TiltCard3D`；Background Beams / Text Generate 待做 |
| **Motion Primitives** | <https://motion-primitives.com> | Animated Tabs、Text Shimmer、Animated Number、Animated List、Marquee | [已落地] `ShimmerText`、`AnimatedNumber`、`MarqueeText`；`AnimatedTabs`、列表错峰入场 待做 |
| **Cult UI** | <https://cult-ui.com> | 发光、聚光、容器动效组件 | [参考] 用于新卡片/弹层效果参考 |
| **Animate UI** | <https://animate-ui.com> | shadcn 风格的动画组件 | [参考] 状态与手势衔接参考 |
| **Libraries.dev** | <https://libraries.dev> | UI 组件/库导航目录 | [参考] 找新库的入口，不直接使用 |
| **Magic UI** | <https://github.com/magicuidesign/magicui> | 光效与动效展示组件（Magic Card、Shimmer Button、Border Beam 等） | [参考] 光效/描边展示思路；Android 侧用自研 Compose 重做 |
| **Motion** | <https://github.com/motiondivision/motion> | Web 动效引擎：弹簧物理、布局过渡、手势、滚动动画 | [参考] 概念映射到 Compose `spring` / `AnimatedContent` / `LookaheadScope` |
| **Floating UI** | <https://github.com/floating-ui/floating-ui> | 弹层/提示/下拉定位与防溢出 | [参考] Compose `Popup` / `DropdownMenu` 锚点与碰撞策略 |
| **Sonner** | <https://github.com/emilkowalski/sonner> | Toast 堆叠、滑走、可打断 | [待做] `ToastHost`：复制/导出/切换后的短反馈 |
| **dnd-kit** | <https://github.com/clauderic/dnd-kit> | 看板/列表拖拽排序 | [参考] Android 侧对应 `Reorderable` |
| **Recharts** | <https://github.com/recharts/recharts> | React 图表库 | [参考] 仅借图表类型与交互，不搬代码 |
| **shadcn/ui** | <https://github.com/shadcn-ui/ui> | 源码拷贝式组件库 | [参考] 组件 API、状态与可组合结构参考 |
| **Radix UI** | <https://github.com/radix-ui/primitives> | 无样式底层交互组件（弹窗/菜单/键盘） | [参考] 弹层焦点、键盘与 ARIA 语义 |
| **Tailwind CSS** | <https://github.com/tailwindlabs/tailwindcss> | 原子化 CSS 与间距/断点体系 | [参考] 间距 token 与响应式命名参考 |
| **Lucide** | <https://github.com/lucide-icons/lucide> | 统一线条图标库 | [已用] Mochi 皮肤通过 `mochi-icons` 使用 Lucide |
| **Penpot** | <https://github.com/penpot/penpot> | 开源原型/设计工具，可导出设计规范 | [参考] 线框图与视觉稿 |
| **Storybook** | <https://github.com/storybookjs/storybook> | 组件独立预览各种状态 | [参考] Android 对应 sample、Showkase、截图测试 |
| **Playwright** | <https://github.com/microsoft/playwright> | 真实浏览器截图与交互验收 | [参考] Android 对应 Compose UI 测试 + 截图回归 |

> 这一组全部是 Web/React 生态，**不能直接装进 Android**；能迁移的是交互语义、节奏、层级与状态，不是 CSS/JS 代码。

### 9.4 UI/UX Studio · 36 个微交互（视频封面参考清单）

> 来源：用户截图 2 中视频封面 "UI/UX Studio · 36 interactions · 6×6"（无公开源码，仅作交互清单；不要照搬视觉）。

| 行 | 交互名称（从左到右） | ApkUiKit 对应 / 建议 |
|---|---|---|
| 1 | Breath Rings / Like / Segmented / Theme Switch / Tab Bar / Arc Breath | `SegmentedTabs`、`BreathStatusOrb` [待做]；`Tab Bar` 已有 `FloatingCapsuleBar`；`Theme Switch` 对应外观页皮肤切换；Like 通用待定 |
| 2 | Upload / Star Rating / Radar / Mini Player / Cover Flow / Tilt Card | `Tilt Card` = `TiltCard3D` [已落地]；其余通用组件库 backlog，暂缓 |
| 3 | Face ID / Stories / Toast / Wave Bars / Message / Magnetic | `Toast` → `ToastHost` [待做]；`Magnetic` = `MagneticBox` [已落地]；`Wave Bars` 可并入 `BreathStatusOrb` 音波形态；其余暂缓 |
| 4 | Skeleton / Text Reveal / Orbit / Cart Badge / Heartbeat / Swipe Actions | Skeleton、Text Reveal、Heartbeat、Swipe Actions [待做]；Cart Badge → 底栏 badge 弹跳增强；Orbit [参考] |
| 5 | Bulge Volume / Ring Dots / Step Track / Breath Orb / Notch Slider / Quantity | Breath Orb / Ring Dots / Step Track 归入状态与加载组件 [待做]；滑杆类作为 ApkUiKit 通用控件 backlog |
| 6 | Pulse Dots / Plan Picker / Pull Cord / Elastic Slider / Alignment / Morph | Pulse Dots、Elastic Slider、Morph（`graphics-shapes`）[待评估]；其余暂缓 |

### 9.5 Android / Compose 可直接评估的开源资源（补充）

#### A. 皮肤 / 设计系统

| 项目 | 链接 | 许可证 / 热度 | ApkUiKit 判断 |
|---|---|---|---|
| COUI-Kit | 当前依赖 `io.github.itoseo:coui-material3` / `coui-icons` | MPL-2.0 | [已用] ColorOS 真实组件皮肤 |
| Miuix | 当前依赖 `top.yukonga.miuix.kmp:*` | Apache-2.0 | [已用] HyperOS 真实组件皮肤 |
| Mochi Compose | <https://github.com/Feice11/mochi-compose> | Apache-2.0 · ~205★ | [已用] iOS 液态玻璃 + 动效皮肤 |
| **Fluent UI Android Compose** | <https://github.com/microsoft/fluentui-android> | MIT · ~690★ · `com.microsoft.fluentui3:fluentui3-compose` | [可引入/慎用] 第五皮肤候选；会成为新的 provider 与测试矩阵，先作参考 |
| Trendyol Komposto | <https://github.com/Trendyol/komposto> | Apache-2.0 | [参考] 设计系统分层、Showkase、截图测试结构 |
| Andromeda | <https://github.com/aldefy/Andromeda> | MIT · ~169★ | [参考] 早期 Compose 设计系统，仅看 token/主题结构 |

#### B. 布局 / 响应式

| 项目 | 链接 | 许可证 / 状态 | 用途与注意事项 |
|---|---|---|---|
| Compose 内置布局 | `androidx.compose.foundation` | AndroidX | [可用] `FlowRow` / `FlowColumn`（标签、筛选 chips 换行）、`LazyVerticalGrid(GridCells.Adaptive())`、`LazyVerticalStaggeredGrid`、`HorizontalPager`、`WindowInsets` |
| **Material 3 Adaptive** | <https://developer.android.com/jetpack/androidx/releases/compose-material3-adaptive> | 1.3.0 稳定（2026-08），1.4.0 alpha（2026-10） | [可引入] `currentWindowAdaptiveInfo()` / `WindowSizeClass`；`ListDetailPaneScaffold`、`SupportingPaneScaffold`、Navigation 3 场景策略。**注意：ApkUiKit 0.3.1 曾主动移除它**；先只评估核心 `adaptive`，不要直接上 `NavigationSuiteScaffold`（与 `FloatingCapsuleBar` 冲突） |
| `androidx.window:window` | <https://developer.android.com/develop/ui/compose/layouts/adaptive/get-started-with-adaptive-apps> | AndroidX | [可引入按需] 折叠屏姿态/铰链 `WindowInfoTracker`；与 adaptive 的窗口大小类互补 |
| ConstraintLayout Compose | <https://developer.android.com/develop/ui/compose/layouts/basics>（官方 Compose 布局总览） | AndroidX | [慎用] 只做个别复杂平铺/重叠表单；不作为 ApkUiKit 主布局范式 |
| **graphics-shapes** | <https://developer.android.com/develop/ui/compose/graphics/draw/shapes> | `androidx.graphics:graphics-shapes:1.0.1`，Apache-2.0 | [可引入] `RoundedPolygon` / `Morph` / 形状变形；可做 Morph 按钮、状态环、加载与头像裁切 |
| `saket/swipe` | <https://github.com/saket/swipe> | Apache-2.0 · ~855★ | [可引入] Compose 滑动操作行；只在实现 Swipe Actions 时加，注意边缘返回/横向滚动冲突 |
| `Calvin-LL/Reorderable` | <https://github.com/Calvin-LL/Reorderable> | Apache-2.0 · ~1.4k★ | [可引入] LazyList / Grid 拖拽排序；做排序功能时再加 |

**布局断点与规范参考**：宽度 `compact <600dp`、`medium 600–839dp`、`expanded 840–1199dp`、`large 1200–1599dp`、`xlarge ≥1600dp`；Material 3 使用 8dp 间距尺度与 4 / 8 / 12 列响应式网格；实践上给内容加最大宽度（如 840dp 居中）并覆盖 `fontScale`、RTL、深浅色。文档入口：<https://m3.material.io/foundations/layout/grids-spacing> · <https://developer.android.com/develop/ui/compose/layouts/flow> · <https://developer.android.com/develop/ui/compose/layouts/adaptive/get-started-with-adaptive-apps>

#### C. 动效 / 媒体 / 图表 / 组件目录

| 项目 | 链接 | 许可证 / 热度 | ApkUiKit 判断 |
|---|---|---|---|
| Vico | <https://github.com/patrykandpatrick/vico> | Apache-2.0 · ~3.2k★ | [可引入按需] 多序列/柱状/折线图表；现有 `WaveChart` 够用时不加 |
| Lottie Compose | <https://github.com/airbnb/lottie-android> | Apache-2.0 · ~35.8k★ | [慎用] 仅复杂 AE 插画/引导动画；不要把原生 `motion` 组件都换成 Lottie |
| Haze | <https://github.com/chrisbanes/haze> | Apache-2.0 · ~2.8k★ | [慎用] 跨平台模糊/玻璃；与现有 Liquid + Mochi 玻璃重叠，**不叠加** |
| Cloudy | <https://github.com/skydoves/Cloudy> | Apache-2.0 · ~1.3k★ | [慎用] 同上，避免两套模糊引擎 |
| Showkase | <https://github.com/airbnb/Showkase> | Apache-2.0 · ~2.3k★ | [参考/待评估] 组件目录注解；sample 已是展示 App，优先级低 |
| Why-Not-Compose | <https://github.com/ImaginativeShohag/Why-Not-Compose> | Apache-2.0 · ~737★ | [参考] Compose 动效/UI 实验集 |

#### D. 测试 / 验收（不增加运行时体积）

| 项目 | 链接 | 许可证 / 状态 | 用途 |
|---|---|---|---|
| **Compose Preview Screenshot Testing** | <https://developer.android.com/studio/preview/compose-screenshot-testing> | Android 官方；AGP 9.0+ / Kotlin 2.2+ / JDK 17+（ApkUiKit 满足） | [优先可引入测试源集] `@PreviewTest` + `@Preview` 覆盖四皮肤 × 深浅色 × RTL × 宽度/`fontScale`，CI 直接跑 |
| Roborazzi | <https://github.com/takahirom/roborazzi> | Apache-2.0 · ~1.1k★ | [备选] Robolectric 下截图 + 交互；与官方插件二选一 |
| Paparazzi | <https://github.com/cashapp/paparazzi> | Apache-2.0 · ~2.65k★ | [备选] 纯 LayoutLib 渲染截图；与官方插件二选一 |
| Showkase | 见上 | Apache-2.0 | [参考] 组件目录与聚合入口 |

> 截图测试三选一即可；不要同时维护官方插件 + Roborazzi + Paparazzi 三套 golden。

### 9.6 设计规范与设计体系（只取规则，不引代码）

| 规范 / 体系 | 链接 | 对 ApkUiKit 的抽取点 |
|---|---|---|
| **Material 3 / M3 Expressive** | <https://m3.material.io/foundations/layout/grids-spacing> · <https://m3.material.io/styles/spacing> | 8dp 间距尺度、4/8/12 列响应式网格、经典布局（列表-详情、支持窗格、Feed）、形状变形、motion scheme |
| **Material 3 Adaptive** | <https://developer.android.com/develop/ui/compose/layouts/adaptive> | WindowSizeClass 断点、panes、自适应导航与 edge-to-edge |
| **Apple HIG** | <https://developer.apple.com/design/human-interface-guidelines/layout> | 安全区、可读宽度、留白与触控尺寸；可直接校准 Mochi 皮肤 |
| **Fluent 2** | <https://fluent2.microsoft.design/> | 间距阶梯、设置页分组、控件状态；Windows 风格参考 |
| **IBM Carbon** | <https://carbondesignsystem.com/> | 2x Grid（16 列 / 8px mini-unit）、数据密集页面密度与 token |
| **GitHub Primer** | <https://primer.style/> | 4px 基础间距、清晰的列表/设置层级与可读性 |
| **Adobe Spectrum** | <https://spectrum.adobe.com/> | 桌面级控件密集布局、无障碍与状态规范 |
| **Shopify Polaris** | <https://polaris.shopify.com/> | 管理/设置页信息架构与空状态模式 |
| **TDesign** | <https://tdesign.tencent.com/> | 中文企业级列表/设置/表单布局与密度 |
| **Semi Design** | <https://semi.design/> | 字节跳动设计体系；中文排版与组件状态 |
| **Ant Design Mobile** | <https://mobile.ant.design/> | 移动端列表/筛选/表单模式参考 |
| **Arco Design** | <https://arco.design/> | 企业中后台栅格与信息密度 |

#### 9.6.1 设计流程抽取（来自 Skills）
1. **先写信息与文案**：首屏标题、价值说明、主操作、下一步放在一起；避免只有装饰没有任务。
2. **先定 token**：间距阶（4/8/12/16/24/32/48dp）、字体 role、圆角、语义色；不从每个页面临时选值。
3. **一个局部表面只留一个主行动**；检查层级、对比度（元素 vs 所在表面）、嵌套卡片、重复块与死路。
4. **动效规则**：进入 ease-out，退出更短；优先 transform/alpha，避免每帧改布局；所有交互可打断；提供 reduced-motion（`animate = false` 或全局 `LocalMotionEnabled`）。
5. **真实验收**：窄/宽/横屏、200% 字体缩放、RTL、深浅色、四皮肤截图回归，而不是只看设计稿或单张截图。

### 9.7 图标 / 插画 / 字体 / 线框工具

| 类型 | 资源 | 链接 / 说明 |
|---|---|---|
| 图标（已用） | Lucide | <https://github.com/lucide-icons/lucide>，Mochi 通过 `mochi-icons` 内置 |
| 图标（备选，选一套） | Phosphor | <https://github.com/phosphor-icons/core>，MIT；线性/填充成对 |
| 图标（备选） | Tabler Icons | <https://github.com/tabler/tabler-icons>，MIT，7000+ |
| 图标（备选） | Fluent System Icons | <https://github.com/microsoft/fluentui-system-icons>，MIT |
| 图标（备选） | Remix Icon | <https://github.com/Remix-Design/RemixIcon>，Apache-2.0；注意与 Lucide 线宽混用会不一致 |
| 图标（Android 官方） | Material Icons / Material Symbols | <https://fonts.google.com/icons>；和 Material 皮肤最一致 |
| 插画 | Open Doodles | <https://opendoodles.com/>，CC0 风格手绘涂鸦；空状态可着色矢量 |
| 插画 | unDraw | <https://undraw.co/>；可换主色，注意其授权说明 |
| 插画 | Storyset | <https://storyset.com/>；部分需署名，商用前核对 |
| 字体 | 原生皮肤字体 | ApkUiKit 四套皮肤已各带真实字体体系；**不建议**再绑 Inter/Geist 等覆盖 |
| 字体（中文补充） | Noto Sans SC / 系统字体回退 | 仅在需要统一中文兜底时评估，注意体积与 OFL |
| 线框工具 | Excalidraw | <https://github.com/excalidraw/excalidraw>，MIT；低保证手绘线框 |
| 线框工具 | diagrams.net | <https://github.com/jgraph/drawio>，Apache-2.0；流程/结构图 |
| 原型工具 | Penpot | 见 9.3；MPL-2.0 |

> 图标混用规则：同一页面只保留一种线宽/风格；Mochi 用 Lucide，Material 用 Material Icons/Symbols，COUI/MIUIX 用各自原生图标；缺图标时优先用皮肤原生渲染，再考虑单套补充库。

### 9.8 参考工程 / 学习样例

| 项目 | 链接 | 许可证 | 可看什么 |
|---|---|---|---|
| Now in Android | <https://github.com/android/nowinandroid> | Apache-2.0 · ~22k★ | design system 模块、WindowSizeClass/自适应导航、edge-to-edge、测试组织 |
| Compose Samples | <https://github.com/android/compose-samples> | Apache-2.0 · ~23.6k★ | JetNews/Reply 等真实页面布局与主题拆分 |
| Why-Not-Compose | <https://github.com/ImaginativeShohag/Why-Not-Compose> | Apache-2.0 | Compose 动效/布局实验 |
| Trendyol Komposto | <https://github.com/Trendyol/komposto> | Apache-2.0 | 设计系统分层、token、Showkase、截图测试 |
| Andromeda | <https://github.com/aldefy/Andromeda> | MIT | 早期 Compose 主题/形状/图标组织方式 |
| UI/UX Studio（视频封面） | 用户截图 2 内嵌视频封面（无公开源码） | 非开源代码 | 36 个微交互清单与节奏参考（见 9.4） |

### 9.9 后续抽取与准入记录

- **当前已落地（0.7.0）**：四套真实皮肤 + `motion` 12 个动效组件 + P0 输入/反馈/异步状态/页面壳（`StyleTextField`/`Search`/`Checkbox`/`Chip`/`SegmentedTabs`/`Slider`、`ToastHost`/`ConfirmDialog`/`Skeleton`/`AsyncContent`、`ApkUiScaffold`/`ApkUiPullRefresh`/`WindowWidthClass`）+ `WaveChart`、`MorphDigits`、`FloatingCapsuleBar`、`ActionBottomSheet`、`FirstRunGuide`、`SettingsCategoryGrid`。
- **下一批已选（待做）**：`BreathStatusOrb`、`TextReveal`、`BackgroundBeams`、列表错峰入场、底栏 badge 弹跳；`graphics-shapes` Morph、`saket/swipe`、`Reorderable` 与 Coil 图片封装按业务启动；截图测试基线（四皮肤 × 五档宽度 × 大字号 × RTL）待接入。
- **不叠加**：Haze/Cloudy 与 Liquid/Mochi 玻璃；多套图标库混用；多套截图 golden；给四个既有皮肤再加一层品牌字体。
- **引入前检查**：许可证（MIT/Apache-2.0 优先，MPL-2.0 需确认文件级义务）、最近 6 个月活跃度、与 Compose BOM/AGP 9.1 的兼容、APK 体积与 R8 影响、无障碍与 reduced-motion 支持。

### 9.10 APK 一条龙前端设计库（One-stop APK Front-end Stack）

> 目标：后端接口、业务逻辑和数据由业务层负责；UI 皮肤、组件、布局、页面壳、交互反馈、图片/图表、测试与联调样板直接从本仓库 + 下列高星库组合，减少从零搭前端。
> Star 数为 **2026-12** GitHub 查询近似值，会持续变化；许可证以各仓库为准。**标注 [Legacy] 的高星库不要进新 Compose 架构。**

#### A. 推荐默认组合（一条龙基线）

| 层 | 默认选择 | 理由 / 备注 |
|---|---|---|
| 设计系统 / UI | **ApkUiKit 0.7.0**：COUI / MIUIX / Mochi / Material 四皮肤 + `motion` 12 组件 + MaterialKolor + Liquid | 一套 `AppearanceSettings` 管主题；控件、列表、弹层、引导、图表、状态标签现成；新页面优先复用 |
| 页面结构 / 架构模板 | `android/nowinandroid`、`android/compose-samples`、`android/architecture-samples` | 抄模块划分、ApkUiState、自适应导航、edge-to-edge、测试组织；不要整包复制业务 |
| 导航 | AndroidX **Navigation Compose**（成熟）/ **Navigation 3**（新项目评估） | 官方单 Activity + 状态驱动；ApkUiKit 不绑定导航，宿主自行选 |
| DI | **Hilt**（`google/dagger`，17.7k★） | Android 官方推荐；轻量/KMP 可选 **Koin**（10k★） |
| 网络 / JSON | **Retrofit + OkHttp + kotlinx.serialization** | Android 默认组合；KMP/服务端共享可选 **Ktor Client**（14.6k★）；Moshi/Gson 仅兼容旧代码 |
| 本地数据 | **Room + DataStore + Paging 3 + WorkManager** | 官方，分别负责 DB / 偏好 / 分页 / 后台任务 |
| 图片 / 媒体 | **Coil 3**（`coil-kt/coil`，~12k★） | Compose 原生图片加载；替代 Glide/Picasso |
| 关于 / 开源许可 | **AboutLibraries**（`mikepenz/AboutLibraries`，~4.5k★） | 自动收集 Gradle 依赖并生成 Compose 许可页；一条龙必备 About 页 |
| 图表 | 现有 `WaveChart`；复杂图表再加 **Vico**（~3.2k★） | 不预装重库 |
| 滑动 / 排序 | `saket/swipe`（~855★）、`Calvin-LL/Reorderable`（~1.4k★） | 做 Swipe Actions / 拖拽排序时再接 |
| 调试 / 联调 | **Chucker**（~4.6k★，debug）、**LeakCanary**（~30k★，debug） | HTTP 抓包面板 + 内存泄漏检测；`debugImplementation`，release 不打包 |
| 质量验收 | **Compose Preview Screenshot Testing**（官方）+ Compose UI 测试；备选 Roborazzi（~1.1k★） | 四皮肤 × 深浅色 × 五档宽度 × 大字号 × RTL 截图回归 |

默认组合只保留 **ApkUiKit + AndroidX + Hilt + Retrofit/OkHttp + Coil + AboutLibraries** 这一条主链；其余按功能启用，不要一次性全塞进 `app/build.gradle`。

#### B. 高星 APK 前端/组件补强库

| 分类 | 库 | Star / 许可 / 活跃 | 用法与判断 |
|---|---|---|---|
| UI 真实皮肤 | COUI-Kit、Miuix、Mochi | 已接入；Apache-2.0 / MPL-2.0 | [已用] ApkUiKit 四皮肤基础 |
| UI 真实皮肤候选 | **Fluent UI Android** <https://github.com/microsoft/fluentui-android> | ~690★ · MIT · 2026-11 | [可引入/慎用] 第五皮肤候选；作为独立 provider 会增加测试矩阵 |
| 玻璃效果 | Kyant0/AndroidLiquidGlass <https://github.com/Kyant0/AndroidLiquidGlass> | ~5.2k★ · Apache-2.0 · 2026-12 | [慎用/不叠加] 与 Mochi/Liquid 重叠，只看视觉或用于非 Mochi 方案 |
| 工具提示 / 浮层 | skydoves/Balloon <https://github.com/skydoves/Balloon> | ~4.0k★ · Apache-2.0 · 2026-12 | [可选] 锚点 tooltip/popover；仅供 Material3 Tooltip 不满足的弹层，需核对皮肤一致性 |
| 关于 / 许可 | mikepenz/AboutLibraries | ~4.5k★ · Apache-2.0 · 2026-12 | [推荐] About/Licenses 页面，Compose 支持；几乎零业务成本 |
| 富文本编辑 | MohamedRejeb/compose-rich-editor | ~1.9k★ · Apache-2.0 · 2026-12 | [可选] 反馈/笔记/评论输入；不需要富文本不要加 |
| Headless 组件 | composablehorizons/compose-unstyled | ~1.3k★ · MIT · 2026-12 | [可选参考] 自带可访问性/状态逻辑的无样式组件；库较新，先评估 |
| 自适应/平台能力 | MohamedRejeb/Calf | ~1.8k★ · Apache-2.0 · 2026-12 | [参考] 与官方 Material3 Adaptive 功能重叠；默认用官方 |
| 成功反馈 | DanielMartinus/Konfetti | ~3.4k★ · ISC · 2026-11 | [可选] 一次性庆祝粒子；仅成功/里程碑，别常驻 |
| 动画插画 | airbnb/lottie-android | ~35.8k★ · Apache-2.0 | [可选] 仅复杂 AE 插画/引导；普通转场用 ApkUiKit motion |
| 图表 | patrykandpatrick/vico | ~3.2k★ · Apache-2.0 · 2026-11 | [按需] 多序列/柱状/折线；轻量需求保留 WaveChart |
| 拖拽排序 | Calvin-LL/Reorderable | ~1.4k★ · Apache-2.0 · 2026-04 | [按需] LazyList/Grid 拖拽排序 |
| 滑动操作 | saket/swipe | ~855★ · Apache-2.0 · 2026-03 | [按需] Swipe Actions，注意边缘返回与横向滚动 |
| 图片裁剪 | CanHub/Android-Image-Cropper | ~1.5k★ · Apache-2.0 · 2026-04 | [可选] 头像/图片上传前裁剪；Activity Result 接入，非 Compose 原生 |
| 许可/目录 | airbnb/Showkase | ~2.3k★ · Apache-2.0 · 2026-10 | [参考/待评估] 组件目录注解；sample 已是展示 App |

#### C. 高星但不要误加的库（Legacy / 重叠 / 过期）

| 库 | Star | 原因 | 新 Compose 项目替代 |
|---|---|---|---|
| MPAndroidChart | ~38k★ | Views 图表库，非 Compose 原生 | 现有 `WaveChart` / Vico |
| SmartRefreshLayout | ~25k★ | Views，最后活跃 2024-12 | Material3 `PullToRefresh` / 自研 |
| Material Components Android | ~17.5k★ | 官方标记 maintenance mode，Views 体系 | Compose Material3（ApkUiKit 已内含） |
| QMUI_Android | ~14.5k★ | 最后活跃 2024-11，Views | ApkUiKit 四皮肤 + 自研 Compose |
| MaterialDrawer | ~11.6k★ | Views 抽屉，虽仍更新但不适合 Compose | 官方 NavigationRail / ApkUiKit 底栏 |
| uCrop | ~12k★ | 许可证不明确、2025-08 后少维护 | CanHub/Android-Image-Cropper |
| Accompanist | ~7.9k★ | 多模块已弃用/2025-08 后少更新 | 官方 Compose/Material3 内置 API |
| PermissionX | ~3.6k★ | 2024-08 后少维护，权限流程可原生实现 | Activity Result API / `rememberLauncherForActivityResult` |
| Haze / Cloudy | ~2.8k / ~1.3k★ | 与现有 Liquid/Mochi 玻璃重叠 | Mochi `iosMaterials` / `glassEffect`（二者不要同用） |
| Glide / Picasso | 高星 Views 生态 | 非 Compose 优先 | Coil 3 |

#### D. 导航 / 架构 / 基础设施备选（后端接入胶水层）

| 能力 | 默认 | 备选（按条件） | 说明 |
|---|---|---|---|
| 导航 | AndroidX Navigation Compose / Navigation 3 | Voyager（~3.1k★，MIT，2026-06）、Decompose（~2.9k★，Apache-2.0，2026-12） | 只有 KMP/组件化状态管理才考虑备选；Compose Destinations（~3.4k★，2025-10 后少更新）谨慎 |
| DI | Hilt | Koin（~10k★，Apache-2.0） | Hilt 编译期校验更强；Koin 轻量/KMP 友好；**二选一** |
| 网络 | Retrofit + OkHttp + kotlinx.serialization | Ktor Client（~14.6k★，Apache-2.0） | 单 Android 项目默认 Retrofit；KMP/共享模块选 Ktor |
| JSON | kotlinx.serialization（~6.0k★） | Moshi（~10.2k★）/ Gson（~24.2k★） | 新项目默认 kotlinx.serialization；Gson 仅兼容旧接口 |
| 图片 | Coil 3 | — | 配合 Compose `AsyncImage`；无需 Glide |
| 调试 | Chucker + LeakCanary | — | debugImplementation；Chucker 可直接查看后端请求/响应 |
| 页面参考 App | Seal（~31.8k★，GPL-3.0）、Mihon（~26.3k★，Apache-2.0）、Read You（~7.8k★，GPL-3.0）、ImageToolbox（~16.1k★，Apache-2.0） | 只看交互与信息架构 | GPL/AGPL 项目不要复制代码；只看布局、配色、流程 |

#### E. ApkUiKit 还缺的「一条龙」UI 拼图（按优先级）

| 优先级 | 缺口 | 建议来源 / 实现 |
|---|---|---|
| P0 | 表单输入：`StyleTextField`（单行/密码/搜索/多行/错误态）、`StyleCheckbox`、`Chip/FilterChip`、`SegmentedTabs`、`StyleSlider` | 优先桥接四皮肤原生控件（COUI/Miuix/Mochi/Material）；Segmented 可参考 Motion Primitives / 36 交互里的 Segmented；不引第三方输入库 |
| P0 | 反馈：`ToastHost`、确认 `Dialog`、`SkeletonBlock`、错误/重试、下拉刷新 | Sonner 的堆叠/打断思路 + ApkUiKit 形状/颜色；原生 Material3 `PullToRefresh` 思路 |
| P0 | 页面壳：Scaffold/TopAppBar、宽屏导航（Rail/Drawer/最大宽度胶囊栏）、WindowSizeClass 适配 | 官方 `material3-adaptive` 核心 + ApkUiKit 自定义 `FloatingCapsuleBar`；暂不用 NavigationSuiteScaffold |
| P0 | 异步状态容器：`ApkUiState` Loading/Content/Empty/Error/Offline + `AsyncContent` 包装 | ApkUiKit `EmptyState` + `Shimmer` + 重试按钮；直接对接后端 `Result` |
| P0 | 图片：异步加载/头像/选择与裁剪 | Coil 3 + Android Photo Picker（Activity Result API）；需裁剪再评估 CanHub |
| P1 | About / Licenses / 版本信息页 | AboutLibraries + ApkUiKit `ListRow` / `SettingsActionRow` |
| P1 | 页面模板：启动引导、登录/验证码、首页仪表盘、列表/详情、搜索/筛选、个人资料、通知/时间线、空/错/离线 | 基于 ApkUiKit 现有组件 + 36 微交互中已选组件；先做成 sample 子页或独立 template 模块 |
| P1 | 图表扩展、Swipe Actions、拖拽排序、富文本编辑 | Vico / `saket/swipe` / `Reorderable` / compose-rich-editor，按业务出现再做 |
| P2 | Morph 形状、Lottie 插画、Konfetti 庆祝、AndroidLiquidGlass 变体 | `graphics-shapes` / Lottie / Konfetti / Liquid Glass；克制引入，别叠加玻璃 |

#### F. 「后端只写业务逻辑」的最小落地顺序

1. **壳**：用 `Now in Android` / `ApkUiKit sample` 的模块结构建 `app` + `core:designsystem` + `feature:*`；导航接官方 Navigation，DI 接 Hilt。
2. **UI 基座**：依赖 `com.github.uuapi:apkuikit:0.12.1` + Material3 + Coil + AboutLibraries；P0 输入/反馈/壳/AsyncContent 已内置，直接复用。
3. **状态模型**：每个 feature 只暴露 `ApkUiState`（Loading / Content / Empty / Error）与事件；UI 层用 ApkUiKit 组件渲染，不写主题颜色和间距魔法数。
4. **后端胶水**：Retrofit/OkHttp + kotlinx.serialization 定义 API、Room/DataStore 做缓存；Repository 返回 Flow/Result；页面只调 ViewModel。
5. **页面模板**：从「启动引导 / 登录 / 首页 / 列表详情 / 设置 / 关于」六套模板起；每套都能切四皮肤、深色、RTL、大字号。
6. **验收**：加官方 Compose 截图测试，锁定四皮肤 × 360/600/840/1200dp × fontScale=2 × RTL；debug 装 Chucker/LeakCanary。

#### G. 一条龙选型红线

- **一个能力只选一个主角**：DI（Hilt 或 Koin）、网络（Retrofit 或 Ktor）、JSON（kotlinx 或 Moshi/Gson）、图片（Coil）、截图测试（官方插件或 Roborazzi/Paparazzi）。
- **高星 ≠ 适合**：Views 时代高星库（MPAndroidChart、SmartRefreshLayout、QMUI、MaterialDrawer、Glide/Picasso）不进入 Compose 主链；GPL/AGPL 参考 App 只看设计不复制代码。
- **胶囊/弹层/下拉/底栏以 ApkUiKit 四皮肤原生实现为准**：不要用 Web/第三方库的外观覆盖皮肤；新增效果必须接受 `shape`/`colorScheme`/`LocalApkUiStyle` 或明确仅用于非皮肤背景。
- **动效预算**：一屏最多 1 个背景动效 + 1 个焦点微交互；支持 `animate=false` / 全局 reduced-motion；玻璃效果不再叠 Aurora/粒子。
- **体积与打包**：debug 工具只进 debug；可选库按 feature 判断，不把 Lottie/Vico/Reorderable/富文本编辑器/多图标库一次性打进默认模板。

### 9.11 高星活跃补缺库（2026-12 核验，补齐前端缺口）

> 筛选口径：**GitHub Star 较高 + 最近更新在 2026 年 9–12 月（或以官方稳定版为准）+ 许可证明确（MIT/Apache-2.0/ISC）+ 与 Compose / ApkUiKit 技术栈兼容**。`pushed_at` 是 GitHub 查询近似值，星数随时变化；接入前仍需核对最新 release、AGP 9.x / Kotlin 2.4 / Compose BOM 兼容与 API 稳定性。
> 原则：**能 ApkUiKit/官方自研或内置的缺口不硬加库**；下列「推荐」是可直接进入默认栈，「可选」按业务开启，「观望」是活跃度/规模还不够。

#### A. 输入、反馈、浮层、关于

| 缺口 | 项目 | Star / 许可 / 最近更新 | 结论 |
|---|---|---|---|
| 关于 / 开源许可页 | **mikepenz/AboutLibraries** · <https://github.com/mikepenz/AboutLibraries> | ~4.5k★ · Apache-2.0 · 2026-12-12 | **[推荐]** 自动生成依赖许可页，Compose 可用；一条龙默认 |
| 锚点 Tooltip / 浮层 | **skydoves/Balloon** · <https://github.com/skydoves/Balloon> | ~4.0k★ · Apache-2.0 · 2026-12-19 | **[可选]** Material3 Tooltip 不满足时的锚点浮层；注意四皮肤一致性 |
| 富文本编辑 | **MohamedRejeb/compose-rich-editor** · <https://github.com/MohamedRejeb/compose-rich-editor> | ~1.9k★ · Apache-2.0 · 2026-12-15 | **[可选]** 反馈/评论/笔记表单需要富文本时；普通输入用原生 |
| 无样式 headless 组件 | **composablehorizons/compose-unstyled** · <https://github.com/composablehorizons/compose-unstyled> | ~1.3k★ · MIT · 2026-12-12 | **[观望/可选]** Compose 版 Radix 思路；较新，先小范围验证无障碍/状态 |
| 自适应与平台 API | **MohamedRejeb/Calf** · <https://github.com/MohamedRejeb/Calf> | ~1.8k★ · Apache-2.0 · 2026-12-16 | **[观望]** 与官方 Material3 Adaptive 重叠；默认仍用官方核心 |
| Shimmer 骨架参考 | **valentinilk/compose-shimmer** · <https://github.com/valentinilk/compose-shimmer> | ~1.1k★ · Apache-2.0 · 2026-07-09 | **[参考]** 已有 `ShimmerText` 与计划中的 `SkeletonBlock`，优先自研统一 token，不新增依赖 |
| Toast / Skeleton / 分段 / 输入框 | 暂无同时满足「高星 + 近月活跃 + 四皮肤一致」的第三方库 | — | **[自研]** 走四皮肤原生控件桥接；`ToastHost`、`SkeletonBlock`、`SegmentedTabs`、`StyleTextField` 纳入 ApkUiKit |

#### B. 图片、媒体、文件与富内容

| 缺口 | 项目 | Star / 许可 / 最近更新 | 结论 |
|---|---|---|---|
| 图片加载 | **coil-kt/coil** · <https://github.com/coil-kt/coil> | ~12k★ · Apache-2.0 · 2026-12-19 | **[推荐]** Compose 原生 `AsyncImage`；一条龙默认 |
| 图片加载备选 | **skydoves/landscapist** · <https://github.com/skydoves/landscapist> | ~2.6k★ · Apache-2.0 · 2026-11-27 | **[备选]** 可插拔图片管线；Coil 已覆盖，不叠加 |
| 图片裁剪 | **CanHub/Android-Image-Cropper** · <https://github.com/CanHub/Android-Image-Cropper> | ~1.5k★ · Apache-2.0 · 2026-04-28 | **[可选]** 证件/头像裁剪；Activity Result 接入、非 Compose 原生，更新频率一般 |
| 相机 / 视频 / 音频 | **AndroidX CameraX / Media3**（官方） | 官方 · Apache-2.0 · 持续维护 | **[推荐]** 相机用 CameraX；播放/录制用 Media3 ExoPlayer；不引 Views 播放器 |
| 选图 / 文件 | **Android Photo Picker / SAF**（官方 Activity Result API） | 官方 · 系统 API | **[推荐]** 无需第三方权限/选图库；选图 + 裁剪按需组合 CanHub |
| Markdown 渲染 | **mikepenz/multiplatform-markdown-renderer** · <https://github.com/mikepenz/multiplatform-markdown-renderer> | ~1.2k★ · Apache-2.0 · 2026-12-12 | **[可选]** 帮助页/公告/文档展示；备选 `jeziellago/compose-markdown`（~880★ · MIT · 2026-10-08） |
| WebView | AndroidView + 系统 WebView；`KevinnZou/compose-webview-multiplatform`（~1.0k★ · Apache-2.0 · 2025-12） | 社区库近期更新不频繁 | **[优先官方封装]** 普通展示页用 `AndroidView(WebView)`；跨平台 WebView 需求再评估 |
| 扫码 / 条码 | 社区库：`journeyapps/zxing-android-embedded`（~5.9k★ · 2024-08）、`yuriy-budiyev/code-scanner`（~1.2k★ · 2025-02） | 更新偏旧 | **[慎用]** 新项目优先 CameraX + ML Kit 条码；若必须纯开源离线扫码，再评估 ZXing 封装并自测 |

> 注：CameraX、Media3、Photo Picker、SAF 是 AndroidX/平台官方能力，不是 GitHub 单仓库项目；它们比社区媒体库更稳。

#### C. 架构、网络、调试（后端接入胶水）

| 能力 | 项目 | Star / 许可 / 最近更新 | 结论 |
|---|---|---|---|
| DI | **Hilt / Dagger** · <https://github.com/google/dagger>；备选 **Koin** · <https://github.com/InsertKoinIO/koin> | Dagger ~17.7k★ · Apache-2.0 · 2026-12-19；Koin ~10k★ · Apache-2.0 · 2026-12-18 | **[推荐 Hilt]** 官方生态；Koin 作轻量/KMP 备选，二选一 |
| 网络 | **Retrofit + OkHttp** · <https://github.com/square/retrofit> · <https://github.com/square/okhttp>；备选 **Ktor** | Retrofit ~43.9k★ / OkHttp ~47.1k★ · Apache-2.0 · 2026-12-19；Ktor ~14.6k★ · 2026-12-18 | **[推荐 Retrofit+OkHttp]**；KMP/共享模块换 Ktor |
| JSON | **kotlinx.serialization** · <https://github.com/Kotlin/kotlinx.serialization> | ~6.0k★ · Apache-2.0 · 2026-12-18 | **[推荐默认]**；Moshi ~10.2k★（2026-12-14）备选；Gson 仅旧代码兼容 |
| 网络调试 | **Chucker** · <https://github.com/ChuckerTeam/chucker> | ~4.6k★ · Apache-2.0 · 2026-12-18 | **[推荐 debug]** 应用内查看后端请求/响应；`debugImplementation` |
| 内存/泄漏 | **LeakCanary** · <https://github.com/square/leakcanary> | ~30k★ · Apache-2.0 · 2026-12-18 | **[推荐 debug]** 开发期泄漏检测；release 不打包 |
| 日志 | **Timber** · <https://github.com/JakeWharton/timber> | ~10.9k★ · Apache-2.0 · 2026-12-19 | **[可选]** 统一日志门面；小项目可用 Android Log |
| MVI 架构 | **FlowMVI** · <https://github.com/respawn-llc/FlowMVI> | ~963★ · Apache-2.0 · 2026-12-03 | **[观望]** 小体量 MVI 框架；先用 ViewModel + ApkUiState，团队有需要再评估 |
| 参考 App / 架构 | **Now in Android** / **Compose Samples** / **Architecture Samples** | 22.2k★ / 23.6k★ / 45.9k★ · Apache-2.0 · 2026-12 | **[推荐参考]** 官方模块分层、ApkUiState、Navigation、测试与自适应最佳实践 |
| Compose 示例集 | **Gurupreet/ComposeCookBook** · <https://github.com/Gurupreet/ComposeCookBook> | ~6.9k★ · MIT · 2026-12-12 | **[参考]** 大量 Compose 控件/布局示例；注意不是生产依赖 |

#### D. 测试、E2E、设计工具与图标

| 类型 | 项目 | Star / 许可 / 最近更新 | 结论 |
|---|---|---|---|
| 截图回归 | **Compose Preview Screenshot Testing**（官方）· <https://developer.android.com/studio/preview/compose-screenshot-testing> | 官方 · 2026-12-15 文档更新 | **[推荐首选]** 四皮肤 × 宽度 × 大字号 × RTL 主机端截图，不需要模拟器 |
| 截图回归备选 | **Roborazzi** / **Paparazzi** | ~1.1k★ / ~2.65k★ · Apache-2.0 · 2026-12-19 | **[备选二选一]** 需要 Robolectric 交互或纯 LayoutLib 时用；不三套并存 |
| E2E 流程 | **Maestro** · <https://github.com/mobile-dev-inc/maestro> | ~16.8k★ · Apache-2.0 · 2026-12-18 | **[可选]** YAML 写登录/关键流程，真机/模拟器跑；UI 单测之外按需补 |
| Token 管线 | **Style Dictionary** · <https://github.com/style-dictionary/style-dictionary> | ~4.9k★ · Apache-2.0 · 2026-12-16 | **[可选]** DTCG/JSON token → Kotlin/资源；统一 spacing/radius/color |
| 字体来源 | **Fontsource** · <https://github.com/fontsource/fontsource> | ~6.3k★ · MIT · 2026-12-19 | **[参考]** 自托管 OFL 字体来源；ApkUiKit 仍优先原生皮肤字体 |
| 图标库 | **Lucide** / **Tabler** / **Fluent System Icons** / **Iconoir** | Lucide ~26.6k★；Tabler ~23k★ · MIT；Fluent ~11k★ · MIT；Iconoir ~4.8k★ · MIT · 2026-12 | **[按需单套]** Lucide 已用；补齐缺省语义图标时固定一套，不混用 |
| SVG → ImageVector | **ComposeGears/Valkyrie** · <https://github.com/ComposeGears/Valkyrie> | ~908★ · Apache-2.0 · 2026-12-19 | **[工具]** 把选定图标/插画 SVG 转 Compose ImageVector，避免手写路径 |
| 矢量/原型工具 | **Penpot**（~63.6k★ · MPL-2.0）、**Graphite**（~28.3k★ · Apache-2.0 · 2026-12-19）、**Excalidraw**（~137.7k★ · MIT）、**diagrams.net**（~10k★ · Apache-2.0） | 活跃 | **[参考]** 设计稿/线框/矢量图；不产生 Android 运行时依赖 |

#### E. 仍然缺少「高星 + 近月活跃 + 可直接用」的缺口（建议 ApkUiKit 自研）

- **四皮肤输入体系**：`StyleTextField`（单行/密码/搜索/多行/错误）、`StyleCheckbox`、`StyleChip/FilterChip`、`StyleSegmented`、`StyleSlider`、表单校验态。
- **反馈体系**：`ToastHost`、`ConfirmDialog`、`SkeletonBlock`、`PullToRefresh` 统一封装、`Empty/Error/Offline/Retry`。
- **页面壳与自适应**：`Scaffold/TopAppBar` 统一封装、`WindowSizeClass` 档位与最大内容宽度、宽屏导航/双栏。
- **异步状态容器**：`ApkUiState` + `AsyncContent`（直接接 `Flow<Result<T>>`）、分页加载/加载更多、离线提示。
- **模板与工程脚手架**：ApkUiKit 版 starter / 模板模块（启动、登录、首页、列表详情、设置、关于、图片选择/裁剪），官方参考工程不是可直接复制的业务模板。
- **媒体短板**：目前没有活跃高星的 Compose 扫码/裁剪替代，需 CameraX + ML Kit 或 CanHub 过渡；WebView 优先官方封装。
- **验收基线**：四皮肤 × 360/600/840/1200/1600dp × fontScale=2 × RTL × 深浅色的截图基准，以及真机 UI 测试执行；这些不是引入库能替代的。

#### F. 补充类别（日历 / 地图 / GraphQL / i18n / 性能）

| 类别 | 项目 | Star / 许可 / 最近更新 | 结论 |
|---|---|---|---|
| 日历 / 日程选择 | **kizitonwose/Calendar** · <https://github.com/kizitonwose/Calendar>；备选 **hi-manshu/Kalendar** · <https://github.com/hi-manshu/Kalendar> | ~5.6k★ · MIT · 2026-08-13；~934★ · Apache-2.0 · 2026-10-20 | **[可选]** 需要月历/区间选择时用；普通日期用 Material3 原生 DatePicker |
| 地图 | **googlemaps/android-maps-compose** · <https://github.com/googlemaps/android-maps-compose>；开源底图可看 MapLibre + 自定义 Compose 包装 | ~1.3k★ · Apache-2.0 · 2026-12-19（封装开源，底层 Maps SDK 闭源需 API Key） | **[可选]** Google 地图场景用官方 Compose 封装；纯开源底图目前没有成熟高星 Compose 方案（osmdroid/ramani 已归档） |
| GraphQL 后端 | **apollographql/apollo-kotlin** · <https://github.com/apollographql/apollo-kotlin> | ~4.0k★ · MIT · 2026-12-08 | **[可选]** 后端是 GraphQL 时替代 Retrofit；REST 仍用 Retrofit/OkHttp |
| 跨平台缓存 | **dropbox/Store** · <https://github.com/dropbox/Store>；**SQLDelight** · <https://github.com/sqldelight/sqldelight> | ~3.4k★ · Apache-2.0 · 2026-12-11；~6.9k★ · Apache-2.0 · 2026-12-18 | **[可选]** KMP/离线缓存架构；纯 Android 仍用 Room + DataStore |
| MVI 框架 | **airbnb/mavericks** · <https://github.com/airbnb/mavericks>；FlowMVI | ~5.9k★ · Apache-2.0 · 2026-09-25；~963★ · 2026-12 | **[观望]** 依赖 ViewModel 生态；先用 ApkUiKit + ViewModel + ApkUiState，大型项目再评估 |
| 国际化 / 字符串 | **adrielcafe/lyricist** · <https://github.com/adrielcafe/lyricist> + 官方 pseudo-locales | ~816★ · MIT · 2026-07-21 | **[可选]** 多语言/类型安全字符串；默认用 Android resources，测试加伪本地化 |
| 浏览器 / OAuth | **AndroidX Browser（Custom Tabs）**（官方） | 官方 · 持续维护 | **[推荐]** 第三方登录、外链、支付回跳用 Custom Tabs；不要直接裸 WebView |
| 性能基线 | **Baseline Profile / Macrobenchmark**（官方） | 官方 · 持续维护 | **[推荐]** 启动、列表滚动 Jank、APK 体积基线；配合截图测试形成验收闭环 |
| 交互动画替代 | **rive-app/rive-android** · <https://github.com/rive-app/rive-android> | ~555★ · MIT · 2026-12-19 | **[观望]** 交互式矢量动画；已用 Lottie 时不要同时上两套动画资产体系 |
| 配色 / 字体来源 | **material-foundation/material-color-utilities** · <https://github.com/material-foundation/material-color-utilities>；**google/fonts** · <https://github.com/google/fonts> | ~2.3k★ · Apache-2.0 · 2026-12-10；~20.9k★ · 2026-12-19 | **[参考]** ApkUiKit 已验证 MaterialKolor；需要外部字体源再参考 Fontsource/Google Fonts，不覆盖皮肤原生字体 |

> 地图、无障碍自动化（Accessibility Test Framework 2024 后少更新）、模板脚手架仍属于「没有活跃高星开源方案」的缺口：能官方 API / 自研就别强行找库。

### 9.12 P0 缺口推荐实现方案（四皮肤原生优先）

> 结论：输入/反馈/页面壳/异步状态这些 P0 缺口，**不需要再找第三方库**；四套皮肤依赖里已经有原生控件，缺的是 ApkUiKit 的统一桥接层。以下为 2026-12-19 在本地 Gradle 缓存中核对过的实际类位置。

| 缺口 | 推荐方案（首选） | 已存在的原生来源 | 说明 |
|---|---|---|---|
| `StyleTextField`（单行/密码/搜索/多行/错误） | **ApkUiKit 桥接四皮肤原生 + Material3 兜底** | COUI：`com.itos.coui.textfield`；Miuix：`top.yukonga.miuix.kmp.basic.TextFieldKt`；Mochi：`ui.feice.mochi.basic.MochiTextFieldKt`；Material：`OutlinedTextField` | 零新依赖；统一 `value/onValueChange/label/error/enabled/singleLine/keyboardOptions`，内部按 `LocalApkUiStyle` 分发 |
| Checkbox / Radio / Switch / Chip | 同上 | COUI：`checkbox/radiobutton/chip`；Miuix：`CheckboxKt/RadioButtonKt/SwitchKt`；Mochi：`MochiCheckboxKt/MochiChipKt`；Material3 原生 | `StyleCheckbox`、`StyleChip` 包 `StyleSwitch`/`StyleRadioButton` 已有模式 |
| Segmented / 筛选 Tab | 同上 | COUI：`com.itos.coui.segmentbutton.SegmentedControlKt`；Mochi：`MochiSegmentedControlKt`；Material3：`SingleChoiceSegmentedButtonRow`；Miuix：`TabRow`（无原生 Segmented 时用 TabRow 或 Material3 样式适配） | `SegmentedTabs` 优先四皮肤原生；`AnimatedTabs` 仅做指示器动效 |
| SearchBar | 同上 | COUI：`com.itos.coui.search.SearchBarKt`；Miuix：`SearchBarKt`；Mochi：`MochiSearchBarKt`；Material3：`SearchBar` | 封装 `StyleSearchBar`；键盘搜索 action / 清空按钮 / 语音等按需 |
| Slider | 同上 | COUI：`com.itos.coui.slider.SliderKt`；Miuix：`SliderKt`；Mochi：`MochiSliderKt`；Material3：`Slider` | 统一 `value/onValueChange/valueRange/steps/enabled`；保留皮肤原生手感 |
| Toast / 轻提示 | **ApkUiKit `ToastHost` 自研**（队列/滑走/可打断） | Material3 `Snackbar` 作兜底；Miuix `Snackbar`；COUI `CouiDialog`/`SingleChoiceDialog` 用于确认而非 Toast；Mochi `MochiProgressRing` 可做 loading toast | 不引第三方；把 `motion` 的弹簧/滑入复用在 ToastHost 上；同一操作不要同时弹系统 Toast + Snackbar |
| 确认对话框 | **ApkUiKit `ConfirmDialog` 桥接原生 Dialog** | COUI `Dialog/SingleChoiceDialog`；Miuix `WindowDialog`（已有 `FirstRunGuide` 用法）；Mochi `MochiDialog`；Material3 `AlertDialog` | 统一 `title/text/confirm/dismiss/destructive`；危险操作用错误色 |
| Skeleton 加载 | **ApkUiKit `SkeletonBlock` 自研**（复用 `ShimmerText` 渐变循环） | 无原生 skeleton；可参考 `valentinilk/compose-shimmer`（1.1k★ Apache-2.0）但不新增依赖 | 统一 skeleton 形状/动画 token，和骨架文本/卡片/头像尺寸对齐 |
| 下拉刷新 | **Material3 `PullToRefreshBox` + 皮肤适配** | Miuix：`PullToRefresh`；Mochi：`MochiPullRefreshKt`；COUI 无独立组件可用 Material3 外壳适配；Material3：`PullToRefreshBox` | 与 `PageColumn`/Lazy 列表统一封装；不要混用 SmartRefreshLayout（Views/旧） |
| 页面壳 / TopAppBar | **ApkUiKit `ApkUiScaffold` 薄封装** | COUI：`com.itos.coui.topappbar`；Miuix：`Scaffold/TopAppBar/NavigationBar/NavigationRail`；Material3：`Scaffold/TopAppBar`；Mochi：沿用 `TopBarTitle` + 内容布局 | 统一处理 insets、底部 `LocalBottomContentInset`、TopBarTitle；不要引 `NavigationSuiteScaffold` |
| 响应式/宽屏 | **官方 `androidx.compose.material3.adaptive:adaptive` 1.3.0 稳定版** | `currentWindowAdaptiveInfo()` / `WindowSizeClass`；`FlowRow`、Lazy Adaptive Grid | 只取窗口尺寸类与官方断点；`ListDetailPaneScaffold` 等真正做双栏再开；`Calf`/`compose-unstyled` 观望 |
| 异步状态 | **ApkUiKit `ApkUiState` + `AsyncContent` 自研** | 无第三方；ViewModel + `StateFlow` + `Paging 3` | `sealed interface ApkUiState<out T> { Loading; Empty; Error; Content }`；统一 loading skeleton / 错误重试 / 空状态 |
| 图片链路 | **Coil 3 + Android Photo Picker + CanHub（裁剪时）** | Coil `AsyncImage`；Photo Picker `PickVisualMedia`；CameraX 拍照/扫码；ML Kit 条码 | 头像/圆角图/占位/失败图封装进 ApkUiKit；裁剪仅在需要时加 CanHub |
| 模板 / 脚手架 | **ApkUiKit 0.10.0 起内置 `com.uuapi.apkuikit.templates`**（`LoginTemplate`、`VerifyCodeTemplate`、`DashboardTemplate`、`ListDetailTemplate`、`SettingsTemplate`、`AboutTemplate`） | 参考 Now in Android / Compose Samples / Architecture Samples；FlowMVI/Mavericks 仅观望 | 启动引导继续用 `FirstRunGuide`；每页四皮肤 + 状态容器 + 中英资源 |
| 验收基线 | **官方 Compose Preview Screenshot Testing** | `@PreviewTest` + 多宽度/大字号/RTL/深浅色；Maestro 可选 E2E；Macrobenchmark/Baseline Profile 官方 | 先锁四皮肤截图回归，再接真机 UI 测试与启动/滚动性能基线 |

**推荐落地顺序（每步零/低新依赖）：**
1. `StyleTextField`/`StyleSearchBar`/`StyleCheckbox`/`StyleSlider`/`SegmentedTabs` 桥接（四皮肤原生）
2. `ToastHost`、`ConfirmDialog`、`SkeletonBlock`、`AsyncContent`、`PullToRefresh` 适配
3. `ApkUiScaffold` + `WindowSizeClass` + 间距/圆角/动效 token
4. `template` 模块 6 套页面 + 四皮肤/大字号/RTL 截图基线
5. 按需再接外部库：Coil、AboutLibraries、CanHub、Calendar、Maps Compose、Apollo Kotlin、Maestro

### 9.13 第二轮扩充（2026-12-21 核验）

> 筛选口径同 9.11：**高 Star + 近期活跃（2026 年下半年为主）+ 许可证清晰 + 与 Android/Compose 或设计流程相关**。星数、更新日期为 2026-12-21 GitHub 查询近似值；`W` 表示仅作规范/视觉参考的 Web 资源，不引入 Android。
> 入库原则：**ApkUiKit 已有的能力（四皮肤、motion、P0 组件、模板）不再重复引库**；本表只补「素材、字体、配色、质量工具、架构备选和设计流程参考」。

#### A. 配色与设计 Token

| 项目 | Star / 许可 / 最近更新 | 用途与判断 |
|---|---|---|
| **Open Props** · <https://github.com/argyleink/open-props> | ~5.6k★ · MIT · 2026-10 | [W/参考] CSS 变量形式的间距、圆角、阴影、缓动与配色阶梯；可直接抄成 `ApkUiTokens` 的数值表 |
| **Radix Colors** · <https://github.com/radix-ui/colors> | ~1.8k★ · MIT · 2025-12 | [W/参考] 12 阶语义色阶（含 dark/高对比）；做自定义主题或状态色板时参考 |
| **Catppuccin** · <https://github.com/catppuccin/catppuccin> | ~20.0k★ · MIT · 2026-07 | [参考] 柔和粉彩四风味主题；适合做可选配色预设，不适合作为默认主色 |
| **Dracula Theme** · <https://github.com/dracula/dracula-theme> | ~23.6k★ · MIT · 2026-12 | [参考] 高对比暗色配色；AMOLED/暗色主题灵感 |
| **Rosé Pine** · <https://github.com/rose-pine/rose-pine-theme> | ~1.6k★ · MIT · 2026-07 | [参考] 低饱和玫瑰松绿配色，适合长时阅读的暗色界面 |
| **Nord** · <https://github.com/nordtheme/nord> | ~6.9k★ · MIT · 2023-10 | [参考/少更新] 北极蓝灰配色；仅取色值，不再期待新特性 |
| **Open Color** · <https://github.com/yeun/open-color> | ~5.6k★ · MIT · 2023-12 | [参考/少更新] 经典 13 色 10 阶色板，设计工具常用 |
| **Adobe Leonardo** · <https://github.com/adobe/leonardo> | ~2.2k★ · Apache-2.0 · 2026-07 | [工具] 按目标对比度生成色阶（WCAG）；比手工挑色更可控 |
| **DTCG Design Tokens** · <https://github.com/design-tokens/community-group> | ~2.2k★ · 规范 · 2026-12 | [规范] W3C Design Tokens 社区组规范，Style Dictionary 的输入格式依据 |
| **sd-transforms** · <https://github.com/tokens-studio/sd-transforms> | ~253★ · MIT · 2025-12 | [可选] Tokens Studio → Style Dictionary 的转换插件；有 Figma token 管线时用 |

#### B. 字体与中文排版

| 项目 | Star / 许可 / 最近更新 | 用途与判断 |
|---|---|---|
| **LXGW WenKai（霞鹜文楷）** · <https://github.com/lxgw/LxgwWenKai> | ~27.6k★ · OFL-1.1 · 2026-12 | [可选] 高质量开源中文楷体；适合阅读类、笔记类、品牌正文，**不要替换四皮肤原生字体** |
| **Noto CJK** · <https://github.com/notofonts/noto-cjk> | ~4.2k★ · OFL-1.1 · 2025-12 | [可选] 中文/日文/韩文兜底字体；体积大，建议按需子集化或仅用于对外发布物料 |
| **Source Han Sans（思源黑体）** · <https://github.com/adobe-fonts/source-han-sans> | ~17.6k★ · OFL-1.1 · 2025-06 | [参考] 中文无衬线标准；Noto Sans CJK 同源 |
| **Source Han Serif（思源宋体）** · <https://github.com/adobe-fonts/source-han-serif> | ~9.9k★ · OFL-1.1 · 2024-07 | [参考] 中文衬线；品牌/文章页可评估 |
| **Inter** · <https://github.com/rsms/inter> | ~20.2k★ · OFL-1.1 · 2024-11 | [参考] 高可读性拉丁 UI 字体；仅当不覆盖皮肤字体时作为独立物料/海报使用 |
| **JetBrains Mono** · <https://github.com/JetBrains/JetBrainsMono> | ~13.3k★ · OFL-1.1 · 2025-01 | [参考] 代码/日志/数值等宽字体 |
| **google/fonts** · <https://github.com/google/fonts> | ~20.9k★ · 多许可（以各字体为准） · 2026-12 | [来源] 官方字体仓库，可下载 OFL/Apache 字体源文件 |
| **Fontsource** · <https://github.com/fontsource/fontsource> | ~6.3k★ · MIT · 2026-12 | [来源] 自托管字体包；Web 参考，Android 可直接取对应 OFL 字体文件 |
| **fonttools** · <https://github.com/fonttools/fonttools> | ~5.4k★ · MIT · 2026-12 | [工具] 字体子集化、检查字重/字距与 license 元数据；打包中文子集必备 |
| **fontmake** · <https://github.com/googlefonts/fontmake> | ~905★ · Apache-2.0 · 2026-10 | [工具] 从 UFO/Glyphs 编译 OpenType 字体，自建字体流水线时用 |

> 字体红线不变：**ApkUiKit 四套皮肤优先原生字体**；新增字体只用于品牌物料、阅读页或显式选择的字体设置，且必须核对 OFL/Apache 与子集授权。

#### C. 图标、头像与插画素材

| 项目 | Star / 许可 / 最近更新 | 用途与判断 |
|---|---|---|
| **Material Design Icons / Material Symbols** · <https://github.com/google/material-design-icons> | ~54.5k★ · Apache-2.0 · 2026-10 | [推荐] Material 皮肤缺省图标首选；变量字体支持填充/字重变化 |
| **Iconify** · <https://github.com/iconify/iconify> | ~6.4k★ · MIT · 2026-12 | [工具] 聚合 200+ 图标集的搜索与导出工具（<https://icon-sets.iconify.design>）；选完固定一套再打包 |
| **DiceBear** · <https://github.com/dicebear/dicebear> | ~10.3k★ · MIT · 2026-12 | [推荐] 可生成确定性 SVG 头像（初始风格、卡通、几何等）；对应 ApkUiKit `ApkUiAvatar` 的图片槽可预生成/缓存后传入 |
| **Boring Avatars** · <https://github.com/boringdesigners/boring-avatars> | ~6.5k★ · MIT · 2026-06 | [参考] 基于姓名哈希的几何/渐变头像算法；可抄成 Kotlin 生成规则，避免服务端头像依赖 |
| **Iconoir** · <https://github.com/iconoir-icons/iconoir> | ~4.7k★ · MIT · 2026-12 | [备选] 1383+ 线性图标，风格与 Lucide 接近；同一页面不要与 Lucide 混用 |
| **Tabler Icons** · <https://github.com/tabler/tabler-icons> | ~23k★ · MIT · 2026-12 | [备选] 7000+ 线性图标；覆盖全面但线宽较粗，适合工具类界面 |
| **Remix Icon** · <https://github.com/Remix-Design/RemixIcon> | ~8.5k★ · Apache-2.0 · 2026-04 | [备选] 线性/填充成对，风格中性；许可需按仓库声明使用 |
| **Phosphor Icons** · <https://github.com/phosphor-icons/core> | ~430★（站点资源规模更大） · MIT · 2026-01 | [备选] 6 种字重成对；适合需要同一图标多字重的界面 |

**插画 / 头像素材站点（非 GitHub，使用前核对各自授权）**

| 资源 | 链接 | 授权提示 |
|---|---|---|
| **Open Peeps** | <https://www.openpeeps.com/> | Pablo Stanley 手绘人物素材，CC0；适合空状态/引导 |
| **Humaaans** | <https://www.humaaans.com/> | 可混搭人物插画，CC0 风格；导出 SVG 后再着色 |
| **DrawKit** | <https://www.drawkit.com/> | 部分免费包需署名/商用许可核对 |
| **Blush** | <https://blush.design/> | 可定制插画，免费档有数量/署名限制 |
| **Absurd Design** | <https://absurd.design/> | 超现实插画，免费档需核对许可 |
| **ManyPixels Gallery** | <https://www.manypixels.co/gallery> | 免费插画库，商用前核对条款 |
| **unDraw / Storyset / Open Doodles** | 见 9.7 | 已在库；统一转为单色矢量再着色 |

#### D. 设计灵感、流程与白板工具

| 项目 | Star / 许可 / 最近更新 | 用途与判断 |
|---|---|---|
| **tldraw** · <https://github.com/tldraw/tldraw> | ~51.9k★ · 自定义许可（非 OSI，需核对） · 2026-12 | [W/慎用] 无限画布白板 SDK；仅参考交互，不作为 Android 依赖 |
| **Onlook** · <https://github.com/onlook-dev/onlook> | ~28.4k★ · Apache-2.0 · 2026-12 | [W/参考] 开源可视化 React 编辑器（设计→代码思路）；观察 AI 辅助 UI 生成流程 |
| **Penpot / Excalidraw / Graphite / diagrams.net** | 见 9.7 | 原型、手绘线框、矢量图与流程图 |

**设计灵感 / 用户流程站点（非开源，适合做竞品与交互参考）**

| 站点 | 链接 | 适合看什么 |
|---|---|---|
| **Mobbin** | <https://mobbin.com/> | 真实 App 截图与流程归档（部分免费） |
| **Refero** | <https://refero.design/> | 按页面类型/模式检索的移动端与 Web 设计参考 |
| **Page Flows** | <https://pageflows.com/> | 录屏级用户流程（注册、支付、引导） |
| **Godly** | <https://godly.website/> | 高审美 Web 站点与动效参考 |
| **Land-book** | <https://land-book.com/> | 落地页与版式灵感 |
| **Dribbble / Behance** | <https://dribbble.com/> · <https://www.behance.net/> | 视觉概念与动效灵感，注意可落地性 |
| **Figma Community** | <https://www.figma.com/community> | 免费 UI Kit / 图标 / 模板，使用前核对作者许可 |

#### E. 架构、状态与依赖注入（新增候选）

| 项目 | Star / 许可 / 最近更新 | 结论 |
|---|---|---|
| **Slack Circuit** · <https://github.com/slackhq/circuit> | ~1.9k★ · Apache-2.0 · 2026-12 | [可选] Compose 驱动的 UDF 架构（Presenter/ApkUiState/Ui 分层、Navigation）；适合中大型多屏 App |
| **CashApp Molecule** · <https://github.com/cashapp/molecule> | ~2.3k★ · Apache-2.0 · 2026-12 | [可选] 用 Compose 写 `StateFlow` 状态机；与 Circuit/ViewModel 可组合，但不要和 ApkUiState 重复建模 |
| **Orbit MVI** · <https://github.com/orbit-mvi/orbit-mvi> | ~1.4k★ · Apache-2.0 · 2026-08 | [观望/可选] 轻量 MVI 框架（KMP）；先用 ViewModel + ApkUiState，复杂状态机再评估 |
| **MVIKotlin** · <https://github.com/arkivanov/MVIKotlin> | ~1.0k★ · Apache-2.0 · 2026-11 | [观望] KMP MVI 框架，配 Decompose 使用；纯 Android 项目不必 |
| **Metro** · <https://github.com/zacsweers/metro> | ~1.5k★ · Apache-2.0 · 2026-12 | [可选] Kotlin 2.x 跨平台编译期 DI；替代 Hilt 的 KMP 方案，二选一 |
| **kotlin-inject** · <https://github.com/evant/kotlin-inject> | ~1.5k★ · Apache-2.0 · 2026-01 | [备选] 轻量 KSP DI；小项目/多模块可评估 |
| **Anvil** · <https://github.com/square/anvil> | ~1.4k★ · Apache-2.0 · 2026-12 | [备选] Dagger/Hilt 编译插件简化模块注解；用 Hilt 多模块时可配 |
| **Redwood** · <https://github.com/cashapp/redwood> | ~2.0k★ · Apache-2.0 · 2026-12 | [观望] CashApp 跨平台 Compose UI（Android/iOS/Web）；单 Android 项目不引 |
| **Kotlinx Coroutines** · <https://github.com/Kotlin/kotlinx.coroutines> | ~13.8k★ · Apache-2.0 · 2026-12 | [默认] Flow/协程基础；搭配 Turbine 测试 |
| **multiplatform-settings** · <https://github.com/russhwolf/multiplatform-settings> | ~2.3k★ · Apache-2.0 · 2025-09 | [备选] KMP 键值存储；纯 Android 用 DataStore |

#### F. Web / 组件设计系统参考（只借 token 与交互模式）

| 项目 | Star / 许可 / 最近更新 | 可借什么 |
|---|---|---|
| **Ark UI** · <https://github.com/chakra-ui/ark> | ~5.5k★ · MIT · 2026-12 | 无样式可访问组件（Radix 思路的跨框架版）；参考键盘/焦点/弹层语义 |
| **daisyUI** · <https://github.com/saadeghi/daisyui> | ~43.2k★ · MIT · 2026-12 | Tailwind 组件类与主题变量组织；参考主题 token 命名 |
| **Flowbite** · <https://github.com/themesberg/flowbite> | ~9.4k★ · MIT · 2026-12 | 组件示例与页面区块；参考空状态/表单布局 |
| **Park UI** · <https://github.com/cschroeter/park-ui> | ~2.4k★ · MIT · 2026-12 | Ark UI + Panda CSS 的成品设计系统；参考组件分层与 token 映射 |
| **UnoCSS** · <https://github.com/unocss/unocss> | ~19.0k★ · MIT · 2026-12 | 原子化 CSS 引擎与预设；参考按需样式/图标预设思路 |
| **shadcn/ui / Radix / Tailwind** | 见 9.3 | 已收录；组件 API 与主题变量参考 |

#### G. 工程质量、测试与性能工具

| 项目 | Star / 许可 / 最近更新 | 用途与结论 |
|---|---|---|
| **Detekt** · <https://github.com/detekt/detekt> | ~7.1k★ · Apache-2.0 · 2026-12 | [推荐] Kotlin 静态分析（复杂度/风格/潜在 bug）；CI 必装之一 |
| **ktlint** · <https://github.com/pinterest/ktlint> | ~6.8k★ · MIT · 2026-12 | [推荐] Kotlin 格式化/风格检查；与 Detekt 二选一或组合（Detekt 需配 format 任务） |
| **Spotless** · <https://github.com/diffplug/spotless> | ~5.8k★ · Apache-2.0 · 2026-12 | [推荐] Gradle 格式化门禁（ktlint/XML/JSON/Markdown）；`check` 前自动校验 |
| **Gradle Versions Plugin** · <https://github.com/ben-manes/gradle-versions-plugin> | ~4.1k★ · Apache-2.0 · 2026-11 | [推荐] `dependencyUpdates` 任务检查依赖更新 |
| **Dependency Analysis** · <https://github.com/autonomousapps/dependency-analysis-android-gradle-plugin> | ~2.2k★ · Apache-2.0 · 2026-12 | [推荐] 找出未使用/应改为 implementation 的依赖，控制 APK 体积 |
| **Renovate** · <https://github.com/renovatebot/renovate> | ~23.6k★ · AGPL-3.0 · 2026-12 | [可选] 自动依赖更新 PR；注意 AGPL 仅用于其自身部署，不污染应用代码 |
| **Turbine** · <https://github.com/cashapp/turbine> | ~2.9k★ · Apache-2.0 · 2026-12 | [推荐] 测试 `Flow`/`StateFlow` 发射序列；ViewModel 测试首选 |
| **MockK** · <https://github.com/mockk/mockk> | ~5.8k★ · Apache-2.0 · 2026-12 | [推荐] Kotlin 优先 mocking（协程/顶层函数/对象） |
| **Kotest** · <https://github.com/kotest/kotest> | ~4.8k★ · Apache-2.0 · 2026-12 | [可选] 断言/数据驱动/属性测试；与 JUnit 可共存 |
| **Robolectric** · <https://github.com/robolectric/robolectric> | ~6.1k★ · 开源（Apache 风格） · 2026-12 | [推荐] JVM 上跑 Android 组件测试；配合 Roborazzi 截图 |
| **Perfetto** · <https://github.com/google/perfetto> | ~7.0k★ · Apache-2.0 · 2026-12 | [推荐] 系统 trace/Jank 分析；配合 Macrobenchmark 定位卡顿 |
| **Compose Hot Reload** · <https://github.com/JetBrains/compose-hot-reload> | ~1.4k★ · Apache-2.0 · 2026-12 | [参考] Compose Multiplatform 热重载；Android Studio 原生 Live Edit 仍优先 |
| **Kaspresso** · <https://github.com/KasperskyLab/Kaspresso> | ~1.9k★ · Apache-2.0 · 2026-10 | [可选] 基于 Espresso/UIAutomator 的 UI 测试封装；Compose 项目优先 Compose UI Test + Maestro |
| **Appium** · <https://github.com/appium/appium> | ~22.4k★ · Apache-2.0 · 2026-12 | [可选] 跨平台端到端；仅当需要多端矩阵/真机云时考虑，Maestro 更轻 |
| **Android Gradle Recipes** · <https://github.com/android/gradle-recipes> | ~2.4k★ · 官方 · 2026-12 | [参考] 官方构建定制 recipe（版本目录、variant、AGP 9 迁移） |
| **androidx/androidx** · <https://github.com/androidx/androidx> | ~6.2k★ · Apache-2.0 · 2026-12 | [来源] Jetpack 官方源码；查 API 行为与新版本变更的最终依据 |

#### H. 媒体 / 图表 / 其他补充

| 项目 | Star / 许可 / 最近更新 | 结论 |
|---|---|---|
| **Telephoto** · <https://github.com/saket/telephoto> | ~1.6k★ · Apache-2.0 · 2026-07 | [可选] Compose 可缩放图片查看器（双指缩放/平移/子采样）；做图片预览时用 |
| **ComposeCharts** · <https://github.com/ehsannarmani/ComposeCharts> | ~927★ · Apache-2.0 · 2026-07 | [备选] 动画柱状/折线/饼图；复杂多序列仍优先 Vico，轻量需求用现有 `WaveChart` |
| **Valkyrie** · <https://github.com/ComposeGears/Valkyrie> | ~908★ · Apache-2.0 · 2026-12 | [工具] SVG/XML → Compose ImageVector（9.11 已列） |
| **Compose Multiplatform** · <https://github.com/JetBrains/compose-multiplatform> | ~19.5k★ · Apache-2.0 · 2026-12 | [参考] KMP 共享 UI 框架；ApkUiKit 目前是 Android-only（minSdk 31） |
| **KMP Production Sample** · <https://github.com/Kotlin/kmp-production-sample> | ~2.3k★ · MIT · 2026-12 | [参考] KMP 生产级示例；需要跨端时看模块拆分 |
| **Plaid** · <https://github.com/android/plaid> | ~16.1k★ · Apache-2.0 · 2024-01 | [参考/少更新] 经典 Android 设计新闻 App 架构与视觉；仅借信息架构 |

#### I. 官方能力清单（优先官方，不必找库）

| 需求 | 官方能力 | 说明 |
|---|---|---|
| 桌面小组件 | **Jetpack Glance**（`androidx.glance:glance-appwidget`） | Compose 风格 RemoteViews，支持 Material 3 主题 |
| 登录/通行密钥 | **Credential Manager** / Passkeys | 统一 Google 账号、密码钥匙登录，避免自建 WebView 登录 |
| 生物识别 | **BiometricPrompt**（`androidx.biometric:biometric`） | 系统级指纹/面部验证，自带可用性降级提示 |
| 启动页 | **SplashScreen API**（`core-splashscreen`） | Android 12+ 原生启动画面与图标动画 |
| 下载字体 | **Downloadable Fonts**（Compose `ui-text-google-fonts`） | 需要动态字体时使用；注意离线与隐私 |
| 选图 / 文件 | **Photo Picker**、**SAF** | 无权限选图/选文件；裁剪再配 CanHub |
| 相机 / 播放 | **CameraX**、**Media3 (ExoPlayer)** | 官方相机与音视频栈；不再引入旧 Views 播放器 |
| 系统返回 / 边到边 | **Predictive Back**、**edge-to-edge** | targetSdk 35+ 必须适配；`BackHandler`/`enableEdgeToEdge` |
| 表达式 / 表情 | **Emoji2**（`androidx.emoji2`） | 旧系统 emoji 兼容与 EmojiPicker 支持 |
| 性能基线 | **Baseline Profiles** + **Macrobenchmark** | 启动/滚动 jank 与 APK 体积基线；与 Perfetto 配合 |
| 伪本地化 / 多语言 | **Android resources pseudo-locales** | 开发者选项/`pseudoLocalesEnabled` 检查截断与 RTL |

> 本轮补充原则：**素材(配色/字体/图标/头像/插画) 与工程工具优先**；架构框架只列候选，ApkUiKit 默认仍坚持「Compose 原生 + 官方库 + 四皮肤」；设计灵感站点只做参考，不复制受版权保护的界面素材。

### 9.14 第三轮扩充（2026-12-21 核验 · X/apkui 线索与工具补缺）

> 筛选口径同 9.13：**高 Star + 近期活跃为主，许可证清晰，与 Android/Compose 或设计流程相关**；另收录少量高贴合度但小众的项目，均如实标注星数并标 `[小众/观望]`，不混入默认栈。
> 关于 X / apkui：X 站内搜索需登录且对自动抓取返回空页/拦截，公开搜索索引也未出现 apkui 相关推文，因此本节只收**可验证**的 X 设计聚合入口与站点实测结果；`apkui.com` 实测返回「审核中」拦截页，标为待复核。星数、更新日期为 2026-12-21 GitHub API 近似值；星数低的小众项目单独说明，不作为高星库推荐。

#### A. 移动 UI 灵感与截图库（含 X / apkui 线索）

| 站点 | 状态 / 核验（2026-12-21） | 适合看什么 |
|---|---|---|
| **UI Goodies · Best Designs on X.com** · <https://uigoodies.com/resources/best-designs-on-x-com> | 可访问（200）；人工策展 feed | 收集 X 上设计师/工作室公开发布的设计作品与动态；弥补 X 站内搜索不可用，仅作灵感浏览 |
| **Pttrns** · <https://www.pttrns.com/> | 可访问（200） | 按 iOS / Android / 平板 / 手表分类的真实 App 界面截图；看控件与页面模式 |
| **ScreensDesign** · <https://screensdesign.com/> | 可访问；`uisources.com` 现跳转至此 | 按页面类型/流程检索的 App 设计库 + AI 截图分析；免费档有限，适合做竞品流程参考 |
| **Collect UI** · <https://collectui.com/> | 可访问（200） | 按登录、注册、设置、卡片等界面类型归档的每日 UI 灵感 |
| **APKUI** · <http://www.apkui.com/> | **[待复核]** 200 但返回「审核中 · Reviewing」拦截页，无法确认原站内容 | 历史上的中文安卓应用界面精选站（按场景分类、曾由 `apkui8` 公众号更新）；恢复可用后再作为灵感源，不要作为唯一来源 |

> 已实测不可用/已改作他用的同批站点不再入库：`mobile-patterns.com`（跳转到 OpenSearch 登录页）、`androidniceties.tumblr.com`（无法访问）；`screenlane.com` 目前落到 Page Flows（9.13 已收），不重复列。

#### B. Compose UI Kit 与参考工程（新增）

| 项目 | Star / 许可 / 最近更新 | 用途与判断 |
|---|---|---|
| **awesome-android-ui**（wasabeef） · <https://github.com/wasabeef/awesome-android-ui> | ~59.0k★ · MIT · 2026-06 | [推荐目录] Android UI/UX 库总表，含独立 Jetpack Compose 分区；用来补漏找库，引入前仍需逐个核对维护状态 |
| **ComposeCraft** · <https://github.com/whoharsh0/jetpack-compose-ui-kit> | 1★ · MIT · 2026-07 | [小众/观望] 自述 119 组件 / 134 SVG 图标 / 24 模板 / 100 主题 / 180 工具，提供 JitPack 依赖与可浏览 catalog APK；适合抄组件清单与主题预设思路，星数很低，生产使用前先审计 |
| **toon-ui** · <https://github.com/youndie/toon-ui> | 5★ · MIT · 2026-12 | [小众/参考] Compose Multiplatform 卡通墨线风套件，27 组件、无 Material 依赖、三套主题；亮点是逐帧/像素 golden 回归与 reduce-motion 逐动画处理，可借它的视觉验收方法 |
| **Yaru Compose UI** · <https://github.com/NucleusFramework/yaru-compose-ui> | 4★ · 许可待核对（GitHub 未识别为单一标准许可） · 2026-08 | [小众/慎用] Ubuntu/GNOME Yaru 设计系统的 Compose Multiplatform 移植（50+ 控件、29 强调色、高对比主题）；可作第五皮肤或桌面风参考，先用前核对 LICENSE |
| **Komi Store** · <https://github.com/komi-store/komi-store> | ~25.9k★ · Apache-2.0 · 2026-12 | [参考工程] 开源应用商店（原 GitHub Store），Compose Multiplatform；可看应用列表/详情、下载状态、跨平台导航与主题组织 |
| **Animeko** · <https://github.com/open-ani/animeko> | ~22.7k★ · AGPL-3.0 · 2026-12 | [参考/慎用] 100% Kotlin + Compose Multiplatform 的大型内容 App，可看播放器/列表/多端布局；**AGPL 有传染性，只看交互与结构，不复制代码** |

#### C. 配色、字体与动效工具（W / 参考为主）

| 项目 | Star / 许可 / 最近更新 | 用途与判断 |
|---|---|---|
| **Color Names** · <https://github.com/meodai/color-names> | ~3.1k★ · MIT · 2026-12 | [工具] 3 万+ 手工命名颜色表；为自定义主题、主色种子与调试面板起语义名时参考 |
| **Poline** · <https://github.com/meodai/poline> | ~1.3k★ · MIT · 2026-06 | [W/参考] 在 HSL 笛卡尔空间插值的调色板微库；做色板阶梯、渐变与状态色过渡时借算法 |
| **Realtime Colors** · <https://www.realtimecolors.com/> | 可访问（200） | [W/工具] 把配色实时套到真实页面看可读性；先验证前景/背景对比再写入 token |
| **Happy Hues** · <https://www.happyhues.co/> | 可访问（200） | [W/参考] 带上下文的精选配色示例，适合挑空状态/卡片/底色的组合 |
| **Huemint** · <https://huemint.com/> | 可访问（200） | [工具] 按品牌描述生成整套配色（含深浅与强调色）；生成后仍需过 WCAG 对比校验 |
| **ColorSpace** · <https://mycolor.space/> | 可访问（200） | [工具] 由单个主色推导调色板与渐变；做新皮肤配色初稿用 |
| **Modern Font Stacks** · <https://github.com/system-fonts/modern-font-stacks> | ~3.5k★ · CC0-1.0 · 2026-03 | [W/参考] 按字体分类整理的各系统原生字体栈；研究“不下载字体也能有层次”的降级策略，Android 仍以四皮肤真实字体为准 |
| **Fontshare** · <https://www.fontshare.com/> | 可访问（200） | [参考] ITF 免费商用字体库；仅用于品牌物料/阅读页，按家族逐个核对许可，不替换皮肤原生字体 |
| **Fontjoy** · <https://fontjoy.com/> | 可访问（200） | [工具] 一键字体搭配参考；可用来找标题/正文的对比组合 |
| **Typescale** · <https://typescale.com/> | 可访问（200） | [工具] 字号阶梯生成器；校验标题/正文比例与行高 |
| **Easings.net** · <https://github.com/ai/easings.net> | ~8.7k★ · GPL-3.0 · 2026-04 | [参考/慎用] 缓动函数速查表（ease-out、back、spring 近似曲线）；**GPL 内容只看曲线参数，不复制代码** |
| **cubic-bezier.com** · <https://cubic-bezier.com/> | 可访问（200） | [工具] 可视化对比两条 cubic-bezier 曲线；调 `StyleButton`/弹层时长与曲线时用 |

#### D. 素材处理、数据交付与工程补充

| 项目 | Star / 许可 / 最近更新 | 用途与判断 |
|---|---|---|
| **Simple Icons** · <https://github.com/simple-icons/simple-icons> | ~26.4k★ · CC0-1.0 · 2026-12 | [图标源] 品牌/平台 Logo 单色 SVG（社交、开源项目、支付渠道）；用于 About/开源许可页，注意商标使用规范 |
| **Icon Monks** · <https://github.com/designmonks-llc/icon-monks> | 8★ · MIT · 2026-12 | [小众/可评估] 6,054 图标 / 31 分类，输出 Compose `ImageVector` 与 XML VectorDrawable，6 种字重，v0.4.3（2026-11-03），坐标 `com.github.designmonks-llc:icon-monks:v0.4.3`；每个图标是独立扩展属性便于 R8 裁剪，星数低，先小范围评估 |
| **SVGO / SVGOMG** · <https://github.com/svg/svgo> · <https://jakearchibald.github.io/svgomg/> | ~22.9k★ · MIT · 2026-12 | [工具] 转换 Android VectorDrawable 前压缩 SVG、清理冗余节点；SVGOMG 是浏览器图形界面 |
| **Squoosh** · <https://github.com/GoogleChromeLabs/squoosh> | ~26.3k★ · Apache-2.0 · 2026-12 | [工具] 本地浏览器压缩截图/封面为 WebP/AVIF，减 README 与商店素材体积 |
| **Screenshot.rocks** · <https://github.com/daveearley/screenshot.rocks> | ~813★ · MIT · 2026-09 | [工具] 把原始截图套进手机/浏览器外框，生成 README 与商店截图 |
| **IconKitchen** · <https://icon.kitchen/> | 可访问（200） | [工具] 生成 Android 自适应/单色/主题启动图标与预览；做示例 App 与文档图标时用 |
| **Shape Shifter** · <https://shapeshifter.design/> | 可访问（200） | [工具] 在线把 SVG 转为 Android VectorDrawable / AnimatedVectorDrawable，支持路径变换 |
| **Android Asset Studio** · <https://github.com/romannurik/AndroidAssetStudio> | ~6.6k★ · Apache-2.0 · 最后推送 2024-05 | [工具/legacy] 经典在线资源生成器（图标、通知图标、九宫格、操作栏图标）；站点仍可用但少更新，新项目优先官方 Image Asset Studio / IconKitchen |
| **Material Theme Builder** · <https://material-foundation.github.io/material-theme-builder/> | 官方站点可访问；仓库 2025-05 后归档 | [工具] 生成 Material 3 动态色/自定义主题并导出 token，可用于对照 `AppearanceSettings` 的色板管线 |
| **Kover**（kotlinx-kover） · <https://github.com/Kotlin/kotlinx-kover> | ~1.6k★ · Apache-2.0 · 2026-11 | [推荐] Kotlin/Android 覆盖率工具（Gradle 插件 `org.jetbrains.kotlinx.kover` 0.9.11）；与现有 90 项单测配合做覆盖率门禁，和 JaCoCo 二选一 |

> 本轮结论：新增里最值得优先落地的是 **Kover 覆盖率**、**awesome-android-ui 目录补漏**、**ScreensDesign / Pttrns 灵感源**、**Simple Icons / Squoosh / SVGO** 这几类低成本工具；ComposeCraft、toon-ui、Yaru、Icon Monks 属于小众高贴合探索项，不进默认依赖。

### 9.15 第四轮扩充（2026-12-21 · X 帖文检索 + APK 全链路低星补缺）

> 检索口径：本轮按「构建一个 APK 会用到的所有环节」横向扫：架构/状态/导航/DI、动效/手势/弹层/输入、图片/媒体/文本/图表、网络/存储/平台能力、测试/性能/发布、参考 App。**低星也收**：标 `[低星]`（<1k★，个别注明超低星）与 `[少更新/许可待核对]` 的项目均如实给出星数、许可和最近推送，不混进默认依赖，按需取用或只借思路。
> X 检索说明：X 站内搜索仍需登录、直连抓取被拦截；改用公开搜索索引定位 `site:x.com` 推文（Brave / DuckDuckGo），再回查推文提到的 GitHub 仓库。A 节是带原帖链接的 X 发现；B–H 节是同一轮横向补缺（GitHub API 实测，2026-12-21）。

#### A. 来自 X 帖文的发现（@handle + 原帖）

| 项目 | X 原帖 | Star / 许可 / 最近更新 | 用途与判断 |
|---|---|---|---|
| **FlexibleBottomSheet** · <https://github.com/skydoves/FlexibleBottomSheet> | @github_skydoves · <https://x.com/github_skydoves/status/1736260040796086777> | ~1.1k★ · Apache-2.0 · 2026-09 | [可选] Compose Multiplatform 底部弹层：分段高度、非模态、弹层展开时背后仍可交互（类似 Google Maps）；底部面板实验候选，与官方 `ModalBottomSheet` 二选一 |
| **compose-dnd** · <https://github.com/MohamedRejeb/compose-dnd> | @MohamadRejeb · <https://x.com/MohamadRejeb/status/1740386166929793439> | 562★ · Apache-2.0 · 2026-10 | [低星] Compose Multiplatform 拖拽与放置；看板、拖拽排序、跨容器 DnD 可评估，与现有 `saket/swipe`、`Reorderable` 互补 |
| **PageCurl** · <https://github.com/oleksandrbalan/pagecurl> | @androiddevnotes · <https://x.com/androiddevnotes/status/1700315934185898388> | 460★ · Apache-2.0 · 2024-02 | [低星/少更新] 仿真翻页卷曲效果（阅读器、引导页、故事卡片）；最后更新 2024-02，接入前先验证 Compose 版本兼容 |
| **Jetpack-Compose-Tables** · <https://github.com/breezybreens/Jetpack-Compose-Tables> | @androiddevnotes · <https://x.com/androiddevnotes/status/1684516781510246401> | 276★ · 许可未声明 · 2024-08 | [低星/许可待核对] Compose 数据表格；同类可对比 `sproctor/compose-data-table`（224★ · Apache-2.0 · 2026-12）与 `sunny-chung/composable-table`（142★ · MIT · 2025-03），表格需求优先自研或三选一 |
| **Compose Performance Skills** · <https://github.com/skydoves/compose-performance-skills> | @github_skydoves · <https://x.com/github_skydoves/status/2049401974052057505> | 542★ · Apache-2.0 · 2026-06 | [低星] 面向 Jetpack Compose 性能的 Agent Skills 合集（组合、重组、基准、工具链）；与 `android-testing-skills` 同系列，当评审检查表用，不是运行时库 |
| **OpenUI** · <https://github.com/thesysdev/openui> | @iCarossio · <https://x.com/iCarossio/status/2132513863744549189> | ~24.6k★ · MIT · 2026-12 | [参考/实验] Generative UI 规范与运行时；README 提供 `com.openui:openui-compose`（Compose renderer + KSP），可把流式模型输出渲染成 dashboard/表单/图表。与静态皮肤库定位不同，先观察 |
| **Confetti** · <https://github.com/joreilly/Confetti> | @joreilly · <https://x.com/joreilly/status/1679633610024923137> | 1.07k★ · Apache-2.0 · 2026-12 | [参考工程] KMP/CMP GraphQL 会议 App（Android / Wear / iOS / Desktop / Web）；看多端模块拆分、主题与数据层组织 |

> X 上另有只附截图/文章、没有可核验公开仓库的帖文（如若干 loading animation、container transform 演示），不入库以免断链；官方动态如 Navigation 3 1.1、Compose First 声明以官方文档为准。

#### B. 架构 / 状态 / 导航 / DI（新候选）

| 项目 | Star / 许可 / 最近更新 | 用途与判断 |
|---|---|---|
| **Decompose** · <https://github.com/arkivanov/Decompose> | ~2.9k★ · Apache-2.0 · 2026-12 | [可选] Kotlin Multiplatform 生命周期感知的业务组件 + 组件化导航；适合多屏/多端共享导航与状态，和 Circuit/ViewModel 路线二选一 |
| **Voyager** · <https://github.com/adrielcafe/voyager> | ~3.1k★ · MIT · 2026-06 | [可选] 实用的 Compose Multiplatform 导航库（Screen/Tab/Navigator）；比 Navigation 3 更轻，先评估是否满足深链与返回栈 |
| **Compose Destinations** · <https://github.com/raamcosta/compose-destinations> | ~3.4k★ · Apache-2.0 · 2025-10 | [可选/少更新] KSP 注解生成类型安全 NavHost；无破坏性路由改造时可评估，最后更新 2025-10 |
| **FlowMVI** · <https://github.com/respawn-llc/FlowMVI> | 964★ · Apache-2.0 · 2026-12 | [低星/可选] 面向 Kotlin 的 MVI 架构框架，强调复用与统一错误处理；与 `ApkUiState` 不冲突但别重复包装状态 |
| **Stately** · <https://github.com/touchlab/Stately> | 648★ · Apache-2.0 · 2025-10 | [低星/可选] KMP 并发原语（原子集合、锁、线程本地）；做多线程缓存/共享状态时评估 |
| **retained** · <https://github.com/marcellogalhardo/retained> | 328★ · Apache-2.0 · 2026-12 | [低星/观望] 比 ViewModel 更轻的实例保留库；只在确实想脱离 ViewModel 生命周期时评估，先小范围验证 |
| **resaca** · <https://github.com/sebaslogen/resaca> | 653★ · MIT · 2026-12 | [低星/可选] 把 ViewModel/状态作用域绑定到 Composable，跨配置变更保留；适合多 backstack 页面状态隔离 |
| **Sandwich** · <https://github.com/skydoves/sandwich> | ~1.8k★ · Apache-2.0 · 2026-12 | [可选] 轻量密封 API 响应封装（成功/失败/加载）；与 `ApkUiState` 有重叠，仅宿主需要网络响应类型时参考 |
| **Square Workflow** · <https://github.com/square/workflow> | ~1.17k★ · Apache-2.0 · 2026-12 | [参考] 可组合状态机驱动 UI（Kotlin/Swift）；大型复杂流程或多端状态机可看其分层 |
| **Ktorfit** · <https://github.com/Foso/Ktorfit> | ~2.1k★ · Apache-2.0 · 2026-12 | [可选] 基于 Ktor 的 KSP Retrofit 风格 HTTP 客户端生成器（KMP）；纯 Android 继续 Retrofit，跨端再评估 |

#### C. 网络 / 存储 / 数据 / 平台能力

| 项目 | Star / 许可 / 最近更新 | 用途与判断 |
|---|---|---|
| **Ktor Client/Server** · <https://github.com/ktorio/ktor> | ~14.6k★ · Apache-2.0 · 2026-12 | [可选] Kotlin 官方生态跨平台 HTTP 客户端/服务端；纯 Android 仍优先 OkHttp/Retrofit，KMP 或需要插件拦截时用 |
| **SQLDelight** · <https://github.com/cashapp/sqldelight> | ~6.9k★ · Apache-2.0 · 2026-12 | [可选] SQL 生成类型安全 Kotlin API（KMP）；纯 Android 优先 Room，多端共享数据库时评估 |
| **MMKV** · <https://github.com/Tencent/MMKV> | ~18.8k★ · 许可待核对（以仓库 LICENSE 为准） · 2026-12 | [慎用/可选] 微信开源的高性能 mmap 键值存储；仅在大批量/高频 KV 场景评估，普通设置继续 DataStore |
| **kotlinx-datetime** · <https://github.com/Kotlin/kotlinx-datetime> | ~2.8k★ · Apache-2.0 · 2026-12 | [可选] KMP 日期时间库；涉及跨端时区/日历逻辑时与 Java time 对照选型 |
| **FileKit** · <https://github.com/vinceglb/FileKit> | ~1.6k★ · MIT · 2026-12 | [可选] KMP/CMP 文件选择器与文件操作；Android 主机端 Photo Picker/SAF 已够用时不必加 |
| **PermissionX** · <https://github.com/guolindev/PermissionX> | ~3.6k★ · Apache-2.0 · 2024-08 | [少更新/慎用] 简化运行时权限请求；最后更新 2024-08，Compose 项目优先官方 `rememberLauncherForActivityResult`，只在已有 Views 链路时用 |

#### D. 图片 / 媒体 / 文本 / 图表（低星与替代方案）

| 项目 | Star / 许可 / 最近更新 | 用途与判断 |
|---|---|---|
| **Zoomable** · <https://github.com/usuiat/Zoomable> | 761★ · Apache-2.0 · 2026-12 | [低星] Compose 双指缩放/平移/双击手势；轻量图片预览、地图式内容可评估；重载图片链路仍优先 Telephoto/Coil |
| **Sketch** · <https://github.com/panpf/sketch> | ~2.4k★ · Apache-2.0 · 2026-10 | [可选/对比] 面向 Compose Multiplatform 与 Android View 的图片加载库（多格式/变换/缓存）；与 Coil 二选一，新项目先看 Coil 生态 |
| **Scale** · <https://github.com/jvziyaoyao/scale> | 264★ · Apache-2.0 · 2026-12 | [低星] 带转场动画的图片查看器（Android + CMP）；可作 Telephoto 之外的轻量选择 |
| **compose-webview-multiplatform** · <https://github.com/KevinnZou/compose-webview-multiplatform> | ~1.0k★ · Apache-2.0 · 2025-12 | [可选] CMP 跨平台 WebView 封装；仅确实需要内嵌网页时加，并注意安全与 JS 桥接边界 |
| **compose-markdown** · <https://github.com/jeziellago/compose-markdown> | 880★ · MIT · 2026-10 | [低星] 轻量 Compose Markdown 文本渲染；更新日志/说明页够用 |
| **Markwon** · <https://github.com/noties/Markwon> | ~3.4k★ · Apache-2.0 · 2024-04 | [少更新/参考] 成熟 Android Markdown 库（无 WebView、Views 体系）；复杂 Markdown 需求再评估，最后更新 2024-04 |
| **TextKit** · <https://github.com/jjrodcast/TextKit> | 101★ · MIT · 2026-10 | [超低星/实验] Compose Multiplatform 富文本编辑引擎（Android/iOS/Web/Desktop）；富文本编辑器自研前先看其实现 |
| **dotLottie Android** · <https://github.com/LottieFiles/dotlottie-android> | 158★ · MIT · 2026-11 | [低星] LottieFiles 官方 Lottie / dotLottie 播放器（Compose + Views）；只有 .lottie 包或品牌动效才需要，普通转场用 motion 自研 |
| **KoalaPlot** · <https://github.com/KoalaPlot/koalaplot-core> | 790★ · MIT · 2026-12 | [低星] Compose Multiplatform 科学绘图/图表（折线、散点、柱状等）；复杂图表对比 Vico，轻量先用现有 `WaveChart` |
| **tehras/charts** · <https://github.com/tehras/charts> | 777★ · Apache-2.0 · 2026-03 | [低星] 简单 Compose 图表集；作为 WaveChart 与 Vico 之间的轻量候选 |
| **HDCharts** · <https://github.com/HDCharts/charts> | 467★ · MIT · 2026-12 | [低星] Compose Multiplatform 图表（Android/iOS/Web/Desktop）；多端一致时评估 |
| **Charty** · <https://github.com/hi-manshu/charty> | ~1.3k★ · 许可待核对 · 2026-08 | [可选/许可核对] Compose 图表（折线/柱状/饼等，动画丰富）；外观灵感可借，生产前核对 LICENSE |
| **AndroidChart** · <https://github.com/AppDevNext/AndroidChart> | 212★ · Apache-2.0 · 2026-12 | [超低星] 纯 Kotlin Android 图表，自带 Espresso 与截图对比测试；可借其图表验收方式 |

#### E. 弹层 / 输入 / 组件 / 交互（低星与替代）

| 项目 | Star / 许可 / 最近更新 | 用途与判断 |
|---|---|---|
| **colorpicker-compose** · <https://github.com/skydoves/colorpicker-compose> | 764★ · Apache-2.0 · 2026-10 | [低星] 从图片取色/调色板选择（KMP）；主题/主色种子自定义页可评估 |
| **sheets-compose-dialogs** · <https://github.com/maxkeppeler/sheets-compose-dialogs> | 923★ · Apache-2.0 · 2024-10 | [低星/少更新] 底部面板与各类 Dialog 合集；新代码优先官方 Material 3 弹层或 FlexibleBottomSheet，此项作旧项目/思路参考 |
| **Dropdown** · <https://github.com/AndroidPoet/Dropdown> | 420★ · Apache-2.0 · 2026-12 | [低星] CMP 自定义下拉菜单（级联/动画）；与现有 `StyleDropdownField` 形态不同，可作动效参考 |
| **compose-sonner** · <https://github.com/dokar3/compose-sonner> | 364★ · Apache-2.0 · 2026-12 | [低星] Sonner 风格 Compose Multiplatform Toast；对比现有 `ToastHost` 的队列/滑走/主题适配思路 |
| **compose-placeholder** · <https://github.com/eygraber/compose-placeholder> | 331★ · Apache-2.0 · 2026-12 | [低星] `Modifier.placeholder` 加载占位修饰符；轻量骨架/占位，复杂骨架仍用 `SkeletonBlock` |
| **Orbital** · <https://github.com/skydoves/Orbital> | ~1.2k★ · Apache-2.0 · 2025-10 | [参考/可选] Compose Multiplatform 动态过渡动画；可作为共享元素/界面转场的轻量候选，接入前核对当前 API 与 Compose 版本 |
| **Android-Iconics** · <https://github.com/mikepenz/Android-Iconics> | ~5.3k★ · Apache-2.0 · 2026-12 | [可选] 用任意图标字体/矢量 SVG 作 Drawable；与现有 VectorDrawable 图标方案重叠，只在需要图标字体或大量动态着色时用 |

#### F. 工程 / 测试 / 性能 / 发布 / Agent Skills

| 项目 | Star / 许可 / 最近更新 | 用途与判断 |
|---|---|---|
| **Konsist** · <https://github.com/LemonAppDev/konsist> | ~1.8k★ · Apache-2.0 · 2026-11 | [推荐] 用单测强制 Kotlin 架构/命名/依赖规则（分层、模块边界）；与 Detekt/ktlint 互补，补架构约束缺口 |
| **ktfmt** · <https://github.com/Kotlin/ktfmt> | ~1.4k★ · Apache-2.0 · 2026-12 | [可选] Google 风格 Kotlin 格式化器；与 ktlint/Spotless 组合或二选一，避免两套格式规则打架 |
| **Compose Stability Analyzer** · <https://github.com/skydoves/compose-stability-analyzer> | ~1.7k★ · Apache-2.0 · 2026-11 | [推荐] IDE 内实时分析 Composable 稳定性/重组风险；配合 Compose 编译器报告定位性能问题 |
| **ComposablePreviewScanner** · <https://github.com/sergio-sastre/ComposablePreviewScanner> | 377★ · MIT · 2026-12 | [低星] 从 `@Preview` 自动生成截图测试用例；和 Compose Preview Screenshot Testing/Roborazzi 配合减少手写 golden 列表 |
| **Ultron** · <https://github.com/open-tool/ultron> | 313★ · Apache-2.0 · 2026-11 | [低星/可选] Android / CMP UI 测试框架；已有 Compose UI Test 足够时不叠加，复杂多端测试时评估 |
| **Android Testing Skills** · <https://github.com/skydoves/android-testing-skills> | 361★ · Apache-2.0 · 2026-05 | [低星] Compose UI/AndroidX Test/JVM 单测/ADB 的 Agent Skills 合集；AI 辅助写测试时作检查表 |
| **kotlin-footguns** · <https://github.com/maxrave-dev/kotlin-footguns> | ~3.5k★ · GPL-3.0 · 2026-10 | [参考/慎用] Kotlin、Compose Multiplatform 与桌面端常见踩坑手册；GPL 只作阅读参考，不复制内容进仓库 |
| **vanniktech maven-publish** · <https://github.com/vanniktech/gradle-maven-publish-plugin> | ~1.75k★ · Apache-2.0 · 2026-12 | [可选] Gradle 发布 Android/Kotlin 库到 Maven Central 的成熟插件；当前走 JitPack 可暂不引，需正式 Central 发布时用 |
| **action-gh-release** · <https://github.com/softprops/action-gh-release> | ~5.8k★ · MIT · 2026-12 | [工具] CI 创建 GitHub Release 并上传 APK/AAR；补全从 tag 到 Release 的自动化 |
| **upload-google-play** · <https://github.com/r0adkll/upload-google-play> | ~1.1k★ · MIT · 2026-12 | [工具] GitHub Action 上传 AAB/APK 到 Play Console；有上架流程时用 |
| **android-emulator-runner** · <https://github.com/ReactiveCircus/android-emulator-runner> | ~1.3k★ · Apache-2.0 · 2026-12 | [工具] CI 启动硬件加速 Android 模拟器跑 `connectedDebugAndroidTest`；云 Runner 无虚拟化时仍走真机/本地 |
| **test-reporter** · <https://github.com/dorny/test-reporter> | ~1.2k★ · MIT · 2026-12 | [工具] 把 JUnit/XML 测试结果渲染成 PR 注释/检查；CI 可视化 90 项单测结果时用 |

#### G. 参考 App（Compose / CMP 实践，含低星）

| 项目 | Star / 许可 / 最近更新 | 适合看什么 |
|---|---|---|
| **kotlinconf-app** · <https://github.com/JetBrains/kotlinconf-app> | ~3.6k★ · Apache-2.0 · 2026-12 | 官方 KotlinConf 多端 App（CMP）；看大会日程、离线缓存、跨端导航与主题组织 |
| **PeopleInSpace** · <https://github.com/joreilly/PeopleInSpace> | ~3.4k★ · Apache-2.0 · 2026-12 | KMP 多端示例（Android/Wear/Desktop/iOS/Web，Compose + SwiftUI）；看 Ktor/Koin 与模块共享 |
| **Alkaa** · <https://github.com/igorescodro/alkaa> | ~1.7k★ · Apache-2.0 · 2026-12 | KMP 任务管理 App（Android/iOS/Desktop/Web）；看共享业务、Room/SQL 与 Compose 多端页面 |
| **Twine** · <https://github.com/msasikanth/twine> | ~2.5k★ · GPL-3.0 · 2026-12 | KMP RSS 阅读器（Android/iOS/Desktop/Web）；AGPL/GPL 仅作交互与结构参考，不复制代码 |
| **Pokedex Compose** · <https://github.com/skydoves/pokedex-compose> | ~1.1k★ · Apache-2.0 · 2026-04 | 经典现代 Android 架构示例（Compose + Hilt + Coroutines + 主题）；看页面状态与列表细节 |
| **compose_chat** · <https://github.com/leavesczy/compose_chat> | 389★ · Apache-2.0 · 2026-12 | [低星] Jetpack Compose 聊天 App 最佳实践；看消息列表、输入栏、键盘/滚动与状态处理 |
| **ComposeNews** · <https://github.com/Kaaveh/ComposeNews> | 380★ · Apache-2.0 · 2026-12 | [低星] 更新较勤的 Compose 实践游乐场；适合抄新库用法与页面结构 |
| **Tv-Maniac** · <https://github.com/thomaskioko/tv-maniac> | 371★ · Apache-2.0 · 2026-12 | [低星] KMP 追剧/推荐 App；看媒体列表、筛选、多端数据层与主题 |

#### H. 超低星实验清单（<100★ 或 0★，仅观察，不进默认栈）

| 项目 | Star / 许可 / 最近更新 | 一句话判断 |
|---|---|---|
| **ComposePinInput** · <https://github.com/sharp-edge/ComposePinInput> | 18★ · Apache-2.0 · 2026-07 | Material 3 PIN 输入组件；验证码/口令场景小而全，自己写也不难，先观察 |
| **JetPref** · <https://github.com/patrickgold/jetpref> | 30★ · 许可待核对 · 2026-11 | 带 Compose UI 的偏好设置库；许可未识别，商用前核对，可借偏好页数据模型 |
| **ComposeShield** · <https://github.com/abdo-essam/ComposeShield> | 73★ · Apache-2.0 · 2026-12 | 保护敏感界面防截屏/录屏（FLAG_SECURE 类，KMP）；安全页、支付/密钥页可评估 |
| **system-ui-bars-tweaker** · <https://github.com/stoyan-vuchev/system-ui-bars-tweaker> | 14★ · Apache-2.0 · 2026-12 | 调整状态栏/导航栏颜色、scrim 与明暗图标；与 edge-to-edge 皮肤适配相关，代码量小可借鉴 |
| **Mekuri** · <https://github.com/AniCanon/mekuri> | 0★ · MIT · 2026-09 | SwiftUI + Compose 仿真翻页 Pager；实验项目，先观察，翻页需求优先 PageCurl |
| **compose-kotlin-agent-skills** · <https://github.com/haidrrrry/compose-kotlin-agent-skills> | 73★ · MIT · 2026-07 | Compose/Kotlin 的 AI Agent Skills（强调严格 MVI）；可与官方/高星 skills 对照，不单独作为规范来源 |

> 本轮结论：**值得优先评估**的是 Konsist（架构规则测试）、Compose Stability Analyzer（稳定性排查）、ComposablePreviewScanner（截图测试自动化）、Decompose/Voyager（CMP 导航备选）、FlexibleBottomSheet / compose-dnd / colorpicker-compose（组件实验），以及发布链路 action-gh-release / upload-google-play。其余低星/实验项按需抽取思路即可，避免为了“多”把依赖树撑大。
>
> **0.12.0 已落地**：Kover 覆盖率、Konsist 架构单测、`StyleColorPicker`（受 colorpicker-compose 启发的自研四皮肤选色器）、`StyleBottomSheet`（参考 FlexibleBottomSheet 的通用底部面板，原生四皮肤宿主）、`release.yml`（`action-gh-release`）；其余 IDE 插件/导航框架/截图扫描器仍保持「按需引入」，不绑进默认依赖。

---

## 十、许可证与第三方组件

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