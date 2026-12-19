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

package com.debugyu.kongi.domain.account.usecase

import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import com.debugyu.kongi.domain.account.FakeCloudBackupParticipant
import com.debugyu.kongi.domain.account.model.BackupSyncState
import com.debugyu.kongi.domain.account.model.UserId
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import java.time.Instant

internal class ObserveLastBackupUseCaseTest {

    private val habits = FakeCloudBackupParticipant()
    private val pet = FakeCloudBackupParticipant()
    private val observeLastBackup = ObserveLastBackupUseCase(setOf(habits, pet))

    @Test
    fun noParticipants_emitsNull() = runTest {
        assertThat(ObserveLastBackupUseCase(emptySet())(USER).first()).isNull()
    }

    @Test
    fun oneParticipantNeverSynced_emitsNull() = runTest {
        habits.syncStates.value = mapOf(USER to upToDate(EARLIER))

        assertThat(observeLastBackup(USER).first()).isNull()
    }

    @Test
    fun everyParticipantUpToDate_emitsTheLatestTime() = runTest {
        habits.syncStates.value = mapOf(USER to upToDate(LATER))
        pet.syncStates.value = mapOf(USER to upToDate(EARLIER))

        assertThat(observeLastBackup(USER).first()).isEqualTo(LATER)
    }

    @Test
    fun oneParticipantBehind_emitsItsTimeOverALaterOne() = runTest {
        habits.syncStates.value = mapOf(USER to upToDate(LATEST))
        pet.syncStates.value = mapOf(USER to behind(EARLIER))

        assertThat(observeLastBackup(USER).first()).isEqualTo(EARLIER)
    }

    @Test
    fun oneParticipantBehind_emitsItsTimeOverAnEarlierOne() = runTest {
        habits.syncStates.value = mapOf(USER to upToDate(EARLIER))
        pet.syncStates.value = mapOf(USER to behind(LATER))

        assertThat(observeLastBackup(USER).first()).isEqualTo(LATER)
    }

    @Test
    fun everyParticipantBehind_emitsTheEarliestTime() = runTest {
        habits.syncStates.value = mapOf(USER to behind(LATER))
        pet.syncStates.value = mapOf(USER to behind(EARLIER))

        assertThat(observeLastBackup(USER).first()).isEqualTo(EARLIER)
    }

    @Test
    fun anotherUsersStates_areNotCounted() = runTest {
        habits.syncStates.value = mapOf(OTHER to upToDate(LATER))
        pet.syncStates.value = mapOf(OTHER to upToDate(LATER), USER to upToDate(EARLIER))

        assertThat(observeLastBackup(USER).first()).isNull()
    }

    @Test
    fun oneParticipantSyncingWhileTheOtherStaysUpToDate_emitsEachSync() = runTest {
        habits.syncStates.value = mapOf(USER to upToDate(EARLIER))
        pet.syncStates.value = mapOf(USER to upToDate(EARLIER))

        observeLastBackup(USER).test {
            assertThat(awaitItem()).isEqualTo(EARLIER)
            habits.syncStates.value = mapOf(USER to behind(EARLIER))
            expectNoEvents()
            habits.syncStates.value = mapOf(USER to upToDate(LATER))
            assertThat(awaitItem()).isEqualTo(LATER)
            habits.syncStates.value = mapOf(USER to behind(LATER))
            habits.syncStates.value = mapOf(USER to upToDate(LATEST))
            assertThat(awaitItem()).isEqualTo(LATEST)
        }
    }

    private fun upToDate(at: Instant) = BackupSyncState(at, isUpToDate = true)

    private fun behind(at: Instant) = BackupSyncState(at, isUpToDate = false)

    private companion object {
        val USER = UserId("user-1")
        val OTHER = UserId("user-2")
        val EARLIER: Instant = Instant.parse("2026-12-14T05:00:00Z")
        val LATER: Instant = Instant.parse("2026-12-14T06:00:00Z")
        val LATEST: Instant = Instant.parse("2026-12-14T07:00:00Z")
    }
}
