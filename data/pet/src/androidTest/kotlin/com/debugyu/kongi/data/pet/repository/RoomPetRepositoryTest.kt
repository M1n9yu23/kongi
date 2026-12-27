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

package com.debugyu.kongi.data.pet.repository

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.FakeAppClock
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.data.pet.PetDatabase
import com.debugyu.kongi.data.pet.entity.GrowthMilestoneEntity
import com.debugyu.kongi.domain.pet.model.GrowthMilestone
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.domain.pet.model.Pet
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/** The repository over a real in-memory `pet.db`, held to the [PetRepository] contract. */
@RunWith(AndroidJUnit4::class)
internal class RoomPetRepositoryTest {

    private val clock = FakeAppClock(NOW, ZoneOffset.UTC)
    private lateinit var database: PetDatabase
    private lateinit var repository: RoomPetRepository

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, PetDatabase::class.java).build()
        repository = RoomPetRepository(database, database.petDao(), clock)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun observePet_beforeAdopting_emitsNull() = runTest {
        assertThat(repository.observePet().first()).isNull()
    }

    @Test
    fun adopt_thenAdoptAgain_emitsEachPetAndKeepsOneRow() = runTest {
        val first = Pet(name = "콩이", adoptedOn = TODAY.minusDays(3))
        val second = Pet(name = "판순이", adoptedOn = TODAY)

        repository.observePet().test {
            assertThat(awaitItem()).isNull()

            assertThat(repository.adopt(first)).isEqualTo(Outcome.Success(Unit))
            assertThat(awaitItem()).isEqualTo(first)

            repository.adopt(second)
            assertThat(awaitItem()).isEqualTo(second)
        }
        val rows = database.openHelper.readableDatabase.query("SELECT COUNT(*) FROM pet").use {
            it.moveToFirst()
            it.getInt(0)
        }
        assertThat(rows).isEqualTo(1)
    }

    @Test
    fun rename_adopted_changesOnlyTheNameAndKeepsTheTime() = runTest {
        repository.adopt(Pet(name = "콩이", adoptedOn = TODAY.minusDays(3)))
        repository.recordMilestones(KongiStage.Baby, TODAY)

        assertThat(repository.rename("판순이")).isEqualTo(Outcome.Success(Unit))

        assertThat(repository.observePet().first())
            .isEqualTo(Pet(name = "판순이", adoptedOn = TODAY.minusDays(3)))
        assertThat(repository.observeMilestones().first())
            .containsExactly(GrowthMilestone(KongiStage.Baby, TODAY))
        assertThat(database.petDao().getPet()?.renamedAt).isEqualTo(NOW.toEpochMilli())
    }

    @Test
    fun rename_sameName_isNotCountedAsARename() = runTest {
        repository.adopt(Pet(name = "콩이", adoptedOn = TODAY))

        assertThat(repository.rename("콩이")).isEqualTo(Outcome.Success(Unit))

        assertThat(database.petDao().getPet()?.renamedAt).isEqualTo(0L)
    }

    @Test
    fun rename_nothingAdopted_failsNotFound() = runTest {
        assertThat(repository.rename("콩이"))
            .isEqualTo(Outcome.Failure(DataError.Local.NOT_FOUND))
        assertThat(repository.observePet().first()).isNull()
    }

    @Test
    fun rename_diskFull_failsDiskFullAndKeepsTheName() = runTest {
        repository.adopt(Pet(name = "콩이", adoptedOn = TODAY))
        database.capAtCurrentSize()

        assertThat(repository.rename("판".repeat(LARGER_THAN_A_PAGE)))
            .isEqualTo(Outcome.Failure(DataError.Local.DISK_FULL))
        assertThat(repository.observePet().first()?.name).isEqualTo("콩이")
    }

    @Test
    fun recordMilestones_newborn_recordsNothing() = runTest {
        repository.recordMilestones(KongiStage.Newborn, TODAY)

        assertThat(repository.observeMilestones().first()).isEmpty()
    }

    @Test
    fun recordMilestones_skippedStages_recordsEachInStageOrder() = runTest {
        repository.recordMilestones(KongiStage.Young, TODAY)

        assertThat(repository.observeMilestones().first()).containsExactly(
            GrowthMilestone(KongiStage.Baby, TODAY),
            GrowthMilestone(KongiStage.Little, TODAY),
            GrowthMilestone(KongiStage.Young, TODAY),
        )
    }

    @Test
    fun recordMilestones_stageAlreadyRecorded_keepsFirstDateAndAddsOnlyNewOnes() = runTest {
        repository.recordMilestones(KongiStage.Baby, TODAY.minusDays(10))

        repository.recordMilestones(KongiStage.Little, TODAY)

        assertThat(repository.observeMilestones().first()).containsExactly(
            GrowthMilestone(KongiStage.Baby, TODAY.minusDays(10)),
            GrowthMilestone(KongiStage.Little, TODAY),
        )
    }

    @Test
    fun recordMilestones_nothingNew_doesNotReEmit() = runTest {
        repository.recordMilestones(KongiStage.Baby, TODAY.minusDays(1))

        repository.observeMilestones().test {
            assertThat(awaitItem()).containsExactly(
                GrowthMilestone(KongiStage.Baby, TODAY.minusDays(1)),
            )

            repository.recordMilestones(KongiStage.Baby, TODAY)
            repository.recordMilestones(KongiStage.Little, TODAY)

            assertThat(awaitItem()).containsExactly(
                GrowthMilestone(KongiStage.Baby, TODAY.minusDays(1)),
                GrowthMilestone(KongiStage.Little, TODAY),
            )
        }
    }

    @Test
    fun observeMilestones_unknownStageFromNewerVersion_isSkipped() = runTest {
        database.petDao().insertMilestonesIfAbsent(
            listOf(
                GrowthMilestoneEntity(stage = "Baby", reachedOn = TODAY),
                GrowthMilestoneEntity(stage = "Fruit", reachedOn = TODAY),
            ),
        )

        assertThat(repository.observeMilestones().first())
            .containsExactly(GrowthMilestone(KongiStage.Baby, TODAY))
    }

    @Test
    fun adopt_diskFull_failsDiskFullAndStoresNothing() = runTest {
        database.capAtCurrentSize()

        val outcome = repository.adopt(
            Pet(name = "판".repeat(LARGER_THAN_A_PAGE), adoptedOn = TODAY),
        )

        assertThat(outcome).isEqualTo(Outcome.Failure(DataError.Local.DISK_FULL))
        assertThat(repository.observePet().first()).isNull()
    }

    /**
     * Stops the database from growing past the pages it has now, which SQLite reports exactly as
     * it reports a full disk.
     */
    private fun PetDatabase.capAtCurrentSize() {
        val db = openHelper.writableDatabase
        val pages = db.query("PRAGMA page_count").use { cursor ->
            cursor.moveToFirst()
            cursor.getLong(0)
        }
        db.query("PRAGMA max_page_count = $pages").use { it.moveToFirst() }
    }

    private companion object {
        /** A Thursday. */
        val TODAY: LocalDate = LocalDate.of(2026, 12, 10)
        val NOW: Instant = Instant.parse("2026-12-10T05:00:00Z")

        /** Longer than SQLite's default 4 KiB page, so a row this long always needs a new page. */
        const val LARGER_THAN_A_PAGE = 100_000
    }
}
