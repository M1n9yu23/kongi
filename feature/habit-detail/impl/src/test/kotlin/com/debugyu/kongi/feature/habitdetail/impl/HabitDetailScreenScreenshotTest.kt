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

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.debugyu.kongi.core.designsystem.component.PixelCalendarMark
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import com.debugyu.kongi.core.designsystem.testing.captureScreen
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.habit.model.Schedule
import com.debugyu.kongi.domain.habit.model.WeekProgress
import com.debugyu.kongi.feature.habitdetail.impl.model.HabitCalendarUi
import com.debugyu.kongi.feature.habitdetail.impl.model.HabitDayUi
import com.debugyu.kongi.feature.habitdetail.impl.model.HabitDetailUi
import com.debugyu.kongi.feature.habitdetail.impl.model.HabitStatsUi
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

/** A habit's detail screen, in Korean unless the test says otherwise. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = "ko-${ScreenshotDevice.QUALIFIERS}")
class HabitDetailScreenScreenshotTest {
    @get:Rule val composeRule = createComposeRule()

    private fun capture(state: HabitDetailState) = composeRule.captureScreen {
        AppTheme {
            Surface(modifier = Modifier.fillMaxSize(), color = AppTheme.colorScheme.background) {
                HabitDetailScreen(state = state, onAction = {})
            }
        }
    }

    @Test fun found_light_showsRecord() = capture(FOUND)

    @Test
    @Config(qualifiers = "+night")
    fun found_night_showsRecord() = capture(FOUND)

    @Test
    @Config(fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun found_largeFont_wrapsWithoutClipping() =
        capture(FOUND.copy(habit = HABIT.copy(name = "주말마다 방 청소하고 빨래까지 끝내기")))

    @Test
    @Config(qualifiers = "+en")
    fun found_english_fitsLabels() =
        capture(FOUND.copy(habit = HABIT.copy(name = "Read ten pages")))

    @Test
    @Config(qualifiers = "+en", fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun found_englishLargeFont_narrowsCalendarWeekdays() =
        capture(FOUND.copy(habit = HABIT.copy(name = "Read ten pages")))

    @Test
    fun dayPicked_manyTimesADay_showsTheCount() = capture(FOUND.copy(day = DAY))

    @Test
    @Config(qualifiers = "+night")
    fun dayPicked_night_showsTheCount() = capture(FOUND.copy(day = DAY))

    @Test
    fun dayPicked_onceADay_showsABoxToTick() = capture(
        FOUND.copy(habit = HABIT.copy(dailyTarget = 1), day = DAY.copy(count = 1, target = 1)),
    )

    @Test
    @Config(qualifiers = "+en", fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun dayPicked_englishLargeFont_putsTheCountUnderTheDate() =
        capture(FOUND.copy(stats = null, day = DAY.copy(count = 88, target = 99)))

    @Test
    fun newArchived_saysWhenRateShowsAndHowToBringBack() = capture(
        FOUND.copy(
            habit = HABIT.copy(isArchived = true),
            stats = HabitStatsUi(0, 0, 0, 0, recentPercent = null),
        ),
    )

    @Test
    fun timesPerWeek_light_countsInWeeks() = capture(TIMES_PER_WEEK)

    @Test
    @Config(qualifiers = "+en-night", fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun timesPerWeek_englishNightLargeFont_wrapsWithoutClipping() = capture(TIMES_PER_WEEK)

    @Test
    fun recordFailed_keepsHabit() =
        capture(FOUND.copy(stats = null, calendar = null, isRecordFailed = true))

    @Test fun missing_offersWayBack() = capture(
        HabitDetailState(content = HabitDetailContent.MISSING),
    )

    private companion object {
        // Declared first: the calendar of FOUND reads it while the companion is initialised.
        val HABIT_DAYS = setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY)

        val HABIT = HabitDetailUi(
            name = "책 열 쪽 읽기",
            icon = HabitIcon.BOOK,
            schedule = Schedule.Weekly(HABIT_DAYS),
            dailyTarget = 2,
            isArchived = false,
        )
        val FOUND = HabitDetailState(
            content = HabitDetailContent.FOUND,
            habit = HABIT,
            stats = HabitStatsUi(
                currentStreak = 4,
                longestStreak = 9,
                recentFilledDays = 10,
                recentDueDays = 13,
                recentPercent = 76,
            ),
            calendar = HabitCalendarUi(
                month = YearMonth.of(2026, 12),
                marks = List(31) { index -> sampleMark(index + 1) },
                today = YearMonth.of(2026, 12).atDay(TODAY),
                recordableDays = LocalDate.of(2026, 11, 2)..YearMonth.of(2026, 12).atDay(TODAY),
                canShowPrevious = true,
                canShowNext = false,
            ),
        )

        val TIMES_PER_WEEK = FOUND.copy(
            habit = HABIT.copy(
                name = "헬스장 가기",
                icon = HabitIcon.DUMBBELL,
                schedule = Schedule.TimesPerWeek(3),
            ),
            stats = HabitStatsUi(
                currentStreak = 2,
                longestStreak = 6,
                recentFilledDays = 11,
                recentDueDays = 13,
                recentPercent = 84,
                thisWeek = WeekProgress(filledDays = 1, target = 3),
            ),
            calendar = FOUND.calendar?.copy(
                marks = List(31) { index ->
                    if (index in setOf(1, 3, 4, 7)) {
                        PixelCalendarMark.DONE
                    } else {
                        PixelCalendarMark.OFF
                    }
                },
            ),
        )

        /** The day half done in [FOUND]. */
        val DAY = HabitDayUi(LocalDate.of(2026, 12, 9), count = 1, target = 2)

        /** Monday, Wednesday and Friday from November, as of Sunday the 13th. */
        fun sampleMark(day: Int): PixelCalendarMark {
            val weekday = YearMonth.of(2026, 12).atDay(day).dayOfWeek
            val due = weekday in HABIT_DAYS
            return when {
                !due -> PixelCalendarMark.OFF
                day >= TODAY -> PixelCalendarMark.PLANNED
                day == 2 -> PixelCalendarMark.MISSED
                day == 9 -> PixelCalendarMark.PARTLY_DONE
                else -> PixelCalendarMark.DONE
            }
        }
        const val TODAY = 13
    }
}
