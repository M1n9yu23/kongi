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

package com.debugyu.kongi.data.house.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.debugyu.kongi.data.house.entity.AmbienceEntity
import com.debugyu.kongi.data.house.entity.CabinEntity
import com.debugyu.kongi.data.house.entity.GivenSnackEntity
import com.debugyu.kongi.data.house.entity.HouseSyncStateEntity
import com.debugyu.kongi.data.house.entity.OwnedItemEntity
import com.debugyu.kongi.data.house.entity.YardEntity
import kotlinx.coroutines.flow.Flow

/**
 * Queries over `house.db`. Every `Flow` re-emits when a table it reads changes.
 *
 * Reads that decide a write (every `get…` and `isOwned`) are meant to run inside the caller's
 * transaction together with that write.
 */
@Dao
internal interface HouseDao {

    /** Emits the saved cabin, or null before the first save. */
    @Query("SELECT * FROM cabin WHERE id = ${CabinEntity.ONLY_ID}")
    fun observeCabin(): Flow<CabinEntity?>

    /** Emits the saved yard, or null before the first save. */
    @Query("SELECT * FROM yard WHERE id = ${YardEntity.ONLY_ID}")
    fun observeYard(): Flow<YardEntity?>

    /** Emits the saved air, or null before the first save. */
    @Query("SELECT * FROM ambience WHERE id = ${AmbienceEntity.ONLY_ID}")
    fun observeAmbience(): Flow<AmbienceEntity?>

    @Query("SELECT * FROM cabin WHERE id = ${CabinEntity.ONLY_ID}")
    suspend fun getCabin(): CabinEntity?

    @Query("SELECT * FROM yard WHERE id = ${YardEntity.ONLY_ID}")
    suspend fun getYard(): YardEntity?

    @Query("SELECT * FROM ambience WHERE id = ${AmbienceEntity.ONLY_ID}")
    suspend fun getAmbience(): AmbienceEntity?

    /** Emits everything the user brought home, in no particular order. */
    @Query("SELECT * FROM owned_items")
    fun observeOwnedItems(): Flow<List<OwnedItemEntity>>

    @Query("SELECT * FROM owned_items")
    suspend fun getOwnedItems(): List<OwnedItemEntity>

    /** Emits every snack given, in no particular order. */
    @Query("SELECT * FROM given_snacks")
    fun observeGivenSnacks(): Flow<List<GivenSnackEntity>>

    @Query("SELECT * FROM given_snacks")
    suspend fun getGivenSnacks(): List<GivenSnackEntity>

    /** Emits the leaves spent on every thing and every snack, those of things this version does not know too. */
    @Query(SPENT_LEAVES)
    fun observeSpentLeafCount(): Flow<Int>

    @Query(SPENT_LEAVES)
    suspend fun getSpentLeafCount(): Int

    @Query("SELECT EXISTS(SELECT 1 FROM owned_items WHERE kind = :kind AND item = :item)")
    suspend fun isOwned(kind: String, item: String): Boolean

    /** Returns the leaves paid for the item, or null when the user does not have it. */
    @Query("SELECT leaves_spent FROM owned_items WHERE kind = :kind AND item = :item")
    suspend fun getLeavesSpentOn(kind: String, item: String): Int?

    @Insert
    suspend fun insertOwnedItem(item: OwnedItemEntity)

    /** Stores the item, replacing what was paid for it if the user already has it. */
    @Upsert
    suspend fun upsertOwnedItem(item: OwnedItemEntity)

    /** As [upsertOwnedItem], for each of [items]. */
    @Upsert
    suspend fun upsertOwnedItems(items: List<OwnedItemEntity>)

    @Insert
    suspend fun insertGivenSnack(snack: GivenSnackEntity)

    /** Stores the snacks whose id is not stored yet. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertGivenSnacksIfAbsent(snacks: List<GivenSnackEntity>)

    @Upsert
    suspend fun upsertCabin(cabin: CabinEntity)

    @Upsert
    suspend fun upsertYard(yard: YardEntity)

    @Upsert
    suspend fun upsertAmbience(ambience: AmbienceEntity)

    /** Emits [HouseSyncStateEntity.lastSyncedAt] of the user, or null when there is none. */
    @Query("SELECT last_synced_at FROM sync_state WHERE user_id = :userId")
    fun observeLastSyncedAt(userId: String): Flow<Long?>

    /** Stores [state] unless the user has one. Returns whether it did as a row id, -1 if not. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSyncStateIfAbsent(state: HouseSyncStateEntity): Long

    @Upsert
    suspend fun upsertSyncState(state: HouseSyncStateEntity)

    /**
     * Empties every table of `house.db` in one transaction, so the device never keeps half of the
     * house. A table added to the database is added here too.
     */
    @Transaction
    suspend fun deleteAll() {
        deleteAllOwnedItems()
        deleteAllGivenSnacks()
        deleteCabin()
        deleteYard()
        deleteAmbience()
        deleteAllSyncStates()
    }

    @Query("DELETE FROM owned_items")
    suspend fun deleteAllOwnedItems()

    @Query("DELETE FROM given_snacks")
    suspend fun deleteAllGivenSnacks()

    @Query("DELETE FROM cabin")
    suspend fun deleteCabin()

    @Query("DELETE FROM yard")
    suspend fun deleteYard()

    @Query("DELETE FROM ambience")
    suspend fun deleteAmbience()

    @Query("DELETE FROM sync_state")
    suspend fun deleteAllSyncStates()

    private companion object {
        const val SPENT_LEAVES =
            "SELECT (SELECT COALESCE(SUM(leaves_spent), 0) FROM owned_items) + " +
                "(SELECT COALESCE(SUM(leaves_spent), 0) FROM given_snacks)"
    }
}
