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

import assertk.assertThat
import assertk.assertions.contains
import assertk.assertions.isEqualTo
import assertk.assertions.isIn
import assertk.assertions.isSameInstanceAs
import com.debugyu.kongi.core.pixelart.PixelGrid
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.domain.postcard.model.PostcardPlace
import com.debugyu.kongi.domain.postcard.model.Season
import com.debugyu.kongi.ui.pet.KongiPicture
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource

internal class SkyAboveTest {

    @ParameterizedTest
    @EnumSource(PostcardPlace::class)
    fun over_everySeason_leavesThePictureAsItIsBelowTheNewRows(place: PostcardPlace) {
        Season.entries.forEach { season ->
            val picture = sceneOf(place, season).draw(KongiStage.Little)

            val taller = SkyAbove.of(place, season).over(picture, ROWS)

            assertThat(taller.width).isEqualTo(picture.width)
            assertThat(taller.height).isEqualTo(picture.height + ROWS)
            for (y in 0 until picture.height) {
                assertThat(taller.row(y + ROWS)).isEqualTo(picture.row(y))
            }
        }
    }

    /** A hole in the sky would be a black dot on the wallpaper. */
    @ParameterizedTest
    @EnumSource(PostcardPlace::class)
    fun over_everySeason_leavesNoHoleInTheSky(place: PostcardPlace) {
        val known = (KongiPicture.colors.keys + PostcardColors.added.keys).toTypedArray()

        Season.entries.forEach { season ->
            val picture = sceneOf(place, season).draw(KongiStage.Little)
            val taller = SkyAbove.of(place, season).over(picture, ROWS)

            for (y in 0 until ROWS) {
                taller.row(y).toSet().forEach { assertThat(it).isIn(*known) }
            }
        }
    }

    @Test
    fun over_noRows_isTheSamePicture() {
        val picture = sceneOf(PostcardPlace.BambooGrove, Season.Spring).draw(KongiStage.Baby)

        assertThat(SkyAbove.of(PostcardPlace.BambooGrove, Season.Spring).over(picture, 0))
            .isSameInstanceAs(picture)
    }

    /** Where bamboo reaches the top edge, the row above it has the same stalks. */
    @Test
    fun over_bambooGrove_stalksGoOnAcrossTheEdge() {
        val summer = sceneOf(PostcardPlace.BambooGrove, Season.Summer).draw(KongiStage.Little)
        val taller = SkyAbove.of(PostcardPlace.BambooGrove, Season.Summer).over(summer, ROWS)

        listOf(1, 2, 16, 17).forEach { x ->
            assertThat(summer[x, 0]).isEqualTo(STALK)
            for (y in 0 until ROWS) assertThat(taller[x, y]).isEqualTo(STALK)
        }
    }

    @Test
    fun over_snowyVillage_itSnowsToTheTop() {
        val picture = sceneOf(PostcardPlace.SnowyVillage, Season.Winter).draw(KongiStage.Little)
        val taller = SkyAbove.of(PostcardPlace.SnowyVillage, Season.Winter).over(picture, ROWS)

        val top = (0 until ROWS / 3).joinToString("") { taller.row(it) }
        assertThat(top).contains(SNOW)
    }

    private fun PixelGrid.row(y: Int): String =
        (0 until width).joinToString("") { this[it, y].toString() }

    private companion object {
        /** What a tall phone adds. */
        const val ROWS = 75

        const val STALK = '2'
        const val SNOW = "n"
    }
}
