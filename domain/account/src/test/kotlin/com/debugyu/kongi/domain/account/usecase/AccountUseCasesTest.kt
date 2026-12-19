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

import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.doesNotContain
import assertk.assertions.isEqualTo
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.domain.account.error.AccountError
import com.debugyu.kongi.domain.account.model.AccountState
import com.debugyu.kongi.domain.account.model.GoogleIdToken
import com.debugyu.kongi.domain.account.repository.FakeAccountRepository
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

internal class AccountUseCasesTest {

    private val repository = FakeAccountRepository()

    @Test
    fun signIn_succeeds_emitsTheSignedInAccount() = runTest {
        ObserveAccountUseCase(repository)().test {
            assertThat(awaitItem()).isEqualTo(AccountState.SignedOut)

            val outcome = SignInWithGoogleUseCase(repository)(GoogleIdToken("token"))

            assertThat(outcome).isEqualTo(Outcome.Success(Unit))
            assertThat(awaitItem()).isEqualTo(AccountState.SignedIn(repository.signInAccount))
        }
        assertThat(repository.tokens).containsExactly(GoogleIdToken("token"))
    }

    @Test
    fun signIn_fails_returnsTheErrorAndStaysSignedOut() = runTest {
        repository.signInFailure = AccountError.NO_INTERNET

        val outcome = SignInWithGoogleUseCase(repository)(GoogleIdToken("token"))

        assertThat(outcome).isEqualTo(Outcome.Failure(AccountError.NO_INTERNET))
        assertThat(repository.state.value).isEqualTo(AccountState.SignedOut)
    }

    @Test
    fun signOut_signsOut() = runTest {
        repository.state.value = AccountState.SignedIn(repository.signInAccount)

        val outcome = SignOutUseCase(repository)()

        assertThat(outcome).isEqualTo(Outcome.Success(Unit))
        assertThat(repository.state.value).isEqualTo(AccountState.SignedOut)
    }

    @Test
    fun signOut_fails_staysSignedIn() = runTest {
        repository.state.value = AccountState.SignedIn(repository.signInAccount)
        repository.signOutFailure = AccountError.STORAGE

        val outcome = SignOutUseCase(repository)()

        assertThat(outcome).isEqualTo(Outcome.Failure(AccountError.STORAGE))
        assertThat(
            repository.state.value,
        ).isEqualTo(AccountState.SignedIn(repository.signInAccount))
    }

    @Test
    fun deleteAccount_passesTheConfirmingToken() = runTest {
        repository.state.value = AccountState.SignedIn(repository.signInAccount)

        val outcome = DeleteAccountUseCase(repository)(GoogleIdToken("token"))

        assertThat(outcome).isEqualTo(Outcome.Success(Unit))
        assertThat(repository.deleteAccountTokens).containsExactly(GoogleIdToken("token"))
        assertThat(repository.state.value).isEqualTo(AccountState.SignedOut)
    }

    @Test
    fun deleteAccount_fails_returnsTheError() = runTest {
        repository.deleteAccountFailure = AccountError.WRONG_ACCOUNT

        val outcome = DeleteAccountUseCase(repository)(GoogleIdToken("token"))

        assertThat(outcome).isEqualTo(Outcome.Failure(AccountError.WRONG_ACCOUNT))
    }

    @Test
    fun deleteAllData_keepsTheAccount() = runTest {
        repository.state.value = AccountState.SignedIn(repository.signInAccount)

        val outcome = DeleteAllDataUseCase(repository)()

        assertThat(outcome).isEqualTo(Outcome.Success(Unit))
        assertThat(repository.deleteAllDataCalls).isEqualTo(1)
        assertThat(
            repository.state.value,
        ).isEqualTo(AccountState.SignedIn(repository.signInAccount))
    }

    @Test
    fun token_toString_hidesTheToken() {
        assertThat(GoogleIdToken("secret-token").toString()).doesNotContain("secret-token")
    }
}
