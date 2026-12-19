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

import com.debugyu.kongi.core.domain.DataError

/** Translates a storage failure into the habit error the screens show. */
internal fun DataError.Local.toHabitError(): HabitError = when (this) {
    DataError.Local.DISK_FULL -> HabitError.DISK_FULL
    DataError.Local.NOT_FOUND -> HabitError.NOT_FOUND
    DataError.Local.UNKNOWN -> HabitError.STORAGE
}
