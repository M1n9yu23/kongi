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

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import assertk.assertFailure
import assertk.assertThat
import assertk.assertions.containsExactly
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
import java.time.LocalDate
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
    fun days_withoutOnDayClick_takeNoTaps() {
        show()

        composeRule.onNodeWithContentDescription("Thursday, December 3, Done")
            .assertHasNoClickAction()
    }

    @Test
    fun days_inClickableDays_takeTapsAndSayWhatTheyDo() {
        val clicked = mutableListOf<LocalDate>()
        show(clickableDays = december.atDay(3)..december.atDay(13), onDayClick = { clicked += it })

        composeRule.onNodeWithContentDescription("Thursday, December 3, Done")
            .assertHasClickAction()
            .assertHeightIsAtLeast(48.dp)
            .assert(clickLabelIs("Change record"))
            .performClick()
        composeRule.onNodeWithContentDescription("Today, Sunday, December 13, Day off")
            .performClick()
        composeRule.onNodeWithContentDescription("Tuesday, December 1").assertHasNoClickAction()
        composeRule.onNodeWithContentDescription("Monday, December 14, To do")
            .assertHasNoClickAction()

        assertThat(clicked).containsExactly(december.atDay(3), december.atDay(13))
    }

    @Test
    fun selectedDay_isReadOutAsSelected() {
        show(clickableDays = december.atDay(3)..december.atDay(13), onDayClick = {})

        composeRule.onNodeWithContentDescription("Friday, December 11, Partly done")
            .assertIsSelected()
        composeRule.onNodeWithContentDescription("Thursday, December 3, Done")
            .assertIsNotSelected()
    }

    @Test
    fun offLabel_isReadInPlaceOfDayOff() {
        show(offLabel = "Nothing recorded")

        composeRule.onNodeWithContentDescription("Sunday, December 6, Nothing recorded")
            .assertExists()
        composeRule.onNodeWithContentDescription("Thursday, December 3, Done").assertExists()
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

    private fun clickLabelIs(label: String) = SemanticsMatcher("click label is '$label'") { node ->
        node.config.getOrNull(SemanticsActions.OnClick)?.label == label
    }

    private fun show(
        onPreviousMonth: (() -> Unit)? = null,
        clickableDays: ClosedRange<LocalDate>? = null,
        onDayClick: ((LocalDate) -> Unit)? = null,
        offLabel: String? = null,
    ) {
        composeRule.setContent {
            AppTheme {
                PixelMonthCalendar(
                    month = december,
                    marks = SampleMarks,
                    firstDayOfWeek = DayOfWeek.SUNDAY,
                    today = december.atDay(13),
                    onPreviousMonth = onPreviousMonth,
                    selectedDay = december.atDay(11).takeIf { onDayClick != null },
                    clickableDays = clickableDays,
                    dayClickLabel = "Change record",
                    onDayClick = onDayClick,
                    offLabel = offLabel,
                )
            }
        }
    }
}
