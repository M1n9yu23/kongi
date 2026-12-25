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

package com.debugyu.kongi.data.postcard.repository

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.data.postcard.PostcardDatabase
import com.debugyu.kongi.data.postcard.PostcardUserDataParticipant
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.domain.postcard.model.KeptHabit
import com.debugyu.kongi.domain.postcard.model.Postcard
import com.debugyu.kongi.domain.postcard.model.PostcardPlace
import com.debugyu.kongi.domain.postcard.repository.PostcardRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

/** The repository over a real in-memory `postcard.db`, held to the [PostcardRepository] contract. */
@RunWith(AndroidJUnit4::class)
internal class RoomPostcardRepositoryTest {

    private lateinit var database: PostcardDatabase
    private lateinit var repository: RoomPostcardRepository

    private val december = Postcard(
        firstDay = LocalDate.of(2026, 12, 14),
        place = PostcardPlace.SnowyVillage,
        stage = KongiStage.Little,
        keptHabits = listOf(KeptHabit("Read", HabitIcon.BOOK, days = 5)),
        opensBackdrop = true,
        returnedLeaves = 60,
    )
    private val january = Postcard(
        firstDay = LocalDate.of(2027, 1, 4),
        place = PostcardPlace.RiceFields,
        stage = KongiStage.Young,
        keptHabits = emptyList(),
    )

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, PostcardDatabase::class.java).build()
        repository = RoomPostcardRepository(database.postcardDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun addPostcard_outOfOrder_emitsTheLatestWeekFirst() = runTest {
        repository.observePostcards().test {
            assertThat(awaitItem()).isEmpty()

            repository.addPostcard(january)
            assertThat(awaitItem()).containsExactly(january)

            repository.addPostcard(december)
            assertThat(awaitItem()).containsExactly(january, december)
        }
    }

    @Test
    fun addPostcard_weekHasOne_keepsTheFirst() = runTest {
        repository.addPostcard(december)

        val outcome = repository.addPostcard(january.copy(firstDay = december.firstDay))

        assertThat(outcome).isEqualTo(Outcome.Success(Unit))
        assertThat(repository.observePostcards().first()).containsExactly(december)
    }

    @Test
    fun markRead_someWeeks_leavesTheOthers() = runTest {
        repository.addPostcard(december)
        repository.addPostcard(january)

        repository.markRead(setOf(december.firstDay, LocalDate.of(2020, 1, 6)))

        assertThat(repository.observePostcards().first())
            .containsExactly(january, december.copy(isRead = true))
    }

    @Test
    fun addPostcard_diskFull_failsDiskFullAndKeepsTheOthers() = runTest {
        repository.addPostcard(december)
        database.capAtCurrentSize()

        val outcome = repository.addPostcard(
            january.copy(keptHabits = List(MORE_THAN_A_PAGE) { KeptHabit("H", HabitIcon.SUN, 1) }),
        )

        assertThat(outcome).isEqualTo(Outcome.Failure(DataError.Local.DISK_FULL))
        assertThat(repository.observePostcards().first()).containsExactly(december)
    }

    @Test
    fun clearUserData_leavesNoPostcard() = runTest {
        repository.addPostcard(december)

        val outcome = PostcardUserDataParticipant(database.postcardDao()).clearUserData()

        assertThat(outcome).isEqualTo(Outcome.Success(Unit))
        assertThat(repository.observePostcards().first()).isEmpty()
    }

    /** Stops the database from growing, which SQLite reports exactly as it reports a full disk. */
    private fun PostcardDatabase.capAtCurrentSize() {
        val db = openHelper.writableDatabase
        val pages = db.query("PRAGMA page_count").use { cursor ->
            cursor.moveToFirst()
            cursor.getLong(0)
        }
        db.query("PRAGMA max_page_count = $pages").use { it.moveToFirst() }
    }

    private companion object {
        /** Enough habits that their JSON never fits into SQLite's default 4 KiB page. */
        const val MORE_THAN_A_PAGE = 2_000
    }
}
