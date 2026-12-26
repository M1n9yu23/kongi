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

import com.debugyu.kongi.domain.pet.model.KongiCare
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.isKongiAsleepAt
import com.debugyu.kongi.domain.pet.model.kongiMoodAt
import java.time.LocalTime

/**
 * Returns the list with Kongi in the mood it is in at [time], going by the counts on the list.
 *
 * The phone may be out of reach for hours, so its word on the mood is only used when it did not
 * send what the mood is worked out from. Even then the list alone tells some of it: Kongi sparkles
 * once everything is done, and one filled habit lifts a gloomy Kongi. A mood that rested on the
 * phone's hour or on a tap since taken back falls back to [KongiMood.Calm].
 */
internal fun WatchToday.withMoodAt(time: LocalTime): WatchToday {
    val kongi = kongi ?: return this
    val expected = habits.filter { it.isExpected }
    val care = KongiCare(due = expected.size, filled = expected.count { it.isFilled })
    val mood = when {
        kongi.recentDays != null -> kongiMoodAt(time, care, kongi.recentDays)

        isKongiAsleepAt(time) -> KongiMood.Asleep

        care.due > 0 && care.filled == care.due -> KongiMood.Sparkling

        else -> when (kongi.mood) {
            KongiMood.Cheerful, KongiMood.Calm -> kongi.mood
            KongiMood.Gloomy -> if (care.filled > 0) KongiMood.Calm else KongiMood.Gloomy
            KongiMood.Sparkling, KongiMood.Asleep -> KongiMood.Calm
        }
    }
    return copy(kongi = kongi.copy(mood = mood))
}

/**
 * Returns Kongi as it waits for the phone's list at [time]: asleep at night, otherwise calm, since
 * another day's mood came from that day's habits.
 */
internal fun WatchKongi.waitingAt(time: LocalTime): WatchKongi =
    copy(mood = if (isKongiAsleepAt(time)) KongiMood.Asleep else KongiMood.Calm)
