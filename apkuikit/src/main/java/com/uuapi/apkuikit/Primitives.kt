package com.uuapi.apkuikit

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row as LayoutRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.itos.coui.layout.CouiPageDefaults
import com.itos.coui.layout.Divider as CouiDivider
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.CardDefaults as MiuixCardDefaults
import top.yukonga.miuix.kmp.basic.HorizontalDivider as MiuixHorizontalDivider
import ui.feice.mochi.list.MochiListCard
import ui.feice.mochi.list.MochiListDefaults
import com.uuapi.apkuikit.theme.LocalApkUiStyle
import com.uuapi.apkuikit.theme.StatusLevel
import com.uuapi.apkuikit.theme.ApkUiStyle
import com.uuapi.apkuikit.theme.statusColor
import com.uuapi.apkuikit.theme.styleSurface

/** Extra bottom padding so page content clears a floating navigation bar. */
val LocalBottomContentInset = compositionLocalOf { 0.dp }

/** True while content is rendered directly inside Mochi's grouped list card, which draws its own dividers. */
private val LocalInsideMochiListCard = staticCompositionLocalOf { false }

/** Page heading for a tab's top bar: title plus one line of live context underneath. */
@Composable
fun TopBarTitle(title: String, subtitle: String? = null) {
    Column {
        ApkUiKitText(
            text = title,
            role = ApkUiTextRole.PageTitle,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (!subtitle.isNullOrEmpty()) {
            ApkUiKitText(
                text = subtitle,
                role = ApkUiTextRole.PageSubtitle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun SectionHeader(text: String, modifier: Modifier = Modifier) {
    ApkUiKitText(
        text = text,
        role = ApkUiTextRole.SectionHeader,
        modifier = modifier.fillMaxWidth().padding(start = 28.dp, end = 28.dp, top = 20.dp, bottom = 8.dp),
        color = MaterialTheme.colorScheme.primary,
    )
}

/**
 * Receiver for [GroupCard] content.
 *
 * Under MOCHI the card is a real `MochiListCard`, which reads each direct child's
 * layout geometry to draw press-linked dividers and concentric group corners. Wrapping rows in
 * a plain `Column` silently breaks that, so the scope shadows `Column` with a compile-time error
 * and offers [GroupBlockColumn] / [GroupBlock] for genuine block-level content instead.
 */
@Stable
class GroupCardScope internal constructor() {
    /** Arbitrary single block (chart, empty state, custom row layout) emitted as one direct child. */
    @Composable
    fun GroupBlock(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
        Box(modifier = modifier, content = content)
    }

    /** Column-shaped block content; still one direct child, intended for grids or custom blocks. */
    @Composable
    fun GroupBlockColumn(
        modifier: Modifier = Modifier,
        verticalArrangement: Arrangement.Vertical = Arrangement.Top,
        horizontalAlignment: Alignment.Horizontal = Alignment.Start,
        content: @Composable ColumnScope.() -> Unit,
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = modifier,
            verticalArrangement = verticalArrangement,
            horizontalAlignment = horizontalAlignment,
            content = content,
        )
    }

    @Deprecated(
        message = "GroupCard children must stay direct rows/blocks so MochiListCard can measure them. " +
            "Use GroupBlockColumn { ... } (or GroupBlock { ... }) for block-level content instead of wrapping rows in Column.",
        level = DeprecationLevel.ERROR,
        replaceWith = ReplaceWith("GroupBlockColumn(modifier, verticalArrangement, horizontalAlignment, content)"),
    )
    @Composable
    fun Column(
        modifier: Modifier = Modifier,
        verticalArrangement: Arrangement.Vertical = Arrangement.Top,
        horizontalAlignment: Alignment.Horizontal = Alignment.Start,
        content: @Composable ColumnScope.() -> Unit,
    ) {
        GroupBlockColumn(modifier, verticalArrangement, horizontalAlignment, content)
    }
}

/**
 * Grouped rows, styled per the active design language.
 *
 * Mochi renders a real MochiListCard: rows are passed as direct children so Mochi can
 * measure them, round the group corners and draw its own press-aware dividers between them.
 * Miuix renders a real MiuixCard; COUI and Material render a styled surface.
 */
@Composable
fun GroupCard(modifier: Modifier = Modifier, content: @Composable GroupCardScope.() -> Unit) {
    val style = LocalApkUiStyle.current
    val scope = remember { GroupCardScope() }
    if (style == ApkUiStyle.MIUIX) {
        // Real Miuix Card (squircle surface + its own card tokens), keeping the same outer margin.
        MiuixCard(
            modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp),
            cornerRadius = 16.dp,
            colors = MiuixCardDefaults.defaultColors(color = MaterialTheme.colorScheme.surfaceBright),
        ) {
            scope.content()
        }
        return
    }
    if (style == ApkUiStyle.MOCHI) {
        // Direct children matter here: MochiListCard reads each row's geometry for dividers and
        // rounded group edges, so wrapping the content in a Column would disable that behavior.
        CompositionLocalProvider(LocalInsideMochiListCard provides true) {
            MochiListCard(
                modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                colors = MochiListDefaults.colors(),
            ) {
                scope.content()
            }
        }
        return
    }
    val shape = if (style == ApkUiStyle.COUI) CouiPageDefaults.shape else com.uuapi.apkuikit.theme.styleShapeLg(style)
    Box(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .styleSurface(shape = shape, containerColor = MaterialTheme.colorScheme.surfaceBright, style = style),
    ) {
        Column { scope.content() }
    }
}

@Composable
fun RowDivider(startIndent: Dp = 72.dp) {
    when (LocalApkUiStyle.current) {
        ApkUiStyle.COUI -> CouiDivider(startIndent = startIndent, endIndent = 0.dp)
        ApkUiStyle.MIUIX -> MiuixHorizontalDivider(
            modifier = Modifier.padding(start = startIndent),
            color = MaterialTheme.colorScheme.outlineVariant,
        )
        ApkUiStyle.MOCHI -> {
            // MochiListCard already draws a divider between every pair of direct children; adding
            // another one here would double the line. Outside a Mochi card this still works.
            if (!LocalInsideMochiListCard.current) {
                HorizontalDivider(
                    Modifier.padding(start = startIndent),
                    color = MaterialTheme.colorScheme.outlineVariant,
                )
            }
        }
        ApkUiStyle.MATERIAL -> HorizontalDivider(
            Modifier.padding(start = startIndent),
            color = MaterialTheme.colorScheme.surfaceContainer,
        )
    }
}

@Composable
fun NoteText(text: String, modifier: Modifier = Modifier) {
    ApkUiKitText(
        text = text,
        role = ApkUiTextRole.Note,
        modifier = modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 8.dp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/** A compact capsule label for attributes such as "FCM" or "自动放行". */
@Composable
fun Pill(text: String, container: Color, content: Color, modifier: Modifier = Modifier) {
    ApkUiKitText(
        text = text,
        role = ApkUiTextRole.Pill,
        modifier = modifier.clip(RoundedCornerShape(50)).background(container).padding(horizontal = 6.dp, vertical = 1.dp),
        color = content,
    )
}

/** Numeric-aware direction check; falls back to length/lexicographic comparison for labels. */
internal fun numericTextRises(previous: String, current: String): Boolean {
    val oldValue = previous.toFloatOrNull()
    val newValue = current.toFloatOrNull()
    if (oldValue != null && newValue != null) return newValue > oldValue
    return current.length > previous.length ||
        (current.length == previous.length && current > previous)
}

/**
 * `MorphDigits`: each character slides up/down when the metric changes, giving counters
 * a lively but compact transition without changing the row's height.
 */
@Composable
fun MorphDigits(
    value: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = LocalContentColor.current,
    fontWeight: FontWeight? = null,
) {
    val previous = remember { mutableStateOf(value) }
    // Compute direction once per new value from the previous snapshot, so the follow-up
    // recomposition that records the new value cannot flip an in-flight transition.
    val rising = remember(value) { numericTextRises(previous.value, value) }
    LaunchedEffect(value) { previous.value = value }
    val resolved = if (fontWeight != null) style.copy(fontWeight = fontWeight) else style
    // One motion lookup for every digit; zero duration swaps characters instantly.
    val duration = motionDuration(220)
    LayoutRow(modifier = modifier.clearAndSetSemantics { contentDescription = value }) {
        value.forEachIndexed { index, ch ->
            key(index) {
                AnimatedContent(
                    targetState = ch,
                    transitionSpec = {
                        val enter = slideInVertically(tween(duration)) { height -> if (rising) height else -height } +
                            fadeIn(tween(duration))
                        val exit = slideOutVertically(tween(duration)) { height -> if (rising) -height else height } +
                            fadeOut(tween(duration))
                        (enter togetherWith exit).using(SizeTransform(clip = false))
                    },
                    label = "morphDigit",
                ) { target ->
                    ApkUiKitStyledText(
                        text = target.toString(),
                        style = resolved,
                        color = color,
                    )
                }
            }
        }
    }
}

/**
 * Semantic status tag: a compact tinted label carrying the same colour as the
 * level icon, so a row reads "what" (title) and "how bad" (tag) at a glance.
 */
@Composable
fun StatusTag(
    text: String,
    level: StatusLevel,
    modifier: Modifier = Modifier,
) {
    val color = if (level == StatusLevel.INFO) MaterialTheme.colorScheme.primary else statusColor(level)
    ApkUiKitText(
        text = text,
        role = ApkUiTextRole.StatusTag,
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.14f))
            .padding(horizontal = 6.dp, vertical = 2.dp),
        color = color,
        fontWeight = FontWeight.Medium,
        maxLines = 1,
    )
}

/**
 * Empty state: tinted icon disc, a short title, one line of guidance and an
 * optional action button, so "nothing here" still tells the user what to do next.
 */
@Composable
fun EmptyState(
    icon: Int,
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.size(56.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)),
            contentAlignment = Alignment.Center,
        ) {
            StyleIcon(
                icon = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(26.dp),
            )
        }
        Spacer(Modifier.height(14.dp))
        ApkUiKitText(
            text = title,
            role = ApkUiTextRole.EmptyTitle,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
        )
        if (!description.isNullOrBlank()) {
            Spacer(Modifier.height(6.dp))
            ApkUiKitText(
                text = description,
                role = ApkUiTextRole.EmptyDescription,
                modifier = Modifier.widthIn(max = 320.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(18.dp))
            StyleButton(text = actionLabel, onClick = onAction)
        }
    }
}

/**
 * One row of a card that a lazy list draws item by item: the first item rounds the top corners,
 * the last the bottom ones.
 */
@Composable
fun Modifier.groupItem(index: Int, count: Int, color: Color): Modifier {
    val first = index == 0
    val last = index == count - 1
    val shape = when (LocalApkUiStyle.current) {
        ApkUiStyle.COUI -> RoundedCornerShape(
            topStart = if (first) 24.dp else 0.dp, topEnd = if (first) 24.dp else 0.dp,
            bottomStart = if (last) 24.dp else 0.dp, bottomEnd = if (last) 24.dp else 0.dp,
        )
        ApkUiStyle.MIUIX -> RoundedCornerShape(
            topStart = if (first) 20.dp else 0.dp, topEnd = if (first) 20.dp else 0.dp,
            bottomStart = if (last) 20.dp else 0.dp, bottomEnd = if (last) 20.dp else 0.dp,
        )
        ApkUiStyle.MOCHI -> RoundedCornerShape(
            topStart = if (first) 26.dp else 0.dp, topEnd = if (first) 26.dp else 0.dp,
            bottomStart = if (last) 26.dp else 0.dp, bottomEnd = if (last) 26.dp else 0.dp,
        )
        ApkUiStyle.MATERIAL -> RoundedCornerShape(
            topStart = if (first) 16.dp else 0.dp, topEnd = if (first) 16.dp else 0.dp,
            bottomStart = if (last) 16.dp else 0.dp, bottomEnd = if (last) 16.dp else 0.dp,
        )
    }
    return padding(horizontal = 16.dp).clip(shape).background(color)
}

/**
 * A page's scroll container. On a tablet a single column stretched edge to edge reads badly, so
 * the content is capped at 900dp and centred; phones keep the full width. With [imePadding] the
 * list stays above the keyboard, so a focused field is scrolled into view instead of covered.
 */
@Composable
fun PageColumn(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues? = null,
    state: LazyListState = rememberLazyListState(),
    imePadding: Boolean = false,
    content: LazyListScope.() -> Unit,
) {
    val padding = contentPadding ?: PaddingValues(bottom = 24.dp + LocalBottomContentInset.current)
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 900.dp)
                .fillMaxHeight()
                .then(if (imePadding) Modifier.imePadding() else Modifier),
            state = state,
            contentPadding = padding,
            content = content,
        )
    }
}
