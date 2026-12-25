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
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import org.junit.jupiter.api.Test

internal class YardTest {

    private val pond = PlacedYardItem(YardItem.Pond, column = 49, row = 31)
    private val deck = PlacedYardItem(YardItem.Deck, column = 3, row = 8)
    private val yard = Yard(
        backdrop = YardBackdrop.SummerSea,
        fence = YardFence.WoodenFence,
        ground = YardGround.Sand,
        items = listOf(pond, deck),
    )

    @Test
    fun get_itemInTheYardOrNot_returnsItsPlaceOrNull() {
        assertThat(yard[YardItem.Deck]).isEqualTo(deck)
        assertThat(yard[YardItem.Swing]).isNull()
    }

    @Test
    fun put_newItem_addsItAndKeepsTheRest() {
        val swing = PlacedYardItem(YardItem.Swing, column = 9, row = 30)

        val after = yard.put(swing)

        assertThat(after.items).containsExactly(pond, deck, swing)
        assertThat(after.copy(items = yard.items)).isEqualTo(yard)
    }

    /** Items that stand equally close are painted in this order. */
    @Test
    fun put_itemAlreadyThere_movesItAndPutsItLast() {
        val moved = pond.copy(column = 21)

        assertThat(yard.put(moved).items).containsExactly(deck, moved)
    }

    @Test
    fun putAway_item_leavesTheOthers() {
        assertThat(yard.putAway(YardItem.Pond).items).containsExactly(deck)
        assertThat(yard.putAway(YardItem.Swing)).isEqualTo(yard)
    }

    @Test
    fun flip_item_mirrorsOnlyThatOneAndTwiceIsNothing() {
        val flipped = yard.flip(YardItem.Pond)

        assertThat(flipped.items).containsExactly(pond.copy(flipped = true), deck)
        assertThat(flipped.flip(YardItem.Pond)).isEqualTo(yard)
    }
}
