package com.uuapi.uikit.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.annotation.StringRes
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.itos.coui.shape.CouiShape
import com.uuapi.uikit.R

/**
 * Five selectable design languages drawn on top of one palette engine:
 *  - COUI     : ColorOS — real COUI-Kit components (continuous corners, expressive motion).
 *  - MIUIX    : Xiaomi HyperOS — real Miuix components (squircle cards, spring controls).
 *  - MOCHI    : iOS 26-inspired liquid glass + MD3 Expressive motion, backed by Mochi Compose.
 *  - NOTHING   : Nothing OS monochrome / red-accent appearance from Mochi's Nothing module.
 *  - MATERIAL : stock Material 3 look.
 */
enum class UiStyle(val key: String, val label: String, val description: String) {
    COUI("coui", "COUI", "COUI-Kit 真库：连续圆角、凝光玻璃、弹性动效（ColorOS 风格）"),
    MIUIX("miuix", "MIUIX", "Miuix 真库：小米 HyperOS 圆角卡片与弹性控件"),
    MOCHI("mochi", "Mochi", "Mochi Compose：iOS 26 液态玻璃材质 + Expressive 动效"),
    NOTHING("nothing", "Nothing", "Mochi Nothing 外观：Nothing OS 点阵、黑白与红色强调"),
    MATERIAL("material", "Material", "系统原生 Material 3 组件与外观");

    @get:StringRes
    val descriptionRes: Int
        get() = when (this) {
            COUI -> R.string.uikit_style_coui_desc
            MIUIX -> R.string.uikit_style_miuix_desc
            MOCHI -> R.string.uikit_style_mochi_desc
            NOTHING -> R.string.uikit_style_nothing_desc
            MATERIAL -> R.string.uikit_style_material_desc
        }

    companion object {
        fun from(key: String?): UiStyle = entries.firstOrNull { it.key == key } ?: COUI
    }
}

val LocalUiStyle = compositionLocalOf { UiStyle.COUI }

/** COUI shapes come straight from COUI-Kit's continuous-curvature rounded rectangle. */
object CuiShapes {
    val xs: Shape = CouiShape(12.dp)
    val sm: Shape = CouiShape(16.dp)
    val md: Shape = CouiShape(20.dp)
    val lg: Shape = CouiShape(24.dp)
    val xl: Shape = CouiShape(30.dp)
    val pill: Shape = RoundedCornerShape(50)
}

/** Miuix shapes: conventional, slightly tighter radii. */
object MiuixShapes {
    val xs: Shape = RoundedCornerShape(8.dp)
    val sm: Shape = RoundedCornerShape(12.dp)
    val md: Shape = RoundedCornerShape(16.dp)
    val lg: Shape = RoundedCornerShape(20.dp)
    val xl: Shape = RoundedCornerShape(24.dp)
    val pill: Shape = RoundedCornerShape(50)
}

private data class SurfaceSpec(
    val shape: Shape,
    val glowStrength: Float,
    val borderAlpha: Float,
    val pressScale: Float,
    val pressLight: Float,
)

@Composable
private fun surfaceSpec(base: Shape, style: UiStyle, dark: Boolean): SurfaceSpec = when (style) {
    UiStyle.COUI -> SurfaceSpec(
        shape = base,
        glowStrength = if (dark) 0.10f else 0.32f,
        borderAlpha = if (dark) 0.10f else 0.70f,
        pressScale = 0.972f,
        pressLight = 0.16f,
    )
    UiStyle.MIUIX -> SurfaceSpec(
        shape = base,
        glowStrength = if (dark) 0.05f else 0.12f,
        borderAlpha = if (dark) 0.06f else 0.28f,
        pressScale = 0.982f,
        pressLight = 0.09f,
    )
    UiStyle.MOCHI -> SurfaceSpec(
        shape = base,
        glowStrength = if (dark) 0.04f else 0.10f,
        borderAlpha = if (dark) 0.08f else 0.24f,
        pressScale = 0.975f,
        pressLight = 0.08f,
    )
    UiStyle.NOTHING -> SurfaceSpec(
        shape = base,
        glowStrength = 0f,
        borderAlpha = if (dark) 0.18f else 0.32f,
        pressScale = 0.975f,
        pressLight = 0f,
    )
    UiStyle.MATERIAL -> SurfaceSpec(
        shape = base,
        glowStrength = 0f,
        borderAlpha = 0f,
        pressScale = 1f,
        pressLight = 0f,
    )
}

@Composable
fun styleShapeLg(style: UiStyle): Shape = when (style) {
    UiStyle.COUI -> CuiShapes.lg
    UiStyle.MIUIX -> MiuixShapes.lg
    UiStyle.MOCHI, UiStyle.NOTHING -> RoundedCornerShape(26.dp)
    UiStyle.MATERIAL -> RoundedCornerShape(16.dp)
}

@Composable
fun styleDialogShape(style: UiStyle): Shape = when (style) {
    UiStyle.COUI -> CuiShapes.xl
    UiStyle.MIUIX -> RoundedCornerShape(24.dp)
    UiStyle.MOCHI, UiStyle.NOTHING -> RoundedCornerShape(28.dp)
    UiStyle.MATERIAL -> RoundedCornerShape(28.dp)
}

@Composable
fun styleShapeTile(style: UiStyle): Shape = when (style) {
    UiStyle.COUI -> CuiShapes.md
    UiStyle.MIUIX -> MiuixShapes.md
    UiStyle.MOCHI, UiStyle.NOTHING -> RoundedCornerShape(20.dp)
    UiStyle.MATERIAL -> RoundedCornerShape(16.dp)
}

/**
 * Style-aware surface: tinted fill plus a top-down 凝光 highlight and a hairline light edge.
 * On MATERIAL it degrades to a plain rounded surface.
 */
@Composable
fun Modifier.styleSurface(
    shape: Shape,
    containerColor: Color,
    dark: Boolean = LocalAppDark.current,
    style: UiStyle = LocalUiStyle.current,
): Modifier = composed {
    val spec = surfaceSpec(shape, style, dark)
    val edge = Color.White.copy(alpha = spec.borderAlpha)
    val hiTop = Color.White.copy(alpha = spec.glowStrength)
    this
        .clip(spec.shape)
        .background(containerColor)
        .then(
            if (spec.glowStrength > 0f) Modifier.drawWithContent {
                drawContent()
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(hiTop, Color.Transparent),
                        startY = 0f,
                        endY = size.height * 0.9f,
                    ),
                )
            } else Modifier
        )
        .then(if (spec.borderAlpha > 0f) Modifier.border(0.5.dp, edge, spec.shape) else Modifier)
}

/** Style-aware press feedback: scale-down plus a radial press light, tuned per style. */
@Composable
fun Modifier.stylePress(
    source: InteractionSource,
    shape: Shape,
    dark: Boolean = LocalAppDark.current,
    style: UiStyle = LocalUiStyle.current,
): Modifier = composed {
    val spec = surfaceSpec(shape, style, dark)
    val pressed by source.collectIsPressedAsState()
    val targetScale = if (pressed) spec.pressScale else 1f
    val s by animateFloatAsState(
        targetValue = if (spec.pressScale == 1f) 1f else targetScale,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "stylePressScale",
    )
    val glow by animateFloatAsState(
        targetValue = if (pressed) spec.pressLight else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "stylePressGlow",
    )
    this
        .graphicsLayer { scaleX = s; scaleY = s }
        .clip(spec.shape)
        .drawWithContent {
            drawContent()
            if (glow > 0.001f) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White, Color.Transparent),
                        center = Offset(size.width / 2f, size.height / 2f),
                        radius = maxOf(size.width, size.height) * 0.7f,
                    ),
                    alpha = glow,
                )
            }
        }
}

/**
 * `folkPressScale`: quick squeeze on press, springy release. Used by list rows and
 * tiles outside the COUI skin so every clickable surface gives the same restrained feedback
 * instead of a full-area ripple.
 */
@Composable
fun Modifier.folkPressScale(
    source: InteractionSource,
    enabled: Boolean = true,
): Modifier = composed {
    val pressed by source.collectIsPressedAsState()
    val s by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.97f else 1f,
        animationSpec = if (pressed && enabled) {
            tween(durationMillis = 80)
        } else {
            spring(dampingRatio = 0.7f, stiffness = 700f)
        },
        label = "folkPressScale",
    )
    graphicsLayer { scaleX = s; scaleY = s }
}

@Composable
fun styleAnimatedColor(target: Color): State<Color> = animateColorAsState(
    targetValue = target,
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
    label = "styleColor",
)
