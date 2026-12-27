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

import assertk.assertThat
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isGreaterThan
import assertk.assertions.isNotEqualTo
import assertk.assertions.isTrue
import com.debugyu.kongi.core.pixelart.PixelGrid
import com.debugyu.kongi.domain.house.model.HouseEffect
import com.debugyu.kongi.domain.house.model.PlacedYardItem
import com.debugyu.kongi.domain.house.model.Yard
import com.debugyu.kongi.domain.house.model.YardBackdrop
import com.debugyu.kongi.domain.house.model.YardFence
import com.debugyu.kongi.domain.house.model.YardGround
import com.debugyu.kongi.domain.house.model.YardItem
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource

internal class YardPainterTest {

    /** Wider and taller than the art, as on a tablet, so that every edge has to be carried on. */
    @ParameterizedTest
    @EnumSource(YardBackdrop::class)
    fun drawYard_anyCombination_leavesNoGapAndUsesOnlyKnownMaterials(backdrop: YardBackdrop) {
        SceneLight.entries.forEach { light ->
            val materials = SceneMaterials.of(light)
            YardFence.entries.forEach { fence ->
                YardGround.entries.forEach { ground ->
                    val yard = Yard(backdrop, fence, ground, EveryItem)
                    val canvas = SceneCanvas(columns = -40..194, rows = -126..49)
                    canvas.drawYard(yard, SceneConditions(light))

                    val pixels = canvas.toPixels(SceneTables(materials, SceneMaterials.Lamplit))

                    assertThat(pixels.count { it == 0 }).isEqualTo(0)
                }
            }
        }
    }

    @Test
    fun drawYard_itemsOutOfOrder_paintsTheCloserOneOnTop() {
        val back = PlacedYardItem(YardItem.Deck, column = 50, row = 20)
        val front = PlacedYardItem(YardItem.Campfire, column = 60, row = 26)

        val inOrder = paint(Yard.Default.copy(items = listOf(back, front)))
        val outOfOrder = paint(Yard.Default.copy(items = listOf(front, back)))

        assertThat(outOfOrder.symbols()).isEqualTo(inOrder.symbols())
    }

    @Test
    fun drawYard_itemPastTheEdge_isCutInsteadOfFailing() {
        val lost = PlacedYardItem(YardItem.Pond, column = 150, row = 60)

        val canvas = paint(Yard.Default.copy(items = listOf(lost)))

        assertThat(canvas.symbols().length).isEqualTo(canvas.width * canvas.height)
    }

    @Test
    fun drawYard_flippedItem_mirrorsItInTheSameBox() {
        val jars = PlacedYardItem(YardItem.Jars, column = 60, row = 20)

        val plain = paint(Yard.Default.copy(items = listOf(jars)))
        val flipped = paint(Yard.Default.copy(items = listOf(jars.copy(flipped = true))))

        val art = YardItemArt.Jars
        for (row in 21 - art.height..20) {
            for (x in 0 until art.width) {
                val symbol = art[x, row - (21 - art.height)]
                if (symbol == PixelGrid.TRANSPARENT) continue
                assertThat(plain[60 + x, row]).isEqualTo(symbol)
                assertThat(flipped[60 + art.width - 1 - x, row]).isEqualTo(symbol)
            }
        }
    }

    @Test
    fun drawYard_snowing_buriesThePathAndFreezesThePond() {
        val yard = Yard.Default.copy(ground = YardGround.DirtPath)

        val canvas = paint(yard, SceneConditions(SceneLight.Cloudy, setOf(HouseEffect.Snow)))

        val floor = canvas.symbols(rows = 0..49)
        assertThat(floor.filter { it == Material.GRASS || it == Material.SAND }).isEmpty()
        assertThat(floor.filter { it == WATER }).isEmpty()
        assertThat(canvas.symbols(rows = -40..-20).filter { it == Material.HILL }).isEmpty()
    }

    @Test
    fun drawYard_snowGround_isSnowyWithoutSnowfall() {
        val yard = Yard.Default.copy(ground = YardGround.Snow)

        val still = paint(yard, SceneConditions(SceneLight.Day))
        val falling = paint(yard, SceneConditions(SceneLight.Day, setOf(HouseEffect.Snow)))

        assertThat(still.symbols()).isEqualTo(falling.symbols())
    }

    @Test
    fun drawYard_spring_growsShootsOnlyByTheBambooGrove() {
        val spring = SceneConditions(SceneLight.Day, spring = true)
        val river = Yard.Default.copy(backdrop = YardBackdrop.CherryRiver)

        assertThat(
            paint(Yard.Default, spring).symbols(),
        ).isNotEqualTo(paint(Yard.Default).symbols())
        assertThat(paint(river, spring).symbols()).isEqualTo(paint(river).symbols())
    }

    @Test
    fun drawYard_bambooGrove_standsStill() {
        val grove = Yard.Default.copy(items = emptyList())

        assertThat(movementsOf(grove, columns = 0 until Yard.COLUMNS)).isEmpty()
        val atRest = paint(grove).symbols()
        (1..SceneClock.TICKS_PER_SECOND * 2).forEach { tick ->
            assertThat(paint(grove, tick = tick).symbols()).isEqualTo(atRest)
        }
    }

    @Test
    fun drawYard_pathMeetsAFence_putsAGateThere() {
        val path = Yard.Default.copy(ground = YardGround.SteppingStones, items = emptyList())
        val grass = path.copy(ground = YardGround.Grass)
        val fenceRows = -22..-1

        assertThat(paint(path).symbols(fenceRows)).isNotEqualTo(paint(grass).symbols(fenceRows))
        val open = path.copy(fence = YardFence.None)
        assertThat(paint(open).symbols(fenceRows))
            .isEqualTo(paint(open.copy(ground = YardGround.Grass)).symbols(fenceRows))
    }

    @Test
    fun toPixels_lanternAtNight_lightsOnlyItsSurroundings() {
        val lantern = PlacedYardItem(YardItem.StoneLantern, column = 20, row = 20)
        val canvas = paint(
            Yard.Default.copy(items = listOf(lantern)),
            SceneConditions(SceneLight.Night),
        )
        val night = SceneMaterials.of(SceneLight.Night)

        val lit = canvas.toPixels(SceneTables(night, SceneMaterials.Lamplit))
        val dark = canvas.toPixels(SceneTables(night, night))

        val changed = lit.indices.filter { lit[it] != dark[it] }.map { it % canvas.width }
        assertThat(changed.size).isGreaterThan(100)
        assertThat(changed.all { it in 2..54 }).isTrue()
    }

    @ParameterizedTest
    @EnumSource(SceneLight::class, names = ["Night"], mode = EnumSource.Mode.EXCLUDE)
    fun toPixels_lanternBeforeNight_lightsNothing(light: SceneLight) {
        val lantern = PlacedYardItem(YardItem.StoneLantern, column = 20, row = 20)
        val canvas = paint(Yard.Default.copy(items = listOf(lantern)), SceneConditions(light))
        val materials = SceneMaterials.of(light)

        val lit = canvas.toPixels(SceneTables(materials, SceneMaterials.Lamplit))

        assertThat(
            lit.toList(),
        ).isEqualTo(canvas.toPixels(SceneTables(materials, materials)).toList())
    }

    /** The deck hides what stands between its front and Kongi, so that must not come back on top. */
    @Test
    fun drawInFrontOf_onTheDeck_paintsOnlyWhatStandsCloserThanTheDeck() {
        val deck = PlacedYardItem(YardItem.Deck, column = 54, row = 22)
        val hidden = PlacedYardItem(YardItem.Jars, column = 60, row = 20)
        val closer = PlacedYardItem(YardItem.StoneLantern, column = 70, row = 23)
        val yard = Yard.Default.copy(items = listOf(closer, deck, hidden))

        val cover = cover(yard, yard.floorSpot)

        val alone = Yard.Default.copy(items = listOf(closer))
        assertThat(cover.symbols()).isEqualTo(cover(alone, FarthestSpot).symbols())
    }

    @Test
    fun drawInFrontOf_withoutADeck_paintsWhatStandsCloserThanKongi() {
        val back = PlacedYardItem(YardItem.Jars, column = 60, row = 13)
        val closer = PlacedYardItem(YardItem.Campfire, column = 70, row = 14)
        val yard = Yard.Default.copy(items = listOf(back, closer))

        val cover = cover(yard, yard.floorSpot)

        val alone = Yard.Default.copy(items = listOf(closer))
        assertThat(cover.symbols()).isEqualTo(cover(alone, FarthestSpot).symbols())
        assertThat(yard.movementsInFrontOf(yard.floorSpot).size).isEqualTo(1)
    }

    /** Snow lies one row higher than the item it covers. */
    @Test
    fun drawInFrontOf_snowing_holdsEveryPixelTheCloserItemsChange() {
        val deck = PlacedYardItem(YardItem.Deck, column = 54, row = 5)
        val snowing = SceneConditions(SceneLight.Cloudy, setOf(HouseEffect.Snow))
        val yard = Yard.Default.copy(items = EveryItem.filter { it.item != YardItem.Deck } + deck)
        val bare = paint(yard.copy(items = listOf(deck)), snowing)
        val full = paint(yard, snowing)

        val cover = cover(yard, yard.floorSpot, snowing)

        val uncovered = full.rows.flatMap { row -> full.columns.map { column -> column to row } }
            .filter { (column, row) ->
                bare[column, row] != full[column, row] &&
                    cover[column, row] != full[column, row]
            }
        assertThat(uncovered).isEmpty()
    }

    private fun cover(
        yard: Yard,
        spot: SceneSpot,
        conditions: SceneConditions = SceneConditions(SceneLight.Day),
    ): SceneCanvas = SceneCanvas(columns = 0 until Yard.COLUMNS, rows = -86..49)
        .apply { drawInFrontOf(spot, yard, conditions) }

    private fun paint(
        yard: Yard,
        conditions: SceneConditions = SceneConditions(SceneLight.Day),
        tick: Int = SceneClock.REST,
    ): SceneCanvas = SceneCanvas(columns = 0 until Yard.COLUMNS, rows = -86..49)
        .apply { drawYard(yard, conditions, tick) }

    private fun SceneCanvas.symbols(rows: IntRange = this.rows): String =
        rows.joinToString(separator = "") { row ->
            columns.joinToString(separator = "") { column -> this[column, row].toString() }
        }

    private companion object {
        const val WATER = 'w'

        /** Behind everything. */
        val FarthestSpot = SceneSpot(column = 0, depth = 0, piecesBehind = 0)
        val EveryItem = YardItem.entries.mapIndexed { index, item ->
            PlacedYardItem(item, column = 4 + index % 3 * 50, row = 14 + index * 4)
        }
    }
}
