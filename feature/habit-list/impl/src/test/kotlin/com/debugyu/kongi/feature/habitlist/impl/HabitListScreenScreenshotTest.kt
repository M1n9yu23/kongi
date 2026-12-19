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

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import com.debugyu.kongi.core.designsystem.testing.captureScreen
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
import java.time.DayOfWeek

/** The list of every habit, in Korean unless the test says otherwise. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = "ko-${ScreenshotDevice.QUALIFIERS}")
class HabitListScreenScreenshotTest {
    @get:Rule val composeRule = createComposeRule()

    private fun capture(state: HabitListState) = composeRule.captureScreen {
        AppTheme {
            Surface(modifier = Modifier.fillMaxSize(), color = AppTheme.colorScheme.background) {
                HabitListScreen(state = state, onAction = {})
            }
        }
    }

    @Test fun habits_light_showsKeptThenArchived() = capture(HABITS)

    @Test
    @Config(qualifiers = "+night")
    fun habits_night_showsKeptThenArchived() = capture(HABITS)

    @Test
    @Config(fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun habits_largeFont_wrapsWithoutClipping() = capture(HABITS)

    @Test
    @Config(qualifiers = "+en")
    fun habits_english_listsDaysInWords() = capture(HABITS)

    @Test fun empty_offersToMakeHabit() = capture(HabitListState(content = HabitListContent.READY))

    @Test
    fun onlyArchived_pointsToArchivedHabits() = capture(
        HabitListState(content = HabitListContent.READY, archived = HABITS.archived),
    )

    @Test fun loadFailed_saysWhatToDo() = capture(
        HabitListState(content = HabitListContent.LOAD_FAILED),
    )

    private companion object {
        val HABITS = HabitListState(
            content = HabitListContent.READY,
            habits = listOf(
                HabitListItemUi(1, "아침에 물 한 잔", HabitIcon.WATER, Schedule.Daily, 1),
                HabitListItemUi(
                    id = 2,
                    name = "책 열 쪽 읽기",
                    icon = HabitIcon.BOOK,
                    schedule = Schedule.Weekly(
                        setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY),
                    ),
                    dailyTarget = 1,
                ),
                HabitListItemUi(3, "스트레칭", HabitIcon.STRETCH, Schedule.Daily, 3),
                HabitListItemUi(
                    id = 4,
                    name = "주말마다 방 청소하고 빨래까지 끝내기",
                    icon = HabitIcon.BROOM,
                    schedule = Schedule.Weekly(setOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY)),
                    dailyTarget = 2,
                ),
            ),
            archived = listOf(
                HabitListItemUi(5, "영어 단어 외우기", HabitIcon.PENCIL, Schedule.Daily, 1),
            ),
        )
    }
}
