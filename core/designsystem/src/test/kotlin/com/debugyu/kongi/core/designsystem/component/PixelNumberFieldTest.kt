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

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import assertk.assertThat
import assertk.assertions.isEqualTo
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = ScreenshotDevice.QUALIFIERS)
class PixelNumberFieldTest {
    @get:Rule val composeRule = createComposeRule()

    private var minute by mutableIntStateOf(30)
    private var hour by mutableIntStateOf(1)

    private val field get() = composeRule.onNodeWithContentDescription("분")

    @Before
    fun setUp() {
        composeRule.setContent {
            AppTheme {
                Column {
                    PixelNumberField(
                        value = minute,
                        onValueChange = { minute = it },
                        range = 0..59,
                        label = "분",
                        minDigits = 2,
                    )
                    PixelNumberField(
                        value = hour,
                        onValueChange = { hour = it },
                        range = 1..12,
                        label = "시",
                    )
                }
            }
        }
    }

    private fun type(digits: String, into: SemanticsNodeInteraction = field) = digits.forEach {
        into.performTextInput(it.toString())
        composeRule.waitForIdle()
    }

    private fun leaveTheField() {
        composeRule.onNodeWithContentDescription("시").requestFocus()
        composeRule.waitForIdle()
    }

    @Test
    fun typing_afterFocus_replacesTheNumber() {
        field.requestFocus()
        composeRule.waitForIdle()

        type("47")

        assertThat(minute).isEqualTo(47)
    }

    @Test
    fun typing_digitThatPassesTheRange_startsOver() {
        field.requestFocus()
        composeRule.waitForIdle()

        type("478")

        assertThat(minute).isEqualTo(8)
        leaveTheField()
        field.assertTextEquals("08")
    }

    @Test
    fun typing_digitThatPassesTheRangeAndIsBelowIt_keepsTheNumber() {
        val hourField = composeRule.onNodeWithContentDescription("시")
        hourField.requestFocus()
        composeRule.waitForIdle()

        type("100", into = hourField)

        assertThat(hour).isEqualTo(10)
        hourField.assertTextEquals("10")
    }

    @Test
    fun typing_leadingZero_isKeptUntilTheNumberIsWhole() {
        val hourField = composeRule.onNodeWithContentDescription("시")
        hourField.requestFocus()
        composeRule.waitForIdle()

        type("09", into = hourField)

        assertThat(hour).isEqualTo(9)
    }

    @Test
    fun typing_afterTappingAgain_replacesTheNumber() {
        field.performTouchInput { click() }
        composeRule.waitForIdle()
        type("4")
        field.performTouchInput { click() }
        composeRule.waitForIdle()

        type("5")

        assertThat(minute).isEqualTo(5)
    }

    @Test
    fun deleting_afterFocus_editsFromTheEnd() {
        field.requestFocus()
        composeRule.waitForIdle()

        field.performKeyInput { pressKey(Key.Backspace) }
        type("9")

        assertThat(minute).isEqualTo(39)
    }

    @Test
    fun typing_afterALetter_stillReplacesTheNumber() {
        field.requestFocus()
        composeRule.waitForIdle()

        type("a4")

        assertThat(minute).isEqualTo(4)
    }

    @Test
    fun typing_letters_changesNothing() {
        field.requestFocus()
        composeRule.waitForIdle()

        type("a-")

        assertThat(minute).isEqualTo(30)
        field.assertTextEquals("30")
    }

    @Test
    fun leavingItEmpty_bringsTheNumberBack() {
        field.requestFocus()
        field.performTextClearance()

        leaveTheField()

        assertThat(minute).isEqualTo(30)
        field.assertTextEquals("30")
    }

    @Test
    fun valueChangedElsewhere_showsWhileNotFocused() {
        composeRule.runOnIdle { minute = 5 }

        field.assertTextEquals("05")
    }
}
