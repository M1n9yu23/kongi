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
import com.debugyu.kongi.domain.account.error.AccountError
import com.debugyu.kongi.domain.account.model.UserId
import kotlinx.coroutines.flow.Flow
import java.time.Instant

/** The habits in one user's cloud backup. */
internal interface HabitBackup {

    /**
     * Emits the documents written after [after], or every document when it is null, and again on
     * every change until cancelled. A document the device wrote itself and the server has not
     * confirmed yet is left out. Fails when the backup cannot be read, such as when it refuses
     * the user.
     */
    fun observe(userId: UserId, after: Instant?): Flow<HabitBackupSnapshot>

    /**
     * Writes [uploads] and returns once the server has answered every one. Offline, it waits until
     * the device is back online. Each document is written on its own, so one the server refuses
     * does not hold back the rest.
     *
     * @return the sync ids of the documents the server refused, as its security rules do with a
     *   change older than the one it holds; every other document was stored. Fails when a write
     *   failed for any other reason.
     */
    suspend fun upload(userId: UserId, uploads: List<HabitUpload>): Set<String>

    /**
     * Deletes every habit document of [userId], once the writes this device already sent are
     * stored, so none of them lands after the deletion. Fails with [AccountError.NO_INTERNET]
     * when the server cannot be reached in time.
     */
    suspend fun deleteAll(userId: UserId): EmptyOutcome<AccountError>
}
