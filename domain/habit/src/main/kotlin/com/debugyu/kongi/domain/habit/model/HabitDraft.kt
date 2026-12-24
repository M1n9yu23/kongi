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

import com.debugyu.kongi.core.domain.Outcome
import com.debugyu.kongi.domain.habit.error.HabitError
import java.time.LocalTime

/** What the user entered on the habit form, before it is checked and saved. */
data class HabitDraft(
    val name: String,
    val icon: HabitIcon,
    val schedule: Schedule,
    val dailyTarget: Int,
    val reminderTimes: List<LocalTime>,
) {

    /**
     * Checks the draft against the habit rules and returns it ready to store, with the name
     * trimmed and the reminder times in order, each kept once.
     *
     * Fails with the first problem in form order: [HabitError.BLANK_NAME],
     * [HabitError.NAME_TOO_LONG] (over [Habit.MAX_NAME_LENGTH] code points after trimming),
     * [HabitError.NO_SCHEDULED_DAY], then [HabitError.DAILY_TARGET_OUT_OF_RANGE].
     */
    fun validate(): Outcome<HabitDraft, HabitError> {
        val trimmed = name.trim()
        val error = when {
            trimmed.isEmpty() -> HabitError.BLANK_NAME

            trimmed.codePointCount(0, trimmed.length) > Habit.MAX_NAME_LENGTH ->
                HabitError.NAME_TOO_LONG

            schedule is Schedule.Weekly && schedule.days.isEmpty() -> HabitError.NO_SCHEDULED_DAY

            dailyTarget !in Habit.DAILY_TARGETS -> HabitError.DAILY_TARGET_OUT_OF_RANGE

            else -> null
        }
        return if (error == null) {
            Outcome.Success(
                copy(name = trimmed, reminderTimes = reminderTimes.distinct().sorted()),
            )
        } else {
            Outcome.Failure(error)
        }
    }
}
