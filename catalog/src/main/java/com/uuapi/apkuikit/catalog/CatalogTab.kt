@file:OptIn(ExperimentalLayoutApi::class)

package com.uuapi.apkuikit.catalog

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.uuapi.apkuikit.ApkUiScaffold
import com.uuapi.apkuikit.EmptyState
import com.uuapi.apkuikit.GroupCard
import com.uuapi.apkuikit.LocalBottomContentInset
import com.uuapi.apkuikit.PageColumn
import com.uuapi.apkuikit.Pill
import com.uuapi.apkuikit.StyleButton
import com.uuapi.apkuikit.StyleChip
import com.uuapi.apkuikit.StyleFilterChipRow
import com.uuapi.apkuikit.StyleSearchField
import com.uuapi.apkuikit.ToastHost
import com.uuapi.apkuikit.ToastHostState
import com.uuapi.apkuikit.TopBarTitle
import com.uuapi.apkuikit.rememberToastHostState
import com.uuapi.apkuikit.theme.LocalApkUiStyle
import com.uuapi.apkuikit.theme.styleShapeLg
import com.uuapi.apkuikit.theme.styleShapeTile

/**
 * Public façade over the bundled material library.
 *
 * Read [categories] for the filter chips and [entries] to build your own picker UI; the
 * [CatalogEntry.code] field is ready-to-paste Kotlin source for the host app.
 */
object ApkUiCatalog {
    /** Category names in display order. */
    val categories: List<String> = CatalogCategory.all

    /** Every bundled material, grouped by category order. */
    val entries: List<CatalogEntry> = catalogEntries
}

/**
 * Toast host used by the live previews inside the catalog. [ApkUiCatalogContent] provides a
 * working state; a standalone preview falls back to a detached state so it never crashes.
 */
internal val LocalCatalogToast = compositionLocalOf<ToastHostState> { ToastHostState() }

private const val ALL_CATEGORIES = "全部"
private val DefaultToastBottom = 96.dp
private val SelectionBarSpace = 88.dp

private val SelectionIdsSaver = listSaver<List<String>, String>(
    save = { it },
    restore = { it },
)

/**
 * Embeddable material picker. Place it inside your own screen; it renders live previews in the
 * current ApkUiKit skin, filters by category and search, and lets the user tick several
 * materials to copy their merged code in one go.
 *
 * The host app must provide the ApkUiKit theme ([com.uuapi.apkuikit.theme.ApkUiKitTheme]) and
 * have called [com.uuapi.apkuikit.ApkUiKit.initialize] once in Application.onCreate().
 *
 * @param initialCategory optional category to pre-select; null shows all.
 * @param categories categories offered as filter chips.
 * @param showHeader whether to draw the built-in "素材库" heading (turn off when the host
 *   already shows a scaffold title).
 * @param toastBottomPadding distance between the built-in toast and the bottom edge; raise it
 *   when the host has a bottom navigation bar.
 * @param onCopied optional callback fired after a single or merged copy succeeds, receiving a
 *   label and the copied source code.
 */
@Composable
fun ApkUiCatalogContent(
    modifier: Modifier = Modifier,
    initialCategory: String? = null,
    categories: List<String> = ApkUiCatalog.categories,
    showHeader: Boolean = true,
    toastBottomPadding: Dp = DefaultToastBottom,
    onCopied: ((label: String, code: String) -> Unit)? = null,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable {
        mutableStateOf(initialCategory?.takeIf { it in categories })
    }
    var selectedIds by rememberSaveable(stateSaver = SelectionIdsSaver) {
        mutableStateOf(emptyList<String>())
    }
    val toastState = rememberToastHostState()
    val context = LocalContext.current

    val filtered = remember(query, selectedCategory) {
        val needle = query.trim()
        ApkUiCatalog.entries
            .filter { entry ->
                val inCategory = selectedCategory == null || entry.category == selectedCategory
                val matches = needle.isEmpty() ||
                    entry.name.contains(needle, ignoreCase = true) ||
                    entry.description.contains(needle, ignoreCase = true) ||
                    entry.category.contains(needle, ignoreCase = true) ||
                    entry.code.contains(needle, ignoreCase = true)
                inCategory && matches
            }
            .let { list ->
                // 关键词命中名称/分类/描述的条目排在仅命中代码的条目前面。
                if (needle.isEmpty()) {
                    list
                } else {
                    list.sortedBy { entry ->
                        when {
                            entry.name.contains(needle, ignoreCase = true) -> 0
                            entry.category.contains(needle, ignoreCase = true) -> 1
                            entry.description.contains(needle, ignoreCase = true) -> 2
                            else -> 3
                        }
                    }
                }
            }
    }

    val hasSelection = selectedIds.isNotEmpty()
    val onCopySelected: () -> Unit = {
        val byId = ApkUiCatalog.entries.associateBy { it.id }
        val picked = selectedIds.mapNotNull { byId[it] }
        if (picked.isNotEmpty()) {
            val code = buildSelectionCode(picked)
            copyToClipboard(context, "ApkUiKit 素材", code)
            val label = "已选 " + picked.size + " 项"
            toastState.success("已复制所选 " + picked.size + " 个素材代码")
            onCopied?.invoke(label, code)
        }
    }

    CompositionLocalProvider(LocalCatalogToast provides toastState) {
        Box(modifier.fillMaxSize()) {
            PageColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    bottom = 24.dp + LocalBottomContentInset.current +
                        if (hasSelection) SelectionBarSpace else 0.dp,
                ),
                imePadding = true,
            ) {
                if (showHeader) {
                    item {
                        Column(
                            Modifier.padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 4.dp),
                        ) {
                            TopBarTitle("素材库", "挑选素材 · 实时预览 · 一键复制")
                        }
                    }
                }
                item {
                    Box(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        StyleSearchField(
                            query = query,
                            onQueryChange = { query = it },
                            placeholder = "搜索素材、用途或分类",
                        )
                    }
                }
                item {
                    StyleFilterChipRow(
                        options = listOf(ALL_CATEGORIES) + categories,
                        selected = setOf(selectedCategory ?: ALL_CATEGORIES),
                        onSelectionChange = { next ->
                            selectedCategory = next.firstOrNull()?.takeIf { it != ALL_CATEGORIES }
                        },
                        multiSelect = false,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
                item {
                    Text(
                        text = when {
                            filtered.isEmpty() -> "没有匹配的素材"
                            selectedIds.isNotEmpty() ->
                                "共 " + filtered.size + " 个素材 · 已选 " + selectedIds.size + " 项"
                            else -> "共 " + filtered.size + " 个素材 · 预览随当前皮肤实时变化"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp),
                    )
                }
                if (filtered.isEmpty()) {
                    item {
                        GroupCard {
                            EmptyState(
                                icon = R.drawable.ic_search,
                                title = "没有找到匹配的素材",
                                description = "换个关键词，或清空分类筛选再试试",
                                actionLabel = "清空筛选",
                                onAction = {
                                    query = ""
                                    selectedCategory = null
                                },
                            )
                        }
                    }
                } else {
                    items(filtered, key = { it.id }) { entry ->
                        val isSelected = entry.id in selectedIds
                        CatalogCard(
                            entry = entry,
                            selected = isSelected,
                            onToggleSelect = {
                                selectedIds = if (isSelected) {
                                    selectedIds - entry.id
                                } else {
                                    selectedIds + entry.id
                                }
                            },
                            onCopy = { code ->
                                copyToClipboard(context, entry.name, code)
                                toastState.success("已复制 " + entry.name + " 代码")
                                onCopied?.invoke(entry.name, code)
                            },
                        )
                    }
                }
                item { Spacer(Modifier.height(12.dp)) }
            }
            if (hasSelection) {
                SelectionBar(
                    count = selectedIds.size,
                    onCopySelected = onCopySelected,
                    onClear = { selectedIds = emptyList() },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(start = 16.dp, end = 16.dp, bottom = 12.dp + LocalBottomContentInset.current)
                        .widthIn(max = 900.dp)
                        .fillMaxWidth(),
                )
            }
            ToastHost(
                state = toastState,
                modifier = Modifier.align(Alignment.BottomCenter),
                bottomPadding = toastBottomPadding + if (hasSelection) SelectionBarSpace else 0.dp,
            )
        }
    }
}

/**
 * Full-screen picker built on ApkUiScaffold. Use it as a screen inside your own navigation, or
 * launch [ApkUiCatalogActivity] to get the same screen with no Compose setup at all.
 */
@Composable
fun ApkUiCatalogScreen(
    modifier: Modifier = Modifier,
    title: String = "素材库",
    subtitle: String = "挑选素材 · 实时预览 · 一键复制",
    initialCategory: String? = null,
    categories: List<String> = ApkUiCatalog.categories,
    onBack: (() -> Unit)? = null,
) {
    if (onBack != null) {
        BackHandler(onBack = onBack)
    }
    ApkUiScaffold(
        title = title,
        subtitle = subtitle,
        modifier = modifier,
        navigationIcon = if (onBack != null) {
            {
                IconButton(onClick = onBack) {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_back),
                        contentDescription = "返回",
                    )
                }
            }
        } else {
            null
        },
    ) { padding ->
        ApkUiCatalogContent(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = padding.calculateBottomPadding()),
            initialCategory = initialCategory,
            categories = categories,
            showHeader = false,
            toastBottomPadding = 24.dp,
        )
    }
}

@Composable
private fun SelectionBar(
    count: Int,
    onCopySelected: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = styleShapeLg(LocalApkUiStyle.current),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 3.dp,
        shadowElevation = 6.dp,
    ) {
        FlowRow(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "已选 " + count + " 项",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(vertical = 10.dp),
            )
            StyleButton(
                text = "复制所选代码",
                icon = R.drawable.ic_copy,
                primary = true,
                onClick = onCopySelected,
            )
            StyleButton(
                text = "清空",
                onClick = onClear,
            )
        }
    }
}

@Composable
private fun CatalogCard(
    entry: CatalogEntry,
    selected: Boolean,
    onToggleSelect: () -> Unit,
    onCopy: (String) -> Unit,
) {
    var showCode by rememberSaveable(entry.id) { mutableStateOf(false) }
    GroupCard {
        // Keep the body in its own composable so GroupCardScope's deprecated Column shadow
        // does not capture the layout Column below.
        GroupBlock {
            CatalogCardBody(
                entry = entry,
                showCode = showCode,
                selected = selected,
                onToggleSelect = onToggleSelect,
                onToggleCode = { showCode = !showCode },
                onCopy = onCopy,
            )
        }
    }
}

@Composable
private fun CatalogCardBody(
    entry: CatalogEntry,
    showCode: Boolean,
    selected: Boolean,
    onToggleSelect: () -> Unit,
    onToggleCode: () -> Unit,
    onCopy: (String) -> Unit,
) {
    val shape = styleShapeTile(LocalApkUiStyle.current)
    Column(Modifier.fillMaxWidth().padding(16.dp)) {
        Row(verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = entry.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = entry.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(8.dp))
            Pill(
                text = entry.category,
                container = MaterialTheme.colorScheme.secondaryContainer,
                content = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
        Spacer(Modifier.height(14.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .padding(14.dp),
        ) {
            entry.preview()
        }
        Spacer(Modifier.height(12.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            StyleChip(
                text = if (selected) "已选" else "加入清单",
                selected = selected,
                onClick = onToggleSelect,
            )
            StyleButton(
                text = "复制代码",
                icon = R.drawable.ic_copy,
                primary = true,
                onClick = { onCopy(entry.code) },
            )
            StyleButton(
                text = if (showCode) "收起代码" else "查看代码",
                onClick = onToggleCode,
            )
        }
        if (showCode) {
            Spacer(Modifier.height(10.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                    .horizontalScroll(rememberScrollState())
                    .padding(12.dp),
            ) {
                SelectionContainer {
                    Text(
                        text = entry.code,
                        fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        softWrap = false,
                    )
                }
            }
        }
    }
}

/**
 * Merge the selected entries into one Kotlin file fragment: a header comment followed by each
 * material's title comment and source, separated by blank lines.
 */
internal fun buildSelectionCode(entries: List<CatalogEntry>): String = buildString {
    append("// ApkUiKit 素材库 · 已选 ")
    append(entries.size)
    append(" 项")
    entries.forEach { entry ->
        append("\n\n// ── ")
        append(entry.name)
        append(" · ")
        append(entry.category)
        append(" ──\n// ")
        append(entry.description)
        append("\n")
        append(entry.code)
    }
}

private fun copyToClipboard(context: Context, label: String, text: String) {
    val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    manager.setPrimaryClip(ClipData.newPlainText(label, text))
}
