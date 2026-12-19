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

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import assertk.assertFailure
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.DayOfWeek
import java.time.YearMonth

/** What a screen reader gets from the month calendar, and its buttons. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = "en")
class PixelMonthCalendarTest {
    @get:Rule val composeRule = createComposeRule()

    private val december = YearMonth.of(2026, 12)

    @Test
    fun day_readsDateAndMark_todayFirst() {
        show()

        composeRule.onNodeWithContentDescription("Thursday, December 3, Done").assertExists()
        composeRule.onNodeWithContentDescription("Today, Sunday, December 13, Day off")
            .assertExists()
        composeRule.onNodeWithContentDescription("Monday, December 14, To do").assertExists()
        composeRule.onNodeWithContentDescription("Saturday, December 5, Not done").assertExists()
        composeRule.onNodeWithContentDescription("Friday, December 4, Partly done").assertExists()
        composeRule.onNodeWithContentDescription("Sunday, December 6, Day off").assertExists()
    }

    @Test
    fun dayWithoutMark_readsDateOnly() {
        show()

        composeRule.onNodeWithContentDescription("Tuesday, December 1").assertExists()
    }

    @Test
    fun weekdayLabels_areLeftOut() {
        show()

        composeRule.onAllNodesWithText("Sun").assertCountEquals(0)
    }

    @Test
    fun monthName_isAHeading() {
        show()

        composeRule.onAllNodesWithText("December 2026").assertCountEquals(1)
        composeRule.onNode(isHeading()).assertExists()
    }

    @Test
    fun buttons_callBackOrAreGreyedOutWithoutCallback() {
        var previous = 0
        show(onPreviousMonth = { previous++ })

        composeRule.onNodeWithContentDescription("Previous month").assertIsEnabled().performClick()
        composeRule.onNodeWithContentDescription("Next month").assertIsNotEnabled()
        assertThat(previous).isEqualTo(1)
    }

    @Test
    fun marks_wrongCount_fails() {
        assertFailure {
            composeRule.setContent {
                AppTheme {
                    PixelMonthCalendar(
                        month = december,
                        marks = SampleMarks.drop(1),
                        firstDayOfWeek = DayOfWeek.SUNDAY,
                    )
                }
            }
        }.isInstanceOf<IllegalArgumentException>()
    }

    private fun show(onPreviousMonth: (() -> Unit)? = null) {
        composeRule.setContent {
            AppTheme {
                PixelMonthCalendar(
                    month = december,
                    marks = SampleMarks,
                    firstDayOfWeek = DayOfWeek.SUNDAY,
                    today = december.atDay(13),
                    onPreviousMonth = onPreviousMonth,
                )
            }
        }
    }
}
