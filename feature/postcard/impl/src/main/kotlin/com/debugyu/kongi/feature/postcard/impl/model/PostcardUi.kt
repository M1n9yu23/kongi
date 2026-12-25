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

package com.debugyu.kongi.feature.postcard.impl.model

import androidx.compose.runtime.Immutable
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.domain.postcard.model.Postcard
import com.debugyu.kongi.domain.postcard.model.PostcardPlace
import com.debugyu.kongi.domain.postcard.model.Season
import java.time.LocalDate

/**
 * A postcard about the week from [firstDay] to [lastDay], which Kongi at [stage] sent from [place].
 * [habits] are what was kept that week, the most often kept first. It is empty when nothing was more
 * than started. [gift] is what came with it, if anything.
 */
@Immutable
internal data class PostcardUi(
    val firstDay: LocalDate,
    val lastDay: LocalDate,
    val place: PostcardPlace,
    val season: Season,
    val stage: KongiStage,
    val habits: List<KeptHabitUi>,
    val gift: PostcardGiftUi? = null,
)

/** A habit on the back of a postcard, kept on [days] days of its week. */
@Immutable
internal data class KeptHabitUi(val name: String, val icon: HabitIcon, val days: Int)

/** What a postcard brought home. */
internal sealed interface PostcardGiftUi {

    /** The place on the picture, as a backdrop for the yard. */
    data object Backdrop : PostcardGiftUi

    /** The [count] leaves the user had paid for that backdrop. */
    data class ReturnedLeaves(val count: Int) : PostcardGiftUi
}

internal fun Postcard.toUi(): PostcardUi = PostcardUi(
    firstDay = firstDay,
    lastDay = lastDay,
    place = place,
    season = season,
    stage = stage,
    habits = keptHabits.map { KeptHabitUi(name = it.name, icon = it.icon, days = it.days) },
    gift = when {
        opensBackdrop -> PostcardGiftUi.Backdrop
        returnedLeaves > 0 -> PostcardGiftUi.ReturnedLeaves(returnedLeaves)
        else -> null
    },
)
