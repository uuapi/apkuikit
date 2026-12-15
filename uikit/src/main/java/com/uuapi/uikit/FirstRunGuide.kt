package com.uuapi.uikit

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.font.FontWeight
import com.uuapi.uikit.theme.LocalUiStyle
import com.uuapi.uikit.theme.styleDialogShape
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

/** One page of [FirstRunGuide]. */
data class GuideStep(
    val icon: Int,
    val title: String,
    val lines: List<String>,
)

/**
 * A skippable multi-page welcome dialog. Page transitions slide
 * horizontally with AnimatedContent; every page shows a tinted icon, a title and a short list.
 */
@Composable
fun FirstRunGuide(
    steps: List<GuideStep>,
    onDismiss: () -> Unit,
    startLabel: String = "开始使用",
) {
    if (steps.isEmpty()) return
    var page by rememberSaveable { mutableIntStateOf(0) }
    val last = steps.lastIndex

    Dialog(
        onDismissRequest = {
            if (page > 0) page-- else onDismiss()
        },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnClickOutside = false,
        ),
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth().widthIn(max = 480.dp),
                shape = styleDialogShape(LocalUiStyle.current),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                tonalElevation = 0.dp,
            ) {
                Column(Modifier.padding(28.dp)) {
                    AnimatedContent(
                        targetState = page,
                        transitionSpec = {
                            val forward = targetState > initialState
                            (
                                slideInHorizontally(tween(280)) { width -> if (forward) width else -width } +
                                    fadeIn(tween(220))
                                ) togetherWith (
                                slideOutHorizontally(tween(240)) { width -> if (forward) -width else width } +
                                    fadeOut(tween(180))
                                )
                        },
                        label = "guidePage",
                    ) { current ->
                        val step = steps[current.coerceIn(0, last)]
                        Column(
                            Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(
                                Modifier.size(76.dp).clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                StyleIcon(
                                    icon = step.icon,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(34.dp),
                                )
                            }
                            Spacer(Modifier.height(20.dp))
                            UiKitText(
                                text = step.title,
                                role = UiTextRole.GuideTitle,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(Modifier.height(12.dp))
                            Column(
                                Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                step.lines.forEach { line ->
                                    UiKitText(
                                        text = line,
                                        role = UiTextRole.GuideBody,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Start,
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(24.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        repeat(steps.size) { index ->
                            val active = index == page
                            Box(
                                Modifier
                                    .padding(horizontal = 3.dp)
                                    .height(8.dp)
                                    .width(if (active) 24.dp else 8.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (active) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.outlineVariant,
                                    ),
                            )
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (page > 0) {
                            TextButton(onClick = { page-- }) { UiKitText("上一步", UiTextRole.ActionLabel, color = MaterialTheme.colorScheme.primary) }
                        } else {
                            Spacer(Modifier.width(64.dp))
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            TextButton(onClick = onDismiss) { UiKitText("跳过", UiTextRole.ActionLabel, color = MaterialTheme.colorScheme.primary) }
                            if (page < last) {
                                TextButton(onClick = { page++ }) { UiKitText("下一步", UiTextRole.ActionLabel, color = MaterialTheme.colorScheme.primary) }
                            } else {
                                StyleButton(
                                    text = startLabel,
                                    onClick = onDismiss,
                                    primary = true,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
