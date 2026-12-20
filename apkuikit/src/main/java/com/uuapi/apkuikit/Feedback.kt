package com.uuapi.apkuikit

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.uuapi.apkuikit.theme.LocalApkUiStyle
import com.uuapi.apkuikit.theme.StatusLevel
import com.uuapi.apkuikit.theme.statusColor
import com.uuapi.apkuikit.theme.folkPressScale
import com.uuapi.apkuikit.theme.styleDialogShape
import com.uuapi.apkuikit.theme.styleShapeTile
import com.uuapi.apkuikit.theme.styleSurface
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

    @Synchronized
    fun show(
        message: String,
        tone: ToastTone = ToastTone.INFO,
        actionLabel: String? = null,
        onAction: (() -> Unit)? = null,
        durationMillis: Long = ApkUiTokens.Durations.toastDefault,
    ) {
        if (message.isBlank()) return
        // Coalesce repeated identical notifications (e.g. repeated copy taps) unless they carry
        // an action that the user still needs to confirm.
        if (actionLabel == null) {
            if (current?.message == message && current?.tone == tone) return
            val tail = queue.lastOrNull()
            if (tail != null && tail.message == message && tail.tone == tone) return
        }
        val item = ToastData(
            id = ++nextId,
            message = message,
            tone = tone,
            actionLabel = actionLabel,
            onAction = onAction,
            durationMillis = durationMillis.coerceAtLeast(ApkUiTokens.Durations.toastMin),
        )
        if (current == null) {
            current = item
        } else {
            while (queue.size >= MAX_QUEUE) queue.removeFirst()
            queue.addLast(item)
        }
    }

    /** Dismisses the current toast (optionally only if [id] matches), then shows the next one. */
    @Synchronized
    fun dismiss(id: Long? = null) {
        val shown = current ?: return
        if (id != null && shown.id != id) return
        current = queue.removeFirstOrNull()
    }

    /** Drops everything, e.g. when leaving the screen that owns the host. */
    @Synchronized
    fun clear() {
        queue.clear()
        current = null
    }

    /** Shows a success toast. */
    fun success(message: String, actionLabel: String? = null, onAction: (() -> Unit)? = null) =
        show(message, ToastTone.SUCCESS, actionLabel, onAction)

    /** Shows an error toast. */
    fun error(message: String, actionLabel: String? = null, onAction: (() -> Unit)? = null) =
        show(message, ToastTone.ERROR, actionLabel, onAction)

    /** Shows a warning toast. */
    fun warning(message: String, actionLabel: String? = null, onAction: (() -> Unit)? = null) =
        show(message, ToastTone.WARNING, actionLabel, onAction)

    /** Shows an info toast. */
    fun info(message: String, actionLabel: String? = null, onAction: (() -> Unit)? = null) =
        show(message, ToastTone.INFO, actionLabel, onAction)

    val hasPending: Boolean
        get() = current != null || queue.isNotEmpty()

    companion object {
        private const val MAX_QUEUE = 8
    }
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
            .semantics { liveRegion = LiveRegionMode.Polite }
            .padding(start = 16.dp, end = if (data.actionLabel != null) 8.dp else 18.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(dotColor))
        Spacer(Modifier.width(10.dp))
        ApkUiKitText(
            text = data.message,
            role = ApkUiTextRole.Note,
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
                ApkUiKitText(
                    text = data.actionLabel,
                    role = ApkUiTextRole.ActionLabel,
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
 * on the same shape/typography tokens as the rest of ApkUiKit and uses [StyleButton] for secondary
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
    confirmLabel: String? = null,
    dismissLabel: String? = null,
    destructive: Boolean = false,
    dismissOnOutside: Boolean = true,
    confirmEnabled: Boolean = true,
) {
    if (!visible) return
    val style = LocalApkUiStyle.current
    val scheme = MaterialTheme.colorScheme
    val shape = styleDialogShape(style)
    val confirmText = confirmLabel ?: stringResource(R.string.apkuikit_action_confirm)
    val dismissText = dismissLabel ?: stringResource(R.string.apkuikit_action_cancel)
    val motion = motionEnabled()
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
            Box(
                modifier = modifier
                    .widthIn(max = ApkUiTokens.Sizes.dialogMaxWidth)
                    .styleSurface(shape = shape, containerColor = scheme.surfaceContainerHigh, style = style),
            ) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(max = ApkUiTokens.Sizes.dialogMaxHeight)
                        .verticalScroll(rememberScrollState())
                        .padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 16.dp),
                ) {
                    ApkUiKitText(
                        text = title,
                        role = ApkUiTextRole.SheetTitle,
                        color = scheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.height(10.dp))
                    ApkUiKitText(
                        text = message,
                        role = ApkUiTextRole.Note,
                        color = scheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(20.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StyleButton(text = dismissText, onClick = onDismiss, primary = false)
                        if (destructive) {
                            DestructiveConfirmButton(
                                text = confirmText,
                                onClick = onConfirm,
                                motion = motion,
                                enabled = confirmEnabled,
                            )
                        } else {
                            StyleButton(text = confirmText, onClick = onConfirm, primary = true, enabled = confirmEnabled)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DestructiveConfirmButton(
    text: String,
    onClick: () -> Unit,
    motion: Boolean,
    enabled: Boolean = true,
) {
    val scheme = MaterialTheme.colorScheme
    val capsule = RoundedCornerShape(50)
    val interaction = remember { MutableInteractionSource() }
    Box(
        Modifier
            .height(40.dp)
            // folkPressScale already follows the motion switch; this is the button's own enabled
            // state, so a disabled button gives no press feedback either.
            .folkPressScale(interaction, enabled = enabled && motion)
            .clip(capsule)
            .background(if (enabled) scheme.errorContainer else scheme.errorContainer.copy(alpha = 0.45f))
            .clickable(
                enabled = enabled,
                role = androidx.compose.ui.semantics.Role.Button,
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center,
    ) {
        ApkUiKitText(
            text = text,
            role = ApkUiTextRole.ActionLabel,
            color = if (enabled) scheme.onErrorContainer else scheme.onErrorContainer.copy(alpha = 0.55f),
            fontWeight = FontWeight.SemiBold,
        )
    }
}

/**
 * Shimmering placeholder block for loading lists and cards. Uses the same moving highlight as
 * the motion package but stops on a static tint when animations are disabled.
 */
@Composable
fun SkeletonBlock(
    modifier: Modifier = Modifier,
    shape: Shape = styleShapeTile(LocalApkUiStyle.current),
    animate: Boolean = motionEnabled(),
) {
    val scheme = MaterialTheme.colorScheme
    val base = scheme.surfaceVariant.copy(alpha = 0.7f)
    if (!animate) {
        Box(modifier.clip(shape).background(base).clearAndSetSemantics {})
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
            .clearAndSetSemantics {}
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
sealed interface ApkUiState<out T> {
    data object Loading : ApkUiState<Nothing>
    data class Content<T>(
        val data: T,
        val refreshing: Boolean = false,
        val loadingMore: Boolean = false,
        val endReached: Boolean = false,
    ) : ApkUiState<T>
    data object Empty : ApkUiState<Nothing>
    data class Error(val message: String? = null, val cause: Throwable? = null, val retryable: Boolean = true) : ApkUiState<Nothing>
    data object Offline : ApkUiState<Nothing>
}

/**
 * Renders [state]: skeletons for loading, standard empty/offline/error placeholders with retry,
 * and [content] once data is available. Individual branches can be overridden per screen.
 */
@Composable
fun <T> AsyncContent(
    state: ApkUiState<T>,
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null,
    loading: (@Composable () -> Unit)? = null,
    empty: (@Composable () -> Unit)? = null,
    error: (@Composable (String?) -> Unit)? = null,
    offline: (@Composable () -> Unit)? = null,
    content: @Composable (T) -> Unit,
) {
    val alignment = if (state is ApkUiState.Loading || state is ApkUiState.Content) {
        Alignment.TopCenter
    } else {
        Alignment.Center
    }
    val retryLabel = stringResource(R.string.apkuikit_action_retry)
    Box(modifier.fillMaxSize(), contentAlignment = alignment) {
        when (state) {
            ApkUiState.Loading -> {
                if (loading != null) loading() else SkeletonList()
            }
            ApkUiState.Empty -> {
                if (empty != null) {
                    empty()
                } else {
                    EmptyState(
                        icon = R.drawable.ic_apkuikit_empty,
                        title = stringResource(R.string.apkuikit_state_empty_title),
                        description = stringResource(R.string.apkuikit_state_empty_desc),
                    )
                }
            }
            ApkUiState.Offline -> {
                if (offline != null) {
                    offline()
                } else {
                    EmptyState(
                        icon = R.drawable.ic_apkuikit_offline,
                        title = stringResource(R.string.apkuikit_state_offline_title),
                        description = stringResource(R.string.apkuikit_state_offline_desc),
                        actionLabel = if (onRetry != null) retryLabel else null,
                        onAction = onRetry,
                    )
                }
            }
            is ApkUiState.Error -> {
                if (error != null) {
                    error(state.message)
                } else {
                    EmptyState(
                        icon = R.drawable.ic_apkuikit_error,
                        title = stringResource(R.string.apkuikit_state_error_title),
                        description = state.message?.takeIf { it.isNotBlank() }
                            ?: stringResource(R.string.apkuikit_state_error_desc),
                        actionLabel = if (onRetry != null && state.retryable) retryLabel else null,
                        onAction = if (state.retryable) onRetry else null,
                    )
                }
            }
            is ApkUiState.Content -> {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) { content(state.data) }
            }
        }
    }
}

/**
 * Footer for paginated lists. Shows a loading button while [loadingMore] is true, an end-of-list
 * hint once [endReached] is set, and a retry/load button otherwise.
 */
@Composable
fun ApkUiLoadMoreFooter(
    loadingMore: Boolean,
    endReached: Boolean,
    onLoadMore: () -> Unit,
    modifier: Modifier = Modifier,
    loadMoreLabel: String? = null,
    endLabel: String? = null,
) {
    val scheme = MaterialTheme.colorScheme
    val loadingText = stringResource(R.string.apkuikit_state_loading)
    val loadText = loadMoreLabel ?: stringResource(R.string.apkuikit_load_more)
    val endText = endLabel ?: stringResource(R.string.apkuikit_load_no_more)
    Box(
        modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        when {
            loadingMore -> StyleButton(text = loadingText, onClick = {}, loading = true)
            endReached -> ApkUiKitText(
                text = endText,
                role = ApkUiTextRole.Note,
                color = scheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            else -> StyleButton(text = loadText, onClick = onLoadMore)
        }
    }
}

/** Compact inline error block for a section inside a page rather than the whole screen. */
@Composable
fun ApkUiErrorBlock(
    message: String,
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null,
    retryLabel: String? = null,
) {
    val scheme = MaterialTheme.colorScheme
    val retryText = retryLabel ?: stringResource(R.string.apkuikit_action_retry)
    Column(
        modifier
            .fillMaxWidth()
            .clip(styleShapeTile(LocalApkUiStyle.current))
            .background(scheme.errorContainer.copy(alpha = 0.5f))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ApkUiKitText(
            text = message,
            role = ApkUiTextRole.Note,
            color = scheme.onErrorContainer,
            textAlign = TextAlign.Center,
        )
        if (onRetry != null) {
            Spacer(Modifier.height(10.dp))
            StyleButton(text = retryText, onClick = onRetry, primary = true)
        }
    }
}
