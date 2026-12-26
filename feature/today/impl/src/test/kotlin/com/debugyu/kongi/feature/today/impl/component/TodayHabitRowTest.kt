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

package com.debugyu.kongi.feature.today.impl.component

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionContains
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import assertk.assertThat
import assertk.assertions.containsExactly
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.habit.model.WeekProgress
import com.debugyu.kongi.feature.today.impl.model.TodayHabitUi
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** What a tap and a long press on a habit row do, and what screen readers hear. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = "en")
internal class TodayHabitRowTest {
    @get:Rule val composeRule = createComposeRule()

    private val taps = mutableListOf<String>()

    private fun show(habit: TodayHabitUi) {
        composeRule.setContent {
            AppTheme {
                TodayHabitRow(
                    habit = habit,
                    onCheckIn = { taps += "check-in" },
                    onUndo = { taps += "undo" },
                )
            }
        }
    }

    private fun row() = composeRule.onNodeWithTag(TodayHabitRowTags.ITEM_HABIT)

    @Test
    fun notDone_tap_checksIn() {
        show(STRETCH.copy(count = 0))

        row().assert(hasState("Not done yet")).assert(hasClickLabel("Give a leaf")).performClick()

        assertThat(taps).containsExactly("check-in")
    }

    @Test
    fun partlyDone_tapThenLongPress_checksInThenUndoes() {
        show(STRETCH.copy(count = 1))

        row().assert(hasState("Done 1 of 3 times")).performClick()
        row().performTouchInput { longClick() }

        assertThat(taps).containsExactly("check-in", "undo")
    }

    @Test
    fun done_tap_undoes() {
        show(STRETCH.copy(count = 3, isFilled = true))

        row().assert(hasState("Done")).assert(hasClickLabel("Undo")).performClick()

        assertThat(taps).containsExactly("undo")
    }

    @Test
    fun notDone_longPress_hasNothingToUndoSoActsAsTap() {
        show(STRETCH.copy(count = 0))

        row().assert(SemanticsMatcher.keyNotDefined(SemanticsActions.OnLongClick))
        row().performTouchInput { longClick() }

        assertThat(taps).containsExactly("check-in")
    }

    @Test
    fun timesPerWeek_readsHowFarTheWeekHasCome() {
        show(STRETCH.copy(week = WeekProgress(1, target = 3)))

        row().assertContentDescriptionContains("1 of 3 times this week")
    }

    @Test
    fun timesPerWeek_weekDone_saysSoAndStillChecksIn() {
        show(STRETCH.copy(week = WeekProgress(4, target = 3)))

        row().assertContentDescriptionContains("This week is done").performClick()

        assertThat(taps).containsExactly("check-in")
    }

    private fun hasState(text: String) =
        SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, text)

    private fun hasClickLabel(label: String) = SemanticsMatcher("click label is $label") {
        it.config.getOrNull(SemanticsActions.OnClick)?.label == label
    }

    private companion object {
        val STRETCH =
            TodayHabitUi(
                id = 2,
                name = "Stretch",
                icon = HabitIcon.STRETCH,
                count = 0,
                target = 3,
                isFilled = false,
            )
    }
}
