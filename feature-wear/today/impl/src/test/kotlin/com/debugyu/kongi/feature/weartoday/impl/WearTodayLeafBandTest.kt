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

package com.debugyu.kongi.feature.weartoday.impl

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.wear.compose.material3.AppScaffold
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import com.debugyu.kongi.core.designsystemwear.theme.WearAppTheme
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.feature.weartoday.impl.component.LeafBandTags
import com.debugyu.kongi.feature.weartoday.impl.model.WearHabitUi
import com.debugyu.kongi.ui.pet.KongiAct
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate

/** When the band with Kongi comes over the today list and goes again, and what vibrates. */
@RunWith(RobolectricTestRunner::class)
@Config(
    sdk = [WearTodayScreenScreenshotTest.SDK],
    qualifiers = "en-w227dp-h227dp-round-watch-xhdpi",
)
internal class WearTodayLeafBandTest {
    @get:Rule val composeRule = createComposeRule()

    private val actions = mutableListOf<WearTodayAction>()
    private val haptics = mutableListOf<HapticFeedbackType>()
    private val recorder = object : HapticFeedback {
        override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) {
            haptics += hapticFeedbackType
        }
    }
    private var state by mutableStateOf(
        WearTodayState(
            content = WearTodayContent.READY,
            listDate = LocalDate.of(2026, 12, 13),
            stage = KongiStage.Baby,
            mood = KongiMood.Cheerful,
            habits = List(HABITS) {
                WearHabitUi(it + 1L, "Habit ${it + 1}", HabitIcon.BOOK, 0, 1, isFilled = false)
            },
        ),
    )

    private fun show() {
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            CompositionLocalProvider(LocalHapticFeedback provides recorder) {
                WearAppTheme {
                    AppScaffold(timeText = {}) {
                        WearTodayScreen(state = state, onAction = { actions += it })
                    }
                }
            }
        }
        after(MOMENT)
    }

    private fun after(millis: Long) {
        composeRule.waitForIdle()
        composeRule.mainClock.advanceTimeBy(millis)
        composeRule.waitForIdle()
    }

    private fun scrollDown() {
        composeRule.onRoot().performTouchInput { swipeUp(durationMillis = 400) }
        after(FLING)
        haptics.clear()
    }

    private fun feed(habitId: Long, act: KongiAct?) {
        state = state.copy(feedings = state.feedings + 1, act = act, fedHabitId = habitId)
        after(MOMENT)
    }

    private fun assertBands(count: Int) =
        composeRule.onAllNodesWithTag(LeafBandTags.BAND).assertCountEquals(count)

    @Test
    fun check_atTheTop_reactsInPlace() {
        show()

        feed(habitId = 1, act = KongiAct.Read)

        assertBands(0)
    }

    @Test
    fun check_scrolledDown_showsTheBandUntilTheActIsOver() {
        show()
        scrollDown()
        assertBands(0)

        feed(habitId = 4, act = KongiAct.Read)
        assertBands(1)
        after(LEAF + ACT - MOMENT * 4)
        assertBands(1)

        after(MOMENT * 4 + SLIDE)
        assertBands(0)
    }

    @Test
    fun check_iconNoActFits_staysForASmile() {
        show()
        scrollDown()

        feed(habitId = 4, act = null)
        after(LEAF + SMILE - MOMENT * 4)
        assertBands(1)

        after(MOMENT * 4 + SLIDE)
        assertBands(0)
    }

    @Test
    fun checkAgain_whileTheBandIsOut_keepsItForTheNewAct() {
        show()
        scrollDown()
        feed(habitId = 4, act = KongiAct.Read)
        after(ACT / 2)

        feed(habitId = 5, act = KongiAct.Sweep)
        after(LEAF + ACT - MOMENT * 4)
        assertBands(1)

        after(MOMENT * 4 + SLIDE)
        assertBands(0)
    }

    @Test
    fun undo_scrolledDown_showsNoBand() {
        show()
        scrollDown()

        state = state.copy(mood = KongiMood.Calm)
        after(MOMENT)

        assertBands(0)
    }

    @Test
    fun touch_onTheBand_sendsItAwayAndTapsNothingUnderIt() {
        show()
        scrollDown()
        feed(habitId = 4, act = KongiAct.Read)
        after(SLIDE)

        composeRule.onNodeWithTag(LeafBandTags.BAND).performClick()
        after(SLIDE + MOMENT)

        assertBands(0)
        assertThat(actions).isEmpty()
    }

    @Test
    fun scroll_whileTheBandIsOut_sendsItAway() {
        show()
        scrollDown()
        feed(habitId = 4, act = KongiAct.Read)
        after(SLIDE)

        composeRule.onRoot().performTouchInput {
            down(center)
            repeat(DRAGS) { moveBy(Offset(0f, -DRAG_PX)) }
        }
        after(SLIDE + MOMENT)

        assertBands(0)
    }

    @Test
    fun check_vibratesOnce() {
        show()

        feed(habitId = 1, act = KongiAct.Read)
        after(ACT)

        assertThat(haptics).containsExactly(HapticFeedbackType.Confirm)
    }

    @Test
    fun check_vibrationTurnedOff_doesNotVibrate() {
        state = state.copy(hapticsEnabled = false)
        show()

        feed(habitId = 1, act = KongiAct.Read)
        composeRule.onNodeWithText("Habit 1").performClick()
        after(MOMENT)

        assertThat(haptics).isEmpty()
        assertThat(actions).containsExactly(WearTodayAction.OnHabitClick(1))
    }

    private companion object {
        const val HABITS = 8
        const val MOMENT = 100L
        const val SLIDE = 300L
        const val LEAF = 700L
        const val ACT = 4_200L
        const val SMILE = 1_000L
        const val FLING = 3_000L
        const val DRAGS = 6
        const val DRAG_PX = 20f
    }
}
