package com.uuapi.apkuikit

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.fletchmckee.liquid.LiquidState
import com.uuapi.apkuikit.motionEnabled
import com.uuapi.apkuikit.theme.folkPressScale
import kotlin.math.roundToInt

/** One destination in [FloatingCapsuleBar]. */
data class FloatingNavItem(
    val icon: Int,
    val label: String,
    val selectedIcon: Int = icon,
    val badge: Int = 0,
)

/**
 * A floating navigation capsule: a clean opaque 72dp pill by default, or a frosted glass
 * panel once [frosted] is true (pass a Liquid state to enable real-time blur on Android 13+).
 * A sliding secondaryContainer indicator tracks the selected destination. An out-of-range
 * [selectedIndex] is clamped instead of throwing, and every animation is skipped when the global
 * motion switch is off.
 */
@Composable
fun FloatingCapsuleBar(
    items: List<FloatingNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    frosted: Boolean = false,
    liquidState: LiquidState? = null,
) {
    if (items.isEmpty()) return
    val itemSize = 56.dp
    val itemSpacing = 4.dp
    val containerPadding = 7.dp
    val barHeight = 72.dp
    val density = LocalDensity.current
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val direction = if (rtl) -1f else 1f
    val safeIndex = selectedIndex.coerceIn(0, items.lastIndex)
    val motion = motionEnabled()
    val animatedIndex by animateFloatAsState(
        targetValue = safeIndex.toFloat(),
        animationSpec = if (motion) {
            spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
        } else {
            snap()
        },
        label = "floatingBarIndex",
    )
    val indicatorScale by animateFloatAsState(
        targetValue = if (frosted) 1.06f else 1f,
        animationSpec = if (motion) {
            spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
        } else {
            snap()
        },
        label = "floatingBarScale",
    )
    val contentWidth = itemSize * items.size + itemSpacing * (items.size - 1) + containerPadding * 2
    Box(
        modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            val maxBarWidth = maxWidth
            val barWidth = minOf(contentWidth, maxBarWidth)
            val scrollable = contentWidth > maxBarWidth
            val scrollState = rememberScrollState()
            val contentWidthPx = with(density) { contentWidth.toPx() }
            val viewportPx = with(density) { barWidth.toPx() }
            val itemStepPx = with(density) { (itemSize + itemSpacing).toPx() }
            val itemSizePx = with(density) { itemSize.toPx() }
            val containerPaddingPx = with(density) { containerPadding.toPx() }
            // On narrow screens with many destinations the capsule keeps 56dp touch targets and
            // scrolls horizontally; keep the selected destination visible as it changes.
            LaunchedEffect(safeIndex, scrollable, viewportPx, contentWidthPx, motion) {
                if (scrollable) {
                    val maxScroll = (contentWidthPx - viewportPx).coerceAtLeast(0f).toInt()
                    val itemStart = containerPaddingPx + itemStepPx * safeIndex
                    val target = (itemStart - (viewportPx - itemSizePx) / 2f).toInt().coerceIn(0, maxScroll)
                    if (motion) scrollState.animateScrollTo(target) else scrollState.scrollTo(target)
                } else if (scrollState.value != 0) {
                    scrollState.scrollTo(0)
                }
            }
            val barModifier = if (frosted) {
                Modifier.glassEffect(shape = CircleShape, liquidState = liquidState)
            } else {
                Modifier.clip(CircleShape).background(MaterialTheme.colorScheme.surfaceContainerHigh)
            }
            Box(
                Modifier
                    .width(barWidth)
                    .height(barHeight)
                    .then(barModifier),
            ) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .horizontalScroll(scrollState, enabled = scrollable),
                ) {
                    Box(Modifier.width(contentWidth).height(barHeight)) {
                        Box(
                            Modifier
                                .align(Alignment.CenterStart)
                                .padding(start = containerPadding)
                                .offset {
                                    IntOffset(
                                        ((((itemStepPx) * animatedIndex) + with(density) { 2.dp.toPx() }) * direction).roundToInt(),
                                        0,
                                    )
                                }
                                .width(itemSize - 4.dp)
                                .height(itemSize - 4.dp)
                                .graphicsLayer {
                                    scaleX = indicatorScale
                                    scaleY = indicatorScale
                                }
                                .background(MaterialTheme.colorScheme.secondaryContainer, CircleShape),
                        )
                        Row(
                            Modifier
                                .fillMaxSize()
                                .padding(horizontal = containerPadding),
                            horizontalArrangement = Arrangement.spacedBy(itemSpacing),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            items.forEachIndexed { index, item ->
                                val selected = index == safeIndex
                                val tint = if (selected) {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                                val interaction = remember(index) { MutableInteractionSource() }
                                val haptic = LocalHapticFeedback.current
                                val icon = if (selected) item.selectedIcon else item.icon
                                Box(
                                    Modifier
                                        .size(itemSize)
                                        .clip(CircleShape)
                                        .semantics {
                                            role = Role.Tab
                                            this.selected = selected
                                        }
                                        .folkPressScale(interaction, enabled = !selected)
                                        .clickable(
                                            interactionSource = interaction,
                                            indication = null,
                                        ) {
                                            if (!selected) {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onSelect(index)
                                            }
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(1.dp),
                                    ) {
                                        if (item.badge > 0) {
                                            BadgedBox(badge = { Badge { Text(item.badge.toString()) } }) {
                                                StyleIcon(
                                                    icon = icon,
                                                    contentDescription = null,
                                                    tint = tint,
                                                    modifier = Modifier.size(22.dp),
                                                )
                                            }
                                        } else {
                                            StyleIcon(
                                                icon = icon,
                                                contentDescription = null,
                                                tint = tint,
                                                modifier = Modifier.size(22.dp),
                                            )
                                        }
                                        ApkUiKitText(
                                            text = item.label,
                                            role = ApkUiTextRole.NavLabel,
                                            color = tint,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
