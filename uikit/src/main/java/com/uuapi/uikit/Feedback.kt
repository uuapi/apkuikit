package com.uuapi.uikit

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.uuapi.uikit.theme.LocalUiStyle
import com.uuapi.uikit.theme.StatusLevel
import com.uuapi.uikit.theme.statusColor
import com.uuapi.uikit.theme.styleDialogShape
import com.uuapi.uikit.theme.styleShapeTile
import kotlinx.coroutines.delay

/** Semantic tone used by in-app toasts. */
enum class ToastTone { INFO, SUCCESS, WARNING, ERROR }

/** One queued toast. [id] lets the host dismiss only the toast it was displaying. */
@Immutable
data class ToastData(
    val id: Long,
    val message: String,
    val tone: ToastTone = ToastTone.INFO,
    val actionLabel: String? = null,
    val onAction: (() -> Unit)? = null,
    val durationMillis: Long = 2800L,
)

/**
 * Queue-based state for [ToastHost]. Call [show] from events; messages are displayed one at a
 * time and never overlap with each other.
 */
@Stable
class ToastHostState {
    var current by mutableStateOf<ToastData?>(null)
        private set

    private val queue = ArrayDeque<ToastData>()
    private var nextId = 0L

    fun show(
        message: String,
        tone: ToastTone = ToastTone.INFO,
        actionLabel: String? = null,
        onAction: (() -> Unit)? = null,
        durationMillis: Long = 2800L,
    ) {
        if (message.isBlank()) return
        val item = ToastData(
            id = ++nextId,
            message = message,
            tone = tone,
            actionLabel = actionLabel,
            onAction = onAction,
            durationMillis = durationMillis.coerceAtLeast(800L),
        )
        if (current == null) current = item else queue.addLast(item)
    }

    /** Dismisses the current toast (optionally only if [id] matches), then shows the next one. */
    fun dismiss(id: Long? = null) {
        val shown = current ?: return
        if (id != null && shown.id != id) return
        current = queue.removeFirstOrNull()
    }

    /** Drops everything, e.g. when leaving the screen that owns the host. */
    fun clear() {
        queue.clear()
        current = null
    }

    val hasPending: Boolean
        get() = current != null || queue.isNotEmpty()
}

@Composable
fun rememberToastHostState(): ToastHostState = remember { ToastHostState() }

/**
 * Bottom-anchored toast overlay. Place it once at the root (inside a Box aligned to bottom);
 * it only occupies space while a toast is visible.
 */
@Composable
fun ToastHost(
    state: ToastHostState,
    modifier: Modifier = Modifier,
    bottomPadding: Dp = 96.dp,
) {
    val visible = state.current
    LaunchedEffect(visible?.id) {
        val data = visible ?: return@LaunchedEffect
        delay(data.durationMillis)
        state.dismiss(data.id)
    }
    val animate = motionEnabled()
    AnimatedContent(
        targetState = visible,
        modifier = modifier.fillMaxWidth().padding(bottom = bottomPadding),
        transitionSpec = {
            if (!animate) {
                fadeIn(tween(0)) togetherWith fadeOut(tween(0))
            } else {
                (slideInVertically(spring(dampingRatio = 0.72f, stiffness = 480f)) { it / 2 } + fadeIn(tween(140))) togetherWith
                    (slideOutVertically(tween(180)) { it / 3 } + fadeOut(tween(140))) using SizeTransform(clip = false)
            }
        },
        contentAlignment = Alignment.BottomCenter,
        label = "toastHost",
    ) { data ->
        if (data != null) ToastCard(data = data, onAction = {
            data.onAction?.invoke()
            state.dismiss(data.id)
        })
    }
}

@Composable
private fun ToastCard(data: ToastData, onAction: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val dotColor = when (data.tone) {
        ToastTone.INFO -> scheme.inversePrimary
        ToastTone.SUCCESS -> statusColor(StatusLevel.OK)
        ToastTone.WARNING -> statusColor(StatusLevel.WARN)
        ToastTone.ERROR -> statusColor(StatusLevel.FAIL)
    }
    val shape = RoundedCornerShape(50)
    Row(
        modifier = Modifier
            .padding(horizontal = 20.dp)
            .widthIn(max = 520.dp)
            .clip(shape)
            .background(scheme.inverseSurface)
            .semantics(mergeDescendants = true) {
                liveRegion = LiveRegionMode.Polite
            }
            .padding(start = 16.dp, end = if (data.actionLabel != null) 8.dp else 18.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(dotColor))
        Spacer(Modifier.width(10.dp))
        UiKitText(
            text = data.message,
            role = UiTextRole.Note,
            color = scheme.inverseOnSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
        )
        if (data.actionLabel != null) {
            Spacer(Modifier.width(6.dp))
            Box(
                Modifier
                    .clip(shape)
                    .clickable(role = androidx.compose.ui.semantics.Role.Button, onClick = onAction)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                UiKitText(
                    text = data.actionLabel,
                    role = UiTextRole.ActionLabel,
                    color = scheme.inversePrimary,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
            }
        }
    }
}

/**
 * Style-aware confirmation dialog for destructive or irreversible actions. The dialog is built
 * on the same shape/typography tokens as the rest of UiKit and uses [StyleButton] for secondary
 * actions and an error-coloured capsule for destructive confirmation.
 */
@Composable
fun ConfirmDialog(
    visible: Boolean,
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    confirmLabel: String = "确定",
    dismissLabel: String = "取消",
    destructive: Boolean = false,
    dismissOnOutside: Boolean = true,
) {
    if (!visible) return
    val style = LocalUiStyle.current
    val scheme = MaterialTheme.colorScheme
    val shape = styleDialogShape(style)
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnClickOutside = dismissOnOutside,
            dismissOnBackPress = true,
        ),
    ) {
        Box(
            Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                modifier = modifier.widthIn(max = 440.dp),
                shape = shape,
                color = scheme.surfaceContainerHigh,
                tonalElevation = 0.dp,
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 16.dp),
                ) {
                    UiKitText(
                        text = title,
                        role = UiTextRole.SheetTitle,
                        color = scheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.height(10.dp))
                    UiKitText(
                        text = message,
                        role = UiTextRole.Note,
                        color = scheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(20.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StyleButton(text = dismissLabel, onClick = onDismiss, primary = false)
                        if (destructive) {
                            val capsule = RoundedCornerShape(50)
                            Box(
                                Modifier
                                    .height(40.dp)
                                    .clip(capsule)
                                    .background(scheme.errorContainer)
                                    .clickable(
                                        role = androidx.compose.ui.semantics.Role.Button,
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        onClick = onConfirm,
                                    )
                                    .padding(horizontal = 20.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                UiKitText(
                                    text = confirmLabel,
                                    role = UiTextRole.ActionLabel,
                                    color = scheme.onErrorContainer,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        } else {
                            StyleButton(text = confirmLabel, onClick = onConfirm, primary = true)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Shimmering placeholder block for loading lists and cards. Uses the same moving highlight as
 * the motion package but stops on a static tint when animations are disabled.
 */
@Composable
fun SkeletonBlock(
    modifier: Modifier = Modifier,
    shape: Shape = styleShapeTile(LocalUiStyle.current),
    animate: Boolean = motionEnabled(),
) {
    val scheme = MaterialTheme.colorScheme
    val base = scheme.surfaceVariant.copy(alpha = 0.7f)
    if (!animate) {
        Box(modifier.clip(shape).background(base))
        return
    }
    val transition = rememberInfiniteTransition(label = "skeleton")
    val phase by transition.animateFloat(
        initialValue = -1f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 1200, easing = LinearEasing)),
        label = "skeletonPhase",
    )
    val highlight = scheme.surfaceContainerHighest.copy(alpha = 0.9f)
    Box(
        modifier
            .clip(shape)
            .drawBehind {
                drawRect(base)
                val start = size.width * phase
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color.Transparent, highlight, Color.Transparent),
                        start = androidx.compose.ui.geometry.Offset(start, 0f),
                        end = androidx.compose.ui.geometry.Offset(start + size.width * 0.7f, size.height),
                    ),
                )
            },
    )
}

/** Default skeleton list used while content is loading. */
@Composable
fun SkeletonList(
    modifier: Modifier = Modifier,
    rows: Int = 4,
    animate: Boolean = motionEnabled(),
) {
    Column(
        modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        repeat(rows.coerceIn(1, 12)) { index ->
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SkeletonBlock(
                    modifier = Modifier.size(44.dp),
                    shape = CircleShape,
                    animate = animate,
                )
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SkeletonBlock(
                        modifier = Modifier.fillMaxWidth(if (index % 2 == 0) 0.72f else 0.56f).height(14.dp),
                        shape = RoundedCornerShape(7.dp),
                        animate = animate,
                    )
                    SkeletonBlock(
                        modifier = Modifier.fillMaxWidth(if (index % 2 == 0) 0.46f else 0.64f).height(11.dp),
                        shape = RoundedCornerShape(6.dp),
                        animate = animate,
                    )
                }
            }
        }
    }
}

/**
 * Screen-level async state. Return this from ViewModels and render with [AsyncContent] so every
 * feature gets the same loading, empty, error and offline treatments.
 */
@Immutable
sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Content<T>(val data: T, val refreshing: Boolean = false) : UiState<T>
    data object Empty : UiState<Nothing>
    data class Error(val message: String? = null) : UiState<Nothing>
    data object Offline : UiState<Nothing>
}

/**
 * Renders [state]: skeletons for loading, standard empty/offline/error placeholders with retry,
 * and [content] once data is available. Individual branches can be overridden per screen.
 */
@Composable
fun <T> AsyncContent(
    state: UiState<T>,
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null,
    loading: (@Composable () -> Unit)? = null,
    empty: (@Composable () -> Unit)? = null,
    error: (@Composable (String?) -> Unit)? = null,
    offline: (@Composable () -> Unit)? = null,
    content: @Composable (T) -> Unit,
) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        when (state) {
            UiState.Loading -> {
                if (loading != null) loading() else SkeletonList()
            }
            UiState.Empty -> {
                if (empty != null) {
                    empty()
                } else {
                    EmptyState(
                        icon = com.uuapi.uikit.R.drawable.ic_uikit_empty,
                        title = "暂无内容",
                        description = "这里还没有可以显示的数据",
                    )
                }
            }
            UiState.Offline -> {
                if (offline != null) {
                    offline()
                } else {
                    EmptyState(
                        icon = com.uuapi.uikit.R.drawable.ic_uikit_offline,
                        title = "当前处于离线状态",
                        description = "网络恢复后会自动更新",
                        actionLabel = if (onRetry != null) "重试" else null,
                        onAction = onRetry,
                    )
                }
            }
            is UiState.Error -> {
                if (error != null) {
                    error(state.message)
                } else {
                    EmptyState(
                        icon = com.uuapi.uikit.R.drawable.ic_uikit_error,
                        title = "加载失败",
                        description = state.message?.takeIf { it.isNotBlank() } ?: "数据暂时无法获取，请稍后重试",
                        actionLabel = if (onRetry != null) "重试" else null,
                        onAction = onRetry,
                    )
                }
            }
            is UiState.Content -> content(state.data)
        }
    }
}

/** Compact inline error block for a section inside a page rather than the whole screen. */
@Composable
fun UiErrorBlock(
    message: String,
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null,
    retryLabel: String = "重试",
) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier
            .fillMaxWidth()
            .clip(styleShapeTile(LocalUiStyle.current))
            .background(scheme.errorContainer.copy(alpha = 0.5f))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        UiKitText(
            text = message,
            role = UiTextRole.Note,
            color = scheme.onErrorContainer,
            textAlign = TextAlign.Center,
        )
        if (onRetry != null) {
            Spacer(Modifier.height(10.dp))
            StyleButton(text = retryLabel, onClick = onRetry, primary = true)
        }
    }
}
