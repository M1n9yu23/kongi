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

package com.debugyu.kongi.domain.habit.repository

import com.debugyu.kongi.domain.habit.model.Habit
import com.debugyu.kongi.domain.habit.model.HabitId
import java.time.LocalTime

/**
 * A [HabitReminderScheduler] that remembers which reminders are set instead of posting them.
 *
 * [scheduled] maps each habit with a live reminder to its time, the way the real scheduler would
 * after the same calls.
 */
class FakeHabitReminderScheduler : HabitReminderScheduler {

    /** The reminder time of every habit that currently has one. */
    val scheduled: Map<HabitId, LocalTime> get() = reminders

    private val reminders = mutableMapOf<HabitId, LocalTime>()

    override suspend fun schedule(habit: Habit) {
        val time = habit.reminderTime
        if (time == null ||
            habit.archived
        ) {
            reminders.remove(habit.id)
        } else {
            reminders[habit.id] = time
        }
    }

    override suspend fun cancel(habitId: HabitId) {
        reminders.remove(habitId)
    }
}
