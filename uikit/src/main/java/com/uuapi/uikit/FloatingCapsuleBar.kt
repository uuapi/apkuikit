package com.uuapi.uikit

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.unit.sp
import io.github.fletchmckee.liquid.LiquidState
import com.uuapi.uikit.theme.folkPressScale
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
 * A sliding secondaryContainer indicator tracks the selected destination.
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
    val animatedIndex by animateFloatAsState(
        targetValue = safeIndex.toFloat(),
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "floatingBarIndex",
    )
    val indicatorScale by animateFloatAsState(
        targetValue = if (frosted) 1.06f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "floatingBarScale",
    )
    val barWidth = itemSize * items.size + itemSpacing * (items.size - 1) + containerPadding * 2
    Box(
        modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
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
            val itemSizePx = with(density) { itemSize.toPx() }
            val spacingPx = with(density) { itemSpacing.toPx() }
            Box(
                Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = containerPadding)
                    .offset {
                        IntOffset(
                            ((((itemSizePx + spacingPx) * animatedIndex) + with(density) { 2.dp.toPx() }) * direction).roundToInt(),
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
                            Text(
                                item.label,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, lineHeight = 12.sp),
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
