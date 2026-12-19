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

package com.debugyu.kongi.domain.watchtoday.repository

import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.EmptyOutcome
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.watchtoday.model.WatchToday
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import java.time.LocalDate

/**
 * A [WatchTodayRepository] in memory. A tap is counted on [today] at once, up to the target or
 * down to zero, as if the phone had confirmed it.
 */
class FakeWatchTodayRepository(initialToday: WatchToday? = null) : WatchTodayRepository {

    /** The list the phone published, with the taps counted; null while none has arrived. */
    val today = MutableStateFlow(initialToday)

    /** Every queued tap, oldest first. */
    val taps = mutableListOf<Tap>()

    /** How many times [requestRefresh] was called. */
    var refreshRequests = 0
        private set

    /** Every write fails with this error while it is set. */
    var writeFailure: DataError.Local? = null

    override fun observeToday(): Flow<WatchToday?> = today

    override suspend fun checkIn(id: HabitId, date: LocalDate): EmptyOutcome<DataError.Local> =
        tap(Tap(id, date, isUndo = false))

    override suspend fun undoCheckIn(id: HabitId, date: LocalDate): EmptyOutcome<DataError.Local> =
        tap(Tap(id, date, isUndo = true))

    override suspend fun requestRefresh(): EmptyOutcome<DataError.Local> {
        writeFailure?.let { return Outcome.Failure(it) }
        refreshRequests++
        return Outcome.Success(Unit)
    }

    private fun tap(tap: Tap): EmptyOutcome<DataError.Local> {
        writeFailure?.let { return Outcome.Failure(it) }
        taps += tap
        today.value = today.value?.let { list ->
            if (list.date != tap.date) return@let list
            list.copy(
                habits = list.habits.map { habit ->
                    if (habit.id != tap.id) return@map habit
                    val count = if (tap.isUndo) habit.count - 1 else habit.count + 1
                    habit.copy(count = count.coerceIn(0, habit.target))
                },
            )
        }
        return Outcome.Success(Unit)
    }

    /** One queued tap on habit [id] for the list of [date]. */
    data class Tap(val id: HabitId, val date: LocalDate, val isUndo: Boolean)
}
