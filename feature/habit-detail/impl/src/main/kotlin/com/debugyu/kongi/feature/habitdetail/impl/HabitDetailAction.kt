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

import java.time.LocalDate

/**
 * What the user does on a habit's detail screen. Editing and going back leave it, so the Root
 * handles them; the ViewModel handles the rest.
 */
internal sealed interface HabitDetailAction {

    /** Opens the form that edits, archives or deletes the habit. */
    data object OnEditClick : HabitDetailAction

    data object OnBackClick : HabitDetailAction

    /** Shows the calendar's month before the one on show. */
    data object OnPreviousMonthClick : HabitDetailAction

    /** Shows the calendar's month after the one on show. */
    data object OnNextMonthClick : HabitDetailAction

    /** Picks [date] in the calendar, to change what is recorded for it. */
    data class OnDayClick(val date: LocalDate) : HabitDetailAction

    /** Adds one completion to the picked day. */
    data object OnDayAddClick : HabitDetailAction

    /** Takes one completion back from the picked day. */
    data object OnDayRemoveClick : HabitDetailAction

    /** Records [count] completions on the picked day, as typed. */
    data class OnDayCountChange(val count: Int) : HabitDetailAction

    /** The snackbar with the state's message has gone. */
    data object OnMessageShown : HabitDetailAction
}
