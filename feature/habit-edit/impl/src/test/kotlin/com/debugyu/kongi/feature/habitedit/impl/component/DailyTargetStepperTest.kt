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

package com.debugyu.kongi.feature.habitedit.impl.component

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.requestFocus
import assertk.assertThat
import assertk.assertions.isEqualTo
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.domain.habit.model.Habit
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = "en")
internal class DailyTargetStepperTest {
    @get:Rule val composeRule = createComposeRule()

    private var target by mutableIntStateOf(3)

    private val field get() = composeRule.onNodeWithContentDescription("Times a day")
    private val more get() = composeRule.onNodeWithContentDescription("More times")

    @Before
    fun setUp() {
        composeRule.setContent {
            AppTheme {
                DailyTargetStepper(
                    target = target,
                    canDecrease = target > Habit.DAILY_TARGETS.first,
                    canIncrease = target < Habit.DAILY_TARGETS.last,
                    onDecrease = { target-- },
                    onIncrease = { target++ },
                    onTargetChange = { target = it },
                )
            }
        }
    }

    private fun type(digits: String) {
        field.requestFocus()
        composeRule.waitForIdle()
        digits.forEach {
            field.performTextInput(it.toString())
            composeRule.waitForIdle()
        }
    }

    @Test
    fun increase_whileTyping_showsTheNewCountInTheField() {
        type("12")

        more.performClick()
        composeRule.waitForIdle()

        assertThat(target).isEqualTo(13)
        field.assertTextEquals("13")
    }

    @Test
    fun typing_theHighestTarget_leavesNothingToIncrease() {
        type("99")

        assertThat(target).isEqualTo(99)
        more.assertIsNotEnabled()
    }

    @Test
    fun typing_zero_keepsTheTarget() {
        type("0")

        assertThat(target).isEqualTo(3)
    }
}
