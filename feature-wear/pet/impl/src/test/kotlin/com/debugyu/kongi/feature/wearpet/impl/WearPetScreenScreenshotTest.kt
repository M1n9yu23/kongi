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

package com.debugyu.kongi.feature.wearpet.impl

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.wear.compose.material3.AppScaffold
import com.debugyu.kongi.core.designsystem.testing.captureScreen
import com.debugyu.kongi.core.designsystemwear.theme.WearAppTheme
import com.debugyu.kongi.core.presentation.UiText
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.ui.watchtoday.WatchProgressUi
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import com.debugyu.kongi.ui.watchtoday.R as WatchTodayR

/**
 * Kongi's screen on the large round watch the app is checked on (454 px across at 2x), in Korean
 * unless the test says otherwise.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [WearPetScreenScreenshotTest.SDK], qualifiers = WearPetScreenScreenshotTest.WATCH)
class WearPetScreenScreenshotTest {
    @get:Rule val composeRule = createComposeRule()

    private fun capture(state: WearPetState) = composeRule.captureScreen {
        WearAppTheme {
            // The app's scaffold paints the background; its time text would change every minute.
            AppScaffold(timeText = {}) {
                WearPetScreen(state = state)
            }
        }
    }

    @Test fun ready() = capture(READY)

    @Test
    @Config(fontScale = LARGE_FONT_SCALE)
    fun ready_largeFont() = capture(READY)

    @Test
    @Config(qualifiers = "+en")
    fun ready_english() = capture(
        READY.copy(
            name = "Bao",
            progress = WatchProgressUi(UiText.DynamicString("1 of 3 done"), 1 / 3f),
        ),
    )

    @Test
    fun gloomyAndNothingDue_saysSoWithoutABar() = capture(
        READY.copy(mood = KongiMood.Gloomy, progress = null),
    )

    @Test
    fun everyHabitCanWait_saysSoWithoutABar() = capture(
        READY.copy(
            mood = KongiMood.Calm,
            progress = WatchProgressUi(
                UiText.StringResource(WatchTodayR.string.watch_today_progress_free),
                fraction = null,
            ),
        ),
    )

    @Test
    fun asleep_snoresInLettersThatShowInTheDark() = capture(READY.copy(mood = KongiMood.Asleep))

    @Test
    fun allDone_fillsTheBar() = capture(
        READY.copy(
            stage = KongiStage.Grown,
            mood = KongiMood.Sparkling,
            progress = WatchProgressUi(UiText.DynamicString("오늘 모두 지켰어요"), 1f),
        ),
    )

    @Test
    fun notReceived_saysToOpenThePhoneApp() =
        capture(WearPetState(content = WearPetContent.NOT_RECEIVED))

    @Test
    fun notAdopted_saysToAdoptOnThePhone() =
        capture(WearPetState(content = WearPetContent.NOT_ADOPTED))

    @Test
    fun outdated_keepsKongiAndWaitsForToday() = capture(OUTDATED)

    @Test
    @Config(fontScale = LARGE_FONT_SCALE)
    fun outdated_largeFont() = capture(OUTDATED)

    companion object {
        const val SDK = 35

        /** Wear_OS_Large_Round: 454 px at 320 dpi. */
        const val WATCH = "ko-w227dp-h227dp-round-watch-xhdpi"

        /** The largest font size Wear OS settings offer. */
        const val LARGE_FONT_SCALE = 1.24f

        private val READY = WearPetState(
            content = WearPetContent.READY,
            name = "콩이",
            stage = KongiStage.Baby,
            mood = KongiMood.Cheerful,
            progress = WatchProgressUi(UiText.DynamicString("3개 중 1개 지켰어요"), 1 / 3f),
        )

        private val OUTDATED = WearPetState(
            content = WearPetContent.OUTDATED,
            name = "콩이",
            stage = KongiStage.Baby,
        )
    }
}
