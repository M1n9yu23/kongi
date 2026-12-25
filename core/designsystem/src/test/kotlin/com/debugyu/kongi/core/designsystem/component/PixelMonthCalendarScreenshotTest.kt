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

package com.debugyu.kongi.core.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import com.debugyu.kongi.core.designsystem.testing.captureThemed
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

/** Every mark, today's frame and a greyed-out next month, in December 2026 from Sunday. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = ScreenshotDevice.QUALIFIERS)
class PixelMonthCalendarScreenshotTest {
    @get:Rule val composeRule = createComposeRule()

    private fun calendar() = composeRule.captureThemed { Calendar() }

    @Test fun calendar_light_showsEveryMark() = calendar()

    @Test
    @Config(qualifiers = "+night")
    fun calendar_night_usesDarkInk() = calendar()

    @Test
    @Config(fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun calendar_largeFont_keepsColumnsOnGridAndNarrowsWeekdays() = calendar()

    @Test
    fun clickable_dayPicked_showsItsTile() =
        composeRule.captureThemed { Calendar(selected = DECEMBER.atDay(9)) }

    @Test
    @Config(qualifiers = "+night")
    fun clickable_todayPickedAtNight_showsTileInsideTheFrame() =
        composeRule.captureThemed { Calendar(selected = DECEMBER.atDay(TODAY)) }
}

@Composable
private fun Calendar(selected: LocalDate? = null) {
    PixelMonthCalendar(
        month = DECEMBER,
        marks = SampleMarks,
        firstDayOfWeek = DayOfWeek.SUNDAY,
        today = DECEMBER.atDay(TODAY),
        onPreviousMonth = {},
        selectedDay = selected,
        clickableDays = DECEMBER.atDay(3)..DECEMBER.atDay(TODAY),
        onDayClick = if (selected != null) ({}) else null,
    )
}

private val DECEMBER: YearMonth = YearMonth.of(2026, 12)
private const val TODAY = 13

/** Not started on the 1st and 2nd, then a record up to the 12th, and plans from today. */
internal val SampleMarks: List<PixelCalendarMark> = List(DECEMBER.lengthOfMonth()) { index ->
    val day = index + 1
    when {
        day <= 2 -> PixelCalendarMark.NONE
        day % 7 == 6 -> PixelCalendarMark.OFF
        day >= TODAY -> PixelCalendarMark.PLANNED
        day == 5 || day == 9 -> PixelCalendarMark.MISSED
        day == 4 || day == 11 -> PixelCalendarMark.PARTLY_DONE
        else -> PixelCalendarMark.DONE
    }
}
