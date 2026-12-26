package com.uuapi.apkuikit.catalog

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.uuapi.apkuikit.ApkUiAvatar
import com.uuapi.apkuikit.ApkUiImagePlaceholder
import com.uuapi.apkuikit.Pill
import com.uuapi.apkuikit.StyleButton
import com.uuapi.apkuikit.StyleCheckbox
import com.uuapi.apkuikit.StyleChip
import com.uuapi.apkuikit.StyleIcon
import com.uuapi.apkuikit.StyleRadioButton
import com.uuapi.apkuikit.StyleSlider
import com.uuapi.apkuikit.StyleTextField
import com.uuapi.apkuikit.theme.LocalApkUiStyle
import com.uuapi.apkuikit.theme.styleShapeLg
import com.uuapi.apkuikit.theme.styleShapeTile
import java.util.Locale

/** Catalog entries added in round 4: the remaining everyday APK building blocks. */
val kitEntries: List<CatalogEntry> = listOf(
    // ── 输入与选择 ──────────────────────────────────────────────
    CatalogEntry(
        id = "kit-otp-input",
        name = "验证码输入框",
        category = CatalogCategory.INPUT,
        description = "6 位方格验证码输入：自动数字过滤与高亮当前格，适合登录、注册与安全验证。",
        code = """var code by remember { mutableStateOf("") }
BasicTextField(
    value = code,
    onValueChange = { next ->
        if (next.length <= 6 && next.all { it.isDigit() }) code = next
    },
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
    singleLine = true,
    modifier = Modifier.fillMaxWidth(),
    decorationBox = { innerTextField ->
        Box {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(6) { index ->
                    val char = code.getOrNull(index)?.toString().orEmpty()
                    val active = index == code.length
                    Box(
                        Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (active) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceContainerHigh,
                            )
                            .border(
                                1.dp,
                                if (active) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outlineVariant,
                                RoundedCornerShape(12.dp),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(char, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            Box(Modifier.size(1.dp)) { innerTextField() }
        }
    },
)""",
        preview = { OtpInputPreview() },
    ),
    CatalogEntry(
        id = "kit-tag-input",
        name = "标签编辑器",
        category = CatalogCategory.INPUT,
        description = "已选标签用可点击胶囊展示，下方输入框回车即可添加，适合笔记分类、兴趣选择与筛选条件。",
        code = """var draft by remember { mutableStateOf("") }
var tags by remember { mutableStateOf(listOf("设计", "动效")) }
Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        tags.forEach { tag ->
            StyleChip(text = tag, selected = true, onClick = { tags = tags - tag })
        }
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StyleTextField(
            value = draft,
            onValueChange = { draft = it },
            placeholder = "输入标签",
            modifier = Modifier.weight(1f),
        )
        StyleButton(
            text = "添加",
            onClick = {
                val value = draft.trim()
                if (value.isNotEmpty() && value !in tags) tags = tags + value
                draft = ""
            },
            enabled = draft.isNotBlank(),
            primary = true,
        )
    }
}""",
        preview = { TagInputPreview() },
    ),
    CatalogEntry(
        id = "kit-date-time-picker",
        name = "日期与时间选择",
        category = CatalogCategory.INPUT,
        description = "两个可点击字段分别呼出 Material 3 日期面板与时间面板，确认后回填到页面状态。",
        code = """var showDate by remember { mutableStateOf(false) }
var showTime by remember { mutableStateOf(false) }
var dateLabel by remember { mutableStateOf("2026-12-25") }
var timeLabel by remember { mutableStateOf("09:30") }
val dateState = rememberDatePickerState()
val timeState = rememberTimePickerState(initialHour = 9, initialMinute = 30, is24Hour = true)

// 日期：点击字段打开 DatePickerDialog
if (showDate) {
    DatePickerDialog(
        onDismissRequest = { showDate = false },
        confirmButton = {
            StyleButton(
                text = "确定",
                onClick = {
                    dateState.selectedDateMillis?.let { millis ->
                        dateLabel = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
                            .format(java.util.Date(millis))
                    }
                    showDate = false
                },
                primary = true,
            )
        },
        dismissButton = { StyleButton(text = "取消", onClick = { showDate = false }) },
    ) {
        DatePicker(state = dateState)
    }
}

// 时间：在 Dialog 里放 TimePicker
if (showTime) {
    Dialog(onDismissRequest = { showTime = false }) {
        Surface(shape = styleShapeLg(LocalApkUiStyle.current), color = MaterialTheme.colorScheme.surface) {
            Column(
                Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text("选择时间", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                TimePicker(state = timeState)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    StyleButton(text = "取消", onClick = { showTime = false })
                    Spacer(Modifier.width(8.dp))
                    StyleButton(
                        text = "确定",
                        onClick = {
                            timeLabel = String.format("%02d:%02d", timeState.hour, timeState.minute)
                            showTime = false
                        },
                        primary = true,
                    )
                }
            }
        }
    }
}""",
        preview = { DateTimePickerPreview() },
    ),

    // ── 列表与设置 ──────────────────────────────────────────────
    CatalogEntry(
        id = "kit-data-table",
        name = "数据表格 · 排行榜",
        category = CatalogCategory.LIST,
        description = "带表头与高亮首行的轻量数据表，可直接用于排行榜、报表与明细列表。",
        code = """val rows = listOf(
    Triple("1", "晨间慢跑", "5.2 km"),
    Triple("2", "夜间骑行", "12.8 km"),
    Triple("3", "周末徒步", "8.6 km"),
)
Column(
    Modifier
        .fillMaxWidth()
        .clip(styleShapeLg(LocalApkUiStyle.current))
        .background(MaterialTheme.colorScheme.surfaceContainerLow)
        .padding(12.dp),
) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp)) {
        Text("#", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(28.dp))
        Text("项目", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
        Text("距离", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    rows.forEachIndexed { index, (rank, title, value) ->
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(
                    if (index == 0) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                    else Color.Transparent,
                )
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                rank,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = if (index == 0) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.width(28.dp),
            )
            Text(title, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
        }
    }
}""",
        preview = { DataTablePreview() },
    ),

    // ── 反馈与状态 ──────────────────────────────────────────────
    CatalogEntry(
        id = "kit-ring-progress",
        name = "环形进度",
        category = CatalogCategory.FEEDBACK,
        description = "Canvas 绘制的圆环进度：主题色渐变、圆头笔帽与中心百分比，适合目标打卡与健康数据。",
        code = """var progress by remember { mutableFloatStateOf(0.72f) }
Box(Modifier.size(120.dp), contentAlignment = Alignment.Center) {
    Canvas(Modifier.fillMaxSize()) {
        val stroke = 12.dp.toPx()
        val inset = stroke / 2f
        val arcSize = Size(size.width - stroke, size.height - stroke)
        val topLeft = Offset(inset, inset)
        drawArc(
            color = MaterialTheme.colorScheme.surfaceContainerHighest,
            startAngle = -90f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke),
        )
        drawArc(
            brush = Brush.sweepGradient(
                listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.tertiary, MaterialTheme.colorScheme.primary),
            ),
            startAngle = -90f,
            sweepAngle = 360f * progress,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Round),
        )
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = (progress * 100).toInt().toString() + "%",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )
        Text("本周目标", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}""",
        preview = { RingProgressPreview() },
    ),
    CatalogEntry(
        id = "kit-timeline",
        name = "时间线",
        category = CatalogCategory.FEEDBACK,
        description = "纵向时间线：已完成的节点用主色圆点 + 连线，未完成节点为空心圆，适合物流、订单与审批进度。",
        code = """val steps = listOf(
    Triple("已下单", "12-24 20:15", true),
    Triple("已发货", "12-25 09:30", true),
    Triple("运输中", "预计今天送达", true),
    Triple("已签收", "等待中", false),
)
Column {
    steps.forEachIndexed { index, (title, time, done) ->
        Row(Modifier.fillMaxWidth()) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(
                            if (done) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceContainerHighest,
                        )
                        .then(
                            if (done) Modifier
                            else Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
                        ),
                )
                if (index < steps.lastIndex) {
                    Box(
                        Modifier
                            .width(2.dp)
                            .height(34.dp)
                            .background(
                                if (done) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                                else MaterialTheme.colorScheme.outlineVariant,
                            ),
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.padding(bottom = if (index < steps.lastIndex) 12.dp else 0.dp)) {
                Text(
                    title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (done) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (done) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(time, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}""",
        preview = { TimelinePreview() },
    ),

    // ── 展示与媒体 ──────────────────────────────────────────────
    CatalogEntry(
        id = "kit-photo-grid",
        name = "九宫格图片",
        category = CatalogCategory.MEDIA,
        description = "三列等宽图片网格，首格右下角可叠数量角标，适合相册、动态与商品详情。",
        code = """Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    repeat(3) { row ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(3) { col ->
                val index = row * 3 + col + 1
                Box(Modifier.weight(1f)) {
                    ApkUiImagePlaceholder(
                        modifier = Modifier.fillMaxWidth().aspectRatio(1f),
                        contentDescription = "图片 " + index,
                    )
                    if (index == 1) {
                        Box(
                            Modifier
                                .align(Alignment.BottomEnd)
                                .padding(4.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.Black.copy(alpha = 0.55f))
                                .padding(horizontal = 5.dp, vertical = 2.dp),
                        ) {
                            Text("共 9 张", style = MaterialTheme.typography.labelSmall, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}""",
        preview = { PhotoGridPreview() },
    ),
    CatalogEntry(
        id = "kit-video-card",
        name = "视频封面卡",
        category = CatalogCategory.MEDIA,
        description = "16:9 渐变封面 + 居中播放按钮 + 时长角标 + 标题与播放量，视频列表与详情页通用。",
        code = """Column(
    Modifier
        .fillMaxWidth()
        .clip(styleShapeLg(LocalApkUiStyle.current))
        .background(MaterialTheme.colorScheme.surfaceContainerLow)
        .padding(10.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(120.dp)
            .clip(styleShapeTile(LocalApkUiStyle.current))
            .background(
                Brush.linearGradient(
                    listOf(MaterialTheme.colorScheme.tertiary, MaterialTheme.colorScheme.primary),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.size(44.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.35f)),
            contentAlignment = Alignment.Center,
        ) {
            StyleIcon(R.drawable.ic_play, contentDescription = "播放", tint = Color.White, modifier = Modifier.size(24.dp))
        }
        Box(
            Modifier
                .align(Alignment.BottomEnd)
                .padding(8.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.Black.copy(alpha = 0.55f))
                .padding(horizontal = 6.dp, vertical = 2.dp),
        ) {
            Text("12:45", style = MaterialTheme.typography.labelSmall, color = Color.White)
        }
    }
    Text("十分钟看懂四套皮肤主题接入", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1)
    Text("1.2 万次播放 · 3 天前", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}""",
        preview = { VideoCardPreview() },
    ),
    CatalogEntry(
        id = "kit-qr-card",
        name = "二维码名片",
        category = CatalogCategory.MEDIA,
        description = "Canvas 绘制的二维码占位卡：头像居中、昵称与提示文字，接真实库后替换绘制即可。",
        code = """// 占位二维码：21x21 模块 + 三个定位角
Canvas(Modifier.size(140.dp)) {
    val cells = 21
    val cell = size.minDimension / cells
    val fg = Color(0xFF111111)
    for (x in 0 until cells) {
        for (y in 0 until cells) {
            val finder = (x < 7 && y < 7) || (x >= cells - 7 && y < 7) || (x < 7 && y >= cells - 7)
            val on = if (finder) {
                val lx = if (x >= cells - 7) x - (cells - 7) else x
                val ly = if (y >= cells - 7) y - (cells - 7) else y
                lx == 0 || lx == 6 || ly == 0 || ly == 6 || (lx in 2..4 && ly in 2..4)
            } else {
                (x * 7 + y * 13 + x * y) % 5 < 2
            }
            if (on) {
                drawRect(
                    color = fg,
                    topLeft = Offset(x * cell, y * cell),
                    size = Size(cell + 0.5f, cell + 0.5f),
                )
            }
        }
    }
}

// 外层卡片
Column(
    Modifier
        .clip(styleShapeLg(LocalApkUiStyle.current))
        .background(MaterialTheme.colorScheme.surfaceContainerLow)
        .padding(16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(8.dp),
) {
    // Canvas 放这里，下方叠加头像
    ApkUiAvatar(name = "林小满", size = 34.dp)
    Text("扫码加我为好友", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
    Text("@xiaoman", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}""",
        preview = { QrCardPreview() },
    ),

    // ── 布局与导航 ──────────────────────────────────────────────
    CatalogEntry(
        id = "kit-tab-bar",
        name = "顶部标签栏",
        category = CatalogCategory.LAYOUT,
        description = "等宽标签 + 底部指示条，切换时高亮主色并展示对应内容，适合详情页的信息分区。",
        code = """var selected by remember { mutableIntStateOf(0) }
val tabs = listOf("概览", "动态", "收藏")
Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Row(
        Modifier.fillMaxWidth().clip(styleShapeTile(LocalApkUiStyle.current))
            .background(MaterialTheme.colorScheme.surfaceContainerLow),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        tabs.forEachIndexed { index, label ->
            val active = selected == index
            Column(
                Modifier
                    .weight(1f)
                    .clickable { selected = index }
                    .padding(vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (active) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Box(
                    Modifier
                        .width(if (active) 22.dp else 0.dp)
                        .height(3.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                )
            }
        }
    }
    Text("当前分区：" + tabs[selected], style = MaterialTheme.typography.bodyMedium)
}""",
        preview = { TabBarPreview() },
    ),
    CatalogEntry(
        id = "kit-drawer-menu",
        name = "侧边抽屉菜单",
        category = CatalogCategory.LAYOUT,
        description = "从左侧滑出的导航抽屉：头像信息 + 菜单项 + 版本号，带半透明遮罩，点击遮罩关闭。",
        code = """var open by remember { mutableStateOf(false) }
Box(Modifier.fillMaxSize().clip(styleShapeLg(LocalApkUiStyle.current))) {
    StyleButton(text = "打开菜单", onClick = { open = true }, primary = true, modifier = Modifier.align(Alignment.Center))
    AnimatedVisibility(visible = open, enter = fadeIn(), exit = fadeOut()) {
        Box(
            Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.4f)).clickable { open = false },
        )
    }
    AnimatedVisibility(
        visible = open,
        enter = slideInHorizontally { -it },
        exit = slideOutHorizontally { -it },
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ApkUiAvatar(name = "林小满", size = 44.dp)
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("林小满", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text("@xiaoman", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(10.dp))
            listOf(
                R.drawable.ic_home to "首页",
                R.drawable.ic_heart to "收藏",
                R.drawable.ic_settings to "设置",
            ).forEach { (icon, label) ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { open = false }
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StyleIcon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(12.dp))
                    Text(label, style = MaterialTheme.typography.bodyMedium)
                }
            }
            Spacer(Modifier.weight(1f))
            Text("ApkUiKit 0.12.1", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}""",
        preview = { DrawerMenuPreview() },
    ),
    CatalogEntry(
        id = "kit-bottom-nav",
        name = "标准底部导航栏",
        category = CatalogCategory.LAYOUT,
        description = "Material 3 风格的四项底栏：选中项带胶囊指示与标签高亮，支持徽标数字。",
        code = """var selected by remember { mutableIntStateOf(0) }
val items = listOf(
    Triple(R.drawable.ic_home, "首页", 0),
    Triple(R.drawable.ic_search, "发现", 0),
    Triple(R.drawable.ic_chat, "消息", 3),
    Triple(R.drawable.ic_person, "我的", 0),
)
Row(
    Modifier
        .fillMaxWidth()
        .clip(styleShapeTile(LocalApkUiStyle.current))
        .background(MaterialTheme.colorScheme.surfaceContainerLow)
        .padding(horizontal = 6.dp, vertical = 8.dp),
    horizontalArrangement = Arrangement.SpaceAround,
) {
    items.forEachIndexed { index, (icon, label, badge) ->
        val active = selected == index
        Column(
            Modifier
                .clip(RoundedCornerShape(16.dp))
                .clickable { selected = index }
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Box(contentAlignment = Alignment.TopEnd) {
                Box(
                    Modifier
                        .clip(CircleShape)
                        .background(if (active) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent)
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                ) {
                    StyleIcon(
                        icon = icon,
                        contentDescription = label,
                        tint = if (active) MaterialTheme.colorScheme.onSecondaryContainer
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp),
                    )
                }
                if (badge > 0) {
                    ApkUiBadge(text = badge.toString(), containerColor = MaterialTheme.colorScheme.error, contentColor = MaterialTheme.colorScheme.onError)
                }
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                color = if (active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}""",
        preview = { BottomNavPreview() },
    ),
    CatalogEntry(
        id = "kit-bottom-action-bar",
        name = "底部操作栏",
        category = CatalogCategory.LAYOUT,
        description = "固定在页面底部的操作条：次要描述 + 次按钮 + 主按钮，适合表单提交、购物车结算与详情页 CTA。",
        code = """Row(
    Modifier
        .fillMaxWidth()
        .clip(styleShapeLg(LocalApkUiStyle.current))
        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
        .padding(horizontal = 14.dp, vertical = 12.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp),
) {
    Column(Modifier.weight(1f)) {
        Text("合计", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("¥218", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    }
    StyleButton(text = "加入购物车", onClick = { }, modifier = Modifier.weight(1f))
    StyleButton(text = "立即购买", onClick = { }, primary = true, modifier = Modifier.weight(1f))
}""",
        preview = { BottomActionBarPreview() },
    ),

    // ── 弹层与引导 ──────────────────────────────────────────────
    CatalogEntry(
        id = "kit-dropdown-menu",
        name = "更多操作下拉菜单",
        category = CatalogCategory.OVERLAY,
        description = "点按“更多”图标弹出菜单，支持带图标、说明与危险操作（删除）的菜单项。",
        code = """var expanded by remember { mutableStateOf(false) }
Box {
    StyleIcon(
        icon = R.drawable.ic_more,
        contentDescription = "更多操作",
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .clickable { expanded = true }
            .padding(6.dp),
    )
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = { expanded = false },
    ) {
        DropdownMenuItem(
            text = { Text("编辑") },
            leadingIcon = { StyleIcon(R.drawable.ic_edit, contentDescription = null, modifier = Modifier.size(18.dp)) },
            onClick = { expanded = false },
        )
        DropdownMenuItem(
            text = { Text("分享") },
            leadingIcon = { StyleIcon(R.drawable.ic_share, contentDescription = null, modifier = Modifier.size(18.dp)) },
            onClick = { expanded = false },
        )
        DropdownMenuItem(
            text = { Text("删除", color = MaterialTheme.colorScheme.error) },
            leadingIcon = {
                StyleIcon(R.drawable.ic_delete, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
            },
            onClick = { expanded = false },
        )
    }
}""",
        preview = { DropdownMenuPreview() },
    ),
    CatalogEntry(
        id = "kit-choice-dialog",
        name = "选项弹窗 · 单选弹层",
        category = CatalogCategory.OVERLAY,
        description = "带标题、说明、单选列表与确认/取消按钮的弹窗，适用于清理范围、导出格式等一次性选择。",
        code = """var visible by remember { mutableStateOf(false) }
var selected by remember { mutableIntStateOf(0) }
val options = listOf("仅清理缓存（推荐）", "清理缓存与搜索记录", "清理全部本地数据")
if (visible) {
    Dialog(onDismissRequest = { visible = false }) {
        Surface(
            shape = styleShapeLg(LocalApkUiStyle.current),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
        ) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("选择清理范围", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Text(
                    "清理后无法恢复，请确认范围。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                options.forEachIndexed { index, option ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { selected = index }
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        StyleRadioButton(selected = selected == index)
                        Text(option, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    StyleButton(text = "取消", onClick = { visible = false })
                    Spacer(Modifier.width(8.dp))
                    StyleButton(text = "确定", onClick = { visible = false }, primary = true)
                }
            }
        }
    }
}""",
        preview = { ChoiceDialogPreview() },
    ),
    CatalogEntry(
        id = "kit-tooltip-bubble",
        name = "气泡提示",
        category = CatalogCategory.OVERLAY,
        description = "带小三角指向的轻量气泡，适合新功能引导、字段说明与图标含义提示。",
        code = """Box(contentAlignment = Alignment.TopCenter) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.inverseSurface)
                .padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            Text(
                "点这里可以快速切换皮肤",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.inverseOnSurface,
            )
        }
        Canvas(Modifier.size(width = 14.dp, height = 8.dp)) {
            val path = Path().apply {
                moveTo(0f, 0f)
                lineTo(size.width, 0f)
                lineTo(size.width / 2f, size.height)
                close()
            }
            drawPath(path, MaterialTheme.colorScheme.inverseSurface)
        }
    }
}""",
        preview = { TooltipBubblePreview() },
    ),

    // ── 成品区块 ────────────────────────────────────────────────
    CatalogEntry(
        id = "kit-faq-accordion",
        name = "折叠面板 · FAQ",
        category = CatalogCategory.RECIPES,
        description = "点击标题展开或收起答案的手风琴列表，常用于设置说明、帮助中心与常见问题。",
        code = """var expanded by remember { mutableIntStateOf(0) }
val items = listOf(
    "如何切换皮肤？" to "在「外观」页选择 COUI / MIUIX / Mochi / Material 即可，页面状态会保留。",
    "素材代码可以直接用吗？" to "可以，复制后在自己的 Compose 工程里补齐 import 即可。",
    "支持深色模式吗？" to "支持跟随系统、纯深色与 AMOLED 纯黑模式。",
)
Column(
    Modifier
        .fillMaxWidth()
        .clip(styleShapeLg(LocalApkUiStyle.current))
        .background(MaterialTheme.colorScheme.surfaceContainerLow)
        .padding(horizontal = 14.dp),
) {
    items.forEachIndexed { index, (question, answer) ->
        val open = expanded == index
        Column(
            Modifier
                .fillMaxWidth()
                .clickable { expanded = if (open) -1 else index }
                .padding(vertical = 12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    question,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                StyleIcon(
                    icon = if (open) R.drawable.ic_close else R.drawable.ic_add,
                    contentDescription = if (open) "收起" else "展开",
                    modifier = Modifier.size(18.dp),
                )
            }
            AnimatedVisibility(visible = open) {
                Text(
                    answer,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
        }
        if (index < items.lastIndex) {
            Box(Modifier.fillMaxWidth().height(1.dp).background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)))
        }
    }
}""",
        preview = { FaqAccordionPreview() },
    ),
    CatalogEntry(
        id = "kit-search-discover",
        name = "搜索发现页",
        category = CatalogCategory.RECIPES,
        description = "历史搜索胶囊 + 热门搜索排行，点按即可填入搜索词，是搜索空状态的标准做法。",
        code = """var query by remember { mutableStateOf("") }
val history = listOf("液态玻璃", "Bento 布局", "深色模式")
val hot = listOf("动效背景", "配色主题", "底部弹层", "骨架屏", "页面模板")
StyleSearchField(query = query, onQueryChange = { query = it }, placeholder = "搜索素材")
Spacer(Modifier.height(12.dp))
Text("最近搜索", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
Spacer(Modifier.height(6.dp))
FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
    history.forEach { word ->
        StyleChip(text = word, selected = false, onClick = { query = word })
    }
}
Spacer(Modifier.height(12.dp))
Text("热门搜索", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
Spacer(Modifier.height(6.dp))
Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    hot.forEachIndexed { index, word ->
        Row(
            Modifier.fillMaxWidth().clickable { query = word }.padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                (index + 1).toString(),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = if (index < 3) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.width(24.dp),
            )
            Text(word, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            StyleIcon(R.drawable.ic_trending, contentDescription = null, modifier = Modifier.size(16.dp))
        }
    }
}""",
        preview = { SearchDiscoverPreview() },
    ),
    CatalogEntry(
        id = "kit-banner-carousel",
        name = "Banner 轮播",
        category = CatalogCategory.RECIPES,
        description = "横向滑动的宣传 Banner：渐变底板 + 标题文案 + 指示点，可换成真实图片与自动轮播。",
        code = """val banners = listOf(
    Triple("新版本上线", "四套皮肤全面升级", listOf(Color(0xFF6A5ACD), Color(0xFFB388FF))),
    Triple("主题商店", "一键切换你的专属配色", listOf(Color(0xFFFF7E5F), Color(0xFFFEB47B))),
    Triple("动效实验室", "12 个现代动效组件", listOf(Color(0xFF00C9A7), Color(0xFF845EC2))),
)
val pagerState = rememberPagerState(pageCount = { banners.size })
Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    HorizontalPager(
        state = pagerState,
        modifier = Modifier.fillMaxWidth().height(120.dp),
    ) { page ->
        val (title, subtitle, colors) = banners[page]
        Column(
            Modifier
                .fillMaxSize()
                .clip(styleShapeLg(LocalApkUiStyle.current))
                .background(Brush.linearGradient(colors))
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.9f))
        }
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
        banners.indices.forEach { index ->
            Box(
                Modifier
                    .padding(horizontal = 3.dp)
                    .height(6.dp)
                    .width(if (index == pagerState.currentPage) 18.dp else 6.dp)
                    .clip(CircleShape)
                    .background(
                        if (index == pagerState.currentPage) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outlineVariant,
                    ),
            )
        }
    }
}""",
        preview = { BannerCarouselPreview() },
    ),
    CatalogEntry(
        id = "kit-pricing-card",
        name = "订阅方案卡",
        category = CatalogCategory.RECIPES,
        description = "带“推荐”角标的订阅价格卡：价格、权益勾选列表与主按钮，适合会员页与付费墙。",
        code = """Column(
    Modifier
        .fillMaxWidth()
        .clip(styleShapeLg(LocalApkUiStyle.current))
        .background(MaterialTheme.colorScheme.surfaceContainerLow)
        .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("年度会员", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
        Pill("推荐", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
    }
    Row(verticalAlignment = Alignment.Bottom) {
        Text("¥98", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(" / 年", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    listOf("四套皮肤全部解锁", "云端同步主题与预设", "专属图标包与渐变素材").forEach { feature ->
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StyleIcon(R.drawable.ic_verified, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
            Text(feature, style = MaterialTheme.typography.bodyMedium)
        }
    }
    StyleButton(text = "立即开通", onClick = { }, primary = true, modifier = Modifier.fillMaxWidth())
}""",
        preview = { PricingCardPreview() },
    ),
)

// ── 输入与选择预览 ──────────────────────────────────────────────

@Composable
private fun OtpInputPreview() {
    val scheme = MaterialTheme.colorScheme
    var code by remember { mutableStateOf("") }
    var focused by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("输入 6 位验证码", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Medium)
        BasicTextField(
            value = code,
            onValueChange = { next ->
                if (next.length <= 6 && next.all { it.isDigit() }) code = next
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            singleLine = true,
            modifier = Modifier.fillMaxWidth().onFocusChanged { focused = it.isFocused },
            decorationBox = { innerTextField ->
                Box {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        repeat(6) { index ->
                            val char = code.getOrNull(index)?.toString().orEmpty()
                            val active = index == code.length && focused
                            Box(
                                Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (active) scheme.primaryContainer else scheme.surfaceContainerHigh)
                                    .border(
                                        width = 1.dp,
                                        color = if (active) scheme.primary else scheme.outlineVariant,
                                        shape = RoundedCornerShape(12.dp),
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(char, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                    Box(Modifier.size(1.dp)) { innerTextField() }
                }
            },
        )
        Text(
            text = "已输入 " + code.length + " / 6",
            style = MaterialTheme.typography.bodySmall,
            color = scheme.onSurfaceVariant,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TagInputPreview() {
    val scheme = MaterialTheme.colorScheme
    var draft by remember { mutableStateOf("") }
    var tags by remember { mutableStateOf(listOf("设计", "动效")) }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            tags.forEach { tag ->
                StyleChip(text = tag, selected = true, onClick = { tags = tags - tag })
            }
            if (tags.isEmpty()) {
                Text("还没有标签，输入后点添加", style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StyleTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = "输入标签",
                modifier = Modifier.weight(1f),
            )
            StyleButton(
                text = "添加",
                onClick = {
                    val value = draft.trim()
                    if (value.isNotEmpty() && value !in tags) tags = tags + value
                    draft = ""
                },
                enabled = draft.isNotBlank(),
                primary = true,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateTimePickerPreview() {
    val scheme = MaterialTheme.colorScheme
    val shape = styleShapeTile(LocalApkUiStyle.current)
    var showDate by remember { mutableStateOf(false) }
    var showTime by remember { mutableStateOf(false) }
    var dateLabel by remember { mutableStateOf("2026-12-25") }
    var timeLabel by remember { mutableStateOf("09:30") }
    val dateState = rememberDatePickerState()
    val timeState = rememberTimePickerState(initialHour = 9, initialMinute = 30, is24Hour = true)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            Modifier
                .weight(1f)
                .clip(shape)
                .background(scheme.surfaceContainerHigh)
                .clickable { showDate = true }
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            StyleIcon(
                icon = R.drawable.ic_calendar,
                contentDescription = null,
                tint = scheme.primary,
                modifier = Modifier.size(18.dp),
            )
            Column {
                Text("日期", style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
                Text(dateLabel, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            }
        }
        Row(
            Modifier
                .weight(1f)
                .clip(shape)
                .background(scheme.surfaceContainerHigh)
                .clickable { showTime = true }
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            StyleIcon(
                icon = R.drawable.ic_clock,
                contentDescription = null,
                tint = scheme.primary,
                modifier = Modifier.size(18.dp),
            )
            Column {
                Text("时间", style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
                Text(timeLabel, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            }
        }
    }
    if (showDate) {
        DatePickerDialog(
            onDismissRequest = { showDate = false },
            confirmButton = {
                StyleButton(
                    text = "确定",
                    onClick = {
                        dateState.selectedDateMillis?.let { millis ->
                            dateLabel = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
                                .format(java.util.Date(millis))
                        }
                        showDate = false
                    },
                    primary = true,
                )
            },
            dismissButton = {
                StyleButton(text = "取消", onClick = { showDate = false })
            },
        ) {
            DatePicker(state = dateState)
        }
    }
    if (showTime) {
        Dialog(onDismissRequest = { showTime = false }) {
            Surface(shape = styleShapeLg(LocalApkUiStyle.current), color = scheme.surface) {
                Column(
                    Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Text("选择时间", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    TimePicker(state = timeState)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        StyleButton(text = "取消", onClick = { showTime = false })
                        Spacer(Modifier.width(8.dp))
                        StyleButton(
                            text = "确定",
                            onClick = {
                                timeLabel = String.format(Locale.ROOT, "%02d:%02d", timeState.hour, timeState.minute)
                                showTime = false
                            },
                            primary = true,
                        )
                    }
                }
            }
        }
    }
}

// ── 列表与设置预览 ──────────────────────────────────────────────

@Composable
private fun DataTablePreview() {
    val scheme = MaterialTheme.colorScheme
    val rows = listOf(
        Triple("1", "晨间慢跑", "5.2 km"),
        Triple("2", "夜间骑行", "12.8 km"),
        Triple("3", "周末徒步", "8.6 km"),
    )
    Column(
        Modifier
            .fillMaxWidth()
            .clip(styleShapeLg(LocalApkUiStyle.current))
            .background(scheme.surfaceContainerLow)
            .padding(12.dp),
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp)) {
            Text("#", style = MaterialTheme.typography.labelMedium, color = scheme.onSurfaceVariant, modifier = Modifier.width(28.dp))
            Text("项目", style = MaterialTheme.typography.labelMedium, color = scheme.onSurfaceVariant, modifier = Modifier.weight(1f))
            Text("距离", style = MaterialTheme.typography.labelMedium, color = scheme.onSurfaceVariant)
        }
        rows.forEachIndexed { index, (rank, title, value) ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (index == 0) scheme.primaryContainer.copy(alpha = 0.5f) else Color.Transparent)
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = rank,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = if (index == 0) scheme.primary else scheme.onSurfaceVariant,
                    modifier = Modifier.width(28.dp),
                )
                Text(title, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

// ── 反馈与状态预览 ──────────────────────────────────────────────

@Composable
private fun RingProgressPreview() {
    val scheme = MaterialTheme.colorScheme
    var progress by remember { mutableFloatStateOf(0.72f) }
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.size(120.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val stroke = 12.dp.toPx()
                val inset = stroke / 2f
                val arcSize = Size(size.width - stroke, size.height - stroke)
                val topLeft = Offset(inset, inset)
                drawArc(
                    color = scheme.surfaceContainerHighest,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke),
                )
                drawArc(
                    brush = Brush.sweepGradient(listOf(scheme.primary, scheme.tertiary, scheme.primary)),
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = (progress * 100).toInt().toString() + "%",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text("本周目标", style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
            }
        }
        StyleSlider(value = progress, onValueChange = { progress = it }, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun TimelinePreview() {
    val scheme = MaterialTheme.colorScheme
    val steps = listOf(
        Triple("已下单", "12-24 20:15", true),
        Triple("已发货", "12-25 09:30", true),
        Triple("运输中", "预计今天送达", true),
        Triple("已签收", "等待中", false),
    )
    Column {
        steps.forEachIndexed { index, (title, time, done) ->
            Row(Modifier.fillMaxWidth()) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(if (done) scheme.primary else scheme.surfaceContainerHighest)
                            .then(
                                if (done) Modifier
                                else Modifier.border(1.dp, scheme.outlineVariant, CircleShape),
                            ),
                    )
                    if (index < steps.lastIndex) {
                        Box(
                            Modifier
                                .width(2.dp)
                                .height(34.dp)
                                .background(if (done) scheme.primary.copy(alpha = 0.4f) else scheme.outlineVariant),
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.padding(bottom = if (index < steps.lastIndex) 12.dp else 0.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (done) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (done) scheme.onSurface else scheme.onSurfaceVariant,
                    )
                    Text(time, style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
                }
            }
        }
    }
}

// ── 展示与媒体预览 ──────────────────────────────────────────────

@Composable
private fun PhotoGridPreview() {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf(0, 1, 2).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(0, 1, 2).forEach { col ->
                    val index = row * 3 + col + 1
                    Box(Modifier.weight(1f)) {
                        ApkUiImagePlaceholder(
                            modifier = Modifier.fillMaxWidth().aspectRatio(1f),
                            contentDescription = "图片 " + index,
                        )
                        if (index == 1) {
                            Box(
                                Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(4.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.Black.copy(alpha = 0.55f))
                                    .padding(horizontal = 5.dp, vertical = 2.dp),
                            ) {
                                Text("共 9 张", style = MaterialTheme.typography.labelSmall, color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VideoCardPreview() {
    val scheme = MaterialTheme.colorScheme
    val style = LocalApkUiStyle.current
    Column(
        Modifier
            .fillMaxWidth()
            .clip(styleShapeLg(style))
            .background(scheme.surfaceContainerLow)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(120.dp)
                .clip(styleShapeTile(style))
                .background(Brush.linearGradient(listOf(scheme.tertiary, scheme.primary))),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                Modifier.size(44.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.35f)),
                contentAlignment = Alignment.Center,
            ) {
                StyleIcon(
                    icon = R.drawable.ic_play,
                    contentDescription = "播放",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp),
                )
            }
            Box(
                Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Black.copy(alpha = 0.55f))
                    .padding(horizontal = 6.dp, vertical = 2.dp),
            ) {
                Text("12:45", style = MaterialTheme.typography.labelSmall, color = Color.White)
            }
        }
        Text(
            text = "十分钟看懂四套皮肤主题接入",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
        Text(
            text = "1.2 万次播放 · 3 天前",
            style = MaterialTheme.typography.bodySmall,
            color = scheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun QrCardPreview() {
    val scheme = MaterialTheme.colorScheme
    Column(
        Modifier
            .fillMaxWidth()
            .clip(styleShapeLg(LocalApkUiStyle.current))
            .background(scheme.surfaceContainerLow)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(128.dp)) {
                val cells = 21
                val cell = size.minDimension / cells
                val fg = Color(0xFF111111)
                for (x in 0 until cells) {
                    for (y in 0 until cells) {
                        val finder = (x < 7 && y < 7) || (x >= cells - 7 && y < 7) || (x < 7 && y >= cells - 7)
                        val on = if (finder) {
                            val lx = if (x >= cells - 7) x - (cells - 7) else x
                            val ly = if (y >= cells - 7) y - (cells - 7) else y
                            lx == 0 || lx == 6 || ly == 0 || ly == 6 || (lx in 2..4 && ly in 2..4)
                        } else {
                            (x * 7 + y * 13 + x * y) % 5 < 2
                        }
                        if (on) {
                            drawRect(
                                color = fg,
                                topLeft = Offset(x * cell, y * cell),
                                size = Size(cell + 0.5f, cell + 0.5f),
                            )
                        }
                    }
                }
            }
            Box(
                Modifier
                    .clip(CircleShape)
                    .background(Color.White)
                    .padding(3.dp),
            ) {
                ApkUiAvatar(name = "林小满", size = 30.dp)
            }
        }
        Text("扫码加我为好友", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        Text("@xiaoman", style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
    }
}

// ── 布局与导航预览 ──────────────────────────────────────────────

@Composable
private fun TabBarPreview() {
    val scheme = MaterialTheme.colorScheme
    var selected by remember { mutableIntStateOf(0) }
    val tabs = listOf("概览", "动态", "收藏")
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .clip(styleShapeTile(LocalApkUiStyle.current))
                .background(scheme.surfaceContainerLow),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            tabs.forEachIndexed { index, label ->
                val active = selected == index
                Column(
                    Modifier
                        .weight(1f)
                        .clickable { selected = index }
                        .padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (active) scheme.primary else scheme.onSurfaceVariant,
                    )
                    Box(
                        Modifier
                            .width(if (active) 22.dp else 0.dp)
                            .height(3.dp)
                            .clip(CircleShape)
                            .background(scheme.primary),
                    )
                }
            }
        }
        Text("当前分区：" + tabs[selected], style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun DrawerMenuPreview() {
    val scheme = MaterialTheme.colorScheme
    val style = LocalApkUiStyle.current
    var open by remember { mutableStateOf(false) }
    val items = listOf(
        R.drawable.ic_home to "首页",
        R.drawable.ic_heart to "收藏",
        R.drawable.ic_settings to "设置",
    )
    Box(
        Modifier
            .fillMaxWidth()
            .height(210.dp)
            .clip(styleShapeLg(style))
            .background(scheme.surfaceContainerLow),
    ) {
        Column(
            Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ApkUiAvatar(name = "林小满", size = 44.dp)
            StyleButton(text = "打开菜单", onClick = { open = true }, primary = true)
        }
        AnimatedVisibility(visible = open) {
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
                    .fillMaxSize()
                    .background(scheme.surfaceContainerLow)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ApkUiAvatar(name = "林小满", size = 38.dp)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("林小满", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text("@xiaoman", style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
                    }
                }
                Spacer(Modifier.height(6.dp))
                items.forEach { (icon, label) ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { open = false }
                            .padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StyleIcon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(label, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Spacer(Modifier.weight(1f))
                Text("ApkUiKit 0.12.1", style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun BottomNavPreview() {
    val scheme = MaterialTheme.colorScheme
    var selected by remember { mutableIntStateOf(0) }
    val items = listOf(
        Triple(R.drawable.ic_home, "首页", 0),
        Triple(R.drawable.ic_search, "发现", 0),
        Triple(R.drawable.ic_chat, "消息", 3),
        Triple(R.drawable.ic_person, "我的", 0),
    )
    Row(
        Modifier
            .fillMaxWidth()
            .clip(styleShapeTile(LocalApkUiStyle.current))
            .background(scheme.surfaceContainerLow)
            .padding(horizontal = 6.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceAround,
    ) {
        items.forEachIndexed { index, (icon, label, badge) ->
            val active = selected == index
            Column(
                Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { selected = index }
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Box(contentAlignment = Alignment.TopEnd) {
                    Box(
                        Modifier
                            .clip(CircleShape)
                            .background(if (active) scheme.secondaryContainer else Color.Transparent)
                            .padding(horizontal = 14.dp, vertical = 4.dp),
                    ) {
                        StyleIcon(
                            icon = icon,
                            contentDescription = label,
                            tint = if (active) scheme.onSecondaryContainer else scheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    if (badge > 0) {
                        Box(
                            Modifier
                                .clip(CircleShape)
                                .background(scheme.error)
                                .padding(horizontal = 4.dp, vertical = 1.dp),
                        ) {
                            Text(
                                text = badge.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                color = scheme.onError,
                            )
                        }
                    }
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (active) scheme.onSurface else scheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun BottomActionBarPreview() {
    val scheme = MaterialTheme.colorScheme
    Row(
        Modifier
            .fillMaxWidth()
            .clip(styleShapeLg(LocalApkUiStyle.current))
            .background(scheme.surfaceContainerHigh)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(Modifier.weight(0.7f)) {
            Text("合计", style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
            Text("¥218", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        StyleButton(text = "加入购物车", onClick = {}, modifier = Modifier.weight(1f))
        StyleButton(text = "立即购买", onClick = {}, primary = true, modifier = Modifier.weight(1f))
    }
}

// ── 弹层与引导预览 ──────────────────────────────────────────────

@Composable
private fun DropdownMenuPreview() {
    val scheme = MaterialTheme.colorScheme
    var expanded by remember { mutableStateOf(false) }
    var picked by remember { mutableStateOf("未选择操作") }
    Box(
        Modifier
            .fillMaxWidth()
            .clip(styleShapeLg(LocalApkUiStyle.current))
            .background(scheme.surfaceContainerLow)
            .padding(14.dp),
    ) {
        Text(
            text = picked,
            style = MaterialTheme.typography.bodyMedium,
            color = scheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.CenterStart).padding(end = 48.dp),
        )
        Box(Modifier.align(Alignment.TopEnd)) {
            Box(
                Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(scheme.surfaceContainerHigh)
                    .clickable { expanded = true },
                contentAlignment = Alignment.Center,
            ) {
                StyleIcon(
                    icon = R.drawable.ic_more,
                    contentDescription = "更多操作",
                    modifier = Modifier.size(20.dp),
                )
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
            ) {
                DropdownMenuItem(
                    text = { Text("编辑") },
                    leadingIcon = {
                        StyleIcon(R.drawable.ic_edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    },
                    onClick = {
                        picked = "已选择：编辑"
                        expanded = false
                    },
                )
                DropdownMenuItem(
                    text = { Text("分享") },
                    leadingIcon = {
                        StyleIcon(R.drawable.ic_share, contentDescription = null, modifier = Modifier.size(18.dp))
                    },
                    onClick = {
                        picked = "已选择：分享"
                        expanded = false
                    },
                )
                DropdownMenuItem(
                    text = { Text("删除", color = scheme.error) },
                    leadingIcon = {
                        StyleIcon(
                            icon = R.drawable.ic_delete,
                            contentDescription = null,
                            tint = scheme.error,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                    onClick = {
                        picked = "已选择：删除"
                        expanded = false
                    },
                )
            }
        }
    }
}

@Composable
private fun ChoiceDialogPreview() {
    val scheme = MaterialTheme.colorScheme
    var visible by remember { mutableStateOf(false) }
    var selected by remember { mutableIntStateOf(0) }
    val options = listOf("仅清理缓存（推荐）", "清理缓存与搜索记录", "清理全部本地数据")
    Box(
        Modifier
            .fillMaxWidth()
            .clip(styleShapeLg(LocalApkUiStyle.current))
            .background(scheme.surfaceContainerLow)
            .padding(18.dp),
        contentAlignment = Alignment.Center,
    ) {
        StyleButton(text = "选择清理范围", onClick = { visible = true }, primary = true)
    }
    if (visible) {
        Dialog(onDismissRequest = { visible = false }) {
            Surface(
                shape = styleShapeLg(LocalApkUiStyle.current),
                color = scheme.surface,
                tonalElevation = 6.dp,
            ) {
                Column(
                    Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text("选择清理范围", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    Text(
                        text = "清理后无法恢复，请确认范围。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant,
                    )
                    options.forEachIndexed { index, option ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { selected = index }
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            StyleRadioButton(selected = selected == index)
                            Text(option, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        StyleButton(text = "取消", onClick = { visible = false })
                        Spacer(Modifier.width(8.dp))
                        StyleButton(text = "确定", onClick = { visible = false }, primary = true)
                    }
                }
            }
        }
    }
}

@Composable
private fun TooltipBubblePreview() {
    val scheme = MaterialTheme.colorScheme
    Column(
        Modifier
            .fillMaxWidth()
            .clip(styleShapeLg(LocalApkUiStyle.current))
            .background(scheme.surfaceContainerLow)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(scheme.inverseSurface)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Text(
                    text = "点这里可以快速切换皮肤",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.inverseOnSurface,
                )
            }
            Canvas(Modifier.size(width = 14.dp, height = 8.dp)) {
                val path = androidx.compose.ui.graphics.Path().apply {
                    moveTo(0f, 0f)
                    lineTo(size.width, 0f)
                    lineTo(size.width / 2f, size.height)
                    close()
                }
                drawPath(path, scheme.inverseSurface)
            }
        }
        Box(
            Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(scheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            StyleIcon(
                icon = R.drawable.ic_palette,
                contentDescription = "切换皮肤",
                tint = scheme.onPrimaryContainer,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

// ── 成品区块预览 ────────────────────────────────────────────────

@Composable
private fun FaqAccordionPreview() {
    val scheme = MaterialTheme.colorScheme
    var expanded by remember { mutableIntStateOf(0) }
    val items = listOf(
        "如何切换皮肤？" to "在「外观」页选择 COUI / MIUIX / Mochi / Material 即可，页面状态会保留。",
        "素材代码可以直接用吗？" to "可以，复制后在项目里补齐 import 即可。",
        "支持深色模式吗？" to "支持跟随系统、纯深色与 AMOLED 纯黑模式。",
    )
    Column(
        Modifier
            .fillMaxWidth()
            .clip(styleShapeLg(LocalApkUiStyle.current))
            .background(scheme.surfaceContainerLow)
            .padding(horizontal = 14.dp),
    ) {
        items.forEachIndexed { index, (question, answer) ->
            val open = expanded == index
            Column(
                Modifier
                    .fillMaxWidth()
                    .clickable { expanded = if (open) -1 else index }
                    .padding(vertical = 12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = question,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                    )
                    StyleIcon(
                        icon = if (open) R.drawable.ic_close else R.drawable.ic_add,
                        contentDescription = if (open) "收起" else "展开",
                        modifier = Modifier.size(18.dp),
                    )
                }
                AnimatedVisibility(visible = open) {
                    Text(
                        text = answer,
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
            }
            if (index < items.lastIndex) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(scheme.outlineVariant.copy(alpha = 0.5f)),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SearchDiscoverPreview() {
    val scheme = MaterialTheme.colorScheme
    var query by remember { mutableStateOf("") }
    val history = listOf("液态玻璃", "Bento 布局", "深色模式")
    val hot = listOf("动效背景", "配色主题", "底部弹层", "骨架屏", "页面模板")
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        StyleTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = "搜索素材",
        )
        Text("最近搜索", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            history.forEach { word ->
                StyleChip(text = word, selected = query == word, onClick = { query = word })
            }
        }
        Text("热门搜索", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            hot.forEachIndexed { index, word ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { query = word }
                        .padding(vertical = 6.dp),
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
                    StyleIcon(R.drawable.ic_trending, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
private fun BannerCarouselPreview() {
    val scheme = MaterialTheme.colorScheme
    val banners = listOf(
        Triple("新版本上线", "四套皮肤全面升级", listOf(Color(0xFF6A5ACD), Color(0xFFB388FF))),
        Triple("主题商店", "一键切换你的专属配色", listOf(Color(0xFFFF7E5F), Color(0xFFFEB47B))),
        Triple("动效实验室", "12 个现代动效组件", listOf(Color(0xFF00C9A7), Color(0xFF845EC2))),
    )
    val pagerState = rememberPagerState(pageCount = { banners.size })
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth().height(120.dp),
        ) { page ->
            val (title, subtitle, colors) = banners[page]
            Column(
                Modifier
                    .fillMaxSize()
                    .clip(styleShapeLg(LocalApkUiStyle.current))
                    .background(Brush.linearGradient(colors))
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.9f),
                )
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            banners.indices.forEach { index ->
                Box(
                    Modifier
                        .padding(horizontal = 3.dp)
                        .height(6.dp)
                        .width(if (index == pagerState.currentPage) 18.dp else 6.dp)
                        .clip(CircleShape)
                        .background(
                            if (index == pagerState.currentPage) scheme.primary
                            else scheme.outlineVariant,
                        ),
                )
            }
        }
    }
}

@Composable
private fun PricingCardPreview() {
    val scheme = MaterialTheme.colorScheme
    Column(
        Modifier
            .fillMaxWidth()
            .clip(styleShapeLg(LocalApkUiStyle.current))
            .background(scheme.surfaceContainerLow)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "年度会员",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            Pill("推荐", scheme.primaryContainer, scheme.onPrimaryContainer)
        }
        Row(verticalAlignment = Alignment.Bottom) {
            Text("¥98", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(" / 年", style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant)
        }
        listOf("四套皮肤全部解锁", "云端同步主题与预设", "专属图标包与渐变素材").forEach { feature ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StyleIcon(
                    icon = R.drawable.ic_verified,
                    contentDescription = null,
                    tint = scheme.primary,
                    modifier = Modifier.size(16.dp),
                )
                Text(feature, style = MaterialTheme.typography.bodyMedium)
            }
        }
        StyleButton(text = "立即开通", onClick = {}, primary = true, modifier = Modifier.fillMaxWidth())
    }
}
