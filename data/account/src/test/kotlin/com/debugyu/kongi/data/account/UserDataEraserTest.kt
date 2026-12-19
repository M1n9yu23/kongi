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

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.EmptyOutcome
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.domain.account.FakeCloudBackupParticipant
import com.debugyu.kongi.domain.account.FakeUserDataParticipant
import com.debugyu.kongi.domain.account.error.AccountError
import com.debugyu.kongi.domain.account.model.GoogleIdToken
import com.debugyu.kongi.domain.account.model.UserId
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
internal class UserDataEraserTest {

    private val steps = mutableListOf<String>()
    private val gate = CloudBackupGate()
    private val habits = FakeUserDataParticipant().apply { onClear = { step("clear habits") } }
    private val pet = FakeUserDataParticipant().apply { onClear = { step("clear pet") } }
    private val habitBackup = FakeCloudBackupParticipant().apply {
        onDelete = { step("delete habit backup") }
    }
    private val petBackup = FakeCloudBackupParticipant().apply {
        onDelete = { step("delete pet backup") }
    }
    private val service = FakeSignInService()

    @Test
    fun signOut_clearsTheDeviceThenEndsTheSession() = runTest {
        val outcome = eraser().signOut(service)

        assertThat(outcome).isEqualTo(Outcome.Success(Unit))
        assertThat(steps).containsExactly("clear habits", "clear pet", "sign out")
        assertThat(gate.isOpenFor(OTHER_USER).first()).isTrue()
    }

    @Test
    fun signOut_shutsTheUserOutOfTheBackupUntilTheySignInAgain() = runTest {
        eraser().signOut(service)

        assertThat(gate.isOpenFor(USER).first()).isFalse()
        gate.signedIn(USER)
        assertThat(gate.isOpenFor(USER).first()).isTrue()
    }

    @Test
    fun deleteAccount_shutsTheUserOutOfTheBackup() = runTest {
        eraser().deleteAccount(service, TOKEN)

        assertThat(gate.isOpenFor(USER).first()).isFalse()
    }

    @Test
    fun deleteAllData_keepsTheUserSyncing() = runTest {
        eraser().deleteAllData(USER)

        assertThat(gate.isOpenFor(USER).first()).isTrue()
    }

    @Test
    fun signOut_deviceNotCleared_staysSignedInAndClearsTheRest() = runTest {
        habits.failure = DataError.Local.UNKNOWN

        val outcome = eraser().signOut(service)

        assertThat(outcome).isEqualTo(Outcome.Failure(AccountError.STORAGE))
        assertThat(steps).containsExactly("clear habits", "clear pet")
        assertThat(pet.clearCalls).isEqualTo(1)
        assertThat(gate.isOpenFor(USER).first()).isTrue()
    }

    @Test
    fun deleteAccount_confirmsThenDeletesTheBackupTheAccountAndTheDevice() = runTest {
        val outcome = eraser().deleteAccount(service, TOKEN)

        assertThat(outcome).isEqualTo(Outcome.Success(Unit))
        assertThat(steps).containsExactly(
            "reauthenticate",
            "delete habit backup",
            "delete pet backup",
            "delete user",
            "clear habits",
            "clear pet",
        )
        assertThat(service.tokens).containsExactly(TOKEN)
        assertThat(habitBackup.deletedBackups).containsExactly(USER)
    }

    @Test
    fun deleteAccount_anotherAccountPicked_deletesNothing() = runTest {
        service.reauthenticateFailure = AccountError.WRONG_ACCOUNT

        val outcome = eraser().deleteAccount(service, TOKEN)

        assertThat(outcome).isEqualTo(Outcome.Failure(AccountError.WRONG_ACCOUNT))
        assertThat(steps).containsExactly("reauthenticate")
    }

    @Test
    fun deleteAccount_backupNotDeleted_keepsTheAccountAndTheDevice() = runTest {
        habitBackup.deleteFailure = AccountError.NO_INTERNET

        val outcome = eraser().deleteAccount(service, TOKEN)

        assertThat(outcome).isEqualTo(Outcome.Failure(AccountError.NO_INTERNET))
        // The other backup is still deleted, so that a retry has less left to do.
        assertThat(steps).containsExactly(
            "reauthenticate",
            "delete habit backup",
            "delete pet backup",
        )
    }

    @Test
    fun deleteAccount_accountNotDeleted_keepsTheDevice() = runTest {
        service.deleteUserFailure = AccountError.NO_INTERNET

        val outcome = eraser().deleteAccount(service, TOKEN)

        assertThat(outcome).isEqualTo(Outcome.Failure(AccountError.NO_INTERNET))
        assertThat(habits.clearCalls).isEqualTo(0)
        assertThat(pet.clearCalls).isEqualTo(0)
    }

    @Test
    fun deleteAccount_signedOut_fails() = runTest {
        service.currentUser = null

        val outcome = eraser().deleteAccount(service, TOKEN)

        assertThat(outcome).isEqualTo(Outcome.Failure(AccountError.UNKNOWN))
        assertThat(steps).isEmpty()
    }

    @Test
    fun deleteAllData_signedIn_deletesTheBackupThenTheDevice() = runTest {
        val outcome = eraser().deleteAllData(USER)

        assertThat(outcome).isEqualTo(Outcome.Success(Unit))
        assertThat(steps).containsExactly(
            "delete habit backup",
            "delete pet backup",
            "clear habits",
            "clear pet",
        )
    }

    @Test
    fun deleteAllData_signedOut_clearsOnlyTheDevice() = runTest {
        val outcome = eraser().deleteAllData(user = null)

        assertThat(outcome).isEqualTo(Outcome.Success(Unit))
        assertThat(steps).containsExactly("clear habits", "clear pet")
    }

    @Test
    fun deleteAllData_backupNotDeleted_keepsTheDevice() = runTest {
        petBackup.deleteFailure = AccountError.UNKNOWN

        val outcome = eraser().deleteAllData(USER)

        assertThat(outcome).isEqualTo(Outcome.Failure(AccountError.UNKNOWN))
        assertThat(habits.clearCalls).isEqualTo(0)
    }

    @Test
    fun ending_closesTheBackupWhileItRuns() = runTest {
        var openDuringTheEnding: Boolean? = null
        habits.onClear = { openDuringTheEnding = gate.isOpenFor(OTHER_USER).first() }

        eraser().deleteAllData(user = null)

        assertThat(openDuringTheEnding).isEqualTo(false)
        assertThat(gate.isOpenFor(OTHER_USER).first()).isTrue()
    }

    @Test
    fun ending_callerCancelled_runsToTheEnd() = runTest {
        val released = CompletableDeferred<Unit>()
        pet.onClear = {
            step("clear pet")
            released.await()
        }
        val eraser = eraser()
        val caller = launch { eraser.signOut(service) }
        runCurrent()

        caller.cancel()
        released.complete(Unit)
        runCurrent()

        assertThat(steps).containsExactly("clear habits", "clear pet", "sign out")
        assertThat(gate.isOpenFor(OTHER_USER).first()).isTrue()
    }

    @Test
    fun endings_runOneAtATime() = runTest {
        val released = CompletableDeferred<Unit>()
        pet.onClear = {
            step("clear pet")
            released.await()
        }
        val eraser = eraser()
        launch { eraser.signOut(service) }
        launch { eraser.deleteAllData(user = null) }
        runCurrent()

        assertThat(steps).containsExactly("clear habits", "clear pet")
        assertThat(gate.isOpenFor(OTHER_USER).first()).isFalse()
        released.complete(Unit)
        runCurrent()

        assertThat(steps).containsExactly(
            "clear habits",
            "clear pet",
            "sign out",
            "clear habits",
            "clear pet",
        )
    }

    /**
     * Runs the endings in the background scope, as the app scope would. `advanceUntilIdle` does not
     * wait for background work, so the tests that hold an ending up move on with `runCurrent`.
     */
    private fun TestScope.eraser() = UserDataEraser(
        scope = backgroundScope,
        gate = gate,
        // Sets keep their order of insertion, which the expected steps follow.
        deviceData = linkedSetOf(habits, pet),
        backups = linkedSetOf(habitBackup, petBackup),
    )

    private fun step(name: String) {
        steps += name
    }

    /** Signed in as [USER] until it signs out or deletes the user; records each step in [steps]. */
    private inner class FakeSignInService : SignInService {

        override var currentUser: UserId? = USER

        var reauthenticateFailure: AccountError? = null

        var deleteUserFailure: AccountError? = null

        val tokens = mutableListOf<GoogleIdToken>()

        override suspend fun reauthenticate(token: GoogleIdToken): EmptyOutcome<AccountError> {
            step("reauthenticate")
            tokens += token
            return reauthenticateFailure?.let { Outcome.Failure(it) } ?: Outcome.Success(Unit)
        }

        override suspend fun deleteUser(): EmptyOutcome<AccountError> {
            step("delete user")
            deleteUserFailure?.let { return Outcome.Failure(it) }
            currentUser = null
            return Outcome.Success(Unit)
        }

        override fun endSession() {
            step("sign out")
            currentUser = null
        }
    }

    private companion object {
        val USER = UserId("user-1")

        /** A user no ending shuts out, for reading whether the gate itself is open. */
        val OTHER_USER = UserId("user-2")
        val TOKEN = GoogleIdToken("token")
    }
}
