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

package com.debugyu.kongi.domain.watchtoday.model

import com.debugyu.kongi.domain.house.model.Ambience
import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.pet.model.KongiCare
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage

/**
 * Kongi on the watch.
 *
 * @property mood how Kongi feels. A [WatchDay] has it as of the watch's own hour and taps; a
 *   [WatchToday] straight from the repository still has it as the phone last saw it.
 * @property recentDays how the days before the list's date went, or null when the phone's app is too
 *   old to say.
 * @property leavesToNextStage the leaves Kongi still needs to grow, as the phone last counted them:
 *   whether a tap here earns one is for the phone to say. Null once Kongi is grown, or when the
 *   phone's app is too old to say.
 * @property cabin the room Kongi lives in: as arranged on the phone, or the one every house starts
 *   with when the phone's app is too old to say.
 * @property ambience the air of the house, likewise.
 */
data class WatchKongi(
    val name: String,
    val stage: KongiStage,
    val mood: KongiMood,
    val recentDays: KongiCare? = null,
    val leavesToNextStage: Int? = null,
    val cabin: Cabin = Cabin.Default,
    val ambience: Ambience = Ambience.Default,
)
