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

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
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
 * The reads and writes the cloud backup sync makes on `habit.db`. Unlike [HabitDao], it sees
 * deletion marks and undone days, and never stamps a change of its own.
 */
@Dao
internal interface HabitSyncDao {

    /** Emits how many habits, days and leaves wait to be sent to the backup. */
    @Query(
        "SELECT (SELECT COUNT(*) FROM habits WHERE pending = 1) + " +
            "(SELECT COUNT(*) FROM check_ins WHERE pending = 1) + " +
            "(SELECT COUNT(*) FROM leaves WHERE pending = 1)",
    )
    fun observePendingCount(): Flow<Int>

    @Query("SELECT * FROM habits WHERE pending = 1")
    suspend fun getPendingHabits(): List<HabitEntity>

    /** Every pending day with its habit's sync id, which names the day's document. */
    @Query(
        "SELECT check_ins.*, habits.sync_id AS habit_sync_id FROM check_ins " +
            "JOIN habits ON habits.id = check_ins.habit_id WHERE check_ins.pending = 1",
    )
    suspend fun getPendingCheckIns(): List<PendingCheckIn>

    @Query("SELECT * FROM leaves WHERE pending = 1")
    suspend fun getPendingLeaves(): List<LeafEntity>

    /** Every leaf the habit earned, also once the habit is gone. */
    @Query("SELECT * FROM leaves WHERE habit_sync_id = :habitSyncId")
    suspend fun getLeaves(habitSyncId: String): List<LeafEntity>

    /** The habit or its deletion mark. */
    @Query("SELECT * FROM habits WHERE sync_id = :syncId")
    suspend fun getHabitBySyncId(syncId: String): HabitEntity?

    @Query("SELECT * FROM check_ins WHERE habit_id = :habitId AND date = :date")
    suspend fun getCheckIn(habitId: Long, date: LocalDate): CheckInEntity?

    @Insert
    suspend fun insertHabit(habit: HabitEntity): Long

    @Update
    suspend fun updateHabit(habit: HabitEntity)

    /** Deletes the habit or its deletion mark; its check-ins go with it through the foreign key. */
    @Query("DELETE FROM habits WHERE id = :id")
    suspend fun deleteHabit(id: Long)

    @Query("UPDATE habits SET pending = 1 WHERE id = :id")
    suspend fun markHabitPending(id: Long)

    @Upsert
    suspend fun upsertCheckIn(checkIn: CheckInEntity)

    /** Stores the leaves, replacing only the pending mark of those already there. */
    @Upsert
    suspend fun upsertLeaves(leaves: List<LeafEntity>)

    @Query("DELETE FROM check_ins WHERE habit_id = :habitId AND date = :date")
    suspend fun deleteCheckIn(habitId: Long, date: LocalDate)

    @Query("UPDATE check_ins SET pending = 1 WHERE habit_id = :habitId AND date = :date")
    suspend fun markCheckInPending(habitId: Long, date: LocalDate)

    /**
     * Clears the habit's pending mark after the backup stored the version changed at [updatedAt],
     * or deletes its deletion mark. A newer local change keeps it pending.
     */
    @Query(
        "UPDATE habits SET pending = 0 WHERE id = :id AND updated_at = :updatedAt AND deleted = 0",
    )
    suspend fun markHabitSent(id: Long, updatedAt: Instant)

    @Query("DELETE FROM habits WHERE id = :id AND updated_at = :updatedAt AND deleted = 1")
    suspend fun deleteSentHabitMark(id: Long, updatedAt: Instant)

    /** Like [markHabitSent] for a day; an undone day's row is deleted instead. */
    @Query(
        "UPDATE check_ins SET pending = 0 " +
            "WHERE habit_id = :habitId AND date = :date AND updated_at = :updatedAt AND count > 0",
    )
    suspend fun markCheckInSent(habitId: Long, date: LocalDate, updatedAt: Instant)

    @Query(
        "DELETE FROM check_ins " +
            "WHERE habit_id = :habitId AND date = :date AND updated_at = :updatedAt AND count = 0",
    )
    suspend fun deleteSentUndoneDay(habitId: Long, date: LocalDate, updatedAt: Instant)

    @Query("SELECT server_cursor FROM sync_state WHERE user_id = :userId")
    suspend fun getServerCursor(userId: String): Instant?

    @Query("SELECT last_synced_at FROM sync_state WHERE user_id = :userId")
    fun observeLastSyncedAt(userId: String): Flow<Instant?>

    /**
     * Prepares the database for a sync with [userId]'s backup.
     *
     * The pending marks tell what one user's backup lacks. Rows can outlive the session they were
     * sent in, as when a new phone restores the database and its owner picks another account, so a
     * user this device has not synced with gets every row marked for sending.
     */
    @Transaction
    suspend fun startSyncWith(userId: String) {
        if (hasSyncState(userId)) return
        deleteSyncStates()
        insertSyncState(userId)
        markAllHabitsPending()
        markAllCheckInsPending()
        markAllLeavesPending()
    }

    @Query("SELECT EXISTS(SELECT 1 FROM sync_state WHERE user_id = :userId)")
    suspend fun hasSyncState(userId: String): Boolean

    @Query("DELETE FROM sync_state")
    suspend fun deleteSyncStates()

    @Query("INSERT INTO sync_state (user_id) VALUES (:userId)")
    suspend fun insertSyncState(userId: String)

    @Query("UPDATE habits SET pending = 1")
    suspend fun markAllHabitsPending()

    @Query("UPDATE check_ins SET pending = 1")
    suspend fun markAllCheckInsPending()

    @Query("UPDATE leaves SET pending = 1")
    suspend fun markAllLeavesPending()

    /** Moves the cursor forward to [cursor]; never back. */
    @Query(
        "UPDATE sync_state SET server_cursor = :cursor WHERE user_id = :userId " +
            "AND (server_cursor IS NULL OR server_cursor < :cursor)",
    )
    suspend fun advanceServerCursor(userId: String, cursor: Instant)

    @Query("UPDATE sync_state SET last_synced_at = :at WHERE user_id = :userId")
    suspend fun setLastSyncedAt(userId: String, at: Instant)
}

/** A pending day and the sync id of the habit it belongs to. */
internal data class PendingCheckIn(
    @Embedded val checkIn: CheckInEntity,
    @ColumnInfo(name = "habit_sync_id") val habitSyncId: String,
)
