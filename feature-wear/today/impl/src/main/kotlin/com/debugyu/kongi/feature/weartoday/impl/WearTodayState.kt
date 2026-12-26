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

package com.debugyu.kongi.feature.weartoday.impl

import androidx.compose.runtime.Immutable
import com.debugyu.kongi.core.presentation.UiText
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.feature.weartoday.impl.model.WearHabitUi
import com.debugyu.kongi.ui.pet.KongiAct
import java.time.LocalDate

/**
 * What the watch's today screen shows.
 *
 * [listDate] is the date of the habits on screen, which taps are sent for; null unless [content]
 * is [WearTodayContent.READY]. [progress] is null while no habit is due.
 *
 * [feedings] goes up by one for each tap that checks off a habit, which makes Kongi catch a bamboo
 * leaf and then do [act] unless it is null. [fedHabitId] is the habit of the latest one, and
 * [hapticsEnabled] whether the watch vibrates for it.
 */
@Immutable
internal data class WearTodayState(
    val content: WearTodayContent = WearTodayContent.LOADING,
    val listDate: LocalDate? = null,
    val stage: KongiStage = KongiStage.Newborn,
    val mood: KongiMood = KongiMood.Calm,
    val feedings: Int = 0,
    val act: KongiAct? = null,
    val fedHabitId: Long? = null,
    val hapticsEnabled: Boolean = true,
    val habits: List<WearHabitUi> = emptyList(),
    val progress: UiText? = null,
    val userMessage: UiText? = null,
)

internal enum class WearTodayContent {
    /** Before the first read of the watch's copy. */
    LOADING,

    /** Nothing has come from the phone yet. */
    NOT_RECEIVED,

    /** The phone's list is from another day; the watch has asked for today's. */
    OUTDATED,

    /** The phone has sent its list, but Kongi is not adopted there yet. */
    NOT_ADOPTED,

    /** Today's habits, possibly none. */
    READY,
}
