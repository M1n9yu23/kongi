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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.theme.AppTheme

/**
 * What a screen or list shows when it has nothing yet: [title] saying what is missing, [message]
 * saying how to fill it, and, when given, [art] above them and an [action] below them, usually a
 * [PrimaryActionButton] that does what the message suggests. Centred in the space it gets.
 */
@Composable
fun PixelEmptyState(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    art: (@Composable () -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
) {
    val scheme = AppTheme.colorScheme
    Column(
        modifier = modifier.padding(AppTheme.spacing.screenMargin),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            AppTheme.spacing.itemGap,
            Alignment.CenterVertically,
        ),
    ) {
        art?.invoke()
        Text(
            text = title,
            color = scheme.onSurface,
            style = AppTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text = message,
            color = scheme.onSurfaceVariant,
            style = AppTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
        )
        if (action != null) {
            Spacer(modifier = Modifier.height(EmptyStateTokens.ActionGap))
            action()
        }
    }
}

private object EmptyStateTokens {
    /** Added to the item gap above the action, to set it apart from the text. */
    val ActionGap = 8.dp
}

@Composable
private fun PixelEmptyStatePreview(darkTheme: Boolean) {
    AppTheme(darkTheme = darkTheme) {
        Surface {
            PixelEmptyState(
                title = "아직 습관이 없어요",
                message = "첫 습관을 만들어 볼까요?",
                action = { PrimaryActionButton(text = "습관 만들기", onClick = {}) },
            )
        }
    }
}

@Preview(name = "Light")
@Composable
private fun PixelEmptyStateLightPreview() = PixelEmptyStatePreview(darkTheme = false)

@Preview(name = "Dark")
@Composable
private fun PixelEmptyStateDarkPreview() = PixelEmptyStatePreview(darkTheme = true)
