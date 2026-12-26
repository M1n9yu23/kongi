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

package com.debugyu.kongi.feature.habitedit.impl

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import com.debugyu.kongi.core.designsystem.testing.captureScreen
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.core.permissions.PermissionState
import com.debugyu.kongi.core.presentation.UiText
import com.debugyu.kongi.domain.habit.model.Habit
import com.debugyu.kongi.domain.habit.model.HabitIcon
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.DayOfWeek
import java.time.LocalTime

/**
 * The habit form, in Korean unless the test says otherwise. The tests named "whole" use a screen
 * tall enough to show the form from the name to the delete button without scrolling.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = "ko-${ScreenshotDevice.QUALIFIERS}")
class HabitEditScreenScreenshotTest {
    @get:Rule val composeRule = createComposeRule()

    private fun capture(state: HabitEditState, name: String = "") = composeRule.captureScreen {
        AppTheme {
            Surface(modifier = Modifier.fillMaxSize(), color = AppTheme.colorScheme.background) {
                HabitEditScreen(state = state, name = TextFieldState(name), onAction = {})
            }
        }
    }

    @Test fun new_light_opensOnDefaults() = capture(HabitEditState(isNew = true))

    @Test
    @Config(qualifiers = "+night")
    fun new_night_opensOnDefaults() = capture(HabitEditState(isNew = true))

    @Test
    @Config(qualifiers = "+h1800dp")
    fun edit_whole_showsArchiveAndDelete() = capture(EDITED, name = "책 열 쪽 읽기")

    @Test
    @Config(qualifiers = "+h1800dp-night")
    fun edit_wholeNight_showsArchiveAndDelete() = capture(EDITED, name = "책 열 쪽 읽기")

    @Test
    @Config(qualifiers = "+h1800dp")
    fun edit_wholeArchived_offersToBringBack() =
        capture(EDITED.copy(isArchived = true), name = "책 열 쪽 읽기")

    @Test
    @Config(qualifiers = "+h1800dp")
    fun timesPerWeek_whole_asksForANumber() = capture(TIMES_PER_WEEK, name = "헬스장 가기")

    @Test
    @Config(qualifiers = "+en-h2900dp-night", fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun timesPerWeek_wholeEnglishNightLargeFont_wrapsWithoutClipping() =
        capture(TIMES_PER_WEEK, name = "Go to the gym")

    @Test
    @Config(qualifiers = "+h1800dp")
    fun errors_whole_showUnderTheirFields() = capture(
        HabitEditState(
            isNew = true,
            days = emptySet(),
            nameError = UiText.StringResource(R.string.habit_edit_name_blank),
            daysError = UiText.StringResource(R.string.habit_edit_days_none),
        ),
    )

    @Test
    @Config(fontScale = ScreenshotDevice.LARGE_FONT_SCALE, qualifiers = "+h2900dp")
    fun edit_wholeLargeFont_wrapsWithoutClipping() = capture(EDITED, name = "책 열 쪽 읽기")

    @Test
    @Config(qualifiers = "+en-h1800dp")
    fun edit_wholeEnglish_fitsTheWeek() =
        capture(EDITED.copy(dailyTarget = Habit.DAILY_TARGETS.last), name = "Read ten pages")

    @Test
    @Config(qualifiers = "+h1800dp")
    fun reminderNotAllowed_whole_asksUnderTheTime() = capture(
        EDITED.copy(notificationPermission = PermissionState.NOT_DETERMINED),
        name = "책 열 쪽 읽기",
    )

    @Test
    @Config(qualifiers = "+en-h1800dp")
    fun reminderBlocked_wholeEnglish_pointsToTheDeviceSettings() = capture(
        EDITED.copy(
            notificationPermission = PermissionState.PERMANENTLY_DENIED,
            areRemindersSwitchedOff = true,
        ),
        name = "Read ten pages",
    )

    @Test
    @Config(qualifiers = "+h1800dp")
    fun reminderExact_whole_saysItComesOnTime() = capture(
        EDITED.copy(wantsExactReminders = true, areExactAlarmsAllowed = true),
        name = "책 열 쪽 읽기",
    )

    @Test
    @Config(qualifiers = "+en-h1800dp-night")
    fun reminderExactNotAllowed_wholeEnglishNight_pointsToTheDeviceSettings() = capture(
        EDITED.copy(wantsExactReminders = true, areExactAlarmsAllowed = false),
        name = "Read ten pages",
    )

    @Test fun missing_offersWayBack() =
        capture(HabitEditState(isNew = false, content = HabitEditContent.MISSING))

    @Test fun loading_showsOnlyTheBar() = capture(HabitEditState(isNew = false))

    private companion object {
        val TIMES_PER_WEEK = HabitEditState(isNew = true, repeat = HabitRepeat.TIMES_PER_WEEK)

        val EDITED = HabitEditState(
            isNew = false,
            content = HabitEditContent.FORM,
            icon = HabitIcon.BOOK,
            days = setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY),
            dailyTarget = 3,
            hasReminder = true,
            reminderTimes = listOf(
                ReminderTime(id = 0, LocalTime.of(8, 5)),
                ReminderTime(id = 1, LocalTime.of(21, 30)),
            ),
        )
    }
}
