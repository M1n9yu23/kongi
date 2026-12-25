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

package com.debugyu.kongi.domain.house.model

import assertk.assertThat
import assertk.assertions.containsExactlyInAnyOrder
import assertk.assertions.containsNone
import assertk.assertions.isEqualTo
import assertk.assertions.isGreaterThanOrEqualTo
import org.junit.jupiter.api.Test

internal class HouseItemTest {

    @Test
    fun starters_areWhatTheFirstHouseIsMadeOfAndTheBareFence() {
        val inTheFirstHouse = with(House.Default) {
            cabin.furniture.map { it.item } + cabin.view + cabin.wallpaper + cabin.floor +
                yard.items.map { it.item } + yard.backdrop + yard.fence + yard.ground
        }.toSet<HouseItem>()

        assertThat(HouseItem.starters)
            .containsExactlyInAnyOrder(*(inTheFirstHouse + YardFence.None).toTypedArray())
    }

    @Test
    fun all_containsEveryConstantOnce() {
        val expected = Furniture.entries.size + YardItem.entries.size + YardBackdrop.entries.size +
            YardFence.entries.size + YardGround.entries.size +
            CabinWallpaper.entries.size + CabinFloor.entries.size

        assertThat(HouseItem.all.toSet().size).isEqualTo(expected)
        assertThat(HouseItem.all.size).isEqualTo(expected)
    }

    @Test
    fun price_ofEverythingElse_isWithinTwoWeeksOfFiveHabitsADay() {
        val bought = HouseItem.all - HouseItem.starters

        assertThat(bought).containsNone(*HouseItem.starters.toTypedArray())
        assertThat(bought.minOf { it.price }).isGreaterThanOrEqualTo(1)
        assertThat(TWO_WEEKS_OF_LEAVES).isGreaterThanOrEqualTo(bought.maxOf { it.price })
    }

    private companion object {
        const val TWO_WEEKS_OF_LEAVES = 14 * 5
    }
}
