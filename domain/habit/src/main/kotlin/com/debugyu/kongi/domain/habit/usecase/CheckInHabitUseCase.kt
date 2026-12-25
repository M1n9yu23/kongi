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

import com.debugyu.kongi.core.domain.AppClock
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.core.domain.mapError
import com.debugyu.kongi.domain.habit.error.HabitError
import com.debugyu.kongi.domain.habit.error.toHabitError
import com.debugyu.kongi.domain.habit.model.CheckIn
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.habit.repository.HabitRepository
import java.time.LocalDate
import javax.inject.Inject

/**
 * Records one completion of a habit and returns the day as stored. Once the count reaches the
 * daily target, further check-ins leave it there.
 *
 * The day is today in the device's current time zone, unless [invoke] is given an earlier one: a
 * day the user corrects in the habit's calendar, or the day the watch queued a check-in on while it
 * was away from the phone. An earlier day keeps the target it was recorded with, as
 * [HabitRepository.checkIn] says. A date after today counts as today, so a clock set back on the
 * phone cannot fill a day that has not come yet.
 *
 * Fails with [HabitError.NOT_FOUND] when the habit was deleted meanwhile, or the storage failure.
 */
class CheckInHabitUseCase @Inject constructor(
    private val repository: HabitRepository,
    private val clock: AppClock,
) {

    suspend operator fun invoke(
        id: HabitId,
        date: LocalDate = clock.today(),
    ): Outcome<CheckIn, HabitError> {
        val today = clock.today()
        return repository.checkIn(id, minOf(date, today), today).mapError { it.toHabitError() }
    }
}
