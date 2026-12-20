package com.uuapi.apkuikit

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.itos.coui.textfield.TextField as CouiTextField
import com.uuapi.apkuikit.theme.LocalAppDark
import com.uuapi.apkuikit.theme.LocalApkUiStyle
import com.uuapi.apkuikit.theme.ApkUiStyle
import com.uuapi.apkuikit.theme.styleShapeLg
import top.yukonga.miuix.kmp.basic.TextField as MiuixTextField
import ui.feice.mochi.basic.MochiTextField

/**
 * Skin-aware text field. Dispatches to the real native COUI / Miuix / Mochi input controls where
 * they support the requested features, and falls back to the shared Material 3 implementation for
 * combinations the native control lacks: COUI with a [focusRequester]; Miuix with a prefix/suffix
 * or with both a label and a placeholder (its label doubles as the placeholder); Mochi with a
 * prefix/suffix, a focus requester, a read-only state or `minLines > 1`.
 *
 * A read-only field is never clearable. With [onClear] or [clearContentDescription] set, Mochi's
 * built-in clear button gives way to the shared one so both apply on every skin.
 */
@Composable
fun StyleTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    helperText: String? = null,
    errorText: String? = null,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    singleLine: Boolean = true,
    minLines: Int = 1,
    isPassword: Boolean = false,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    shape: Shape? = null,
    prefix: String? = null,
    suffix: String? = null,
    maxLength: Int? = null,
    showCounter: Boolean = false,
    clearable: Boolean = false,
    onClear: (() -> Unit)? = null,
    clearContentDescription: String? = null,
    focusRequester: FocusRequester? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    val style = LocalApkUiStyle.current
    val useMaterialFallback = when (style) {
        ApkUiStyle.MATERIAL -> true
        ApkUiStyle.COUI -> focusRequester != null
        ApkUiStyle.MIUIX -> prefix != null || suffix != null || (label != null && placeholder != null)
        ApkUiStyle.MOCHI -> prefix != null || suffix != null || focusRequester != null || readOnly || minLines > 1
    }
    if (useMaterialFallback) {
        MaterialStyleTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier,
            label = label,
            placeholder = placeholder,
            helperText = helperText,
            errorText = errorText,
            enabled = enabled,
            readOnly = readOnly,
            singleLine = singleLine,
            minLines = minLines,
            isPassword = isPassword,
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            shape = shape,
            prefix = prefix,
            suffix = suffix,
            maxLength = maxLength,
            showCounter = showCounter,
            clearable = clearable,
            onClear = onClear,
            clearContentDescription = clearContentDescription,
            focusRequester = focusRequester,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
        )
        return
    }
    when (style) {
        ApkUiStyle.COUI -> CouiNativeTextField(
            value = value, onValueChange = onValueChange, modifier = modifier, label = label,
            placeholder = placeholder, helperText = helperText, errorText = errorText,
            enabled = enabled, readOnly = readOnly, singleLine = singleLine, minLines = minLines,
            isPassword = isPassword, leadingIcon = leadingIcon, trailingIcon = trailingIcon,
            shape = shape, prefix = prefix, suffix = suffix, maxLength = maxLength,
            showCounter = showCounter, clearable = clearable, onClear = onClear,
            clearContentDescription = clearContentDescription,
            keyboardOptions = keyboardOptions, keyboardActions = keyboardActions,
        )
        ApkUiStyle.MIUIX -> MiuixNativeTextField(
            value = value, onValueChange = onValueChange, modifier = modifier, label = label,
            placeholder = placeholder, helperText = helperText, errorText = errorText,
            enabled = enabled, readOnly = readOnly, singleLine = singleLine, minLines = minLines,
            isPassword = isPassword, leadingIcon = leadingIcon, trailingIcon = trailingIcon,
            maxLength = maxLength, showCounter = showCounter, clearable = clearable,
            onClear = onClear, clearContentDescription = clearContentDescription,
            focusRequester = focusRequester, keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
        )
        ApkUiStyle.MOCHI -> MochiNativeTextField(
            value = value, onValueChange = onValueChange, modifier = modifier, label = label,
            placeholder = placeholder, helperText = helperText, errorText = errorText,
            enabled = enabled, singleLine = singleLine, minLines = minLines, isPassword = isPassword,
            leadingIcon = leadingIcon, trailingIcon = trailingIcon, shape = shape,
            maxLength = maxLength, showCounter = showCounter, clearable = clearable,
            onClear = onClear, clearContentDescription = clearContentDescription,
            keyboardOptions = keyboardOptions, keyboardActions = keyboardActions,
        )
        ApkUiStyle.MATERIAL -> Unit
    }
}

@Composable
internal fun FieldSupportingRow(
    errorText: String?,
    helperText: String?,
    valueLength: Int,
    limit: Int?,
    showCounter: Boolean,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(
            text = errorText ?: helperText ?: "",
            style = skinCaptionTextStyle(),
            color = if (errorText != null) scheme.error else scheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        if (showCounter && limit != null) {
            Text(
                text = "$valueLength/$limit",
                style = skinCaptionTextStyle(),
                color = if (valueLength >= limit) scheme.error else scheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun CouiNativeTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier,
    label: String?,
    placeholder: String?,
    helperText: String?,
    errorText: String?,
    enabled: Boolean,
    readOnly: Boolean,
    singleLine: Boolean,
    minLines: Int,
    isPassword: Boolean,
    leadingIcon: (@Composable () -> Unit)?,
    trailingIcon: (@Composable () -> Unit)?,
    shape: Shape?,
    prefix: String?,
    suffix: String?,
    maxLength: Int?,
    showCounter: Boolean,
    clearable: Boolean,
    onClear: (() -> Unit)?,
    clearContentDescription: String?,
    keyboardOptions: KeyboardOptions,
    keyboardActions: KeyboardActions,
) {
    val scheme = MaterialTheme.colorScheme
    val dark = LocalAppDark.current
    val shapeOrPill = shape ?: if (singleLine && label == null) RoundedCornerShape(50) else styleShapeLg(ApkUiStyle.COUI)
    val options = if (isPassword) keyboardOptions.copy(keyboardType = KeyboardType.Password) else keyboardOptions
    val limit = maxLength?.takeIf { it > 0 }
    val handleChange: (String) -> Unit = { next ->
        onValueChange(if (limit == null || next.length <= limit) next else clipToMaxLength(next, limit))
    }
    val clearDescription = clearContentDescription ?: stringResource(R.string.apkuikit_action_clear)
    // A read-only field cannot be edited, so it must not be clearable either.
    val showClear = clearable && !readOnly && value.isNotEmpty()
    val hasSupporting = errorText != null || helperText != null || (showCounter && limit != null)
    val trailing: (@Composable () -> Unit)? = if (trailingIcon != null || suffix != null || showClear) {
        {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (suffix != null) {
                    Text(suffix, style = skinCaptionTextStyle(), color = scheme.onSurfaceVariant)
                }
                trailingIcon?.invoke()
                if (showClear) {
                    FieldClearButton(
                        description = clearDescription,
                        enabled = enabled,
                        onClick = { if (onClear != null) onClear() else onValueChange("") },
                    )
                }
            }
        }
    } else {
        null
    }
    Column(modifier.fillMaxWidth()) {
        Box(
            Modifier
                .fillMaxWidth()
                .clip(shapeOrPill)
                .background(scheme.surfaceContainerHigh.copy(alpha = if (enabled) 1f else 0.6f))
                .border(1.dp, if (errorText != null) scheme.error else scheme.outlineVariant, shapeOrPill),
        ) {
            CouiTextField(
                modifier = Modifier.fillMaxWidth(),
                value = value,
                onValueChange = handleChange,
                enabled = enabled,
                readOnly = readOnly,
                minLines = if (singleLine) 1 else minLines.coerceAtLeast(1),
                maxLines = if (singleLine) 1 else Int.MAX_VALUE,
                keyboardOptions = options,
                keyboardActions = keyboardActions,
                visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
                dark = dark,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                textStyle = skinInputTextStyle().copy(color = scheme.onSurface),
                title = label,
                placeholder = placeholder ?: "",
                leading = leadingIcon,
                prefix = prefix?.let { text ->
                    { Text(text, style = skinCaptionTextStyle(), color = scheme.onSurfaceVariant) }
                },
                trailing = trailing,
            )
        }
        if (hasSupporting) {
            FieldSupportingRow(
                errorText = errorText,
                helperText = helperText,
                valueLength = value.length,
                limit = limit,
                showCounter = showCounter,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
            )
        }
    }
}

@Composable
private fun MiuixNativeTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier,
    label: String?,
    placeholder: String?,
    helperText: String?,
    errorText: String?,
    enabled: Boolean,
    readOnly: Boolean,
    singleLine: Boolean,
    minLines: Int,
    isPassword: Boolean,
    leadingIcon: (@Composable () -> Unit)?,
    trailingIcon: (@Composable () -> Unit)?,
    maxLength: Int?,
    showCounter: Boolean,
    clearable: Boolean,
    onClear: (() -> Unit)?,
    clearContentDescription: String?,
    focusRequester: FocusRequester?,
    keyboardOptions: KeyboardOptions,
    keyboardActions: KeyboardActions,
) {
    val options = if (isPassword) keyboardOptions.copy(keyboardType = KeyboardType.Password) else keyboardOptions
    val limit = maxLength?.takeIf { it > 0 }
    val handleChange: (String) -> Unit = { next ->
        onValueChange(if (limit == null || next.length <= limit) next else clipToMaxLength(next, limit))
    }
    val clearDescription = clearContentDescription ?: stringResource(R.string.apkuikit_action_clear)
    val showClear = clearable && !readOnly && value.isNotEmpty()
    val hasSupporting = errorText != null || helperText != null || (showCounter && limit != null)
    val trailing: (@Composable () -> Unit)? = if (trailingIcon != null || showClear) {
        {
            Row(verticalAlignment = Alignment.CenterVertically) {
                trailingIcon?.invoke()
                if (showClear) {
                    FieldClearButton(
                        description = clearDescription,
                        enabled = enabled,
                        onClick = { if (onClear != null) onClear() else onValueChange("") },
                    )
                }
            }
        }
    } else {
        null
    }
    val labelParam = label ?: placeholder ?: ""
    Column(modifier.fillMaxWidth()) {
        val fieldModifier = if (focusRequester != null) {
            Modifier.fillMaxWidth().focusRequester(focusRequester)
        } else {
            Modifier.fillMaxWidth()
        }
        MiuixTextField(
            value = value,
            onValueChange = handleChange,
            modifier = fieldModifier,
            label = labelParam,
            useLabelAsPlaceholder = label == null && placeholder != null,
            enabled = enabled,
            readOnly = readOnly,
            textStyle = skinInputTextStyle(),
            keyboardOptions = options,
            keyboardActions = keyboardActions,
            leadingIcon = leadingIcon,
            trailingIcon = trailing,
            singleLine = singleLine,
            maxLines = if (singleLine) 1 else Int.MAX_VALUE,
            minLines = if (singleLine) 1 else minLines.coerceAtLeast(1),
            visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
        )
        if (hasSupporting) {
            FieldSupportingRow(
                errorText = errorText,
                helperText = helperText,
                valueLength = value.length,
                limit = limit,
                showCounter = showCounter,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
            )
        }
    }
}

@Composable
private fun MochiNativeTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier,
    label: String?,
    placeholder: String?,
    helperText: String?,
    errorText: String?,
    enabled: Boolean,
    singleLine: Boolean,
    minLines: Int,
    isPassword: Boolean,
    leadingIcon: (@Composable () -> Unit)?,
    trailingIcon: (@Composable () -> Unit)?,
    shape: Shape?,
    maxLength: Int?,
    showCounter: Boolean,
    clearable: Boolean,
    onClear: (() -> Unit)?,
    clearContentDescription: String?,
    keyboardOptions: KeyboardOptions,
    keyboardActions: KeyboardActions,
) {
    val scheme = MaterialTheme.colorScheme
    val options = if (isPassword) keyboardOptions.copy(keyboardType = KeyboardType.Password) else keyboardOptions
    val limit = maxLength?.takeIf { it > 0 }
    val handleChange: (String) -> Unit = { next ->
        onValueChange(if (limit == null || next.length <= limit) next else clipToMaxLength(next, limit))
    }
    // Mochi's built-in clear button cannot report a custom callback or description, so a caller
    // supplying either gets the shared FieldClearButton, exactly like the other skins.
    val customClear = onClear != null || clearContentDescription != null
    val clearDescription = clearContentDescription ?: stringResource(R.string.apkuikit_action_clear)
    val trailing: (@Composable () -> Unit)? = if (trailingIcon != null || (customClear && clearable && value.isNotEmpty())) {
        {
            Row(verticalAlignment = Alignment.CenterVertically) {
                trailingIcon?.invoke()
                if (customClear && clearable && value.isNotEmpty()) {
                    FieldClearButton(
                        description = clearDescription,
                        enabled = enabled,
                        onClick = { if (onClear != null) onClear() else onValueChange("") },
                    )
                }
            }
        }
    } else {
        null
    }
    Column(modifier.fillMaxWidth()) {
        if (!label.isNullOrEmpty()) {
            Text(
                text = label,
                style = skinCaptionTextStyle(),
                color = scheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = 4.dp, bottom = 6.dp),
            )
        }
        MochiTextField(
            value = value,
            onValueChange = handleChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = placeholder ?: "",
            enabled = enabled,
            singleLine = singleLine,
            maxLines = if (singleLine) 1 else maxOf(minLines.coerceAtLeast(1), 6),
            secure = isPassword,
            error = errorText,
            supportingText = if (errorText == null) helperText else null,
            maxLength = if (showCounter) limit else null,
            clearButton = clearable && !customClear,
            keyboardOptions = options,
            keyboardActions = keyboardActions,
            shape = shape ?: styleShapeLg(ApkUiStyle.MOCHI),
            textStyle = skinInputTextStyle().copy(color = scheme.onSurface),
            leading = leadingIcon,
            trailing = trailing,
        )
    }
}
