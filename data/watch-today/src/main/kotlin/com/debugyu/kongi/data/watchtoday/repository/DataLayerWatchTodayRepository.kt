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

package com.debugyu.kongi.data.watchtoday.repository

import com.debugyu.kongi.core.datalayer.DataItemListener
import com.debugyu.kongi.core.datalayer.DataLayerError
import com.debugyu.kongi.core.datalayer.DataLayerItems
import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.EmptyOutcome
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.core.domain.mapError
import com.debugyu.kongi.data.watchsync.protocol.WatchSyncFormat
import com.debugyu.kongi.data.watchsync.protocol.WatchSyncPaths
import com.debugyu.kongi.data.watchsync.protocol.dto.CheckActions
import com.debugyu.kongi.data.watchsync.protocol.dto.CheckRequestDto
import com.debugyu.kongi.data.watchsync.protocol.dto.CheckRequestsDto
import com.debugyu.kongi.data.watchsync.protocol.dto.TodaySnapshotDto
import com.debugyu.kongi.data.watchtoday.mapper.toWatchToday
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.watchtoday.model.WatchToday
import com.debugyu.kongi.domain.watchtoday.repository.WatchTodayRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import timber.log.Timber
import java.time.LocalDate
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * [WatchTodayRepository] on the Data Layer: the phone's snapshot at [WatchSyncPaths.TODAY] and
 * this watch's own request list at [WatchSyncPaths.CHECK_REQUESTS].
 *
 * It also follows the phone's snapshot as a [DataItemListener], even while no screen is open: it
 * drops the requests whose ids the snapshot confirms, so the list holds only taps still on their
 * way, and it tells open screens to read again.
 */
@Singleton
internal class DataLayerWatchTodayRepository @Inject constructor(
    private val items: DataLayerItems,
) : WatchTodayRepository,
    DataItemListener {

    override val path: String = WatchSyncPaths.TODAY

    /** Keeps the read-change-write of the request list whole, and guards [lastSnapshot]. */
    private val mutex = Mutex()

    /** Goes up whenever either item changes, which makes every observer read them again. */
    private val changes = MutableStateFlow(0)

    /** The snapshot last read, kept for when a later read fails. */
    private var lastSnapshot: TodaySnapshotDto? = null

    override fun observeToday(): Flow<WatchToday?> = changes
        .map { mutex.withLock { readToday() } }
        .distinctUntilChanged()

    override suspend fun onPeerItemsChanged() {
        mutex.withLock { dropConfirmedRequests() }
        changes.update { it + 1 }
    }

    override suspend fun checkIn(id: HabitId, date: LocalDate): EmptyOutcome<DataError.Local> =
        addRequest(id, date, CheckActions.CHECK)

    override suspend fun undoCheckIn(id: HabitId, date: LocalDate): EmptyOutcome<DataError.Local> =
        addRequest(id, date, CheckActions.UNDO)

    override suspend fun requestRefresh(): EmptyOutcome<DataError.Local> {
        val outcome = mutex.withLock {
            val own = readRequests() ?: return@withLock Outcome.Failure(DataError.Local.UNKNOWN)
            writeRequests(own.copy(refreshRequest = UUID.randomUUID().toString()))
        }
        when (outcome) {
            is Outcome.Success -> Timber.i("폰에 오늘 목록을 다시 보내 달라고 요청했어요")
            is Outcome.Failure -> Timber.w("폰에 오늘 목록을 요청하지 못했어요")
        }
        return outcome
    }

    private suspend fun addRequest(
        id: HabitId,
        date: LocalDate,
        action: String,
    ): EmptyOutcome<DataError.Local> {
        val outcome = mutex.withLock {
            val own = readRequests() ?: return@withLock Outcome.Failure(DataError.Local.UNKNOWN)
            val request = CheckRequestDto(
                id = UUID.randomUUID().toString(),
                habitId = id.value,
                date = date.toString(),
                action = action,
            )
            writeRequests(own.copy(requests = unconfirmed(own.requests) + request))
        }
        when (outcome) {
            is Outcome.Success -> {
                Timber.d("워치 체크 요청을 쌓았어요 (habitId=%d, 동작=%s)", id.value, action)
                changes.update { it + 1 }
            }

            is Outcome.Failure -> Timber.w("워치 체크 요청을 쌓지 못했어요 (habitId=%d)", id.value)
        }
        return outcome
    }

    /** Must be called with [mutex] held. */
    private suspend fun readToday(): WatchToday? {
        val snapshot = readSnapshot() ?: return null
        val pending = readRequests()?.requests.orEmpty()
            .filter { it.id !in snapshot.handledRequestIds }
        return snapshot.toWatchToday(pending)
    }

    /** Must be called with [mutex] held. */
    private suspend fun dropConfirmedRequests() {
        val own = readRequests() ?: return
        val remaining = unconfirmed(own.requests)
        if (remaining.size == own.requests.size) return
        if (writeRequests(own.copy(requests = remaining)) is Outcome.Success) {
            Timber.i("폰이 확인한 워치 체크 요청 %d건을 지웠어요", own.requests.size - remaining.size)
        }
    }

    /** [requests] without the ones the last snapshot confirms. Must be called with [mutex] held. */
    private suspend fun unconfirmed(requests: List<CheckRequestDto>): List<CheckRequestDto> {
        val handled = (readSnapshot() ?: lastSnapshot)?.handledRequestIds.orEmpty().toSet()
        return requests.filter { it.id !in handled }
    }

    /**
     * Returns the phone's snapshot, or the last one read when this read fails. A watch is paired
     * with one phone, but if two have published, the later date wins. Must be called with
     * [mutex] held.
     */
    private suspend fun readSnapshot(): TodaySnapshotDto? {
        when (val result = items.getPeers(WatchSyncPaths.TODAY)) {
            is Outcome.Success -> {
                val snapshots = result.data.mapNotNull { WatchSyncFormat.decodeSnapshot(it) }
                if (snapshots.size < result.data.size) Timber.w("읽을 수 없는 오늘 목록을 건너뛰었어요")
                snapshots.maxByOrNull { it.date }?.let { lastSnapshot = it }
            }

            is Outcome.Failure -> Timber.w("폰의 오늘 목록을 읽지 못했어요 (%s)", result.error)
        }
        return lastSnapshot
    }

    /**
     * Returns this watch's request list, empty when it has none or it cannot be read as one, or
     * null when the read fails: a write built on nothing would drop the taps still waiting.
     */
    private suspend fun readRequests(): CheckRequestsDto? =
        when (val result = items.getOwn(WatchSyncPaths.CHECK_REQUESTS)) {
            is Outcome.Success -> result.data?.let { bytes ->
                WatchSyncFormat.decodeRequests(bytes)
                    ?: CheckRequestsDto().also { Timber.w("읽을 수 없는 워치 체크 요청 목록을 비웠어요") }
            } ?: CheckRequestsDto()

            is Outcome.Failure -> {
                Timber.w("워치 체크 요청 목록을 읽지 못했어요 (%s)", result.error)
                null
            }
        }

    private suspend fun writeRequests(requests: CheckRequestsDto): EmptyOutcome<DataError.Local> =
        items.put(WatchSyncPaths.CHECK_REQUESTS, WatchSyncFormat.encode(requests))
            .mapError { error: DataLayerError ->
                Timber.w("워치 체크 요청 목록을 쓰지 못했어요 (%s)", error)
                DataError.Local.UNKNOWN
            }
}
