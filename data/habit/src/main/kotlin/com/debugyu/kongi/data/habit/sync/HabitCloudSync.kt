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

import com.debugyu.kongi.core.database.writeTransaction
import com.debugyu.kongi.core.domain.AppClock
import com.debugyu.kongi.core.domain.AppInitializer
import com.debugyu.kongi.core.domain.ApplicationScope
import com.debugyu.kongi.core.domain.EmptyOutcome
import com.debugyu.kongi.data.habit.HabitDatabase
import com.debugyu.kongi.data.habit.dao.HabitSyncDao
import com.debugyu.kongi.data.habit.entity.HabitEntity
import com.debugyu.kongi.data.habit.entity.LeafEntity
import com.debugyu.kongi.data.habit.mapper.toHabit
import com.debugyu.kongi.data.habit.nowInMillis
import com.debugyu.kongi.domain.account.CloudBackupParticipant
import com.debugyu.kongi.domain.account.error.AccountError
import com.debugyu.kongi.domain.account.model.BackupSyncState
import com.debugyu.kongi.domain.account.model.UserId
import com.debugyu.kongi.domain.account.repository.CloudBackupSession
import com.debugyu.kongi.domain.habit.model.Habit
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.habit.repository.HabitReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

/**
 * Keeps `habit.db` and the signed-in user's cloud backup in step while [CloudBackupSession] says
 * to, from app start until the process ends.
 *
 * The database stays the source of truth, and the screens never wait for the network:
 * - **Receiving.** It listens to the backup's documents written since the last merge and merges
 *   each into the database, item by item: the habit, then each of its days. The later change wins
 *   ([newerOf]); a deletion is a change like any other, kept as a mark on both sides. Leaves are
 *   never taken back, so both sides end up with every leaf either one had.
 * - **Sending.** Once the server has confirmed what it holds, it sends every row the device marked
 *   pending, then clears the marks of the rows that did not change again meanwhile. Offline, the
 *   rows simply stay pending. A document the backup refuses keeps its rows pending and is sent
 *   again later, like a failed send: the refusal usually means another device's newer change
 *   reached the server first, and merging that change clears the rows.
 *
 * Merging only from snapshots the server confirmed, and sending only after them, keeps a device
 * that was offline from overwriting newer changes with what it remembers.
 *
 * A sync holds a lock for as long as it runs, which [whileStopped] takes, so deleting the user's
 * data can wait for the sync to stop once the session closes.
 */
@Singleton
internal class HabitCloudSync @Inject constructor(
    @param:ApplicationScope private val scope: CoroutineScope,
    private val session: CloudBackupSession,
    private val backup: HabitBackup,
    private val database: HabitDatabase,
    private val dao: HabitSyncDao,
    private val reminders: HabitReminderScheduler,
    private val clock: AppClock,
) : AppInitializer,
    CloudBackupParticipant {

    private val running = Mutex()

    /** The user whose backup holds everything on the device, while the sync runs. */
    private val upToDateFor = MutableStateFlow<UserId?>(null)

    override fun initialize() {
        scope.launch {
            session.observeBackupUser().collectLatest { user ->
                if (user != null) syncWith(user)
            }
        }
    }

    override fun observeSyncState(userId: UserId): Flow<BackupSyncState> =
        combine(dao.observeLastSyncedAt(userId.value), upToDateFor) { lastSyncedAt, upToDate ->
            BackupSyncState(lastSyncedAt, isUpToDate = upToDate == userId)
        }.distinctUntilChanged()

    override suspend fun deleteBackup(userId: UserId): EmptyOutcome<AccountError> =
        whileStopped { backup.deleteAll(userId) }

    /**
     * Runs [block] once no sync runs, and keeps one from starting until it returns. The caller
     * closes the session first, or this waits for as long as the session stays open.
     */
    suspend fun <T> whileStopped(block: suspend () -> T): T = running.withLock { block() }

    private suspend fun syncWith(user: UserId) = running.withLock {
        try {
            coroutineScope {
                Timber.i("습관 백업 동기화를 시작해요")
                dao.insertSyncState(user.value)
                val caughtUp = MutableStateFlow(false)
                launch { receive(user, caughtUp) }
                launch { send(user, caughtUp) }
                launch { trackUpToDate(user) }
            }
        } finally {
            upToDateFor.value = null
        }
    }

    /** Merges the backup's changes as they come, listening again after a failure. */
    private suspend fun receive(user: UserId, caughtUp: MutableStateFlow<Boolean>) {
        var failures = 0
        while (true) {
            try {
                backup.observe(user, after = dao.getServerCursor(user.value)).collect { snapshot ->
                    if (snapshot.fromServer) {
                        merge(user, snapshot)
                        failures = 0
                    }
                    caughtUp.value = snapshot.fromServer
                }
            } catch (e: Exception) {
                currentCoroutineContext().ensureActive()
                caughtUp.value = false
                failures++
                Timber.w("습관 백업을 받지 못해서 잠시 뒤 다시 해요 (%s)", e.javaClass.simpleName)
                delay(retryDelay(failures))
            }
        }
    }

    /**
     * Sends pending rows whenever the backup is caught up and some are waiting.
     *
     * An unchanged count still means something new to send: a row changed right after the last one
     * was sent can make the count go from one to one, as the zero in between is never seen.
     */
    private suspend fun send(user: UserId, caughtUp: MutableStateFlow<Boolean>) {
        combine(caughtUp, dao.observePendingCount()) { isCaughtUp, pending ->
            if (isCaughtUp) pending else null
        }
            .distinctUntilChanged { old, new -> old == new && (new == null || new == 0) }
            .conflate()
            .collect { pending ->
                when (pending) {
                    null -> Unit
                    0 -> dao.setLastSyncedAt(user.value, clock.nowInMillis())
                    else -> sendAllPending(user)
                }
            }
    }

    /**
     * Keeps [upToDateFor] on [user] while no row waits to be sent, online or not: a row stops
     * pending only once the backup stored it.
     */
    private suspend fun trackUpToDate(user: UserId) {
        dao.observePendingCount().collect { pending ->
            upToDateFor.value = user.takeIf { pending == 0 }
        }
    }

    private suspend fun sendAllPending(user: UserId) {
        var failures = 0
        while (true) {
            try {
                when (sendPending(user)) {
                    SendResult.NOTHING_PENDING -> return

                    SendResult.SENT -> failures = 0

                    SendResult.SOME_REFUSED -> {
                        failures++
                        delay(retryDelay(failures))
                    }
                }
            } catch (e: Exception) {
                currentCoroutineContext().ensureActive()
                failures++
                Timber.w("습관 백업을 보내지 못해서 잠시 뒤 다시 해요 (%s)", e.javaClass.simpleName)
                delay(retryDelay(failures))
            }
        }
    }

    /** Sends what is pending now and clears the marks of what the backup stored. */
    private suspend fun sendPending(user: UserId): SendResult {
        val pendingHabits = dao.getPendingHabits()
        val pendingDays = dao.getPendingCheckIns()
        val pendingLeaves = dao.getPendingLeaves()
        if (pendingHabits.isEmpty() && pendingDays.isEmpty() && pendingLeaves.isEmpty()) {
            return SendResult.NOTHING_PENDING
        }

        val habitsBySyncId = pendingHabits.associateBy { it.syncId }
        val daysBySyncId = pendingDays.groupBy({ it.habitSyncId }, { it.checkIn })
        val leavesBySyncId = pendingLeaves.groupBy { it.habitSyncId }
        val syncIds = habitsBySyncId.keys + daysBySyncId.keys + leavesBySyncId.keys
        val uploads = syncIds.map { syncId ->
            val change = habitsBySyncId[syncId]?.toChange()
            // A deletion replaces the document, so it carries the leaves already sent as well.
            val leaves = if (change is HabitChange.Deleted) {
                dao.getLeaves(syncId)
            } else {
                leavesBySyncId[syncId].orEmpty()
            }
            HabitUpload(
                syncId = syncId,
                change = change,
                days = daysBySyncId[syncId].orEmpty().map { it.toDayRecord() },
                leaves = leaves.mapTo(mutableSetOf()) { it.date },
            )
        }
        val refused = backup.upload(user, uploads)
        val habits = pendingHabits.filterNot { it.syncId in refused }
        val days = pendingDays.filterNot { it.habitSyncId in refused }
        val leaves = pendingLeaves.filterNot { it.habitSyncId in refused }

        database.writeTransaction {
            for (habit in habits) {
                if (habit.deleted) {
                    dao.deleteSentHabitMark(habit.id, habit.updatedAt)
                } else {
                    dao.markHabitSent(habit.id, habit.updatedAt)
                }
            }
            for (day in days.map { it.checkIn }) {
                if (day.count == 0) {
                    dao.deleteSentUndoneDay(day.habitId, day.date, day.updatedAt)
                } else {
                    dao.markCheckInSent(day.habitId, day.date, day.updatedAt)
                }
            }
            dao.upsertLeaves(leaves.map { it.copy(pending = false) })
        }
        Timber.i(
            "습관 %d개와 날짜 %d개, 잎 %d장을 백업에 보냈어요",
            habits.size,
            days.size,
            leaves.size,
        )
        if (refused.isEmpty()) return SendResult.SENT
        Timber.w("백업이 습관 문서 %d개를 거절해서 잠시 뒤 다시 보내요", refused.size)
        return SendResult.SOME_REFUSED
    }

    private suspend fun merge(user: UserId, snapshot: HabitBackupSnapshot) {
        val changes = database.writeTransaction {
            val changes = MergeChanges()
            snapshot.documents.forEach { mergeDocument(it, changes) }
            snapshot.newestServerTime?.let { dao.advanceServerCursor(user.value, it) }
            changes
        }
        // Outside the transaction: the reminders read the database themselves.
        changes.deletedHabits.forEach { reminders.cancel(HabitId(it)) }
        changes.savedHabits.forEach { reminders.schedule(it) }
        if (changes.habits + changes.days + changes.leaves > 0) {
            Timber.i(
                "백업에서 습관 %d개와 날짜 %d개, 잎 %d장을 받았어요",
                changes.habits,
                changes.days,
                changes.leaves,
            )
        }
    }

    private suspend fun mergeDocument(document: HabitDocument, changes: MergeChanges) {
        mergeLeaves(document, changes)
        val stored = dao.getHabitBySyncId(document.syncId)
        // A document without readable habit fields says nothing about the habit, only its days.
        val backupTime = document.updatedAt.takeIf { document.deleted || document.habit != null }
        val habitId = when (newerOf(stored?.updatedAt, backupTime)) {
            Newer.BACKUP -> applyHabit(stored, document, changes)

            Newer.DEVICE -> {
                if (stored != null && !stored.pending) dao.markHabitPending(stored.id)
                stored?.takeUnless { it.deleted }?.id
            }

            Newer.NEITHER -> stored?.takeUnless { it.deleted }?.id
        }
        if (habitId != null) {
            document.days.forEach { mergeDay(habitId, it, changes) }
        }
    }

    /**
     * Gives the device every leaf of the document, and marks for sending those the document lacks: a
     * document version 0.1.0 wrote lists none, not even for its filled days, and a deletion made by
     * a device that had not heard of a leaf drops it.
     */
    private suspend fun mergeLeaves(document: HabitDocument, changes: MergeChanges) {
        val stored = dao.getLeaves(document.syncId).associateBy { it.date }
        val filledDays = document.days.filter { it.count >= it.target }.map { it.date }
        val dates = stored.keys + filledDays + document.leaves
        val changed = dates
            .map { LeafEntity(document.syncId, it, pending = it !in document.leaves) }
            .filter { it != stored[it.date] }
        dao.upsertLeaves(changed)
        changes.leaves += changed.count { it.date !in stored }
    }

    /** Stores the backup's version of the habit; returns its row id, or null once it is gone. */
    private suspend fun applyHabit(
        stored: HabitEntity?,
        document: HabitDocument,
        changes: MergeChanges,
    ): Long? {
        val updatedAt = checkNotNull(document.updatedAt)
        val record = document.habit
        if (document.deleted || record == null) {
            if (stored != null) {
                dao.deleteHabit(stored.id)
                changes.habits++
                if (!stored.deleted) changes.deletedHabits += stored.id
            }
            return null
        }
        changes.habits++
        val entity = if (stored == null) {
            val new = record.toNewEntity(document.syncId, updatedAt)
            new.copy(id = dao.insertHabit(new))
        } else {
            stored.withRecord(record, updatedAt).also { dao.updateHabit(it) }
        }
        changes.savedHabits += entity.toHabit()
        return entity.id
    }

    private suspend fun mergeDay(habitId: Long, day: DayRecord, changes: MergeChanges) {
        val stored = dao.getCheckIn(habitId, day.date)
        when (newerOf(stored?.updatedAt, day.updatedAt)) {
            // An undone day the device already forgot, such as its own undo coming back, is no
            // change.
            Newer.BACKUP -> when {
                day.count > 0 -> {
                    dao.upsertCheckIn(day.toEntity(habitId))
                    changes.days++
                }

                stored != null -> {
                    dao.deleteCheckIn(habitId, day.date)
                    changes.days++
                }
            }

            Newer.DEVICE -> if (stored != null && !stored.pending) {
                dao.markCheckInPending(habitId, day.date)
            }

            Newer.NEITHER -> Unit
        }
    }

    private enum class SendResult { NOTHING_PENDING, SENT, SOME_REFUSED }

    /** What one merge changed on the device, for the reminders and the log. */
    private class MergeChanges {
        var habits = 0
        var days = 0
        var leaves = 0
        val savedHabits = mutableListOf<Habit>()
        val deletedHabits = mutableListOf<Long>()
    }

    private companion object {
        val FIRST_RETRY_DELAY: Duration = 5.seconds
        val LONGEST_RETRY_DELAY: Duration = 10.minutes

        /** Doubles from [FIRST_RETRY_DELAY] with each failure in a row, up to the longest. */
        fun retryDelay(failures: Int): Duration =
            (FIRST_RETRY_DELAY * (1 shl (failures - 1).coerceAtMost(MAX_DOUBLINGS)))
                .coerceAtMost(LONGEST_RETRY_DELAY)

        const val MAX_DOUBLINGS = 10
    }
}
