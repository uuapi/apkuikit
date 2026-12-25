package com.uuapi.apkuikit.catalog

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.uuapi.apkuikit.ApkUiAvatar
import com.uuapi.apkuikit.ApkUiPullRefresh
import com.uuapi.apkuikit.ApkUiScaffold
import com.uuapi.apkuikit.ApkUiState
import com.uuapi.apkuikit.AsyncContent
import com.uuapi.apkuikit.FloatingCapsuleBar
import com.uuapi.apkuikit.FloatingNavItem
import com.uuapi.apkuikit.PageColumn
import com.uuapi.apkuikit.StyleButton
import com.uuapi.apkuikit.StyleChip
import com.uuapi.apkuikit.StyleFilterChipRow
import com.uuapi.apkuikit.StyleIcon
import com.uuapi.apkuikit.StyleSearchField
import com.uuapi.apkuikit.StyleTextField
import com.uuapi.apkuikit.WindowWidthClass
import com.uuapi.apkuikit.rememberWindowWidthClass
import com.uuapi.apkuikit.theme.LocalApkUiStyle
import com.uuapi.apkuikit.theme.styleShapeLg
import com.uuapi.apkuikit.theme.styleShapeTile
import kotlinx.coroutines.delay

/**
 * Catalog entries for round 5: whole-page layout skeletons. Every preview is a real, tappable
 * scaffold rendered inside the card so the frame can be judged in the current skin before copying
 * the full-page snippet into a host app.
 */
val frameworkEntries: List<CatalogEntry> = listOf(
    // ── 界面框架 ────────────────────────────────────────────────
    CatalogEntry(
        id = "framework-home",
        name = "首页框架 · 底栏导航",
        category = CatalogCategory.FRAMEWORKS,
        description = "最常见的首页壳：标题问候 + 通知角标、搜索入口、快捷数据块、最近使用列表，底部悬浮胶囊导航。",
        code = """// 整页首页框架：openNotifications 等业务回调与列表数据替换成你的实现
var selected by rememberSaveable { mutableIntStateOf(0) }
var query by rememberSaveable { mutableStateOf("") }
ApkUiScaffold(
    title = "下午好，林小满",
    subtitle = "今天也来挑点好看的组件",
    actions = {
        IconButton(onClick = { openNotifications() }) {
            Icon(painterResource(R.drawable.ic_notifications), contentDescription = "通知")
        }
    },
    bottomBar = {
        Box(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            FloatingCapsuleBar(
                items = listOf(
                    FloatingNavItem(R.drawable.ic_home, "首页"),
                    FloatingNavItem(R.drawable.ic_search, "发现"),
                    FloatingNavItem(R.drawable.ic_chat, "消息", badge = 2),
                    FloatingNavItem(R.drawable.ic_person, "我的"),
                ),
                selectedIndex = selected,
                onSelect = { selected = it },
            )
        }
    },
) { _ ->
    PageColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 4.dp, bottom = 96.dp),
    ) {
        item {
            StyleSearchField(
                query = query,
                onQueryChange = { query = it },
                placeholder = "搜索组件、模板与素材",
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
        // 快捷入口：Row + 3 个等宽卡片（Modifier.weight(1f)）
        // 最近使用：卡片列表，或 GroupCard + ListRow
    }
}
// 想让底栏随列表滚动自动显隐：rememberBottomBarVisibility() + AnimatedVisibility""",
        preview = { HomeFrameworkPreview() },
    ),
    CatalogEntry(
        id = "framework-top-tabs",
        name = "顶部标签页框架",
        category = CatalogCategory.FRAMEWORKS,
        description = "顶栏 + 固定的顶部标签栏 + 下方内容列表；切换标签只替换内容区，标题栏和标签栏保持不动。",
        code = """// 整页顶部分页框架：标签内容区替换成你的列表或分页组件
var tab by rememberSaveable { mutableIntStateOf(0) }
val tabs = listOf("推荐", "关注", "附近")
ApkUiScaffold(
    title = "发现",
    actions = {
        IconButton(onClick = { openSearch() }) {
            Icon(painterResource(R.drawable.ic_search), contentDescription = "搜索")
        }
    },
) { padding ->
    Column(Modifier.fillMaxSize().padding(top = padding.calculateTopPadding())) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            tabs.forEachIndexed { index, label ->
                val active = index == tab
                Column(
                    Modifier.weight(1f).clickable { tab = index }.padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Box(
                        Modifier
                            .width(if (active) 20.dp else 0.dp)
                            .height(3.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                    )
                }
            }
        }
        PageColumn(
            Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
        ) {
            // 按 tab 渲染当前分区的内容，例如：
            // items(currentList, key = { it.id }) { item -> FeedRow(item) }
            item {
                Text(
                    text = tabs[tab] + " 分区内容",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                )
            }
        }
    }
}""",
        preview = { TopTabsFrameworkPreview() },
    ),
    CatalogEntry(
        id = "framework-drawer",
        name = "侧边抽屉框架",
        category = CatalogCategory.FRAMEWORKS,
        description = "Material 3 抽屉导航：左上角菜单按钮拉出抽屉，选择分区后同步更新顶栏标题与页面内容。",
        code = """// 整页抽屉导航框架：抽屉条目与各分区页面替换成你的结构
val titles = listOf("首页", "收藏", "设置")
var selected by rememberSaveable { mutableIntStateOf(0) }
val drawerState = rememberDrawerState(DrawerValue.Closed)
val scope = rememberCoroutineScope()
ModalNavigationDrawer(
    drawerState = drawerState,
    drawerContent = {
        ModalDrawerSheet {
            Text(
                text = "林小满",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(20.dp),
            )
            titles.forEachIndexed { index, title ->
                NavigationDrawerItem(
                    label = { Text(title) },
                    selected = selected == index,
                    onClick = {
                        selected = index
                        scope.launch { drawerState.close() }
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
                )
            }
        }
    },
) {
    ApkUiScaffold(
        title = titles[selected],
        navigationIcon = {
            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                Icon(painterResource(R.drawable.ic_nav_apps), contentDescription = "菜单")
            }
        },
    ) { padding ->
        PageColumn(Modifier.fillMaxSize().padding(padding)) {
            // 按 selected 渲染对应分区页面
        }
    }
}""",
        preview = { DrawerFrameworkPreview() },
    ),
    CatalogEntry(
        id = "framework-list-detail",
        name = "列表 - 详情分栏框架",
        category = CatalogCategory.FRAMEWORKS,
        description = "窄屏是列表 → 详情两级页面，宽屏自动变成左右双栏；预览按当前窗口宽度切换，点击左侧条目，右侧即时显示详情。",
        code = """// 整页列表-详情框架：窗宽 ≥ 840dp 自动双栏，窄屏在两级页面间切换
val twoPane = rememberWindowWidthClass().paneCount == 2
val devices = listOf(
    "设备 A" to "在线 · 延迟 42 ms",
    "设备 B" to "离线 3 小时",
    "设备 C" to "在线 · 延迟 88 ms",
)
var selectedIndex by rememberSaveable { mutableIntStateOf(-1) }
val detail = devices.getOrNull(selectedIndex)

ApkUiScaffold(
    title = if (!twoPane && detail != null) detail.first else "设备",
    navigationIcon = if (!twoPane && detail != null) {
        {
            IconButton(onClick = { selectedIndex = -1 }) {
                Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = "返回")
            }
        }
    } else {
        null
    },
) { padding ->
    Row(Modifier.fillMaxSize().padding(top = padding.calculateTopPadding())) {
        if (twoPane || detail == null) {
            PageColumn(Modifier.weight(1f), contentPadding = PaddingValues(vertical = 8.dp)) {
                itemsIndexed(devices) { index, device ->
                    ListRow(
                        headline = { RowTitle(device.first) },
                        supporting = { RowSummary(device.second) },
                        onClick = { selectedIndex = index },
                    )
                }
            }
        }
        if (twoPane) {
            VerticalDivider()
            if (detail != null) {
                PageColumn(Modifier.weight(1.3f)) {
                    item { Text(detail.first, modifier = Modifier.padding(20.dp)) }
                }
            } else {
                Box(Modifier.weight(1.3f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                    Text("选择左侧条目查看详情", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else if (detail != null) {
            PageColumn(Modifier.weight(1f)) {
                item { Text(detail.first, modifier = Modifier.padding(20.dp)) }
            }
        }
    }
}""",
        preview = { ListDetailFrameworkPreview() },
    ),
    CatalogEntry(
        id = "framework-search",
        name = "搜索页框架",
        category = CatalogCategory.FRAMEWORKS,
        description = "搜索框固定在顶部，输入时显示历史与热门搜索，提交后切换为结果列表或空态，键盘弹出时内容自动上移。",
        code = """// 整页搜索框架：results 换成你的搜索结果列表
var query by rememberSaveable { mutableStateOf("") }
var submitted by rememberSaveable { mutableStateOf("") }
val history = listOf("液态玻璃", "Bento 布局", "深色模式")
val hot = listOf("动效背景", "配色主题", "底部弹层")

ApkUiScaffold(
    title = "搜索",
    navigationIcon = {
        IconButton(onClick = { if (submitted.isNotBlank()) submitted = "" else back() }) {
            Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = "返回")
        }
    },
    imePadding = true,
) { padding ->
    Column(Modifier.fillMaxSize().padding(top = padding.calculateTopPadding())) {
        StyleSearchField(
            query = query,
            onQueryChange = { query = it },
            placeholder = "搜索组件、模板与素材",
            onSearch = { submitted = query },
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        if (submitted.isBlank()) {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("最近搜索", style = MaterialTheme.typography.titleSmall)
                StyleFilterChipRow(
                    options = history,
                    selected = emptySet(),
                    onSelectionChange = { picked ->
                        picked.firstOrNull()?.let { word ->
                            query = word
                            submitted = word
                        }
                    },
                    multiSelect = false,
                )
                Text("热门搜索", style = MaterialTheme.typography.titleSmall)
                hot.forEachIndexed { index, word ->
                    Text(
                        text = (index + 1).toString() + ". " + word,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { query = word; submitted = word }
                            .padding(vertical = 6.dp),
                    )
                }
            }
        } else {
            val results = listOf<String>() // 替换为你的搜索结果
            PageColumn(Modifier.weight(1f)) {
                if (results.isEmpty()) {
                    item {
                        EmptyState(
                            icon = R.drawable.ic_search,
                            title = "没有找到结果",
                            description = "换个关键词，或检查是否有错别字。",
                        )
                    }
                } else {
                    items(results) { result ->
                        Text(result, modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp))
                    }
                }
            }
        }
    }
}""",
        preview = { SearchFrameworkPreview() },
    ),
    CatalogEntry(
        id = "framework-chat",
        name = "聊天页框架",
        category = CatalogCategory.FRAMEWORKS,
        description = "聊天壳：顶栏显示对方昵称与在线状态、中间气泡消息列表、底部固定输入条；imePadding 让整页随键盘上移。",
        code = """// 整页聊天框架：messages 换成你的消息列表状态（每项含 id / 文本 / 是否自己发送）
// 例如：val messages by viewModel.messages.collectAsStateWithLifecycle()
var draft by rememberSaveable { mutableStateOf("") }
val listState = rememberLazyListState()
LaunchedEffect(messages.size) {
    if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
}

ApkUiScaffold(
    title = "阿澈",
    subtitle = "在线",
    navigationIcon = {
        IconButton(onClick = { back() }) {
            Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = "返回")
        }
    },
    actions = {
        IconButton(onClick = { openMenu() }) {
            Icon(painterResource(R.drawable.ic_more), contentDescription = "更多")
        }
    },
    imePadding = true,
    bottomBar = {
        Row(
            Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            StyleTextField(
                value = draft,
                onValueChange = { draft = it },
                modifier = Modifier.weight(1f),
                placeholder = "发消息…",
            )
            StyleButton(
                text = "发送",
                onClick = {
                    send(draft)
                    draft = ""
                },
                primary = true,
                enabled = draft.isNotBlank(),
            )
        }
    },
) { _ ->
    PageColumn(
        modifier = Modifier.fillMaxSize(),
        state = listState,
        contentPadding = PaddingValues(top = 8.dp, bottom = 84.dp),
    ) {
        // 用 items(messages, key = { it.id }) { message -> ... } 渲染气泡：
        // 自己的消息右对齐（Arrangement.End），对方消息左对齐并配 ApkUiAvatar
    }
}""",
        preview = { ChatFrameworkPreview() },
    ),
    CatalogEntry(
        id = "framework-form",
        name = "表单 · 底部操作栏框架",
        category = CatalogCategory.FRAMEWORKS,
        description = "可滚动的表单内容 + 固定在底部的合计与提交按钮；输入框获得焦点时底部操作栏随键盘上移，始终可点。",
        code = """// 整页表单 + 底部操作栏框架：输入项与提交流程替换成你的业务
var name by rememberSaveable { mutableStateOf("") }
var phone by rememberSaveable { mutableStateOf("") }
var submitting by rememberSaveable { mutableStateOf(false) }

ApkUiScaffold(
    title = "确认订单",
    navigationIcon = {
        IconButton(onClick = { back() }) {
            Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = "返回")
        }
    },
    imePadding = true,
    bottomBar = {
        Row(
            Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column(Modifier.weight(0.6f)) {
                Text("合计", style = MaterialTheme.typography.labelSmall)
                Text("¥218", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            StyleButton(
                text = "提交订单",
                onClick = { submit() },
                primary = true,
                loading = submitting,
                modifier = Modifier.weight(1f),
            )
        }
    },
) { _ ->
    PageColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 8.dp, bottom = 96.dp),
    ) {
        item {
            StyleTextField(
                value = name,
                onValueChange = { name = it },
                label = "收货人",
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            )
        }
        item {
            StyleTextField(
                value = phone,
                onValueChange = { phone = it },
                label = "手机号",
                placeholder = "用于接收取货通知",
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }
        // 更多表单项与门店信息
    }
}""",
        preview = { FormFrameworkPreview() },
    ),
    CatalogEntry(
        id = "framework-async",
        name = "加载 · 空 · 错误状态页框架",
        category = CatalogCategory.FRAMEWORKS,
        description = "一个页面壳接住所有异步状态：骨架加载、下拉刷新、空态、错误重试与离线提示都交给 AsyncContent；预览点刷新或重试会先显示骨架再回到内容。",
        code = """// 整页异步状态框架：state 由 ViewModel 提供，onRetry / onRefresh 接你的加载逻辑
val state by viewModel.state.collectAsStateWithLifecycle()

ApkUiScaffold(
    title = "我的收藏",
    actions = {
        IconButton(onClick = { viewModel.refresh() }) {
            Icon(painterResource(R.drawable.ic_refresh), contentDescription = "刷新")
        }
    },
) { padding ->
    ApkUiPullRefresh(
        isRefreshing = (state as? ApkUiState.Content)?.refreshing == true,
        onRefresh = viewModel::refresh,
        modifier = Modifier.fillMaxSize().padding(top = padding.calculateTopPadding()),
    ) {
        AsyncContent(
            state = state,
            modifier = Modifier.fillMaxSize(),
            onRetry = viewModel::refresh,
        ) { list ->
            PageColumn(Modifier.fillMaxSize()) {
                items(list, key = { it.id }) { item ->
                    Text(item.title, modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp))
                }
            }
        }
    }
}
// ViewModel 返回 ApkUiState：
// ApkUiState.Loading / Content(data, refreshing) / Empty / Error(message) / Offline""",
        preview = { AsyncFrameworkPreview() },
    ),
    CatalogEntry(
        id = "framework-rail",
        name = "响应式导航 · 底栏 / 侧边栏",
        category = CatalogCategory.FRAMEWORKS,
        description = "同一套分区在手机上用底部胶囊导航，窗口宽度达到 600dp 以上自动切换为左侧导航栏（可换成 Material 3 NavigationRail）。",
        code = """// 整页响应式导航框架：窗宽 ≥ 600dp 用左侧导航栏，窄屏用底部胶囊导航
val wide = rememberWindowWidthClass().isAtLeast(WindowWidthClass.MEDIUM)
var selected by rememberSaveable { mutableIntStateOf(0) }
val destinations = listOf(
    Triple(R.drawable.ic_home, "首页", "推荐与最近使用"),
    Triple(R.drawable.ic_search, "发现", "搜索与分类"),
    Triple(R.drawable.ic_chat, "消息", "2 条未读"),
    Triple(R.drawable.ic_person, "我的", "资料与设置"),
)

ApkUiScaffold(
    title = destinations[selected].second,
    subtitle = destinations[selected].third,
    bottomBar = if (wide) {
        null
    } else {
        {
            Box(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                FloatingCapsuleBar(
                    items = destinations.map { FloatingNavItem(it.first, it.second) },
                    selectedIndex = selected,
                    onSelect = { selected = it },
                )
            }
        }
    },
) { padding ->
    Row(Modifier.fillMaxSize().padding(top = padding.calculateTopPadding())) {
        if (wide) {
            Column(
                Modifier.fillMaxHeight().width(84.dp).padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                destinations.forEachIndexed { index, (icon, label, _) ->
                    val active = index == selected
                    Column(
                        Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (active) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent,
                            )
                            .clickable { selected = index }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        StyleIcon(
                            icon = icon,
                            contentDescription = label,
                            modifier = Modifier.size(22.dp),
                            tint = if (active) {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                }
            }
            VerticalDivider()
        }
        PageColumn(
            Modifier.weight(1f).fillMaxHeight(),
            contentPadding = PaddingValues(top = 8.dp, bottom = if (wide) 24.dp else 96.dp),
        ) {
            // 按 selected 渲染对应分区内容
            item { Text(destinations[selected].third) }
        }
    }
}""",
        preview = { RailFrameworkPreview() },
    ),
)

// ── Previews ────────────────────────────────────────────────────

@Composable
private fun FrameworkFrame(height: Dp = 330.dp, content: @Composable () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(height)
            .clip(styleShapeTile(LocalApkUiStyle.current)),
    ) {
        content()
    }
}

@Composable
private fun FrameworkAction(
    icon: Int,
    label: String,
    badge: Boolean = false,
    onClick: () -> Unit = {},
) {
    val scheme = MaterialTheme.colorScheme
    Box(
        Modifier.size(38.dp).clip(CircleShape).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        StyleIcon(icon = icon, contentDescription = label, modifier = Modifier.size(20.dp))
        if (badge) {
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 8.dp, end = 8.dp)
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(scheme.error),
            )
        }
    }
}

@Composable
private fun FrameworkMenuButton(onClick: () -> Unit) {
    val tint = MaterialTheme.colorScheme.onSurface
    Box(
        Modifier.size(38.dp).clip(CircleShape).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            repeat(3) { index ->
                Box(
                    Modifier
                        .width(if (index == 1) 12.dp else 16.dp)
                        .height(2.dp)
                        .clip(CircleShape)
                        .background(tint),
                )
            }
        }
    }
}

@Composable
private fun FrameworkQuickTile(label: String, value: String, icon: Int, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier
            .clip(styleShapeTile(LocalApkUiStyle.current))
            .background(scheme.surfaceContainerLow)
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        StyleIcon(icon = icon, contentDescription = null, tint = scheme.primary, modifier = Modifier.size(20.dp))
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
    }
}

@Composable
private fun FrameworkRecentCard() {
    val scheme = MaterialTheme.colorScheme
    val rows = listOf(
        Triple(R.drawable.ic_home, "首页框架", "底栏导航 + 搜索 + 快捷入口"),
        Triple(R.drawable.ic_calendar, "周日历条", "一周日程一览"),
    )
    Column(
        Modifier
            .fillMaxWidth()
            .clip(styleShapeLg(LocalApkUiStyle.current))
            .background(scheme.surfaceContainerLow)
            .padding(vertical = 4.dp),
    ) {
        rows.forEachIndexed { index, (icon, title, summary) ->
            if (index > 0) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(start = 56.dp, end = 14.dp)
                        .height(1.dp)
                        .background(scheme.outlineVariant.copy(alpha = 0.5f)),
                )
            }
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    Modifier.size(32.dp).clip(RoundedCornerShape(10.dp)).background(scheme.secondaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    StyleIcon(icon = icon, contentDescription = null, tint = scheme.onSecondaryContainer, modifier = Modifier.size(18.dp))
                }
                Column(Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    Text(
                        text = summary,
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                StyleIcon(R.drawable.ic_chevron_right, contentDescription = null, tint = scheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun HomeFrameworkPreview() {
    val toast = LocalCatalogToast.current
    var selected by rememberSaveable { mutableIntStateOf(0) }
    var query by rememberSaveable { mutableStateOf("") }
    val items = listOf(
        FloatingNavItem(R.drawable.ic_home, "首页"),
        FloatingNavItem(R.drawable.ic_search, "发现"),
        FloatingNavItem(R.drawable.ic_chat, "消息", badge = 2),
        FloatingNavItem(R.drawable.ic_person, "我的"),
    )
    FrameworkFrame {
        ApkUiScaffold(
            title = "下午好，林小满",
            subtitle = "今天也来挑点好看的组件",
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets(0),
            actions = { FrameworkAction(R.drawable.ic_notifications, "通知", badge = true) { toast.info("示例：打开通知") } },
            bottomBar = {
                Box(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    FloatingCapsuleBar(items = items, selectedIndex = selected, onSelect = { selected = it })
                }
            },
        ) { padding ->
            PageColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = padding.calculateTopPadding() + 4.dp, bottom = 96.dp),
            ) {
                item {
                    StyleSearchField(
                        query = query,
                        onQueryChange = { query = it },
                        placeholder = "搜索组件、模板与素材",
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
                item {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        FrameworkQuickTile("待办", "3", R.drawable.ic_calendar, Modifier.weight(1f))
                        FrameworkQuickTile("收藏", "12", R.drawable.ic_heart, Modifier.weight(1f))
                        FrameworkQuickTile("消息", "2", R.drawable.ic_chat, Modifier.weight(1f))
                    }
                }
                item {
                    Column(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text("最近使用", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        FrameworkRecentCard()
                    }
                }
            }
        }
    }
}

@Composable
private fun TopTabsFrameworkPreview() {
    val scheme = MaterialTheme.colorScheme
    val toast = LocalCatalogToast.current
    var selected by rememberSaveable { mutableIntStateOf(0) }
    val tabs = listOf("推荐", "关注", "附近")
    val rows = when (selected) {
        0 -> listOf(
            Triple("液态玻璃卡片", "毛玻璃质感，适合内容卡片", R.drawable.ic_star),
            Triple("Bento 数据卡", "信息分区，一屏看清关键指标", R.drawable.ic_trending),
            Triple("标签栏导航", "顶部分页，左右切换内容", R.drawable.ic_bookmark),
        )
        1 -> listOf(
            Triple("林小满", "刚刚收藏了 3 个组件", R.drawable.ic_heart),
            Triple("阿澈", "发布了新的配色预设", R.drawable.ic_palette),
            Triple("小北", "订阅了你的素材合集", R.drawable.ic_person),
        )
        else -> listOf(
            Triple("附近的设计店", "1.2 km · 营业到 22:00", R.drawable.ic_location),
            Triple("共享工坊", "480 m · 可预约工位", R.drawable.ic_home),
            Triple("艺术书角", "2.6 km · 周末有分享会", R.drawable.ic_bookmark),
        )
    }
    FrameworkFrame {
        ApkUiScaffold(
            title = "发现",
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets(0),
            actions = { FrameworkAction(R.drawable.ic_search, "搜索") { toast.info("示例：打开搜索") } },
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(top = padding.calculateTopPadding())) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    tabs.forEachIndexed { index, label ->
                        val active = index == selected
                        Column(
                            Modifier
                                .weight(1f)
                                .clickable { selected = index }
                                .padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (active) scheme.primary else scheme.onSurfaceVariant,
                            )
                            Box(
                                Modifier
                                    .width(if (active) 20.dp else 0.dp)
                                    .height(3.dp)
                                    .clip(CircleShape)
                                    .background(scheme.primary),
                            )
                        }
                    }
                }
                PageColumn(
                    Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(top = 8.dp, bottom = 12.dp),
                ) {
                    rows.forEach { (title, summary, icon) ->
                        item {
                            Row(
                                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(
                                    Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(scheme.secondaryContainer),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    StyleIcon(icon = icon, contentDescription = null, tint = scheme.onSecondaryContainer, modifier = Modifier.size(18.dp))
                                }
                                Column(Modifier.weight(1f)) {
                                    Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                    Text(
                                        text = summary,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = scheme.onSurfaceVariant,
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

@Composable
private fun DrawerFrameworkPreview() {
    val scheme = MaterialTheme.colorScheme
    val toast = LocalCatalogToast.current
    var open by rememberSaveable { mutableStateOf(false) }
    var selected by rememberSaveable { mutableIntStateOf(0) }
    val items = listOf(
        Triple(R.drawable.ic_home, "首页", "推荐与最近使用"),
        Triple(R.drawable.ic_heart, "收藏", "12 个已收藏"),
        Triple(R.drawable.ic_settings, "设置", "外观与偏好"),
    )
    FrameworkFrame {
        ApkUiScaffold(
            title = items[selected].second,
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets(0),
            navigationIcon = { FrameworkMenuButton { open = true } },
            actions = { FrameworkAction(R.drawable.ic_search, "搜索") { toast.info("示例：打开搜索") } },
        ) { padding ->
            PageColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = padding.calculateTopPadding() + 8.dp, bottom = 16.dp),
            ) {
                item {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clip(styleShapeLg(LocalApkUiStyle.current))
                            .background(scheme.surfaceContainerLow)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text("点左上角菜单打开抽屉", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = "抽屉从左侧滑出，选中分区后页面标题同步更新。",
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(4.dp))
                        StyleButton(text = "打开抽屉", onClick = { open = true }, primary = true)
                    }
                }
                item {
                    Column(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(items[selected].second + "内容", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        FrameworkRecentCard()
                    }
                }
            }
        }
        AnimatedVisibility(visible = open, enter = fadeIn(), exit = fadeOut()) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.4f))
                    .clickable { open = false },
            )
        }
        AnimatedVisibility(
            visible = open,
            enter = slideInHorizontally { -it },
            exit = slideOutHorizontally { -it },
        ) {
            Column(
                Modifier
                    .fillMaxHeight()
                    .width(200.dp)
                    .background(scheme.surfaceContainerLow)
                    .padding(horizontal = 12.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ApkUiAvatar(name = "林小满", size = 36.dp)
                    Column {
                        Text("林小满", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text("@xiaoman", style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
                    }
                }
                Spacer(Modifier.height(6.dp))
                items.forEachIndexed { index, (icon, title, summary) ->
                    val active = index == selected
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (active) scheme.secondaryContainer else Color.Transparent)
                            .clickable { selected = index; open = false }
                            .padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        StyleIcon(
                            icon = icon,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = if (active) scheme.onSecondaryContainer else scheme.onSurfaceVariant,
                        )
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (active) scheme.onSecondaryContainer else scheme.onSurface,
                            )
                            Text(
                                text = summary,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) scheme.onSecondaryContainer else scheme.onSurfaceVariant,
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

@Composable
private fun FrameworkDeviceDetail(name: String, summary: String) {
    val scheme = MaterialTheme.colorScheme
    val toast = LocalCatalogToast.current
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(scheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                StyleIcon(icon = R.drawable.ic_dashboard, contentDescription = null, tint = scheme.onPrimaryContainer, modifier = Modifier.size(22.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(summary, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
            }
        }
        Column(
            Modifier
                .fillMaxWidth()
                .clip(styleShapeLg(LocalApkUiStyle.current))
                .background(scheme.surfaceContainerLow)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf("固件版本" to "2.4.1", "上次同步" to "2 分钟前", "信号强度" to "-48 dBm").forEach { (label, value) ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(label, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
                    Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StyleButton(text = "断开连接", onClick = { toast.info("示例：断开连接") }, modifier = Modifier.weight(1f))
            StyleButton(text = "查看日志", onClick = { toast.info("示例：查看日志") }, primary = true, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun ListDetailFrameworkPreview() {
    val scheme = MaterialTheme.colorScheme
    val twoPane = rememberWindowWidthClass().paneCount == 2
    var selectedId by rememberSaveable { mutableStateOf("") }
    val devices = listOf(
        Triple("dev-a", "设备 A", "在线 · 延迟 42 ms"),
        Triple("dev-b", "设备 B", "离线 3 小时"),
        Triple("dev-c", "设备 C", "在线 · 延迟 88 ms"),
        Triple("dev-d", "设备 D", "固件待更新"),
    )
    val detail = devices.firstOrNull { it.first == selectedId }
    FrameworkFrame {
        ApkUiScaffold(
            title = if (twoPane) "设备" else detail?.second ?: "设备",
            subtitle = if (twoPane) "窗宽 ≥ 840dp 双栏 · 点击左侧切换详情" else null,
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets(0),
            navigationIcon = if (!twoPane && detail != null) {
                { FrameworkAction(R.drawable.ic_arrow_back, "返回") { selectedId = "" } }
            } else {
                null
            },
        ) { padding ->
            Row(Modifier.fillMaxSize().padding(top = padding.calculateTopPadding())) {
                if (twoPane || detail == null) {
                    PageColumn(
                        Modifier.weight(1f).fillMaxHeight(),
                        contentPadding = PaddingValues(vertical = 8.dp),
                    ) {
                        items(devices, key = { it.first }) { device ->
                            val active = device.first == selectedId
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 3.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (active) scheme.secondaryContainer else Color.Transparent)
                                    .clickable { selectedId = device.first }
                                    .padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(
                                    Modifier.size(32.dp).clip(RoundedCornerShape(10.dp)).background(scheme.surfaceContainerHigh),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    StyleIcon(icon = R.drawable.ic_dashboard, contentDescription = null, modifier = Modifier.size(18.dp))
                                }
                                Column(Modifier.weight(1f)) {
                                    Text(device.second, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                    Text(device.third, style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
                                }
                                StyleIcon(R.drawable.ic_chevron_right, contentDescription = null, tint = scheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
                if (twoPane) {
                    Box(Modifier.width(1.dp).fillMaxHeight().background(scheme.outlineVariant.copy(alpha = 0.5f)))
                    if (detail != null) {
                        PageColumn(Modifier.weight(1.3f).fillMaxHeight(), contentPadding = PaddingValues(top = 8.dp, bottom = 16.dp)) {
                            item { FrameworkDeviceDetail(detail.second, detail.third) }
                        }
                    } else {
                        Box(Modifier.weight(1.3f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                            Text("选择左侧设备查看详情", style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
                        }
                    }
                } else if (detail != null) {
                    PageColumn(Modifier.weight(1f).fillMaxHeight(), contentPadding = PaddingValues(top = 8.dp, bottom = 16.dp)) {
                        item { FrameworkDeviceDetail(detail.second, detail.third) }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchFrameworkPreview() {
    val scheme = MaterialTheme.colorScheme
    var query by rememberSaveable { mutableStateOf("") }
    var submitted by rememberSaveable { mutableStateOf("") }
    val history = listOf("液态玻璃", "Bento 布局", "深色模式")
    val hot = listOf("动效背景", "配色主题", "底部弹层", "骨架屏", "页面模板")
    val allResults = listOf(
        Triple("液态玻璃卡片", "毛玻璃质感的内容卡片", R.drawable.ic_star),
        Triple("骨架屏列表", "加载中的占位行", R.drawable.ic_nav_timeline),
        Triple("底部弹层", "操作面板与确认对话框", R.drawable.ic_more),
    )
    val results = allResults.filter { it.first.contains(submitted) || it.second.contains(submitted) }
    FrameworkFrame {
        ApkUiScaffold(
            title = "搜索",
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets(0),
            navigationIcon = {
                FrameworkAction(R.drawable.ic_arrow_back, "返回") {
                    if (submitted.isNotBlank()) submitted = "" else query = ""
                }
            },
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(top = padding.calculateTopPadding())) {
                StyleSearchField(
                    query = query,
                    onQueryChange = { query = it },
                    placeholder = "搜索组件、模板与素材",
                    onSearch = { submitted = query.ifBlank { "液态玻璃" } },
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                if (submitted.isBlank()) {
                    Column(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text("最近搜索", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            history.forEach { word ->
                                StyleChip(text = word, selected = false, onClick = { query = word; submitted = word })
                            }
                        }
                        Text("热门搜索", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        hot.take(4).forEachIndexed { index, word ->
                            Row(
                                Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable { query = word; submitted = word }.padding(vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = (index + 1).toString(),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (index < 3) scheme.primary else scheme.onSurfaceVariant,
                                    modifier = Modifier.width(24.dp),
                                )
                                Text(word, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                StyleIcon(R.drawable.ic_trending, contentDescription = null, tint = scheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                } else {
                    PageColumn(Modifier.weight(1f).fillMaxWidth(), contentPadding = PaddingValues(top = 8.dp, bottom = 12.dp)) {
                        item {
                            Text(
                                text = "“" + submitted + "” 的搜索结果",
                                style = MaterialTheme.typography.labelMedium,
                                color = scheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                            )
                        }
                        if (results.isEmpty()) {
                            item {
                                Column(
                                    Modifier.fillMaxWidth().padding(vertical = 28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    StyleIcon(R.drawable.ic_search, contentDescription = null, tint = scheme.onSurfaceVariant, modifier = Modifier.size(28.dp))
                                    Text("没有找到结果", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                    Text("换个关键词试试，比如「玻璃」", style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
                                }
                            }
                        } else {
                            items(results) { result ->
                                Row(
                                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Box(
                                        Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(scheme.secondaryContainer),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        StyleIcon(icon = result.third, contentDescription = null, tint = scheme.onSecondaryContainer, modifier = Modifier.size(18.dp))
                                    }
                                    Column(Modifier.weight(1f)) {
                                        Text(result.first, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                        Text(result.second, style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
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

private data class FrameworkChatMessage(val mine: Boolean, val text: String)

private val FrameworkChatSaver = listSaver<List<FrameworkChatMessage>, String>(
    save = { messages -> messages.map { (if (it.mine) "1|" else "0|") + it.text } },
    restore = { raw -> raw.map { item -> FrameworkChatMessage(item.startsWith("1|"), item.substringAfter("|")) } },
)

@Composable
private fun ChatFrameworkPreview() {
    val scheme = MaterialTheme.colorScheme
    val toast = LocalCatalogToast.current
    var draft by rememberSaveable { mutableStateOf("") }
    var sent by rememberSaveable(stateSaver = FrameworkChatSaver) { mutableStateOf(emptyList<FrameworkChatMessage>()) }
    val baseMessages = listOf(
        FrameworkChatMessage(false, "周末的设计分享会你去吗？"),
        FrameworkChatMessage(true, "去呀，几点开始？"),
        FrameworkChatMessage(false, "下午两点，在共享工坊。"),
    )
    val messages = baseMessages + sent
    val listState = rememberLazyListState()
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
    }
    FrameworkFrame {
        ApkUiScaffold(
            title = "阿澈",
            subtitle = "在线",
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets(0),
            navigationIcon = { FrameworkAction(R.drawable.ic_arrow_back, "返回") },
            actions = { FrameworkAction(R.drawable.ic_more, "更多") { toast.info("示例：更多操作") } },
            bottomBar = {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(scheme.surface)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    StyleIcon(R.drawable.ic_add, contentDescription = "更多", modifier = Modifier.size(22.dp))
                    StyleTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        modifier = Modifier.weight(1f),
                        placeholder = "发消息…",
                    )
                    StyleButton(
                        text = "发送",
                        onClick = {
                            if (draft.isNotBlank()) {
                                sent = sent + FrameworkChatMessage(true, draft.trim())
                                draft = ""
                            }
                        },
                        primary = true,
                        enabled = draft.isNotBlank(),
                    )
                }
            },
        ) { padding ->
            PageColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = padding.calculateTopPadding() + 6.dp, bottom = 78.dp),
                state = listState,
            ) {
                items(messages) { message ->
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
                        horizontalArrangement = if (message.mine) Arrangement.End else Arrangement.Start,
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        if (!message.mine) {
                            ApkUiAvatar(name = "阿澈", size = 28.dp)
                            Spacer(Modifier.width(6.dp))
                        }
                        Box(
                            Modifier
                                .widthIn(max = 190.dp)
                                .clip(styleShapeLg(LocalApkUiStyle.current))
                                .background(if (message.mine) scheme.primary else scheme.surfaceContainerLow)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                        ) {
                            Text(
                                text = message.text,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (message.mine) scheme.onPrimary else scheme.onSurface,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FormFrameworkPreview() {
    val scheme = MaterialTheme.colorScheme
    val toast = LocalCatalogToast.current
    var name by rememberSaveable { mutableStateOf("林小满") }
    var phone by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }
    var submitting by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(submitting) {
        if (submitting) {
            delay(900)
            submitting = false
            toast.success("订单已提交（示例）")
        }
    }
    FrameworkFrame {
        ApkUiScaffold(
            title = "确认订单",
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets(0),
            navigationIcon = { FrameworkAction(R.drawable.ic_arrow_back, "返回") },
            bottomBar = {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(scheme.surfaceContainerHigh)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Column(Modifier.weight(0.6f)) {
                        Text("合计", style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
                        Text("¥218", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    StyleButton(
                        text = "提交订单",
                        onClick = { submitting = true },
                        primary = true,
                        loading = submitting,
                        modifier = Modifier.weight(1f),
                    )
                }
            },
        ) { padding ->
            PageColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = padding.calculateTopPadding() + 4.dp, bottom = 84.dp),
            ) {
                item {
                    Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        StyleTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = "收货人",
                            modifier = Modifier.fillMaxWidth(),
                        )
                        StyleTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = "手机号",
                            placeholder = "用于接收取货通知",
                            modifier = Modifier.fillMaxWidth(),
                        )
                        StyleTextField(
                            value = note,
                            onValueChange = { note = it },
                            label = "备注",
                            placeholder = "口味、包装或其他要求",
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(styleShapeLg(LocalApkUiStyle.current))
                                .background(scheme.surfaceContainerLow)
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            StyleIcon(R.drawable.ic_location, contentDescription = null, tint = scheme.primary, modifier = Modifier.size(20.dp))
                            Column(Modifier.weight(1f)) {
                                Text("取货门店", style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
                                Text("共享工坊 · 1 号柜台", style = MaterialTheme.typography.bodyMedium)
                            }
                            StyleIcon(R.drawable.ic_chevron_right, contentDescription = null, tint = scheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AsyncFrameworkPreview() {
    val scheme = MaterialTheme.colorScheme
    var step by rememberSaveable { mutableIntStateOf(1) }
    var refreshing by rememberSaveable { mutableStateOf(false) }
    val labels = listOf("加载中", "有内容", "空", "出错", "离线")
    val state: ApkUiState<List<String>> = when (step) {
        0 -> ApkUiState.Loading
        1 -> ApkUiState.Content(listOf("首页框架", "顶部标签页", "侧边抽屉"))
        2 -> ApkUiState.Empty
        3 -> ApkUiState.Error("网络开小差了，请稍后重试")
        else -> ApkUiState.Offline
    }
    val shown: ApkUiState<List<String>> = when (state) {
        is ApkUiState.Content -> if (refreshing) state.copy(refreshing = true) else state
        else -> state
    }
    LaunchedEffect(refreshing) {
        if (refreshing) {
            delay(900)
            refreshing = false
        }
    }
    LaunchedEffect(step) {
        if (step == 0) {
            delay(900)
            step = 1
        }
    }
    FrameworkFrame {
        ApkUiScaffold(
            title = "我的收藏",
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets(0),
            actions = { FrameworkAction(R.drawable.ic_refresh, "刷新") { step = 0 } },
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(top = padding.calculateTopPadding())) {
                StyleFilterChipRow(
                    options = labels,
                    selected = setOf(labels[step]),
                    onSelectionChange = { next ->
                        next.firstOrNull()?.let { label -> step = labels.indexOf(label) }
                    },
                    multiSelect = false,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                )
                Box(Modifier.weight(1f).fillMaxWidth()) {
                    ApkUiPullRefresh(isRefreshing = refreshing, onRefresh = { refreshing = true }) {
                        AsyncContent(
                            state = shown,
                            modifier = Modifier.fillMaxSize(),
                            onRetry = { step = 0 },
                        ) { list ->
                            PageColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(top = 4.dp, bottom = 12.dp)) {
                                items(list) { label ->
                                    Row(
                                        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Box(
                                            Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(scheme.secondaryContainer),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            StyleIcon(icon = R.drawable.ic_bookmark, contentDescription = null, tint = scheme.onSecondaryContainer, modifier = Modifier.size(18.dp))
                                        }
                                        Column(Modifier.weight(1f)) {
                                            Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                            Text("已收藏 · 刚刚更新", style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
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
}

@Composable
private fun RailFrameworkPreview() {
    val scheme = MaterialTheme.colorScheme
    var selected by rememberSaveable { mutableIntStateOf(0) }
    val destinations = listOf(
        Triple(R.drawable.ic_home, "首页", "推荐与最近使用"),
        Triple(R.drawable.ic_search, "发现", "搜索与分类"),
        Triple(R.drawable.ic_chat, "消息", "2 条未读"),
        Triple(R.drawable.ic_person, "我的", "资料与设置"),
    )
    val wide = rememberWindowWidthClass().isAtLeast(WindowWidthClass.MEDIUM)
    FrameworkFrame {
        ApkUiScaffold(
            title = destinations[selected].second,
            subtitle = destinations[selected].third,
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets(0),
            bottomBar = if (wide) {
                null
            } else {
                {
                    Box(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        FloatingCapsuleBar(
                            items = destinations.map { FloatingNavItem(it.first, it.second) },
                            selectedIndex = selected,
                            onSelect = { selected = it },
                        )
                    }
                }
            },
        ) { padding ->
            Row(Modifier.fillMaxSize().padding(top = padding.calculateTopPadding())) {
                if (wide) {
                    Column(
                        Modifier.fillMaxHeight().width(78.dp).padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        destinations.forEachIndexed { index, (icon, label, _) ->
                            val active = index == selected
                            Column(
                                Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (active) scheme.secondaryContainer else Color.Transparent)
                                    .clickable { selected = index }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                StyleIcon(
                                    icon = icon,
                                    contentDescription = label,
                                    modifier = Modifier.size(22.dp),
                                    tint = if (active) scheme.onSecondaryContainer else scheme.onSurfaceVariant,
                                )
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) scheme.onSecondaryContainer else scheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                    Box(Modifier.width(1.dp).fillMaxHeight().background(scheme.outlineVariant.copy(alpha = 0.5f)))
                }
                PageColumn(
                    Modifier.weight(1f).fillMaxHeight(),
                    contentPadding = PaddingValues(top = 8.dp, bottom = if (wide) 16.dp else 96.dp),
                ) {
                    item {
                        Column(
                            Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            FrameworkRecentCard()
                            Text(
                                text = if (wide) {
                                    "窗宽 ≥ 600dp：左侧导航栏承载分区，内容区获得更多横向空间。"
                                } else {
                                    "窄屏：底部胶囊导航承载同样的分区，标题和内容不变。"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}
