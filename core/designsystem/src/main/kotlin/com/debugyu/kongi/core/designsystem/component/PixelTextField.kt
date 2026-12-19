/*
 * Copyright 2026 MinGyu
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.debugyu.kongi.core.designsystem.component

import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.R
import com.debugyu.kongi.core.designsystem.interaction.PixelIndication
import com.debugyu.kongi.core.designsystem.theme.AppTheme

/**
 * A one-line box the user types a short text into, such as Kongi's name or a habit's name.
 *
 * [label] sits above the box and names the field for screen readers. [placeholder] shows in a
 * muted colour while the box is empty. When [maxLength] is set, the field refuses an edit that
 * would make the text longer than that many characters, counted as Unicode code points the way
 * the domain rules count them, and shows how many are used under the box's end. When
 * [errorText] is set, the border turns the error colour and the text appears under the box,
 * where a screen reader announces it as the field's error.
 *
 * While the user is typing, a line one UI pixel thick in the focus colour runs just outside the
 * border, the same mark every focused control in the app gets, and the whole field, error and
 * counter included, is scrolled into view whenever the keyboard's height or the error changes.
 * Greyed out and not editable when [enabled] is false.
 */
@Composable
fun PixelTextField(
    state: TextFieldState,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    errorText: String? = null,
    maxLength: Int? = null,
    enabled: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onKeyboardAction: KeyboardActionHandler? = null,
) {
    val scheme = AppTheme.colorScheme
    val shape = AppTheme.shapes.control
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val bringIntoView = remember { BringIntoViewRequester() }
    val ime = WindowInsets.ime
    val density = LocalDensity.current
    // The text field alone keeps only its cursor in view, which leaves the border and the error
    // under it behind the keyboard.
    LaunchedEffect(focused, errorText) {
        if (focused) {
            snapshotFlow { ime.getBottom(density) }.collect { bringIntoView.bringIntoView() }
        }
    }
    val inputTransformation = remember(maxLength) { maxLength?.let(::MaxCodePoints) }
    val line = when {
        !enabled -> scheme.outlineVariant
        errorText != null -> scheme.error
        else -> scheme.outline
    }
    val textColor = if (enabled) scheme.onSurface else scheme.onSurfaceVariant
    val textStyle = AppTheme.typography.bodyLarge

    Column(
        modifier = modifier.bringIntoViewRequester(bringIntoView),
        verticalArrangement = Arrangement.spacedBy(TextFieldTokens.LabelGap),
    ) {
        Text(
            text = label,
            color = textColor,
            style = AppTheme.typography.labelLarge,
            // The field itself carries the label for screen readers.
            modifier = Modifier.clearAndSetSemantics {},
        )
        BasicTextField(
            state = state,
            modifier = Modifier
                .fillMaxWidth()
                .semantics {
                    contentDescription = label
                    if (errorText != null) error(errorText)
                },
            enabled = enabled,
            inputTransformation = inputTransformation,
            textStyle = textStyle.copy(color = textColor),
            keyboardOptions = keyboardOptions,
            onKeyboardAction = onKeyboardAction,
            lineLimits = TextFieldLineLimits.SingleLine,
            interactionSource = interactionSource,
            cursorBrush = SolidColor(scheme.onSurface),
            decorator = { innerTextField ->
                Box(
                    modifier = Modifier
                        .heightIn(min = TextFieldTokens.MinHeight)
                        .indication(
                            interactionSource,
                            PixelIndication(shape = shape, focusColor = scheme.secondary),
                        )
                        .pixelFrame(shape, scheme.surface, line)
                        .padding(horizontal = TextFieldTokens.HorizontalPadding),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (placeholder != null && state.text.isEmpty()) {
                        Text(
                            text = placeholder,
                            color = scheme.onSurfaceVariant,
                            style = textStyle,
                            maxLines = 1,
                        )
                    }
                    innerTextField()
                }
            },
        )
        if (errorText != null || maxLength != null) {
            SupportingRow(errorText = errorText, length = state.text.codePointCount(), maxLength)
        }
    }
}

/** The error on the start side and the length counter on the end side, under the box. */
@Composable
private fun SupportingRow(errorText: String?, length: Int, maxLength: Int?) {
    val scheme = AppTheme.colorScheme
    Row(horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap)) {
        Text(
            text = errorText.orEmpty(),
            color = scheme.error,
            style = AppTheme.typography.bodySmall,
            // Announced through the field's error instead.
            modifier = Modifier
                .weight(1f)
                .clearAndSetSemantics {},
        )
        if (maxLength != null) {
            val description = stringResource(R.string.text_field_length, length, maxLength)
            Text(
                text = stringResource(R.string.text_field_length_counter, length, maxLength),
                color = scheme.onSurfaceVariant,
                style = AppTheme.typography.bodySmall,
                modifier = Modifier.clearAndSetSemantics { contentDescription = description },
            )
        }
    }
}

/** Refuses an edit that leaves more than [max] code points, so a pasted text is not cut. */
private class MaxCodePoints(private val max: Int) : InputTransformation {
    override fun TextFieldBuffer.transformInput() {
        if (asCharSequence().codePointCount() > max) revertAllChanges()
    }
}

private fun CharSequence.codePointCount(): Int = Character.codePointCount(this, 0, length)

private object TextFieldTokens {
    val MinHeight = 48.dp
    val HorizontalPadding = 12.dp
    val LabelGap = 4.dp
}

@Composable
private fun PixelTextFieldPreview(darkTheme: Boolean) {
    AppTheme(darkTheme = darkTheme) {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                PixelTextField(
                    state = remember { TextFieldState("콩이") },
                    label = "콩이 이름",
                    maxLength = 10,
                )
                PixelTextField(
                    state = remember { TextFieldState() },
                    label = "습관 이름",
                    placeholder = "물 한 잔 마시기",
                )
                PixelTextField(
                    state = remember { TextFieldState() },
                    label = "콩이 이름",
                    errorText = "이름을 한 글자 이상 적어 주세요",
                    maxLength = 10,
                )
                PixelTextField(
                    state = remember { TextFieldState("콩이") },
                    label = "콩이 이름",
                    enabled = false,
                )
            }
        }
    }
}

@Preview(name = "Light")
@Composable
private fun PixelTextFieldLightPreview() = PixelTextFieldPreview(darkTheme = false)

@Preview(name = "Dark")
@Composable
private fun PixelTextFieldDarkPreview() = PixelTextFieldPreview(darkTheme = true)
