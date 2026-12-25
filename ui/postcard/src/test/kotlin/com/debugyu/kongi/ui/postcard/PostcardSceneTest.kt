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

package com.debugyu.kongi.ui.postcard

import assertk.all
import assertk.assertThat
import assertk.assertions.containsNone
import assertk.assertions.each
import assertk.assertions.hasSize
import assertk.assertions.isBetween
import assertk.assertions.isEqualTo
import assertk.assertions.isIn
import assertk.assertions.isNotEqualTo
import com.debugyu.kongi.core.pixelart.PixelGrid
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.domain.postcard.model.PostcardPlace
import com.debugyu.kongi.domain.postcard.model.Season
import com.debugyu.kongi.ui.pet.KongiPicture
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource

internal class PostcardSceneTest {

    @Test
    fun sceneOf_everyPlaceAndSeason_isAPictureOfItsOwn() {
        val near = PostcardPlace.entries.filter { it.season == null }
        val far = PostcardPlace.entries - near.toSet()

        val nearScenes = near.flatMap { place -> Season.entries.map { sceneOf(place, it) } }
        val farScenes = far.flatMap { place -> Season.entries.map { sceneOf(place, it) } }

        assertThat(nearScenes.toSet()).hasSize(near.size * Season.entries.size)
        assertThat(farScenes.toSet()).hasSize(far.size)
    }

    @ParameterizedTest
    @EnumSource(KongiStage::class)
    fun draw_everyScene_isFullOfKnownColours(stage: KongiStage) {
        val known = (KongiPicture.colors.keys + PostcardColors.added.keys).toTypedArray()

        everyScene { scene ->
            val picture = scene.draw(stage)

            assertThat(picture.width).isEqualTo(PostcardScene.WIDTH)
            assertThat(picture.height).isEqualTo(PostcardScene.HEIGHT)
            assertThat(picture.symbols()).each { it.isIn(*known) }
        }
    }

    /** Pixels past an edge are dropped without a word, so Kongi would lose an ear or a scarf end. */
    @ParameterizedTest
    @EnumSource(KongiStage::class)
    fun draw_everyScene_keepsKongiInsideThePicture(stage: KongiStage) {
        everyScene { scene ->
            val left = scene.column - KongiPicture.MIDDLE_COLUMN
            val top = scene.row - KongiPicture.SEAT_ROW
            val kongi = KongiPicture.of(stage, scene.mood)
            assertThat(kongi).liesInside(left, top)

            scene.outfit?.garmentFor(stage)?.let {
                assertThat(it.grid).liesInside(left + it.left, top + it.top)
            }
        }
    }

    /** A picture is made taller by repeating its top left pixel, so that pixel has to be sky. */
    @Test
    fun draw_everyScene_hasNothingButSkyInTheTopCorners() {
        everyScene { scene ->
            val picture = scene.draw(KongiStage.Grown)

            assertThat(picture[0, 0]).all {
                isEqualTo(picture[PostcardScene.WIDTH - 1, 0])
                isIn(*SKIES)
            }
        }
    }

    @ParameterizedTest
    @EnumSource(Outfit::class)
    fun garmentFor_laterStage_isAnotherGarment(outfit: Outfit) {
        assertThat(KongiStage.entries.map(outfit::garmentFor).toSet())
            .hasSize(KongiStage.entries.size)
    }

    @Test
    fun draw_withAnOutfit_coversPartOfKongi() {
        val scene = FarPlaceScenes.SummerSea
        val bare = PostcardScene(scene.column, scene.row, scene.mood, art = BLANK)
        val dressed = PostcardScene(scene.column, scene.row, scene.mood, scene.outfit, BLANK)

        assertThat(dressed.draw(KongiStage.Little).symbols())
            .isNotEqualTo(bare.draw(KongiStage.Little).symbols())
    }

    /** Two meanings for one symbol would recolour Kongi in every picture. */
    @Test
    fun added_neverRedefinesAColourOfKongi() {
        assertThat(PostcardColors.added.keys)
            .containsNone(*KongiPicture.colors.keys.toTypedArray())
    }

    private fun everyScene(check: (PostcardScene) -> Unit) = PostcardPlace.entries
        .flatMap { place -> Season.entries.map { sceneOf(place, it) } }
        .distinct()
        .forEach(check)

    private fun PixelGrid.symbols(): List<Char> =
        (0 until height).flatMap { y -> (0 until width).map { x -> this[x, y] } }

    private fun assertk.Assert<PixelGrid>.liesInside(left: Int, top: Int) = given { grid ->
        for (y in 0 until grid.height) {
            for (x in 0 until grid.width) {
                if (grid[x, y] == PixelGrid.TRANSPARENT) continue
                assertThat(left + x).isBetween(0, PostcardScene.WIDTH - 1)
                assertThat(top + y).isBetween(0, PostcardScene.HEIGHT - 1)
            }
        }
    }

    private companion object {
        /** Day, dawn, rain, sunset and night. */
        val SKIES = arrayOf('c', 'S', 'K', 'V', '0')

        val BLANK = List(PostcardScene.HEIGHT) { "c".repeat(PostcardScene.WIDTH) }
            .joinToString("\n")
    }
}
