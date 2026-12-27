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

import com.debugyu.kongi.core.database.storageCall
import com.debugyu.kongi.core.database.writeTransaction
import com.debugyu.kongi.core.domain.AppClock
import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.EmptyOutcome
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.core.domain.changeTimeAfter
import com.debugyu.kongi.data.pet.PetDatabase
import com.debugyu.kongi.data.pet.dao.PetDao
import com.debugyu.kongi.data.pet.mapper.toEntity
import com.debugyu.kongi.data.pet.mapper.toMilestoneOrNull
import com.debugyu.kongi.data.pet.mapper.toPet
import com.debugyu.kongi.domain.pet.model.GrowthMilestone
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.domain.pet.model.Pet
import com.debugyu.kongi.domain.pet.repository.PetRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import timber.log.Timber
import java.time.Instant
import java.time.LocalDate
import javax.inject.Inject

/**
 * [PetRepository] over `pet.db`.
 *
 * Unscoped: all state lives in the database, and Room notifies every flow on it whichever
 * instance wrote.
 */
internal class RoomPetRepository @Inject constructor(
    private val database: PetDatabase,
    private val dao: PetDao,
    private val clock: AppClock,
) : PetRepository {

    override fun observePet(): Flow<Pet?> =
        dao.observePet().map { it?.toPet() }.distinctUntilChanged()

    override suspend fun adopt(pet: Pet): EmptyOutcome<DataError.Local> = storageCall(SUBJECT) {
        dao.upsertPet(pet.toEntity())
        Timber.i("콩이를 데려왔어요")
        Outcome.Success(Unit)
    }

    override suspend fun rename(name: String): EmptyOutcome<DataError.Local> =
        storageCall(SUBJECT) {
            database.writeTransaction {
                val pet = dao.getPet()
                    ?: return@writeTransaction Outcome.Failure(DataError.Local.NOT_FOUND)
                if (pet.name != name) {
                    val renamedAt = clock.changeTimeAfter(Instant.ofEpochMilli(pet.renamedAt))
                    dao.upsertPet(pet.copy(name = name, renamedAt = renamedAt.toEpochMilli()))
                    Timber.i("콩이 이름을 바꿨어요")
                }
                Outcome.Success(Unit)
            }
        }

    override fun observeMilestones(): Flow<List<GrowthMilestone>> =
        dao.observeMilestones().map { rows ->
            rows.mapNotNull { it.toMilestoneOrNull() }.sortedBy { it.stage }
        }.distinctUntilChanged()

    override suspend fun recordMilestones(
        stage: KongiStage,
        reachedOn: LocalDate,
    ): EmptyOutcome<DataError.Local> = storageCall(SUBJECT) {
        val milestones = KongiStage.entries
            .filter { it > KongiStage.Newborn && it <= stage }
            .map { GrowthMilestone(it, reachedOn).toEntity() }
        if (milestones.isNotEmpty()) {
            val added = dao.insertMilestonesIfAbsent(milestones).count { it != SKIPPED_ROW }
            if (added > 0) Timber.i("성장 일지에 새 단계 %d개를 적었어요 (지금 %s)", added, stage)
        }
        Outcome.Success(Unit)
    }

    private companion object {
        /** The row id Room returns for a row the `IGNORE` strategy skipped. */
        const val SKIPPED_ROW = -1L

        const val SUBJECT = "콩이"
    }
}
