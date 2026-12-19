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

package com.debugyu.kongi.domain.pet.usecase

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.FakeAppClock
import com.debugyu.kongi.domain.habit.model.CheckIn
import com.debugyu.kongi.domain.habit.repository.FakeHabitRepository
import com.debugyu.kongi.domain.pet.model.GrowthMilestone
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.domain.pet.model.TODAY
import com.debugyu.kongi.domain.pet.model.day
import com.debugyu.kongi.domain.pet.model.habit
import com.debugyu.kongi.domain.pet.repository.FakePetRepository
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import java.time.Instant
import java.time.ZoneId

internal class RecordGrowthMilestonesUseCaseTest {

    private val stored = habit()
    private val habits = FakeHabitRepository(initialHabits = listOf(stored))
    private val pets = FakePetRepository()

    // 2026-12-10 23:30 in Seoul, still 2026-12-10 14:30 in UTC.
    private val clock = FakeAppClock(Instant.parse("2026-12-10T14:30:00Z"), ZoneId.of("Asia/Seoul"))
    private val record = RecordGrowthMilestonesUseCase(habits, pets, clock)

    private fun filledDays(count: Long): List<CheckIn> = (1L..count).map { day(stored, it) }

    private fun TestScope.startRecording() {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { record() }
    }

    @Test
    fun invoke_stillNewborn_recordsNothing() = runTest {
        habits.checkIns.value = filledDays(6)

        startRecording()

        assertThat(pets.milestones.value).isEmpty()
        assertThat(pets.recordCalls).isEqualTo(0)
    }

    @Test
    fun invoke_checkInReachesBaby_recordsItToday() = runTest {
        habits.checkIns.value = filledDays(6)
        startRecording()

        habits.checkIn(stored.id, TODAY)

        assertThat(pets.milestones.value)
            .containsExactly(GrowthMilestone(KongiStage.Baby, TODAY))
    }

    @Test
    fun invoke_leavesJumpPastStages_recordsEverySkippedStage() = runTest {
        startRecording()

        // A restored backup arrives all at once.
        habits.checkIns.value = filledDays(30)

        assertThat(pets.milestones.value).containsExactly(
            GrowthMilestone(KongiStage.Baby, TODAY),
            GrowthMilestone(KongiStage.Little, TODAY),
        )
    }

    @Test
    fun invoke_leavesChangeWithinSameStage_writesOnce() = runTest {
        habits.checkIns.value = filledDays(7)
        startRecording()

        habits.checkIns.value = filledDays(8)
        habits.checkIns.value = filledDays(9)

        assertThat(pets.recordCalls).isEqualTo(1)
    }

    @Test
    fun invoke_stageRecordedEarlier_keepsItsFirstDate() = runTest {
        val earlier = GrowthMilestone(KongiStage.Baby, TODAY.minusDays(40))
        pets.milestones.value = listOf(earlier)
        habits.checkIns.value = filledDays(7)

        startRecording()

        assertThat(pets.milestones.value).containsExactly(earlier)
    }

    @Test
    fun invoke_writeFails_keepsRecordingLaterStages() = runTest {
        pets.writeFailure = DataError.Local.DISK_FULL
        habits.checkIns.value = filledDays(7)
        startRecording()
        assertThat(pets.milestones.value).isEmpty()

        pets.writeFailure = null
        habits.checkIns.value = filledDays(30)

        assertThat(pets.milestones.value).containsExactly(
            GrowthMilestone(KongiStage.Baby, TODAY),
            GrowthMilestone(KongiStage.Little, TODAY),
        )
    }
}
