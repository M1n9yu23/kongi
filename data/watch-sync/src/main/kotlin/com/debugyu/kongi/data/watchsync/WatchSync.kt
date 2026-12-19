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

package com.debugyu.kongi.data.watchsync

import com.debugyu.kongi.core.datalayer.DataItemListener
import com.debugyu.kongi.core.datalayer.DataLayerItems
import com.debugyu.kongi.core.domain.AppInitializer
import com.debugyu.kongi.core.domain.ApplicationScope
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.core.domain.fold
import com.debugyu.kongi.data.watchsync.protocol.WatchSyncFormat
import com.debugyu.kongi.data.watchsync.protocol.WatchSyncPaths
import com.debugyu.kongi.data.watchsync.protocol.dto.CheckActions
import com.debugyu.kongi.data.watchsync.protocol.dto.CheckRequestDto
import com.debugyu.kongi.data.watchsync.protocol.dto.TodaySnapshotDto
import com.debugyu.kongi.domain.habit.error.HabitError
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.habit.usecase.CheckInHabitUseCase
import com.debugyu.kongi.domain.habit.usecase.UndoCheckInUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import timber.log.Timber
import java.time.LocalDate
import java.time.format.DateTimeParseException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The phone's end of the watch sync, running for as long as the process lives.
 *
 * It publishes a [TodaySnapshotDto] at [WatchSyncPaths.TODAY] whenever today's habits, their
 * counts or Kongi change, and applies the requests every watch keeps at
 * [WatchSyncPaths.CHECK_REQUESTS]: at startup, for taps that arrived while the app was not
 * running, and whenever a watch changes its list.
 *
 * Each request is applied once. The ids of applied requests travel in the snapshot, which tells
 * the watch to drop them, and the phone reads them back from its own snapshot after a restart.
 * Ids the watches no longer list are dropped from the snapshot, so it does not grow. A request is
 * applied twice only if the process dies between writing the check-in and publishing its id.
 *
 * A request's id goes out in the same snapshot as the count it changed. The watch shows its taps
 * on top of the snapshot until their ids come back, so a snapshot with only one of the two would
 * make the tap count twice, or vanish, for a moment.
 */
@Singleton
internal class WatchSync @Inject constructor(
    @param:ApplicationScope private val scope: CoroutineScope,
    private val items: DataLayerItems,
    private val snapshots: TodaySnapshotSource,
    private val checkInHabit: CheckInHabitUseCase,
    private val undoCheckIn: UndoCheckInUseCase,
) : AppInitializer,
    DataItemListener {

    override val path: String = WatchSyncPaths.CHECK_REQUESTS

    /**
     * Guards [handledIds] and [published] across the startup pass, the publisher and the listener
     * service.
     */
    private val mutex = Mutex()

    /** Ids of applied requests; null until read back from the published snapshot. */
    private var handledIds: Set<String>? = null

    /** The snapshot last written to the Data Layer. */
    private var published: TodaySnapshotDto? = null

    override fun initialize() {
        scope.launch { runLogged("오늘 요약 발행") { publishSnapshots() } }
        scope.launch { runLogged("밀린 워치 체크 요청 처리") { handleRequests() } }
    }

    /**
     * Applies the new requests and publishes the snapshot that confirms them before returning: the
     * service that calls this may let the process die once it returns. A watch whose copy of today
     * is from another day changes its list only to wake the phone, and this publish answers it.
     */
    override suspend fun onPeerItemsChanged() {
        handleRequests()
    }

    private suspend fun publishSnapshots() {
        snapshots.snapshots().collect { snapshot ->
            mutex.withLock {
                // Without the ids nothing goes out; the next snapshot or request pass tries again.
                val ids = loadHandledIds() ?: return@withLock
                publish(snapshot, ids)
            }
        }
    }

    /**
     * Writes [snapshot] with [ids] unless it is already out; a failed write is retried with the
     * next one. Must be called with [mutex] held.
     */
    private suspend fun publish(snapshot: TodaySnapshotDto, ids: Set<String>) {
        val confirmed = snapshot.copy(handledRequestIds = ids.sorted())
        if (confirmed == published) return
        when (val result = items.put(WatchSyncPaths.TODAY, WatchSyncFormat.encode(confirmed))) {
            is Outcome.Success -> published = confirmed
            is Outcome.Failure -> Timber.w("워치에 오늘 요약을 보내지 못했어요 (%s)", result.error)
        }
    }

    /**
     * Applies every listed request not applied yet, then publishes a snapshot read after those
     * writes, so their counts and their ids go out together.
     */
    private suspend fun handleRequests() = mutex.withLock {
        val handled = loadHandledIds() ?: return@withLock
        val requests = when (val result = items.getPeers(WatchSyncPaths.CHECK_REQUESTS)) {
            is Outcome.Success -> result.data.flatMap { bytes ->
                WatchSyncFormat.decodeRequests(bytes)?.requests
                    ?: emptyList<CheckRequestDto>().also {
                        Timber.w("읽을 수 없는 워치 체크 요청 목록을 건너뛰었어요")
                    }
            }

            is Outcome.Failure -> {
                Timber.w("워치 체크 요청을 읽지 못했어요 (%s)", result.error)
                return@withLock
            }
        }
        val applied = requests
            .filter { it.id !in handled }
            .distinctBy { it.id }
            .filter { apply(it) }
            .mapTo(mutableSetOf()) { it.id }
        val listed = requests.mapTo(mutableSetOf()) { it.id }
        val ids = (handled + applied).intersect(listed)
        handledIds = ids
        if (applied.isNotEmpty()) Timber.i("워치 체크 요청 %d건을 반영했어요", applied.size)
        publish(snapshots.snapshots().first(), ids)
    }

    /**
     * Applies one request and returns whether it is done with: applied, or impossible to apply
     * ever, such as a tap on a habit deleted meanwhile. A storage failure leaves it for the next
     * pass.
     */
    private suspend fun apply(request: CheckRequestDto): Boolean {
        val date = try {
            LocalDate.parse(request.date)
        } catch (_: DateTimeParseException) {
            Timber.w("날짜를 읽을 수 없는 워치 체크 요청을 버렸어요")
            return true
        }
        val id = HabitId(request.habitId)
        val result = when (request.action) {
            CheckActions.CHECK -> checkInHabit(id, date)

            CheckActions.UNDO -> undoCheckIn(id, date)

            else -> {
                Timber.w("알 수 없는 동작의 워치 체크 요청을 버렸어요")
                return true
            }
        }
        return result.fold(
            onSuccess = { true },
            onFailure = { error ->
                if (error != HabitError.NOT_FOUND) {
                    Timber.w("워치 체크 요청을 저장하지 못해서 다음에 다시 시도해요 (%s)", error)
                }
                error == HabitError.NOT_FOUND
            },
        )
    }

    /**
     * Returns the applied ids, reading them from the phone's own snapshot the first time, or null
     * when that read fails. Starting from an empty set instead would drop the confirmations and
     * apply the watch's waiting requests a second time. Must be called with [mutex] held.
     */
    private suspend fun loadHandledIds(): Set<String>? {
        handledIds?.let { return it }
        val ids = when (val result = items.getOwn(WatchSyncPaths.TODAY)) {
            is Outcome.Success ->
                result.data
                    ?.let { WatchSyncFormat.decodeSnapshot(it) }
                    ?.handledRequestIds
                    ?.toSet()
                    .orEmpty()

            is Outcome.Failure -> {
                Timber.w("보낸 오늘 요약을 읽지 못했어요 (%s)", result.error)
                return null
            }
        }
        handledIds = ids
        return ids
    }

    /**
     * Runs [work], logging a failure as [what] instead of letting it reach the application scope,
     * where it would crash the app on every start. The next start tries again.
     */
    private suspend fun runLogged(what: String, work: suspend () -> Unit) {
        try {
            work()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Timber.e(e, "%s 작업을 멈췄어요", what)
        }
    }
}
