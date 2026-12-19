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
import com.debugyu.kongi.domain.account.error.AccountError
import com.debugyu.kongi.domain.account.model.BackupSyncState
import com.debugyu.kongi.domain.account.model.UserId
import kotlinx.coroutines.flow.Flow

/**
 * The extension point every data module that copies its data to the account's cloud backup
 * contributes into a set. Each one syncs on its own; the account only reads how far each got.
 */
interface CloudBackupParticipant {

    /** Emits where this domain's data on the device stands against [userId]'s backup. */
    fun observeSyncState(userId: UserId): Flow<BackupSyncState>

    /**
     * Deletes this domain's documents from [userId]'s backup and returns once the server has
     * deleted them. The caller has closed the cloud backup session first; the call waits for this
     * domain's sync to stop, so no write of it lands after the deletion.
     *
     * Fails with [AccountError.NO_INTERNET] when the server cannot be reached, before anything is
     * deleted or while some deletions wait to be sent; those are sent once the device is back
     * online, and calling again deletes the rest.
     */
    suspend fun deleteBackup(userId: UserId): EmptyOutcome<AccountError>
}
