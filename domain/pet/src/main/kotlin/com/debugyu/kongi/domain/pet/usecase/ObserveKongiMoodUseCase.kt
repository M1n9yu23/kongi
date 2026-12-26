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

import com.debugyu.kongi.core.domain.AppClock
import com.debugyu.kongi.domain.habit.repository.HabitRepository
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiMoodCalculator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import java.time.LocalDateTime
import javax.inject.Inject

/**
 * Emits Kongi's mood at the local date and time [now][invoke], by the rules of
 * [KongiMoodCalculator].
 *
 * It re-emits when a habit or a recent check-in changes the mood. The flow never
 * moves its clock: the caller asks again when the hour crosses Kongi's bedtime or wake-up time,
 * and after midnight.
 */
class ObserveKongiMoodUseCase @Inject constructor(
    private val repository: HabitRepository,
    private val clock: AppClock,
) {

    operator fun invoke(now: LocalDateTime): Flow<KongiMood> {
        val today = now.toLocalDate()
        return combine(
            repository.observeHabits(),
            repository.observeCheckIns(
                from = KongiMoodCalculator.firstDayNeeded(today),
                to = today,
            ),
        ) { habits, checkIns ->
            KongiMoodCalculator.calculate(habits, checkIns, now, clock.firstDayOfWeek())
        }.distinctUntilChanged()
    }
}
