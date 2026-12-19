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

import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.prop
import com.debugyu.kongi.domain.habit.repository.FakeHabitRepository
import com.debugyu.kongi.domain.pet.model.GrowthMilestone
import com.debugyu.kongi.domain.pet.model.KongiGrowth
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.domain.pet.model.TODAY
import com.debugyu.kongi.domain.pet.model.day
import com.debugyu.kongi.domain.pet.model.habit
import com.debugyu.kongi.domain.pet.repository.FakePetRepository
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

internal class ObserveKongiGrowthUseCaseTest {

    private val stored = habit()

    // Six filled days: one short of a baby.
    private val habits = FakeHabitRepository(
        initialHabits = listOf(stored),
        initialCheckIns = (1L..6L).map { day(stored, daysAgo = it) },
    )
    private val pets = FakePetRepository()
    private val observeGrowth = ObserveKongiGrowthUseCase(habits, pets)

    @Test
    fun invoke_storedHistory_emitsLeavesAndStage() = runTest {
        observeGrowth().test {
            assertThat(awaitItem()).isEqualTo(
                KongiGrowth(bambooLeaves = 6, stage = KongiStage.Newborn, milestones = emptyList()),
            )
        }
    }

    @Test
    fun invoke_checkInReachesThreshold_reEmitsWithNextStage() = runTest {
        observeGrowth().test {
            awaitItem()

            habits.checkIn(stored.id, TODAY)

            assertThat(awaitItem()).prop(KongiGrowth::stage).isEqualTo(KongiStage.Baby)
        }
    }

    @Test
    fun invoke_undoBelowRecordedStage_keepsStageWhileLeavesFall() = runTest {
        habits.checkIn(stored.id, TODAY)
        pets.milestones.value = listOf(GrowthMilestone(KongiStage.Baby, TODAY))

        observeGrowth().test {
            assertThat(awaitItem().bambooLeaves).isEqualTo(7)

            habits.undoCheckIn(stored.id, TODAY)

            val afterUndo = awaitItem()
            assertThat(afterUndo.bambooLeaves).isEqualTo(6)
            assertThat(afterUndo.stage).isEqualTo(KongiStage.Baby)
        }
    }

    @Test
    fun invoke_habitDeletedWithHistory_keepsRecordedStage() = runTest {
        pets.milestones.value = listOf(GrowthMilestone(KongiStage.Baby, TODAY))

        observeGrowth().test {
            awaitItem()

            habits.deleteHabit(stored.id)

            assertThat(awaitItem()).isEqualTo(
                KongiGrowth(
                    bambooLeaves = 0,
                    stage = KongiStage.Baby,
                    milestones = listOf(GrowthMilestone(KongiStage.Baby, TODAY)),
                ),
            )
        }
    }
}
