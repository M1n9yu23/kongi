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

package com.debugyu.kongi.data.house.sync

import com.debugyu.kongi.core.domain.EmptyOutcome
import com.debugyu.kongi.domain.account.error.AccountError
import com.debugyu.kongi.domain.account.model.UserId
import kotlinx.coroutines.flow.Flow

/** Kongi's house in one user's cloud backup. */
internal interface HouseBackup {

    /**
     * Emits the house, and again on every change until cancelled. Fails when the backup cannot be
     * read, such as when it refuses the user.
     */
    fun observe(userId: UserId): Flow<HouseBackupSnapshot>

    /**
     * Writes [rows] and returns once the server has stored them. What is null or not listed stays in
     * the backup as it is. Fails when the server refuses any of it.
     */
    suspend fun upload(userId: UserId, rows: HouseRows)

    /**
     * Deletes the house of [userId], once the writes this device already sent are stored, so none of
     * them lands after the deletion. Fails with [AccountError.NO_INTERNET] when the server cannot be
     * reached in time.
     */
    suspend fun delete(userId: UserId): EmptyOutcome<AccountError>
}
