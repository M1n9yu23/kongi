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

package com.debugyu.kongi.core.designsystem.component

/** What a day of a [PixelMonthCalendar] shows under its number. */
enum class PixelCalendarMark {
    /** Done for the day: a filled square. */
    DONE,

    /** Started but not done: a half-filled square. */
    PARTLY_DONE,

    /** Expected and not done, now past: an empty square. */
    MISSED,

    /** Expected today or later and not done yet: a dotted square. */
    PLANNED,

    /** Nothing is expected: a small dot. */
    OFF,

    /** The day is outside what the calendar tracks, such as before it started: no mark. */
    NONE,
}
