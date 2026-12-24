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
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.debugyu.kongi.data.house.entity.AmbienceEntity
import com.debugyu.kongi.data.house.entity.CabinEntity
import com.debugyu.kongi.data.house.entity.OwnedItemEntity
import com.debugyu.kongi.data.house.entity.YardEntity
import kotlinx.coroutines.flow.Flow

/**
 * Queries over `house.db`. Every `Flow` re-emits when a table it reads changes.
 *
 * Reads that decide a write (`isOwned`, `getSpentLeafCount`) are meant to run inside the caller's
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

    /** Emits the saved effects, or null before the first save. */
    @Query("SELECT * FROM ambience WHERE id = ${AmbienceEntity.ONLY_ID}")
    fun observeAmbience(): Flow<AmbienceEntity?>

    /** Emits everything the user brought home, in no particular order. */
    @Query("SELECT * FROM owned_items")
    fun observeOwnedItems(): Flow<List<OwnedItemEntity>>

    /** Emits the leaves spent on every row, those of things this version does not know too. */
    @Query("SELECT COALESCE(SUM(leaves_spent), 0) FROM owned_items")
    fun observeSpentLeafCount(): Flow<Int>

    @Query("SELECT COALESCE(SUM(leaves_spent), 0) FROM owned_items")
    suspend fun getSpentLeafCount(): Int

    @Query("SELECT EXISTS(SELECT 1 FROM owned_items WHERE kind = :kind AND item = :item)")
    suspend fun isOwned(kind: String, item: String): Boolean

    @Insert
    suspend fun insertOwnedItem(item: OwnedItemEntity)

    @Upsert
    suspend fun upsertCabin(cabin: CabinEntity)

    @Upsert
    suspend fun upsertYard(yard: YardEntity)

    @Upsert
    suspend fun upsertAmbience(ambience: AmbienceEntity)

    /**
     * Empties every table of `house.db` in one transaction, so the device never keeps half of the
     * house. A table added to the database is added here too.
     */
    @Transaction
    suspend fun deleteAll() {
        deleteAllOwnedItems()
        deleteCabin()
        deleteYard()
        deleteAmbience()
    }

    @Query("DELETE FROM owned_items")
    suspend fun deleteAllOwnedItems()

    @Query("DELETE FROM cabin")
    suspend fun deleteCabin()

    @Query("DELETE FROM yard")
    suspend fun deleteYard()

    @Query("DELETE FROM ambience")
    suspend fun deleteAmbience()
}
