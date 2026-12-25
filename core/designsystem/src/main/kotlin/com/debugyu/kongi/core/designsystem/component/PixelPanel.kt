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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.theme.AppTheme

/**
 * A framed area that groups one thing, such as a habit row or a dialog: the theme's container
 * colour inside a one UI pixel border, with corners cut two stairs deep.
 *
 * A panel is never placed inside another panel; inside one, group with space instead.
 * [contentPadding] is the room between the border and [content]. Text and icons in [content]
 * default to the colour for the panel's face, whatever surrounds the panel.
 *
 * A [raised] panel is one being carried, such as a row dragged to another place: a ledge shows
 * below it, twice as deep as a button's. The ledge is drawn outside the panel's bounds, so raising
 * a panel moves nothing.
 */
@Composable
fun PixelPanel(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(PixelPanelTokens.ContentPadding),
    raised: Boolean = false,
    content: @Composable () -> Unit,
) {
    val scheme = AppTheme.colorScheme
    Box(
        modifier = modifier
            .then(
                if (raised) {
                    Modifier.pixelShade(
                        AppTheme.shapes.panel,
                        color = scheme.outline,
                        depthUnits = PixelPanelTokens.RAISED_UNITS,
                    )
                } else {
                    Modifier
                },
            )
            .pixelFrame(
                AppTheme.shapes.panel,
                face = scheme.surfaceContainer,
                line = scheme.outline,
            )
            .padding(contentPadding),
        propagateMinConstraints = true,
    ) {
        CompositionLocalProvider(LocalContentColor provides scheme.onSurface, content = content)
    }
}

private object PixelPanelTokens {
    val ContentPadding = 16.dp

    /** How deep the ledge below a raised panel is, in UI pixels. */
    const val RAISED_UNITS = 2
}

@Composable
private fun PixelPanelPreview(darkTheme: Boolean) {
    AppTheme(darkTheme = darkTheme) {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                PixelPanel(modifier = Modifier.fillMaxWidth()) {
                    Text(text = "오늘 콩이에게 잎을 줬어요", style = AppTheme.typography.bodyLarge)
                }
                PixelPanel(modifier = Modifier.fillMaxWidth(), raised = true) {
                    Text(text = "옮기는 중", style = AppTheme.typography.bodyLarge)
                }
            }
        }
    }
}

@Preview(name = "Light")
@Composable
private fun PixelPanelLightPreview() = PixelPanelPreview(darkTheme = false)

@Preview(name = "Dark")
@Composable
private fun PixelPanelDarkPreview() = PixelPanelPreview(darkTheme = true)
