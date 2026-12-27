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

package com.debugyu.kongi.data.postcard.sync

import com.debugyu.kongi.core.domain.EmptyOutcome
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.data.postcard.entity.PostcardEntity
import com.debugyu.kongi.domain.account.error.AccountError
import com.debugyu.kongi.domain.account.model.UserId
import com.google.android.gms.tasks.Task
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
import java.time.LocalDate
import javax.inject.Inject
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * [PostcardBackup] in Firestore, a document for each year under `users/{uid}/postcards` (see
 * [PostcardFields]). A sync reads each of them once and then only the one that changed.
 *
 * Firestore is reached only once a sync starts, which needs a signed-in user, so a build without
 * Firebase never touches it.
 */
internal class FirestorePostcardBackup @Inject constructor(
    private val firestoreProvider: Lazy<FirebaseFirestore>,
) : PostcardBackup {

    private val firestore: FirebaseFirestore get() = firestoreProvider.get()

    override fun observe(userId: UserId): Flow<PostcardBackupSnapshot> = callbackFlow {
        // Metadata changes report when the snapshot moves between the cache and the server.
        val registration = postcards(userId).addSnapshotListener(MetadataChanges.INCLUDE) {
                value,
                error,
            ->
            when {
                error != null -> close(error)
                value != null -> trySend(value.toBackupSnapshot())
            }
        }
        awaitClose { registration.remove() }
    }.conflate()

    override suspend fun upload(userId: UserId, upload: PostcardUpload) {
        val cardsByYear = upload.cards.groupBy { it.firstDay.year }
        val readDaysByYear = upload.readDays.groupBy { it.year }
        val writes = (cardsByYear.keys + readDaysByYear.keys).map { year ->
            write(
                userId,
                year,
                cardsByYear[year].orEmpty(),
                readDaysByYear[year].orEmpty(),
            )
        }
        // All are on their way by now, so one being refused does not hold back the others.
        writes.forEach { it.await() }
    }

    private fun write(
        userId: UserId,
        year: Int,
        cards: List<PostcardEntity>,
        readDays: List<LocalDate>,
    ): Task<Void> {
        val fields = buildMap<String, Any> {
            if (cards.isNotEmpty()) put(PostcardFields.CARDS, cards.toCardFields())
            if (readDays.isNotEmpty()) {
                val days = readDays.map { it.toString() }.toTypedArray()
                put(PostcardFields.READ, FieldValue.arrayUnion(*days))
            }
            put(PostcardFields.SERVER_UPDATED_AT, FieldValue.serverTimestamp())
        }
        return postcards(userId).document(year.toString()).set(fields, SetOptions.merge())
    }

    override suspend fun delete(userId: UserId): EmptyOutcome<AccountError> = try {
        // Offline, a write waits for the network instead of failing; reading from the server
        // first fails at once instead, before anything waits to be sent.
        val finished = withTimeoutOrNull(DELETE_TIMEOUT) {
            firestore.waitForPendingWrites().await()
            val documents = postcards(userId).get(Source.SERVER).await().documents
            val batch = firestore.batch()
            documents.forEach { batch.delete(it.reference) }
            batch.commit().await()
            // A Task<Void> completes with null, which would read as the time running out.
            true
        }
        if (finished == null) {
            Timber.w("엽서 백업을 지우는 시간이 다 돼서 멈췄어요")
            Outcome.Failure(AccountError.NO_INTERNET)
        } else {
            Timber.i("엽서 백업을 지웠어요")
            Outcome.Success(Unit)
        }
    } catch (e: Exception) {
        currentCoroutineContext().ensureActive()
        val error = e.toDeletionError()
        Timber.w("엽서 백업을 지우지 못했어요 (%s, 오류=%s)", e.javaClass.simpleName, error)
        Outcome.Failure(error)
    }

    private fun QuerySnapshot.toBackupSnapshot(): PostcardBackupSnapshot {
        val years = documents.map { it.data.orEmpty() }
        return PostcardBackupSnapshot(
            cards = years.map(::postcardsOf).fold(emptyMap()) { all, year -> all + year },
            readDays = years.flatMapTo(mutableSetOf(), ::readDaysOf),
            fromServer = !metadata.isFromCache,
            hasPendingWrites = metadata.hasPendingWrites(),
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

    private fun postcards(userId: UserId): CollectionReference =
        firestore.collection(USERS).document(userId.value).collection(POSTCARDS)

    private companion object {
        const val USERS = "users"
        const val POSTCARDS = "postcards"

        /** Long enough for a slow network, short enough that the user is not left waiting. */
        val DELETE_TIMEOUT: Duration = 30.seconds
    }
}
