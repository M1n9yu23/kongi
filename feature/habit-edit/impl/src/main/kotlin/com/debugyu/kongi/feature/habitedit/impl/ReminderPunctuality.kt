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

/** How close to its time a reminder comes, as the habit form explains it. */
internal enum class ReminderPunctuality {
    /** Within about ten minutes after its time, which the user has not asked to change. */
    APPROXIMATE,

    /** At its exact minute. */
    EXACT,

    /** The user asked for the exact minute, but the device settings do not allow it. */
    EXACT_NOT_ALLOWED,
}
