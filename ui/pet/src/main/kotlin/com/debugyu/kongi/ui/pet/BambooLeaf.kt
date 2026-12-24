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

package com.debugyu.kongi.ui.pet

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.pixelart.ArtColors
import com.debugyu.kongi.core.pixelart.PixelGrid
import com.debugyu.kongi.core.pixelart.PixelPalette
import com.debugyu.kongi.core.pixelart.PixelSprite
import com.debugyu.kongi.core.pixelart.SpriteSheet

/**
 * The bamboo leaf Kongi eats, as a picture beside a number of leaves. Decorative: accessibility
 * services skip it.
 *
 * Art pixels are [artPixelSize] rounded down to whole device pixels, as in [PixelSprite]. With
 * [onDark], the leaf is outlined in green instead of ink, which a dark background would swallow.
 */
@Composable
fun BambooLeaf(artPixelSize: Dp, onDark: Boolean, modifier: Modifier = Modifier) {
    PixelSprite(
        sheet = if (onDark) BambooLeafArt.OnDark else BambooLeafArt.OnLight,
        artPixelSize = artPixelSize,
        contentDescription = null,
        modifier = modifier,
    )
}

private object BambooLeafArt {
    /** The leaf that falls to Kongi, without the canvas around it. */
    private val Leaf = PixelGrid.parse(
        """
        ....oo
        ..oolo
        .oglgo
        oggGo.
        oGoo..
        .o....
        """,
    )

    val OnLight = with(ArtColors.Grove) { sheet(line = ink, face = leaf, shade = leafDark) }
    val OnDark = with(ArtColors.Grove) { sheet(line = leaf, face = leafLight, shade = leafLight) }

    private fun ArtColors.sheet(line: Color, face: Color, shade: Color) = SpriteSheet.of(
        frames = listOf(Leaf),
        palette = PixelPalette(mapOf('o' to line, 'g' to face, 'G' to shade, 'l' to leafLight)),
    )
}

@Preview
@Composable
private fun BambooLeafPreview() {
    BambooLeaf(artPixelSize = 4.dp, onDark = false)
}
