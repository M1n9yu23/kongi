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

package com.debugyu.kongi.feature.today.impl

import com.debugyu.kongi.domain.house.model.HousePlace

internal sealed interface TodayAction {

    /** Checks off a habit that is not filled yet: one more completion today. */
    data class OnCheckInClick(val habitId: Long) : TodayAction

    /** Takes back one of today's completions of a habit. */
    data class OnUndoClick(val habitId: Long) : TodayAction

    data object OnMessageShown : TodayAction

    /** Opens the form for a new habit; handled by the Root as navigation. */
    data object OnAddHabitClick : TodayAction

    /** Opens the list of every habit; handled by the Root as navigation. */
    data object OnHabitListClick : TodayAction

    /**
     * Opens the screen that arranges Kongi's house, on the [place] that is shown; handled by the Root
     * as navigation.
     */
    data class OnDecorateClick(val place: HousePlace) : TodayAction

    /** Opens the postcards that have not been read; handled by the Root as navigation. */
    data object OnPostcardsClick : TodayAction

    /** Opens Kongi's room; handled by the Root as navigation. */
    data object OnKongiClick : TodayAction

    /** Opens the settings; handled by the Root as navigation. */
    data object OnSettingsClick : TodayAction
}
