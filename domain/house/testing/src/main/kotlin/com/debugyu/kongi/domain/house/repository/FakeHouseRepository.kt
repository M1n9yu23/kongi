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

package com.debugyu.kongi.domain.house.repository

import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.EmptyOutcome
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.domain.house.model.Ambience
import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.house.model.House
import com.debugyu.kongi.domain.house.model.HouseItem
import com.debugyu.kongi.domain.house.model.ReceivedGift
import com.debugyu.kongi.domain.house.model.Snack
import com.debugyu.kongi.domain.house.model.Yard
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/**
 * An in-memory [HouseRepository] that follows the real contract, for tests.
 *
 * [house], [purchases] and [snacks] can be read and replaced directly to arrange a scene. Set
 * [writeFailure] to make every write fail with that error without changing anything, the way a
 * full disk would.
 */
class FakeHouseRepository(
    initialHouse: House = House.Default,
    initialPurchases: Map<HouseItem, Int> = emptyMap(),
) : HouseRepository {

    val house = MutableStateFlow(initialHouse)

    /** The leaves spent on each item the user has, 0 for a gift, without the starters. */
    val purchases = MutableStateFlow(initialPurchases)

    /** Every snack given, in order. */
    val snacks = MutableStateFlow(emptyList<Snack>())

    /** When not null, every write fails with this error and stores nothing. */
    var writeFailure: DataError.Local? = null

    override fun observeHouse(): Flow<House> = house

    override fun observeOwnedItems(): Flow<Set<HouseItem>> =
        purchases.map { HouseItem.starters + it.keys }.distinctUntilChanged()

    override fun observeSpentLeafCount(): Flow<Int> =
        combine(purchases, snacks) { _, _ -> spentLeaves }.distinctUntilChanged()

    override suspend fun saveCabin(cabin: Cabin): EmptyOutcome<DataError.Local> = write {
        house.update { it.copy(cabin = cabin) }
    }

    override suspend fun saveYard(yard: Yard): EmptyOutcome<DataError.Local> = write {
        house.update { it.copy(yard = yard) }
    }

    override suspend fun saveAmbience(ambience: Ambience): EmptyOutcome<DataError.Local> = write {
        house.update { it.copy(ambience = ambience) }
    }

    override suspend fun bringHome(
        item: HouseItem,
        earnedLeaves: Int,
    ): Outcome<Boolean, DataError.Local> = write {
        when {
            item in HouseItem.starters || item in purchases.value -> true

            earnedLeaves - spentLeaves < item.price -> false

            else -> {
                purchases.update { it + (item to item.price) }
                true
            }
        }
    }

    override suspend fun giveSnack(
        snack: Snack,
        earnedLeaves: Int,
    ): Outcome<Boolean, DataError.Local> = write {
        val isPaid = earnedLeaves - spentLeaves >= snack.price
        if (isPaid) snacks.update { it + snack }
        isPaid
    }

    override suspend fun receiveGift(item: HouseItem): Outcome<ReceivedGift, DataError.Local> =
        write {
            val spent = if (item in HouseItem.starters) 0 else purchases.value[item]
            if (spent != 0) purchases.update { it + (item to 0) }
            ReceivedGift(isNew = spent == null, returnedLeaves = spent ?: 0)
        }

    private val spentLeaves: Int
        get() = purchases.value.values.sum() + snacks.value.sumOf { it.price }

    private inline fun <T> write(block: () -> T): Outcome<T, DataError.Local> =
        writeFailure?.let { Outcome.Failure(it) } ?: Outcome.Success(block())
}
