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

package com.debugyu.kongi.domain.account.model

import java.time.Instant

/**
 * Where one domain's data on the device stands against a user's cloud backup.
 *
 * @property lastSyncedAt when the domain last matched the backup with nothing left to send, or
 *   null if it never has. Kept on the device, so it outlives the process.
 * @property isUpToDate whether the backup holds every change the domain made on the device: its
 *   sync runs and nothing waits to be sent, online or not. Known only while the process runs, so
 *   it is false until the sync starts. Every change made before now is in the backup while it is
 *   true, and every change made before [lastSyncedAt] either way.
 */
data class BackupSyncState(val lastSyncedAt: Instant?, val isUpToDate: Boolean) {
    companion object {
        /** A domain that has never matched the backup. */
        val NEVER_SYNCED = BackupSyncState(lastSyncedAt = null, isUpToDate = false)
    }
}
