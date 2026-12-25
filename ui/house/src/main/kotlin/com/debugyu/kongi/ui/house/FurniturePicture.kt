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

package com.debugyu.kongi.ui.house

import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.pixelart.ArtColors
import com.debugyu.kongi.core.pixelart.InternalPaletteApi
import com.debugyu.kongi.core.pixelart.PixelGrid
import com.debugyu.kongi.core.pixelart.PixelPalette
import com.debugyu.kongi.core.pixelart.PixelSprite
import com.debugyu.kongi.core.pixelart.SceneColors
import com.debugyu.kongi.core.pixelart.SpriteSheet
import com.debugyu.kongi.domain.house.model.Furniture
import com.debugyu.kongi.domain.house.model.FurnitureSpot
import com.debugyu.kongi.domain.house.model.ItemColor
import com.debugyu.kongi.domain.house.model.PlacedFurniture
import com.debugyu.kongi.domain.house.model.PlacedYardItem
import com.debugyu.kongi.domain.house.model.YardItem

/**
 * A framed picture of [item] in a corner of a plain room, for a list to choose from. The item is in
 * [color], or its first one without that, as it looks by day; [onDark] dims the room around it for
 * a dark screen.
 *
 * Every picture is [FurniturePictureArt.WIDTH] by [FurniturePictureArt.HEIGHT] art pixels of
 * [artPixelSize], rounded down to whole device pixels as in [PixelSprite]. Decorative: accessibility
 * services skip it.
 */
@Composable
fun FurniturePicture(
    item: Furniture,
    artPixelSize: Dp,
    onDark: Boolean,
    modifier: Modifier = Modifier,
    color: ItemColor? = null,
) {
    PixelSprite(
        sheet = remember(item, color, onDark) { FurniturePictureArt.sheetOf(item, onDark, color) },
        artPixelSize = artPixelSize,
        contentDescription = null,
        modifier = modifier,
    )
}

internal object FurniturePictureArt {
    const val WIDTH = 60
    const val HEIGHT = 43

    /** The line between the wall and the floor, and the row things on either stand on. */
    private const val EDGE_ROW = 34
    const val STANDING_ROW = 38
    private const val HANGING_ROW = 23

    /** Shows more floor, for what lies flat on it. */
    private const val EDGE_ROW_FOR_RUG = 23

    /** The symbols of the room, which no furniture is made of. */
    private const val WALL = '+'
    private const val FLOOR = '='

    /** The top of the stove's pipe, and the column right of which there is only pipe. */
    private const val PIPE_ROWS = 24
    private const val PIPE_COLUMN = 11

    @OptIn(InternalPaletteApi::class)
    private val OnLight =
        with(SceneColors) { colors(wall = Moss, floor = ArtColors.Grove.tanShade) }

    @OptIn(InternalPaletteApi::class)
    private val OnDark = with(SceneColors) { colors(wall = LampGlow, floor = Wood) }

    @OptIn(InternalPaletteApi::class)
    private val YardOnLight =
        with(SceneColors) { colors(wall = SkyPale, floor = ArtColors.Grove.leafLight) }

    @OptIn(InternalPaletteApi::class)
    private val YardOnDark =
        with(SceneColors) { colors(wall = ArtColors.Grove.blueDark, floor = NightLeaf) }

    fun sheetOf(item: Furniture, onDark: Boolean, color: ItemColor? = null): SpriteSheet {
        val colors = if (onDark) OnDark else OnLight
        return SpriteSheet.of(
            frames = listOf(gridOf(item)),
            palette = PixelPalette(Dye.of(item, color).appliedTo(colors)),
        )
    }

    /** Returns a table top in the frame, with [snack] on it, both twice as large as the furniture. */
    fun sheetOf(snack: PixelGrid, onDark: Boolean): SpriteSheet {
        val table = TableTop.twiceAsLarge()
        val close = snack.twiceAsLarge()
        val frame = room(EDGE_ROW)
            .overlay(table, 1, HEIGHT - 1 - table.height)
            .overlay(close, (WIDTH - close.width) / 2, HEIGHT + 1 - table.height - close.height)
        return SpriteSheet.of(listOf(frame), PixelPalette(if (onDark) OnDark else OnLight))
    }

    /** Returns a frame like that of the furniture, with sky and grass in it instead of a room. */
    fun yardFrame(onDark: Boolean): SpriteSheet = SpriteSheet.of(
        frames = listOf(room(EDGE_ROW)),
        palette = PixelPalette(if (onDark) YardOnDark else YardOnLight),
    )

    fun sheetOf(item: YardItem): SpriteSheet = SpriteSheet.of(
        frames = listOf(PlacedYardItem(item, column = 0, row = 0).gridAt(tick = 0)),
        palette = PixelPalette(OnLight),
    )

    fun gridOf(item: Furniture): PixelGrid {
        val spot = item.spot
        val whole = PlacedFurniture(item, column = 0, row = 0).gridAt(tick = 0)
        val grid = if (item == Furniture.Stove) whole.withoutPipe() else whole
        val isHanging = spot == FurnitureSpot.Wall || spot == FurnitureSpot.Ceiling
        val top = (if (isHanging) HANGING_ROW else STANDING_ROW) + 1 - grid.height
        val left = (WIDTH - grid.width) / 2
        val room = room(if (spot == FurnitureSpot.FloorCovering) EDGE_ROW_FOR_RUG else EDGE_ROW)
        val hung = if (spot == FurnitureSpot.Ceiling) {
            room.overlay(Cord, left + grid.width / 2, top - Cord.height)
        } else {
            room
        }
        return hung.overlay(grid, left, top)
    }

    /** A wall and a floor in a frame with its corners cut off. */
    private fun room(edgeRow: Int): PixelGrid {
        val line = Material.OUTLINE
        val rows = List(HEIGHT) { row ->
            val inside = when {
                row == 0 || row == HEIGHT - 1 || row == edgeRow -> line
                row < edgeRow -> WALL
                else -> FLOOR
            }
            val side = if (row == 0 || row == HEIGHT - 1) PixelGrid.TRANSPARENT else line
            "$side${inside.toString().repeat(WIDTH - 2)}$side"
        }
        return PixelGrid.parse(rows.joinToString("\n"))
    }

    /**
     * The stove up to its kettle: with the pipe, it is taller than the picture. The pipe also sticks
     * out at the side, so without it the stove is narrower and stands more to the right.
     */
    private fun PixelGrid.withoutPipe(): PixelGrid {
        val rows = (0 until height).map { y ->
            (0 until width).map { x ->
                if (y < PIPE_ROWS && x >= PIPE_COLUMN) PixelGrid.TRANSPARENT else this[x, y]
            }.joinToString("")
        }.dropWhile { row -> row.all { it == PixelGrid.TRANSPARENT } }
        val end = rows.maxOf { row -> row.trimEnd(PixelGrid.TRANSPARENT).length }
        return PixelGrid.parse(rows.joinToString("\n") { it.take(end) })
    }

    private val Cord = PixelGrid.parse(List(HANGING_ROW) { Material.OUTLINE }.joinToString("\n"))

    /** The edge of a table, as wide as the inside of the frame once it is twice as large. */
    private val TableTop = PixelGrid.parse(
        "oddDD".toList().joinToString("\n") { it.toString().repeat(WIDTH / 2 - 1) },
    )

    private fun PixelGrid.twiceAsLarge(): PixelGrid = PixelGrid.parse(
        (0 until height * 2).joinToString("\n") { y ->
            (0 until width * 2).map { x -> this[x / 2, y / 2] }.joinToString("")
        },
    )

    private fun colors(wall: Color, floor: Color): Map<Char, Color> =
        SceneMaterials.of(SceneLight.Day).colors + mapOf(WALL to wall, FLOOR to floor)
}

@Preview
@Composable
private fun FurniturePicturePreview() {
    Row {
        FurniturePicture(item = Furniture.Sofa, artPixelSize = 2.dp, onDark = false)
        FurniturePicture(item = Furniture.Stove, artPixelSize = 2.dp, onDark = true)
    }
}
