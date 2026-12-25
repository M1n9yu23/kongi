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

/**
 * Owns Kongi's house: how it is arranged, what the user has for it and the bamboo leaves spent on
 * that and on snacks.
 *
 * The leaves the user has earned are not stored here. The habit domain counts them, and what is
 * left is the difference. Earned leaves are never taken back, so a purchase allowed once can never
 * turn out to be too expensive later.
 *
 * The device's database is the source of truth: every write lands there before the call returns,
 * and every flow re-emits after a write that changes what it shows.
 */
interface HouseRepository {

    /**
     * Emits the house as last saved. A part that was never saved is as in [House.Default], and
     * a stored thing this version of the app does not know is left out.
     */
    fun observeHouse(): Flow<House>

    /** Emits everything the user has, [HouseItem.starters] included. */
    fun observeOwnedItems(): Flow<Set<HouseItem>>

    /** Emits the bamboo leaves spent so far, over everything the user has and every snack given. */
    fun observeSpentLeafCount(): Flow<Int>

    /** Replaces the whole cabin in one write, so a house is never saved halfway. */
    suspend fun saveCabin(cabin: Cabin): EmptyOutcome<DataError.Local>

    /** Replaces the whole yard in one write. */
    suspend fun saveYard(yard: Yard): EmptyOutcome<DataError.Local>

    suspend fun saveAmbience(ambience: Ambience): EmptyOutcome<DataError.Local>

    /**
     * Spends the [HouseItem.price] of [item] and adds it to what the user has, given that the user
     * has earned [earnedLeaves] in total. Returns whether the user has the item now: false, with
     * nothing stored, when too few leaves are left. An item the user already has costs nothing.
     *
     * Counting the leaves spent so far and spending more happen in one transaction, so two quick
     * taps cannot spend the same leaves twice.
     */
    suspend fun bringHome(item: HouseItem, earnedLeaves: Int): Outcome<Boolean, DataError.Local>

    /**
     * Spends the [Snack.price] of [snack], given that the user has earned [earnedLeaves] in total.
     * Returns whether there were enough leaves left; if not, nothing is stored. Every call pays for
     * one more snack. Counts and spends in one transaction, as [bringHome] does.
     */
    suspend fun giveSnack(snack: Snack, earnedLeaves: Int): Outcome<Boolean, DataError.Local>

    /**
     * Gives [item] to the user for free. The leaves the user had paid for it are no longer spent.
     * Giving an item again changes nothing.
     */
    suspend fun receiveGift(item: HouseItem): Outcome<ReceivedGift, DataError.Local>
}
