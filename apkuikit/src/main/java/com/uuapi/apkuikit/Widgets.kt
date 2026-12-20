package com.uuapi.apkuikit

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.uuapi.apkuikit.theme.StatusLevel
import com.uuapi.apkuikit.theme.statusColor
import com.uuapi.apkuikit.theme.styleShapeTile

/** Semantic tone for inline notices and banners. */
enum class NoticeTone { INFO, SUCCESS, WARNING, ERROR }

/**
 * Inline notice card for contextual feedback inside a page (permission hints, degraded network,
 * sync failures). Unlike [ToastHost] it stays visible until the content changes or is dismissed.
 */
@Composable
fun ApkUiNotice(
    message: String,
    modifier: Modifier = Modifier,
    title: String? = null,
    tone: NoticeTone = NoticeTone.INFO,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
    dismissLabel: String? = null,
) {
    val scheme = MaterialTheme.colorScheme
    val accent = when (tone) {
        NoticeTone.INFO -> scheme.primary
        NoticeTone.SUCCESS -> statusColor(StatusLevel.OK)
        NoticeTone.WARNING -> statusColor(StatusLevel.WARN)
        NoticeTone.ERROR -> statusColor(StatusLevel.FAIL)
    }
    val shape = styleShapeTile(com.uuapi.apkuikit.theme.LocalApkUiStyle.current)
    val closeText = dismissLabel ?: stringResource(R.string.apkuikit_action_close)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(accent.copy(alpha = 0.10f))
            .border(1.dp, accent.copy(alpha = 0.32f), shape)
            .semantics { liveRegion = LiveRegionMode.Polite }
            .padding(start = 14.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            Modifier
                .padding(top = 5.dp)
                .size(8.dp)
                .clip(CircleShape)
                .background(accent),
        )
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            if (!title.isNullOrEmpty()) {
                ApkUiKitText(
                    text = title,
                    role = ApkUiTextRole.ActionLabel,
                    color = scheme.onSurface,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            ApkUiKitText(
                text = message,
                role = ApkUiTextRole.Note,
                color = scheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth(),
            )
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(6.dp))
                Box(
                    Modifier
                        .heightIn(min = 48.dp)
                        .clip(shape)
                        .clickable(role = Role.Button, onClick = onAction)
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    ApkUiKitText(
                        text = actionLabel,
                        role = ApkUiTextRole.ActionLabel,
                        color = accent,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
        if (onDismiss != null) {
            Box(
                Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onDismiss)
                    .clearAndSetSemantics {
                        contentDescription = closeText
                        role = Role.Button
                        onClick {
                            onDismiss()
                            true
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                ApkUiKitText(text = "×", role = ApkUiTextRole.ActionLabel, color = scheme.onSurfaceVariant)
            }
        }
    }
}

/** Small count/status badge, e.g. unread count or "NEW". */
@Composable
fun ApkUiBadge(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.error,
    contentColor: Color = MaterialTheme.colorScheme.onError,
) {
    Box(
        modifier
            .clip(CircleShape)
            .background(containerColor)
            .padding(horizontal = 7.dp, vertical = 1.dp),
        contentAlignment = Alignment.Center,
    ) {
        ApkUiKitText(
            text = text,
            role = ApkUiTextRole.Pill,
            color = contentColor,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
    }
}

/**
 * Skin-shaped determinate progress bar. [progress] is clamped to 0..1 and animates with motion
 * when enabled; pass `animate = false` for immediate updates in dense lists.
 */
@Composable
fun ApkUiLinearProgress(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 6.dp,
    color: Color = MaterialTheme.colorScheme.primary,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    indeterminate: Boolean = false,
    contentDescription: String? = null,
) {
    val safe = if (progress.isFinite()) progress.coerceIn(0f, 1f) else 0f
    val motion = motionEnabled()
    val animated by animateFloatAsState(
        targetValue = safe,
        animationSpec = tween(motionDuration(240)),
        label = "linearProgress",
    )
    val shown = if (motion) animated else safe
    val indeterminatePhase: Float = if (indeterminate) {
        if (motion) {
            rememberInfiniteTransition(label = "linearProgressIndeterminate")
                .animateFloat(
                    initialValue = 0f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 1_200, easing = LinearEasing),
                    ),
                    label = "indeterminatePhase",
                ).value
        } else {
            0.5f
        }
    } else {
        0f
    }
    Canvas(
        modifier
            .fillMaxWidth()
            .height(height)
            .semantics {
                progressBarRangeInfo = if (indeterminate) {
                    ProgressBarRangeInfo.Indeterminate
                } else {
                    ProgressBarRangeInfo(safe, 0f..1f)
                }
                if (contentDescription != null) this.contentDescription = contentDescription
            },
    ) {
        val radius = size.height / 2f
        drawRoundRect(color = containerColor, cornerRadius = CornerRadius(radius))
        if (indeterminate) {
            val barWidth = size.width * 0.35f
            val start = (size.width + barWidth) * indeterminatePhase - barWidth
            clipRect {
                drawRoundRect(
                    color = color,
                    topLeft = Offset(start, 0f),
                    size = Size(barWidth, size.height),
                    cornerRadius = CornerRadius(radius),
                )
            }
        } else if (shown > 0f) {
            drawRoundRect(
                color = color,
                size = Size(size.width * shown, size.height),
                cornerRadius = CornerRadius(radius),
            )
        }
    }
}

/**
 * Thin segmented indicator row showing progress through [count] steps; used by guides and
 * multi-step forms. [current] is clamped to the valid range.
 */
@Composable
fun ApkUiStepIndicator(
    count: Int,
    current: Int,
    modifier: Modifier = Modifier,
    activeColor: Color = MaterialTheme.colorScheme.primary,
    inactiveColor: Color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
    contentDescription: String? = null,
) {
    val safeCount = count.coerceAtLeast(1)
    val safeCurrent = current.coerceIn(0, safeCount - 1)
    // One motion lookup for every step instead of one inside the loop.
    val widthDuration = motionDuration(180)
    Row(
        modifier
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(
                    safeCurrent.toFloat(),
                    0f..safeCount.toFloat(),
                )
                if (contentDescription != null) this.contentDescription = contentDescription
            },
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(safeCount) { index ->
            val itemWidth by animateDpAsState(
                targetValue = if (index == safeCurrent) 22.dp else 10.dp,
                animationSpec = tween(widthDuration),
                label = "stepWidth$index",
            )
            Box(
                Modifier
                    .height(4.dp)
                    .width(itemWidth)
                    .clip(CircleShape)
                    .background(if (index <= safeCurrent) activeColor else inactiveColor),
            )
        }
    }
}

/** Returns the contained data for [ApkUiState.Content], otherwise null. */
val <T> ApkUiState<T>.dataOrNull: T?
    get() = (this as? ApkUiState.Content)?.data

/** True for [ApkUiState.Loading]. */
val <T> ApkUiState<T>.isLoading: Boolean
    get() = this is ApkUiState.Loading

/** True for [ApkUiState.Content] whose [ApkUiState.Content.refreshing] flag is set. */
val <T> ApkUiState<T>.isRefreshing: Boolean
    get() = this is ApkUiState.Content && refreshing

/**
 * Transforms the payload while preserving loading/empty/error/offline states and every
 * [ApkUiState.Content] flag (refreshing, loadingMore, endReached), so paging keeps working after a
 * ViewModel maps its state.
 */
fun <T, R> ApkUiState<T>.map(transform: (T) -> R): ApkUiState<R> = when (this) {
    ApkUiState.Loading -> ApkUiState.Loading
    ApkUiState.Empty -> ApkUiState.Empty
    ApkUiState.Offline -> ApkUiState.Offline
    is ApkUiState.Error -> this
    is ApkUiState.Content -> ApkUiState.Content(transform(data), refreshing, loadingMore, endReached)
}

/** Converts a nullable value into [ApkUiState.Empty] when null or [ApkUiState.Content] otherwise. */
fun <T : Any> T?.toApkUiState(): ApkUiState<T> = if (this == null) ApkUiState.Empty else ApkUiState.Content(this)
