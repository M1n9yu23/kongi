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

package com.debugyu.kongi.data.account.repository

import com.debugyu.kongi.core.domain.EmptyOutcome
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.data.account.UserDataEraser
import com.debugyu.kongi.domain.account.error.AccountError
import com.debugyu.kongi.domain.account.model.AccountState
import com.debugyu.kongi.domain.account.model.GoogleIdToken
import com.debugyu.kongi.domain.account.repository.AccountRepository
import dagger.Lazy
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/**
 * The account of a build without a Firebase configuration, where Firebase never started: nobody
 * can sign in, and the screens hide the way to. Deleting all data still deletes the device data,
 * which is all there is.
 */
internal class UnavailableAccountRepository(private val eraser: Lazy<UserDataEraser>) :
    AccountRepository {

    override fun observeAccount(): Flow<AccountState> = flowOf(AccountState.Unavailable)

    override suspend fun signInWithGoogle(token: GoogleIdToken): EmptyOutcome<AccountError> =
        Outcome.Failure(AccountError.UNKNOWN)

    override suspend fun signOut(): EmptyOutcome<AccountError> =
        Outcome.Failure(AccountError.UNKNOWN)

    override suspend fun deleteAccount(token: GoogleIdToken): EmptyOutcome<AccountError> =
        Outcome.Failure(AccountError.UNKNOWN)

    override suspend fun deleteAllData(): EmptyOutcome<AccountError> =
        eraser.get().deleteAllData(user = null)
}
