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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.layout
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.pixelart.ArtColors
import com.debugyu.kongi.core.pixelart.PixelScale
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage

/**
 * [KongiAtHome] in the middle of a long strip of grass, for a dark screen without the house around
 * it, such as the watch's. The strip has room for everything Kongi has around it while it follows a
 * habit, and stays as it is whatever Kongi does.
 *
 * The strip ends on both sides within the width it is given, or runs across all of it when
 * [isGrassEndless]. The whole is as tall as [Kongi] on its own patch.
 *
 * Art pixels are [artPixelSize] rounded down to whole device pixels, as in
 * [PixelSprite][com.debugyu.kongi.core.pixelart.PixelSprite].
 */
@Composable
fun KongiOnGrass(
    state: KongiAtHomeState,
    artPixelSize: Dp,
    modifier: Modifier = Modifier,
    isGrassEndless: Boolean = false,
    contentDescription: String? = kongiDescription(state),
) {
    KongiAtHome(
        state = state,
        artPixelSize = artPixelSize,
        isNight = true,
        isOutdoors = false,
        // The grass is drawn first: in front, it would hide the end of a broom and the feet of a desk.
        modifier = modifier
            .drawBehind { drawGrass(PixelScale.unitPx(artPixelSize, this), isGrassEndless) }
            .standingOnGrass(artPixelSize, isGrassEndless),
        contentDescription = contentDescription,
    )
}

/** Takes the room of the grass, with Kongi in the middle of it and its feet on the first row. */
private fun Modifier.standingOnGrass(artPixelSize: Dp, isGrassEndless: Boolean): Modifier =
    layout { measurable, constraints ->
        val cell = PixelScale.unitPx(artPixelSize, this)
        val kongi = measurable.measure(Constraints())
        val width = if (isGrassEndless && constraints.hasBoundedWidth) {
            constraints.maxWidth
        } else {
            constraints.constrainWidth(GrassTokens.COLUMNS * cell)
        }
        layout(width, KongiArt.CANVAS_HEIGHT * cell) {
            // On the grid of the grass, which is even about the middle as Kongi is.
            kongi.place(width / 2 - KongiArt.CANVAS_WIDTH / 2 * cell, 0)
        }
    }

private fun DrawScope.drawGrass(cell: Int, isEndless: Boolean) {
    val middle = size.width.toInt() / 2
    val half = if (isEndless) middle / cell + 1 else GrassTokens.COLUMNS / 2
    fun cells(from: Int, until: Int, row: Int, color: Color) = drawRect(
        color = color,
        topLeft = Offset(
            x = (middle + from * cell).toFloat(),
            y = ((KongiFrames.SEAT_ROW + row) * cell).toFloat(),
        ),
        size = Size(width = ((until - from) * cell).toFloat(), height = cell.toFloat()),
    )
    GrassTokens.Rows.forEachIndexed { row, (color, inset) ->
        val end = if (isEndless) half else half - inset
        cells(from = -end, until = end, row = row, color = color)
    }
    // Counted from the middle, so that the blades stay where they are however wide the strip is.
    val blades = (half - GrassTokens.BLADE_MARGIN) / GrassTokens.BLADE_GAP
    for (index in -blades..blades) {
        val left = index * GrassTokens.BLADE_GAP - GrassTokens.BLADE_WIDTH / 2
        cells(
            left,
            left + GrassTokens.BLADE_WIDTH,
            GrassTokens.BLADE_ROW,
            ArtColors.Grove.leafLight,
        )
    }
}

private object GrassTokens {
    /** How long a strip with ends is: a sweeping Kongi and its leaves are all over it. */
    const val COLUMNS = 84

    /** The colour of each row and how many cells it falls short of the longest on either side. */
    val Rows: List<Pair<Color, Int>> = with(ArtColors.Grove) {
        listOf(ink to 3, leaf to 1, leafDark to 0, ink to 2)
    }

    /** Lighter blades on the row of [ArtColors.leaf]. */
    const val BLADE_ROW = 1
    const val BLADE_WIDTH = 2
    const val BLADE_GAP = 9
    const val BLADE_MARGIN = 5
}

@Preview(backgroundColor = 0xFF0F1020, showBackground = true)
@Composable
private fun KongiOnGrassPreview() {
    KongiOnGrass(
        state = rememberKongiAtHomeState(
            stage = KongiStage.Little,
            mood = KongiMood.Cheerful,
            feedings = 0,
            act = null,
            isStill = false,
        ),
        artPixelSize = 2.dp,
    )
}
