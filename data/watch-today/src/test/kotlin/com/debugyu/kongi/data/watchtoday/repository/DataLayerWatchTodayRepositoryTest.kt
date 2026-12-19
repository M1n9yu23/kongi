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

package com.debugyu.kongi.data.watchtoday.repository

import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import assertk.assertions.isNotEqualTo
import assertk.assertions.isNotNull
import assertk.assertions.isNull
import com.debugyu.kongi.core.datalayer.DataLayerError
import com.debugyu.kongi.core.datalayer.FakeDataLayerItems
import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.data.watchsync.protocol.WatchSyncFormat
import com.debugyu.kongi.data.watchsync.protocol.WatchSyncPaths
import com.debugyu.kongi.data.watchsync.protocol.dto.CheckActions
import com.debugyu.kongi.data.watchsync.protocol.dto.CheckRequestsDto
import com.debugyu.kongi.data.watchsync.protocol.dto.KongiDto
import com.debugyu.kongi.data.watchsync.protocol.dto.TodayHabitDto
import com.debugyu.kongi.data.watchsync.protocol.dto.TodaySnapshotDto
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.domain.watchtoday.model.WatchHabit
import com.debugyu.kongi.domain.watchtoday.model.WatchKongi
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import java.time.LocalDate

internal class DataLayerWatchTodayRepositoryTest {

    private val today = LocalDate.of(2026, 12, 13)
    private val water = HabitId(1)
    private val book = HabitId(2)
    private val items = FakeDataLayerItems()
    private val repository = DataLayerWatchTodayRepository(items)

    private fun phonePublishes(
        waterCount: Int = 0,
        bookCount: Int = 0,
        handled: List<String> = emptyList(),
        date: LocalDate = today,
    ) {
        val snapshot = TodaySnapshotDto(
            date = date.toString(),
            kongi = KongiDto(name = "콩이", stage = "Baby", mood = "Cheerful"),
            habits = listOf(
                TodayHabitDto(
                    id = 1,
                    name = "물 마시기",
                    icon = "WATER",
                    count = waterCount,
                    target = 1,
                ),
                TodayHabitDto(id = 2, name = "책 읽기", icon = "BOOK", count = bookCount, target = 3),
            ),
            handledRequestIds = handled,
        )
        items.peers[WatchSyncPaths.TODAY] = listOf(WatchSyncFormat.encode(snapshot))
    }

    private fun queued(): CheckRequestsDto =
        items.own[WatchSyncPaths.CHECK_REQUESTS]?.let { WatchSyncFormat.decodeRequests(it) }
            ?: CheckRequestsDto()

    private suspend fun countOf(id: HabitId): Int? {
        var count: Int? = null
        repository.observeToday().test {
            count = awaitItem()?.habits?.find { it.id == id }?.count
            cancelAndIgnoreRemainingEvents()
        }
        return count
    }

    @Test
    fun observeToday_nothingFromPhone_emitsNull() = runTest {
        repository.observeToday().test {
            assertThat(awaitItem()).isNull()
        }
    }

    @Test
    fun observeToday_phoneSnapshot_emitsItsHabitsAndKongi() = runTest {
        phonePublishes(bookCount = 2)

        repository.observeToday().test {
            val today = awaitItem()
            assertThat(today).isNotNull()
            assertThat(today!!.date).isEqualTo(this@DataLayerWatchTodayRepositoryTest.today)
            assertThat(
                today.kongi,
            ).isEqualTo(WatchKongi("콩이", KongiStage.Baby, KongiMood.Cheerful))
            assertThat(today.habits).containsExactly(
                WatchHabit(water, "물 마시기", HabitIcon.WATER, count = 0, target = 1),
                WatchHabit(book, "책 읽기", HabitIcon.BOOK, count = 2, target = 3),
            )
        }
    }

    @Test
    fun checkIn_countsTheTapAtOnceAndQueuesIt() = runTest {
        phonePublishes()

        repository.observeToday().test {
            assertThat(awaitItem()?.habits?.last()?.count).isEqualTo(0)

            repository.checkIn(book, today)

            assertThat(awaitItem()?.habits?.last()?.count).isEqualTo(1)
        }
        val request = queued().requests.single()
        assertThat(request.habitId).isEqualTo(2L)
        assertThat(request.date).isEqualTo("2026-12-13")
        assertThat(request.action).isEqualTo(CheckActions.CHECK)
    }

    @Test
    fun phoneConfirmsTap_countComesFromThePhoneAloneAndTheTapIsDropped() = runTest {
        phonePublishes()
        repository.checkIn(book, today)
        val id = queued().requests.single().id

        phonePublishes(bookCount = 1, handled = listOf(id))
        repository.onPeerItemsChanged()

        assertThat(countOf(book)).isEqualTo(1)
        assertThat(queued().requests).containsExactly()
    }

    @Test
    fun phoneHasNotConfirmedYet_tapsStayQueuedAcrossNewSnapshots() = runTest {
        phonePublishes()
        repository.checkIn(book, today)

        phonePublishes(waterCount = 1)
        repository.onPeerItemsChanged()

        assertThat(countOf(book)).isEqualTo(1)
        assertThat(queued().requests.size).isEqualTo(1)
    }

    @Test
    fun checkIn_habitAlreadyFilled_staysAtTheTarget() = runTest {
        phonePublishes(waterCount = 1)

        repository.checkIn(water, today)

        assertThat(countOf(water)).isEqualTo(1)
    }

    @Test
    fun undoCheckIn_nothingToTakeBack_staysAtZero() = runTest {
        phonePublishes()

        repository.undoCheckIn(book, today)

        assertThat(countOf(book)).isEqualTo(0)
    }

    @Test
    fun checkInThenUndo_countsBoth() = runTest {
        phonePublishes(bookCount = 1)

        repository.checkIn(book, today)
        repository.checkIn(book, today)
        repository.undoCheckIn(book, today)

        assertThat(countOf(book)).isEqualTo(2)
        assertThat(queued().requests.map { it.action })
            .containsExactly(CheckActions.CHECK, CheckActions.CHECK, CheckActions.UNDO)
    }

    @Test
    fun tapOnYesterdaysList_isNotCountedOnTodaysList() = runTest {
        phonePublishes(date = today.minusDays(1))
        repository.checkIn(book, today.minusDays(1))

        phonePublishes()
        repository.onPeerItemsChanged()

        assertThat(countOf(book)).isEqualTo(0)
        assertThat(queued().requests.size).isEqualTo(1)
    }

    @Test
    fun checkIn_requestListCannotBeRead_failsAndKeepsTheQueuedTaps() = runTest {
        phonePublishes()
        repository.checkIn(book, today)
        items.ownReadFailure = DataLayerError.FAILED

        val outcome = repository.checkIn(water, today)

        assertThat(outcome).isEqualTo(Outcome.Failure(DataError.Local.UNKNOWN))
        items.ownReadFailure = null
        assertThat(queued().requests.single().habitId).isEqualTo(2L)
    }

    @Test
    fun checkIn_writeFails_failsWithoutCounting() = runTest {
        phonePublishes()
        items.failure = DataLayerError.UNAVAILABLE

        val outcome = repository.checkIn(book, today)

        assertThat(outcome).isInstanceOf(Outcome.Failure::class)
        items.failure = null
        assertThat(countOf(book)).isEqualTo(0)
    }

    @Test
    fun snapshotReadFails_keepsTheLastList() = runTest {
        phonePublishes(bookCount = 2)
        assertThat(countOf(book)).isEqualTo(2)

        items.failure = DataLayerError.FAILED

        assertThat(countOf(book)).isEqualTo(2)
    }

    @Test
    fun snapshotCannotBeRead_emitsNull() = runTest {
        items.peers[WatchSyncPaths.TODAY] = listOf(byteArrayOf(0x00))

        repository.observeToday().test {
            assertThat(awaitItem()).isNull()
        }
    }

    @Test
    fun requestRefresh_changesTheItemEachTimeAndKeepsTheTaps() = runTest {
        repository.checkIn(book, today)

        repository.requestRefresh()
        val first = queued().refreshRequest
        repository.requestRefresh()

        assertThat(first).isNotNull()
        assertThat(queued().refreshRequest).isNotEqualTo(first)
        assertThat(queued().requests.size).isEqualTo(1)
    }
}
