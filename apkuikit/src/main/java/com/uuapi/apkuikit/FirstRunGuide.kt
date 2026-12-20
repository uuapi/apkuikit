package com.uuapi.apkuikit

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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.uuapi.apkuikit.R
import com.uuapi.apkuikit.motionDuration
import com.uuapi.apkuikit.theme.LocalApkUiStyle
import com.uuapi.apkuikit.theme.ApkUiStyle
import com.uuapi.apkuikit.theme.styleDialogShape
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

/** Builds [FirstRunGuide]'s "page X of N" description from the string resources of the locale. */
@Composable
private fun rememberGuidePageDescription(): (page: Int, count: Int) -> String {
    val template = stringResource(R.string.apkuikit_guide_page_description)
    return remember(template) {
        { page, count -> String.format(template, page, count) }
    }
}

/**
 * A skippable multi-page welcome dialog which scrolls on short screens and at large font scales.
 * Labels default to the library's string resources; page transitions respect the global motion
 * switch.
 */
@Composable
fun FirstRunGuide(
    steps: List<GuideStep>,
    onDismiss: () -> Unit,
    startLabel: String = stringResource(R.string.apkuikit_guide_start),
    previousLabel: String = stringResource(R.string.apkuikit_guide_previous),
    skipLabel: String = stringResource(R.string.apkuikit_guide_skip),
    nextLabel: String = stringResource(R.string.apkuikit_guide_next),
    pageDescriptionFormat: (page: Int, count: Int) -> String = rememberGuidePageDescription(),
) {
    if (steps.isEmpty()) return
    var page by rememberSaveable { mutableIntStateOf(0) }
    val safePage = page.coerceIn(0, steps.lastIndex)
    // A restored page index can exceed a shorter step list; correct the saved state outside of
    // composition instead of writing it while composing.
    LaunchedEffect(page, safePage) {
        if (page != safePage) page = safePage
    }
    val last = steps.lastIndex
    val slideInDuration = motionDuration(280)
    val fadeInDuration = motionDuration(220)
    val slideOutDuration = motionDuration(240)
    val fadeOutDuration = motionDuration(180)

    if (LocalApkUiStyle.current == ApkUiStyle.MOCHI) {
        MochiFirstRunGuide(steps, safePage, { page = it }, onDismiss, startLabel, previousLabel, skipLabel, nextLabel, pageDescriptionFormat)
        return
    }
    if (LocalApkUiStyle.current == ApkUiStyle.COUI) {
        CouiFirstRunGuide(steps, safePage, { page = it }, onDismiss, startLabel, previousLabel, skipLabel, nextLabel, pageDescriptionFormat)
        return
    }
    if (LocalApkUiStyle.current == ApkUiStyle.MIUIX) {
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
                shape = styleDialogShape(LocalApkUiStyle.current),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                tonalElevation = 0.dp,
            ) {
                Column(Modifier.widthIn(max = 480.dp).verticalScroll(rememberScrollState()).padding(28.dp)) {
                    AnimatedContent(
                        targetState = safePage,
                        transitionSpec = {
                            val forward = targetState > initialState
                            (slideInHorizontally(tween(slideInDuration)) { if (forward) it else -it } +
                                fadeIn(tween(fadeInDuration))) togetherWith
                                (slideOutHorizontally(tween(slideOutDuration)) { if (forward) -it else it } +
                                    fadeOut(tween(fadeOutDuration)))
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
    val actions = buildList {
        if (page > 0) {
            add(CouiDialogAction(previousLabel, onClick = { onPageChange(page - 1) }, style = CouiDialogActionStyle.Transparent))
        }
        add(CouiDialogAction(skipLabel, onClick = onDismiss, style = CouiDialogActionStyle.Transparent))
        add(
            CouiDialogAction(
                text = if (page == last) startLabel else nextLabel,
                onClick = { if (page == last) onDismiss() else onPageChange(page + 1) },
                style = CouiDialogActionStyle.Primary,
            ),
        )
    }
    val rows = listOf(actions)
    CouiDialog(
        onDismissRequest = { if (page > 0) onPageChange(page - 1) else onDismiss() },
        actionRows = rows,
        title = step.title,
        placement = CouiDialogPlacement.Center,
        content = {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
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
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                GuideIcon(step)
                GuideLines(step)
                GuideDots(steps.size, page, pageDescriptionFormat)
                Spacer(Modifier.height(4.dp))
                GuideButtons(page, steps.lastIndex, startLabel, previousLabel, skipLabel, nextLabel, onPageChange, onDismiss)
            }
        },
    )
}

@Composable
private fun GuideIcon(step: GuideStep) {
    Box(
        Modifier.size(64.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        StyleIcon(step.icon, null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(30.dp))
    }
}

@Composable
private fun GuideLines(step: GuideStep) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        step.lines.forEach { line ->
            ApkUiKitText(line, ApkUiTextRole.GuideBody, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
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
    val slideInDuration = motionDuration(280)
    val fadeInDuration = motionDuration(220)
    val slideOutDuration = motionDuration(240)
    val fadeOutDuration = motionDuration(180)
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
                    (slideInHorizontally(tween(slideInDuration)) { if (forward) it else -it } + fadeIn(tween(fadeInDuration))) togetherWith
                        (slideOutHorizontally(tween(slideOutDuration)) { if (forward) -it else it } + fadeOut(tween(fadeOutDuration)))
                },
                label = "mochiGuidePage",
            ) { current ->
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    steps[current].lines.forEach { line ->
                        ApkUiKitText(line, ApkUiTextRole.GuideBody, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
            Modifier.size(64.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            StyleIcon(step.icon, null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(30.dp))
        }
        Spacer(Modifier.height(20.dp))
        ApkUiKitText(step.title, ApkUiTextRole.GuideTitle, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(12.dp))
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            step.lines.forEach { line ->
                ApkUiKitText(line, ApkUiTextRole.GuideBody, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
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
            .padding(top = 16.dp)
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
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (page > 0) {
            StyleButton(
                text = previousLabel,
                onClick = { onPageChange(page - 1) },
                modifier = Modifier.weight(1f),
            )
        }
        StyleButton(
            text = skipLabel,
            onClick = onDismiss,
            modifier = Modifier.weight(1f),
        )
        if (page < last) {
            StyleButton(
                text = nextLabel,
                onClick = { onPageChange(page + 1) },
                primary = true,
                modifier = Modifier.weight(1f),
            )
        } else {
            StyleButton(
                text = startLabel,
                onClick = onDismiss,
                primary = true,
                modifier = Modifier.weight(1f),
            )
        }
    }
}
