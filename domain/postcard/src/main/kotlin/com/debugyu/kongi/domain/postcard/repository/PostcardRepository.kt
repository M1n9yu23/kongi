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

package com.debugyu.kongi.domain.postcard.repository

import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.EmptyOutcome
import com.debugyu.kongi.domain.postcard.model.Postcard
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/**
 * Keeps the postcards Kongi sent.
 *
 * The device's database is the source of truth: every write lands there before the call returns,
 * and the flow re-emits after a write that changes what it shows.
 */
interface PostcardRepository {

    /** Emits every postcard, the latest week first. */
    fun observePostcards(): Flow<List<Postcard>>

    /**
     * Stores [postcard]. If there is one with the same [Postcard.firstDay] already, that one stays as
     * it is and the call succeeds.
     */
    suspend fun addPostcard(postcard: Postcard): EmptyOutcome<DataError.Local>

    /** Marks the postcards that start on one of [firstDays] as read. Others are left alone. */
    suspend fun markRead(firstDays: Set<LocalDate>): EmptyOutcome<DataError.Local>
}
