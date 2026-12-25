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

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.wear.compose.material3.AppScaffold
import com.debugyu.kongi.core.designsystem.testing.captureScreen
import com.debugyu.kongi.core.designsystemwear.theme.WearAppTheme
import com.debugyu.kongi.core.presentation.UiText
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.feature.weartoday.impl.model.WearHabitUi
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.LocalDate

/**
 * The watch's today screen on the large round watch the app is checked on (454 px across at 2x),
 * in Korean unless the test says otherwise.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [WearTodayScreenScreenshotTest.SDK], qualifiers = WearTodayScreenScreenshotTest.WATCH)
class WearTodayScreenScreenshotTest {
    @get:Rule val composeRule = createComposeRule()

    private fun capture(state: WearTodayState) = composeRule.captureScreen {
        WearAppTheme {
            // The app's scaffold paints the background; its time text would change every minute.
            AppScaffold(timeText = {}) {
                WearTodayScreen(state = state, onAction = {})
            }
        }
    }

    @Test fun habits() = capture(READY)

    @Test
    @Config(fontScale = LARGE_FONT_SCALE)
    fun habits_largeFont() = capture(READY)

    @Test
    @Config(qualifiers = "+en")
    fun habits_english() = capture(
        READY.copy(progress = UiText.DynamicString("1 of 3 done")),
    )

    @Test
    fun asleep_snoresInLettersThatShowInTheDark() = capture(READY.copy(mood = KongiMood.Asleep))

    @Test
    fun nothingDue() = capture(READY.copy(habits = emptyList(), progress = null))

    @Test
    fun notReceived_saysToOpenThePhoneApp() =
        capture(WearTodayState(content = WearTodayContent.NOT_RECEIVED))

    @Test
    @Config(fontScale = LARGE_FONT_SCALE)
    fun notReceived_largeFont() = capture(WearTodayState(content = WearTodayContent.NOT_RECEIVED))

    @Test
    fun notAdopted_saysToAdoptOnThePhone() =
        capture(WearTodayState(content = WearTodayContent.NOT_ADOPTED))

    @Test
    fun outdated_keepsKongiAndWaitsForToday() = capture(
        WearTodayState(content = WearTodayContent.OUTDATED, stage = KongiStage.Baby),
    )

    companion object {
        const val SDK = 35

        /** Wear_OS_Large_Round: 454 px at 320 dpi. */
        const val WATCH = "ko-w227dp-h227dp-round-watch-xhdpi"

        /** The largest font size Wear OS settings offer. */
        const val LARGE_FONT_SCALE = 1.24f

        private val READY = WearTodayState(
            content = WearTodayContent.READY,
            listDate = LocalDate.of(2026, 12, 13),
            stage = KongiStage.Baby,
            mood = KongiMood.Cheerful,
            habits = listOf(
                WearHabitUi(1, "물 마시기", HabitIcon.WATER, count = 1, target = 1, isFilled = true),
                WearHabitUi(2, "책 30쪽 읽기", HabitIcon.BOOK, count = 1, target = 3, isFilled = false),
                WearHabitUi(3, "스트레칭", HabitIcon.STRETCH, count = 0, target = 1, isFilled = false),
            ),
            progress = UiText.DynamicString("3개 중 1개 지켰어요"),
        )
    }
}
