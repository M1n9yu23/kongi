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

package com.debugyu.kongi

import assertk.assertThat
import assertk.assertions.isFalse
import com.debugyu.kongi.domain.habit.repository.FakeHabitRepository
import com.debugyu.kongi.domain.habit.repository.HabitRepository
import com.debugyu.kongi.domain.pet.repository.FakePetRepository
import com.debugyu.kongi.domain.pet.usecase.ObserveKongiGrowthUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
internal class KongiPicturesInitializerTest {

    /** The scope has no exception handler, so an exception that got out would fail the test. */
    @Test
    fun initialize_readFails_stopsWithoutCrashing() = runTest {
        val habits = object : HabitRepository by FakeHabitRepository() {
            override fun observeFilledCheckInCount(): Flow<Int> =
                flow { throw IllegalStateException("habit.db could not be opened") }
        }
        val job = SupervisorJob()
        val scope = CoroutineScope(job + UnconfinedTestDispatcher(testScheduler))

        KongiPicturesInitializer(scope, ObserveKongiGrowthUseCase(habits, FakePetRepository()))
            .initialize()

        assertThat(job.children.any()).isFalse()
    }
}
