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

package com.debugyu.kongi.feature.today.impl

import androidx.compose.runtime.Immutable
import com.debugyu.kongi.core.presentation.UiText
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.feature.today.impl.model.TodayHabitUi
import com.debugyu.kongi.feature.today.impl.model.TodayProgressUi
import java.time.LocalDate

/**
 * What the today screen shows.
 *
 * [kongiName] is null until the stored name has loaded, or if none is stored, and the screen then
 * shows the default name. [feedings] goes up by one for each successful check-in, which makes
 * Kongi catch a bamboo leaf. [progress] is null while no habit is due.
 */
@Immutable
internal data class TodayState(
    val date: LocalDate,
    val kongiName: String? = null,
    val stage: KongiStage = KongiStage.Newborn,
    val mood: KongiMood = KongiMood.Calm,
    val feedings: Int = 0,
    val habits: List<TodayHabitUi> = emptyList(),
    val progress: TodayProgressUi? = null,
    val isLoading: Boolean = true,
    val userMessage: UiText? = null,
)
