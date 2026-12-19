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

import com.debugyu.kongi.domain.account.model.UserId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Whether the cloud backup session may open for a user.
 *
 * [UserDataEraser] closes it while it deletes the user's data, so that no sync receives or sends
 * meanwhile. A user whose session it ended stays shut out until they sign in again: the sign-in
 * service reports the end a moment later than the eraser finishes, and a sync opened in between
 * could bring back what was just deleted.
 *
 * A class of its own, because the session the syncs read cannot depend on the eraser, which
 * depends on the syncs.
 */
@Singleton
internal class CloudBackupGate @Inject constructor() {

    /**
     * Both parts in one flow, so that a reader never sees one updated and the other not: two
     * flows combined could show the gate open again while the user is not yet shut out.
     */
    private data class Gate(val isOpen: Boolean, val endedSessions: Set<UserId>)

    private val gate = MutableStateFlow(Gate(isOpen = true, endedSessions = emptySet()))

    /** Emits whether a sync for [user] may run, again whenever that changes. */
    fun isOpenFor(user: UserId): Flow<Boolean> =
        gate.map { it.isOpen && user !in it.endedSessions }.distinctUntilChanged()

    fun close() {
        gate.update { it.copy(isOpen = false) }
    }

    fun open() {
        gate.update { it.copy(isOpen = true) }
    }

    /** Shuts [user] out until [signedIn] lets them back. */
    fun endSession(user: UserId) {
        gate.update { it.copy(endedSessions = it.endedSessions + user) }
    }

    /** Lets [user] sync again after signing in. */
    fun signedIn(user: UserId) {
        gate.update { it.copy(endedSessions = it.endedSessions - user) }
    }
}
