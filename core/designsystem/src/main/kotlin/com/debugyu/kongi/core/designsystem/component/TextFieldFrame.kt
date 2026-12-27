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
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.interaction.PixelIndication
import com.debugyu.kongi.core.designsystem.theme.AppTheme

/**
 * The box every text field is typed into: the control frame with a [line] around it, at least
 * 48 dp high, and the focus line outside it while [interactionSource] is focused.
 */
@Composable
internal fun Modifier.textFieldFrame(interactionSource: InteractionSource, line: Color): Modifier {
    val scheme = AppTheme.colorScheme
    val shape = AppTheme.shapes.control
    return this
        .heightIn(min = TextFieldFrameTokens.MinHeight)
        .indication(
            interactionSource,
            PixelIndication(shape = shape, focusColor = scheme.secondary),
        )
        .pixelFrame(shape, scheme.surface, line)
        .padding(horizontal = TextFieldFrameTokens.HorizontalPadding)
}

/**
 * Returns a requester that scrolls whatever it is attached to into view while the field is
 * [focused], again whenever the keyboard's height or [key] changes. A text field alone keeps only
 * its cursor in view, which leaves its border and the error under it behind the keyboard.
 *
 * Where not all of it fits, as in a dialog on a phone held sideways, [box] is what stays in view.
 */
@Composable
internal fun rememberKeptInView(
    focused: Boolean,
    key: Any? = null,
    box: BringIntoViewRequester? = null,
): BringIntoViewRequester {
    val requester = remember { BringIntoViewRequester() }
    val ime = WindowInsets.ime
    val density = LocalDensity.current
    LaunchedEffect(focused, key) {
        if (focused) {
            snapshotFlow { ime.getBottom(density) }.collect {
                requester.bringIntoView()
                box?.bringIntoView()
            }
        }
    }
    return requester
}

internal object TextFieldFrameTokens {
    val MinHeight = 48.dp
    val HorizontalPadding = 12.dp
}
