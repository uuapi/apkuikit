package com.uuapi.apkuikit

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/**
 * Width buckets for adaptive layouts. Breakpoints follow Material 3 window size classes:
 * compact < 600dp, medium 600–839dp, expanded 840–1199dp, large 1200–1599dp, xlarge ≥ 1600dp.
 */
enum class WindowWidthClass(val key: String, val minWidthDp: Int) {
    COMPACT("compact", 0),
    MEDIUM("medium", 600),
    EXPANDED("expanded", 840),
    LARGE("large", 1200),
    XLARGE("xlarge", 1600);

    fun isAtLeast(other: WindowWidthClass): Boolean = minWidthDp >= other.minWidthDp

    /** Material 3 responsive grid column count for this window class. */
    val gridColumns: Int
        get() = when (this) {
            COMPACT -> 4
            MEDIUM -> 8
            else -> 12
        }

    /** Recommended page horizontal margin in dp. */
    val horizontalMarginDp: Int
        get() = when (this) {
            COMPACT -> 16
            MEDIUM -> 24
            EXPANDED -> 24
            LARGE -> 32
            XLARGE -> 40
        }

    /** Number of list/detail panes that fit comfortably at this width. */
    val paneCount: Int
        get() = if (this >= EXPANDED) 2 else 1

    companion object {
        /** Pure mapping so tests and previews can verify breakpoints without a device. */
        fun fromWidth(widthDp: Int): WindowWidthClass =
            entries.lastOrNull { widthDp >= it.minWidthDp } ?: COMPACT
    }
}

/** Current window width bucket from the activity configuration. */
@Suppress("ConfigurationScreenWidthHeight") // deliberate first-frame fallback, see below
@Composable
fun rememberWindowWidthClass(): WindowWidthClass {
    // WindowInfo.containerSize reflects the actual window (multi-window, free-form, foldables)
    // and avoids Configuration.screenWidthDp's inset inconsistencies on newer target SDKs.
    // screenWidthDp is only read before the first layout pass, when containerSize is still 0x0.
    val density = LocalDensity.current
    val containerWidthPx = LocalWindowInfo.current.containerSize.width
    val widthDp = if (containerWidthPx > 0) {
        with(density) { containerWidthPx.toDp().value }.roundToInt()
    } else {
        LocalConfiguration.current.screenWidthDp
    }
    return WindowWidthClass.fromWidth(widthDp)
}

/**
 * Shared page shell: optional navigation icon, title/subtitle header, actions, centred content
 * capped at [maxContentWidth], safe-drawing insets applied once and an optional floating
 * [bottomBar] aligned to the bottom. Content owns its scrolling and bottom content inset.
 *
 * The [PaddingValues] handed to [content] include the bottom part of [contentWindowInsets]; it is
 * resolved lazily, so an animating keyboard or navigation bar recomposes only the callers that
 * read it, never the scaffold. With [imePadding] the whole scaffold is lifted above the keyboard
 * and the content inset excludes it, so the keyboard is never accounted for twice. The FAB slot
 * always clears the navigation bar and, with [imePadding], the keyboard too.
 */
@Composable
fun ApkUiScaffold(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    navigationIcon: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    bottomBar: (@Composable BoxScope.() -> Unit)? = null,
    floatingActionButton: (@Composable () -> Unit)? = null,
    imePadding: Boolean = false,
    maxContentWidth: Dp = 900.dp,
    contentWindowInsets: WindowInsets = WindowInsets.safeDrawing,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    content: @Composable (PaddingValues) -> Unit,
) {
    Box(modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        val density = LocalDensity.current
        val layoutDirection = LocalLayoutDirection.current
        // imePadding() lifts the whole column, so the content must not add the keyboard again.
        val contentInsets = if (imePadding) contentWindowInsets.exclude(WindowInsets.ime) else contentWindowInsets
        val resolvedPadding = remember(contentPadding, contentInsets, layoutDirection, density) {
            object : PaddingValues {
                override fun calculateLeftPadding(layoutDirection: LayoutDirection): Dp =
                    contentPadding.calculateLeftPadding(layoutDirection)

                override fun calculateTopPadding(): Dp = contentPadding.calculateTopPadding()

                override fun calculateRightPadding(layoutDirection: LayoutDirection): Dp =
                    contentPadding.calculateRightPadding(layoutDirection)

                override fun calculateBottomPadding(): Dp =
                    contentPadding.calculateBottomPadding() +
                        with(density) { contentInsets.getBottom(density).toDp() }
            }
        }
        Column(
            Modifier
                .fillMaxSize()
                .then(if (imePadding) Modifier.imePadding() else Modifier)
                .windowInsetsPadding(
                    contentWindowInsets.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
                ),
        ) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                Row(
                    Modifier
                        .widthIn(max = maxContentWidth)
                        .fillMaxWidth()
                        .padding(start = if (navigationIcon != null) 8.dp else 24.dp, end = 16.dp, top = 10.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (navigationIcon != null) {
                        Box(Modifier.padding(end = 4.dp), contentAlignment = Alignment.Center) {
                            navigationIcon()
                        }
                    }
                    Box(Modifier.weight(1f)) {
                        TopBarTitle(title = title, subtitle = subtitle)
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        content = actions,
                    )
                }
            }
            Box(
                Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.TopCenter,
            ) {
                Box(
                    Modifier
                        .widthIn(max = maxContentWidth)
                        .fillMaxSize(),
                ) {
                    content(resolvedPadding)
                }
            }
        }
        if (bottomBar != null) {
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .widthIn(max = maxContentWidth),
                content = bottomBar,
            )
        }
        if (floatingActionButton != null) {
            Box(
                Modifier
                    .align(Alignment.BottomEnd)
                    // Clear the navigation bar, and the keyboard when the scaffold lifts content.
                    .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Bottom))
                    .then(if (imePadding) Modifier.imePadding() else Modifier)
                    .padding(end = 20.dp, bottom = 24.dp),
                contentAlignment = Alignment.Center,
            ) {
                floatingActionButton()
            }
        }
    }
}

/**
 * Adaptive LazyVerticalGrid that adds columns as the window grows. Use for card galleries and
 * dashboard tiles so phones show one column and tablets/desktops fill the width sensibly.
 */
@Composable
fun ApkUiAdaptiveGrid(
    modifier: Modifier = Modifier,
    minCellWidth: Dp = 180.dp,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    horizontalArrangement: Arrangement.Horizontal = Arrangement.spacedBy(12.dp),
    verticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(12.dp),
    content: LazyGridScope.() -> Unit,
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minCellWidth),
        modifier = modifier.fillMaxSize(),
        contentPadding = contentPadding,
        horizontalArrangement = horizontalArrangement,
        verticalArrangement = verticalArrangement,
        content = content,
    )
}

/**
 * Skin-neutral pull-to-refresh wrapper over Material 3's [PullToRefreshBox]. Place scrolling
 * content inside; [isRefreshing] comes from the ViewModel's [ApkUiState.Content.refreshing].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApkUiPullRefresh(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier,
        content = content,
    )
}
