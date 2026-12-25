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
import assertk.assertions.each
import assertk.assertions.isBetween
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isIn
import assertk.assertions.isNotEqualTo
import assertk.assertions.isNull
import com.debugyu.kongi.core.pixelart.PixelGrid
import com.debugyu.kongi.domain.pet.model.KongiStage
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource

internal class KongiActsTest {

    /** Fails as well for a thing that either picture would cut at an edge. */
    @ParameterizedTest
    @EnumSource(KongiStage::class)
    fun of_everyActAtEveryStage_fitsTheCanvasInKnownColours(stage: KongiStage) {
        val known = (KongiActArt.colors.keys + PixelGrid.TRANSPARENT).toTypedArray()

        everyAct { act ->
            picturesOf(stage, act).forEach { picture ->
                assertThat(picture.width, name = act.name).isEqualTo(KongiActs.CANVAS_WIDTH)
                assertThat(picture.height, name = act.name).isEqualTo(KongiActs.CANVAS_HEIGHT)
                assertThat(picture.symbols().toSet(), name = act.name).each { it.isIn(*known) }
            }
        }
    }

    /** Kongi may grow in the middle of an act, which then carries on with the same frames. */
    @ParameterizedTest
    @EnumSource(KongiStage::class)
    fun of_everyStage_hasTwoPicturesOfWhatMovesAndOneOfTheRest(stage: KongiStage) {
        val moving =
            setOf(KongiAct.Exercise, KongiAct.Sweep, KongiAct.Listen, KongiAct.BrushTeeth)

        everyAct { act ->
            val pictures = picturesOf(stage, act)
            assertThat(pictures.size, name = act.name).isEqualTo(if (act in moving) 2 else 1)
            pictures.zipWithNext().forEach { (first, second) ->
                assertThat(second.symbols(), name = act.name).isNotEqualTo(first.symbols())
            }
        }
    }

    /** An act that looked the same at two stages would have been drawn for only one of them. */
    @Test
    fun of_everyStage_hasItsOwnPictures() {
        everyAct { act ->
            val looks = KongiStage.entries.map { picturesOf(it, act).first().symbols() }

            assertThat(looks.distinct().size, name = act.name).isEqualTo(KongiStage.entries.size)
        }
    }

    @ParameterizedTest
    @EnumSource(KongiStage::class)
    fun of_sleep_isLeftToTheSleepingKongi(stage: KongiStage) {
        assertThat(KongiActs.of(stage, KongiAct.Sleep)).isNull()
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
        everyAct { act ->
            val animation = KongiActs.animationOf(act)
            val framesPerPicture = animation.framesPerSecond * PICTURE_MILLIS / MILLIS_PER_SECOND
            val pictures = animation.frames.chunked(framesPerPicture)

            val inTurn = List(pictures.size) { it % picturesOf(KongiStage.Little, act).size }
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

    private fun everyAct(check: (KongiAct) -> Unit) =
        (KongiAct.entries - KongiAct.Sleep).forEach(check)

    private fun picturesOf(stage: KongiStage, act: KongiAct): List<PixelGrid> =
        checkNotNull(KongiActs.of(stage, act)) { "$stage has no pictures of $act" }

    private fun PixelGrid.symbols(): List<Char> =
        (0 until height).flatMap { y -> (0 until width).map { x -> this[x, y] } }

    private companion object {
        const val PICTURE_MILLIS = 350
        const val MILLIS_PER_SECOND = 1_000
    }
}
