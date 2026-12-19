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

package com.debugyu.kongi.feature.habitdetail.impl.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import com.debugyu.kongi.core.designsystem.component.PixelMonthCalendar
import com.debugyu.kongi.core.designsystem.component.PixelPanel
import com.debugyu.kongi.feature.habitdetail.impl.HabitDetailAction
import com.debugyu.kongi.feature.habitdetail.impl.model.HabitCalendarUi
import com.debugyu.kongi.ui.habit.localeWeek

/**
 * A month of a habit's calendar in one panel, its weeks starting on the first day of the week of
 * the user's locale, with buttons to the months before and after. The button to a month without
 * any day of the habit, before its creation or after the current month, is greyed out.
 */
@Composable
internal fun HabitCalendarPanel(
    calendar: HabitCalendarUi,
    onAction: (HabitDetailAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val locale = LocalConfiguration.current.locales[0]
    PixelPanel(modifier = modifier) {
        PixelMonthCalendar(
            month = calendar.month,
            marks = calendar.marks,
            firstDayOfWeek = localeWeek(locale).first(),
            today = calendar.today,
            onPreviousMonth = if (calendar.canShowPrevious) {
                { onAction(HabitDetailAction.OnPreviousMonthClick) }
            } else {
                null
            },
            onNextMonth = if (calendar.canShowNext) {
                { onAction(HabitDetailAction.OnNextMonthClick) }
            } else {
                null
            },
        )
    }
}
