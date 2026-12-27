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

package com.debugyu.kongi.data.pet.sync

import com.debugyu.kongi.core.domain.EmptyOutcome
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.domain.account.error.AccountError
import com.debugyu.kongi.domain.account.model.UserId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/**
 * A [PetBackup] that acts like the server: an upload merges into [document] field by field, so a
 * rename time it leaves out stays, and is emitted again as confirmed; a deletion empties it. [uploads] records every upload and
 * [deletedUsers] every deletion.
 */
internal class FakePetBackup(initial: PetBackupSnapshot) : PetBackup {

    val document = MutableStateFlow(initial)

    val uploads = MutableStateFlow<List<PetUpload>>(emptyList())

    val deletedUsers = MutableStateFlow<List<UserId>>(emptyList())

    override fun observe(userId: UserId): Flow<PetBackupSnapshot> = document

    override suspend fun upload(userId: UserId, upload: PetUpload) {
        uploads.update { it + upload }
        document.update {
            val keptRenamedAt = it.pet?.renamedAt ?: 0
            PetBackupSnapshot(
                pet = upload.pet
                    ?.run { if (renamedAt > 0) this else copy(renamedAt = keptRenamedAt) }
                    ?: it.pet,
                milestones = it.milestones + upload.milestones,
                fromServer = true,
                hasPendingWrites = false,
            )
        }
    }

    override suspend fun delete(userId: UserId): EmptyOutcome<AccountError> {
        deletedUsers.update { it + userId }
        document.value = PetBackupSnapshot(
            pet = null,
            milestones = emptyMap(),
            fromServer = true,
            hasPendingWrites = false,
        )
        return Outcome.Success(Unit)
    }
}
