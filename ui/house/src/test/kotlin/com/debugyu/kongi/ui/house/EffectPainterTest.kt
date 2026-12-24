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
import assertk.assertions.hasSize
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isGreaterThan
import assertk.assertions.isNotEmpty
import assertk.assertions.isNotEqualTo
import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.house.model.EffectStrength
import com.debugyu.kongi.domain.house.model.Furniture
import com.debugyu.kongi.domain.house.model.HouseEffect
import com.debugyu.kongi.domain.house.model.PlacedFurniture
import com.debugyu.kongi.domain.house.model.PlacedYardItem
import com.debugyu.kongi.domain.house.model.Yard
import com.debugyu.kongi.domain.house.model.YardBackdrop
import com.debugyu.kongi.domain.house.model.YardItem
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource

internal class EffectPainterTest {

    @ParameterizedTest
    @EnumSource(HouseEffect::class)
    fun drawOn_firstPicture_showsTheEffect(effect: HouseEffect) {
        EffectStrength.entries.forEach { strength ->
            val conditions = SceneConditions(lightFor(effect), setOf(effect), strength)

            val changed = if (effect.isIndoors) {
                cabin(conditions).changedAt(SceneClock.REST)
            } else {
                yard(conditions).changedAt(SceneClock.REST)
            }

            assertThat(changed).isNotEmpty()
        }
    }

    @ParameterizedTest
    @EnumSource(HouseEffect::class)
    fun drawOn_sameTickAgain_paintsTheSamePicture(effect: HouseEffect) {
        val scene = cabin(SceneConditions(lightFor(effect), setOf(effect)))

        val first = scene.pixelsAt(tick = 40)
        scene.pixelsAt(tick = 41)

        assertThat(scene.pixelsAt(tick = 40).toList()).isEqualTo(first.toList())
    }

    @ParameterizedTest
    @EnumSource(HouseEffect::class)
    fun drawOn_timePasses_moves(effect: HouseEffect) {
        val conditions = SceneConditions(lightFor(effect), setOf(effect))
        val scene = if (effect.isIndoors) cabin(conditions) else yard(conditions)

        assertThat(scene.pixelsAt(tick = 12).toList())
            .isNotEqualTo(scene.pixelsAt(tick = 0).toList())
    }

    @ParameterizedTest
    @EnumSource(
        HouseEffect::class,
        names = ["SunDust", "Steam"],
        mode = EnumSource.Mode.EXCLUDE,
    )
    fun drawOn_cabin_keepsTheWeatherOutside(effect: HouseEffect) {
        val conditions =
            SceneConditions(lightFor(effect), setOf(effect), EffectStrength.Strong)
        val scene = cabin(conditions)

        val indoors = (0..120 step 5).flatMap(scene::changedAt).filterNot { (column, row) ->
            scene.canvas.isOutside(column, row)
        }

        assertThat(indoors).isEmpty()
    }

    @Test
    fun drawOn_indoorEffectsInTheYard_changeNothing() {
        val scene = yard(
            SceneConditions(SceneLight.Day, setOf(HouseEffect.SunDust, HouseEffect.Steam)),
        )

        assertThat(scene.changedAt(tick = 5)).isEmpty()
    }

    @Test
    fun drawOn_dustWithoutTheSun_changesNothing() {
        val scene = cabin(SceneConditions(SceneLight.Night, setOf(HouseEffect.SunDust)))

        assertThat(scene.changedAt(tick = 5)).isEmpty()
    }

    @Test
    fun drawOn_nothingThatSteams_changesNothing() {
        val bare = Cabin(YardBackdrop.BambooGrove, emptyList())
        val scene = cabin(SceneConditions(SceneLight.Day, setOf(HouseEffect.Steam)), bare)

        assertThat(scene.changedAt(tick = 5)).isEmpty()
    }

    @Test
    fun drawOn_flippedTable_steamsFromTheMirroredCup() {
        val table = PlacedFurniture(Furniture.TeaTable, column = 60, row = 30)
        val steam = SceneConditions(SceneLight.Day, setOf(HouseEffect.Steam))
        fun columnsOf(table: PlacedFurniture) =
            cabin(steam, Cabin(YardBackdrop.BambooGrove, listOf(table)))
                .changedAt(tick = 0).map { (column, _) -> column }

        val plain = columnsOf(table)
        val flipped = columnsOf(table.copy(flipped = true))

        val mirror = 60 * 2 + FurnitureArt.TeaTable.width - 1
        assertThat((mirror - plain.average() - flipped.average()).toInt()).isEqualTo(0)
    }

    @ParameterizedTest
    @EnumSource(
        HouseEffect::class,
        names = ["Rain", "Snow", "Fog", "Petals", "FallingLeaves", "Fireflies"],
    )
    fun drawOn_stronger_changesMoreOfTheScene(effect: HouseEffect) {
        val pixels = EffectStrength.entries.map { strength ->
            val scene = yard(SceneConditions(lightFor(effect), setOf(effect), strength))
            (0..60 step 6).sumOf { tick -> scene.changedAt(tick).size }
        }

        assertThat(pixels).isEqualTo(pixels.sorted())
        assertThat(pixels.last()).isGreaterThan(pixels.first())
    }

    @Test
    fun drawOn_fog_leavesTheFrontOfTheDeckClear() {
        val deck = PlacedYardItem(YardItem.Deck, column = 30, depth = 22)
        val scene = yard(
            SceneConditions(SceneLight.Misty, setOf(HouseEffect.Fog)),
            Yard.Default.copy(items = listOf(deck)),
        )

        // Below the edge of the fog and above the bank that drifts by in front.
        val hidden = scene.changedAt(tick = 0).filter { (column, row) ->
            column in 30..71 && row in 11..22
        }

        assertThat(hidden).isEmpty()
    }

    @ParameterizedTest
    @EnumSource(HouseEffect::class, names = ["Butterflies", "Steam"])
    fun drawOn_stronger_leavesButterfliesAndSteamAsTheyAre(effect: HouseEffect) {
        val pictures = EffectStrength.entries.map { strength ->
            cabin(SceneConditions(lightFor(effect), setOf(effect), strength)).changedAt(tick = 20)
        }

        assertThat(pictures.toSet()).hasSize(1)
    }

    @Test
    fun drawOn_window_movesAThirdAsFast() {
        val scene = cabin(SceneConditions(SceneLight.Cloudy, setOf(HouseEffect.Rain)))

        val pictures = (30..33).map { scene.pixelsAt(it).toList() }

        assertThat(pictures.take(3).toSet()).hasSize(1)
        assertThat(pictures.last()).isNotEqualTo(pictures.first())
    }

    /** A narrow and low scene, as in a small preview, has room for nothing but must not fail. */
    @Test
    fun drawOn_tinyScene_doesNotFail() {
        HouseEffect.entries.forEach { effect ->
            val conditions =
                SceneConditions(lightFor(effect), setOf(effect), EffectStrength.Strong)
            val canvas = SceneCanvas(columns = 70..80, rows = -5..49)
                .apply { drawYard(Yard.Default, conditions) }
            val tables = SceneTables.outdoors(conditions.light)
            val painter = EffectPainter(
                canvas = canvas,
                tables = tables,
                fog = SceneMaterials.inFog(conditions.light),
                area = EffectArea.yard(canvas),
                conditions = conditions,
            )

            (0..100).forEach { tick -> painter.drawOn(canvas.toPixels(tables), tick) }
        }
    }

    private class Scene(
        val canvas: SceneCanvas,
        val tables: SceneTables,
        val painter: EffectPainter,
    ) {
        fun pixelsAt(tick: Int): IntArray =
            canvas.toPixels(tables).also { painter.drawOn(it, tick) }

        /** The columns and rows the effects change at [tick]. */
        fun changedAt(tick: Int): List<Pair<Int, Int>> {
            val before = canvas.toPixels(tables)
            val after = pixelsAt(tick)
            return canvas.rows.flatMap { row -> canvas.columns.map { it to row } }
                .filterIndexed { index, _ -> before[index] != after[index] }
        }
    }

    private fun yard(conditions: SceneConditions, yard: Yard = Yard.Default): Scene {
        val canvas = SceneCanvas(columns = 0 until Yard.COLUMNS, rows = -86..49)
            .apply { drawYard(yard, conditions) }
        val tables = SceneTables.outdoors(conditions.light)
        val fog = SceneMaterials.inFog(conditions.light)
        val area = EffectArea.yard(canvas)
        val painter =
            EffectPainter(canvas, tables, fog, area, conditions, clearings = yard.clearings())
        return Scene(canvas, tables, painter)
    }

    private fun cabin(conditions: SceneConditions, cabin: Cabin = Cabin.Default): Scene {
        val canvas = SceneCanvas(columns = 0 until Cabin.COLUMNS, rows = -92..43)
            .apply { drawCabin(cabin, conditions) }
        val tables = SceneTables.indoors(conditions.light)
        val painter = EffectPainter(
            canvas = canvas,
            tables = tables,
            fog = SceneMaterials.inFog(conditions.light),
            area = EffectArea.window(),
            conditions = conditions,
            steamSources = cabin.steamSources(),
        )
        return Scene(canvas, tables, painter)
    }
}
