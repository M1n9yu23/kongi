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

package com.debugyu.kongi.data.postcard.repository

import com.debugyu.kongi.core.database.storageCall
import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.EmptyOutcome
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.data.postcard.dao.PostcardDao
import com.debugyu.kongi.data.postcard.mapper.toEntity
import com.debugyu.kongi.data.postcard.mapper.toPostcard
import com.debugyu.kongi.domain.postcard.model.Postcard
import com.debugyu.kongi.domain.postcard.repository.PostcardRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import timber.log.Timber
import java.time.LocalDate
import javax.inject.Inject

/**
 * [PostcardRepository] over `postcard.db`.
 *
 * Unscoped: all state lives in the database, and Room notifies every flow on it whichever
 * instance wrote.
 */
internal class RoomPostcardRepository @Inject constructor(private val dao: PostcardDao) :
    PostcardRepository {

    override fun observePostcards(): Flow<List<Postcard>> =
        dao.observePostcards().map { rows -> rows.map { it.toPostcard() } }.distinctUntilChanged()

    override suspend fun addPostcard(postcard: Postcard): EmptyOutcome<DataError.Local> =
        storageCall(SUBJECT) {
            if (dao.insertIfAbsent(postcard.toEntity()) != ALREADY_THERE) {
                Timber.i("%s부터 한 주의 엽서가 왔어요 (%s)", postcard.firstDay, postcard.place)
            }
            Outcome.Success(Unit)
        }

    override suspend fun markRead(firstDays: Set<LocalDate>): EmptyOutcome<DataError.Local> =
        storageCall(SUBJECT) {
            dao.markRead(firstDays)
            Outcome.Success(Unit)
        }

    private companion object {
        const val SUBJECT = "엽서"

        /** The row id Room returns for an insert that was ignored. */
        const val ALREADY_THERE = -1L
    }
}
