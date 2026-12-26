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

package com.debugyu.kongi.feature.weartoday.impl.component

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import com.debugyu.kongi.core.designsystemwear.theme.WearAppTheme
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.habit.model.WeekProgress
import com.debugyu.kongi.feature.weartoday.impl.WearTodayScreenScreenshotTest
import com.debugyu.kongi.feature.weartoday.impl.model.WearHabitUi
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** What a screen reader hears for a habit's button on the watch, at each point of the day. */
@RunWith(RobolectricTestRunner::class)
@Config(
    sdk = [WearTodayScreenScreenshotTest.SDK],
    qualifiers = "en-w227dp-h227dp-round-watch-xhdpi",
)
internal class WearHabitButtonTest {
    @get:Rule val composeRule = createComposeRule()

    private fun setButton(count: Int, target: Int, week: WeekProgress? = null) {
        composeRule.setContent {
            WearAppTheme {
                WearHabitButton(
                    habit = WearHabitUi(
                        id = 1,
                        name = "Water",
                        icon = HabitIcon.WATER,
                        count = count,
                        target = target,
                        isFilled = count >= target,
                        week = week,
                    ),
                    onClick = {},
                    onLongClick = null,
                )
            }
        }
    }

    private fun readOut(count: Int, target: Int): Pair<String?, List<String>> {
        setButton(count, target)
        val config = composeRule.onNodeWithText("Water").fetchSemanticsNode().config
        val state = config.getOrNull(SemanticsProperties.StateDescription)
        val texts = config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text }
        return state to texts
    }

    @Test
    fun habitButton_notDone_saysNotDoneYet() {
        val (state, texts) = readOut(count = 0, target = 1)

        assertThat(state).isEqualTo("Not done yet")
        assertThat(texts).containsExactly("Water")
    }

    @Test
    fun habitButton_partlyDone_saysHowFar() {
        val (state, texts) = readOut(count = 1, target = 3)

        assertThat(state).isEqualTo("Done 1 of 3 times")
        assertThat(texts).containsExactly("Water")
    }

    @Test
    fun habitButton_someTimesAWeek_showsTheWeekInPlaceOfOnceADay() {
        setButton(count = 0, target = 1, week = WeekProgress(filledDays = 1, target = 3))

        composeRule.onNodeWithText("This week 1/3").assertExists()
        composeRule.onNodeWithContentDescription("1 of 3 times this week").assertExists()
        composeRule.onNodeWithText("0/1", useUnmergedTree = true).assertDoesNotExist()
    }

    @Test
    fun habitButton_weekHasAllItsDays_saysSo() {
        setButton(count = 1, target = 1, week = WeekProgress(filledDays = 4, target = 3))

        composeRule.onNodeWithText("This week is done").assertExists()
    }

    @Test
    fun habitButton_filled_saysDone() {
        val (state, texts) = readOut(count = 1, target = 1)

        assertThat(state).isEqualTo("Done")
        assertThat(texts).containsExactly("Water")
    }
}
