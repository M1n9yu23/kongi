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

package com.debugyu.kongi.data.postcard.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.debugyu.kongi.data.postcard.entity.PostcardEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/** Queries over `postcard.db`. */
@Dao
internal interface PostcardDao {

    /** Emits every postcard, the latest week first, and again when the table changes. */
    @Query("SELECT * FROM postcards ORDER BY first_day DESC")
    fun observePostcards(): Flow<List<PostcardEntity>>

    /** Stores the postcard, unless there is one of that week. Returns -1 when there is. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfAbsent(postcard: PostcardEntity): Long

    @Query("UPDATE postcards SET is_read = 1 WHERE first_day IN (:firstDays)")
    suspend fun markRead(firstDays: Collection<LocalDate>)

    /** Empties `postcard.db`. A table added to the database is emptied here too. */
    @Query("DELETE FROM postcards")
    suspend fun deleteAll()
}
