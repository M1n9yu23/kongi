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

package com.debugyu.kongi.data.postcard.sync

import com.debugyu.kongi.core.domain.EmptyOutcome
import com.debugyu.kongi.domain.account.error.AccountError
import com.debugyu.kongi.domain.account.model.UserId
import kotlinx.coroutines.flow.Flow

/** The postcards in one user's cloud backup. */
internal interface PostcardBackup {

    /**
     * Emits every postcard, and again on every change until cancelled. Fails when the backup cannot
     * be read, such as when it refuses the user.
     */
    fun observe(userId: UserId): Flow<PostcardBackupSnapshot>

    /**
     * Adds [upload] and returns once the server has stored it. Fails when the server refuses any of
     * it, as it does a postcard of a week that has another one by then.
     */
    suspend fun upload(userId: UserId, upload: PostcardUpload)

    /**
     * Deletes the postcards of [userId], once the writes this device already sent are stored, so none
     * of them lands after the deletion. Fails with [AccountError.NO_INTERNET] when the server cannot
     * be reached in time.
     */
    suspend fun delete(userId: UserId): EmptyOutcome<AccountError>
}
