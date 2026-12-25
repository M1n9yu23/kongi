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
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import org.junit.jupiter.api.Test
import java.time.DayOfWeek

internal class HabitTest {

    @Test
    fun isDueOn_dailyHabit_isDueEveryDay() {
        val habit = habit(schedule = Schedule.Daily)

        (0L..6L).forEach { offset -> assertThat(habit.isDueOn(TODAY.plusDays(offset))).isTrue() }
    }

    @Test
    fun isDueOn_weeklyHabit_isDueOnlyOnChosenDays() {
        val habit = habit(schedule = Schedule.Weekly(setOf(DayOfWeek.MONDAY, DayOfWeek.THURSDAY)))

        assertThat(habit.isDueOn(TODAY)).isTrue() // Thursday
        assertThat(habit.isDueOn(TODAY.plusDays(1))).isFalse() // Friday
        assertThat(habit.isDueOn(TODAY.plusDays(4))).isTrue() // Monday
    }

    @Test
    fun isDueOn_dayItWasCreated_isDue() {
        assertThat(habit(createdOn = TODAY).isDueOn(TODAY)).isTrue()
    }

    @Test
    fun isDueOn_dayBeforeItWasCreated_isNotDue() {
        assertThat(habit(createdOn = TODAY).isDueOn(TODAY.minusDays(1))).isFalse()
    }

    @Test
    fun isDueOn_archivedHabit_isNeverDue() {
        assertThat(habit(archived = true).isDueOn(TODAY)).isFalse()
    }

    @Test
    fun isRecordableOn_fromCreationToToday_whateverTheScheduleOrArchive() {
        val habit = habit(
            schedule = Schedule.Weekly(setOf(DayOfWeek.MONDAY)),
            archived = true,
            createdOn = TODAY.minusDays(3),
        )

        assertThat(habit.isRecordableOn(TODAY.minusDays(4), TODAY)).isFalse()
        assertThat(habit.isRecordableOn(TODAY.minusDays(3), TODAY)).isTrue()
        assertThat(habit.isRecordableOn(TODAY, TODAY)).isTrue()
        assertThat(habit.isRecordableOn(TODAY.plusDays(1), TODAY)).isFalse()
    }

    @Test
    fun dayOn_nothingRecorded_isEmptyAtTheCurrentTarget() {
        val habit = habit(dailyTarget = 3)
        val yesterday = TODAY.minusDays(1)

        assertThat(habit.dayOn(yesterday, recorded = null, today = TODAY))
            .isEqualTo(CheckIn(habit.id, yesterday, count = 0, target = 3))
    }

    @Test
    fun dayOn_earlierDayWithCompletions_keepsItsRecordedTarget() {
        val habit = habit(dailyTarget = 5)
        val recorded = CheckIn(habit.id, TODAY.minusDays(1), count = 2, target = 2)

        assertThat(habit.dayOn(recorded.date, recorded, TODAY)).isEqualTo(recorded)
    }

    @Test
    fun dayOn_earlierDayUndoneToZero_takesTheCurrentTarget() {
        val habit = habit(dailyTarget = 5)
        val recorded = CheckIn(habit.id, TODAY.minusDays(1), count = 0, target = 2)

        assertThat(habit.dayOn(recorded.date, recorded, TODAY)).isEqualTo(recorded.copy(target = 5))
    }

    @Test
    fun dayOn_today_takesTheCurrentTarget() {
        val habit = habit(dailyTarget = 5)
        val recorded = CheckIn(habit.id, TODAY, count = 2, target = 2)

        assertThat(habit.dayOn(TODAY, recorded, TODAY)).isEqualTo(recorded.copy(target = 5))
    }
}
