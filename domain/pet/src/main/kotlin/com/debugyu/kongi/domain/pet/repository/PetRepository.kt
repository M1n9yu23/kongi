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
import com.debugyu.kongi.domain.pet.model.GrowthMilestone
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.domain.pet.model.Pet
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/**
 * Owns what is stored about Kongi itself: its name and adoption date, and its growth journal.
 *
 * Kongi's bamboo leaves are not stored here. The habit domain keeps them, since a habit earns them.
 *
 * The device's database is the source of truth: every write lands there before the call returns,
 * and every flow re-emits after a write that changes what it shows.
 */
interface PetRepository {

    /** Emits Kongi, or null before it has been adopted. */
    fun observePet(): Flow<Pet?>

    /**
     * Stores [pet], replacing the Kongi adopted before if there is one. Its growth journal is
     * kept. The name has already passed [Pet.validateName].
     */
    suspend fun adopt(pet: Pet): EmptyOutcome<DataError.Local>

    /**
     * Gives the adopted Kongi another [name], which has already passed [Pet.validateName]. The day
     * it was adopted and its growth journal are kept, and the name it already has changes nothing.
     *
     * Fails with [DataError.Local.NOT_FOUND] when no Kongi has been adopted.
     */
    suspend fun rename(name: String): EmptyOutcome<DataError.Local>

    /** Emits every recorded milestone in stage order. */
    fun observeMilestones(): Flow<List<GrowthMilestone>>

    /**
     * Records every stage after [KongiStage.Newborn] up to [stage] that is not recorded yet as
     * reached on [reachedOn], in one write. Stages already recorded keep their first date, so
     * calling it again with the same or a lower stage changes nothing.
     */
    suspend fun recordMilestones(
        stage: KongiStage,
        reachedOn: LocalDate,
    ): EmptyOutcome<DataError.Local>
}
