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
import assertk.assertions.isEqualTo
import assertk.assertions.isNotEqualTo
import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.house.model.Furniture
import com.debugyu.kongi.domain.house.model.ItemColor
import com.debugyu.kongi.domain.house.model.PlacedFurniture
import com.debugyu.kongi.domain.house.model.YardBackdrop
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource

internal class DyeTest {

    @Test
    fun of_ownColourOrNone_leavesTheArtAsItIs() {
        Furniture.entries.forEach { item ->
            assertThat(Dye.of(item, null), item.name).isEqualTo(Dye.None)
            assertThat(Dye.of(item, item.colors.firstOrNull()), item.name).isEqualTo(Dye.None)
        }
    }

    /** By lamplight and at dusk too, a choice that changes nothing would look broken. */
    @ParameterizedTest
    @EnumSource(SceneLight::class)
    fun of_everyColour_looksLikeNoOtherOfThePiece(light: SceneLight) {
        Furniture.entries.filter { it.colors.isNotEmpty() }.forEach { item ->
            listOf(SceneMaterials.indoors(light), SceneMaterials.Lamplit).forEach { materials ->
                val looks = item.colors.map { pixelsOf(item, it, materials) }

                assertThat(looks.distinct().size, "$item in $light").isEqualTo(looks.size)
            }
        }
    }

    /** The outline and the shape are what makes it the same sofa. */
    @Test
    fun of_everyColour_changesOnlyWhatIsPainted() {
        Furniture.entries.forEach { item ->
            item.colors.forEach { color ->
                val dye = Dye.of(item, color)

                assertThat(dye[Material.OUTLINE], "$item").isEqualTo(Material.OUTLINE)
                assertThat(dye['.'], "$item").isEqualTo('.')
            }
        }
    }

    /** The blanket is drawn once more over whoever lies in the bed. */
    @Test
    fun coverAt_bedInAnotherColour_hasItsBlanket() {
        val bed = PlacedFurniture(Furniture.Bed, column = 3, row = 8)
        val cabin = Cabin(YardBackdrop.BambooGrove, listOf(bed))
        val green = cabin.recolor(Furniture.Bed)

        val covers = listOf(cabin, green).map { room ->
            canvas().apply { draw(room.coverAt(checkNotNull(room.bedSpot))) }
        }

        val (blue, dyed) = covers.map { it.count('w') to it.count('g') }
        assertThat(blue.first).isNotEqualTo(0)
        assertThat(dyed).isEqualTo(0 to blue.first)
    }

    private fun pixelsOf(item: Furniture, color: ItemColor, materials: SceneMaterials) =
        canvas().apply {
            drawItem(PlacedFurniture(item, 20, 20), tick = 0, dye = Dye.of(item, color))
        }
            .toPixels(SceneTables(materials))
            .toList()

    private fun SceneCanvas.count(material: Char): Int =
        rows.sumOf { row -> columns.count { column -> this[column, row] == material } }

    private fun canvas() = SceneCanvas(columns = 0 until Cabin.COLUMNS, rows = -92..43)
}
