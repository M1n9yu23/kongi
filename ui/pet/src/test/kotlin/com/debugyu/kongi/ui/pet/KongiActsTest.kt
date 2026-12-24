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

import assertk.assertThat
import assertk.assertions.containsOnly
import assertk.assertions.each
import assertk.assertions.isBetween
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isIn
import assertk.assertions.isNotEqualTo
import assertk.assertions.isNotNull
import assertk.assertions.isNull
import assertk.assertions.isTrue
import com.debugyu.kongi.core.pixelart.PixelGrid
import com.debugyu.kongi.domain.pet.model.KongiStage
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource

internal class KongiActsTest {

    /** Fails as well for a thing that either picture would cut at an edge. */
    @ParameterizedTest
    @EnumSource(KongiAct::class, names = ["Sleep"], mode = EnumSource.Mode.EXCLUDE)
    fun of_little_fitsTheCanvasInKnownColours(act: KongiAct) {
        val known = (KongiActArt.colors.keys + PixelGrid.TRANSPARENT).toTypedArray()

        val pictures = KongiActs.of(KongiStage.Little, act)

        assertThat(pictures).isNotNull()
        pictures.orEmpty().forEach { picture ->
            assertThat(picture.width).isEqualTo(KongiActs.CANVAS_WIDTH)
            assertThat(picture.height).isEqualTo(KongiActs.CANVAS_HEIGHT)
            assertThat(picture.symbols().toSet()).each { it.isIn(*known) }
        }
    }

    @Test
    fun of_actWithSomethingMoving_hasTwoDifferentPictures() {
        val pictures = KongiAct.entries.associateWith { KongiActs.of(KongiStage.Little, it) }

        val moving = pictures.filterValues { it?.size == 2 }
        assertThat(moving.keys).containsOnly(
            KongiAct.Exercise,
            KongiAct.Sweep,
            KongiAct.Listen,
            KongiAct.BrushTeeth,
        )
        moving.values.filterNotNull().forEach { (first, second) ->
            assertThat(second.symbols()).isNotEqualTo(first.symbols())
        }
    }

    /** What a stage has no pictures of must never be asked of it, and the other way round. */
    @ParameterizedTest
    @EnumSource(KongiStage::class)
    fun canDo_everyStage_isWhatItHasPicturesOfAndSleep(stage: KongiStage) {
        val drawn = KongiAct.entries.filter { KongiActs.of(stage, it) != null }

        assertThat(KongiAct.entries.filter { KongiActs.canDo(stage, it) })
            .isEqualTo(drawn + KongiAct.Sleep)
    }

    @Test
    fun of_sleep_isLeftToTheSleepingKongi() {
        assertThat(KongiActs.of(KongiStage.Little, KongiAct.Sleep)).isNull()
        assertThat(KongiActs.canDo(KongiStage.Little, KongiAct.Sleep)).isTrue()
    }

    @ParameterizedTest
    @EnumSource(KongiAct::class)
    fun animationOf_everyAct_isOverInAboutFourSeconds(act: KongiAct) {
        val animation = KongiActs.animationOf(act)

        assertThat(animation.repeats).isFalse()
        assertThat(animation.durationMillis).isBetween(3_500L, 4_500L)
    }

    @Test
    fun animationOf_actWithSomethingMoving_changesThePictureEvery350Millis() {
        val drawn = KongiAct.entries.filter { KongiActs.of(KongiStage.Little, it) != null }

        drawn.forEach { act ->
            val animation = KongiActs.animationOf(act)
            val framesPerPicture = animation.framesPerSecond * PICTURE_MILLIS / MILLIS_PER_SECOND
            val pictures = animation.frames.chunked(framesPerPicture)

            val inTurn = List(pictures.size) { it % KongiActs.of(KongiStage.Little, act)!!.size }
            assertThat(pictures.map { it.distinct() }, name = act.name)
                .isEqualTo(inTurn.map { listOf(it) })
        }
    }

    /** The night's sleep then carries on from where the act ends. */
    @Test
    fun animationOf_sleep_endsWhereTheIdleLoopStartsOver() {
        val loop = KongiFrames.AsleepAtHome.frames

        assertThat(KongiActs.animationOf(KongiAct.Sleep).frames.takeLast(loop.size)).isEqualTo(loop)
    }

    private fun PixelGrid.symbols(): List<Char> =
        (0 until height).flatMap { y -> (0 until width).map { x -> this[x, y] } }

    private companion object {
        const val PICTURE_MILLIS = 350
        const val MILLIS_PER_SECOND = 1_000
    }
}
