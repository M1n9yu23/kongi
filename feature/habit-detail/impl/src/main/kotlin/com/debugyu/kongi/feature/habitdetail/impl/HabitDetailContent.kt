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

package com.debugyu.kongi.feature.habitdetail.impl

/** What fills a habit's detail screen below its top bar. */
internal enum class HabitDetailContent {
    /** The habit is being read; the screen stays empty rather than flash a message. */
    LOADING,

    /** The habit and, once read, its record. */
    FOUND,

    /** The habit was deleted, for example from the watch, before or while the screen was open. */
    MISSING,

    /** The habit could not be read. */
    LOAD_FAILED,
}
