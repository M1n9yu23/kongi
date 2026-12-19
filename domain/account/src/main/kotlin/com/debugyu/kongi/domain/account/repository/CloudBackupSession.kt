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

package com.debugyu.kongi.domain.account.repository

import com.debugyu.kongi.domain.account.model.UserId
import kotlinx.coroutines.flow.Flow

/** Decides when the device copies its data to and from the signed-in account's cloud backup. */
interface CloudBackupSession {

    /**
     * Emits the user whose backup the device should sync with now, or null while it should not:
     * nobody is signed in, or the backup is turned off. Emits again only when that changes.
     */
    fun observeBackupUser(): Flow<UserId?>
}
