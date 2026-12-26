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

import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.domain.habit.model.WeekProgress
import com.debugyu.kongi.feature.habitdetail.impl.model.HabitStatsUi
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** What screen readers hear as one item on the record panel. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = "en")
internal class HabitStatsPanelTest {
    @get:Rule val composeRule = createComposeRule()

    private fun show(stats: HabitStatsUi) {
        composeRule.setContent { AppTheme { HabitStatsPanel(stats) } }
    }

    @Test
    fun streakLine_readsLabelWithValue() {
        show(STATS)

        composeRule.onNodeWithText("Current streak").assertTextContains("4 days")
    }

    @Test
    fun recentLine_readsRateWithDaysAsOneItem() {
        show(STATS)

        composeRule.onNodeWithText("Last 30 days")
            .assertTextContains("76%")
            .assertTextContains("Filled 10 of 13 scheduled days")
    }

    @Test
    fun recentLine_noDayCountsYet_readsWhenItShows() {
        show(HabitStatsUi(0, 0, 0, 0, recentPercent = null))

        composeRule.onNodeWithText("Last 30 days")
            .assertTextContains("None yet")
            .assertTextContains("This shows up once", substring = true)
    }

    @Test
    fun timesPerWeek_readsThisWeekAndCountsInWeeks() {
        show(STATS.copy(thisWeek = WeekProgress(1, target = 3)))

        composeRule.onNodeWithContentDescription("1 of 3 times this week").assertExists()
        composeRule.onNodeWithText("Current streak").assertTextContains("4 weeks")
        composeRule.onNodeWithText("Last 5 weeks")
            .assertTextContains("Done 10 of 13 times")
    }

    private companion object {
        val STATS = HabitStatsUi(
            currentStreak = 4,
            longestStreak = 9,
            recentFilledDays = 10,
            recentDueDays = 13,
            recentPercent = 76,
        )
    }
}
