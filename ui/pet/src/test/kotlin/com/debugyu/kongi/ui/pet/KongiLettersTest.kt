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
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isNotEmpty
import com.debugyu.kongi.core.pixelart.PixelGrid
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import org.junit.jupiter.api.Test

class KongiLettersTest {
    private val framesWithLetters = KongiStage.entries.flatMap { stage ->
        KongiFrames.of(stage, KongiMood.Asleep, onGrass = false).take(SLEEP_FRAMES) +
            checkNotNull(KongiActs.of(stage, KongiAct.Listen))
    }

    @Test
    fun outlined_everyStage_leavesNoLetterOpenToTheBackground() {
        framesWithLetters.forEach { frame ->
            val outlined = KongiLetters.Outlined.prepare(frame)

            assertThat(frame.openEdges()).isNotEmpty()
            assertThat(outlined.openEdges()).isEmpty()
        }
    }

    @Test
    fun outlined_everyStage_changesOnlyEmptyPixels() {
        framesWithLetters.forEach { frame ->
            val outlined = KongiLetters.Outlined.prepare(frame)

            frame.pixels().filter { (x, y) -> frame[x, y] != PixelGrid.TRANSPARENT }
                .forEach { (x, y) -> assertThat(outlined[x, y]).isEqualTo(frame[x, y]) }
        }
    }

    /** The sides of letters with nothing drawn beside them, also where the picture ends. */
    private fun PixelGrid.openEdges(): List<Pair<Int, Int>> =
        pixels().filter { (x, y) -> this[x, y] == 'W' }
            .flatMap { (x, y) -> listOf(x - 1 to y, x + 1 to y, x to y - 1, x to y + 1) }
            .filter { (x, y) ->
                x !in 0 until width || y !in 0 until height || this[x, y] == PixelGrid.TRANSPARENT
            }

    private fun PixelGrid.pixels(): List<Pair<Int, Int>> =
        (0 until height).flatMap { y -> (0 until width).map { x -> x to y } }

    private companion object {
        const val SLEEP_FRAMES = 3
    }
}
