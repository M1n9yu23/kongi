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

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.placeCursorAtEnd
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.theme.AppTheme

/**
 * A small box for typing a whole number in [range], such as the hour of a reminder, as wide as the
 * range's longest number. [label] names it for screen readers and is not shown.
 *
 * Focusing the box, or tapping it again, fades the number: the first digit typed replaces it, while
 * deleting edits it from its end. [onValueChange] runs as soon as the box holds a number in
 * [range]. The box takes only digits: when one more would pass the end of [range], the number
 * starts over from that digit, or stays as it is if that digit alone is below the range. Left
 * empty or below the range, it goes back to [value] once the focus moves on, so there is never a
 * wrong number to complain about. At rest the number is padded with zeros to [minDigits].
 *
 * A [value] that changes for another reason shows once the box is not focused. Greyed out and not
 * editable when [enabled] is false.
 */
@Composable
fun PixelNumberField(
    value: Int,
    onValueChange: (Int) -> Unit,
    range: IntRange,
    label: String,
    modifier: Modifier = Modifier,
    minDigits: Int = 1,
    enabled: Boolean = true,
    imeAction: ImeAction = ImeAction.Done,
) {
    val scheme = AppTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val state = remember { TextFieldState(value.padded(minDigits)) }
    val currentValue by rememberUpdatedState(value)
    val currentOnValueChange by rememberUpdatedState(onValueChange)

    var startsOver by remember { mutableStateOf(false) }

    LaunchedEffect(focused, if (focused) null else value) {
        if (!focused) state.setTextAndPlaceCursorAtEnd(value.padded(minDigits))
        startsOver = focused
    }
    LaunchedEffect(state, range) {
        snapshotFlow { state.text.toString().toIntOrNull() }.collect { typed ->
            if (typed != null && typed in range && typed != currentValue) {
                currentOnValueChange(typed)
            }
        }
    }

    val style = AppTheme.typography.titleLarge.copy(
        color = if (enabled && !startsOver) scheme.onSurface else scheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
    )
    val digits = maxOf(minDigits, range.last.toString().length)
    val digitWidth = with(LocalDensity.current) { style.fontSize.toDp() }
    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    Box(modifier = modifier.bringIntoViewRequester(rememberKeptInView(focused))) {
        BasicTextField(
            state = state,
            modifier = Modifier
                .focusRequester(focusRequester)
                .width(digitWidth * digits + TextFieldFrameTokens.HorizontalPadding * 2)
                .semantics { contentDescription = label },
            enabled = enabled,
            inputTransformation = remember(range) {
                DigitsWithin(range, takeStartOver = { startsOver.also { startsOver = false } })
            },
            textStyle = style,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = imeAction,
            ),
            lineLimits = TextFieldLineLimits.SingleLine,
            interactionSource = interactionSource,
            cursorBrush = SolidColor(scheme.onSurface),
            decorator = { innerTextField ->
                Box(
                    modifier = Modifier.textFieldFrame(
                        interactionSource,
                        line = if (enabled) scheme.outline else scheme.outlineVariant,
                    ),
                    contentAlignment = Alignment.Center,
                ) {
                    innerTextField()
                }
            },
        )
        if (enabled) {
            // A text field that is touched itself shows a cursor handle, which hangs over whatever
            // is below the box and takes the next tap there.
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .pointerInput(Unit) {
                        detectTapGestures {
                            focusRequester.requestFocus()
                            keyboard?.show()
                            startsOver = true
                        }
                    },
            )
        }
    }
}

/**
 * Keeps the text a number of at most the end of [range]. Only what was just typed stays when
 * [takeStartOver] says that the number starts over, and when the edit would pass that end. In the
 * second case the typed number must be in [range] itself: a 0 after 10 in 1..99 would otherwise
 * leave a 0 in the box while 10 is what counts.
 */
@OptIn(ExperimentalFoundationApi::class)
private class DigitsWithin(private val range: IntRange, private val takeStartOver: () -> Boolean) :
    InputTransformation {

    override fun TextFieldBuffer.transformInput() {
        val text = asCharSequence()
        val typed = if (changes.changeCount == 1) {
            changes.getRange(0).let { text.substring(it.min, it.max) }
        } else {
            ""
        }
        val isNumber = typed.isNotEmpty() && fits(typed)
        val isInRange = isNumber && typed.toInt() in range
        when {
            typed.isNotEmpty() && !isNumber -> revertAllChanges()

            (takeStartOver() && isNumber) || (!fits(text) && isInRange) -> {
                replace(0, length, typed)
                placeCursorAtEnd()
            }

            !fits(text) -> revertAllChanges()
        }
    }

    private fun fits(text: CharSequence): Boolean = text.length <= range.last.toString().length &&
        text.all { it in '0'..'9' } &&
        (text.isEmpty() || text.toString().toInt() <= range.last)
}

private fun Int.padded(digits: Int): String = toString().padStart(digits, '0')

@Composable
private fun PixelNumberFieldPreview(darkTheme: Boolean) {
    AppTheme(darkTheme = darkTheme) {
        Surface {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PixelNumberField(value = 9, onValueChange = {}, range = 1..12, label = "시")
                PixelNumberField(
                    value = 5,
                    onValueChange = {},
                    range = 0..59,
                    label = "분",
                    minDigits = 2,
                )
                PixelNumberField(
                    value = 30,
                    onValueChange = {},
                    range = 0..59,
                    label = "분",
                    enabled = false,
                )
            }
        }
    }
}

@Preview(name = "Light")
@Composable
private fun PixelNumberFieldLightPreview() = PixelNumberFieldPreview(darkTheme = false)

@Preview(name = "Dark")
@Composable
private fun PixelNumberFieldDarkPreview() = PixelNumberFieldPreview(darkTheme = true)
