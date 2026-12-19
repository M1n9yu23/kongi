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

package com.debugyu.kongi.domain.account

import com.debugyu.kongi.core.domain.EmptyOutcome
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.domain.account.error.AccountError
import com.debugyu.kongi.domain.account.model.BackupSyncState
import com.debugyu.kongi.domain.account.model.UserId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/**
 * A [CloudBackupParticipant] whose state per user a test sets in [syncStates]; a user without one
 * has never synced. A backup deletion is recorded in [deletedBackups], or fails with
 * [deleteFailure] while it is set. [onDelete] runs as a deletion starts, for a test that checks
 * what else has happened by then or holds the deletion up.
 */
class FakeCloudBackupParticipant : CloudBackupParticipant {

    val syncStates = MutableStateFlow<Map<UserId, BackupSyncState>>(emptyMap())

    val deletedBackups = mutableListOf<UserId>()

    var deleteFailure: AccountError? = null

    var onDelete: suspend () -> Unit = {}

    override fun observeSyncState(userId: UserId): Flow<BackupSyncState> =
        syncStates.map { it[userId] ?: BackupSyncState.NEVER_SYNCED }

    override suspend fun deleteBackup(userId: UserId): EmptyOutcome<AccountError> {
        onDelete()
        deleteFailure?.let { return Outcome.Failure(it) }
        deletedBackups += userId
        return Outcome.Success(Unit)
    }
}
