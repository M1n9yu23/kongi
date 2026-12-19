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
import com.debugyu.kongi.data.account.CloudBackupGate
import com.debugyu.kongi.data.account.SignInService
import com.debugyu.kongi.data.account.UserDataEraser
import com.debugyu.kongi.domain.account.error.AccountError
import com.debugyu.kongi.domain.account.model.Account
import com.debugyu.kongi.domain.account.model.AccountState
import com.debugyu.kongi.domain.account.model.GoogleIdToken
import com.debugyu.kongi.domain.account.model.UserId
import com.debugyu.kongi.domain.account.repository.AccountRepository
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import dagger.Lazy
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.tasks.await
import timber.log.Timber

/**
 * The session as Firebase Authentication keeps it. Firebase stores it in the app's private
 * files, outside the backup, and renews its tokens itself, so the app holds no token of its own.
 *
 * Signing out and the deletions are [UserDataEraser]'s to put in order; this class does the
 * Firebase steps of them. A sign-in lets the user back through [gate], which the eraser shuts
 * when it ends a session. The eraser comes lazily, because it reaches the syncs, which read the
 * session this class keeps.
 */
internal class FirebaseAccountRepository(
    private val auth: FirebaseAuth,
    private val gate: CloudBackupGate,
    private val eraser: Lazy<UserDataEraser>,
) : AccountRepository,
    SignInService {

    override fun observeAccount(): Flow<AccountState> = callbackFlow {
        // Firebase calls the listener once as it is added, with the user it has restored.
        val listener = FirebaseAuth.AuthStateListener { trySend(it.currentUser.toAccountState()) }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }
        .conflate()
        .distinctUntilChanged()

    override suspend fun signInWithGoogle(token: GoogleIdToken): EmptyOutcome<AccountError> =
        authCall("로그인") {
            val result =
                auth.signInWithCredential(
                    GoogleAuthProvider.getCredential(token.value, null),
                ).await()
            result.user?.let { gate.signedIn(UserId(it.uid)) }
            Timber.i("Google 계정으로 로그인했어요")
        }

    override suspend fun signOut(): EmptyOutcome<AccountError> = eraser.get().signOut(this)

    override suspend fun deleteAccount(token: GoogleIdToken): EmptyOutcome<AccountError> =
        eraser.get().deleteAccount(this, token)

    override suspend fun deleteAllData(): EmptyOutcome<AccountError> =
        eraser.get().deleteAllData(currentUser)

    override val currentUser: UserId?
        get() = auth.currentUser?.let { UserId(it.uid) }

    override suspend fun reauthenticate(token: GoogleIdToken): EmptyOutcome<AccountError> {
        val user = auth.currentUser ?: return Outcome.Failure(AccountError.UNKNOWN)
        return authCall("계정 다시 확인") {
            user.reauthenticate(GoogleAuthProvider.getCredential(token.value, null)).await()
        }
    }

    override suspend fun deleteUser(): EmptyOutcome<AccountError> {
        val user = auth.currentUser ?: return Outcome.Failure(AccountError.UNKNOWN)
        return authCall("계정 삭제") { user.delete().await() }
    }

    override fun endSession() {
        auth.signOut()
    }

    /** Runs a call to Firebase Authentication, named [step] in the log, and maps its failure. */
    private suspend fun authCall(
        step: String,
        call: suspend () -> Unit,
    ): EmptyOutcome<AccountError> = try {
        call()
        Outcome.Success(Unit)
    } catch (e: Exception) {
        currentCoroutineContext().ensureActive()
        val error = e.toAccountError()
        // The class says enough; Firebase messages can carry the account's address.
        Timber.w("%s에 실패했어요 (%s, 오류=%s)", step, e.javaClass.simpleName, error)
        Outcome.Failure(error)
    }

    private fun FirebaseUser?.toAccountState(): AccountState = if (this == null) {
        AccountState.SignedOut
    } else {
        AccountState.SignedIn(Account(UserId(uid), email = email?.takeIf { it.isNotBlank() }))
    }
}

/** The code Firebase gives when the account a confirmation used is not the signed-in one. */
private const val USER_MISMATCH = "ERROR_USER_MISMATCH"

/**
 * What a failed call to Firebase Authentication means for the user: being offline, and having
 * picked another account to confirm a deletion, are worth telling apart.
 */
internal fun Exception.toAccountError(): AccountError = when {
    this is FirebaseNetworkException -> AccountError.NO_INTERNET
    this is FirebaseAuthException && errorCode == USER_MISMATCH -> AccountError.WRONG_ACCOUNT
    else -> AccountError.UNKNOWN
}
