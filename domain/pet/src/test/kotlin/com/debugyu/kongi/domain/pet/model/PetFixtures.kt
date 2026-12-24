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

package com.debugyu.kongi.domain.pet.model

import com.debugyu.kongi.domain.habit.model.CheckIn
import com.debugyu.kongi.domain.habit.model.Habit
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.habit.model.Schedule
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/** A Thursday, the date most tests treat as today. */
internal val TODAY: LocalDate = LocalDate.of(2026, 12, 10)

/** Noon on [TODAY], well clear of Kongi's bedtime. */
internal val NOON: LocalDateTime = TODAY.atTime(LocalTime.NOON)

internal fun habit(
    id: Long = 1,
    schedule: Schedule = Schedule.Daily,
    dailyTarget: Int = 1,
    archived: Boolean = false,
    createdOn: LocalDate = TODAY.minusDays(30),
): Habit = Habit(
    id = HabitId(id),
    name = "Habit $id",
    icon = HabitIcon.BAMBOO,
    schedule = schedule,
    dailyTarget = dailyTarget,
    reminderTimes = emptyList(),
    archived = archived,
    createdOn = createdOn,
)

/** A day of [habit] [daysAgo] days before [TODAY], filled unless [count] says otherwise. */
internal fun day(habit: Habit, daysAgo: Long, count: Int = habit.dailyTarget): CheckIn =
    CheckIn(habit.id, TODAY.minusDays(daysAgo), count = count, target = habit.dailyTarget)
