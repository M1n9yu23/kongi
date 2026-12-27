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

package com.debugyu.kongi.domain.pet.repository

import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.EmptyOutcome
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.domain.pet.model.GrowthMilestone
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.domain.pet.model.Pet
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import java.time.LocalDate

/**
 * An in-memory [PetRepository] that follows the real contract, for tests.
 *
 * [pet] and [milestones] can be read and replaced directly to arrange a scene. Set
 * [writeFailure] to make every write fail with that error without changing anything, the way a
 * full disk would.
 */
class FakePetRepository(
    initialPet: Pet? = null,
    initialMilestones: List<GrowthMilestone> = emptyList(),
) : PetRepository {

    /** The adopted Kongi, or null before adopting. */
    val pet = MutableStateFlow(initialPet)

    /** Every recorded milestone, kept in stage order. */
    val milestones = MutableStateFlow(initialMilestones.sortedBy { it.stage })

    /** When not null, every write fails with this error and stores nothing. */
    var writeFailure: DataError.Local? = null

    /** How many writes [recordMilestones] has been asked for, successful or not. */
    var recordCalls: Int = 0
        private set

    override fun observePet(): Flow<Pet?> = pet

    override suspend fun adopt(pet: Pet): EmptyOutcome<DataError.Local> = write {
        this.pet.value = pet
    }

    override suspend fun rename(name: String): EmptyOutcome<DataError.Local> {
        val adopted = pet.value ?: return Outcome.Failure(DataError.Local.NOT_FOUND)
        return write { pet.value = adopted.copy(name = name) }
    }

    override fun observeMilestones(): Flow<List<GrowthMilestone>> = milestones

    override suspend fun recordMilestones(
        stage: KongiStage,
        reachedOn: LocalDate,
    ): EmptyOutcome<DataError.Local> {
        recordCalls++
        return write {
            milestones.update { recorded ->
                val known = recorded.map { it.stage }.toSet()
                val added = KongiStage.entries
                    .filter { it > KongiStage.Newborn && it <= stage && it !in known }
                    .map { GrowthMilestone(it, reachedOn) }
                if (added.isEmpty()) recorded else (recorded + added).sortedBy { it.stage }
            }
        }
    }

    private inline fun write(block: () -> Unit): EmptyOutcome<DataError.Local> =
        writeFailure?.let { Outcome.Failure(it) } ?: run {
            block()
            Outcome.Success(Unit)
        }
}
