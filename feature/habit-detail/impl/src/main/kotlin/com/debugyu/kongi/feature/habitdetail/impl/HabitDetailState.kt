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

import androidx.compose.runtime.Immutable
import com.debugyu.kongi.core.presentation.UiText
import com.debugyu.kongi.feature.habitdetail.impl.model.HabitCalendarUi
import com.debugyu.kongi.feature.habitdetail.impl.model.HabitDayUi
import com.debugyu.kongi.feature.habitdetail.impl.model.HabitDetailUi
import com.debugyu.kongi.feature.habitdetail.impl.model.HabitStatsUi

/**
 * What a habit's detail screen shows.
 *
 * @property habit the habit, while [content] is [HabitDetailContent.FOUND].
 * @property stats the habit's streaks and completion rate as of today, or null until they are read
 * or if they could not be.
 * @property calendar the month of the habit's calendar on show, or null until it is read or if it
 * could not be.
 * @property day the day of the calendar's month the user picked to change, or null while none is.
 * @property isRecordFailed true when the stats, the calendar or the picked day could not be read
 * although the habit could.
 * @property userMessage a message to show once in a snackbar, such as a change that could not be
 * saved; cleared by [HabitDetailAction.OnMessageShown].
 */
@Immutable
internal data class HabitDetailState(
    val content: HabitDetailContent = HabitDetailContent.LOADING,
    val habit: HabitDetailUi? = null,
    val stats: HabitStatsUi? = null,
    val calendar: HabitCalendarUi? = null,
    val day: HabitDayUi? = null,
    val isRecordFailed: Boolean = false,
    val userMessage: UiText? = null,
)
