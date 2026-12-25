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
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.domain.postcard.model.Postcard
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.time.LocalDate

/**
 * An in-memory [PostcardRepository] that follows the real contract, for tests.
 *
 * [postcards] can be read and replaced directly to arrange a scene. Set [writeFailure] to make every
 * write fail with that error without changing anything, the way a full disk would.
 */
class FakePostcardRepository(initialPostcards: List<Postcard> = emptyList()) : PostcardRepository {

    /** Every stored postcard, in the order they were added. */
    val postcards = MutableStateFlow(initialPostcards)

    /** When not null, every write fails with this error and stores nothing. */
    var writeFailure: DataError.Local? = null

    override fun observePostcards(): Flow<List<Postcard>> =
        postcards.map { list -> list.sortedByDescending { it.firstDay } }

    override suspend fun addPostcard(postcard: Postcard): EmptyOutcome<DataError.Local> = write {
        postcards.update { list ->
            if (list.any { it.firstDay == postcard.firstDay }) list else list + postcard
        }
    }

    override suspend fun markRead(firstDays: Set<LocalDate>): EmptyOutcome<DataError.Local> =
        write {
            postcards.update { list ->
                list.map { if (it.firstDay in firstDays) it.copy(isRead = true) else it }
            }
        }

    private inline fun write(block: () -> Unit): EmptyOutcome<DataError.Local> =
        writeFailure?.let { Outcome.Failure(it) } ?: run {
            block()
            Outcome.Success(Unit)
        }
}
