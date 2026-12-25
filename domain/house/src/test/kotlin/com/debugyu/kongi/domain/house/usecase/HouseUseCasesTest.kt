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

package com.debugyu.kongi.domain.house.usecase

import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.contains
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.domain.habit.model.CheckIn
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.habit.repository.FakeHabitRepository
import com.debugyu.kongi.domain.habit.repository.HabitRepository
import com.debugyu.kongi.domain.house.error.HouseError
import com.debugyu.kongi.domain.house.model.Ambience
import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.house.model.EffectStrength
import com.debugyu.kongi.domain.house.model.Furniture
import com.debugyu.kongi.domain.house.model.House
import com.debugyu.kongi.domain.house.model.HouseEffect
import com.debugyu.kongi.domain.house.model.HouseItem
import com.debugyu.kongi.domain.house.model.Snack
import com.debugyu.kongi.domain.house.model.Yard
import com.debugyu.kongi.domain.house.model.YardItem
import com.debugyu.kongi.domain.house.repository.FakeHouseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import java.io.IOException
import java.time.LocalDate

internal class HouseUseCasesTest {

    private val habits = FakeHabitRepository()
    private val houses = FakeHouseRepository()
    private val observeBalance = ObserveLeafBalanceUseCase(habits, houses)
    private val bringHome = BringHomeItemUseCase(habits, houses)
    private val giveSnack = GiveSnackUseCase(habits, houses)

    @Test
    fun balance_nothingSpent_isEveryLeafEarned() = runTest {
        earn(leaves = 12)

        assertThat(observeBalance().first()).isEqualTo(12)
    }

    @Test
    fun balance_itemBroughtHome_dropsByItsPrice() = runTest {
        earn(leaves = 45)

        observeBalance().test {
            assertThat(awaitItem()).isEqualTo(45)

            bringHome(Furniture.Sofa)

            assertThat(awaitItem()).isEqualTo(5)
        }
    }

    @Test
    fun balance_moreSpentThanEarned_staysAtZero() = runTest {
        earn(leaves = 40)
        houses.purchases.value = mapOf(Furniture.Sofa to 40, Furniture.Desk to 50)

        assertThat(observeBalance().first()).isEqualTo(0)
    }

    @Test
    fun bringHome_exactlyEnoughLeaves_addsTheItem() = runTest {
        earn(leaves = Furniture.Sofa.price)

        val outcome = bringHome(Furniture.Sofa)

        assertThat(outcome).isEqualTo(Outcome.Success(Unit))
        assertThat(ObserveOwnedItemsUseCase(houses)().first()).contains(Furniture.Sofa)
    }

    @Test
    fun bringHome_oneLeafShort_failsAndSpendsNothing() = runTest {
        earn(leaves = Furniture.Sofa.price - 1)

        val outcome = bringHome(Furniture.Sofa)

        assertThat(outcome).isEqualTo(Outcome.Failure(HouseError.NOT_ENOUGH_LEAVES))
        assertThat(houses.purchases.value).isEmpty()
    }

    @Test
    fun bringHome_starterWithoutAnyLeaves_succeedsForFree() = runTest {
        assertThat(bringHome(Furniture.Bed)).isEqualTo(Outcome.Success(Unit))
        assertThat(houses.purchases.value).isEmpty()
    }

    @Test
    fun bringHome_storageFails_reportsWhatTheUserCanActOn() = runTest {
        earn(leaves = 100)

        houses.writeFailure = DataError.Local.DISK_FULL
        assertThat(bringHome(YardItem.Swing)).isEqualTo(Outcome.Failure(HouseError.DISK_FULL))

        houses.writeFailure = DataError.Local.UNKNOWN
        assertThat(bringHome(YardItem.Swing)).isEqualTo(Outcome.Failure(HouseError.STORAGE))
    }

    /** Whoever pays may outlive the screen, where nothing would catch the exception. */
    @Test
    fun bringHome_leavesCannotBeRead_failsAndSpendsNothing() = runTest {
        val broken = object : HabitRepository by habits {
            override fun observeEarnedLeafCount(): Flow<Int> = flow { throw IOException() }
        }

        val outcome = BringHomeItemUseCase(broken, houses)(Furniture.Sofa)

        assertThat(outcome).isEqualTo(Outcome.Failure(HouseError.STORAGE))
        assertThat(houses.purchases.value).isEmpty()
    }

    /** A snack is eaten, so the next one of the same kind costs as much again. */
    @Test
    fun giveSnack_twice_spendsItsPriceEachTime() = runTest {
        earn(leaves = 45)
        bringHome(Furniture.Sofa)

        observeBalance().test {
            assertThat(awaitItem()).isEqualTo(5)

            assertThat(giveSnack(Snack.BambooShoot)).isEqualTo(Outcome.Success(Unit))
            assertThat(awaitItem()).isEqualTo(3)

            assertThat(giveSnack(Snack.BambooShoot)).isEqualTo(Outcome.Success(Unit))
            assertThat(awaitItem()).isEqualTo(1)
        }
        assertThat(houses.snacks.value).isEqualTo(List(2) { Snack.BambooShoot })
    }

    @Test
    fun giveSnack_oneLeafShortOrStorageFull_failsAndSpendsNothing() = runTest {
        earn(leaves = Snack.IcePop.price - 1)
        assertThat(giveSnack(Snack.IcePop))
            .isEqualTo(Outcome.Failure(HouseError.NOT_ENOUGH_LEAVES))

        earn(leaves = 100)
        houses.writeFailure = DataError.Local.DISK_FULL
        assertThat(giveSnack(Snack.IcePop)).isEqualTo(Outcome.Failure(HouseError.DISK_FULL))

        assertThat(houses.snacks.value).isEmpty()
    }

    @Test
    fun owned_atFirst_isTheStarters() = runTest {
        assertThat(ObserveOwnedItemsUseCase(houses)().first()).isEqualTo(HouseItem.starters)
    }

    @Test
    fun save_eachPart_changesOnlyThatPart() = runTest {
        val cabin = Cabin.Default.copy(furniture = emptyList())
        val yard = Yard.Default.copy(items = emptyList())
        val ambience = Ambience(setOf(HouseEffect.Rain), EffectStrength.Strong)

        SaveCabinUseCase(houses)(cabin)
        assertThat(ObserveHouseUseCase(houses)().first())
            .isEqualTo(House.Default.copy(cabin = cabin))

        SaveYardUseCase(houses)(yard)
        SaveAmbienceUseCase(houses)(ambience)
        assertThat(ObserveHouseUseCase(houses)().first()).isEqualTo(House(cabin, yard, ambience))
    }

    @Test
    fun save_diskFull_failsAndKeepsTheHouse() = runTest {
        houses.writeFailure = DataError.Local.DISK_FULL
        val full = Outcome.Failure(HouseError.DISK_FULL)

        assertThat(SaveCabinUseCase(houses)(Cabin.Default.copy(furniture = emptyList())))
            .isEqualTo(full)
        assertThat(SaveYardUseCase(houses)(Yard.Default.copy(items = emptyList()))).isEqualTo(full)
        assertThat(SaveAmbienceUseCase(houses)(Ambience.Default)).isEqualTo(full)
        assertThat(houses.house.value).isEqualTo(House.Default)
    }

    /** Fills one habit on [leaves] days in a row. */
    private fun earn(leaves: Int) {
        habits.checkIns.value = List(leaves) { day ->
            CheckIn(HabitId(1), FIRST_DAY.plusDays(day.toLong()), count = 1, target = 1)
        }
    }

    private companion object {
        val FIRST_DAY: LocalDate = LocalDate.of(2026, 9, 1)
    }
}
