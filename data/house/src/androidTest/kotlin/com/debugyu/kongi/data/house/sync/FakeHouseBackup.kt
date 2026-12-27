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
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.domain.account.error.AccountError
import com.debugyu.kongi.domain.account.model.UserId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/** A [HouseBackup] in memory that merges what it is sent, as the server does. */
internal class FakeHouseBackup(initial: HouseBackupSnapshot) : HouseBackup {

    /** What the server holds. Set it to act as another device. */
    val house = MutableStateFlow(initial)

    val uploads = MutableStateFlow<List<HouseRows>>(emptyList())

    val deletedUsers = MutableStateFlow<List<UserId>>(emptyList())

    /** How many of the next uploads to refuse, storing nothing. */
    var refusals = 0

    override fun observe(userId: UserId): Flow<HouseBackupSnapshot> = house

    override suspend fun upload(userId: UserId, rows: HouseRows) {
        uploads.update { it + rows }
        check(refusals-- <= 0) { "refused" }
        house.update { now ->
            now.copy(
                cabin = rows.cabin?.let { BackupArrangement(it.updatedAt, it) } ?: now.cabin,
                yard = rows.yard?.let { BackupArrangement(it.updatedAt, it) } ?: now.yard,
                ambience = rows.ambience?.let { BackupArrangement(it.updatedAt, it) }
                    ?: now.ambience,
                ownedItems = (now.ownedItems + rows.ownedItems)
                    .associateBy { it.kind to it.item }.values.toList(),
                givenSnacks = (now.givenSnacks + rows.givenSnacks).distinctBy { it.id },
                fromServer = true,
                hasPendingWrites = false,
            )
        }
    }

    override suspend fun delete(userId: UserId): EmptyOutcome<AccountError> {
        deletedUsers.update { it + userId }
        house.value = HouseBackupSnapshot(fromServer = true, hasPendingWrites = false)
        return Outcome.Success(Unit)
    }
}
