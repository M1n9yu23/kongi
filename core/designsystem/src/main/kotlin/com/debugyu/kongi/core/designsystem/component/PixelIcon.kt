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

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.icon.AppIcon
import com.debugyu.kongi.core.designsystem.icon.AppIcons
import com.debugyu.kongi.core.designsystem.theme.AppTheme

/**
 * Draws [icon] in [tint], one UI pixel per cell, so it lines up with borders and is sharp on every
 * screen density: the size is the grid times one UI pixel rounded down to whole device pixels, so
 * every cell edge falls on a device pixel. It takes no taps; for a tappable icon use
 * [PixelIconButton].
 *
 * Its size is fixed by the grid and does not follow the font size setting. Read out as an image
 * named [contentDescription]; pass null when text next to it already says the same thing.
 */
@Composable
fun PixelIcon(
    icon: AppIcon,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = AppTheme.colorScheme.onSurface,
) {
    Image(
        painter = painterResource(icon.drawableRes),
        contentDescription = contentDescription,
        modifier = modifier.pixelSize(AppIcon.SIZE, AppIcon.SIZE, AppTheme.spacing.uiPixel),
        contentScale = ContentScale.FillBounds,
        colorFilter = ColorFilter.tint(tint),
    )
}

@Composable
private fun PixelIconPreview(darkTheme: Boolean) {
    AppTheme(darkTheme = darkTheme) {
        Surface {
            FlowRow(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                maxItemsInEachRow = 8,
            ) {
                AppIcons.all.forEach { PixelIcon(icon = it, contentDescription = null) }
            }
        }
    }
}

@Preview(name = "Light")
@Composable
private fun PixelIconLightPreview() = PixelIconPreview(darkTheme = false)

@Preview(name = "Dark")
@Composable
private fun PixelIconDarkPreview() = PixelIconPreview(darkTheme = true)
