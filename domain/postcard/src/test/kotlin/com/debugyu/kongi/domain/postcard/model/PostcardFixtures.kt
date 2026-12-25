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

import com.debugyu.kongi.domain.habit.model.CheckIn
import com.debugyu.kongi.domain.habit.model.Habit
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.habit.model.Schedule
import com.debugyu.kongi.domain.pet.model.KongiStage
import java.time.LocalDate

/** A Wednesday. The last full week that starts on a Monday began on [LAST_WEEK]. */
internal val TODAY: LocalDate = LocalDate.of(2026, 12, 23)

internal val LAST_WEEK: LocalDate = LocalDate.of(2026, 12, 14)

internal fun habit(
    id: Long = 1,
    name: String = "Habit $id",
    schedule: Schedule = Schedule.Daily,
    archived: Boolean = false,
    createdOn: LocalDate = TODAY.minusYears(2),
): Habit = Habit(
    id = HabitId(id),
    name = name,
    icon = HabitIcon.BOOK,
    schedule = schedule,
    dailyTarget = 2,
    reminderTimes = emptyList(),
    archived = archived,
    createdOn = createdOn,
)

/** [habit] filled on the first [days] days of the week from [firstDay] on. */
internal fun filled(habit: Habit, firstDay: LocalDate = LAST_WEEK, days: Int = 7): List<CheckIn> =
    List(days) { CheckIn(habit.id, firstDay.plusDays(it.toLong()), count = 2, target = 2) }

/** One completion of [habit] on [date], short of its target. */
internal fun begun(habit: Habit, date: LocalDate): CheckIn =
    CheckIn(habit.id, date, count = 1, target = 2)

internal fun postcard(
    firstDay: LocalDate = LAST_WEEK,
    place: PostcardPlace = PostcardPlace.BambooGrove,
): Postcard = Postcard(firstDay, place, KongiStage.Newborn, keptHabits = emptyList())
