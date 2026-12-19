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

package com.debugyu.kongi.feature.habitlist.impl

/** What the user does on the habit list. Every action leaves the screen, so the Root handles it. */
internal sealed interface HabitListAction {

    /** Opens the detail screen of the habit with [habitId]. */
    data class OnHabitClick(val habitId: Long) : HabitListAction

    /** Opens the form for a new habit. */
    data object OnAddHabitClick : HabitListAction

    data object OnBackClick : HabitListAction
}
