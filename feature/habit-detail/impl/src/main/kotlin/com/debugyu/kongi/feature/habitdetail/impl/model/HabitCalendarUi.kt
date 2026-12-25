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

package com.debugyu.kongi.feature.habitdetail.impl.model

import androidx.compose.runtime.Immutable
import com.debugyu.kongi.core.designsystem.component.PixelCalendarMark
import com.debugyu.kongi.domain.habit.model.HabitDayStatus
import com.debugyu.kongi.domain.habit.model.HabitMonth
import java.time.LocalDate
import java.time.YearMonth

/**
 * The month of a habit's calendar the detail screen shows.
 *
 * @property marks one mark per day of [month], the first of the month first.
 * @property recordableDays the days whose record the user can change, from the habit's creation to
 * [today]. Empty while the clock is set back to before the creation.
 * @property canShowPrevious whether an earlier month has days from the habit's creation on.
 * @property canShowNext whether [month] is before the current one.
 */
@Immutable
internal data class HabitCalendarUi(
    val month: YearMonth,
    val marks: List<PixelCalendarMark>,
    val today: LocalDate,
    val recordableDays: ClosedRange<LocalDate>,
    val canShowPrevious: Boolean,
    val canShowNext: Boolean,
)

internal fun HabitMonth.toCalendarUi(createdOn: LocalDate, today: LocalDate): HabitCalendarUi =
    HabitCalendarUi(
        month = month,
        marks = days.map { it.toMark() },
        today = today,
        recordableDays = createdOn..today,
        canShowPrevious = month > YearMonth.from(createdOn),
        canShowNext = month < YearMonth.from(today),
    )

private fun HabitDayStatus.toMark(): PixelCalendarMark = when (this) {
    HabitDayStatus.FILLED -> PixelCalendarMark.DONE
    HabitDayStatus.PARTIAL -> PixelCalendarMark.PARTLY_DONE
    HabitDayStatus.MISSED -> PixelCalendarMark.MISSED
    HabitDayStatus.DUE -> PixelCalendarMark.PLANNED
    HabitDayStatus.NOT_DUE -> PixelCalendarMark.OFF
    HabitDayStatus.BEFORE_START -> PixelCalendarMark.NONE
}
