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
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.domain.account.error.AccountError
import com.debugyu.kongi.domain.account.model.Account
import com.debugyu.kongi.domain.account.model.AccountState
import com.debugyu.kongi.domain.account.model.GoogleIdToken
import com.debugyu.kongi.domain.account.model.UserId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * An in-memory [AccountRepository] that follows the real contract, for tests.
 *
 * [state] can be read and replaced directly to arrange a scene. A sign-in signs in as
 * [signInAccount], unless [signInFailure] is set, which makes it fail without changing anything.
 * [tokens] records every token a sign-in was given.
 *
 * Signing out and deleting the account sign out; deleting all data leaves the state as it is.
 * Each fails without changing anything while its failure is set. [deleteAccountTokens] records
 * the tokens the deletions were given, and [deleteAllDataCalls] counts the data deletions.
 */
class FakeAccountRepository(initial: AccountState = AccountState.SignedOut) : AccountRepository {

    val state = MutableStateFlow(initial)

    var signInAccount = Account(UserId("user-1"), email = "kongi@example.com")

    var signInFailure: AccountError? = null

    val tokens = mutableListOf<GoogleIdToken>()

    var signOutFailure: AccountError? = null

    var deleteAccountFailure: AccountError? = null

    var deleteAllDataFailure: AccountError? = null

    val deleteAccountTokens = mutableListOf<GoogleIdToken>()

    var deleteAllDataCalls = 0
        private set

    override fun observeAccount(): Flow<AccountState> = state

    override suspend fun signInWithGoogle(token: GoogleIdToken): EmptyOutcome<AccountError> {
        tokens += token
        signInFailure?.let { return Outcome.Failure(it) }
        state.value = AccountState.SignedIn(signInAccount)
        return Outcome.Success(Unit)
    }

    override suspend fun signOut(): EmptyOutcome<AccountError> {
        signOutFailure?.let { return Outcome.Failure(it) }
        state.value = AccountState.SignedOut
        return Outcome.Success(Unit)
    }

    override suspend fun deleteAccount(token: GoogleIdToken): EmptyOutcome<AccountError> {
        deleteAccountTokens += token
        deleteAccountFailure?.let { return Outcome.Failure(it) }
        state.value = AccountState.SignedOut
        return Outcome.Success(Unit)
    }

    override suspend fun deleteAllData(): EmptyOutcome<AccountError> {
        deleteAllDataCalls++
        deleteAllDataFailure?.let { return Outcome.Failure(it) }
        return Outcome.Success(Unit)
    }
}
