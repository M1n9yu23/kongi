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

/** What the user does on the habit list. */
internal sealed interface HabitListAction {

    /** Opens the detail screen of the habit with [habitId]. */
    data class OnHabitClick(val habitId: Long) : HabitListAction

    /**
     * Shows the habit being dragged, [habitId], right below [otherId] or, when [isBelow] is false,
     * right above it. The same action twice in a row changes nothing more.
     */
    data class OnHabitDragPast(val habitId: Long, val otherId: Long, val isBelow: Boolean) :
        HabitListAction

    /** Keeps the habit with [habitId] where it was dragged to. */
    data class OnHabitDrop(val habitId: Long) : HabitListAction

    /** Moves the habit with [habitId] one place up. */
    data class OnMoveUpClick(val habitId: Long) : HabitListAction

    /** Moves the habit with [habitId] one place down. */
    data class OnMoveDownClick(val habitId: Long) : HabitListAction

    /** The snackbar with the state's message is gone. */
    data object OnMessageShown : HabitListAction

    /** Opens the form for a new habit. */
    data object OnAddHabitClick : HabitListAction

    data object OnBackClick : HabitListAction
}
