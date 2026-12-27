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

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isTrue
import com.debugyu.kongi.data.postcard.entity.PostcardEntity
import org.junit.jupiter.api.Test
import java.time.LocalDate

internal class PostcardSyncPlanTest {

    private val first = card(LocalDate.of(2026, 12, 14))
    private val second = card(LocalDate.of(2026, 12, 21))

    @Test
    fun emptyBackup_receivesEveryPostcardAndWhatWasRead() {
        val plan = planPostcardSync(listOf(first.copy(isRead = true), second), backup())

        assertThat(plan.store).isEmpty()
        assertThat(plan.upload.cards.map { it.firstDay })
            .containsExactly(first.firstDay, second.firstDay)
        assertThat(plan.upload.readDays).isEqualTo(setOf(first.firstDay))
    }

    @Test
    fun emptyDevice_takesEveryPostcardAsReadAsTheBackupSays() {
        val plan =
            planPostcardSync(emptyList(), backup(first, second, read = setOf(first.firstDay)))

        assertThat(plan.store).containsExactly(first.copy(isRead = true), second)
        assertThat(plan.upload.isEmpty).isTrue()
    }

    @Test
    fun weekWithTwo_keepsTheOneOfTheBackup() {
        val ours = first.copy(place = "RiceFields", returnedLeaves = 60)

        val plan = planPostcardSync(listOf(ours), backup(first))

        assertThat(plan.store).containsExactly(first)
        assertThat(plan.upload.isEmpty).isTrue()
    }

    @Test
    fun weekWithTwo_readHere_staysReadAndSaysSo() {
        val ours = first.copy(place = "RiceFields", isRead = true)

        val plan = planPostcardSync(listOf(ours), backup(first))

        assertThat(plan.store).containsExactly(first.copy(isRead = true))
        assertThat(plan.upload).isEqualTo(PostcardUpload(readDays = setOf(first.firstDay)))
    }

    @Test
    fun readOnAnotherDevice_becomesReadHere() {
        val plan = planPostcardSync(listOf(first), backup(first, read = setOf(first.firstDay)))

        assertThat(plan.store).containsExactly(first.copy(isRead = true))
        assertThat(plan.upload.isEmpty).isTrue()
    }

    @Test
    fun unreadablePostcard_keepsOursWithoutReplacingIt() {
        val snapshot = PostcardBackupSnapshot(
            cards = mapOf(first.firstDay to null),
            fromServer = true,
            hasPendingWrites = false,
        )

        val plan = planPostcardSync(listOf(first), snapshot)

        assertThat(plan.store).isEmpty()
        assertThat(plan.upload.isEmpty).isTrue()
    }

    @Test
    fun bothTheSame_doesNothing() {
        val read = first.copy(isRead = true)

        val plan = planPostcardSync(listOf(read), backup(first, read = setOf(first.firstDay)))

        assertThat(plan.store).isEmpty()
        assertThat(plan.upload.isEmpty).isTrue()
    }

    private fun card(firstDay: LocalDate) = PostcardEntity(
        firstDay = firstDay,
        place = "SnowyVillage",
        stage = "Little",
        keptHabits = "[]",
        opensBackdrop = false,
        returnedLeaves = 0,
        isRead = false,
    )

    private fun backup(vararg cards: PostcardEntity, read: Set<LocalDate> = emptySet()) =
        PostcardBackupSnapshot(
            cards = cards.associateBy { it.firstDay },
            readDays = read,
            fromServer = true,
            hasPendingWrites = false,
        )
}
