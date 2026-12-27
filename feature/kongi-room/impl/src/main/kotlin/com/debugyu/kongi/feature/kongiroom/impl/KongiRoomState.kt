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

package com.debugyu.kongi.feature.kongiroom.impl

import androidx.compose.runtime.Immutable
import com.debugyu.kongi.core.presentation.UiText
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.feature.kongiroom.impl.model.GrowthJournalEntryUi
import com.debugyu.kongi.feature.kongiroom.impl.model.KongiGrowthUi
import java.time.LocalDate

/**
 * What Kongi's room shows.
 *
 * [name] is null when no Kongi is stored; the room then shows the default name, which cannot be
 * changed. [isRenaming] shows the field for another name, and [newNameError] says under it why the
 * last try failed, until the text is edited. [growth] is null until Kongi has loaded. [journal] is
 * in stage order, starting with the day Kongi was adopted. [today] is the device's date, which
 * decides whether a journal date needs its year.
 */
@Immutable
internal data class KongiRoomState(
    val today: LocalDate,
    val content: KongiRoomContent = KongiRoomContent.LOADING,
    val name: String? = null,
    val isRenaming: Boolean = false,
    val newNameError: UiText? = null,
    val stage: KongiStage = KongiStage.Newborn,
    val mood: KongiMood = KongiMood.Calm,
    val growth: KongiGrowthUi? = null,
    val journal: List<GrowthJournalEntryUi> = emptyList(),
)
