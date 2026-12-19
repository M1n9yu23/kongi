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

package com.debugyu.kongi.data.account

import com.debugyu.kongi.core.remoteconfig.FeatureFlag
import com.debugyu.kongi.core.remoteconfig.FeatureFlags
import com.debugyu.kongi.domain.account.model.AccountState
import com.debugyu.kongi.domain.account.model.UserId
import com.debugyu.kongi.domain.account.repository.AccountRepository
import com.debugyu.kongi.domain.account.repository.CloudBackupSession
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Syncs with the signed-in user's backup while [FeatureFlag.CLOUD_BACKUP] is on and [gate] is
 * open. Turning the flag off remotely stops every sync at once, which keeps the Firestore traffic
 * within the free quota; the gate closes while the user's data is being deleted.
 */
@OptIn(ExperimentalCoroutinesApi::class)
internal class AccountCloudBackupSession @Inject constructor(
    private val accounts: AccountRepository,
    private val featureFlags: FeatureFlags,
    private val gate: CloudBackupGate,
) : CloudBackupSession {

    override fun observeBackupUser(): Flow<UserId?> = combine(
        featureFlags.observe(FeatureFlag.CLOUD_BACKUP),
        accounts.observeAccount(),
    ) { backupEnabled, account ->
        (account as? AccountState.SignedIn)?.account?.userId?.takeIf { backupEnabled }
    }
        .flatMapLatest { user ->
            if (user == null) {
                flowOf(null)
            } else {
                gate.isOpenFor(user).map { isOpen -> user.takeIf { isOpen } }
            }
        }
        .distinctUntilChanged()
}
