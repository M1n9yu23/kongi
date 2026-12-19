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

package com.debugyu.kongi.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.core.pixelart.ArtColors
import com.debugyu.kongi.core.pixelart.FrameAnimation
import com.debugyu.kongi.core.pixelart.PixelGrid
import com.debugyu.kongi.core.pixelart.PixelPalette
import com.debugyu.kongi.core.pixelart.PixelSprite
import com.debugyu.kongi.core.pixelart.SpriteSheet
import com.debugyu.kongi.core.pixelart.animateSpriteFrame

/**
 * A sample bamboo leaf drawn by core:pixelart at several art pixel sizes, and bobbing in a loop,
 * to check on a device that pixels stay sharp and evenly sized and that frames advance.
 */
@Composable
internal fun PixelArtSection(modifier: Modifier = Modifier) {
    val art = AppTheme.artColors
    val sheet = remember(art) { leafSheet(art) }
    val frame by animateSpriteFrame(PixelArtTokens.Bob)
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(PixelArtTokens.Gap)) {
        Text(
            text = stringResource(R.string.catalog_pixelart_title),
            style = AppTheme.typography.titleMedium,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(PixelArtTokens.Gap),
            verticalArrangement = Arrangement.spacedBy(PixelArtTokens.Gap),
            itemVerticalAlignment = Alignment.Bottom,
        ) {
            PixelArtTokens.StaticSizes.forEach { size ->
                val caption = stringResource(R.string.catalog_pixelart_scale, size.value.toInt())
                Sample(caption = caption) {
                    PixelSprite(
                        sheet = sheet,
                        artPixelSize = size,
                        contentDescription = stringResource(R.string.catalog_pixelart_leaf),
                    )
                }
            }
            val loopCaption =
                stringResource(R.string.catalog_pixelart_loop, PixelArtTokens.Bob.framesPerSecond)
            Sample(caption = loopCaption) {
                PixelSprite(
                    sheet = sheet,
                    artPixelSize = PixelArtTokens.StaticSizes.last(),
                    contentDescription = stringResource(R.string.catalog_pixelart_leaf),
                    frameIndex = { frame },
                )
            }
        }
    }
}

@Composable
private fun Sample(caption: String, sprite: @Composable () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(PixelArtTokens.CaptionGap),
    ) {
        sprite()
        Text(text = caption, style = AppTheme.typography.labelSmall)
    }
}

private fun leafSheet(art: ArtColors): SpriteSheet = SpriteSheet.of(
    frames = PixelArtTokens.LeafFrames.map(PixelGrid::parse),
    palette = PixelPalette(
        mapOf(
            'o' to art.ink,
            'g' to art.leaf,
            'G' to art.leafDark,
            'l' to art.leafLight,
        ),
    ),
)

private object PixelArtTokens {
    val Gap = 16.dp
    val CaptionGap = 8.dp
    val StaticSizes: List<Dp> = listOf(1.dp, 2.dp, 4.dp)

    /** The leaf resting, one art pixel lower, and two lower, played back and forth. */
    val Bob = FrameAnimation(frames = listOf(0, 1, 2, 1), framesPerSecond = 8, repeats = true)

    private const val LEAF = """
        ....oo
        ..oolo
        .oglgo
        oggGo.
        oGoo..
        .o....
    """
    private const val EMPTY_ROW = "......"
    private const val BOB_HEIGHT = 2

    /** The leaf on a canvas two rows taller than itself, at each height it bobs through. */
    val LeafFrames: List<String> = (0..BOB_HEIGHT).map { top ->
        val rows = LEAF.trimIndent().lines()
        (List(top) { EMPTY_ROW } + rows + List(BOB_HEIGHT - top) { EMPTY_ROW })
            .joinToString(separator = "\n")
    }
}
