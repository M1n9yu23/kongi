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

package com.debugyu.kongi.data.postcard

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import com.debugyu.kongi.core.domain.FakeAppClock
import com.debugyu.kongi.core.domain.FakeClockTicks
import com.debugyu.kongi.domain.account.CloudBackupParticipant
import com.debugyu.kongi.domain.account.FakeCloudBackupParticipant
import com.debugyu.kongi.domain.account.model.Account
import com.debugyu.kongi.domain.account.model.AccountState
import com.debugyu.kongi.domain.account.model.BackupSyncState
import com.debugyu.kongi.domain.account.model.UserId
import com.debugyu.kongi.domain.account.repository.FakeAccountRepository
import com.debugyu.kongi.domain.account.usecase.ObserveLastBackupUseCase
import com.debugyu.kongi.domain.habit.model.CheckIn
import com.debugyu.kongi.domain.habit.model.Habit
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.habit.model.Schedule
import com.debugyu.kongi.domain.habit.repository.FakeHabitRepository
import com.debugyu.kongi.domain.habit.repository.HabitRepository
import com.debugyu.kongi.domain.house.repository.FakeHouseRepository
import com.debugyu.kongi.domain.pet.repository.FakePetRepository
import com.debugyu.kongi.domain.postcard.repository.FakePostcardRepository
import com.debugyu.kongi.domain.postcard.usecase.DeliverPostcardsUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import java.time.DayOfWeek
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

internal class PostcardDeliveryInitializerTest {

    /** A Sunday: weeks that start on Sunday have just begun, those from Monday on end tonight. */
    private val sunday = LocalDate.of(2026, 12, 20)
    private val clock = FakeAppClock(
        instant = Instant.parse("2026-12-20T03:00:00Z"),
        zone = ZoneId.of("Asia/Seoul"),
        firstDayOfWeek = DayOfWeek.MONDAY,
    )
    private val ticks = FakeClockTicks()
    private val postcards = FakePostcardRepository()

    private val user = UserId("user-1")
    private val signedIn = AccountState.SignedIn(Account(user, email = null))
    private val synced = mapOf(user to BackupSyncState(clock.instant, isUpToDate = true))
    private val accounts = FakeAccountRepository()
    private val habitBackup = FakeCloudBackupParticipant()
    private val postcardBackup = FakeCloudBackupParticipant()

    private val habit = Habit(
        id = HabitId(1),
        name = "Read",
        icon = HabitIcon.BOOK,
        schedule = Schedule.Daily,
        dailyTarget = 1,
        reminderTimes = emptyList(),
        archived = false,
        createdOn = sunday.minusDays(30),
    )
    private val habits = FakeHabitRepository(
        initialHabits = listOf(habit),
        initialCheckIns = listOf(CheckIn(habit.id, sunday.minusDays(2), count = 1, target = 1)),
    )

    /** Starts it in a scope like the app's, where an exception that escapes fails the test. */
    private fun TestScope.initialize(
        habits: HabitRepository = this@PostcardDeliveryInitializerTest.habits,
        backups: Set<CloudBackupParticipant> = setOf(habitBackup, postcardBackup),
    ): Job {
        val job = SupervisorJob()
        val deliver = DeliverPostcardsUseCase(
            habits,
            FakePetRepository(),
            FakeHouseRepository(),
            postcards,
            clock,
        )
        val scope = CoroutineScope(job + UnconfinedTestDispatcher(testScheduler))
        PostcardDeliveryInitializer(
            scope,
            clock,
            ticks,
            accounts,
            ObserveLastBackupUseCase(backups),
            deliver,
        ).initialize()
        return job
    }

    private val firstDays get() = postcards.postcards.value.map { it.firstDay }

    @Test
    fun initialize_weekOverInTheDevicesCalendar_deliversAtOnce() = runTest {
        clock.firstDayOfWeek = DayOfWeek.SUNDAY

        val job = initialize()

        assertThat(firstDays).containsExactly(sunday.minusDays(7))
        job.cancel()
    }

    @Test
    fun initialize_weekEndsWhileRunning_deliversOnTheNewDay() = runTest {
        val job = initialize()
        assertThat(firstDays).isEmpty()

        clock.instant += Duration.ofDays(1)
        ticks.tick()

        assertThat(firstDays).containsExactly(sunday.minusDays(6))
        job.cancel()
    }

    @Test
    fun initialize_readFails_triesAgainTheNextDay() = runTest {
        var isBroken = true
        val flaky = object : HabitRepository by habits {
            override fun observeHabits(): Flow<List<Habit>> =
                if (isBroken) flow { throw IllegalStateException() } else habits.observeHabits()
        }
        clock.instant += Duration.ofDays(1)
        val job = initialize(flaky)
        assertThat(firstDays).isEmpty()

        isBroken = false
        clock.instant += Duration.ofDays(1)
        ticks.tick()

        assertThat(firstDays).containsExactly(sunday.minusDays(6))
        job.cancel()
    }

    @Test
    fun initialize_signedInBeforeTheFirstSync_waitsForEveryDomain() = runTest {
        clock.firstDayOfWeek = DayOfWeek.SUNDAY
        accounts.state.value = signedIn

        val job = initialize()
        habitBackup.syncStates.value = synced
        ticks.tick()
        assertThat(firstDays).isEmpty()

        postcardBackup.syncStates.value = synced

        assertThat(firstDays).containsExactly(sunday.minusDays(7))
        job.cancel()
    }

    @Test
    fun initialize_signedInAndSyncedBefore_deliversAtOnce() = runTest {
        clock.firstDayOfWeek = DayOfWeek.SUNDAY
        accounts.state.value = signedIn
        val offline = mapOf(user to BackupSyncState(clock.instant, isUpToDate = false))
        habitBackup.syncStates.value = offline
        postcardBackup.syncStates.value = offline

        val job = initialize()

        assertThat(firstDays).containsExactly(sunday.minusDays(7))
        job.cancel()
    }

    @Test
    fun signInOnTheSameDay_deliversFromTheRecordsItBrings() = runTest {
        clock.firstDayOfWeek = DayOfWeek.SUNDAY
        val brought = habits.checkIns.value
        habits.checkIns.value = emptyList()
        val job = initialize()
        assertThat(firstDays).isEmpty()

        accounts.state.value = signedIn
        habits.checkIns.value = brought
        assertThat(firstDays).isEmpty()
        habitBackup.syncStates.value = synced
        postcardBackup.syncStates.value = synced

        assertThat(firstDays).containsExactly(sunday.minusDays(7))
        job.cancel()
    }

    @Test
    fun initialize_syncStateUnreadable_doesNotCrashOrDeliver() = runTest {
        clock.firstDayOfWeek = DayOfWeek.SUNDAY
        accounts.state.value = signedIn
        val broken = object : CloudBackupParticipant by habitBackup {
            override fun observeSyncState(userId: UserId): Flow<BackupSyncState> =
                flow { throw IllegalStateException() }
        }

        val job = initialize(backups = setOf(broken))

        assertThat(firstDays).isEmpty()
        job.cancel()
    }
}
