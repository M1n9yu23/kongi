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

package com.debugyu.kongi.data.habit.sync

import com.debugyu.kongi.core.domain.EmptyOutcome
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.domain.account.error.AccountError
import com.debugyu.kongi.domain.account.model.UserId
import com.google.firebase.Timestamp
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.QuerySnapshot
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
import java.time.Instant
import javax.inject.Inject
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * [HabitBackup] in Firestore, one document per habit under `users/{uid}/habits`.
 *
 * Firestore is reached only once a sync starts, which needs a signed-in user, so a build without
 * Firebase never touches it.
 */
internal class FirestoreHabitBackup @Inject constructor(
    private val firestoreProvider: Lazy<FirebaseFirestore>,
) : HabitBackup {

    private val firestore: FirebaseFirestore get() = firestoreProvider.get()

    override fun observe(userId: UserId, after: Instant?): Flow<HabitBackupSnapshot> =
        callbackFlow {
            val query = habits(userId)
                .whereGreaterThan(HabitFields.SERVER_UPDATED_AT, Timestamp(after ?: Instant.EPOCH))
            // Metadata changes report when the snapshot moves between the cache and the server.
            val registration = query.addSnapshotListener(MetadataChanges.INCLUDE) { value, error ->
                when {
                    error != null -> close(error)
                    value != null -> trySend(value.toBackupSnapshot())
                }
            }
            awaitClose { registration.remove() }
        }.conflate()

    override suspend fun upload(userId: UserId, uploads: List<HabitUpload>): Set<String> {
        // Not a batch: the rules judge each document, and one refusal would fail a whole batch.
        // The writes still go out in order over the same stream.
        val writes = uploads.map { upload ->
            val document = habits(userId).document(upload.syncId)
            val fields = upload.toFields() +
                (HabitFields.SERVER_UPDATED_AT to FieldValue.serverTimestamp())
            val write = if (upload.replacesDocument) {
                document.set(fields)
            } else {
                document.set(fields.addingLeaves(), SetOptions.merge())
            }
            upload.syncId to write
        }
        val refused = mutableSetOf<String>()
        var failure: FirebaseFirestoreException? = null
        for ((syncId, write) in writes) {
            try {
                write.await()
            } catch (e: FirebaseFirestoreException) {
                when {
                    e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED -> refused += syncId
                    failure == null -> failure = e
                }
            }
        }
        failure?.let { throw it }
        return refused
    }

    override suspend fun deleteAll(userId: UserId): EmptyOutcome<AccountError> = try {
        // Offline, writes wait for the network instead of failing; the time limit turns that into
        // a failure the user can retry. Reading from the server fails at once when offline.
        val deleted = withTimeoutOrNull(DELETE_TIMEOUT) {
            firestore.waitForPendingWrites().await()
            val documents = habits(userId).get(Source.SERVER).await().documents
            for (chunk in documents.chunked(MAX_BATCH_WRITES)) {
                val batch = firestore.batch()
                chunk.forEach { batch.delete(it.reference) }
                batch.commit().await()
            }
            documents.size
        }
        if (deleted == null) {
            Timber.w("습관 백업을 지우는 시간이 다 돼서 멈췄어요")
            Outcome.Failure(AccountError.NO_INTERNET)
        } else {
            Timber.i("습관 백업 문서 %d개를 지웠어요", deleted)
            Outcome.Success(Unit)
        }
    } catch (e: Exception) {
        currentCoroutineContext().ensureActive()
        val error = e.toDeletionError()
        Timber.w("습관 백업을 지우지 못했어요 (%s, 오류=%s)", e.javaClass.simpleName, error)
        Outcome.Failure(error)
    }

    /** Has the server add the leaves to those another device wrote, instead of replacing them. */
    private fun Map<String, Any?>.addingLeaves(): Map<String, Any?> {
        val leaves = this[HabitFields.LEAVES] as? List<*> ?: return this
        return this + (HabitFields.LEAVES to FieldValue.arrayUnion(*leaves.toTypedArray()))
    }

    private fun habits(userId: UserId): CollectionReference =
        firestore.collection(USERS).document(userId.value).collection(HABITS)

    private fun QuerySnapshot.toBackupSnapshot(): HabitBackupSnapshot {
        val confirmed = documents.filterNot { it.metadata.hasPendingWrites() }
        return HabitBackupSnapshot(
            documents = confirmed.map { habitDocumentOf(it.id, it.data.orEmpty()) },
            fromServer = !metadata.isFromCache,
            newestServerTime = confirmed
                .mapNotNull { it.getTimestamp(HabitFields.SERVER_UPDATED_AT)?.toInstant() }
                .maxOrNull(),
        )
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

    private companion object {
        const val USERS = "users"
        const val HABITS = "habits"

        /** Firestore takes at most 500 writes in one batch. */
        const val MAX_BATCH_WRITES = 500

        /** Long enough for a slow network, short enough that the user is not left waiting. */
        val DELETE_TIMEOUT: Duration = 30.seconds
    }
}
