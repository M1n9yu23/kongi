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

/** What fills the habit form's screen below its top bar. */
internal enum class HabitEditContent {
    /** The stored habit is being read; the screen stays empty rather than flash the form. */
    LOADING,

    FORM,

    /** The habit was deleted, for example from the watch, before or while the form was open. */
    MISSING,

    /** The stored habit could not be read. */
    LOAD_FAILED,
}
