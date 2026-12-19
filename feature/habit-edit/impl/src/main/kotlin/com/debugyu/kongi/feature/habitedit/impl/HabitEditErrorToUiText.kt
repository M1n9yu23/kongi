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

package com.debugyu.kongi.feature.habitedit.impl

import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.presentation.UiText
import com.debugyu.kongi.core.presentation.toUiText
import com.debugyu.kongi.domain.habit.error.HabitError
import com.debugyu.kongi.domain.habit.model.Habit

/**
 * The message for a failed save, archive or delete. The form shows the name and day errors under
 * their fields and every other one in a snackbar. The stepper keeps the daily target in range, so
 * a target error cannot come from the user and reads as a failed save.
 */
internal fun HabitError.toUiText(): UiText = when (this) {
    HabitError.BLANK_NAME -> UiText.StringResource(R.string.habit_edit_name_blank)

    HabitError.NAME_TOO_LONG -> UiText.PluralResource(
        R.plurals.habit_edit_name_too_long,
        Habit.MAX_NAME_LENGTH,
        listOf(Habit.MAX_NAME_LENGTH),
    )

    HabitError.NO_SCHEDULED_DAY -> UiText.StringResource(R.string.habit_edit_days_none)

    HabitError.NOT_FOUND -> DataError.Local.NOT_FOUND.toUiText()

    HabitError.DISK_FULL -> DataError.Local.DISK_FULL.toUiText()

    HabitError.DAILY_TARGET_OUT_OF_RANGE,
    HabitError.STORAGE,
    -> DataError.Local.UNKNOWN.toUiText()
}
