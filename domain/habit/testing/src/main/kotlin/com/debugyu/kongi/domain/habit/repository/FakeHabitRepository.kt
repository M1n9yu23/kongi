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
import com.debugyu.kongi.core.domain.onSuccess
import com.debugyu.kongi.domain.habit.model.CheckIn
import com.debugyu.kongi.domain.habit.model.Habit
import com.debugyu.kongi.domain.habit.model.HabitDraft
import com.debugyu.kongi.domain.habit.model.HabitId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.time.LocalDate

/**
 * An in-memory [HabitRepository] that follows the real contract, for tests.
 *
 * [habits] and [checkIns] can be read and replaced directly to arrange a scene; every filled day
 * in [checkIns] counts as having earned its leaf. Set
 * [writeFailure] to make every write fail with that error without changing anything, the way a
 * full disk would.
 */
class FakeHabitRepository(
    initialHabits: List<Habit> = emptyList(),
    initialCheckIns: List<CheckIn> = emptyList(),
) : HabitRepository {

    /** Every stored habit, in the user's order. */
    val habits = MutableStateFlow(initialHabits)

    /** Every stored check-in, one per habit and date. */
    val checkIns = MutableStateFlow(initialCheckIns)

    /** When not null, every write fails with this error and stores nothing. */
    var writeFailure: DataError.Local? = null

    /** The habit and date of every day known to have earned a leaf before the last write. */
    private val daysWithLeaves = MutableStateFlow(emptySet<Pair<HabitId, LocalDate>>())

    private var nextId = (initialHabits.maxOfOrNull { it.id.value } ?: 0L) + 1

    override fun observeHabits(): Flow<List<Habit>> = habits

    override fun observeHabit(id: HabitId): Flow<Habit?> =
        habits.map { list -> list.find { it.id == id } }

    override fun observeCheckIns(from: LocalDate, to: LocalDate): Flow<List<CheckIn>> =
        checkIns.map { list -> list.filter { !it.date.isBefore(from) && !it.date.isAfter(to) } }

    override fun observeCheckIns(habitId: HabitId): Flow<List<CheckIn>> =
        checkIns.map { list -> list.filter { it.habitId == habitId }.sortedBy { it.date } }

    override fun observeEarnedLeafCount(): Flow<Int> =
        combine(checkIns, daysWithLeaves) { list, earlier -> (list.filledDays() + earlier).size }
            .distinctUntilChanged()

    override suspend fun addHabit(
        draft: HabitDraft,
        createdOn: LocalDate,
    ): Outcome<Habit, DataError.Local> = write {
        val habit = Habit(
            id = HabitId(nextId++),
            name = draft.name,
            icon = draft.icon,
            schedule = draft.schedule,
            dailyTarget = draft.dailyTarget,
            reminderTimes = draft.reminderTimes,
            archived = false,
            createdOn = createdOn,
        )
        habits.update { it + habit }
        Outcome.Success(habit)
    }

    override suspend fun updateHabit(
        id: HabitId,
        draft: HabitDraft,
        today: LocalDate,
    ): Outcome<Habit, DataError.Local> = replace(id) {
        it.copy(
            name = draft.name,
            icon = draft.icon,
            schedule = draft.schedule,
            dailyTarget = draft.dailyTarget,
            reminderTimes = draft.reminderTimes,
        )
    }.onSuccess { updated ->
        keepLeaves()
        checkIns.update { list ->
            list.map { day ->
                val isToday = day.habitId == id && day.date == today
                if (isToday &&
                    day.target != updated.dailyTarget
                ) {
                    day.retargeted(updated.dailyTarget)
                } else {
                    day
                }
            }
        }
    }

    override suspend fun setArchived(
        id: HabitId,
        archived: Boolean,
    ): Outcome<Habit, DataError.Local> = replace(id) { it.copy(archived = archived) }

    override suspend fun moveHabit(id: HabitId, after: HabitId?): EmptyOutcome<DataError.Local> =
        write {
            val current = habits.value
            val moved = current.find { it.id == id }
            if (moved == null || (after != null && current.none { it.id == after })) {
                return@write Outcome.Failure(DataError.Local.NOT_FOUND)
            }
            if (after != id) {
                val others = current - moved
                val index = others.indexOfFirst { it.id == after } + 1
                habits.value = others.take(index) + moved + others.drop(index)
            }
            Outcome.Success(Unit)
        }

    override suspend fun deleteHabit(id: HabitId): EmptyOutcome<DataError.Local> = write {
        keepLeaves()
        habits.update { list -> list.filterNot { it.id == id } }
        checkIns.update { list -> list.filterNot { it.habitId == id } }
        Outcome.Success(Unit)
    }

    override suspend fun checkIn(
        habitId: HabitId,
        date: LocalDate,
        today: LocalDate,
    ): Outcome<CheckIn, DataError.Local> = writeDay(habitId, date, today) { it.plusOne() }

    override suspend fun undoCheckIn(
        habitId: HabitId,
        date: LocalDate,
        today: LocalDate,
    ): Outcome<CheckIn, DataError.Local> = writeDay(habitId, date, today) { it.minusOne() }

    override suspend fun setCount(
        habitId: HabitId,
        date: LocalDate,
        count: Int,
        today: LocalDate,
    ): Outcome<CheckIn, DataError.Local> = writeDay(habitId, date, today) { it.withCount(count) }

    /** Remembers the leaves of the days filled now, before a write that may change those days. */
    private fun keepLeaves() {
        daysWithLeaves.update { it + checkIns.value.filledDays() }
    }

    private fun List<CheckIn>.filledDays(): Set<Pair<HabitId, LocalDate>> =
        filter { it.isFilled }.mapTo(mutableSetOf()) { it.habitId to it.date }

    private inline fun <T> write(
        block: () -> Outcome<T, DataError.Local>,
    ): Outcome<T, DataError.Local> = writeFailure?.let { Outcome.Failure(it) } ?: block()

    private inline fun replace(
        id: HabitId,
        transform: (Habit) -> Habit,
    ): Outcome<Habit, DataError.Local> = write {
        val current = habits.value.find { it.id == id }
            ?: return@write Outcome.Failure(DataError.Local.NOT_FOUND)
        val updated = transform(current)
        habits.update { list -> list.map { if (it.id == id) updated else it } }
        Outcome.Success(updated)
    }

    private inline fun writeDay(
        habitId: HabitId,
        date: LocalDate,
        today: LocalDate,
        change: (CheckIn) -> CheckIn,
    ): Outcome<CheckIn, DataError.Local> = write {
        val habit = habits.value.find { it.id == habitId }
            ?: return@write Outcome.Failure(DataError.Local.NOT_FOUND)
        val recorded = checkIns.value.find { it.habitId == habitId && it.date == date }
        val day = change(habit.dayOn(date, recorded, today))
        keepLeaves()
        checkIns.update { list ->
            val others = list.filterNot { it.habitId == habitId && it.date == date }
            if (day.count == 0) others else others + day
        }
        Outcome.Success(day)
    }
}
