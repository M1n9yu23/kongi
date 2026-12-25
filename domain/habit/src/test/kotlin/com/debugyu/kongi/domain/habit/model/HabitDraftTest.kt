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
import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.domain.habit.error.HabitError
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import java.time.DayOfWeek
import java.time.LocalTime

internal class HabitDraftTest {

    @Test
    fun validate_validDraft_returnsItWithTrimmedName() {
        val result = draft(name = "  물 마시기 \n").validate()

        assertThat(result).isEqualTo(Outcome.Success(draft(name = "물 마시기")))
    }

    @ParameterizedTest
    @ValueSource(strings = ["", " ", "\t\n "])
    fun validate_blankName_failsWithBlankName(name: String) {
        assertThat(draft(name = name).validate()).isEqualTo(Outcome.Failure(HabitError.BLANK_NAME))
    }

    @Test
    fun validate_nameOfMaxLength_passes() {
        val name = "가".repeat(Habit.MAX_NAME_LENGTH)

        assertThat(draft(name = name).validate()).isEqualTo(Outcome.Success(draft(name = name)))
    }

    @Test
    fun validate_nameOneOverMaxLength_failsWithNameTooLong() {
        val name = "가".repeat(Habit.MAX_NAME_LENGTH + 1)

        assertThat(draft(name = name).validate())
            .isEqualTo(Outcome.Failure(HabitError.NAME_TOO_LONG))
    }

    @Test
    fun validate_maxLengthNameWithSurroundingSpaces_passes() {
        val name = "a".repeat(Habit.MAX_NAME_LENGTH)

        assertThat(draft(name = "   $name   ").validate())
            .isEqualTo(Outcome.Success(draft(name = name)))
    }

    @Test
    fun validate_charactersOutsideTheBasicPlane_countOnceEach() {
        // Each of these is one code point stored as two UTF-16 chars.
        val name = "🐼".repeat(Habit.MAX_NAME_LENGTH)

        assertThat(draft(name = name).validate()).isEqualTo(Outcome.Success(draft(name = name)))
    }

    @Test
    fun validate_weeklyWithNoDays_failsWithNoScheduledDay() {
        assertThat(draft(schedule = Schedule.Weekly(emptySet())).validate())
            .isEqualTo(Outcome.Failure(HabitError.NO_SCHEDULED_DAY))
    }

    @Test
    fun validate_weeklyWithOneDay_passes() {
        val valid = draft(schedule = Schedule.Weekly(setOf(DayOfWeek.SUNDAY)))

        assertThat(valid.validate()).isEqualTo(Outcome.Success(valid))
    }

    @ParameterizedTest
    @ValueSource(ints = [0, -1, 100])
    fun validate_targetOutsideRange_failsWithTargetOutOfRange(target: Int) {
        assertThat(draft(dailyTarget = target).validate())
            .isEqualTo(Outcome.Failure(HabitError.DAILY_TARGET_OUT_OF_RANGE))
    }

    @ParameterizedTest
    @ValueSource(ints = [1, 99])
    fun validate_targetAtRangeEdge_passes(target: Int) {
        val valid = draft(dailyTarget = target)

        assertThat(valid.validate()).isEqualTo(Outcome.Success(valid))
    }

    @Test
    fun validate_reminderTimes_areSortedAndKeptOnce() {
        val eight = LocalTime.of(8, 0)
        val noon = LocalTime.of(12, 0)

        val result = draft(reminderTimes = listOf(noon, eight, noon)).validate()

        assertThat(result).isEqualTo(Outcome.Success(draft(reminderTimes = listOf(eight, noon))))
    }

    @Test
    fun validate_severalProblems_reportsTheFirstInFormOrder() {
        val broken = draft(name = " ", schedule = Schedule.Weekly(emptySet()), dailyTarget = 0)

        assertThat(broken.validate()).isEqualTo(Outcome.Failure(HabitError.BLANK_NAME))
    }
}
