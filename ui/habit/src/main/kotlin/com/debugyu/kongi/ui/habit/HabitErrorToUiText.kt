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

package com.debugyu.kongi.ui.habit

import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.presentation.UiText
import com.debugyu.kongi.core.presentation.toUiText
import com.debugyu.kongi.domain.habit.error.HabitError

/**
 * The message for a check-in, an undo or a count that could not be saved. The errors only a habit
 * form can cause read as a failed save; the form has its own messages for them.
 */
fun HabitError.toUiText(): UiText = when (this) {
    HabitError.NOT_FOUND -> DataError.Local.NOT_FOUND.toUiText()

    HabitError.DISK_FULL -> DataError.Local.DISK_FULL.toUiText()

    HabitError.BLANK_NAME,
    HabitError.NAME_TOO_LONG,
    HabitError.NO_SCHEDULED_DAY,
    HabitError.DAILY_TARGET_OUT_OF_RANGE,
    HabitError.STORAGE,
    -> DataError.Local.UNKNOWN.toUiText()
}
