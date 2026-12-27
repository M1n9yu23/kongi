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

package com.debugyu.kongi.feature.habitlist.impl

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import assertk.assertThat
import assertk.assertions.isTrue
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.habit.model.Schedule
import com.debugyu.kongi.feature.habitlist.impl.model.HabitListItemUi
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The moment the habits arrive on a screen that opened before they were read. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = "en-${ScreenshotDevice.QUALIFIERS}")
class HabitListOpeningTest {
    @get:Rule val composeRule = createComposeRule()

    @Test
    fun habits_justRead_areDrawnAtOnceInsteadOfFadingIn() {
        var state by mutableStateOf(HabitListState())
        composeRule.setContent {
            AppTheme { HabitListScreen(state = state, onAction = {}) }
        }
        composeRule.waitForIdle()
        composeRule.mainClock.autoAdvance = false

        composeRule.runOnUiThread {
            state = HabitListState(
                content = HabitListContent.READY,
                habits = listOf(item(1), item(2)),
                archived = listOf(item(3)),
            )
        }
        repeat(FRAMES_TO_DRAW) {
            composeRule.mainClock.advanceTimeByFrame()
            composeRule.waitForIdle()
        }
        val arrived = composeRule.onRoot().captureToImage().asAndroidBitmap()
        composeRule.mainClock.advanceTimeBy(SETTLED_MILLIS)
        val settled = composeRule.onRoot().captureToImage().asAndroidBitmap()

        assertThat(arrived.sameAs(settled)).isTrue()
    }

    private fun item(id: Long) =
        HabitListItemUi(id, "Habit $id", HabitIcon.WATER, Schedule.Daily, dailyTarget = 1)

    private companion object {
        /** Enough to compose and draw the habits, and far fewer than a row takes to fade in. */
        const val FRAMES_TO_DRAW = 4

        /** Longer than any animation of the list. */
        const val SETTLED_MILLIS = 2_000L
    }
}
