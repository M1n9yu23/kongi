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
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.habit.model.habit
import com.debugyu.kongi.domain.habit.repository.FakeHabitRepository
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

internal class ObserveHabitUseCaseTest {

    private val stored = habit(id = 1)
    private val repository = FakeHabitRepository(listOf(stored))
    private val observeHabit = ObserveHabitUseCase(repository)

    @Test
    fun invoke_reEmitsAfterArchive() = runTest {
        observeHabit(stored.id).test {
            assertThat(awaitItem()).isEqualTo(stored)

            repository.setArchived(stored.id, archived = true)

            assertThat(awaitItem()).isEqualTo(stored.copy(archived = true))
        }
    }

    @Test
    fun invoke_afterDelete_emitsNull() = runTest {
        observeHabit(stored.id).test {
            awaitItem()

            repository.deleteHabit(stored.id)

            assertThat(awaitItem()).isNull()
        }
    }

    @Test
    fun invoke_unknownId_emitsNull() = runTest {
        observeHabit(HabitId(42)).test { assertThat(awaitItem()).isNull() }
    }
}
