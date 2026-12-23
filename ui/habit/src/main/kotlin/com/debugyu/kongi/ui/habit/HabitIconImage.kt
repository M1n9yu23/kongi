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

package com.debugyu.kongi.ui.habit

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.pixelart.PixelSprite
import com.debugyu.kongi.core.pixelart.SpriteSheet
import com.debugyu.kongi.domain.habit.model.HabitIcon

/**
 * Draws a habit's pixel [icon], 13 art pixels square, each art pixel [artPixelSize] rounded down
 * to whole device pixels as in [PixelSprite]. The colours are the same in both themes.
 *
 * Decorative when [contentDescription] is null, which suits an icon beside the habit's name;
 * give it [habitIconLabel] where the icon stands alone, as in a picker.
 */
@Composable
fun HabitIconImage(
    icon: HabitIcon,
    artPixelSize: Dp,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
) {
    PixelSprite(
        sheet = IconSheets.getValue(icon).value,
        artPixelSize = artPixelSize,
        contentDescription = contentDescription,
        modifier = modifier,
    )
}

/** Each icon's picture, drawn the first time a row shows it and then shared by every row. */
private val IconSheets: Map<HabitIcon, Lazy<SpriteSheet>> =
    HabitIcon.entries.associateWith { icon ->
        lazy { SpriteSheet.of(listOf(HabitIconArt.of(icon)), HabitIconArt.palette) }
    }

@Preview
@Composable
private fun HabitIconImagePreview() {
    HabitIconImage(icon = HabitIcon.BAMBOO, artPixelSize = PreviewTokens.ArtPixelSize)
}

private object PreviewTokens {
    val ArtPixelSize = 4.dp
}
