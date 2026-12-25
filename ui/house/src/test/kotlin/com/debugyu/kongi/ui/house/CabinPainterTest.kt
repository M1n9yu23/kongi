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

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import assertk.assertThat
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isGreaterThan
import assertk.assertions.isLessThan
import assertk.assertions.isNotEmpty
import assertk.assertions.isNotEqualTo
import assertk.assertions.isTrue
import com.debugyu.kongi.core.pixelart.PixelGrid
import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.house.model.CabinFloor
import com.debugyu.kongi.domain.house.model.CabinWallpaper
import com.debugyu.kongi.domain.house.model.Furniture
import com.debugyu.kongi.domain.house.model.FurnitureSpot
import com.debugyu.kongi.domain.house.model.HouseEffect
import com.debugyu.kongi.domain.house.model.PlacedFurniture
import com.debugyu.kongi.domain.house.model.YardBackdrop
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource

internal class CabinPainterTest {

    /** Wider and taller than any phone, as on a tablet, so that every edge has to be carried on. */
    @ParameterizedTest
    @EnumSource(YardBackdrop::class)
    fun drawCabin_anyViewAndLight_leavesNoGapAndUsesOnlyKnownMaterials(view: YardBackdrop) {
        SceneLight.entries.forEach { light ->
            listOf(true, false).forEach { snowing ->
                val canvas = SceneCanvas(columns = -40..194, rows = -132..43)
                canvas.drawCabin(
                    Cabin(view, EveryPiece),
                    SceneConditions(light, if (snowing) setOf(HouseEffect.Snow) else emptySet()),
                )

                val pixels = canvas.toPixels(
                    SceneTables(SceneMaterials.of(light), SceneMaterials.Lamplit),
                )

                assertThat(pixels.count { it == 0 }).isEqualTo(0)
            }
        }
    }

    @ParameterizedTest
    @EnumSource(CabinWallpaper::class)
    fun drawCabin_anyWallpaperAndFloor_reachesEveryEdge(wallpaper: CabinWallpaper) {
        CabinFloor.entries.forEach { floor ->
            val canvas = SceneCanvas(columns = -40..194, rows = -132..43)

            canvas.drawCabin(
                Cabin.Default.copy(wallpaper = wallpaper, floor = floor),
                SceneConditions(SceneLight.Day, setOf(HouseEffect.SunDust)),
            )

            assertThat(canvas.symbols().count { it == PixelGrid.TRANSPARENT }).isEqualTo(0)
        }
    }

    /**
     * The dots that show where a piece can go would be lost on a floor or a wall of their colour. The
     * odd one may be: on a seam, or on a leaf of the pattern.
     */
    @Test
    fun drawCabin_withAGuide_marksPlacesOnEveryWallAndFloorInAnotherColour() {
        val rooms = CabinWallpaper.entries.map { Cabin.Default.copy(wallpaper = it) } +
            CabinFloor.entries.map { Cabin.Default.copy(floor = it) }

        rooms.map { it.copy(furniture = emptyList()) }.forEach { room ->
            listOf(FurnitureSpot.Wall, FurnitureSpot.Floor).forEach { spot ->
                val plain = paint(room)
                val guided = SceneCanvas(plain.columns, plain.rows)
                    .apply { drawCabin(room, SceneConditions(SceneLight.Day), guide = spot) }
                val dots = plain.positions().filter { (column, row) ->
                    plain[column, row] != guided[column, row]
                }

                assertThat(dots.size).isGreaterThan(FEWEST_DOTS)
                SceneLight.entries.map(SceneMaterials::indoors).forEach { materials ->
                    val lost = dots.count { (column, row) ->
                        materials.argbOf(plain[column, row]) ==
                            materials.argbOf(guided[column, row])
                    }
                    assertThat(lost).isLessThan(dots.size / 10)
                }
            }
        }
    }

    @Test
    fun drawCabin_sunOnAnyWallOrFloor_brightensIt() {
        val sunny = SceneConditions(SceneLight.Day, setOf(HouseEffect.SunDust))
        val materials = SceneMaterials.of(SceneLight.Day)

        CabinWallpaper.entries.zip(CabinFloor.entries).forEach { (wallpaper, floor) ->
            val room = Cabin.Default.copy(
                furniture = emptyList(),
                wallpaper = wallpaper,
                floor = floor,
            )
            val dull = paint(room)
            val lit = paint(room, sunny)

            val changed = dull.positions().filter { (column, row) ->
                dull[column, row] != lit[column, row]
            }
            assertThat(changed.filter { (_, row) -> row < 0 }).isNotEmpty()
            assertThat(changed.filter { (_, row) -> row > 0 }).isNotEmpty()
            assertThat(
                changed.count { (column, row) ->
                    val before = Color(materials.argbOf(dull[column, row])).luminance()
                    Color(materials.argbOf(lit[column, row])).luminance() < before
                },
            ).isEqualTo(0)
        }
    }

    @Test
    fun drawCabin_furnitureOutOfOrder_paintsTheCloserPieceOnTop() {
        val back = PlacedFurniture(Furniture.Sofa, column = 50, row = 10)
        val front = PlacedFurniture(Furniture.TeaTable, column = 55, row = 16)

        val inOrder = paint(listOf(back, front))
        val outOfOrder = paint(listOf(front, back))

        assertThat(outOfOrder.symbols()).isEqualTo(inOrder.symbols())
    }

    @Test
    fun drawCabin_rugCloserThanTheTable_staysUnderIt() {
        val table = PlacedFurniture(Furniture.TeaTable, column = 60, row = 25)
        val rug = PlacedFurniture(Furniture.Rug, column = 49, row = 31)

        val canvas = paint(listOf(table, rug))

        canvas.assertShows(FurnitureArt.TeaTable, column = 60, row = 25)
    }

    @Test
    fun drawCabin_flippedPiece_mirrorsItInTheSameBox() {
        val desk = PlacedFurniture(Furniture.Desk, column = 60, row = 20, flipped = true)

        paint(listOf(desk)).assertShows(FurnitureArt.Desk.mirrored(), column = 60, row = 20)
    }

    @Test
    fun drawCabin_piecePastTheEdge_isCutInsteadOfFailing() {
        val lost = PlacedFurniture(Furniture.Rug, column = 150, row = 60)

        val canvas = paint(listOf(lost), SceneConditions(SceneLight.Night))

        assertThat(canvas.symbols().length).isEqualTo(canvas.width * canvas.height)
    }

    @Test
    fun drawCabin_tallerWall_hangsTheLanternFromItsTop() {
        val lantern = PlacedFurniture(Furniture.PaperLantern, column = 20, row = -45)
        val canvas = SceneCanvas(columns = 0 until Cabin.COLUMNS, rows = -132..43)

        canvas.drawCabin(
            Cabin(YardBackdrop.BambooGrove, listOf(lantern)),
            SceneConditions(SceneLight.Day),
        )

        val top = -45 + 1 - FurnitureArt.PaperLantern.height
        val cord = (-132 until top).map { row -> canvas[27, row] }
        assertThat(cord.filter { it != Material.OUTLINE }).isEmpty()
    }

    @Test
    fun drawCabin_snowing_changesOnlyWhatIsBehindTheWindow() {
        val river = Cabin.Default.copy(view = YardBackdrop.CherryRiver)
        val dry = paint(river, SceneConditions(SceneLight.Cloudy))
        val snowy = paint(river, SceneConditions(SceneLight.Cloudy, setOf(HouseEffect.Snow)))

        val changed = dry.positions().filter { (column, row) ->
            dry[column, row] != snowy[column, row]
        }

        assertThat(changed).isNotEmpty()
        assertThat(changed.all { (column, row) -> isPane(column, row) }).isTrue()
    }

    @Test
    fun toPixels_lampAtNight_leavesTheViewOutsideDark() {
        val lamp = PlacedFurniture(Furniture.FloorLamp, column = 90, row = 4)
        val canvas = paint(listOf(lamp), SceneConditions(SceneLight.Night))

        val lit = canvas.positionsLitAtNight()

        assertThat(lit.size).isGreaterThan(100)
        assertThat(lit.filter { (column, row) -> isPane(column, row) }).isEmpty()
    }

    @Test
    fun toPixels_plantInFrontOfTheWindow_catchesTheLight() {
        val lamp = PlacedFurniture(Furniture.FloorLamp, column = 90, row = 4)
        val plant = PlacedFurniture(Furniture.PottedBamboo, column = 70, row = -8)
        val canvas = paint(listOf(lamp, plant), SceneConditions(SceneLight.Night))

        val lit = canvas.positionsLitAtNight()

        assertThat(lit.filter { (column, row) -> isPane(column, row) }).isNotEmpty()
    }

    @Test
    fun toPixels_rugAtNight_isLitAllOverOnlyWhileALampIsInTheRoom() {
        val rug = PlacedFurniture(Furniture.Rug, column = 49, row = 31)
        val stove = PlacedFurniture(Furniture.Stove, column = 0, row = 5)
        val night = SceneConditions(SceneLight.Night)

        val dark = paint(listOf(rug), night).positionsLitAtNight()
        val lit = paint(listOf(rug, stove), night).positionsLitAtNight().toSet()

        assertThat(dark).isEmpty()
        val red = FurnitureArt.Rug.positions(column = 49, row = 31).filter { (_, symbol) ->
            symbol == RED
        }
        assertThat(red.filter { (position, _) -> position !in lit }).isEmpty()
    }

    @ParameterizedTest
    @EnumSource(SceneLight::class, names = ["Night"], mode = EnumSource.Mode.EXCLUDE)
    fun toPixels_lampBeforeNight_lightsNothing(light: SceneLight) {
        val canvas = paint(Cabin.Default, SceneConditions(light))
        val materials = SceneMaterials.of(light)

        val lit = canvas.toPixels(SceneTables(materials, SceneMaterials.Lamplit))

        assertThat(
            lit.toList(),
        ).isEqualTo(canvas.toPixels(SceneTables(materials, materials)).toList())
    }

    @Test
    fun toPixels_fog_staysBehindTheWindow() {
        val canvas = paint(Cabin.Default, SceneConditions(SceneLight.Misty))
        val indoors = SceneMaterials.indoors(SceneLight.Misty)
        val day = SceneMaterials.of(SceneLight.Day)

        val foggy = canvas.toPixels(
            SceneTables(indoors, indoors, SceneMaterials.of(SceneLight.Misty)),
        )
        val clear = canvas.toPixels(SceneTables(day, day))

        val changed = canvas.positions().filterIndexed { index, _ -> foggy[index] != clear[index] }
        assertThat(changed).isNotEmpty()
        assertThat(changed.all { (column, row) -> isPane(column, row) }).isTrue()
    }

    @ParameterizedTest
    @EnumSource(YardBackdrop::class)
    fun drawCabin_night_showsTheMoonThroughTheWindow(view: YardBackdrop) {
        val canvas = paint(Cabin(view, emptyList()), SceneConditions(SceneLight.Night))

        val moon = canvas.positions().filter { (column, row) ->
            isPane(column, row) && canvas[column, row] == MOON
        }

        assertThat(moon.size).isGreaterThan(MOON_PIXELS_TO_RECOGNISE_IT)
    }

    @Test
    fun drawCabin_bedInUse_changesNothingButTheBed() {
        listOf(false, true).forEach { flipped ->
            val bed = PlacedFurniture(Furniture.Bed, column = 50, row = 20, flipped = flipped)
            val cabin = Cabin(YardBackdrop.BambooGrove, listOf(bed))
            val made = paint(cabin)
            val slept = SceneCanvas(made.columns, made.rows)
                .apply { drawCabin(cabin, SceneConditions(SceneLight.Day), isBedInUse = true) }

            val changed = made.positions().filter { (column, row) ->
                made[column, row] != slept[column, row]
            }

            assertThat(changed).isNotEmpty()
            val area = cabin.bed!!.area
            assertThat(
                changed.filter { (column, row) -> column !in area.columns || row !in area.rows },
            ).isEmpty()
        }
    }

    /** In the rug's place Kongi sits at row 26: what stands farther back must not hide it. */
    @Test
    fun coverAt_onTheRug_paintsOnlyWhatStandsCloser() {
        val behind = PlacedFurniture(Furniture.TeaTable, column = 60, row = 26)
        val closer = PlacedFurniture(Furniture.Cushion, column = 70, row = 27)
        val rug = PlacedFurniture(Furniture.Rug, column = 49, row = 31)

        val cover = coverAt(listOf(closer, rug, behind)) { floorSpot }

        assertThat(cover.symbols()).isEqualTo(coverOf(closer).symbols())
    }

    @Test
    fun coverAt_inTheBed_paintsTheBlanketAndWhatStandsInFrontOfTheBed() {
        listOf(false, true).forEach { flipped ->
            val bed = PlacedFurniture(Furniture.Bed, column = 50, row = 20, flipped = flipped)
            val behind = PlacedFurniture(Furniture.Bookshelf, column = 52, row = 19)
            val closer = PlacedFurniture(Furniture.FloorLamp, column = 60, row = 21)

            val alone = coverAt(listOf(bed)) { bedSpot!! }
            val cover = coverAt(listOf(closer, bed, behind)) { bedSpot!! }

            val blanket = FurnitureArt.Blanket.let { if (flipped) it.mirrored() else it }
            assertThat(alone.symbols()).isEqualTo(
                emptyCover().apply { draw(blanket, left = 50, top = 21 - blanket.height) }
                    .symbols(),
            )
            cover.assertShows(FurnitureArt.FloorLamp, column = 60, row = 21)
            val added = cover.positions().count { (column, row) ->
                cover[column, row] != alone[column, row]
            }
            assertThat(added).isEqualTo(coverOf(closer).positionsPaintedOver(alone))
        }
    }

    /** Something between the front of the sofa and whoever sits on it is hidden by the sofa. */
    @Test
    fun coverAt_onTheSofa_leavesOutTheSofaAndWhatItHides() {
        val sofa = PlacedFurniture(Furniture.Sofa, column = 50, row = 20)
        val hidden = PlacedFurniture(Furniture.Cushion, column = 52, row = 18)
        val closer = PlacedFurniture(Furniture.TeaTable, column = 55, row = 24)

        val cover = coverAt(listOf(closer, sofa, hidden)) { seatSpot }

        assertThat(cover.symbols()).isEqualTo(coverOf(closer).symbols())
    }

    @Test
    fun coverAt_stove_movesOnlyWhileItStandsCloser() {
        val rug = PlacedFurniture(Furniture.Rug, column = 49, row = 31)
        val back = PlacedFurniture(Furniture.Stove, column = 60, row = 5)
        val behind = Cabin(YardBackdrop.CherryRiver, listOf(rug, back))
        val inFront = behind.copy(furniture = listOf(rug, back.copy(row = 40)))

        assertThat(behind.coverAt(behind.floorSpot).movements).isEmpty()
        assertThat(inFront.coverAt(inFront.floorSpot).movements.size).isEqualTo(1)
    }

    @Test
    fun drawCabin_defaultRoom_isFurnishedWithinWhatEveryScreenShows() {
        val bare = paint(emptyList())
        val pixels = Cabin.Default.furniture.map { placed ->
            val alone = paint(listOf(placed))
            alone.positions().count { (column, row) -> alone[column, row] != bare[column, row] }
        }

        assertThat(pixels.filter { it == 0 }).isEmpty()
        assertThat(paint(Cabin.Default).symbols()).isNotEqualTo(bare.symbols())
    }

    @Test
    fun coverAt_closerPieceIsPicked_leavesItOut() {
        val room = Cabin.Default.put(PlacedFurniture(Furniture.Sofa, column = 60, row = 43))

        val cover = room.coverAt(room.floorSpot, picked = Furniture.Sofa)

        assertThat(cover).isEqualTo(Cabin.Default.coverAt(Cabin.Default.floorSpot))
    }

    private fun coverAt(furniture: List<PlacedFurniture>, spot: Cabin.() -> SceneSpot) =
        Cabin(YardBackdrop.BambooGrove, furniture).let { cabin ->
            emptyCover().apply { draw(cabin.coverAt(cabin.spot())) }
        }

    /** What [placed] alone looks like, on nothing. */
    private fun coverOf(placed: PlacedFurniture): SceneCanvas =
        coverAt(listOf(placed)) { SceneSpot(column = 0, depth = 0, piecesBehind = 0) }

    private fun emptyCover() = SceneCanvas(columns = 0 until Cabin.COLUMNS, rows = -92..43)

    private fun SceneCanvas.positionsPaintedOver(under: SceneCanvas): Int =
        positions().count { (column, row) ->
            this[column, row] != PixelGrid.TRANSPARENT && this[column, row] != under[column, row]
        }

    private fun paint(
        furniture: List<PlacedFurniture>,
        conditions: SceneConditions = SceneConditions(SceneLight.Day),
    ) = paint(Cabin(YardBackdrop.BambooGrove, furniture), conditions)

    private fun paint(
        cabin: Cabin,
        conditions: SceneConditions = SceneConditions(SceneLight.Day),
    ): SceneCanvas = SceneCanvas(columns = 0 until Cabin.COLUMNS, rows = -92..43)
        .apply { drawCabin(cabin, conditions) }

    private fun SceneCanvas.positions(): List<Pair<Int, Int>> =
        rows.flatMap { row -> columns.map { column -> column to row } }

    private fun SceneCanvas.symbols(): String =
        positions().joinToString(separator = "") { (column, row) -> this[column, row].toString() }

    private fun SceneCanvas.positionsLitAtNight(): List<Pair<Int, Int>> {
        val night = SceneMaterials.of(SceneLight.Night)
        val lit = toPixels(SceneTables(night, SceneMaterials.Lamplit))
        val dark = toPixels(SceneTables(night, night))
        return positions().filterIndexed { index, _ -> lit[index] != dark[index] }
    }

    /** The painted pixels of this grid and their symbols, once drawn at [column] and [row]. */
    private fun PixelGrid.positions(column: Int, row: Int): List<Pair<Pair<Int, Int>, Char>> =
        (0 until height).flatMap { y ->
            (0 until width).map { x -> (column + x to row + 1 - height + y) to this[x, y] }
        }.filter { (_, symbol) -> symbol != PixelGrid.TRANSPARENT }

    private fun SceneCanvas.assertShows(grid: PixelGrid, column: Int, row: Int) {
        val covered = grid.positions(column, row).filter { (position, symbol) ->
            this[position.first, position.second] != symbol
        }
        assertThat(covered).isEmpty()
    }

    private fun isPane(column: Int, row: Int): Boolean {
        val window = CabinArt.Window
        val x = column - window.left
        val y = row - window.top
        return x in 0 until window.grid.width &&
            y in 0 until window.grid.height &&
            window.grid[x, y] == Material.GLASS
    }

    private companion object {
        const val RED = 'f'
        const val MOON = 'v'
        const val FEWEST_DOTS = 80
        const val MOON_PIXELS_TO_RECOGNISE_IT = 30
        val EveryPiece = Furniture.entries.mapIndexed { index, item ->
            PlacedFurniture(item, column = 2 + index % 4 * 38, row = index * 3 - 10)
        }
    }
}
