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
import assertk.assertions.hasSize
import assertk.assertions.isEqualTo
import assertk.assertions.isIn
import assertk.assertions.isLessThan
import assertk.assertions.isNotEqualTo
import assertk.assertions.isTrue
import com.debugyu.kongi.core.pixelart.PixelGrid
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource

internal class KongiFramesTest {

    @Test
    fun of_everyStageAndMood_givesCountFramesOfTheCanvasSize() {
        everyLook { frames ->
            assertThat(frames).hasSize(KongiFrames.COUNT)
            frames.forEach { frame ->
                assertThat(frame.width).isEqualTo(KongiArt.CANVAS_WIDTH)
                assertThat(frame.height).isEqualTo(KongiArt.CANVAS_HEIGHT)
            }
        }
    }

    @Test
    fun of_everyStageAndMood_usesOnlySymbolsThatHaveAColor() {
        val known = (KongiArt.colors.keys + PixelGrid.TRANSPARENT).toTypedArray()
        everyLook { frames ->
            frames.forEach { frame -> assertThat(frame.symbols()).each { it.isIn(*known) } }
        }
    }

    @ParameterizedTest
    @EnumSource(KongiStage::class)
    fun of_withoutGrass_isTheSamePictureAboveTheGrass(stage: KongiStage) {
        KongiMood.entries.forEach { mood ->
            val onGrass = KongiFrames.of(stage, mood).map { it.rows().take(KongiArt.Grass.top) }
            val bare = KongiFrames.of(stage, mood, onGrass = false).map { it.rows() }

            assertThat(bare.map { it.dropLast(1) }).isEqualTo(onGrass)
        }
    }

    @ParameterizedTest
    @EnumSource(KongiMood::class)
    fun of_laterStage_standsTaller(mood: KongiMood) {
        val tops = KongiStage.entries.map { stage ->
            val rest = KongiFrames.of(stage, mood)[KongiFrames.REST]
            rest.rows().indexOfFirst { row -> row.any { it != PixelGrid.TRANSPARENT } }
        }

        tops.zipWithNext().forEach { (younger, older) -> assertThat(older).isLessThan(younger) }
    }

    /** Only the shading, low on the right, may differ between the two halves. */
    @ParameterizedTest
    @EnumSource(KongiStage::class)
    fun of_framesWithoutEffects_haveAMirrorSymmetricOutline(stage: KongiStage) {
        listOf(KongiMood.Cheerful, KongiMood.Calm, KongiMood.Gloomy).forEach { mood ->
            val frames = KongiFrames.of(stage, mood)
            listOf(KongiFrames.REST, KongiFrames.BREATH, KongiFrames.ACCENT, KongiFrames.HOP)
                .forEach { index ->
                    val outline = frames[index].rows().map { row ->
                        row.map { it != PixelGrid.TRANSPARENT }
                    }
                    assertThat(outline.map { it.reversed() }).isEqualTo(outline)
                }
        }
    }

    /** The grass is drawn over the bottom of the body, so a mouth reaching it would be cut. */
    @Test
    fun art_everyMoodsMouthAtRest_endsAboveTheGrass() {
        val stages = with(KongiArt) { listOf(Newborn, Baby, Little, Young, Grown) }
        val mouths = with(KongiArt) { listOf(MouthGrin, MouthSmile, MouthFlat, MouthFrown) }
        stages.forEach { stage ->
            mouths.forEach { mouth ->
                val lastRow = mouth.rows().indexOfLast { row ->
                    row.any { it != PixelGrid.TRANSPARENT }
                }
                assertThat(stage.noseRow + lastRow).isLessThan(KongiArt.Grass.top)
            }
        }
    }

    @ParameterizedTest
    @EnumSource(KongiStage::class)
    fun of_hop_liftsTheBodyOffTheGrass(stage: KongiStage) {
        val frames = KongiFrames.of(stage, KongiMood.Calm)

        assertThat(frames[KongiFrames.REST][MIDDLE_COLUMN, ABOVE_GRASS])
            .isNotEqualTo(PixelGrid.TRANSPARENT)
        assertThat(frames[KongiFrames.HOP][MIDDLE_COLUMN, ABOVE_GRASS])
            .isEqualTo(PixelGrid.TRANSPARENT)
    }

    @ParameterizedTest
    @EnumSource(KongiMood::class)
    fun idle_everyMood_loopsOverValidFrames(mood: KongiMood) {
        val idle = KongiFrames.idle(mood)

        assertThat(idle.repeats).isTrue()
        assertThat(idle.frames).each { it.isLessThan(KongiFrames.COUNT) }
        assertThat(idle.frames.first()).isEqualTo(KongiFrames.REST)
    }

    @Test
    fun feeding_takesSevenTenthsOfASecondAndEndsAtRest() {
        val feeding = KongiFrames.Feeding

        assertThat(feeding.durationMillis).isEqualTo(FEEDING_MILLIS)
        assertThat(feeding.frames.last()).isEqualTo(KongiFrames.REST)
        assertThat(feeding.frames.toSet()).containsOnly(
            KongiFrames.LEAF_HIGH,
            KongiFrames.LEAF_LOW,
            KongiFrames.MUNCH,
            KongiFrames.HOP,
            KongiFrames.BREATH,
            KongiFrames.REST,
        )
    }

    /** A light that leaves a gap in the patch looks like an open eye with a glint. */
    @ParameterizedTest
    @EnumSource(KongiStage::class)
    fun art_closedEyes_areOneLineAcrossTheWholePatch(stage: KongiStage) {
        val closed = KongiFrames.artOf(stage).eyes[EyeShape.Closed].rows()
        val patch = (0 until KongiArt.CANVAS_WIDTH).filter { column ->
            closed.any { it[column] != PixelGrid.TRANSPARENT }
        }

        assertThat(
            patch.map { column ->
                closed.count { it[column] == 'n' }
            },
        ).each { it.isEqualTo(1) }
    }

    @ParameterizedTest
    @EnumSource(KongiStage::class)
    fun inBed_everyStage_hasItsNoseOnTheSameRow(stage: KongiStage) {
        val frames = KongiFrames.inBed(stage)

        val noses = listOf(KongiFrames.REST, KongiFrames.BREATH).map { index ->
            // The nose is the first ink in the middle of the face below the eyes.
            frames[index].rows().withIndex().first { (y, row) ->
                y > EYES_ROW && row.substring(NOSE_COLUMNS) == "oo"
            }.index
        }

        assertThat(noses).isEqualTo(IN_BED_NOSE_ROWS)
    }

    /** With animations turned off, only the first frame of the loop is ever seen. */
    @Test
    fun asleepAtHome_startsWithBothLettersAndHasTheFramesOfTheIdleLoop() {
        assertThat(KongiFrames.AsleepAtHome.frames.first()).isEqualTo(KongiFrames.BREATH)
        assertThat(KongiFrames.AsleepAtHome.frames.sorted())
            .isEqualTo(KongiFrames.AsleepIdle.frames.sorted())
    }

    private fun everyLook(check: (List<PixelGrid>) -> Unit) {
        KongiStage.entries.forEach { stage ->
            KongiMood.entries.forEach { mood -> check(KongiFrames.of(stage, mood)) }
        }
    }

    private fun PixelGrid.rows(): List<String> =
        (0 until height).map { y -> (0 until width).map { x -> this[x, y] }.joinToString("") }

    private fun PixelGrid.symbols(): Set<Char> = rows().flatMap { it.toList() }.toSet()

    private companion object {
        /** The row just above the grass, which every stage's body reaches at rest. */
        const val ABOVE_GRASS = 37
        const val MIDDLE_COLUMN = 20
        const val FEEDING_MILLIS = 700L
        val NOSE_COLUMNS = 19..20
        const val EYES_ROW = 24

        /** At rest and breathing out, for every stage as for the one the bed was drawn for. */
        val IN_BED_NOSE_ROWS = listOf(28, 29)
    }
}
