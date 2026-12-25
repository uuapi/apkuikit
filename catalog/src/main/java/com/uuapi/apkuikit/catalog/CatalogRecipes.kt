package com.uuapi.apkuikit.catalog

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.uuapi.apkuikit.ApkUiAvatar
import com.uuapi.apkuikit.ApkUiImagePlaceholder
import com.uuapi.apkuikit.Pill
import com.uuapi.apkuikit.StatusTag
import com.uuapi.apkuikit.StyleButton
import com.uuapi.apkuikit.StyleChip
import com.uuapi.apkuikit.StyleIcon
import com.uuapi.apkuikit.StyleSlider
import com.uuapi.apkuikit.StyleTextField
import com.uuapi.apkuikit.glassEffect
import com.uuapi.apkuikit.motion.AnimatedNumber
import com.uuapi.apkuikit.motion.GradientText
import com.uuapi.apkuikit.theme.LocalApkUiStyle
import com.uuapi.apkuikit.theme.StatusLevel
import com.uuapi.apkuikit.theme.styleShapeLg
import kotlinx.coroutines.launch

/** Catalog entries added in round 3: ready-made blocks and visual resources. */
val recipeEntries: List<CatalogEntry> = listOf(
    // ── 素材资源 ────────────────────────────────────────────────
    CatalogEntry(
        id = "icon-pack",
        name = "图标素材包 · 常用 27 图标",
        category = CatalogCategory.ASSETS,
        description = "一套 27 个 24dp Material 矢量图标（收藏 / 星级 / 播放 / 聊天 / 购物车 / 会员卡 / 日历等），点击可查看资源名。",
        code = """StyleIcon(
    icon = R.drawable.ic_heart,
    contentDescription = "收藏",
    modifier = Modifier.size(24.dp),
)

// 常用图标：ic_heart / ic_star / ic_bookmark / ic_share / ic_play / ic_pause
// ic_skip_next / ic_download / ic_edit / ic_delete / ic_add / ic_more / ic_lock
// ic_mail / ic_location / ic_clock / ic_gift / ic_chat / ic_cart / ic_camera
// ic_person / ic_home / ic_verified / ic_music / ic_card / ic_trending / ic_calendar
// 矢量源文件位于 sample/src/main/res/drawable/，复制到自己的 res/drawable 即可""",
        preview = { IconPackPreview() },
    ),
    CatalogEntry(
        id = "gradient-presets",
        name = "渐变预设 · 8 组",
        category = CatalogCategory.ASSETS,
        description = "精选 8 组可直接用在封面、按钮与卡片上的双色渐变，深浅色模式下都足够醒目。",
        code = """val Sunset = listOf(Color(0xFFFF7E5F), Color(0xFFFEB47B))
val Ocean = listOf(Color(0xFF2193B0), Color(0xFF6DD5ED))
val Aurora = listOf(Color(0xFF00C9A7), Color(0xFF845EC2))
val Sakura = listOf(Color(0xFFFF9A9E), Color(0xFFFAD0C4))
val Forest = listOf(Color(0xFF11998E), Color(0xFF38EF7D))
val Night = listOf(Color(0xFF141E30), Color(0xFF243B55))
val Cream = listOf(Color(0xFFF6D365), Color(0xFFFDA085))
val Cyber = listOf(Color(0xFF8E2DE2), Color(0xFF4A00E0))

Box(
    Modifier
        .clip(RoundedCornerShape(24.dp))
        .background(Brush.linearGradient(Ocean)),
) { /* 内容 */ }""",
        preview = { GradientPresetsPreview() },
    ),
    CatalogEntry(
        id = "palette-presets",
        name = "配色方案预设 · 8 套",
        category = CatalogCategory.ASSETS,
        description = "把喜欢的种子色交给配色引擎生成整套 Material 配色，四套皮肤通用。",
        code = """AppearanceSettings(
    colorMode = ColorMode.MONET_SYSTEM,
    keyColor = 0xFF4A90D9.toInt(),
)
// 更多种子：0xFF5B8C5A 抹茶 / 0xFFE86A92 樱花 / 0xFFFF7A45 日落橙
// 0xFF7C6BA8 雾霾紫 / 0xFF2E8B57 森林绿 / 0xFFD9A441 奶油黄 / 0xFF2C3E70 极夜蓝""",
        preview = { PalettePresetsPreview() },
    ),
    CatalogEntry(
        id = "typography-scale",
        name = "字体排版规范 · TextStyle",
        category = CatalogCategory.THEME,
        description = "从大标题到小标签的字号层级，直接取 MaterialTheme.typography 可随主题与皮肤保持一致。",
        code = """MaterialTheme.typography.headlineMedium   // 页面大标题
MaterialTheme.typography.titleLarge
MaterialTheme.typography.titleMedium
MaterialTheme.typography.bodyLarge
MaterialTheme.typography.bodyMedium
MaterialTheme.typography.labelLarge
MaterialTheme.typography.labelSmall

Text(
    text = "标题",
    style = MaterialTheme.typography.titleLarge,
    fontWeight = FontWeight.SemiBold,
)""",
        preview = { TypographyScalePreview() },
    ),

    // ── 成品区块 ────────────────────────────────────────────────
    CatalogEntry(
        id = "recipe-ai-prompt",
        name = "AI 助手输入卡",
        category = CatalogCategory.RECIPES,
        description = "AI 原生界面常用结构：品牌头 + 多行输入 + 快捷指令胶囊 + 发送按钮，开箱即可接大模型。",
        code = """var input by remember { mutableStateOf("") }
Column(
    Modifier
        .fillMaxWidth()
        .clip(styleShapeLg(LocalApkUiStyle.current))
        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
        .padding(14.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        GradientText(text = "AI 助手", style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.width(8.dp))
        Pill(
            "Beta",
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer,
        )
    }
    StyleTextField(
        value = input,
        onValueChange = { input = it },
        placeholder = "问点什么，或点下面的快捷指令",
        singleLine = false,
        minLines = 2,
    )
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StyleChip("总结要点", input == "总结要点", onClick = { input = "总结要点" })
        StyleChip("起个标题", input == "起个标题", onClick = { input = "起个标题" })
        StyleChip("翻译英文", input == "翻译英文", onClick = { input = "翻译英文" })
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        StyleButton(
            text = "发送",
            onClick = { input = "" },
            enabled = input.isNotBlank(),
            primary = true,
        )
    }
}""",
        preview = { AiPromptPreview() },
    ),
    CatalogEntry(
        id = "recipe-bento-stats",
        name = "Bento 数据卡",
        category = CatalogCategory.RECIPES,
        description = "非对称便当盒布局：左侧主指标卡占大头，右侧两张小卡补充次要数据，适合首页与健康/效率类应用。",
        code = """val scheme = MaterialTheme.colorScheme
Row(
    Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
) {
    Column(
        Modifier
            .weight(1.1f)
            .height(132.dp)
            .clip(styleShapeLg(LocalApkUiStyle.current))
            .background(Brush.linearGradient(listOf(scheme.primary, scheme.tertiary)))
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column {
            Text("今日步数", style = MaterialTheme.typography.labelMedium, color = scheme.onPrimary)
            AnimatedNumber(
                value = 8420f,
                suffix = " 步",
                style = MaterialTheme.typography.headlineSmall,
                color = scheme.onPrimary,
            )
        }
        Pill("+12%", scheme.onPrimary.copy(alpha = 0.22f), scheme.onPrimary)
    }
    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        BentoMiniCard("专注", "2.5 h", scheme.secondaryContainer, scheme.onSecondaryContainer)
        BentoMiniCard("睡眠", "7.4 h", scheme.tertiaryContainer, scheme.onTertiaryContainer)
    }
}

@Composable
private fun BentoMiniCard(label: String, value: String, container: Color, content: Color) {
    Column(
        Modifier
            .fillMaxWidth()
            .height(61.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(container)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = content.copy(alpha = 0.8f))
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = content)
    }
}""",
        preview = { BentoStatsPreview() },
    ),
    CatalogEntry(
        id = "recipe-profile-header",
        name = "个人资料头部",
        category = CatalogCategory.RECIPES,
        description = "头像 + 认证标识 + 关注按钮 + 三项数据，常见于个人主页与社区应用的消息详情页。",
        code = """var following by remember { mutableStateOf(false) }
Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ApkUiAvatar(name = "林小满", size = 56.dp)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("林小满", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                StyleIcon(
                    icon = R.drawable.ic_verified,
                    contentDescription = "已认证",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                )
            }
            Text(
                "@xiaoman · 设计爱好者",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        StyleButton(
            text = if (following) "已关注" else "关注",
            onClick = { following = !following },
            primary = !following,
        )
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        ProfileStat("128", "动态")
        ProfileStat("2.4k", "关注")
        ProfileStat("18k", "粉丝")
    }
}

@Composable
private fun ProfileStat(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}""",
        preview = { ProfileHeaderPreview() },
    ),
    CatalogEntry(
        id = "recipe-member-card",
        name = "会员权益渐变卡",
        category = CatalogCategory.RECIPES,
        description = "主题色渐变卡 + 毛玻璃权益条，适合会员中心、钱包余额与订阅状态展示。",
        code = """val scheme = MaterialTheme.colorScheme
val shape = styleShapeLg(LocalApkUiStyle.current)
Box(
    Modifier
        .fillMaxWidth()
        .clip(shape)
        .background(Brush.linearGradient(listOf(scheme.primary, scheme.tertiary)))
        .padding(16.dp),
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "ApkUI Pro",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = scheme.onPrimary,
                modifier = Modifier.weight(1f),
            )
            Pill("已开通", scheme.onPrimary.copy(alpha = 0.22f), scheme.onPrimary)
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("¥68", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = scheme.onPrimary)
            Text("本月已省 · 有效期至 2027.12", style = MaterialTheme.typography.bodySmall, color = scheme.onPrimary.copy(alpha = 0.85f))
        }
        Row(
            Modifier
                .fillMaxWidth()
                .glassEffect(shape = RoundedCornerShape(18.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            StyleIcon(R.drawable.ic_card, contentDescription = null, tint = scheme.onPrimary, modifier = Modifier.size(18.dp))
            Text(
                "专属主题 · 云同步 · 去广告",
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onPrimary,
                modifier = Modifier.weight(1f),
            )
            StyleIcon(R.drawable.ic_chevron_right, contentDescription = "查看权益", tint = scheme.onPrimary, modifier = Modifier.size(18.dp))
        }
    }
}""",
        preview = { MemberCardPreview() },
    ),
    CatalogEntry(
        id = "recipe-chat-bubbles",
        name = "聊天气泡",
        category = CatalogCategory.RECIPES,
        description = "左右对话气泡与头像组合，自己发送的消息用主色强调，可直接接入聊天页。",
        code = """@Composable
private fun ChatBubble(text: String, mine: Boolean, avatar: String) {
    val scheme = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom,
    ) {
        if (!mine) {
            ApkUiAvatar(name = avatar, size = 26.dp)
            Spacer(Modifier.width(6.dp))
        }
        Box(
            Modifier
                .weight(1f, fill = false)
                .clip(
                    RoundedCornerShape(
                        topStart = 18.dp,
                        topEnd = 18.dp,
                        bottomStart = if (mine) 18.dp else 4.dp,
                        bottomEnd = if (mine) 4.dp else 18.dp,
                    ),
                )
                .background(if (mine) scheme.primary else scheme.surfaceContainerHigh)
                .padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            Text(
                text,
                style = MaterialTheme.typography.bodyMedium,
                color = if (mine) scheme.onPrimary else scheme.onSurface,
            )
        }
        if (mine) {
            Spacer(Modifier.width(6.dp))
            ApkUiAvatar(name = avatar, size = 26.dp)
        }
    }
}

Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    ChatBubble("周末一起去新开的咖啡馆吗？", mine = false, avatar = "阿青")
    ChatBubble("好呀，下午三点见 ☕", mine = true, avatar = "我")
    ChatBubble("我把地址发你。", mine = false, avatar = "阿青")
}""",
        preview = { ChatBubblesPreview() },
    ),
    CatalogEntry(
        id = "recipe-media-player",
        name = "媒体播放卡片",
        category = CatalogCategory.RECIPES,
        description = "专辑封面渐变块 + 进度滑杆 + 播放/暂停/下一首，适合音乐、播客与课程播放器。",
        code = """var playing by remember { mutableStateOf(false) }
var progress by remember { mutableFloatStateOf(0.32f) }
val scheme = MaterialTheme.colorScheme
Column(
    Modifier
        .fillMaxWidth()
        .clip(styleShapeLg(LocalApkUiStyle.current))
        .background(scheme.surfaceContainerHigh)
        .padding(14.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.linearGradient(listOf(scheme.tertiary, scheme.primary))),
            contentAlignment = Alignment.Center,
        ) {
            StyleIcon(R.drawable.ic_music, contentDescription = null, tint = scheme.onPrimary, modifier = Modifier.size(24.dp))
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("Midnight Drive", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text("ApkUI Radio · 夜间频道", style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
        }
        IconCircleButton(
            icon = if (playing) R.drawable.ic_pause else R.drawable.ic_play,
            contentDescription = if (playing) "暂停" else "播放",
            onClick = { playing = !playing },
            background = scheme.primary,
            tint = scheme.onPrimary,
            size = 40.dp,
        )
    }
    StyleSlider(value = progress, onValueChange = { progress = it })
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text("1:12", style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
        Spacer(Modifier.weight(1f))
        IconCircleButton(
            icon = R.drawable.ic_skip_next,
            contentDescription = "下一首",
            onClick = { progress = 0f },
            background = scheme.surfaceContainerHighest,
            tint = scheme.onSurfaceVariant,
            size = 30.dp,
        )
        Spacer(Modifier.width(8.dp))
        Text("3:45", style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
    }
}

@Composable
private fun IconCircleButton(
    icon: Int,
    contentDescription: String,
    onClick: () -> Unit,
    background: Color,
    tint: Color,
    size: Dp,
) {
    Box(
        Modifier.size(size).clip(CircleShape).background(background).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        StyleIcon(icon = icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(size * 0.5f))
    }
}""",
        preview = { MediaPlayerPreview() },
    ),
    CatalogEntry(
        id = "recipe-product-card",
        name = "商品卡片",
        category = CatalogCategory.RECIPES,
        description = "双列商品小卡：图片占位 + 标签 + 价格 + 加号按钮，放进 ApkUiAdaptiveGrid 即可自动适配平板多列。",
        code = """Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
    ProductMiniCard(Modifier.weight(1f), "便携咖啡杯", "316 不锈钢 · 420ml", "¥89", "包邮")
    ProductMiniCard(Modifier.weight(1f), "桌面氛围灯", "三档色温 · 触控", "¥129", "新品")
}

@Composable
private fun ProductMiniCard(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String,
    price: String,
    tag: String,
) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier
            .clip(styleShapeLg(LocalApkUiStyle.current))
            .background(scheme.surfaceContainerLow)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        ApkUiImagePlaceholder(modifier = Modifier.fillMaxWidth().height(86.dp), contentDescription = title)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f), maxLines = 1)
            StatusTag(tag, StatusLevel.OK)
        }
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant, maxLines = 1)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(price, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Box(
                Modifier.size(28.dp).clip(CircleShape).background(scheme.primary).clickable { },
                contentAlignment = Alignment.Center,
            ) {
                StyleIcon(R.drawable.ic_add, contentDescription = "加入购物车", tint = scheme.onPrimary, modifier = Modifier.size(16.dp))
            }
        }
    }
}""",
        preview = { ProductCardPreview() },
    ),
    CatalogEntry(
        id = "recipe-notification-center",
        name = "消息通知列表",
        category = CatalogCategory.RECIPES,
        description = "图标 + 标题 + 摘要 + 时间 + 未读小圆点，快速搭建通知中心或消息列表。",
        code = """Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
    NotificationRow(R.drawable.ic_chat, "阿青", "周末一起去新开的咖啡馆吗？", "刚刚", unread = true)
    NotificationRow(R.drawable.ic_gift, "会员中心", "你的月度报告已生成", "10:24", unread = true)
    NotificationRow(R.drawable.ic_refresh, "系统更新", "ApkUiKit 0.12.1 已安装", "昨天", unread = false)
}

@Composable
private fun NotificationRow(icon: Int, title: String, summary: String, time: String, unread: Boolean) {
    val scheme = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            Modifier.size(38.dp).clip(CircleShape).background(scheme.secondaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            StyleIcon(icon = icon, contentDescription = null, tint = scheme.onSecondaryContainer, modifier = Modifier.size(18.dp))
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = if (unread) FontWeight.SemiBold else FontWeight.Normal,
                    maxLines = 1,
                )
                if (unread) {
                    Box(Modifier.size(7.dp).clip(CircleShape).background(scheme.primary))
                }
            }
            Text(summary, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant, maxLines = 1)
        }
        Text(time, style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
    }
}""",
        preview = { NotificationCenterPreview() },
    ),
    CatalogEntry(
        id = "recipe-calendar-strip",
        name = "周日历条",
        category = CatalogCategory.RECIPES,
        description = "横向一周日期选择条，选中项用主色胶囊高亮，适合日程、打卡与预约类页面。",
        code = """var selected by remember { mutableIntStateOf(3) }
val days = listOf("一" to "22", "二" to "23", "三" to "24", "四" to "25", "五" to "26", "六" to "27", "日" to "28")
Row(
    Modifier
        .fillMaxWidth()
        .clip(styleShapeLg(LocalApkUiStyle.current))
        .background(MaterialTheme.colorScheme.surfaceContainerLow)
        .padding(horizontal = 8.dp, vertical = 10.dp),
    horizontalArrangement = Arrangement.spacedBy(2.dp),
) {
    days.forEachIndexed { index, (label, date) ->
        val active = selected == index
        Column(
            Modifier
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(if (active) MaterialTheme.colorScheme.primary else Color.Transparent)
                .clickable { selected = index }
                .padding(vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                date,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}""",
        preview = { CalendarStripPreview() },
    ),
    CatalogEntry(
        id = "recipe-onboarding-pager",
        name = "引导页轮播",
        category = CatalogCategory.RECIPES,
        description = "HorizontalPager + 指示点 + 下一步按钮，三屏引导文案滑动切换，最后一屏切换为开始。",
        code = """val pages = listOf(
    Triple(R.drawable.ic_guide, "快速上手", "三步完成主题接入，开箱即用。"),
    Triple(R.drawable.ic_palette, "四套皮肤", "同一份页面代码，一键切换设计语言。"),
    Triple(R.drawable.ic_check, "细节到位", "动效、圆角与按压反馈全部随皮肤联动。"),
)
val pagerState = rememberPagerState(pageCount = { pages.size })
val scope = rememberCoroutineScope()
Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    HorizontalPager(
        state = pagerState,
        modifier = Modifier.fillMaxWidth().height(150.dp),
    ) { page ->
        val (icon, title, desc) = pages[page]
        Column(
            Modifier
                .fillMaxSize()
                .clip(styleShapeLg(LocalApkUiStyle.current))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
        ) {
            Box(
                Modifier.size(48.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                StyleIcon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(24.dp))
            }
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(
                desc,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            pages.indices.forEach { index ->
                Box(
                    Modifier
                        .height(6.dp)
                        .width(if (index == pagerState.currentPage) 20.dp else 6.dp)
                        .clip(CircleShape)
                        .background(
                            if (index == pagerState.currentPage) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outlineVariant,
                        ),
                )
            }
        }
        StyleButton(
            text = if (pagerState.currentPage == pages.lastIndex) "开始" else "下一步",
            onClick = {
                scope.launch {
                    pagerState.animateScrollToPage((pagerState.currentPage + 1) % pages.size)
                }
            },
            primary = true,
        )
    }
}""",
        preview = { OnboardingPagerPreview() },
    ),
    CatalogEntry(
        id = "recipe-fab-menu",
        name = "FAB 展开菜单",
        category = CatalogCategory.RECIPES,
        description = "Material 3 Expressive 风格的悬浮按钮菜单：点主按钮向上展开 2–6 个快捷操作。",
        code = """var open by remember { mutableStateOf(false) }
val actions = listOf(
    R.drawable.ic_edit to "新建笔记",
    R.drawable.ic_camera to "拍照记录",
    R.drawable.ic_mail to "发送邮件",
)
Box(Modifier.fillMaxSize()) {
    Column(
        Modifier.align(Alignment.BottomEnd).padding(16.dp),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        AnimatedVisibility(visible = open) {
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                actions.forEach { (icon, label) ->
                    Row(
                        Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                            .clickable { open = false }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(label, style = MaterialTheme.typography.labelLarge)
                        Box(
                            Modifier.size(30.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            StyleIcon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
        Box(
            Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
                .clickable { open = !open },
            contentAlignment = Alignment.Center,
        ) {
            StyleIcon(
                icon = if (open) R.drawable.ic_close else R.drawable.ic_add,
                contentDescription = if (open) "收起菜单" else "展开菜单",
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}""",
        preview = { FabMenuPreview() },
    ),
    CatalogEntry(
        id = "recipe-rating-card",
        name = "评分反馈卡",
        category = CatalogCategory.RECIPES,
        description = "星级评分 + 心情文案 + 多选原因标签 + 提交按钮，常见于应用内评价与反馈弹层。",
        code = """var rating by remember { mutableIntStateOf(4) }
val tags = listOf("界面好看", "操作顺手", "速度很快")
var selectedTags by remember { mutableStateOf(setOf("界面好看")) }
val labels = listOf("", "很差", "一般", "还行", "不错", "超赞")
Column(
    Modifier
        .fillMaxWidth()
        .clip(styleShapeLg(LocalApkUiStyle.current))
        .background(MaterialTheme.colorScheme.surfaceContainerLow)
        .padding(14.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
) {
    Text("这次体验怎么样？", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        (1..5).forEach { star ->
            StyleIcon(
                icon = R.drawable.ic_star,
                contentDescription = star.toString() + " 星",
                tint = if (star <= rating) Color(0xFFF5A623)
                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.30f),
                modifier = Modifier.size(30.dp).clip(CircleShape).clickable { rating = star },
            )
        }
    }
    Text(
        "已选 " + rating + " 星 · " + labels[rating],
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        tags.forEach { tag ->
            StyleChip(
                text = tag,
                selected = tag in selectedTags,
                onClick = {
                    selectedTags = if (tag in selectedTags) selectedTags - tag else selectedTags + tag
                },
            )
        }
    }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            "已选 " + selectedTags.size + " 个标签",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        StyleButton(text = "提交评价", onClick = { }, primary = true)
    }
}""",
        preview = { RatingCardPreview() },
    ),
)

// ── 素材资源预览 ────────────────────────────────────────────────

private val catalogIconPack: List<Pair<String, Int>> = listOf(
    "ic_heart" to R.drawable.ic_heart,
    "ic_star" to R.drawable.ic_star,
    "ic_bookmark" to R.drawable.ic_bookmark,
    "ic_share" to R.drawable.ic_share,
    "ic_play" to R.drawable.ic_play,
    "ic_pause" to R.drawable.ic_pause,
    "ic_skip_next" to R.drawable.ic_skip_next,
    "ic_download" to R.drawable.ic_download,
    "ic_edit" to R.drawable.ic_edit,
    "ic_delete" to R.drawable.ic_delete,
    "ic_add" to R.drawable.ic_add,
    "ic_more" to R.drawable.ic_more,
    "ic_lock" to R.drawable.ic_lock,
    "ic_mail" to R.drawable.ic_mail,
    "ic_location" to R.drawable.ic_location,
    "ic_clock" to R.drawable.ic_clock,
    "ic_gift" to R.drawable.ic_gift,
    "ic_chat" to R.drawable.ic_chat,
    "ic_cart" to R.drawable.ic_cart,
    "ic_camera" to R.drawable.ic_camera,
    "ic_person" to R.drawable.ic_person,
    "ic_home" to R.drawable.ic_home,
    "ic_verified" to R.drawable.ic_verified,
    "ic_music" to R.drawable.ic_music,
    "ic_card" to R.drawable.ic_card,
    "ic_trending" to R.drawable.ic_trending,
    "ic_calendar" to R.drawable.ic_calendar,
)

private val catalogGradientPresets: List<Pair<String, List<Color>>> = listOf(
    "日落" to listOf(Color(0xFFFF7E5F), Color(0xFFFEB47B)),
    "海洋" to listOf(Color(0xFF2193B0), Color(0xFF6DD5ED)),
    "极光" to listOf(Color(0xFF00C9A7), Color(0xFF845EC2)),
    "樱花" to listOf(Color(0xFFFF9A9E), Color(0xFFFAD0C4)),
    "森林" to listOf(Color(0xFF11998E), Color(0xFF38EF7D)),
    "星空" to listOf(Color(0xFF141E30), Color(0xFF243B55)),
    "奶油" to listOf(Color(0xFFF6D365), Color(0xFFFDA085)),
    "赛博" to listOf(Color(0xFF8E2DE2), Color(0xFF4A00E0)),
)

private val catalogPalettePresets: List<Pair<String, Long>> = listOf(
    "海盐蓝" to 0xFF4A90D9,
    "抹茶" to 0xFF5B8C5A,
    "樱花" to 0xFFE86A92,
    "日落橙" to 0xFFFF7A45,
    "雾霾紫" to 0xFF7C6BA8,
    "森林绿" to 0xFF2E8B57,
    "奶油黄" to 0xFFD9A441,
    "极夜蓝" to 0xFF2C3E70,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun IconPackPreview() {
    val scheme = MaterialTheme.colorScheme
    var selected by remember { mutableStateOf("ic_heart") }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            catalogIconPack.forEach { (name, icon) ->
                val active = selected == name
                Box(
                    Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(if (active) scheme.primaryContainer else scheme.surfaceContainerHigh)
                        .clickable { selected = name },
                    contentAlignment = Alignment.Center,
                ) {
                    StyleIcon(
                        icon = icon,
                        contentDescription = name,
                        tint = if (active) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
        Pill("R.drawable." + selected, scheme.primaryContainer, scheme.onPrimaryContainer)
    }
}

@Composable
private fun GradientPresetsPreview() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        catalogGradientPresets.chunked(2).forEach { pair ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pair.forEach { (name, colors) ->
                    Box(
                        Modifier
                            .weight(1f)
                            .height(42.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Brush.linearGradient(colors)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = name,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                        )
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PalettePresetsPreview() {
    val scheme = MaterialTheme.colorScheme
    var selected by remember { mutableStateOf("海盐蓝") }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            catalogPalettePresets.forEach { (name, seed) ->
                val active = selected == name
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Box(
                        Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color(seed))
                            .border(
                                width = if (active) 3.dp else 1.dp,
                                color = if (active) scheme.onSurface else scheme.outlineVariant,
                                shape = CircleShape,
                            )
                            .clickable { selected = name },
                    )
                    Text(
                        text = name,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (active) scheme.onSurface else scheme.onSurfaceVariant,
                    )
                }
            }
        }
        Pill("已选：" + selected, scheme.primaryContainer, scheme.onPrimaryContainer)
    }
}

@Composable
private fun TypographyScalePreview() {
    val typography = MaterialTheme.typography
    val scheme = MaterialTheme.colorScheme
    val rows = listOf(
        "headlineMedium" to typography.headlineMedium,
        "titleLarge" to typography.titleLarge,
        "titleMedium" to typography.titleMedium,
        "bodyLarge" to typography.bodyLarge,
        "bodyMedium" to typography.bodyMedium,
        "labelLarge" to typography.labelLarge,
        "labelSmall" to typography.labelSmall,
    )
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        rows.forEach { (label, style) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant,
                    modifier = Modifier.width(100.dp),
                )
                Text(
                    text = "标题样式 Aa 123",
                    style = style,
                    maxLines = 1,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

// ── 成品区块预览 ────────────────────────────────────────────────

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AiPromptPreview() {
    val scheme = MaterialTheme.colorScheme
    val style = LocalApkUiStyle.current
    var input by remember { mutableStateOf("") }
    val suggestions = listOf("总结要点", "起个标题", "翻译英文")
    Column(
        Modifier
            .fillMaxWidth()
            .clip(styleShapeLg(style))
            .background(scheme.surfaceContainerHigh)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                Modifier.size(28.dp).clip(CircleShape).background(scheme.primary),
                contentAlignment = Alignment.Center,
            ) {
                StyleIcon(
                    icon = R.drawable.ic_guide,
                    contentDescription = null,
                    tint = scheme.onPrimary,
                    modifier = Modifier.size(16.dp),
                )
            }
            GradientText(
                text = "AI 助手",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            )
            Pill("Beta", scheme.primaryContainer, scheme.onPrimaryContainer)
        }
        StyleTextField(
            value = input,
            onValueChange = { input = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = "问点什么，或点下面的快捷指令",
            singleLine = false,
            minLines = 2,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            suggestions.forEach { suggestion ->
                StyleChip(
                    text = suggestion,
                    selected = input == suggestion,
                    onClick = { input = suggestion },
                )
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            StyleButton(
                text = "发送",
                onClick = { input = "" },
                enabled = input.isNotBlank(),
                primary = true,
            )
        }
    }
}

@Composable
private fun BentoStatsPreview() {
    val scheme = MaterialTheme.colorScheme
    val style = LocalApkUiStyle.current
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Column(
            Modifier
                .weight(1.1f)
                .height(132.dp)
                .clip(styleShapeLg(style))
                .background(Brush.linearGradient(listOf(scheme.primary, scheme.tertiary)))
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("今日步数", style = MaterialTheme.typography.labelMedium, color = scheme.onPrimary)
                AnimatedNumber(
                    value = 8420f,
                    suffix = " 步",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = scheme.onPrimary,
                )
            }
            Pill("+12%", scheme.onPrimary.copy(alpha = 0.22f), scheme.onPrimary)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            BentoMiniCard("专注", "2.5 h", scheme.secondaryContainer, scheme.onSecondaryContainer)
            BentoMiniCard("睡眠", "7.4 h", scheme.tertiaryContainer, scheme.onTertiaryContainer)
        }
    }
}

@Composable
private fun BentoMiniCard(label: String, value: String, container: Color, content: Color) {
    Column(
        Modifier
            .fillMaxWidth()
            .height(61.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(container)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = content.copy(alpha = 0.8f))
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = content)
    }
}

@Composable
private fun ProfileHeaderPreview() {
    val scheme = MaterialTheme.colorScheme
    var following by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ApkUiAvatar(name = "林小满", size = 56.dp)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("林小满", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    StyleIcon(
                        icon = R.drawable.ic_verified,
                        contentDescription = "已认证",
                        tint = scheme.primary,
                        modifier = Modifier.size(16.dp),
                    )
                }
                Text(
                    text = "@xiaoman · 设计爱好者",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
            StyleButton(
                text = if (following) "已关注" else "关注",
                onClick = { following = !following },
                primary = !following,
            )
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            ProfileStat("128", "动态")
            ProfileStat("2.4k", "关注")
            ProfileStat("18k", "粉丝")
        }
    }
}

@Composable
private fun ProfileStat(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun MemberCardPreview() {
    val scheme = MaterialTheme.colorScheme
    val shape = styleShapeLg(LocalApkUiStyle.current)
    Box(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Brush.linearGradient(listOf(scheme.primary, scheme.tertiary)))
            .padding(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "ApkUI Pro",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onPrimary,
                    modifier = Modifier.weight(1f),
                )
                Pill("已开通", scheme.onPrimary.copy(alpha = 0.22f), scheme.onPrimary)
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "¥68",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onPrimary,
                )
                Text(
                    text = "本月已省 · 有效期至 2027.12",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onPrimary.copy(alpha = 0.85f),
                )
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .glassEffect(shape = RoundedCornerShape(18.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StyleIcon(
                    icon = R.drawable.ic_card,
                    contentDescription = null,
                    tint = scheme.onPrimary,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "专属主题 · 云同步 · 去广告",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onPrimary,
                    modifier = Modifier.weight(1f),
                )
                StyleIcon(
                    icon = R.drawable.ic_chevron_right,
                    contentDescription = "查看权益",
                    tint = scheme.onPrimary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun ChatBubblesPreview() {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ChatBubble(text = "周末一起去新开的咖啡馆吗？", mine = false, avatar = "阿青")
        ChatBubble(text = "好呀，下午三点见 ☕", mine = true, avatar = "我")
        ChatBubble(text = "我把地址发你。", mine = false, avatar = "阿青")
    }
}

@Composable
private fun ChatBubble(text: String, mine: Boolean, avatar: String) {
    val scheme = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom,
    ) {
        if (!mine) {
            ApkUiAvatar(name = avatar, size = 26.dp)
            Spacer(Modifier.width(6.dp))
        }
        Box(
            Modifier
                .weight(1f, fill = false)
                .clip(
                    RoundedCornerShape(
                        topStart = 18.dp,
                        topEnd = 18.dp,
                        bottomStart = if (mine) 18.dp else 4.dp,
                        bottomEnd = if (mine) 4.dp else 18.dp,
                    ),
                )
                .background(if (mine) scheme.primary else scheme.surfaceContainerHigh)
                .padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = if (mine) scheme.onPrimary else scheme.onSurface,
            )
        }
        if (mine) {
            Spacer(Modifier.width(6.dp))
            ApkUiAvatar(name = avatar, size = 26.dp)
        }
    }
}

@Composable
private fun MediaPlayerPreview() {
    val scheme = MaterialTheme.colorScheme
    val style = LocalApkUiStyle.current
    var playing by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0.32f) }
    Column(
        Modifier
            .fillMaxWidth()
            .clip(styleShapeLg(style))
            .background(scheme.surfaceContainerHigh)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.linearGradient(listOf(scheme.tertiary, scheme.primary))),
                contentAlignment = Alignment.Center,
            ) {
                StyleIcon(
                    icon = R.drawable.ic_music,
                    contentDescription = null,
                    tint = scheme.onPrimary,
                    modifier = Modifier.size(24.dp),
                )
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Midnight Drive", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    text = "ApkUI Radio · 夜间频道",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                )
            }
            IconCircleButton(
                icon = if (playing) R.drawable.ic_pause else R.drawable.ic_play,
                contentDescription = if (playing) "暂停" else "播放",
                onClick = { playing = !playing },
                background = scheme.primary,
                tint = scheme.onPrimary,
                size = 40.dp,
            )
        }
        StyleSlider(value = progress, onValueChange = { progress = it }, modifier = Modifier.fillMaxWidth())
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("1:12", style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
            Spacer(Modifier.weight(1f))
            IconCircleButton(
                icon = R.drawable.ic_skip_next,
                contentDescription = "下一首",
                onClick = { progress = 0f },
                background = scheme.surfaceContainerHighest,
                tint = scheme.onSurfaceVariant,
                size = 30.dp,
            )
            Spacer(Modifier.width(8.dp))
            Text("3:45", style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun IconCircleButton(
    icon: Int,
    contentDescription: String,
    onClick: () -> Unit,
    background: Color,
    tint: Color,
    size: Dp,
) {
    Box(
        Modifier.size(size).clip(CircleShape).background(background).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        StyleIcon(
            icon = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(size * 0.5f),
        )
    }
}

@Composable
private fun ProductCardPreview() {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        ProductMiniCard(Modifier.weight(1f), "便携咖啡杯", "316 不锈钢 · 420ml", "¥89", "包邮")
        ProductMiniCard(Modifier.weight(1f), "桌面氛围灯", "三档色温 · 触控", "¥129", "新品")
    }
}

@Composable
private fun ProductMiniCard(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String,
    price: String,
    tag: String,
) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier
            .clip(styleShapeLg(LocalApkUiStyle.current))
            .background(scheme.surfaceContainerLow)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        ApkUiImagePlaceholder(
            modifier = Modifier.fillMaxWidth().height(86.dp),
            contentDescription = title,
        )
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
                maxLines = 1,
            )
            StatusTag(text = tag, level = StatusLevel.OK)
        }
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = scheme.onSurfaceVariant,
            maxLines = 1,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = price,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            Box(
                Modifier.size(28.dp).clip(CircleShape).background(scheme.primary).clickable { },
                contentAlignment = Alignment.Center,
            ) {
                StyleIcon(
                    icon = R.drawable.ic_add,
                    contentDescription = "加入购物车",
                    tint = scheme.onPrimary,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
private fun NotificationCenterPreview() {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        NotificationRow(R.drawable.ic_chat, "阿青", "周末一起去新开的咖啡馆吗？", "刚刚", unread = true)
        NotificationRow(R.drawable.ic_gift, "会员中心", "你的月度报告已生成", "10:24", unread = true)
        NotificationRow(R.drawable.ic_refresh, "系统更新", "ApkUiKit 0.12.1 已安装", "昨天", unread = false)
    }
}

@Composable
private fun NotificationRow(icon: Int, title: String, summary: String, time: String, unread: Boolean) {
    val scheme = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            Modifier.size(38.dp).clip(CircleShape).background(scheme.secondaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            StyleIcon(
                icon = icon,
                contentDescription = null,
                tint = scheme.onSecondaryContainer,
                modifier = Modifier.size(18.dp),
            )
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = if (unread) FontWeight.SemiBold else FontWeight.Normal,
                    maxLines = 1,
                )
                if (unread) {
                    Box(Modifier.size(7.dp).clip(CircleShape).background(scheme.primary))
                }
            }
            Text(
                text = summary,
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
        Text(time, style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
    }
}

@Composable
private fun CalendarStripPreview() {
    val scheme = MaterialTheme.colorScheme
    var selected by remember { mutableIntStateOf(3) }
    val days = listOf(
        "一" to "22",
        "二" to "23",
        "三" to "24",
        "四" to "25",
        "五" to "26",
        "六" to "27",
        "日" to "28",
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .clip(styleShapeLg(LocalApkUiStyle.current))
                .background(scheme.surfaceContainerLow)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            days.forEachIndexed { index, (label, date) ->
                val active = selected == index
                Column(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (active) scheme.primary else Color.Transparent)
                        .clickable { selected = index }
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (active) scheme.onPrimary else scheme.onSurfaceVariant,
                    )
                    Text(
                        text = date,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (active) scheme.onPrimary else scheme.onSurface,
                    )
                }
            }
        }
        Text(
            text = "已选：12 月 " + days[selected].second + " 日",
            style = MaterialTheme.typography.bodySmall,
            color = scheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun OnboardingPagerPreview() {
    val scheme = MaterialTheme.colorScheme
    val style = LocalApkUiStyle.current
    val pages = listOf(
        Triple(R.drawable.ic_guide, "快速上手", "三步完成主题接入，开箱即用。"),
        Triple(R.drawable.ic_palette, "四套皮肤", "同一份页面代码，一键切换设计语言。"),
        Triple(R.drawable.ic_check, "细节到位", "动效、圆角与按压反馈全部随皮肤联动。"),
    )
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth().height(150.dp),
        ) { page ->
            val (icon, title, desc) = pages[page]
            Column(
                Modifier
                    .fillMaxSize()
                    .clip(styleShapeLg(style))
                    .background(scheme.surfaceContainerHigh)
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
            ) {
                Box(
                    Modifier.size(48.dp).clip(CircleShape).background(scheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    StyleIcon(
                        icon = icon,
                        contentDescription = null,
                        tint = scheme.onPrimaryContainer,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    text = desc,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                pages.indices.forEach { index ->
                    Box(
                        Modifier
                            .height(6.dp)
                            .width(if (index == pagerState.currentPage) 20.dp else 6.dp)
                            .clip(CircleShape)
                            .background(
                                if (index == pagerState.currentPage) scheme.primary
                                else scheme.outlineVariant,
                            ),
                    )
                }
            }
            StyleButton(
                text = if (pagerState.currentPage == pages.lastIndex) "开始" else "下一步",
                onClick = {
                    scope.launch {
                        pagerState.animateScrollToPage((pagerState.currentPage + 1) % pages.size)
                    }
                },
                primary = true,
            )
        }
    }
}

@Composable
private fun FabMenuPreview() {
    val scheme = MaterialTheme.colorScheme
    val style = LocalApkUiStyle.current
    var open by remember { mutableStateOf(false) }
    var picked by remember { mutableStateOf("点右下角按钮展开操作") }
    val actions = listOf(
        R.drawable.ic_edit to "新建笔记",
        R.drawable.ic_camera to "拍照记录",
        R.drawable.ic_mail to "发送邮件",
    )
    Box(
        Modifier
            .fillMaxWidth()
            .height(230.dp)
            .clip(styleShapeLg(style))
            .background(scheme.surfaceContainerLow),
    ) {
        Text(
            text = picked,
            style = MaterialTheme.typography.bodyMedium,
            color = scheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.Center).padding(horizontal = 24.dp),
            textAlign = TextAlign.Center,
        )
        Column(
            Modifier.align(Alignment.BottomEnd).padding(14.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AnimatedVisibility(visible = open) {
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    actions.forEach { (icon, label) ->
                        Row(
                            Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(scheme.surfaceContainerHighest)
                                .clickable {
                                    picked = "已选择：" + label
                                    open = false
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(label, style = MaterialTheme.typography.labelLarge)
                            Box(
                                Modifier.size(30.dp).clip(CircleShape).background(scheme.primaryContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                StyleIcon(
                                    icon = icon,
                                    contentDescription = label,
                                    tint = scheme.onPrimaryContainer,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
            }
            Box(
                Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(scheme.primary)
                    .clickable { open = !open },
                contentAlignment = Alignment.Center,
            ) {
                StyleIcon(
                    icon = if (open) R.drawable.ic_close else R.drawable.ic_add,
                    contentDescription = if (open) "收起菜单" else "展开菜单",
                    tint = scheme.onPrimary,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RatingCardPreview() {
    val scheme = MaterialTheme.colorScheme
    val style = LocalApkUiStyle.current
    var rating by remember { mutableIntStateOf(4) }
    var selectedTags by remember { mutableStateOf(setOf("界面好看")) }
    val tags = listOf("界面好看", "操作顺手", "速度很快")
    val labels = listOf("", "很差", "一般", "还行", "不错", "超赞")
    Column(
        Modifier
            .fillMaxWidth()
            .clip(styleShapeLg(style))
            .background(scheme.surfaceContainerLow)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text("这次体验怎么样？", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            (1..5).forEach { star ->
                StyleIcon(
                    icon = R.drawable.ic_star,
                    contentDescription = star.toString() + " 星",
                    tint = if (star <= rating) Color(0xFFF5A623) else scheme.onSurfaceVariant.copy(alpha = 0.30f),
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .clickable { rating = star },
                )
            }
        }
        Text(
            text = "已选 " + rating + " 星 · " + labels[rating],
            style = MaterialTheme.typography.bodySmall,
            color = scheme.onSurfaceVariant,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            tags.forEach { tag ->
                StyleChip(
                    text = tag,
                    selected = tag in selectedTags,
                    onClick = {
                        selectedTags = if (tag in selectedTags) selectedTags - tag else selectedTags + tag
                    },
                )
            }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "已选 " + selectedTags.size + " 个标签",
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            StyleButton(text = "提交评价", onClick = {}, primary = true)
        }
    }
}
