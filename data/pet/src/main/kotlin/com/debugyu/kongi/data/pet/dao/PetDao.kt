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

package com.debugyu.kongi.data.pet.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.debugyu.kongi.data.pet.entity.GrowthMilestoneEntity
import com.debugyu.kongi.data.pet.entity.PetEntity
import com.debugyu.kongi.data.pet.entity.PetSyncStateEntity
import kotlinx.coroutines.flow.Flow
import java.time.Instant

/** Queries over `pet.db`. Every `Flow` re-emits when a table it reads changes. */
@Dao
internal interface PetDao {

    /** Emits the adopted Kongi, or null before adopting. */
    @Query("SELECT * FROM pet WHERE id = ${PetEntity.ONLY_ID}")
    fun observePet(): Flow<PetEntity?>

    /** Returns the adopted Kongi, or null before adopting. */
    @Query("SELECT * FROM pet WHERE id = ${PetEntity.ONLY_ID}")
    suspend fun getPet(): PetEntity?

    /** Stores the adopted Kongi, replacing the earlier one. */
    @Upsert
    suspend fun upsertPet(pet: PetEntity)

    /** Emits every milestone row in no particular order. */
    @Query("SELECT * FROM growth_milestones")
    fun observeMilestones(): Flow<List<GrowthMilestoneEntity>>

    /**
     * Inserts the rows whose stage is not stored yet, in one transaction, and leaves stored ones
     * as they are. Returns one row id per given row, or -1 where the row was skipped.
     */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMilestonesIfAbsent(milestones: List<GrowthMilestoneEntity>): List<Long>

    /** Stores the rows, replacing the date of a stage already stored. */
    @Upsert
    suspend fun upsertMilestones(milestones: List<GrowthMilestoneEntity>)

    @Query("SELECT last_synced_at FROM sync_state WHERE user_id = :userId")
    fun observeLastSyncedAt(userId: String): Flow<Instant?>

    @Upsert
    suspend fun upsertSyncState(state: PetSyncStateEntity)

    /**
     * Empties every table of `pet.db` in one transaction, so the device never keeps half of
     * Kongi. A table added to the database is added here too.
     */
    @Transaction
    suspend fun deleteAll() {
        deletePet()
        deleteAllMilestones()
        deleteAllSyncStates()
    }

    @Query("DELETE FROM pet")
    suspend fun deletePet()

    @Query("DELETE FROM growth_milestones")
    suspend fun deleteAllMilestones()

    @Query("DELETE FROM sync_state")
    suspend fun deleteAllSyncStates()
}
