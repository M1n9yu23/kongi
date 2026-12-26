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

package com.debugyu.kongi.feature.wearpet.impl

import androidx.compose.runtime.Immutable
import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.ui.house.SceneConditions
import com.debugyu.kongi.ui.house.SceneLight
import com.debugyu.kongi.ui.watchtoday.WatchProgressUi

/**
 * What Kongi's screen on the watch shows.
 *
 * [name] is null while the watch knows of no Kongi. [mood] and [progress] count only when
 * [content] is [WearPetContent.READY]: on another day's list they would be yesterday's.
 * [progress] is null while no habit is due today.
 *
 * @property leavesToNextStage null once Kongi is grown, and while the phone does not say.
 * @property conditions the room at the watch's own hour.
 */
@Immutable
internal data class WearPetState(
    val content: WearPetContent = WearPetContent.LOADING,
    val name: String? = null,
    val stage: KongiStage = KongiStage.Newborn,
    val mood: KongiMood = KongiMood.Calm,
    val leavesToNextStage: Int? = null,
    val cabin: Cabin = Cabin.Default,
    val conditions: SceneConditions = SceneConditions(SceneLight.Day),
    val progress: WatchProgressUi? = null,
)

internal enum class WearPetContent {
    /** Before the first read of the watch's copy. */
    LOADING,

    /** Nothing has come from the phone yet. */
    NOT_RECEIVED,

    /** The phone's list is from another day; the watch has asked for today's. */
    OUTDATED,

    /** The phone has sent its list, but Kongi is not adopted there yet. */
    NOT_ADOPTED,

    /** Kongi with today's mood and progress. */
    READY,
}
