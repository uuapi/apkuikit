package com.uuapi.uikit

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.uuapi.uikit.theme.LocalUiStyle
import com.uuapi.uikit.theme.UiStyle
import com.uuapi.uikit.theme.styleDialogShape
import com.itos.coui.dialog.CouiDialogAction
import com.itos.coui.dialog.CouiDialogActionStyle
import com.itos.coui.dialog.CouiDialogPlacement
import com.itos.coui.dialog.Dialog as CouiDialog
import kotlinx.collections.immutable.persistentListOf
import top.yukonga.miuix.kmp.window.WindowDialog
import ui.feice.mochi.basic.MochiDialog
import ui.feice.mochi.basic.MochiDialogAction

/** One page of [FirstRunGuide]. */
data class GuideStep(val icon: Int, val title: String, val lines: List<String>)

/** A skippable multi-page welcome dialog which scrolls on short screens and at large font scales. */
@Composable
fun FirstRunGuide(
    steps: List<GuideStep>,
    onDismiss: () -> Unit,
    startLabel: String = "开始使用",
    previousLabel: String = "上一步",
    skipLabel: String = "跳过",
    nextLabel: String = "下一步",
    pageDescriptionFormat: (page: Int, count: Int) -> String = { page, count -> "第 $page 页，共 $count 页" },
) {
    if (steps.isEmpty()) return
    var page by rememberSaveable { mutableIntStateOf(0) }
    val safePage = page.coerceIn(0, steps.lastIndex)
    if (page != safePage) page = safePage
    val last = steps.lastIndex

    if (LocalUiStyle.current == UiStyle.MOCHI) {
        MochiFirstRunGuide(steps, safePage, { page = it }, onDismiss, startLabel, previousLabel, skipLabel, nextLabel, pageDescriptionFormat)
        return
    }
    if (LocalUiStyle.current == UiStyle.COUI) {
        CouiFirstRunGuide(steps, safePage, { page = it }, onDismiss, startLabel, previousLabel, skipLabel, nextLabel, pageDescriptionFormat)
        return
    }
    if (LocalUiStyle.current == UiStyle.MIUIX) {
        MiuixFirstRunGuide(steps, safePage, { page = it }, onDismiss, startLabel, previousLabel, skipLabel, nextLabel, pageDescriptionFormat)
        return
    }

    Dialog(
        onDismissRequest = { if (safePage > 0) page-- else onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false),
    ) {
        Box(
            Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).padding(24.dp, 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                modifier = Modifier.widthIn(max = 480.dp),
                shape = styleDialogShape(LocalUiStyle.current),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                tonalElevation = 0.dp,
            ) {
                Column(Modifier.widthIn(max = 480.dp).verticalScroll(rememberScrollState()).padding(28.dp)) {
                    AnimatedContent(
                        targetState = safePage,
                        transitionSpec = {
                            val forward = targetState > initialState
                            (slideInHorizontally(tween(280)) { if (forward) it else -it } + fadeIn(tween(220))) togetherWith
                                (slideOutHorizontally(tween(240)) { if (forward) -it else it } + fadeOut(tween(180)))
                        },
                        label = "guidePage",
                    ) { current -> GuidePageBody(steps[current]) }
                    GuideDots(steps.size, safePage, pageDescriptionFormat)
                    Spacer(Modifier.height(18.dp))
                    GuideButtons(safePage, last, startLabel, previousLabel, skipLabel, nextLabel, { page = it }, onDismiss)
                }
            }
        }
    }
}

@Composable
private fun CouiFirstRunGuide(
    steps: List<GuideStep>,
    page: Int,
    onPageChange: (Int) -> Unit,
    onDismiss: () -> Unit,
    startLabel: String,
    previousLabel: String,
    skipLabel: String,
    nextLabel: String,
    pageDescriptionFormat: (Int, Int) -> String,
) {
    val step = steps[page]
    val last = steps.lastIndex
    val rows = buildList {
        if (page == 0) {
            add(listOf(CouiDialogAction(skipLabel, onClick = onDismiss, style = CouiDialogActionStyle.Transparent)))
        } else {
            add(listOf(
                CouiDialogAction(previousLabel, onClick = { onPageChange(page - 1) }, style = CouiDialogActionStyle.Transparent),
                CouiDialogAction(skipLabel, onClick = onDismiss, style = CouiDialogActionStyle.Transparent),
            ))
        }
        add(listOf(
            CouiDialogAction(
                text = if (page == last) startLabel else nextLabel,
                onClick = { if (page == last) onDismiss() else onPageChange(page + 1) },
                style = CouiDialogActionStyle.Primary,
            ),
        ))
    }
    CouiDialog(
        onDismissRequest = { if (page > 0) onPageChange(page - 1) else onDismiss() },
        actionRows = rows,
        title = step.title,
        placement = CouiDialogPlacement.Center,
        content = {
            Column(
                Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                GuideIcon(step)
                GuideLines(step)
                GuideDots(steps.size, page, pageDescriptionFormat)
            }
        },
    )
}

@Composable
private fun MiuixFirstRunGuide(
    steps: List<GuideStep>,
    page: Int,
    onPageChange: (Int) -> Unit,
    onDismiss: () -> Unit,
    startLabel: String,
    previousLabel: String,
    skipLabel: String,
    nextLabel: String,
    pageDescriptionFormat: (Int, Int) -> String,
) {
    val step = steps[page]
    WindowDialog(
        show = true,
        title = step.title,
        onDismissRequest = { if (page > 0) onPageChange(page - 1) else onDismiss() },
        content = {
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                GuideIcon(step)
                GuideLines(step)
                GuideDots(steps.size, page, pageDescriptionFormat)
                Spacer(Modifier.height(8.dp))
                GuideButtons(page, steps.lastIndex, startLabel, previousLabel, skipLabel, nextLabel, onPageChange, onDismiss)
            }
        },
    )
}

@Composable
private fun GuideIcon(step: GuideStep) {
    Box(
        Modifier.size(76.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        StyleIcon(step.icon, null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(34.dp))
    }
}

@Composable
private fun GuideLines(step: GuideStep) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        step.lines.forEach { line ->
            UiKitText(line, UiTextRole.GuideBody, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Start)
        }
    }
}

@Composable
private fun MochiFirstRunGuide(
    steps: List<GuideStep>,
    page: Int,
    onPageChange: (Int) -> Unit,
    onDismiss: () -> Unit,
    startLabel: String,
    previousLabel: String,
    skipLabel: String,
    nextLabel: String,
    pageDescriptionFormat: (Int, Int) -> String,
) {
    val step = steps[page]
    MochiDialog(
        visible = true,
        onDismissRequest = { if (page > 0) onPageChange(page - 1) else onDismiss() },
        title = step.title,
        actions = persistentListOf<MochiDialogAction>(),
        icon = {
            Box(
                Modifier.size(64.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                StyleIcon(step.icon, null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(30.dp))
            }
        },
        dismissOnOutsideTap = false,
    ) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            AnimatedContent(
                targetState = page,
                transitionSpec = {
                    val forward = targetState > initialState
                    (slideInHorizontally(tween(280)) { if (forward) it else -it } + fadeIn(tween(220))) togetherWith
                        (slideOutHorizontally(tween(240)) { if (forward) -it else it } + fadeOut(tween(180)))
                },
                label = "mochiGuidePage",
            ) { current ->
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    steps[current].lines.forEach { line ->
                        UiKitText(line, UiTextRole.GuideBody, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            GuideDots(steps.size, page, pageDescriptionFormat)
            GuideButtons(page, steps.lastIndex, startLabel, previousLabel, skipLabel, nextLabel, onPageChange, onDismiss)
        }
    }
}

@Composable
private fun GuidePageBody(step: GuideStep) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.size(76.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            StyleIcon(step.icon, null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(34.dp))
        }
        Spacer(Modifier.height(20.dp))
        UiKitText(step.title, UiTextRole.GuideTitle, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(12.dp))
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            step.lines.forEach { line ->
                UiKitText(line, UiTextRole.GuideBody, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Start)
            }
        }
    }
}

@Composable
private fun GuideDots(
    count: Int,
    page: Int,
    pageDescriptionFormat: (Int, Int) -> String,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = 20.dp)
            .clearAndSetSemantics {
                contentDescription = pageDescriptionFormat(page + 1, count)
            },
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(count) { index ->
            val active = index == page
            Box(
                Modifier.padding(horizontal = 3.dp).height(8.dp).width(if (active) 24.dp else 8.dp)
                    .clip(CircleShape)
                    .background(if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
            )
        }
    }
}

@Composable
private fun GuideButtons(
    page: Int,
    last: Int,
    startLabel: String,
    previousLabel: String,
    skipLabel: String,
    nextLabel: String,
    onPageChange: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val mochi = LocalUiStyle.current == UiStyle.MOCHI
    if (mochi) {
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        ) {
            if (page > 0) StyleButton(previousLabel, { onPageChange(page - 1) })
            StyleButton(skipLabel, onDismiss)
            if (page < last) StyleButton(nextLabel, { onPageChange(page + 1) }, primary = true)
            else StyleButton(startLabel, onDismiss, primary = true)
        }
        return
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        if (page > 0) {
            TextButton(onClick = { onPageChange(page - 1) }) {
                UiKitText(previousLabel, UiTextRole.ActionLabel, color = MaterialTheme.colorScheme.primary)
            }
        } else Spacer(Modifier.width(64.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            TextButton(onClick = onDismiss) {
                UiKitText(skipLabel, UiTextRole.ActionLabel, color = MaterialTheme.colorScheme.primary)
            }
            if (page < last) {
                TextButton(onClick = { onPageChange(page + 1) }) {
                    UiKitText(nextLabel, UiTextRole.ActionLabel, color = MaterialTheme.colorScheme.primary)
                }
            } else StyleButton(startLabel, onDismiss, primary = true)
        }
    }
}
