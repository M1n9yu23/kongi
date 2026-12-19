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

package com.debugyu.kongi.ui.habit

import assertk.assertThat
import assertk.assertions.each
import assertk.assertions.hasSize
import assertk.assertions.isEqualTo
import assertk.assertions.isIn
import com.debugyu.kongi.core.pixelart.PixelGrid
import com.debugyu.kongi.domain.habit.model.HabitIcon
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource

internal class HabitIconArtTest {

    @ParameterizedTest
    @EnumSource(HabitIcon::class)
    fun of_everyIcon_isAGridOfTheIconSize(icon: HabitIcon) {
        val grid = HabitIconArt.of(icon)

        assertThat(grid.width).isEqualTo(HabitIconArt.SIZE)
        assertThat(grid.height).isEqualTo(HabitIconArt.SIZE)
    }

    @ParameterizedTest
    @EnumSource(HabitIcon::class)
    fun of_everyIcon_usesOnlySymbolsThatHaveAColor(icon: HabitIcon) {
        val known = (HabitIconArt.colors.keys + PixelGrid.TRANSPARENT).toTypedArray()

        assertThat(HabitIconArt.of(icon).symbols()).each { it.isIn(*known) }
    }

    @Test
    fun of_everyIcon_isDrawnDifferently() {
        val drawings = HabitIcon.entries.map { HabitIconArt.of(it).symbolsInOrder() }.toSet()

        assertThat(drawings).hasSize(HabitIcon.entries.size)
    }

    private fun PixelGrid.symbolsInOrder(): String = buildString {
        for (y in 0 until height) for (x in 0 until width) append(this@symbolsInOrder[x, y])
    }

    private fun PixelGrid.symbols(): Set<Char> = symbolsInOrder().toSet()
}
