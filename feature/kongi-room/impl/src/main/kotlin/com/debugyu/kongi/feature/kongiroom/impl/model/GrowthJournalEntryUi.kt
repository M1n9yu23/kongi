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

package com.debugyu.kongi.feature.kongiroom.impl.model

import androidx.compose.runtime.Immutable
import com.debugyu.kongi.domain.pet.model.GrowthMilestone
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.domain.pet.model.Pet
import java.time.LocalDate

/**
 * One line of Kongi's growth journal: the day Kongi first reached [stage]. The line for
 * [KongiStage.Newborn] is the day Kongi was adopted, since it comes home as a newborn cub.
 */
@Immutable
internal data class GrowthJournalEntryUi(val stage: KongiStage, val date: LocalDate)

/**
 * Kongi's journal in stage order: the day [pet] was adopted, when there is one, then each
 * recorded milestone.
 */
internal fun growthJournalOf(
    pet: Pet?,
    milestones: List<GrowthMilestone>,
): List<GrowthJournalEntryUi> = buildList {
    if (pet != null) add(GrowthJournalEntryUi(KongiStage.Newborn, pet.adoptedOn))
    milestones.forEach { add(GrowthJournalEntryUi(it.stage, it.reachedOn)) }
}
