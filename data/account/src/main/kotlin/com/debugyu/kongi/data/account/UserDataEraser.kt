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

import com.debugyu.kongi.core.domain.ApplicationScope
import com.debugyu.kongi.core.domain.EmptyOutcome
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.core.domain.flatMap
import com.debugyu.kongi.core.domain.onFailure
import com.debugyu.kongi.domain.account.CloudBackupParticipant
import com.debugyu.kongi.domain.account.UserDataParticipant
import com.debugyu.kongi.domain.account.error.AccountError
import com.debugyu.kongi.domain.account.model.GoogleIdToken
import com.debugyu.kongi.domain.account.model.UserId
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.async
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Puts the steps of signing out, deleting the account and deleting all data in order, across every
 * data module that keeps the user's data.
 *
 * Each ending closes the cloud backup session through [CloudBackupGate] for as long as it runs,
 * so no sync brings back what was just deleted, and keeps it closed afterwards for a user whose
 * session it ended. It runs in the [ApplicationScope] scope, so leaving the screen does not stop
 * it halfway. Only one runs at a time.
 *
 * The order keeps a failure, or the process dying, from leaving the user worse off:
 * - signing out deletes the device data before ending the session, so a session never outlives
 *   it into the next user's;
 * - deleting the account confirms the user, then deletes the backup before the account, since
 *   without the account nobody could reach the backup again, and the device data last, so the user
 *   keeps it while any step can still fail;
 * - deleting all data deletes the backup before the device data, since the next sync would
 *   otherwise bring the data back.
 */
@Singleton
internal class UserDataEraser @Inject constructor(
    @param:ApplicationScope private val scope: CoroutineScope,
    private val gate: CloudBackupGate,
    private val deviceData: Set<@JvmSuppressWildcards UserDataParticipant>,
    private val backups: Set<@JvmSuppressWildcards CloudBackupParticipant>,
) {

    private val mutex = Mutex()

    suspend fun signOut(service: SignInService): EmptyOutcome<AccountError> = withBackupClosed {
        val user = service.currentUser
        clearDevice().also { outcome ->
            if (outcome is Outcome.Success) {
                user?.let(gate::endSession)
                service.endSession()
                Timber.i("로그아웃하고 기기의 데이터를 지웠어요")
            }
        }
    }

    suspend fun deleteAccount(
        service: SignInService,
        token: GoogleIdToken,
    ): EmptyOutcome<AccountError> = withBackupClosed {
        val user =
            service.currentUser ?: return@withBackupClosed Outcome.Failure(AccountError.UNKNOWN)
        service.reauthenticate(token)
            .flatMap { deleteBackup(user) }
            .flatMap {
                gate.endSession(user)
                service.deleteUser()
            }
            .flatMap { clearDevice() }
            .also { outcome ->
                when (outcome) {
                    is Outcome.Success -> Timber.i("계정과 백업, 기기의 데이터를 지웠어요")
                    is Outcome.Failure -> Timber.w("계정을 지우지 못했어요 (오류=%s)", outcome.error)
                }
            }
    }

    /** Deletes [user]'s backup when someone is signed in, then the device data. */
    suspend fun deleteAllData(user: UserId?): EmptyOutcome<AccountError> = withBackupClosed {
        val backupDeleted = if (user != null) deleteBackup(user) else Outcome.Success(Unit)
        backupDeleted
            .flatMap { clearDevice() }
            .also { outcome ->
                when (outcome) {
                    is Outcome.Success -> Timber.i("모든 데이터를 지웠어요 (백업 포함 %b)", user != null)
                    is Outcome.Failure -> Timber.w("모든 데이터를 지우지 못했어요 (오류=%s)", outcome.error)
                }
            }
    }

    private suspend fun <T> withBackupClosed(block: suspend () -> T): T = scope.async {
        mutex.withLock {
            gate.close()
            try {
                block()
            } finally {
                gate.open()
            }
        }
    }.await()

    /** Asks every participant even after one fails, so that as much as possible is gone. */
    private suspend fun deleteBackup(user: UserId): EmptyOutcome<AccountError> {
        var failure: AccountError? = null
        for (participant in backups) {
            participant.deleteBackup(user).onFailure { failure = failure ?: it }
        }
        return failure?.let { Outcome.Failure(it) } ?: Outcome.Success(Unit)
    }

    /** Like [deleteBackup], for the data on the device. */
    private suspend fun clearDevice(): EmptyOutcome<AccountError> {
        var failed = false
        for (participant in deviceData) {
            participant.clearUserData().onFailure { error ->
                Timber.w("기기의 데이터 일부를 지우지 못했어요 (오류=%s)", error)
                failed = true
            }
        }
        return if (failed) Outcome.Failure(AccountError.STORAGE) else Outcome.Success(Unit)
    }
}
