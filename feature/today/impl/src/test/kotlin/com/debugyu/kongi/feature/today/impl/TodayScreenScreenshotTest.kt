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

package com.debugyu.kongi.feature.today.impl

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import com.debugyu.kongi.core.designsystem.testing.captureScreen
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.core.presentation.UiText
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.habit.model.WeekProgress
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.feature.today.impl.model.TodayHabitUi
import com.debugyu.kongi.feature.today.impl.model.TodayProgressUi
import com.debugyu.kongi.ui.house.SceneConditions
import com.debugyu.kongi.ui.house.SceneLight
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.LocalDate

/** The today screen as a whole, in Korean unless the test says otherwise. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = "ko-${ScreenshotDevice.QUALIFIERS}")
class TodayScreenScreenshotTest {
    @get:Rule val composeRule = createComposeRule()

    private fun capture(state: TodayState) = composeRule.captureScreen {
        AppTheme {
            Surface(modifier = Modifier.fillMaxSize(), color = AppTheme.colorScheme.background) {
                TodayScreen(state = state, onAction = {})
            }
        }
    }

    @Test fun habits_light() = capture(SOME_DONE)

    @Test
    @Config(qualifiers = "+night")
    fun habits_night() = capture(
        SOME_DONE.copy(mood = KongiMood.Asleep, conditions = SceneConditions(SceneLight.Night)),
    )

    @Test
    @Config(fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun habits_largeFont_wrapsBesideTheLeaves() = capture(SOME_DONE)

    @Test
    fun postcards_waiting_haveAButtonOverTheHouse() = capture(SOME_DONE.copy(unreadPostcards = 3))

    @Test
    @Config(qualifiers = "+en", fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun postcards_englishLargeFont_buttonsStayInTheWindow() =
        capture(ENGLISH.copy(unreadPostcards = 12))

    @Test
    fun allDone_kongiSparkles() = capture(
        SOME_DONE.copy(
            mood = KongiMood.Sparkling,
            habits = SOME_DONE.habits.map { it.copy(count = it.target, isFilled = true) },
            progress = TodayProgressUi(UiText.StringResource(R.string.today_progress_all), 1f),
        ),
    )

    @Test
    fun nothingDue_explainsWhereHabitsComeFrom() = capture(
        TodayState(date = DATE, kongiName = "콩이", isLoading = false),
    )

    @Test
    fun loading_staysEmpty() = capture(TodayState(date = DATE))

    @Test
    @Config(qualifiers = "w891dp-h411dp-land")
    fun phoneOnItsSide_showsTheHouseBesideEverythingElse() = capture(SOME_DONE)

    @Test
    @Config(qualifiers = "w851dp-h883dp")
    fun unfolded_keepsTheHouseAndTheDayOnTheLeft() = capture(SOME_DONE)

    @Test
    @Config(qualifiers = "w1280dp-h800dp-land-mdpi")
    fun tablet_keepsTheHouseAndTheDayOnTheLeft() = capture(SOME_DONE)

    @Test
    @Config(qualifiers = "+en")
    fun habits_english() = capture(ENGLISH)

    @Test
    @Config(qualifiers = "+en", fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun habits_englishLargeFont_wrapsDateBesideTheButtons() = capture(ENGLISH)

    @Test
    fun timesPerWeek_light_showsTheWeekUnderTheName() = capture(TIMES_PER_WEEK)

    @Test
    @Config(qualifiers = "+en-night", fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun timesPerWeek_englishNightLargeFont_wrapsWithoutClipping() = capture(TIMES_PER_WEEK)

    private companion object {
        val DATE: LocalDate = LocalDate.of(2026, 12, 12)

        val SOME_DONE = TodayState(
            date = DATE,
            kongiName = "콩이",
            stage = KongiStage.Little,
            mood = KongiMood.Cheerful,
            leaves = 128,
            habits = listOf(
                TodayHabitUi(
                    id = 1,
                    name = "아침에 물 한 잔 마시기",
                    icon = HabitIcon.WATER,
                    count = 1,
                    target = 1,
                    isFilled = true,
                ),
                TodayHabitUi(
                    id = 2,
                    name = "스트레칭",
                    icon = HabitIcon.STRETCH,
                    count = 1,
                    target = 3,
                    isFilled = false,
                ),
                TodayHabitUi(
                    id = 3,
                    name = "자기 전에 책 열 쪽 읽고 오늘 있었던 일 세 줄로 적기",
                    icon = HabitIcon.BOOK,
                    count = 0,
                    target = 1,
                    isFilled = false,
                ),
            ),
            progress = TodayProgressUi(
                UiText.PluralResource(R.plurals.today_progress_some, 3, listOf(1, 3)),
                1 / 3f,
            ),
            isLoading = false,
        )

        /** One with days to spare and one done for the week, neither needed today. */
        val TIMES_PER_WEEK = SOME_DONE.copy(
            habits = SOME_DONE.habits.drop(1).zip(listOf(1, 4)) { habit, days ->
                habit.copy(count = 0, week = WeekProgress(days, target = 3))
            },
            progress = TodayProgressUi(UiText.StringResource(R.string.today_progress_free), 0f),
        )

        /** [SOME_DONE] with English names, for the English locale. */
        val ENGLISH = SOME_DONE.copy(
            kongiName = "Kongi",
            habits = listOf(
                TodayHabitUi(
                    id = 1,
                    name = "Drink a glass of water",
                    icon = HabitIcon.WATER,
                    count = 1,
                    target = 1,
                    isFilled = true,
                ),
                TodayHabitUi(
                    id = 2,
                    name = "Stretch",
                    icon = HabitIcon.STRETCH,
                    count = 1,
                    target = 3,
                    isFilled = false,
                ),
                TodayHabitUi(
                    id = 3,
                    name = "Read ten pages",
                    icon = HabitIcon.BOOK,
                    count = 0,
                    target = 1,
                    isFilled = false,
                ),
            ),
        )
    }
}
