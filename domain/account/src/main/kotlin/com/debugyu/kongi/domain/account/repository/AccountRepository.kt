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

import com.debugyu.kongi.core.domain.EmptyOutcome
import com.debugyu.kongi.domain.account.error.AccountError
import com.debugyu.kongi.domain.account.model.AccountState
import com.debugyu.kongi.domain.account.model.GoogleIdToken
import kotlinx.coroutines.flow.Flow

/**
 * Owns the session: who is signed in. The sign-in service keeps the session on the device, so it
 * outlives the process until the user signs out.
 *
 * It also owns the end of the user's data. Signing out, deleting the account and deleting all
 * data close the cloud backup session first, so no sync writes while they run, and reopen it when
 * they end, whether they succeeded or not. Each runs to its end even if the caller is cancelled,
 * and only one runs at a time.
 */
interface AccountRepository {

    /**
     * Emits the current state as soon as it is known, then again on every sign-in and sign-out.
     * A build that cannot sign in emits [AccountState.Unavailable] and nothing after it.
     */
    fun observeAccount(): Flow<AccountState>

    /**
     * Signs in with the account [token] was issued for. On success [observeAccount] emits the
     * signed-in account; on failure the state stays as it was.
     */
    suspend fun signInWithGoogle(token: GoogleIdToken): EmptyOutcome<AccountError>

    /**
     * Deletes the user's data from the device, then signs out. The backup keeps the data, so
     * signing in again brings it back; changes the backup has not received yet are lost.
     *
     * Fails with [AccountError.STORAGE] when the device data could not be deleted; the user stays
     * signed in, and the backup fills in again whatever was deleted.
     */
    suspend fun signOut(): EmptyOutcome<AccountError>

    /**
     * Confirms the signed-in user with [token], issued for the account they picked again, then
     * deletes their backup, the account itself, and their data on the device, in that order.
     * Confirming first means the sign-in service never refuses the deletion as too long after the
     * last sign-in, once the backup is already gone.
     *
     * Fails with [AccountError.WRONG_ACCOUNT] when [token] is for another account, and with
     * [AccountError.NO_INTERNET] or [AccountError.UNKNOWN] when a step could not be done; nothing
     * after that step happens, and calling again carries on.
     */
    suspend fun deleteAccount(token: GoogleIdToken): EmptyOutcome<AccountError>

    /**
     * Deletes the user's data from the device and, when signed in, from the backup too, so that
     * the next sync does not bring it back. The account stays signed in.
     *
     * Fails with [AccountError.NO_INTERNET] or [AccountError.UNKNOWN] when the backup could not be
     * deleted, before the device data is touched, and with [AccountError.STORAGE] when the device
     * data could not be deleted.
     */
    suspend fun deleteAllData(): EmptyOutcome<AccountError>
}
