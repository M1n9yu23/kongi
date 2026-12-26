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
import com.debugyu.kongi.domain.pet.model.KongiCare
import com.debugyu.kongi.domain.pet.model.KongiMoodCalculator
import com.debugyu.kongi.domain.pet.model.kongiMoodAt
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import java.time.LocalDate
import javax.inject.Inject

/**
 * Emits how the days before [today][invoke] that Kongi's mood still looks back on went, for
 * [kongiMoodAt]. A check-in on the day itself changes nothing here.
 *
 * Like [ObserveKongiMoodUseCase] it never moves its clock: the caller asks again after midnight.
 */
class ObserveRecentCareUseCase @Inject constructor(
    private val repository: HabitRepository,
    private val clock: AppClock,
) {

    operator fun invoke(today: LocalDate): Flow<KongiCare> = combine(
        repository.observeHabits(),
        repository.observeCheckIns(
            from = KongiMoodCalculator.firstDayNeeded(today),
            to = today.minusDays(1),
        ),
    ) { habits, checkIns ->
        KongiMoodCalculator.careBefore(today, habits, checkIns, clock.firstDayOfWeek())
    }.distinctUntilChanged()
}
