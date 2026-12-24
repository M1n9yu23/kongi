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

package com.debugyu.kongi.domain.habit.model

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import org.junit.jupiter.api.Test
import java.time.DayOfWeek
import java.time.LocalTime

internal class HabitReminderTest {

    private val eight = LocalTime.of(8, 0)

    @Test
    fun nextReminderAfter_noReminderTime_isNull() {
        assertThat(
            habit(reminderTimes = emptyList()).nextReminderAfter(TODAY.atTime(7, 0)),
        ).isNull()
    }

    @Test
    fun nextReminderAfter_archived_isNull() {
        val habit = habit(reminderTimes = listOf(eight), archived = true)

        assertThat(habit.nextReminderAfter(TODAY.atTime(7, 0))).isNull()
    }

    @Test
    fun nextReminderAfter_beforeTodaysTime_isToday() {
        val habit = habit(reminderTimes = listOf(eight))

        assertThat(habit.nextReminderAfter(TODAY.atTime(7, 59))).isEqualTo(TODAY.atTime(eight))
    }

    @Test
    fun nextReminderAfter_atTodaysTime_isTomorrow() {
        val habit = habit(reminderTimes = listOf(eight))

        assertThat(habit.nextReminderAfter(TODAY.atTime(eight)))
            .isEqualTo(TODAY.plusDays(1).atTime(eight))
    }

    @Test
    fun nextReminderAfter_weekly_skipsToTheNextChosenDay() {
        // TODAY is a Thursday; after its reminder the next chosen day is Monday.
        val habit = habit(
            schedule = Schedule.Weekly(setOf(DayOfWeek.MONDAY, DayOfWeek.THURSDAY)),
            reminderTimes = listOf(eight),
        )

        assertThat(habit.nextReminderAfter(TODAY.atTime(9, 0)))
            .isEqualTo(TODAY.plusDays(4).atTime(eight))
    }

    @Test
    fun nextReminderAfter_weeklyOnOneDay_isAWeekLater() {
        val habit =
            habit(
                schedule = Schedule.Weekly(setOf(DayOfWeek.THURSDAY)),
                reminderTimes = listOf(eight),
            )

        assertThat(habit.nextReminderAfter(TODAY.atTime(9, 0)))
            .isEqualTo(TODAY.plusDays(7).atTime(eight))
    }

    @Test
    fun nextReminderAfter_createdLater_waitsForTheFirstDay() {
        // The clock was set back below the day the habit was made.
        val habit = habit(reminderTimes = listOf(eight), createdOn = TODAY.plusDays(2))

        assertThat(habit.nextReminderAfter(TODAY.atTime(9, 0)))
            .isEqualTo(TODAY.plusDays(2).atTime(eight))
    }

    @Test
    fun nextReminderAfter_severalTimes_isTheFirstStillAhead() {
        val habit = habit(reminderTimes = listOf(eight, LocalTime.of(12, 1), LocalTime.of(21, 30)))

        assertThat(habit.nextReminderAfter(TODAY.atTime(eight))).isEqualTo(TODAY.atTime(12, 1))
        assertThat(habit.nextReminderAfter(TODAY.atTime(12, 1))).isEqualTo(TODAY.atTime(21, 30))
        assertThat(habit.nextReminderAfter(TODAY.atTime(21, 30)))
            .isEqualTo(TODAY.plusDays(1).atTime(eight))
    }

    @Test
    fun nextReminderAfter_lateEvening_crossesMidnight() {
        val habit = habit(reminderTimes = listOf(LocalTime.of(0, 30)))

        assertThat(habit.nextReminderAfter(TODAY.atTime(23, 50)))
            .isEqualTo(TODAY.plusDays(1).atTime(0, 30))
    }
}
