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

package com.debugyu.kongi.data.postcard

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import com.debugyu.kongi.core.domain.FakeAppClock
import com.debugyu.kongi.core.domain.FakeClockTicks
import com.debugyu.kongi.domain.habit.model.CheckIn
import com.debugyu.kongi.domain.habit.model.Habit
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.habit.model.Schedule
import com.debugyu.kongi.domain.habit.repository.FakeHabitRepository
import com.debugyu.kongi.domain.habit.repository.HabitRepository
import com.debugyu.kongi.domain.house.repository.FakeHouseRepository
import com.debugyu.kongi.domain.pet.repository.FakePetRepository
import com.debugyu.kongi.domain.postcard.repository.FakePostcardRepository
import com.debugyu.kongi.domain.postcard.usecase.DeliverPostcardsUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale

internal class PostcardDeliveryInitializerTest {

    /** A Sunday: weeks that start on Sunday have just begun, those from Monday on end tonight. */
    private val sunday = LocalDate.of(2026, 12, 20)
    private val clock = FakeAppClock(Instant.parse("2026-12-20T03:00:00Z"), ZoneId.of("Asia/Seoul"))
    private val ticks = FakeClockTicks()
    private val postcards = FakePostcardRepository()

    private val habit = Habit(
        id = HabitId(1),
        name = "Read",
        icon = HabitIcon.BOOK,
        schedule = Schedule.Daily,
        dailyTarget = 1,
        reminderTimes = emptyList(),
        archived = false,
        createdOn = sunday.minusDays(30),
    )
    private val habits = FakeHabitRepository(
        initialHabits = listOf(habit),
        initialCheckIns = listOf(CheckIn(habit.id, sunday.minusDays(2), count = 1, target = 1)),
    )

    private val deviceLocale = Locale.getDefault()

    @BeforeEach
    fun startWeeksOnMonday() = Locale.setDefault(Locale.GERMANY)

    @AfterEach
    fun restoreLocale() = Locale.setDefault(deviceLocale)

    /** Starts it in a scope like the app's, where an exception that escapes fails the test. */
    private fun TestScope.initialize(
        habits: HabitRepository = this@PostcardDeliveryInitializerTest.habits,
    ): Job {
        val job = SupervisorJob()
        val deliver = DeliverPostcardsUseCase(
            habits,
            FakePetRepository(),
            FakeHouseRepository(),
            postcards,
            clock,
        )
        val scope = CoroutineScope(job + UnconfinedTestDispatcher(testScheduler))
        PostcardDeliveryInitializer(scope, clock, ticks, deliver).initialize()
        return job
    }

    private val firstDays get() = postcards.postcards.value.map { it.firstDay }

    @Test
    fun initialize_weekOverInTheDevicesCalendar_deliversAtOnce() = runTest {
        Locale.setDefault(Locale.KOREA)

        val job = initialize()

        assertThat(firstDays).containsExactly(sunday.minusDays(7))
        job.cancel()
    }

    @Test
    fun initialize_weekEndsWhileRunning_deliversOnTheNewDay() = runTest {
        val job = initialize()
        assertThat(firstDays).isEmpty()

        clock.instant += Duration.ofDays(1)
        ticks.tick()

        assertThat(firstDays).containsExactly(sunday.minusDays(6))
        job.cancel()
    }

    @Test
    fun initialize_readFails_triesAgainTheNextDay() = runTest {
        var isBroken = true
        val flaky = object : HabitRepository by habits {
            override fun observeHabits(): Flow<List<Habit>> =
                if (isBroken) flow { throw IllegalStateException() } else habits.observeHabits()
        }
        clock.instant += Duration.ofDays(1)
        val job = initialize(flaky)
        assertThat(firstDays).isEmpty()

        isBroken = false
        clock.instant += Duration.ofDays(1)
        ticks.tick()

        assertThat(firstDays).containsExactly(sunday.minusDays(6))
        job.cancel()
    }
}
