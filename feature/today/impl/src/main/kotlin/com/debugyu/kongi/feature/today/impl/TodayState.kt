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
import com.debugyu.kongi.domain.house.model.House
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.feature.today.impl.model.TodayHabitUi
import com.debugyu.kongi.feature.today.impl.model.TodayProgressUi
import com.debugyu.kongi.ui.house.SceneConditions
import com.debugyu.kongi.ui.house.SceneLight
import com.debugyu.kongi.ui.pet.KongiAct
import java.time.LocalDate

/**
 * What the today screen shows.
 *
 * While [isLoading], only [date] means anything. [house] is Kongi's house as the user has arranged
 * it, seen in [conditions]. [kongiName] is null if no name is stored, and the screen then uses the
 * default name. [feedings] goes up by one for each successful check-in, which makes Kongi catch a
 * bamboo leaf and then do [act], the latest habit's, unless it is null. [leaves] are the bamboo
 * leaves left to spend. [unreadPostcards] is how many postcards from Kongi wait to be read.
 * [progress] is null while no habit is due.
 */
@Immutable
internal data class TodayState(
    val date: LocalDate,
    val house: House = House.Default,
    val conditions: SceneConditions = SceneConditions(SceneLight.Day),
    val kongiName: String? = null,
    val stage: KongiStage = KongiStage.Newborn,
    val mood: KongiMood = KongiMood.Calm,
    val feedings: Int = 0,
    val act: KongiAct? = null,
    val leaves: Int = 0,
    val unreadPostcards: Int = 0,
    val habits: List<TodayHabitUi> = emptyList(),
    val progress: TodayProgressUi? = null,
    val isLoading: Boolean = true,
    val userMessage: UiText? = null,
)
