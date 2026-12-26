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

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import assertk.assertThat
import assertk.assertions.containsExactly
import com.debugyu.kongi.core.designsystem.component.PixelCalendarMark
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.feature.habitdetail.impl.HabitDetailAction
import com.debugyu.kongi.feature.habitdetail.impl.model.HabitCalendarUi
import com.debugyu.kongi.feature.habitdetail.impl.model.HabitDayUi
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate
import java.time.YearMonth

/** Picking a day in the calendar and what its controls report. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = "en-${ScreenshotDevice.QUALIFIERS}")
internal class HabitCalendarPanelTest {
    @get:Rule val composeRule = createComposeRule()

    private val december = YearMonth.of(2026, 12)
    private val picked = december.atDay(11)
    private val actions = mutableListOf<HabitDetailAction>()
    private var day by mutableStateOf<HabitDayUi?>(null)

    @Test
    fun noDayPicked_saysThatDaysCanBeTapped() {
        show()

        composeRule.onNodeWithText("Tap a past day", substring = true).assertExists()
    }

    @Test
    fun dayTap_reportsTheDate() {
        show()

        composeRule.onNodeWithContentDescription("Friday, December 11, Done").performClick()

        assertThat(actions).containsExactly(HabitDetailAction.OnDayClick(picked))
    }

    @Test
    fun onceADay_boxIsTickedAndReportsTheChange() {
        show(HabitDayUi(picked, count = 1, target = 1))

        composeRule.onNodeWithContentDescription("Friday, December 11, Done").assertIsSelected()
        composeRule.onNodeWithTag(HabitDayEditorTags.BTN_DAY_CHECK).assertIsOn().performClick()
        composeRule.runOnIdle { day = HabitDayUi(picked, count = 0, target = 1) }
        composeRule.onNodeWithTag(HabitDayEditorTags.BTN_DAY_CHECK).performClick()

        assertThat(actions)
            .containsExactly(HabitDetailAction.OnDayRemoveClick, HabitDetailAction.OnDayAddClick)
    }

    @Test
    fun manyTimesADay_buttonsAndNumberReportTheChange() {
        show(HabitDayUi(picked, count = 3, target = 8))

        composeRule.onNodeWithContentDescription("3 of 8 times").assertExists()
        composeRule.onNodeWithContentDescription("Add one").performClick()
        composeRule.onNodeWithContentDescription("Take one back").performClick()
        composeRule.onNodeWithContentDescription("Times done that day").performTextInput("7")
        composeRule.waitForIdle()

        assertThat(actions).containsExactly(
            HabitDetailAction.OnDayAddClick,
            HabitDetailAction.OnDayRemoveClick,
            HabitDetailAction.OnDayCountChange(7),
        )
    }

    @Test
    fun manyTimesADay_buttonsStopAtTheEnds() {
        show(HabitDayUi(picked, count = 0, target = 8))

        composeRule.onNodeWithContentDescription("Take one back").assertIsNotEnabled()
        composeRule.runOnIdle { day = HabitDayUi(picked, count = 8, target = 8) }
        composeRule.onNodeWithContentDescription("Add one").assertIsNotEnabled()
    }

    @Test
    fun habitWithoutDaysOfItsOwn_emptyDayIsNoDayOff() {
        show(mark = PixelCalendarMark.OFF, hasOwnDays = false)

        composeRule.onNodeWithContentDescription("Friday, December 11, Nothing recorded")
            .assertExists()
    }

    private fun show(
        initial: HabitDayUi? = null,
        mark: PixelCalendarMark = PixelCalendarMark.DONE,
        hasOwnDays: Boolean = true,
    ) {
        day = initial
        composeRule.setContent {
            AppTheme {
                HabitCalendarPanel(
                    calendar = HabitCalendarUi(
                        month = december,
                        marks = List(december.lengthOfMonth()) { mark },
                        today = december.atDay(13),
                        recordableDays = LocalDate.of(2026, 11, 2)..december.atDay(13),
                        canShowPrevious = true,
                        canShowNext = false,
                    ),
                    day = day,
                    onAction = { actions += it },
                    hasOwnDays = hasOwnDays,
                )
            }
        }
    }
}
