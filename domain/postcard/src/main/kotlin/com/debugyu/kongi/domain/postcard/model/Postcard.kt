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

package com.debugyu.kongi.domain.postcard.model

import com.debugyu.kongi.domain.pet.model.KongiStage
import java.time.LocalDate

/**
 * What Kongi sent home about one week. It stays as it arrived, whatever happens to the habits, the
 * records or Kongi afterwards.
 *
 * @property firstDay the first of the seven days it is about, which also identifies it.
 * @property stage how far Kongi had grown by the end of that week.
 * @property keptHabits the habits filled at least once that week, most days first. Empty for a week
 *   whose every completion fell short of its target.
 * @property opensBackdrop whether it brought [PostcardPlace.backdrop] to a user who did not have it.
 * @property returnedLeaves the bamboo leaves it gave back because the user had already paid for that
 *   backdrop, or 0.
 * @property isRead whether the user has seen it arrive.
 */
data class Postcard(
    val firstDay: LocalDate,
    val place: PostcardPlace,
    val stage: KongiStage,
    val keptHabits: List<KeptHabit>,
    val opensBackdrop: Boolean = false,
    val returnedLeaves: Int = 0,
    val isRead: Boolean = false,
) {

    /** The last of the seven days it is about. */
    val lastDay: LocalDate get() = firstDay.plusDays(DAYS - 1)

    /** The season its picture shows. */
    val season: Season get() = Season.of(lastDay)

    /** The seven days it is about, in order. */
    val days: List<LocalDate> get() = weekFrom(firstDay)

    companion object {
        /** The days one postcard is about. */
        const val DAYS: Long = 7
    }
}

/** Returns [firstDay] and the six days after it. */
internal fun weekFrom(firstDay: LocalDate): List<LocalDate> =
    (0 until Postcard.DAYS).map { firstDay.plusDays(it) }
