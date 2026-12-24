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

/**
 * Schedules the reminders of each habit with the platform.
 *
 * The implementation owns everything about delivery: the global reminder switch, the
 * notification permission, and scheduling again after a reboot, a time zone change or an app
 * update. Failing to schedule is logged and retried there; callers are never told, because the
 * habit itself was saved and there is nothing for the user to do.
 */
interface HabitReminderScheduler {

    /**
     * Replaces the reminders of [habit] with one at each of [Habit.reminderTimes] on each day the
     * habit is due, or cancels them when the habit has no reminder time or is archived.
     */
    suspend fun schedule(habit: Habit)

    /** Cancels the reminders of the habit with [habitId], if there are any. */
    suspend fun cancel(habitId: HabitId)
}
