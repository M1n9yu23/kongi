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

package com.debugyu.kongi.feature.weartoday.impl

internal sealed interface WearTodayAction {

    /** Checks off a habit that is not filled yet, or takes one completion back from a filled one. */
    data class OnHabitClick(val habitId: Long) : WearTodayAction

    /** Takes back one of today's completions of a habit. */
    data class OnHabitLongClick(val habitId: Long) : WearTodayAction

    /** Opens Kongi's screen, with its mood and how far today has come. */
    data object OnKongiClick : WearTodayAction

    /** Opens the open source licenses of the watch app. */
    data object OnLicensesClick : WearTodayAction

    data object OnMessageShown : WearTodayAction
}
