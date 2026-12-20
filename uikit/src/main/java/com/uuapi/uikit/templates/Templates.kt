package com.uuapi.uikit.templates

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.uuapi.uikit.GroupCard
import com.uuapi.uikit.ListRow
import com.uuapi.uikit.RowDivider
import com.uuapi.uikit.RowSummary
import com.uuapi.uikit.RowTitle
import com.uuapi.uikit.StyleButton
import com.uuapi.uikit.StyleRowIcon
import com.uuapi.uikit.StyleSwitch
import com.uuapi.uikit.StyleTextField
import com.uuapi.uikit.SkeletonList
import com.uuapi.uikit.ToastHostState
import com.uuapi.uikit.UiAvatar
import com.uuapi.uikit.UiKitText
import com.uuapi.uikit.UiNotice
import com.uuapi.uikit.UiScaffold
import com.uuapi.uikit.UiTextRole
import com.uuapi.uikit.UiTokens
import com.uuapi.uikit.WindowWidthClass
import com.uuapi.uikit.NoteText
import com.uuapi.uikit.rememberWindowWidthClass
import com.uuapi.uikit.skinCaptionTextStyle
import com.uuapi.uikit.theme.LocalUiStyle
import com.uuapi.uikit.theme.styleShapeTile
import com.uuapi.uikit.theme.styleSurface
import androidx.compose.material3.Text
import com.uuapi.uikit.R

/**
 * Login screen block: brand header, username/password fields, inline error, loading submit and
 * optional forgot-password action. Embed inside [UiScaffold] or a centered page container.
 * The username field defaults to an email keyboard; pass [usernameKeyboardType] for phone or
 * plain-account logins. [contentPadding] is applied inside the scroll container, so it scrolls
 * with the content; use it to keep the last rows clear of a floating bar or the keyboard.
 */
@Composable
fun LoginTemplate(
    username: String,
    onUsernameChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    usernameLabel: String? = null,
    passwordLabel: String? = null,
    submitLabel: String? = null,
    forgotLabel: String? = null,
    onForgot: (() -> Unit)? = null,
    loading: Boolean = false,
    errorMessage: String? = null,
    enabled: Boolean = true,
    usernameKeyboardType: KeyboardType = KeyboardType.Email,
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    val scheme = MaterialTheme.colorScheme
    val layoutDirection = LocalLayoutDirection.current
    val resolvedTitle = title ?: stringResource(R.string.uikit_tpl_login_title)
    val resolvedSubtitle = subtitle ?: stringResource(R.string.uikit_tpl_login_subtitle)
    val resolvedUser = usernameLabel ?: stringResource(R.string.uikit_tpl_username)
    val resolvedPass = passwordLabel ?: stringResource(R.string.uikit_tpl_password)
    val resolvedSubmit = submitLabel ?: stringResource(R.string.uikit_tpl_sign_in)
    val resolvedForgot = forgotLabel ?: stringResource(R.string.uikit_tpl_forgot)
    val canSubmit = enabled && !loading && username.isNotBlank() && password.isNotBlank()
    val focusManager = LocalFocusManager.current
    Column(
        modifier
            .fillMaxWidth()
            .widthIn(max = 420.dp)
            .verticalScroll(rememberScrollState())
            .applyContentPadding(contentPadding, layoutDirection)
            .padding(horizontal = 24.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Spacer(Modifier.height(12.dp))
        UiKitText(
            text = resolvedTitle,
            role = UiTextRole.PageTitle,
            color = scheme.onSurface,
            fontWeight = FontWeight.SemiBold,
        )
        UiKitText(
            text = resolvedSubtitle,
            role = UiTextRole.PageSubtitle,
            color = scheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(6.dp))
        if (errorMessage != null) {
            UiNotice(message = errorMessage, tone = com.uuapi.uikit.NoticeTone.ERROR)
        }
        StyleTextField(
            value = username,
            onValueChange = onUsernameChange,
            label = resolvedUser,
            enabled = enabled && !loading,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = usernameKeyboardType),
        )
        StyleTextField(
            value = password,
            onValueChange = onPasswordChange,
            label = resolvedPass,
            enabled = enabled && !loading,
            isPassword = true,
            singleLine = true,
        )
        StyleButton(
            text = resolvedSubmit,
            onClick = onSubmit,
            modifier = Modifier.fillMaxWidth(),
            enabled = canSubmit,
            primary = true,
            loading = loading,
        )
        if (onForgot != null) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = UiTokens.Sizes.touchTarget)
                    .clip(styleShapeTile(LocalUiStyle.current))
                    .clickable(enabled = enabled && !loading, role = Role.Button, onClick = onForgot),
                contentAlignment = Alignment.Center,
            ) {
                UiKitText(
                    text = resolvedForgot,
                    role = UiTextRole.ActionLabel,
                    color = scheme.primary,
                )
            }
        }
    }
}

/**
 * Verification-code block: code field, inline error, verify button and a resend action that
 * displays [resendRemainingSeconds] until the caller enables resending. [contentPadding] behaves
 * as in [LoginTemplate].
 */
@Composable
fun VerifyCodeTemplate(
    code: String,
    onCodeChange: (String) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    codeLabel: String? = null,
    submitLabel: String? = null,
    resendLabel: String? = null,
    resendRemainingSeconds: Int = 0,
    onResend: (() -> Unit)? = null,
    loading: Boolean = false,
    errorMessage: String? = null,
    enabled: Boolean = true,
    codeLength: Int = 6,
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    val scheme = MaterialTheme.colorScheme
    val layoutDirection = LocalLayoutDirection.current
    val resolvedTitle = title ?: stringResource(R.string.uikit_tpl_verify_title)
    val resolvedSubtitle = subtitle ?: stringResource(R.string.uikit_tpl_verify_subtitle)
    val resolvedCode = codeLabel ?: stringResource(R.string.uikit_tpl_code)
    val resolvedSubmit = submitLabel ?: stringResource(R.string.uikit_tpl_verify)
    val resolvedResend = resendLabel ?: stringResource(R.string.uikit_tpl_resend)
    val waiting = resendRemainingSeconds > 0
    val resendText = if (waiting) {
        stringResource(R.string.uikit_tpl_resend_wait, resendRemainingSeconds)
    } else {
        resolvedResend
    }
    val canSubmit = enabled && !loading && code.length == codeLength
    Column(
        modifier
            .fillMaxWidth()
            .widthIn(max = 420.dp)
            .verticalScroll(rememberScrollState())
            .applyContentPadding(contentPadding, layoutDirection)
            .padding(horizontal = 24.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Spacer(Modifier.height(12.dp))
        UiKitText(
            text = resolvedTitle,
            role = UiTextRole.PageTitle,
            color = scheme.onSurface,
            fontWeight = FontWeight.SemiBold,
        )
        UiKitText(
            text = resolvedSubtitle,
            role = UiTextRole.PageSubtitle,
            color = scheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(6.dp))
        if (errorMessage != null) {
            UiNotice(message = errorMessage, tone = com.uuapi.uikit.NoticeTone.ERROR)
        }
        StyleTextField(
            value = code,
            onValueChange = { next -> onCodeChange(next.filter { it.isDigit() }.take(codeLength)) },
            label = resolvedCode,
            enabled = enabled && !loading,
            singleLine = true,
            maxLength = codeLength,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.NumberPassword,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(onDone = { if (canSubmit) onSubmit() }),
        )
        StyleButton(
            text = resolvedSubmit,
            onClick = onSubmit,
            modifier = Modifier.fillMaxWidth(),
            enabled = canSubmit,
            primary = true,
            loading = loading,
        )
        if (onResend != null) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = UiTokens.Sizes.touchTarget)
                    .clip(styleShapeTile(LocalUiStyle.current))
                    .clickable(
                        enabled = enabled && !loading && !waiting,
                        role = Role.Button,
                        onClick = onResend,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                UiKitText(
                    text = resendText,
                    role = UiTextRole.ActionLabel,
                    color = if (waiting) scheme.onSurfaceVariant.copy(alpha = 0.6f) else scheme.primary,
                )
            }
        }
    }
}

/** One metric tile in [DashboardTemplate]. */
data class DashboardMetric(val label: String, val value: String, val hint: String? = null)

/** One recent-activity row in [DashboardTemplate]. */
data class DashboardItem(val title: String, val subtitle: String? = null)

/**
 * Dashboard block: greeting header, responsive two-column metric tiles, recent activity card
 * and a loading skeleton state. Uses [UiTokens] spacing and skin surfaces throughout.
 * [contentPadding] is applied inside the scroll container, so it scrolls with the content.
 */
@Composable
fun DashboardTemplate(
    greeting: String,
    metrics: List<DashboardMetric>,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    recentTitle: String? = null,
    recentItems: List<DashboardItem> = emptyList(),
    onItemClick: ((Int) -> Unit)? = null,
    loading: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    val scheme = MaterialTheme.colorScheme
    val resolvedRecent = recentTitle ?: stringResource(R.string.uikit_tpl_recent)
    Column(
        modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .applyContentPadding(contentPadding, LocalLayoutDirection.current)
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(UiTokens.Spacing.md),
    ) {
        Column(Modifier.padding(horizontal = UiTokens.Spacing.lg)) {
            UiKitText(
                text = greeting,
                role = UiTextRole.PageTitle,
                color = scheme.onSurface,
                fontWeight = FontWeight.SemiBold,
            )
            if (!subtitle.isNullOrEmpty()) {
                UiKitText(
                    text = subtitle,
                    role = UiTextRole.PageSubtitle,
                    color = scheme.onSurfaceVariant,
                )
            }
        }
        if (loading) {
            SkeletonList(rows = 3)
            return@Column
        }
        Column(
            Modifier.fillMaxWidth().padding(horizontal = UiTokens.Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(UiTokens.Spacing.md),
        ) {
            metrics.chunked(2).forEach { row ->
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(UiTokens.Spacing.md),
                ) {
                    row.forEach { metric ->
                        MetricTile(metric = metric, modifier = Modifier.weight(1f))
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
        if (recentItems.isNotEmpty()) {
            Column(Modifier.padding(top = UiTokens.Spacing.sm)) {
                UiKitText(
                    text = resolvedRecent,
                    role = UiTextRole.SectionHeader,
                    color = scheme.primary,
                    modifier = Modifier.padding(start = 28.dp, end = 28.dp, bottom = 8.dp),
                )
                GroupCard {
                    recentItems.forEachIndexed { index, item ->
                        ListRow(
                            headline = { RowTitle(item.title) },
                            supporting = item.subtitle?.takeIf { it.isNotBlank() }?.let { text -> { RowSummary(text) } },
                            onClick = onItemClick?.let { click -> { click(index) } },
                        )
                        if (index != recentItems.lastIndex) RowDivider()
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun MetricTile(metric: DashboardMetric, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier
            .clip(styleShapeTile(LocalUiStyle.current))
            .styleSurface(
                shape = styleShapeTile(LocalUiStyle.current),
                containerColor = scheme.surfaceContainerHigh,
            )
            .padding(UiTokens.Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        UiKitText(metric.label, UiTextRole.Note, color = scheme.onSurfaceVariant)
        UiKitText(
            text = metric.value,
            role = UiTextRole.ChartValue,
            color = scheme.onSurface,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
        if (!metric.hint.isNullOrEmpty()) {
            UiKitText(metric.hint, UiTextRole.ChartLabel, color = scheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

/** One row in [ListDetailTemplate]. */
data class ListDetailEntry(
    val id: String,
    val title: String,
    val subtitle: String? = null,
    val badge: String? = null,
)

/**
 * Adaptive list/detail template. Expanded windows show the list and detail side by side; compact
 * windows navigate between list and detail using [selectedId]/[onSelect]. The detail slot receives
 * the selected entry or null on wide layouts with nothing selected.
 *
 * In a compact window the system back gesture returns from the detail to the list; pass [onBack]
 * to handle that yourself instead, for example to leave the screen. [contentPadding] is applied
 * inside the list's scroll container, so it scrolls with the content.
 */
@Composable
fun ListDetailTemplate(
    entries: List<ListDetailEntry>,
    selectedId: String?,
    onSelect: (String?) -> Unit,
    detail: @Composable (ListDetailEntry?) -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    backLabel: String? = null,
    emptyTitle: String? = null,
    emptyDescription: String? = null,
    onBack: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    val scheme = MaterialTheme.colorScheme
    val window = rememberWindowWidthClass()
    val twoPane = window.isAtLeast(WindowWidthClass.EXPANDED)
    val selected = entries.firstOrNull { it.id == selectedId }
    val resolvedTitle = title ?: stringResource(R.string.uikit_tpl_list_title)
    val resolvedBack = backLabel ?: stringResource(R.string.uikit_tpl_back)
    val resolvedEmptyTitle = emptyTitle ?: stringResource(R.string.uikit_tpl_empty_title)
    val resolvedEmptyDesc = emptyDescription ?: stringResource(R.string.uikit_tpl_empty_desc)
    val resolvedNoSelection = stringResource(R.string.uikit_tpl_no_selection)
    val layoutDirection = LocalLayoutDirection.current

    if (!twoPane && selected != null) {
        // Mirrors the on-screen back label: leaving the detail reselects nothing.
        BackHandler { if (onBack != null) onBack() else onSelect(null) }
    }

    // Owned by the template rather than the list branch, so the list keeps its scroll position
    // when a compact window swaps it for the detail pane and back (or the window grows to two panes).
    val listScrollState = rememberScrollState()

    val listPane = @Composable {
        Column(Modifier.fillMaxSize()) {
            UiKitText(
                text = resolvedTitle,
                role = UiTextRole.SectionHeader,
                color = scheme.primary,
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 8.dp),
            )
            if (entries.isEmpty()) {
                com.uuapi.uikit.EmptyState(
                    icon = R.drawable.ic_uikit_empty,
                    title = resolvedEmptyTitle,
                    description = resolvedEmptyDesc,
                )
            } else {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .verticalScroll(listScrollState)
                        .applyContentPadding(contentPadding, layoutDirection),
                ) {
                    GroupCard {
                        entries.forEachIndexed { index, entry ->
                            val isSelected = entry.id == selectedId
                            ListRow(
                                headline = {
                                    RowTitle(
                                        text = entry.title,
                                        color = if (isSelected) scheme.primary else androidx.compose.ui.graphics.Color.Unspecified,
                                    )
                                },
                                supporting = entry.subtitle?.takeIf { it.isNotBlank() }?.let { text -> { RowSummary(text) } },
                                trailing = entry.badge?.let { badge ->
                                    { UiKitText(badge, UiTextRole.Pill, color = scheme.primary) }
                                },
                                onClick = { onSelect(entry.id) },
                                modifier = if (isSelected) {
                                    Modifier.background(scheme.primary.copy(alpha = 0.08f))
                                } else {
                                    Modifier
                                },
                            )
                            if (index != entries.lastIndex) RowDivider()
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }

    Box(modifier.fillMaxSize()) {
        if (twoPane) {
            Row(Modifier.fillMaxSize()) {
                Box(Modifier.width(340.dp).fillMaxSize()) { listPane() }
                Box(
                    Modifier
                        .width(1.dp)
                        .fillMaxHeight()
                        .background(scheme.outlineVariant.copy(alpha = 0.5f)),
                )
                Box(Modifier.weight(1f).fillMaxSize()) {
                    if (selected != null) {
                        detail(selected)
                    } else {
                        Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                            UiKitText(
                                text = resolvedNoSelection,
                                role = UiTextRole.Note,
                                color = scheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }
        } else if (selected != null) {
            Column(Modifier.fillMaxSize()) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = UiTokens.Sizes.touchTarget)
                        .clickable(role = Role.Button) { onSelect(null) }
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    UiKitText(resolvedBack, UiTextRole.ActionLabel, color = scheme.primary)
                }
                Box(Modifier.weight(1f).fillMaxSize()) { detail(selected) }
            }
        } else {
            listPane()
        }
    }
}

/** One setting row in [SettingsTemplate]. */
data class TemplateSetting(
    val id: String,
    val title: String,
    val summary: String = "",
    val icon: Int? = null,
    val checked: Boolean? = null,
    val trailingText: String? = null,
)

/** One titled group of [TemplateSetting] rows. */
data class TemplateSettingSection(val title: String, val items: List<TemplateSetting>)

/**
 * Settings screen template: [UiScaffold] shell with grouped toggle/action rows. Toggle rows call
 * [onToggle]; navigation rows call [onItemClick].
 */
@Composable
fun SettingsTemplate(
    title: String,
    sections: List<TemplateSettingSection>,
    onItemClick: (String) -> Unit,
    onToggle: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    navigationIcon: (@Composable () -> Unit)? = null,
    bottomBar: (@Composable androidx.compose.foundation.layout.BoxScope.() -> Unit)? = null,
    contentWindowInsets: WindowInsets = WindowInsets.safeDrawing,
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    val scheme = MaterialTheme.colorScheme
    UiScaffold(
        title = title,
        subtitle = subtitle,
        modifier = modifier,
        navigationIcon = navigationIcon,
        bottomBar = bottomBar,
        contentWindowInsets = contentWindowInsets,
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .applyContentPadding(contentPadding, LocalLayoutDirection.current)
                .padding(bottom = padding.calculateBottomPadding()),
        ) {
            Spacer(Modifier.height(4.dp))
            sections.forEach { section ->
                UiKitText(
                    text = section.title,
                    role = UiTextRole.SectionHeader,
                    color = scheme.primary,
                    modifier = Modifier.padding(start = 28.dp, end = 28.dp, top = 16.dp, bottom = 8.dp),
                )
                GroupCard {
                    section.items.forEachIndexed { index, item ->
                        val checked = item.checked
                        ListRow(
                            leading = item.icon?.let { icon -> { StyleRowIcon(icon) } },
                            headline = { RowTitle(item.title) },
                            supporting = item.summary.takeIf { it.isNotBlank() }?.let { text -> { RowSummary(text) } },
                            trailing = when {
                                checked != null -> {
                                    {
                                        StyleSwitch(
                                            checked = checked,
                                            onCheckedChange = { onToggle(item.id, it) },
                                        )
                                    }
                                }
                                item.trailingText != null -> {
                                    { UiKitText(item.trailingText, UiTextRole.Note, color = scheme.onSurfaceVariant) }
                                }
                                else -> null
                            },
                            onClick = {
                                if (checked != null) onToggle(item.id, !checked) else onItemClick(item.id)
                            },
                        )
                        if (index != section.items.lastIndex) RowDivider()
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

/** One action/link row in [AboutTemplate]. */
data class AboutLink(
    val title: String,
    val summary: String = "",
    val icon: Int? = null,
    val onClick: () -> Unit,
)

/**
 * About screen template: app avatar/name/version, description, grouped links and an open-source
 * licenses action. Pair with AboutLibraries on the host side for the licenses page.
 * [contentPadding] is applied inside the scroll container, so it scrolls with the content.
 */
@Composable
fun AboutTemplate(
    appName: String,
    version: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    icon: (@Composable (Modifier) -> Unit)? = null,
    links: List<AboutLink> = emptyList(),
    onLicenses: (() -> Unit)? = null,
    licensesLabel: String? = null,
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    val scheme = MaterialTheme.colorScheme
    val resolvedLicenses = licensesLabel ?: stringResource(R.string.uikit_tpl_licenses)
    Column(
        modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .applyContentPadding(contentPadding, LocalLayoutDirection.current)
            .padding(vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        UiAvatar(
            name = appName,
            size = 76.dp,
            image = icon,
        )
        UiKitText(
            text = appName,
            role = UiTextRole.EmptyTitle,
            color = scheme.onSurface,
            fontWeight = FontWeight.SemiBold,
        )
        UiKitText(
            text = version,
            role = UiTextRole.Note,
            color = scheme.onSurfaceVariant,
        )
        if (!description.isNullOrBlank()) {
            Text(
                text = description,
                style = skinCaptionTextStyle(),
                color = scheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 32.dp, vertical = 4.dp),
            )
        }
        Spacer(Modifier.height(12.dp))
        val allRows = links + if (onLicenses != null) {
            listOf(AboutLink(title = resolvedLicenses, onClick = onLicenses))
        } else {
            emptyList()
        }
        if (allRows.isNotEmpty()) {
            GroupCard {
                allRows.forEachIndexed { index, link ->
                    ListRow(
                        leading = link.icon?.let { iconRes -> { StyleRowIcon(iconRes) } },
                        headline = { RowTitle(link.title) },
                        supporting = link.summary.takeIf { it.isNotBlank() }?.let { text -> { RowSummary(text) } },
                        onClick = link.onClick,
                    )
                    if (index != allRows.lastIndex) RowDivider()
                }
            }
        }
        NoteText(
            text = stringResource(R.string.uikit_tpl_about_note),
            modifier = Modifier.padding(horizontal = 28.dp, vertical = 12.dp),
        )
    }
}

/** Applies a [PaddingValues] using the ambient [LayoutDirection] for start/end sides. */
private fun Modifier.applyContentPadding(values: PaddingValues, direction: LayoutDirection): Modifier = padding(
    start = values.calculateStartPadding(direction),
    top = values.calculateTopPadding(),
    end = values.calculateEndPadding(direction),
    bottom = values.calculateBottomPadding(),
)
