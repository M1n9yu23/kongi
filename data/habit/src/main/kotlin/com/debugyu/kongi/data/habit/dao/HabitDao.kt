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

package com.debugyu.kongi.data.habit.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import androidx.room.Upsert
import com.debugyu.kongi.data.habit.entity.CheckInEntity
import com.debugyu.kongi.data.habit.entity.HabitEntity
import com.debugyu.kongi.data.habit.entity.LeafEntity
import kotlinx.coroutines.flow.Flow
import java.time.Instant
import java.time.LocalDate

/**
 * Queries over `habit.db`. Every `Flow` re-emits when a table it reads changes.
 *
 * Reads that decide a write (`getHabit`, `getCheckIn`) are meant to run inside the caller's
 * transaction together with that write.
 */
@Dao
internal interface HabitDao {

    /**
     * Emits every habit in the user's order. Habits that share a position go by the time they were
     * made, then by the order they were stored in.
     */
    @Query("SELECT * FROM habits WHERE deleted = 0 ORDER BY position, created_at, id")
    fun observeHabits(): Flow<List<HabitEntity>>

    /** Every habit in the order [observeHabits] emits them. */
    @Query("SELECT * FROM habits WHERE deleted = 0 ORDER BY position, created_at, id")
    suspend fun getHabits(): List<HabitEntity>

    /** The position of the last habit in the user's order, or null when there is no habit. */
    @Query("SELECT MAX(position) FROM habits WHERE deleted = 0")
    suspend fun getLastPosition(): Long?

    /** Emits the habit, then null once it is deleted. */
    @Query("SELECT * FROM habits WHERE id = :id AND deleted = 0")
    fun observeHabit(id: Long): Flow<HabitEntity?>

    /** Emits the check-ins dated from [from] to [to], both inclusive, by date then habit. */
    @Query(
        "SELECT * FROM check_ins WHERE date BETWEEN :from AND :to AND count > 0 " +
            "ORDER BY date, habit_id",
    )
    fun observeCheckIns(from: LocalDate, to: LocalDate): Flow<List<CheckInEntity>>

    /** Emits every check-in of one habit, oldest first. */
    @Query("SELECT * FROM check_ins WHERE habit_id = :habitId AND count > 0 ORDER BY date")
    fun observeCheckIns(habitId: Long): Flow<List<CheckInEntity>>

    /** Emits how many leaves were ever earned, those of deleted habits included. */
    @Query("SELECT COUNT(*) FROM leaves")
    fun observeLeafCount(): Flow<Int>

    @Query("SELECT * FROM habits WHERE id = :id AND deleted = 0")
    suspend fun getHabit(id: Long): HabitEntity?

    @Query("SELECT * FROM check_ins WHERE habit_id = :habitId AND date = :date")
    suspend fun getCheckIn(habitId: Long, date: LocalDate): CheckInEntity?

    /** Inserts a new habit and returns the id SQLite assigned to it. */
    @Insert
    suspend fun insertHabit(habit: HabitEntity): Long

    @Update
    suspend fun updateHabit(habit: HabitEntity)

    /**
     * Deletes the habit's check-ins, but not the leaves they earned, and turns the habit into a
     * deletion mark that only the sync reads, without its name. Returns whether there was a habit
     * to delete.
     */
    @Transaction
    suspend fun markHabitDeleted(id: Long, at: Instant): Boolean {
        deleteCheckIns(id)
        return markDeleted(id, at) > 0
    }

    @Query(
        "UPDATE habits SET deleted = 1, name = '', pending = 1, updated_at = :at " +
            "WHERE id = :id AND deleted = 0",
    )
    suspend fun markDeleted(id: Long, at: Instant): Int

    @Query("DELETE FROM check_ins WHERE habit_id = :habitId")
    suspend fun deleteCheckIns(habitId: Long)

    /** Stores the day, replacing the row with the same habit and date if there is one. */
    @Upsert
    suspend fun upsertCheckIn(checkIn: CheckInEntity)

    /** Records the leaf, unless the habit already earned one on that date. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertLeafIfAbsent(leaf: LeafEntity)

    /** Every habit's row id, deletion marks included. */
    @Query("SELECT id FROM habits")
    suspend fun getAllHabitIds(): List<Long>

    /**
     * Empties every table of `habit.db` in one transaction, so the device never keeps half of the
     * user's habits. A table added to the database is added here too.
     */
    @Transaction
    suspend fun deleteAll() {
        deleteAllCheckIns()
        deleteAllHabits()
        deleteAllLeaves()
        deleteAllSyncStates()
    }

    @Query("DELETE FROM check_ins")
    suspend fun deleteAllCheckIns()

    @Query("DELETE FROM habits")
    suspend fun deleteAllHabits()

    @Query("DELETE FROM leaves")
    suspend fun deleteAllLeaves()

    @Query("DELETE FROM sync_state")
    suspend fun deleteAllSyncStates()
}
