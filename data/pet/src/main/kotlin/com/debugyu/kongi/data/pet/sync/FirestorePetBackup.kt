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

package com.debugyu.kongi.data.pet.sync

import com.debugyu.kongi.core.domain.EmptyOutcome
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.domain.account.error.AccountError
import com.debugyu.kongi.domain.account.model.UserId
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.Source
import dagger.Lazy
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import timber.log.Timber
import javax.inject.Inject
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * [PetBackup] in Firestore, one document at `users/{uid}/pet/kongi`. Reading it costs one document
 * per sync, so the whole document is read every time.
 *
 * Firestore is reached only once a sync starts, which needs a signed-in user, so a build without
 * Firebase never touches it.
 */
internal class FirestorePetBackup @Inject constructor(
    private val firestoreProvider: Lazy<FirebaseFirestore>,
) : PetBackup {

    private val firestore: FirebaseFirestore get() = firestoreProvider.get()

    override fun observe(userId: UserId): Flow<PetBackupSnapshot> = callbackFlow {
        // Metadata changes report when the snapshot moves between the cache and the server.
        val registration = kongi(userId).addSnapshotListener(MetadataChanges.INCLUDE) {
                value,
                error,
            ->
            when {
                error != null -> close(error)

                value != null -> {
                    val fields = value.data.orEmpty()
                    trySend(
                        PetBackupSnapshot(
                            pet = petRecordOf(fields),
                            milestones = milestonesOf(fields),
                            fromServer = !value.metadata.isFromCache,
                            hasPendingWrites = value.metadata.hasPendingWrites(),
                        ),
                    )
                }
            }
        }
        awaitClose { registration.remove() }
    }.conflate()

    override suspend fun upload(userId: UserId, upload: PetUpload) {
        val fields =
            upload.toFields() + (PetFields.SERVER_UPDATED_AT to FieldValue.serverTimestamp())
        kongi(userId).set(fields, SetOptions.merge()).await()
    }

    override suspend fun delete(userId: UserId): EmptyOutcome<AccountError> = try {
        // Offline, a write waits for the network instead of failing; reading from the server
        // first fails at once instead, before anything waits to be sent.
        val finished = withTimeoutOrNull(DELETE_TIMEOUT) {
            firestore.waitForPendingWrites().await()
            kongi(userId).get(Source.SERVER).await()
            kongi(userId).delete().await()
            // A Task<Void> completes with null, which would read as the time running out.
            true
        }
        if (finished == null) {
            Timber.w("콩이 백업을 지우는 시간이 다 돼서 멈췄어요")
            Outcome.Failure(AccountError.NO_INTERNET)
        } else {
            Timber.i("콩이 백업을 지웠어요")
            Outcome.Success(Unit)
        }
    } catch (e: Exception) {
        currentCoroutineContext().ensureActive()
        val error = e.toDeletionError()
        Timber.w("콩이 백업을 지우지 못했어요 (%s, 오류=%s)", e.javaClass.simpleName, error)
        Outcome.Failure(error)
    }

    /** Being offline is worth telling apart: trying again once online can work. */
    private fun Exception.toDeletionError(): AccountError =
        if (this is FirebaseFirestoreException &&
            code == FirebaseFirestoreException.Code.UNAVAILABLE
        ) {
            AccountError.NO_INTERNET
        } else {
            AccountError.UNKNOWN
        }

    private fun kongi(userId: UserId): DocumentReference =
        firestore.collection(USERS).document(userId.value).collection(PET).document(KONGI)

    private companion object {
        const val USERS = "users"
        const val PET = "pet"
        const val KONGI = "kongi"

        /** Long enough for a slow network, short enough that the user is not left waiting. */
        val DELETE_TIMEOUT: Duration = 30.seconds
    }
}
