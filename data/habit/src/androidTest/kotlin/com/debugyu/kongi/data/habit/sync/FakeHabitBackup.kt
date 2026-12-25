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

package com.debugyu.kongi.data.habit.sync

import com.debugyu.kongi.core.domain.EmptyOutcome
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.domain.account.error.AccountError
import com.debugyu.kongi.domain.account.model.UserId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.onSubscription
import kotlinx.coroutines.flow.update
import java.time.Instant

/**
 * A [HabitBackup] a test drives: it emits the snapshots the test sends, and records every upload.
 * A non-null [uploadFailure] makes uploads fail; the documents in [refused] are refused, as the
 * security rules would, while the others are stored. A deletion is recorded in [deletedUsers], or
 * fails with [deleteFailure] while it is set.
 */
internal class FakeHabitBackup : HabitBackup {

    private val snapshots = MutableSharedFlow<HabitBackupSnapshot>(replay = 1)

    val listenedFrom = MutableStateFlow<List<Instant?>>(emptyList())

    val uploads = MutableStateFlow<List<HabitUpload>>(emptyList())

    @Volatile
    var uploadFailure: Exception? = null

    @Volatile
    var refused: Set<String> = emptySet()

    val deletedUsers = MutableStateFlow<List<UserId>>(emptyList())

    @Volatile
    var deleteFailure: AccountError? = null

    suspend fun emit(snapshot: HabitBackupSnapshot) {
        snapshots.emit(snapshot)
    }

    override fun observe(userId: UserId, after: Instant?): Flow<HabitBackupSnapshot> =
        snapshots.onSubscription { listenedFrom.update { it + after } }

    override suspend fun upload(userId: UserId, uploads: List<HabitUpload>): Set<String> {
        uploadFailure?.let { throw it }
        // Decided before the upload shows, or a test that waits for it could change the answer.
        val answer = uploads.map { it.syncId }.filter { it in refused }.toSet()
        this.uploads.update { it + uploads }
        return answer
    }

    override suspend fun deleteAll(userId: UserId): EmptyOutcome<AccountError> {
        deleteFailure?.let { return Outcome.Failure(it) }
        deletedUsers.update { it + userId }
        return Outcome.Success(Unit)
    }
}
