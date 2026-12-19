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

package com.debugyu.kongi.core.pixelart

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp

/**
 * Draws one frame of [sheet] so that every art pixel covers the same whole number of device
 * pixels, with no smoothing between neighbours.
 *
 * One art pixel is [artPixelSize] rounded down to whole device pixels ([PixelScale.unitPx]). The
 * sprite takes the frame's size at that scale, and steps down whole scales when the incoming
 * constraints are smaller; when they force it larger, the frame stays at its scale and is
 * centered on whole device pixels. [frameIndex] is read only while drawing, so an animating
 * frame redraws the sprite without recomposing or remeasuring it.
 *
 * Decorative, and skipped by accessibility services, when [contentDescription] is null.
 */
@Composable
fun PixelSprite(
    sheet: SpriteSheet,
    artPixelSize: Dp,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    frameIndex: () -> Int = { 0 },
) {
    val semantics = if (contentDescription != null) {
        Modifier.semantics {
            this.contentDescription = contentDescription
            role = Role.Image
        }
    } else {
        Modifier
    }
    val measurePolicy = remember(sheet, artPixelSize) { spriteMeasurePolicy(sheet, artPixelSize) }
    Layout(
        modifier = modifier
            .then(semantics)
            .drawBehind { drawFrame(sheet, frameIndex(), artPixelSize) },
        measurePolicy = measurePolicy,
    )
}

private fun spriteMeasurePolicy(sheet: SpriteSheet, artPixelSize: Dp) =
    MeasurePolicy { _, constraints ->
        val scale = PixelScale.fit(
            artWidth = sheet.frameWidth,
            artHeight = sheet.frameHeight,
            preferred = PixelScale.unitPx(artPixelSize, this),
            maxWidth = constraints.maxWidth,
            maxHeight = constraints.maxHeight,
        )
        layout(
            width = constraints.constrainWidth(sheet.frameWidth * scale),
            height = constraints.constrainHeight(sheet.frameHeight * scale),
        ) {}
    }

private fun DrawScope.drawFrame(sheet: SpriteSheet, frame: Int, artPixelSize: Dp) {
    val width = size.width.toInt()
    val height = size.height.toInt()
    val scale = PixelScale.fit(
        artWidth = sheet.frameWidth,
        artHeight = sheet.frameHeight,
        preferred = PixelScale.unitPx(artPixelSize, this),
        maxWidth = width,
        maxHeight = height,
    )
    val drawnWidth = sheet.frameWidth * scale
    val drawnHeight = sheet.frameHeight * scale
    drawImage(
        image = sheet.image,
        srcOffset = sheet.frameOffset(frame),
        srcSize = IntSize(sheet.frameWidth, sheet.frameHeight),
        dstOffset = IntOffset((width - drawnWidth) / 2, (height - drawnHeight) / 2),
        dstSize = IntSize(drawnWidth, drawnHeight),
        filterQuality = FilterQuality.None,
    )
}

private object PreviewTokens {
    val Ink = Color(0xFF3A2A22)
    val Leaf = Color(0xFF78B04F)
    val LeafDark = Color(0xFF3F6B2D)
    val LeafLight = Color(0xFFA9D27A)
    val ArtPixelSize = 8.dp
    const val LEAF = """
        ....oo
        ..oolo
        .oglgo
        oggGo.
        oGoo..
        .o....
    """
}

@Preview
@Composable
private fun PixelSpritePreview() {
    val sheet = remember {
        SpriteSheet.of(
            frames = listOf(PixelGrid.parse(PreviewTokens.LEAF)),
            palette = PixelPalette(
                mapOf(
                    'o' to PreviewTokens.Ink,
                    'g' to PreviewTokens.Leaf,
                    'G' to PreviewTokens.LeafDark,
                    'l' to PreviewTokens.LeafLight,
                ),
            ),
        )
    }
    PixelSprite(sheet = sheet, artPixelSize = PreviewTokens.ArtPixelSize, contentDescription = null)
}
