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

package com.debugyu.kongi.feature.kongiroom.impl

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import com.debugyu.kongi.core.designsystem.testing.captureScreen
import com.debugyu.kongi.core.designsystem.testing.captureThemedDialog
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.feature.kongiroom.impl.model.GrowthJournalEntryUi
import com.debugyu.kongi.feature.kongiroom.impl.model.KongiGrowthUi
import com.debugyu.kongi.feature.kongiroom.impl.model.NextStageUi
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.LocalDate

/** Kongi's room, in Korean unless the test says otherwise. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = "ko-${ScreenshotDevice.QUALIFIERS}")
class KongiRoomScreenScreenshotTest {
    @get:Rule val composeRule = createComposeRule()

    private fun capture(state: KongiRoomState) = composeRule.captureScreen {
        AppTheme {
            Surface(modifier = Modifier.fillMaxSize(), color = AppTheme.colorScheme.background) {
                KongiRoomScreen(state = state, newName = TextFieldState(), onAction = {})
            }
        }
    }

    @Test fun little_light_showsGrowthAndJournal() = capture(LITTLE)

    @Test
    @Config(qualifiers = "+night")
    fun little_night_showsGrowthAndJournal() = capture(LITTLE)

    @Test
    @Config(qualifiers = "+night")
    fun little_nightAsleep_snoresInLettersThatShowInTheDark() =
        capture(LITTLE.copy(mood = KongiMood.Asleep))

    @Test
    @Config(fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun little_largeFont_wrapsWithoutClipping() = capture(LITTLE)

    @Test
    @Config(qualifiers = "+en")
    fun little_english_fitsJournalLines() = capture(LITTLE)

    @Test
    fun justAdopted_gloomy_saysHowToCheerUp() = capture(
        KongiRoomState(
            today = TODAY,
            content = KongiRoomContent.READY,
            stage = KongiStage.Newborn,
            mood = KongiMood.Gloomy,
            growth = KongiGrowthUi(
                bambooLeaves = 0,
                nextStage = NextStageUi(KongiStage.Baby, bambooLeavesLeft = 7, progress = 0f),
            ),
            journal = listOf(GrowthJournalEntryUi(KongiStage.Newborn, TODAY)),
        ),
    )

    @Test
    fun grown_adoptedLastYear_showsYearAndFullyGrown() = capture(
        KongiRoomState(
            today = TODAY,
            content = KongiRoomContent.READY,
            name = "바오",
            stage = KongiStage.Grown,
            mood = KongiMood.Asleep,
            growth = KongiGrowthUi(bambooLeaves = 214, nextStage = null),
            journal = listOf(
                GrowthJournalEntryUi(KongiStage.Newborn, LocalDate.of(2025, 11, 30)),
                GrowthJournalEntryUi(KongiStage.Baby, LocalDate.of(2025, 12, 6)),
                GrowthJournalEntryUi(KongiStage.Little, LocalDate.of(2026, 1, 3)),
                GrowthJournalEntryUi(KongiStage.Young, LocalDate.of(2026, 3, 22)),
                GrowthJournalEntryUi(KongiStage.Grown, LocalDate.of(2026, 7, 9)),
            ),
        ),
    )

    @Test fun renaming_light_asksOverTheRoom() = captureRenaming()

    @Test
    @Config(qualifiers = "+en", fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun renaming_englishLargeFont_fits() = captureRenaming()

    private fun captureRenaming() = composeRule.captureThemedDialog {
        KongiRoomScreen(
            state = LITTLE.copy(isRenaming = true),
            newName = TextFieldState("콩이"),
            onAction = {},
        )
    }

    @Test fun loadFailed_saysWhatToDo() = capture(
        KongiRoomState(today = TODAY, content = KongiRoomContent.LOAD_FAILED),
    )

    private companion object {
        val TODAY: LocalDate = LocalDate.of(2026, 12, 13)

        val LITTLE = KongiRoomState(
            today = TODAY,
            content = KongiRoomContent.READY,
            name = "콩이",
            stage = KongiStage.Little,
            mood = KongiMood.Cheerful,
            growth = KongiGrowthUi(
                bambooLeaves = 41,
                nextStage = NextStageUi(
                    KongiStage.Young,
                    bambooLeavesLeft = 49,
                    progress = 11 / 60f,
                ),
            ),
            journal = listOf(
                GrowthJournalEntryUi(KongiStage.Newborn, LocalDate.of(2026, 11, 2)),
                GrowthJournalEntryUi(KongiStage.Baby, LocalDate.of(2026, 11, 6)),
                GrowthJournalEntryUi(KongiStage.Little, LocalDate.of(2026, 11, 24)),
            ),
        )
    }
}
