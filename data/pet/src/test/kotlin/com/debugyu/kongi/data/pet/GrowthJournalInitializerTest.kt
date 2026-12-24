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

package com.debugyu.kongi.data.pet

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isFalse
import com.debugyu.kongi.core.domain.FakeAppClock
import com.debugyu.kongi.domain.habit.model.CheckIn
import com.debugyu.kongi.domain.habit.model.Habit
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.habit.model.Schedule
import com.debugyu.kongi.domain.habit.repository.FakeHabitRepository
import com.debugyu.kongi.domain.habit.repository.HabitRepository
import com.debugyu.kongi.domain.pet.model.GrowthMilestone
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.domain.pet.repository.FakePetRepository
import com.debugyu.kongi.domain.pet.usecase.RecordGrowthMilestonesUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

internal class GrowthJournalInitializerTest {

    private val today = LocalDate.of(2026, 12, 10)
    private val clock = FakeAppClock(Instant.parse("2026-12-10T03:00:00Z"), ZoneId.of("Asia/Seoul"))
    private val pets = FakePetRepository()

    private val habit = Habit(
        id = HabitId(1),
        name = "물 마시기",
        icon = HabitIcon.WATER,
        schedule = Schedule.Daily,
        dailyTarget = 1,
        reminderTimes = emptyList(),
        archived = false,
        createdOn = today.minusDays(30),
    )

    private fun filledDays(count: Long): List<CheckIn> =
        (1L..count).map { CheckIn(habit.id, today.minusDays(it), count = 1, target = 1) }

    /**
     * Starts the initializer in a scope shaped like the app's: a `SupervisorJob` with no exception
     * handler, so an exception that escapes the initializer reaches `runTest` and fails the test.
     */
    private fun TestScope.initialize(habits: HabitRepository): Job {
        val job = SupervisorJob()
        val scope = CoroutineScope(job + UnconfinedTestDispatcher(testScheduler))
        GrowthJournalInitializer(scope, RecordGrowthMilestonesUseCase(habits, pets, clock))
            .initialize()
        return job
    }

    @Test
    fun initialize_leavesReachStage_recordsItToday() = runTest {
        val habits = FakeHabitRepository(
            initialHabits = listOf(habit),
            initialCheckIns = filledDays(7),
        )

        val job = initialize(habits)

        assertThat(pets.milestones.value).containsExactly(GrowthMilestone(KongiStage.Baby, today))
        job.cancel()
    }

    @Test
    fun initialize_readFails_stopsWithoutCrashing() = runTest {
        val habits = object : HabitRepository by FakeHabitRepository() {
            override fun observeFilledCheckInCount(): Flow<Int> =
                flow { throw IllegalStateException("habit.db could not be opened") }
        }

        val job = initialize(habits)

        assertThat(pets.milestones.value).isEmpty()
        assertThat(job.children.any()).isFalse()
    }
}
