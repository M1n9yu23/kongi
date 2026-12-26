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

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.pet.model.KongiCare
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import java.time.LocalDate
import java.time.LocalTime

internal class WatchKongiMoodTest {

    private fun habit(id: Long, count: Int, week: WatchWeek? = null) =
        WatchHabit(HabitId(id), "습관 $id", HabitIcon.WATER, count = count, target = 1, week = week)

    private fun list(mood: KongiMood, recentDays: KongiCare?, vararg habits: WatchHabit) =
        WatchToday(
            date = LocalDate.of(2026, 12, 13),
            kongi = WatchKongi("콩이", KongiStage.Baby, mood, recentDays),
            habits = habits.toList(),
        )

    /** From a phone whose app does not send the days before, with one habit of two filled or none. */
    @ParameterizedTest(name = "{0} at {1}, {2} filled -> {3}")
    @CsvSource(
        "Cheerful, 12:00, 0, Cheerful",
        "Calm, 12:00, 1, Calm",
        "Gloomy, 12:00, 0, Gloomy",
        "Gloomy, 12:00, 1, Calm",
        "Gloomy, 12:00, 2, Sparkling",
        // Taken back on the watch, and sent at night but looked at in the morning.
        "Sparkling, 12:00, 1, Calm",
        "Asleep, 06:00, 0, Calm",
        "Cheerful, 23:00, 2, Asleep",
    )
    fun withMoodAt_olderPhone_changesWhatTheListAloneTells(
        sent: KongiMood,
        time: LocalTime,
        filled: Int,
        expected: KongiMood,
    ) {
        val today = list(
            sent,
            null,
            *Array(2) {
                habit(
                    it + 1L,
                    count = if (it <
                        filled
                    ) {
                        1
                    } else {
                        0
                    },
                )
            },
        )

        assertThat(today.withMoodAt(time).kongi?.mood).isEqualTo(expected)
    }

    @Test
    fun withMoodAt_recentDaysKnown_doesNotGoByThePhonesWord() {
        val recentDays = KongiCare(due = 2, filled = 2)
        val today = list(KongiMood.Asleep, recentDays, habit(1, count = 1), habit(2, count = 0))

        assertThat(today.withMoodAt(LocalTime.of(6, 0)).kongi?.mood).isEqualTo(KongiMood.Cheerful)
    }

    @Test
    fun withMoodAt_habitThatCanWait_doesNotKeepKongiFromSparkling() {
        val free =
            habit(2, count = 0, week = WatchWeek(filledBefore = 1, target = 2, isNeeded = false))
        val today = list(KongiMood.Calm, KongiCare(due = 0, filled = 0), habit(1, count = 1), free)

        assertThat(today.withMoodAt(LocalTime.NOON).kongi?.mood).isEqualTo(KongiMood.Sparkling)
    }

    @Test
    fun withMoodAt_notAdopted_hasNoKongi() {
        val today = list(KongiMood.Calm, null).copy(kongi = null)

        assertThat(today.withMoodAt(LocalTime.NOON).kongi).isNull()
    }
}
