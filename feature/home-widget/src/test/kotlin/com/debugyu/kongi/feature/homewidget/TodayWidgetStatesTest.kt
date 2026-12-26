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

package com.debugyu.kongi.feature.homewidget

import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.isEqualTo
import com.debugyu.kongi.core.domain.FakeAppClock
import com.debugyu.kongi.core.domain.FakeClockTicks
import com.debugyu.kongi.domain.habit.model.CheckIn
import com.debugyu.kongi.domain.habit.model.Habit
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.habit.model.Schedule
import com.debugyu.kongi.domain.habit.model.WeekProgress
import com.debugyu.kongi.domain.habit.repository.FakeHabitRepository
import com.debugyu.kongi.domain.habit.repository.HabitRepository
import com.debugyu.kongi.domain.habit.usecase.ObserveHabitsOnUseCase
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.domain.pet.model.Pet
import com.debugyu.kongi.domain.pet.repository.FakePetRepository
import com.debugyu.kongi.domain.pet.usecase.ObserveKongiGrowthUseCase
import com.debugyu.kongi.domain.pet.usecase.ObserveKongiMoodUseCase
import com.debugyu.kongi.domain.pet.usecase.ObservePetUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import java.io.IOException
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

internal class TodayWidgetStatesTest {

    // Thursday 2026-12-10, noon in Seoul.
    private val today = LocalDate.of(2026, 12, 10)
    private val clock = FakeAppClock(Instant.parse("2026-12-10T03:00:00Z"), ZoneId.of("Asia/Seoul"))
    private val ticks = FakeClockTicks()

    private val water = habit(id = 1, schedule = Schedule.Daily)
    private val book = habit(id = 2, schedule = Schedule.Daily)
    private val fridayOnly = habit(id = 3, schedule = Schedule.Weekly(setOf(DayOfWeek.FRIDAY)))

    private val habits = FakeHabitRepository(initialHabits = listOf(water, book, fridayOnly))
    private val pets = FakePetRepository(initialPet = Pet("콩이", adoptedOn = today.minusDays(3)))

    private fun habit(id: Long, schedule: Schedule) = Habit(
        id = HabitId(id),
        name = "습관 $id",
        icon = HabitIcon.WATER,
        schedule = schedule,
        dailyTarget = 1,
        reminderTimes = emptyList(),
        archived = false,
        createdOn = today.minusDays(3),
    )

    private fun states(habits: HabitRepository = this.habits) = TodayWidgetStates(
        clock = clock,
        clockTicks = ticks,
        observeHabitsOn = ObserveHabitsOnUseCase(habits, clock),
        observeKongiMood = ObserveKongiMoodUseCase(habits, clock),
        observeKongiGrowth = ObserveKongiGrowthUseCase(habits, pets),
        observePet = ObservePetUseCase(pets),
    ).states()

    private fun filled(habit: Habit, date: LocalDate = today) =
        CheckIn(habit.id, date, count = 1, target = 1)

    @Test
    fun `counts the habits due today and how many are filled`() = runTest {
        habits.checkIns.value = listOf(filled(water))

        states().test {
            val state = awaitItem() as TodayWidgetState.Ready
            assertThat(state.stage).isEqualTo(KongiStage.Newborn)
            assertThat(state.progress).isEqualTo(TodayWidgetProgress(filled = 1, due = 2))
        }
    }

    @Test
    fun `follows a check-in`() = runTest {
        states().test {
            assertThat((awaitItem() as TodayWidgetState.Ready).progress)
                .isEqualTo(TodayWidgetProgress(filled = 0, due = 2))

            habits.checkIns.value = listOf(filled(water), filled(book))

            // The count and the mood each follow the check-ins, so the new count can come a moment
            // before the new mood; the widget then shows the mood a frame late.
            var state: TodayWidgetState.Ready
            do {
                state = awaitItem() as TodayWidgetState.Ready
            } while (state.mood != KongiMood.Sparkling)
            assertThat(state.progress).isEqualTo(TodayWidgetProgress(filled = 2, due = 2))
        }
    }

    @Test
    fun `has no progress when nothing is due today`() = runTest {
        habits.habits.value = listOf(fridayOnly)

        states().test {
            assertThat((awaitItem() as TodayWidgetState.Ready).progress).isEqualTo(null)
        }
    }

    @Test
    fun `leaves out a habit the week can still wait for`() = runTest {
        // The week began on Sunday the 6th: three days are left, so two a week can wait.
        val twice = habit(id = 4, schedule = Schedule.TimesPerWeek(2))
            .copy(createdOn = today.minusDays(30))
        habits.habits.value = listOf(water, twice)

        states().test {
            assertThat((awaitItem() as TodayWidgetState.Ready).progress)
                .isEqualTo(TodayWidgetProgress(filled = 0, due = 1))
        }
    }

    @Test
    fun `lists the habits due today in the user's order`() = runTest {
        habits.habits.value = listOf(book, fridayOnly, water)
        habits.checkIns.value = listOf(filled(water))

        states().test {
            val state = awaitItem() as TodayWidgetState.Ready
            assertThat(state.date).isEqualTo(today)
            assertThat(state.habits.map { it.id to it.isFilled })
                .isEqualTo(listOf(book.id to false, water.id to true))
        }
    }

    @Test
    fun `lists habits that can wait on a day that asks for nothing`() = runTest {
        val twice = habit(id = 4, schedule = Schedule.TimesPerWeek(2))
            .copy(createdOn = today.minusDays(30))
        habits.habits.value = listOf(twice)

        states().test {
            val state = awaitItem() as TodayWidgetState.Ready
            assertThat(state.progress).isEqualTo(null)
            assertThat(
                state.habits.single().week,
            ).isEqualTo(WeekProgress(filledDays = 0, target = 2))
        }
    }

    @Test
    fun `is not adopted before Kongi is`() = runTest {
        pets.pet.value = null

        states().test {
            assertThat(awaitItem()).isEqualTo(TodayWidgetState.NotAdopted)
        }
    }

    @Test
    fun `moves to the next day at midnight`() = runTest {
        habits.checkIns.value = listOf(filled(water), filled(book))

        states().test {
            assertThat((awaitItem() as TodayWidgetState.Ready).progress)
                .isEqualTo(TodayWidgetProgress(filled = 2, due = 2))

            // Friday 00:30 in Seoul: the Friday habit is due too, and nothing is filled yet.
            clock.instant = Instant.parse("2026-12-10T15:30:00Z")
            ticks.tick()

            val state = awaitItem() as TodayWidgetState.Ready
            assertThat(state.progress).isEqualTo(TodayWidgetProgress(filled = 0, due = 3))
            assertThat(state.date).isEqualTo(today.plusDays(1))
            assertThat(state.mood).isEqualTo(KongiMood.Asleep)
        }
    }

    @Test
    fun `asks again only when the hour turns`() = runTest {
        states().test {
            awaitItem()

            // 12:59 in Seoul: the same hour, nothing new.
            clock.instant = Instant.parse("2026-12-10T03:59:00Z")
            ticks.tick()
            // 23:00 in Seoul: bedtime.
            clock.instant = Instant.parse("2026-12-10T14:00:00Z")
            ticks.tick()

            assertThat((awaitItem() as TodayWidgetState.Ready).mood).isEqualTo(KongiMood.Asleep)
        }
    }

    @Test
    fun `is unavailable when the records cannot be read`() = runTest {
        val broken = object : HabitRepository by habits {
            override fun observeHabits(): Flow<List<Habit>> = flow { throw IOException("disk") }
        }

        states(broken).test {
            assertThat(awaitItem()).isEqualTo(TodayWidgetState.Unavailable)
            awaitComplete()
        }
    }
}
