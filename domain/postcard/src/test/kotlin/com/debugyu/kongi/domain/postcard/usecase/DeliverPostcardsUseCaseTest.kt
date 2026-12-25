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

package com.debugyu.kongi.domain.postcard.usecase

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.containsOnly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.FakeAppClock
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.domain.habit.repository.FakeHabitRepository
import com.debugyu.kongi.domain.house.model.YardBackdrop
import com.debugyu.kongi.domain.house.repository.FakeHouseRepository
import com.debugyu.kongi.domain.pet.repository.FakePetRepository
import com.debugyu.kongi.domain.postcard.model.LAST_WEEK
import com.debugyu.kongi.domain.postcard.model.PostcardPlace
import com.debugyu.kongi.domain.postcard.model.filled
import com.debugyu.kongi.domain.postcard.model.habit
import com.debugyu.kongi.domain.postcard.repository.FakePostcardRepository
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import java.time.DayOfWeek
import java.time.Duration
import java.time.Instant
import java.time.ZoneId

internal class DeliverPostcardsUseCaseTest {

    private val book = habit()
    private val habits = FakeHabitRepository(listOf(book), filled(book))
    private val houses = FakeHouseRepository()
    private val postcards = FakePostcardRepository()

    // 2026-12-21 00:30 in Seoul, still Sunday the 20th in UTC.
    private val clock = FakeAppClock(Instant.parse("2026-12-20T15:30:00Z"), ZoneId.of("Asia/Seoul"))
    private val deliver =
        DeliverPostcardsUseCase(habits, FakePetRepository(), houses, postcards, clock)

    private suspend fun deliver() = deliver(DayOfWeek.MONDAY)

    @Test
    fun invoke_noHabits_bringsNothing() = runTest {
        habits.habits.value = emptyList()

        assertThat(deliver()).isEqualTo(Outcome.Success(Unit))
        assertThat(postcards.postcards.value).isEmpty()
    }

    @Test
    fun invoke_weekEndedInTheDevicesZone_bringsItsPostcard() = runTest {
        clock.instant -= Duration.ofHours(1)
        deliver()
        assertThat(postcards.postcards.value).isEmpty()

        clock.instant += Duration.ofHours(1)
        deliver()
        assertThat(postcards.postcards.value.map { it.firstDay }).containsExactly(LAST_WEEK)
    }

    @Test
    fun invoke_firstTimeFromThere_opensTheBackdrop() = runTest {
        deliver()

        val postcard = postcards.postcards.value.single()
        assertThat(postcard.place).isEqualTo(PostcardPlace.SnowyVillage)
        assertThat(postcard.opensBackdrop).isEqualTo(true)
        assertThat(postcard.returnedLeaves).isEqualTo(0)
        assertThat(houses.purchases.value).containsOnly(YardBackdrop.SnowyVillage to 0)
    }

    @Test
    fun invoke_backdropPaidForBefore_returnsWhatItCostThen() = runTest {
        houses.purchases.value = mapOf(YardBackdrop.SnowyVillage to 45)

        deliver()

        val postcard = postcards.postcards.value.single()
        assertThat(postcard.opensBackdrop).isEqualTo(false)
        assertThat(postcard.returnedLeaves).isEqualTo(45)
        assertThat(houses.purchases.value).containsOnly(YardBackdrop.SnowyVillage to 0)
    }

    @Test
    fun invoke_twice_changesNothingTheSecondTime() = runTest {
        houses.purchases.value = mapOf(YardBackdrop.SnowyVillage to 60)
        deliver()
        val first = postcards.postcards.value

        habits.checkIns.value = filled(book, days = 1)
        deliver()

        assertThat(postcards.postcards.value).isEqualTo(first)
    }

    @Test
    fun invoke_storageFull_reportsItAndBringsThemNextTime() = runTest {
        postcards.writeFailure = DataError.Local.DISK_FULL
        assertThat(deliver()).isEqualTo(Outcome.Failure(DataError.Local.DISK_FULL))

        postcards.writeFailure = null
        assertThat(deliver()).isEqualTo(Outcome.Success(Unit))
        assertThat(postcards.postcards.value.map { it.firstDay }).containsExactly(LAST_WEEK)
    }

    @Test
    fun invoke_backdropCannotBeStored_keepsThePostcardBack() = runTest {
        houses.writeFailure = DataError.Local.UNKNOWN

        assertThat(deliver()).isEqualTo(Outcome.Failure(DataError.Local.UNKNOWN))
        assertThat(postcards.postcards.value).isEmpty()
    }
}
