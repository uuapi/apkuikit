package com.uuapi.uikit.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamiccolor.ColorSpec

/**
 * Appearance model for themed component skins: the skin (component language), the
 * colour mode, key seed colour, palette style, colour spec and contrast are independent axes.
 */

/** How light/dark and where the palette comes from. */
enum class ColorMode(
    val key: String,
    val label: String,
    val followsSystem: Boolean,
    val forcedDark: Boolean,
    val amoled: Boolean,
    val monet: Boolean,
) {
    SYSTEM("system", "跟随系统", followsSystem = true, forcedDark = false, amoled = false, monet = false),
    LIGHT("light", "浅色", followsSystem = false, forcedDark = false, amoled = false, monet = false),
    DARK("dark", "深色", followsSystem = false, forcedDark = true, amoled = false, monet = false),
    MONET_SYSTEM("monet_system", "壁纸取色 · 跟随系统", followsSystem = true, forcedDark = false, amoled = false, monet = true),
    MONET_LIGHT("monet_light", "壁纸取色 · 浅色", followsSystem = false, forcedDark = false, amoled = false, monet = true),
    MONET_DARK("monet_dark", "壁纸取色 · 深色", followsSystem = false, forcedDark = true, amoled = false, monet = true),
    DARK_AMOLED("dark_amoled", "AMOLED 纯黑", followsSystem = false, forcedDark = true, amoled = true, monet = false);

    companion object {
        fun from(key: String?): ColorMode = entries.firstOrNull { it.key == key } ?: MONET_SYSTEM
    }
}

/** MaterialKolor palette styles; the Material token names stay in English. */
enum class PaletteStyleOption(val key: String, val label: String, val description: String) {
    TONAL_SPOT("TonalSpot", "TonalSpot", "低饱和、柔和的配色，最接近系统默认"),
    NEUTRAL("Neutral", "Neutral", "接近灰阶，只在关键处带一点颜色"),
    VIBRANT("Vibrant", "Vibrant", "高饱和主色，强调更明显"),
    EXPRESSIVE("Expressive", "Expressive", "对比更活泼、色相更丰富"),
    RAINBOW("Rainbow", "Rainbow", "多色相组合，主次分明"),
    FRUIT_SALAD("FruitSalad", "FruitSalad", "互补色相碰撞，个性鲜明"),
    MONOCHROME("Monochrome", "Monochrome", "单一色相，极简克制"),
    FIDELITY("Fidelity", "Fidelity", "尽量保留种子色本身的色相与对比"),
    CONTENT("Content", "Content", "在种子色与内容可读性之间取平衡");

    fun toMaterialKolor(): PaletteStyle = runCatching { PaletteStyle.valueOf(key) }.getOrDefault(PaletteStyle.TonalSpot)

    /** Spec 2025 is only defined for four styles; the rest fall back to 2021. */
    val supportsSpec2025: Boolean
        get() = this == TONAL_SPOT || this == NEUTRAL || this == VIBRANT || this == EXPRESSIVE

    companion object {
        fun from(key: String?): PaletteStyleOption = entries.firstOrNull { it.key == key } ?: TONAL_SPOT
    }
}

/** Material colour specification version used to derive the scheme from the seed. */
enum class ColorSpecOption(val key: String, val label: String, val description: String) {
    SPEC_2021("SPEC_2021", "MD3 2021", "经典 Material Design 3（2021）色彩规范"),
    SPEC_2025("SPEC_2025", "M3e 2025", "Material 3 Expressive（2025）色彩规范（仅 TonalSpot / Neutral / Vibrant / Expressive 支持）");

    fun toMaterialKolor(): ColorSpec.SpecVersion =
        runCatching { ColorSpec.SpecVersion.valueOf(key) }.getOrDefault(ColorSpec.SpecVersion.SPEC_2025)

    companion object {
        fun from(key: String?): ColorSpecOption = entries.firstOrNull { it.key == key } ?: SPEC_2025
    }
}

/** Contrast level passed to the palette generator. */
enum class ContrastOption(val key: String, val label: String, val level: Double) {
    STANDARD("STANDARD", "Standard", 0.0),
    MEDIUM("MEDIUM", "Medium", 0.5),
    HIGH("HIGH", "High", 1.0);

    companion object {
        fun from(key: String?): ContrastOption = entries.firstOrNull { it.key == key } ?: STANDARD
    }
}

/** A seed colour swatch (the 15 Material key colours). */
data class KeyColor(val argb: Int, val label: String) {
    val color: Color get() = Color(argb)
}

object KeyColors {
    val all: List<KeyColor> = listOf(
        KeyColor(0xFFF44336.toInt(), "红"),
        KeyColor(0xFFE91E63.toInt(), "粉"),
        KeyColor(0xFF9C27B0.toInt(), "紫"),
        KeyColor(0xFF673AB7.toInt(), "深紫"),
        KeyColor(0xFF3F51B5.toInt(), "靛蓝"),
        KeyColor(0xFF2196F3.toInt(), "蓝"),
        KeyColor(0xFF00BCD4.toInt(), "青"),
        KeyColor(0xFF009688.toInt(), "蓝绿"),
        KeyColor(0xFF4FAF50.toInt(), "绿"),
        KeyColor(0xFFFFEB3B.toInt(), "黄"),
        KeyColor(0xFFFFC107.toInt(), "琥珀"),
        KeyColor(0xFFFF9800.toInt(), "橙"),
        KeyColor(0xFF795548.toInt(), "棕"),
        KeyColor(0xFF607D8F.toInt(), "蓝灰"),
        KeyColor(0xFFFF9CA8.toInt(), "樱花"),
    )
    const val DEFAULT_SEED: Int = 0xFF4338CA.toInt()
}

@Immutable
data class AppearanceSettings(
    val uiStyle: UiStyle = UiStyle.COUI,
    val colorMode: ColorMode = ColorMode.MONET_SYSTEM,
    val keyColor: Int = KeyColors.DEFAULT_SEED,
    val paletteStyle: PaletteStyleOption = PaletteStyleOption.TONAL_SPOT,
    val colorSpec: ColorSpecOption = ColorSpecOption.SPEC_2025,
    val contrast: ContrastOption = ContrastOption.STANDARD,
)
