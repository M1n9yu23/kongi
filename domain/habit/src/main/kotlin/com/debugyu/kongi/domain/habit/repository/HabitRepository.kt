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

package com.debugyu.kongi.domain.habit.repository

import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.EmptyOutcome
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.domain.habit.model.CheckIn
import com.debugyu.kongi.domain.habit.model.Habit
import com.debugyu.kongi.domain.habit.model.HabitDraft
import com.debugyu.kongi.domain.habit.model.HabitId
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/**
 * Owns the user's habits and their daily check-ins.
 *
 * The device's database is the source of truth: every write lands there before the call returns,
 * and every flow re-emits after a write that changes what it shows. Drafts passed in have already
 * passed [HabitDraft.validate]; the repository stores them as given.
 */
interface HabitRepository {

    /**
     * Emits every habit, archived ones included, in the user's order: the order they were created
     * in, changed by [moveHabit]. Archiving a habit and bringing it back keeps its place.
     */
    fun observeHabits(): Flow<List<Habit>>

    /** Emits the habit with [id], or null once it does not exist. */
    fun observeHabit(id: HabitId): Flow<Habit?>

    /** Emits the check-ins of every habit dated from [from] to [to], both inclusive. */
    fun observeCheckIns(from: LocalDate, to: LocalDate): Flow<List<CheckIn>>

    /** Emits every check-in of the habit with [habitId], oldest first. */
    fun observeCheckIns(habitId: HabitId): Flow<List<CheckIn>>

    /**
     * Emits the bamboo leaves the user has earned so far. A habit earns one leaf for each date it
     * is filled on ([CheckIn.isFilled]), the first time it is.
     *
     * It never goes down: undoing the day, filling it again or deleting the habit neither takes
     * the leaf back nor earns another.
     */
    fun observeEarnedLeafCount(): Flow<Int>

    /**
     * Stores a new, unarchived habit created on [createdOn], last in the user's order, and returns
     * it with its new id.
     */
    suspend fun addHabit(draft: HabitDraft, createdOn: LocalDate): Outcome<Habit, DataError.Local>

    /**
     * Replaces the editable fields of the habit with [id] by those of [draft] and returns the
     * stored result. Its id, creation date, archive state and history are kept.
     *
     * When the daily target changes and the habit has a check-in on [today], that day is
     * recorded again with the new target, so the today list, which judges by the current target,
     * and the history agree on it. Its count is kept, except that a count above a lowered
     * target falls to the target, so no screen shows more completions than the day asks for.
     * Earlier days keep the target they were recorded with.
     *
     * Fails with [DataError.Local.NOT_FOUND] when the habit no longer exists.
     */
    suspend fun updateHabit(
        id: HabitId,
        draft: HabitDraft,
        today: LocalDate,
    ): Outcome<Habit, DataError.Local>

    /**
     * Puts the habit with [id] away or brings it back, keeping its history, and returns it.
     *
     * Fails with [DataError.Local.NOT_FOUND] when the habit no longer exists.
     */
    suspend fun setArchived(id: HabitId, archived: Boolean): Outcome<Habit, DataError.Local>

    /**
     * Moves the habit with [id] right after the one with [after] in the user's order, or before
     * every other habit when [after] is null. Nothing else about any habit changes.
     *
     * Fails with [DataError.Local.NOT_FOUND] when either habit no longer exists.
     */
    suspend fun moveHabit(id: HabitId, after: HabitId?): EmptyOutcome<DataError.Local>

    /**
     * Deletes the habit with [id] together with all of its check-ins. The leaves they earned stay.
     * Deleting a habit that is already gone succeeds.
     */
    suspend fun deleteHabit(id: HabitId): EmptyOutcome<DataError.Local>

    /**
     * Adds one completion of the habit with [habitId] on [date] and returns the day as stored,
     * following [CheckIn.plusOne].
     *
     * Reading the day and writing it happen in one transaction, so two quick taps add two
     * completions. The change starts from [Habit.dayOn]: a [date] before [today] that has
     * completions keeps the target it was recorded with, and any other day takes the habit's
     * current one. Left out, [today] is [date] itself.
     *
     * Fails with [DataError.Local.NOT_FOUND] when the habit no longer exists.
     */
    suspend fun checkIn(
        habitId: HabitId,
        date: LocalDate,
        today: LocalDate = date,
    ): Outcome<CheckIn, DataError.Local>

    /**
     * Takes one completion of the habit with [habitId] on [date] back and returns the day as
     * stored, following [CheckIn.minusOne] and otherwise the rules of [checkIn]. A day that drops
     * to zero is removed, and undoing an empty day returns it with a count of zero.
     *
     * Fails with [DataError.Local.NOT_FOUND] when the habit no longer exists.
     */
    suspend fun undoCheckIn(
        habitId: HabitId,
        date: LocalDate,
        today: LocalDate = date,
    ): Outcome<CheckIn, DataError.Local>

    /**
     * Records that the habit with [habitId] was done [count] times on [date] and returns the day
     * as stored, following [CheckIn.withCount] and otherwise the rules of [checkIn]. A [count] of
     * zero removes the day.
     *
     * Fails with [DataError.Local.NOT_FOUND] when the habit no longer exists.
     */
    suspend fun setCount(
        habitId: HabitId,
        date: LocalDate,
        count: Int,
        today: LocalDate = date,
    ): Outcome<CheckIn, DataError.Local>
}
