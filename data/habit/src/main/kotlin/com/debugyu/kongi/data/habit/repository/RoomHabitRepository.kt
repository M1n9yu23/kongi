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

package com.debugyu.kongi.data.habit.repository

import com.debugyu.kongi.core.database.storageCall
import com.debugyu.kongi.core.database.writeTransaction
import com.debugyu.kongi.core.domain.AppClock
import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.EmptyOutcome
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.data.habit.HabitDatabase
import com.debugyu.kongi.data.habit.changeTimeAfter
import com.debugyu.kongi.data.habit.dao.HabitDao
import com.debugyu.kongi.data.habit.mapper.toCheckIn
import com.debugyu.kongi.data.habit.mapper.toEntity
import com.debugyu.kongi.data.habit.mapper.toHabit
import com.debugyu.kongi.data.habit.mapper.toNewEntity
import com.debugyu.kongi.data.habit.nowInMillis
import com.debugyu.kongi.domain.habit.model.CheckIn
import com.debugyu.kongi.domain.habit.model.Habit
import com.debugyu.kongi.domain.habit.model.HabitDraft
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.habit.repository.HabitRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject

/**
 * [HabitRepository] over `habit.db`, the source of truth on the device.
 *
 * Every write stamps the time and marks the row pending, which is all the cloud backup needs:
 * [com.debugyu.kongi.data.habit.sync.HabitCloudSync] sends pending rows when it can, so a write
 * never waits for the network and works the same signed in or not. A deletion leaves a mark in
 * place of the habit until the backup has it.
 *
 * Unscoped: all state lives in the database, and Room notifies every flow on it whichever
 * instance wrote. Each flow skips emissions whose mapped value did not change, since Room
 * re-runs a query on any write to a table it reads.
 */
internal class RoomHabitRepository @Inject constructor(
    private val database: HabitDatabase,
    private val dao: HabitDao,
    private val clock: AppClock,
) : HabitRepository {

    override fun observeHabits(): Flow<List<Habit>> =
        dao.observeHabits().map { rows -> rows.map { it.toHabit() } }.distinctUntilChanged()

    override fun observeHabit(id: HabitId): Flow<Habit?> =
        dao.observeHabit(id.value).map { it?.toHabit() }.distinctUntilChanged()

    override fun observeCheckIns(from: LocalDate, to: LocalDate): Flow<List<CheckIn>> =
        dao.observeCheckIns(from, to).map { rows ->
            rows.map { it.toCheckIn() }
        }.distinctUntilChanged()

    override fun observeCheckIns(habitId: HabitId): Flow<List<CheckIn>> =
        dao.observeCheckIns(habitId.value).map { rows ->
            rows.map { it.toCheckIn() }
        }.distinctUntilChanged()

    override fun observeFilledCheckInCount(): Flow<Int> =
        dao.observeFilledCheckInCount().distinctUntilChanged()

    override suspend fun addHabit(
        draft: HabitDraft,
        createdOn: LocalDate,
    ): Outcome<Habit, DataError.Local> = storageCall(SUBJECT) {
        val entity = draft.toNewEntity(createdOn, createdAt = clock.nowInMillis())
        val id = dao.insertHabit(entity)
        Outcome.Success(entity.copy(id = id).toHabit())
    }

    override suspend fun updateHabit(
        id: HabitId,
        draft: HabitDraft,
        today: LocalDate,
    ): Outcome<Habit, DataError.Local> = replace(
        id,
        afterWrite = { updated -> retargetDay(updated.id.value, today, updated.dailyTarget) },
    ) {
        it.copy(
            name = draft.name,
            icon = draft.icon,
            schedule = draft.schedule,
            dailyTarget = draft.dailyTarget,
            reminderTimes = draft.reminderTimes,
        )
    }

    override suspend fun setArchived(
        id: HabitId,
        archived: Boolean,
    ): Outcome<Habit, DataError.Local> = replace(id) { it.copy(archived = archived) }

    override suspend fun deleteHabit(id: HabitId): EmptyOutcome<DataError.Local> =
        storageCall(SUBJECT) {
            database.writeTransaction {
                dao.getHabit(id.value)?.let { stored ->
                    dao.markHabitDeleted(stored.id, at = clock.changeTimeAfter(stored.updatedAt))
                }
                Outcome.Success(Unit)
            }
        }

    override suspend fun checkIn(
        habitId: HabitId,
        date: LocalDate,
    ): Outcome<CheckIn, DataError.Local> = writeDay(habitId, date) { habit, current ->
        habit.countAfterCheckIn(current)
    }

    override suspend fun undoCheckIn(
        habitId: HabitId,
        date: LocalDate,
    ): Outcome<CheckIn, DataError.Local> = writeDay(habitId, date) { habit, current ->
        habit.countAfterUndo(current)
    }

    /**
     * Reads the habit, applies [transform], writes it back and runs [afterWrite] on the result,
     * all in one transaction.
     */
    private suspend fun replace(
        id: HabitId,
        afterWrite: suspend (Habit) -> Unit = {},
        transform: (Habit) -> Habit,
    ): Outcome<Habit, DataError.Local> = storageCall(SUBJECT) {
        database.writeTransaction {
            val stored = dao.getHabit(id.value)
                ?: return@writeTransaction Outcome.Failure(DataError.Local.NOT_FOUND)
            val updated = transform(stored.toHabit())
            dao.updateHabit(
                updated.toEntity(stored, updatedAt = clock.changeTimeAfter(stored.updatedAt)),
            )
            afterWrite(updated)
            Outcome.Success(updated)
        }
    }

    /**
     * Records the day [date] of the habit [habitId] again with [target], keeping its count up to
     * [target] and marking it for the backup. A day without a row, or already at [target], is
     * left alone.
     */
    private suspend fun retargetDay(habitId: Long, date: LocalDate, target: Int) {
        val stored = dao.getCheckIn(habitId, date) ?: return
        if (stored.target == target) return
        val day = stored.toCheckIn().retargeted(target)
        dao.upsertCheckIn(day.toEntity(clock.changeTimeAfter(stored.updatedAt)))
    }

    /**
     * Moves one day of one habit to the count [newCount] picks, in one transaction with the read
     * of the current count, so two quick taps cannot both start from the same count. A day that
     * reaches zero keeps its row at zero, so the undo can reach the backup; a day that never had
     * a row gets none.
     */
    private suspend fun writeDay(
        habitId: HabitId,
        date: LocalDate,
        newCount: (Habit, Int) -> Int,
    ): Outcome<CheckIn, DataError.Local> = storageCall(SUBJECT) {
        database.writeTransaction {
            val habit = dao.getHabit(habitId.value)?.toHabit()
                ?: return@writeTransaction Outcome.Failure(DataError.Local.NOT_FOUND)
            val stored = dao.getCheckIn(habitId.value, date)
            val current = stored?.count ?: 0
            val day = CheckIn(habitId, date, newCount(habit, current), habit.dailyTarget)
            if (stored != null || day.count > 0) {
                val updatedAt = clock.changeTimeAfter(stored?.updatedAt)
                dao.upsertCheckIn(day.toEntity(updatedAt))
            }
            Outcome.Success(day)
        }
    }

    private companion object {
        const val SUBJECT = "습관"
    }
}
