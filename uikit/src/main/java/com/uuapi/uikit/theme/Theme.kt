package com.uuapi.uikit.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.itos.coui.theme.LocalCouiDarkTheme
import com.materialkolor.dynamiccolor.ColorSpec
import com.materialkolor.rememberDynamicColorScheme
import top.yukonga.miuix.kmp.theme.Colors as MiuixColors
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.darkColorScheme as miuixDarkColorScheme
import top.yukonga.miuix.kmp.theme.lightColorScheme as miuixLightColorScheme
import ui.feice.mochi.icons.MochiLucide
import ui.feice.mochi.ios.iosMaterials
import ui.feice.mochi.nothing.MochiNothingTheme
import ui.feice.mochi.nothing.nothingColorScheme
import ui.feice.mochi.theme.MochiColorScheme
import ui.feice.mochi.theme.MochiTheme
import ui.feice.mochi.theme.ProvideMochiIcons

/**
 * Dynamic palette pipeline: a seed colour (wallpaper primary in Monet modes, the chosen key
 * colour otherwise) is fed to MaterialKolor with the selected palette style, colour spec and
 * contrast level. The error family is pinned to the standard semantic reds, and pure-black mode
 * flattens the neutral surfaces.
 */
@Composable
private fun rememberAppColorScheme(appearance: AppearanceSettings, dark: Boolean): ColorScheme {
    val context = LocalContext.current
    val mode = appearance.colorMode
    val style = appearance.paletteStyle.toMaterialKolor()
    val requestedSpec = appearance.colorSpec.toMaterialKolor()
    val spec = if (requestedSpec == ColorSpec.SpecVersion.SPEC_2025 && !appearance.paletteStyle.supportsSpec2025) {
        ColorSpec.SpecVersion.SPEC_2021
    } else {
        requestedSpec
    }
    val seed = if (mode.monet) {
        val dynamic = if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        dynamic.primary
    } else {
        Color(appearance.keyColor)
    }
    val scheme = rememberDynamicColorScheme(
        seedColor = seed,
        isDark = dark,
        isAmoled = false,
        style = style,
        specVersion = spec,
        contrastLevel = appearance.contrast.level,
    )
    return scheme.withSemanticError(dark).amoledBackground(mode.amoled && dark)
}

/** Pins the error family to the fixed Material 3 error palette so failures stay recognisable. */
private fun ColorScheme.withSemanticError(isDark: Boolean): ColorScheme {
    val semantic = if (isDark) darkColorScheme() else lightColorScheme()
    return copy(
        error = semantic.error,
        onError = semantic.onError,
        errorContainer = semantic.errorContainer,
        onErrorContainer = semantic.onErrorContainer,
    )
}

/** Pure-black surfaces for AMOLED panels. */
private fun ColorScheme.amoledBackground(amoled: Boolean): ColorScheme =
    if (!amoled) this
    else copy(
        background = Color.Black,
        surface = Color.Black,
        surfaceDim = Color.Black,
        surfaceContainerLowest = Color.Black,
        surfaceContainerLow = Color.Black,
        surfaceContainer = Color(0xFF020202),
        surfaceVariant = Color(0xFF080808),
        surfaceContainerHigh = Color(0xFF080808),
        surfaceContainerHighest = Color(0xFF0C0C0C),
        surfaceBright = Color(0xFF101010),
    )

/**
 * Maps the MaterialKolor scheme onto Miuix's own colour tokens so real Miuix components
 * (Switch, Button, Card, BasicComponent…) follow the same seed colour and light/dark decision
 * as the rest of the kit under the MIUIX skin.
 */
private fun ColorScheme.toMiuixColors(dark: Boolean): MiuixColors {
    val base = if (dark) miuixDarkColorScheme() else miuixLightColorScheme()
    return base.copy(
        primary = primary,
        onPrimary = onPrimary,
        primaryVariant = primaryContainer,
        onPrimaryVariant = onPrimaryContainer,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        disabledPrimary = primary.copy(alpha = 0.38f),
        disabledOnPrimary = onPrimary.copy(alpha = 0.60f),
        disabledPrimaryButton = primary.copy(alpha = 0.38f),
        disabledOnPrimaryButton = onPrimary.copy(alpha = 0.60f),
        disabledPrimarySlider = primary.copy(alpha = 0.38f),
        secondary = secondary,
        onSecondary = onSecondary,
        secondaryVariant = secondaryContainer,
        onSecondaryVariant = onSecondaryContainer,
        secondaryContainer = secondaryContainer,
        onSecondaryContainer = onSecondaryContainer,
        secondaryContainerVariant = secondaryContainer,
        onSecondaryContainerVariant = onSecondaryContainer,
        disabledSecondary = secondary.copy(alpha = 0.38f),
        disabledOnSecondary = onSecondary.copy(alpha = 0.60f),
        disabledSecondaryVariant = secondaryContainer.copy(alpha = 0.50f),
        disabledOnSecondaryVariant = onSecondaryContainer.copy(alpha = 0.60f),
        tertiaryContainer = tertiaryContainer,
        onTertiaryContainer = onTertiaryContainer,
        tertiaryContainerVariant = tertiaryContainer,
        error = error,
        onError = onError,
        errorContainer = errorContainer,
        onErrorContainer = onErrorContainer,
        background = surface,
        onBackground = onSurface,
        onBackgroundVariant = onSurfaceVariant,
        surface = surfaceContainer,
        onSurface = onSurface,
        surfaceVariant = surfaceBright,
        onSurfaceSecondary = onSurface,
        onSurfaceVariantSummary = onSurfaceVariant,
        onSurfaceVariantActions = onSurfaceVariant,
        disabledOnSurface = onSurface.copy(alpha = 0.38f),
        surfaceContainer = surfaceContainer,
        onSurfaceContainer = onSurface,
        onSurfaceContainerVariant = onSurfaceVariant,
        surfaceContainerHigh = surfaceContainerHigh,
        onSurfaceContainerHigh = onSurfaceVariant,
        surfaceContainerHighest = surfaceContainerHighest,
        onSurfaceContainerHighest = onSurface,
        outline = outlineVariant,
        dividerLine = outlineVariant,
        sliderKeyPoint = primary.copy(alpha = 0.30f),
        sliderKeyPointForeground = primary,
        sliderBackground = onSurface.copy(alpha = 0.06f),
    )
}

/** Maps the shared MaterialKolor scheme onto Mochi's full MD3 colour roles. */
private fun ColorScheme.toMochiColors(dark: Boolean): MochiColorScheme = MochiColorScheme(
    isDark = dark,
    primary = primary,
    onPrimary = onPrimary,
    primaryContainer = primaryContainer,
    onPrimaryContainer = onPrimaryContainer,
    inversePrimary = inversePrimary,
    secondary = secondary,
    onSecondary = onSecondary,
    secondaryContainer = secondaryContainer,
    onSecondaryContainer = onSecondaryContainer,
    tertiary = tertiary,
    onTertiary = onTertiary,
    tertiaryContainer = tertiaryContainer,
    onTertiaryContainer = onTertiaryContainer,
    background = background,
    onBackground = onBackground,
    surface = surface,
    onSurface = onSurface,
    surfaceVariant = surfaceVariant,
    onSurfaceVariant = onSurfaceVariant,
    surfaceTint = primary,
    inverseSurface = inverseSurface,
    inverseOnSurface = inverseOnSurface,
    error = error,
    onError = onError,
    errorContainer = errorContainer,
    onErrorContainer = onErrorContainer,
    outline = outline,
    outlineVariant = outlineVariant,
    scrim = scrim,
    shadow = Color.Black,
    surfaceBright = surfaceBright,
    surfaceDim = surfaceDim,
    surfaceContainerLowest = surfaceContainerLowest,
    surfaceContainerLow = surfaceContainerLow,
    surfaceContainer = surfaceContainer,
    surfaceContainerHigh = surfaceContainerHigh,
    surfaceContainerHighest = surfaceContainerHighest,
)

/** Maps the Nothing OS palette onto Material tokens so shared chrome follows the same colours. */
internal fun MochiColorScheme.toMaterialScheme(): ColorScheme {
    val base = if (isDark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        inversePrimary = inversePrimary,
        // Material 3 fixed roles also need to follow the Nothing palette; otherwise components
        // using them (carousel, tooltips, chips, etc.) fall back to the baseline purple family.
        primaryFixed = primaryContainer,
        primaryFixedDim = primaryContainer,
        onPrimaryFixed = onPrimaryContainer,
        onPrimaryFixedVariant = onPrimaryContainer,
        secondary = secondary,
        onSecondary = onSecondary,
        secondaryContainer = secondaryContainer,
        onSecondaryContainer = onSecondaryContainer,
        secondaryFixed = secondaryContainer,
        secondaryFixedDim = secondaryContainer,
        onSecondaryFixed = onSecondaryContainer,
        onSecondaryFixedVariant = onSecondaryContainer,
        tertiary = tertiary,
        onTertiary = onTertiary,
        tertiaryContainer = tertiaryContainer,
        onTertiaryContainer = onTertiaryContainer,
        tertiaryFixed = tertiaryContainer,
        tertiaryFixedDim = tertiaryContainer,
        onTertiaryFixed = onTertiaryContainer,
        onTertiaryFixedVariant = onTertiaryContainer,
        background = background,
        onBackground = onBackground,
        surface = surface,
        onSurface = onSurface,
        surfaceVariant = surfaceVariant,
        onSurfaceVariant = onSurfaceVariant,
        surfaceTint = surfaceTint,
        inverseSurface = inverseSurface,
        inverseOnSurface = inverseOnSurface,
        error = error,
        onError = onError,
        errorContainer = errorContainer,
        onErrorContainer = onErrorContainer,
        outline = outline,
        outlineVariant = outlineVariant,
        scrim = scrim,
        surfaceBright = surfaceBright,
        surfaceDim = surfaceDim,
        surfaceContainerLowest = surfaceContainerLowest,
        surfaceContainerLow = surfaceContainerLow,
        surfaceContainer = surfaceContainer,
        surfaceContainerHigh = surfaceContainerHigh,
        surfaceContainerHighest = surfaceContainerHighest,
    )
}

/**
 * The theme entry point. Call [com.uuapi.uikit.UiKit.initialize] once in
 * `Application.onCreate()`, then wrap the Compose tree in this theme.
 *
 * Under the MIUIX skin the tree is wrapped in a real MiuixTheme with mapped colours; under
 * MOCHI it is wrapped in MochiTheme with MD3-Expressive colours and iOS liquid-glass materials;
 * under NOTHING it uses Mochi's real Nothing Os theme and palette.
 */
@Composable
fun UiKitTheme(
    appearance: AppearanceSettings = AppearanceSettings(),
    darkTheme: Boolean? = null,
    statusLight: StatusColors = DefaultStatusLight,
    statusDark: StatusColors = DefaultStatusDark,
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    val mode = appearance.colorMode
    val dark = darkTheme ?: when {
        mode.followsSystem -> systemDark
        else -> mode.forcedDark
    }
    val baseScheme = rememberAppColorScheme(appearance, dark)
    val nothingColors = remember(dark) { nothingColorScheme(dark) }
    val colorScheme = if (appearance.uiStyle == UiStyle.NOTHING) {
        remember(nothingColors) { nothingColors.toMaterialScheme() }
    } else {
        baseScheme
    }
    val miuixColors = remember(baseScheme, dark) { baseScheme.toMiuixColors(dark) }
    val mochiColors = remember(baseScheme, dark) { baseScheme.toMochiColors(dark) }
    val mochiMaterials = remember { iosMaterials(glass = true, blur = true) }
    // Move the caller's content between skin wrappers without resetting its rememberSaveable
    // state (selected tab, dialogs, scroll positions) when the user switches skins.
    val latestContent = rememberUpdatedState(content)
    val themedContent = remember { movableContentOf { latestContent.value() } }
    CompositionLocalProvider(
        LocalUiStyle provides appearance.uiStyle,
        LocalStatusColors provides if (dark) statusDark else statusLight,
        LocalAppDark provides dark,
        // COUI-Kit's M3 adapter follows MaterialTheme colours; convey the app's own dark/light
        // decision so COUI components tint correctly without wrapping the tree in CouiTheme.
        LocalCouiDarkTheme provides dark,
    ) {
        MaterialTheme(colorScheme = colorScheme, shapes = Shapes()) {
            // MaterialTheme alone does not publish LocalContentColor (Surface normally does), so
            // text without an explicit color would fall back to black even in dark themes.
            CompositionLocalProvider(LocalContentColor provides colorScheme.onBackground) {
                when (appearance.uiStyle) {
                    UiStyle.MIUIX -> MiuixTheme(colors = miuixColors, content = themedContent)
                    UiStyle.MOCHI -> ProvideMochiIcons(MochiLucide.Provider) {
                        MochiTheme(
                            colors = mochiColors,
                            materials = mochiMaterials,
                            content = themedContent,
                        )
                    }
                    UiStyle.NOTHING -> ProvideMochiIcons(MochiLucide.Provider) {
                        MochiNothingTheme(isDark = dark, content = themedContent)
                    }
                    else -> themedContent()
                }
            }
        }
    }
}
