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

package com.debugyu.kongi.domain.habit.usecase

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.FakeAppClock
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.domain.habit.error.HabitError
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.habit.model.TODAY
import com.debugyu.kongi.domain.habit.model.habit
import com.debugyu.kongi.domain.habit.repository.FakeHabitRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import java.time.ZoneOffset

internal class MoveHabitUseCaseTest {

    private val first = habit(id = 1)
    private val second = habit(id = 2)
    private val third = habit(id = 3)
    private val repository = FakeHabitRepository(listOf(first, second, third))
    private val moveHabit = MoveHabitUseCase(repository)

    @Test
    fun invoke_afterAnother_followsItInTheListOfTheDayToo() = runTest {
        val result = moveHabit(first.id, after = second.id)

        assertThat(result).isEqualTo(Outcome.Success(Unit))
        assertThat(
            ObserveHabitsOnUseCase(
                repository,
                FakeAppClock(TODAY.atTime(12, 0).toInstant(ZoneOffset.UTC), ZoneOffset.UTC),
            )(TODAY).first().map {
                it.habit.id
            },
        )
            .containsExactly(second.id, first.id, third.id)
    }

    @Test
    fun invoke_afterNone_comesFirst() = runTest {
        moveHabit(third.id, after = null)

        assertThat(repository.habits.value).containsExactly(third, first, second)
    }

    @Test
    fun invoke_eitherHabitDeleted_failsWithNotFoundAndMovesNothing() = runTest {
        val gone = HabitId(99)

        assertThat(moveHabit(gone, after = null)).isEqualTo(Outcome.Failure(HabitError.NOT_FOUND))
        assertThat(moveHabit(first.id, after = gone))
            .isEqualTo(Outcome.Failure(HabitError.NOT_FOUND))
        assertThat(repository.habits.value).containsExactly(first, second, third)
    }

    @Test
    fun invoke_storageFailure_isReported() = runTest {
        repository.writeFailure = DataError.Local.DISK_FULL

        assertThat(moveHabit(first.id, after = third.id))
            .isEqualTo(Outcome.Failure(HabitError.DISK_FULL))
    }
}
