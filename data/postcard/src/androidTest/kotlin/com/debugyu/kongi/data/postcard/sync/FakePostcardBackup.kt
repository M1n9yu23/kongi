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
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.domain.account.error.AccountError
import com.debugyu.kongi.domain.account.model.UserId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/** A [PostcardBackup] in memory that merges what it is sent, as the server does. */
internal class FakePostcardBackup(initial: PostcardBackupSnapshot) : PostcardBackup {

    /** What the server holds. Set it to act as another device. */
    val postcards = MutableStateFlow(initial)

    val uploads = MutableStateFlow<List<PostcardUpload>>(emptyList())

    val deletedUsers = MutableStateFlow<List<UserId>>(emptyList())

    /** Runs when an upload arrives and refuses it by throwing. */
    var onUpload: () -> Unit = {}

    override fun observe(userId: UserId): Flow<PostcardBackupSnapshot> = postcards

    override suspend fun upload(userId: UserId, upload: PostcardUpload) {
        uploads.update { it + upload }
        onUpload()
        postcards.update { now ->
            now.copy(
                cards = now.cards +
                    upload.cards.map { it.copy(isRead = false) }.associateBy { it.firstDay },
                readDays = now.readDays + upload.readDays,
                fromServer = true,
                hasPendingWrites = false,
            )
        }
    }

    override suspend fun delete(userId: UserId): EmptyOutcome<AccountError> {
        deletedUsers.update { it + userId }
        postcards.value = PostcardBackupSnapshot(fromServer = true, hasPendingWrites = false)
        return Outcome.Success(Unit)
    }
}
