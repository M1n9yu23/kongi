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

package com.debugyu.kongi.data.postcard

import com.debugyu.kongi.core.database.storageCall
import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.EmptyOutcome
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.data.postcard.dao.PostcardDao
import com.debugyu.kongi.data.postcard.sync.PostcardCloudSync
import com.debugyu.kongi.domain.account.UserDataParticipant
import timber.log.Timber
import javax.inject.Inject

/**
 * Deletes every postcard, with the habit names written on them, and the sync's own state from
 * `postcard.db`, once the sync has stopped, so it cannot bring them back.
 */
internal class PostcardUserDataParticipant @Inject constructor(
    private val sync: PostcardCloudSync,
    private val dao: PostcardDao,
) : UserDataParticipant {

    override suspend fun clearUserData(): EmptyOutcome<DataError.Local> = storageCall("엽서") {
        sync.whileStopped { dao.deleteAll() }
        Timber.i("기기의 엽서를 지웠어요")
        Outcome.Success(Unit)
    }
}
