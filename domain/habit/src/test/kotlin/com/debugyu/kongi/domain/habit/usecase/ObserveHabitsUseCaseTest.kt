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

import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import com.debugyu.kongi.domain.habit.model.habit
import com.debugyu.kongi.domain.habit.repository.FakeHabitRepository
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

internal class ObserveHabitsUseCaseTest {

    private val first = habit(id = 1)
    private val archived = habit(id = 2, archived = true)
    private val repository = FakeHabitRepository(listOf(first, archived))
    private val observeHabits = ObserveHabitsUseCase(repository)

    @Test
    fun invoke_includesArchivedHabitsInCreationOrder() = runTest {
        observeHabits().test { assertThat(awaitItem()).containsExactly(first, archived) }
    }

    @Test
    fun invoke_reEmitsAfterDelete() = runTest {
        observeHabits().test {
            awaitItem()

            repository.deleteHabit(first.id)

            assertThat(awaitItem()).containsExactly(archived)
        }
    }

    @Test
    fun invoke_noHabits_emitsEmptyList() = runTest {
        ObserveHabitsUseCase(FakeHabitRepository()).invoke().test {
            assertThat(awaitItem()).isEmpty()
        }
    }
}
