package com.uuapi.apkuikit

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.uuapi.apkuikit.theme.LocalApkUiStyle

/** The first character as a whole, so a name starting with an emoji is not cut in half. */
private fun String.firstCharacter(): String = substring(0, Character.offsetByCodePoints(this, 0, 1))

/**
 * Two-letter (or CJK) initials for an avatar. Multi-word names use the first letter of the first
 * and last words; a single short word is kept as-is; longer single words use their first letter.
 */
fun avatarInitials(name: String): String {
    val parts = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    if (parts.isEmpty()) return "?"
    if (parts.size >= 2) {
        return parts.first().firstCharacter().uppercase() + parts.last().firstCharacter().uppercase()
    }
    val word = parts[0]
    return if (word.length <= 2) word.uppercase() else word.firstCharacter().uppercase()
}

/**
 * Dependency-free circular avatar. Supply [image] (for example a Coil `AsyncImage` clipped to
 * the avatar modifier) to show a photo; otherwise tinted initials are drawn from [name].
 */
@Composable
fun ApkUiAvatar(
    name: String,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    image: (@Composable (Modifier) -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    val scheme = MaterialTheme.colorScheme
    val palette = listOf(
        scheme.primaryContainer to scheme.onPrimaryContainer,
        scheme.secondaryContainer to scheme.onSecondaryContainer,
        scheme.tertiaryContainer to scheme.onTertiaryContainer,
        scheme.primary to scheme.onPrimary,
    )
    val pair = palette[(name.hashCode() and Int.MAX_VALUE) % palette.size]
    val clickModifier = if (onClick != null) {
        Modifier.clickable(role = Role.Button, onClick = onClick)
    } else {
        Modifier
    }
    val shape = CircleShape
    Box(
        modifier
            .size(size)
            .clip(shape)
            .background(pair.first)
            .then(clickModifier)
            // TalkBack announces the person's name on every avatar, clickable or not.
            .semantics(mergeDescendants = true) { contentDescription = name },
        contentAlignment = Alignment.Center,
    ) {
        if (image != null) {
            image(Modifier.fillMaxSize())
        } else {
            // The initials are a visual stand-in for [name]; keep them out of the semantics tree.
            ApkUiKitText(
                text = avatarInitials(name),
                role = ApkUiTextRole.ActionLabel,
                color = pair.second,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                modifier = Modifier.clearAndSetSemantics { },
            )
        }
    }
}

/**
 * Compact row of overlapping-looking avatars for participants/owners. Extra names beyond
 * [maxVisible] collapse into a "+N" badge.
 */
@Composable
fun ApkUiAvatarGroup(
    names: List<String>,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    maxVisible: Int = 4,
) {
    if (names.isEmpty()) return
    val visible = names.take(maxVisible.coerceAtLeast(1))
    val extra = names.size - visible.size
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        visible.forEach { name ->
            Box(
                Modifier
                    .clip(CircleShape)
                    .border(1.5.dp, scheme.surface, CircleShape),
            ) {
                ApkUiAvatar(name = name, size = size)
            }
        }
        if (extra > 0) {
            Box(
                Modifier
                    .size(size)
                    .clip(CircleShape)
                    .background(scheme.surfaceContainerHighest)
                    .padding(2.dp),
                contentAlignment = Alignment.Center,
            ) {
                ApkUiKitText(
                    text = "+$extra",
                    role = ApkUiTextRole.Pill,
                    color = scheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
            }
        }
    }
}

/** Neutral image placeholder block with a tinted frame, useful before Coil/remote images load. */
@Composable
fun ApkUiImagePlaceholder(
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier
            .clip(com.uuapi.apkuikit.theme.styleShapeTile(LocalApkUiStyle.current))
            .background(scheme.surfaceContainerHighest)
            .semantics { if (contentDescription != null) this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        ApkUiKitText(
            text = "—",
            role = ApkUiTextRole.Note,
            color = scheme.onSurfaceVariant.copy(alpha = 0.5f),
        )
    }
}
