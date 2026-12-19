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

package com.debugyu.kongi.domain.account.usecase

import com.debugyu.kongi.domain.account.CloudBackupParticipant
import com.debugyu.kongi.domain.account.model.BackupSyncState
import com.debugyu.kongi.domain.account.model.UserId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOf
import java.time.Instant
import javax.inject.Inject

/**
 * Emits when everything on the device was last backed up to [UserId]'s account, or null if some
 * of it never has been. Every change made before the time is in the backup.
 *
 * Each domain syncs on its own and records a time only when it has something to do, so a domain
 * that has stayed up to date may hold an old time while another just synced. While every domain is
 * up to date, the whole backup is as recent as the latest of their times. Otherwise it is only as
 * recent as the earliest time among the domains that are not: the up-to-date ones have sent
 * everything, so the others decide.
 */
class ObserveLastBackupUseCase @Inject constructor(
    private val participants: Set<@JvmSuppressWildcards CloudBackupParticipant>,
) {

    operator fun invoke(userId: UserId): Flow<Instant?> {
        if (participants.isEmpty()) return flowOf(null)
        return combine(participants.map { it.observeSyncState(userId) }) { states ->
            lastBackup(states.asList())
        }.distinctUntilChanged()
    }

    private fun lastBackup(states: List<BackupSyncState>): Instant? {
        val times = states.map { it.lastSyncedAt ?: return null }
        val behind = states.filterNot { it.isUpToDate }.mapNotNull { it.lastSyncedAt }
        return behind.minOrNull() ?: times.max()
    }
}
