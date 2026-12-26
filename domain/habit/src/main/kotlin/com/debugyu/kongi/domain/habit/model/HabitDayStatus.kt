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

/** What one day of a habit's calendar shows. */
enum class HabitDayStatus {
    /** The day reached the target it had when it was last written. */
    FILLED,

    /** The day has completions but fell short of its target, or has not reached it yet today. */
    PARTIAL,

    /** A scheduled day before today with no completion. */
    MISSED,

    /** A scheduled day from today on with no completion yet. */
    DUE,

    /**
     * A day the schedule does not name, with no completion. From today on it also covers every day
     * of an archived habit, which expects nothing until it is brought back.
     */
    NOT_DUE,

    /** A day before the habit was created. */
    BEFORE_START,
}
