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

import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import com.debugyu.kongi.core.remoteconfig.FakeFeatureFlags
import com.debugyu.kongi.core.remoteconfig.FeatureFlag
import com.debugyu.kongi.domain.account.model.Account
import com.debugyu.kongi.domain.account.model.AccountState
import com.debugyu.kongi.domain.account.model.UserId
import com.debugyu.kongi.domain.account.repository.FakeAccountRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

internal class AccountCloudBackupSessionTest {

    private val accounts = FakeAccountRepository()
    private val featureFlags = FakeFeatureFlags()
    private val gate = CloudBackupGate()
    private val session = AccountCloudBackupSession(accounts, featureFlags, gate)

    @Test
    fun signedOut_emitsNull() = runTest {
        assertThat(session.observeBackupUser().first()).isNull()
    }

    @Test
    fun unavailable_emitsNull() = runTest {
        accounts.state.value = AccountState.Unavailable

        assertThat(session.observeBackupUser().first()).isNull()
    }

    @Test
    fun signedInWithBackupOn_emitsTheUser() = runTest {
        accounts.state.value = AccountState.SignedIn(ACCOUNT)

        assertThat(session.observeBackupUser().first()).isEqualTo(ACCOUNT.userId)
    }

    @Test
    fun backupTurnedOffRemotely_stopsAndResumesTheSync() = runTest {
        accounts.state.value = AccountState.SignedIn(ACCOUNT)

        session.observeBackupUser().test {
            assertThat(awaitItem()).isEqualTo(ACCOUNT.userId)
            featureFlags.set(FeatureFlag.CLOUD_BACKUP, enabled = false)
            assertThat(awaitItem()).isNull()
            featureFlags.set(FeatureFlag.CLOUD_BACKUP, enabled = true)
            assertThat(awaitItem()).isEqualTo(ACCOUNT.userId)
        }
    }

    @Test
    fun gateClosed_stopsAndResumesTheSync() = runTest {
        accounts.state.value = AccountState.SignedIn(ACCOUNT)

        session.observeBackupUser().test {
            assertThat(awaitItem()).isEqualTo(ACCOUNT.userId)
            gate.close()
            assertThat(awaitItem()).isNull()
            gate.open()
            assertThat(awaitItem()).isEqualTo(ACCOUNT.userId)
        }
    }

    @Test
    fun sessionEnded_staysShutUntilSignedInAgain() = runTest {
        accounts.state.value = AccountState.SignedIn(ACCOUNT)

        session.observeBackupUser().test {
            assertThat(awaitItem()).isEqualTo(ACCOUNT.userId)
            // The sign-in service has not reported the end yet.
            gate.endSession(ACCOUNT.userId)
            assertThat(awaitItem()).isNull()
            accounts.state.value = AccountState.SignedOut
            accounts.state.value = AccountState.SignedIn(ACCOUNT)
            expectNoEvents()
            gate.signedIn(ACCOUNT.userId)
            assertThat(awaitItem()).isEqualTo(ACCOUNT.userId)
        }
    }

    @Test
    fun sessionEndedWhileClosed_neverOpensOnTheWayOut() = runTest {
        accounts.state.value = AccountState.SignedIn(ACCOUNT)

        session.observeBackupUser().test {
            assertThat(awaitItem()).isEqualTo(ACCOUNT.userId)
            gate.close()
            assertThat(awaitItem()).isNull()
            gate.endSession(ACCOUNT.userId)
            gate.open()
            expectNoEvents()
        }
    }

    @Test
    fun sessionEnded_otherUser_syncs() = runTest {
        gate.endSession(UserId("someone-else"))
        accounts.state.value = AccountState.SignedIn(ACCOUNT)

        assertThat(session.observeBackupUser().first()).isEqualTo(ACCOUNT.userId)
    }

    private companion object {
        val ACCOUNT = Account(UserId("user-1"), email = null)
    }
}
