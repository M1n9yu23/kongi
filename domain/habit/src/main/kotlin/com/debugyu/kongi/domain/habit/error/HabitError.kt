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

package com.debugyu.kongi.domain.habit.error

import com.debugyu.kongi.core.domain.RootError

/** Why an operation on habits failed, as the screens that show it need to know. */
enum class HabitError : RootError {
    /** The name is empty or only whitespace. */
    BLANK_NAME,

    /** The trimmed name is longer than the limit the form allows. */
    NAME_TOO_LONG,

    /** A weekly schedule with no day chosen. */
    NO_SCHEDULED_DAY,

    /** The daily target is outside the range the form allows. */
    DAILY_TARGET_OUT_OF_RANGE,

    /** The habit was deleted before the operation reached it, for example from the watch. */
    NOT_FOUND,

    /** The device has no space left to save the change. */
    DISK_FULL,

    /** Storage failed for a reason the user cannot act on. */
    STORAGE,
}
