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

package com.debugyu.kongi.domain.watchtoday.usecase

import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.EmptyOutcome
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.watchtoday.repository.WatchTodayRepository
import java.time.LocalDate
import javax.inject.Inject

/**
 * Sends one completion of a habit to the phone, for [invoke]'s `date`: the date of the list the
 * user tapped, so a tap that waits on the watch past midnight still fills the day it was made.
 * The phone stops at the daily target, as it does for its own check-ins.
 */
class CheckInFromWatchUseCase @Inject constructor(private val repository: WatchTodayRepository) {

    suspend operator fun invoke(id: HabitId, date: LocalDate): EmptyOutcome<DataError.Local> =
        repository.checkIn(id, date)
}
