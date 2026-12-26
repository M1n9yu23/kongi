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

package com.debugyu.kongi.feature.weartoday.impl.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.AppScaffold
import com.debugyu.kongi.core.designsystem.testing.captureScreen
import com.debugyu.kongi.core.designsystemwear.theme.WearAppTheme
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.habit.model.WeekProgress
import com.debugyu.kongi.feature.weartoday.impl.WearTodayScreenScreenshotTest
import com.debugyu.kongi.feature.weartoday.impl.model.WearHabitUi
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The buttons of habits done some times a week, as wide as on the watch's today list, where they
 * sit below the first screen.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(
    sdk = [WearTodayScreenScreenshotTest.SDK],
    qualifiers = WearTodayScreenScreenshotTest.WATCH,
)
class WearHabitButtonScreenshotTest {
    @get:Rule val composeRule = createComposeRule()

    private fun capture() = composeRule.captureScreen {
        WearAppTheme { AppScaffold(timeText = {}) { Buttons() } }
    }

    @Test fun timesAWeek() = capture()

    @Test
    @Config(fontScale = WearTodayScreenScreenshotTest.LARGE_FONT_SCALE)
    fun timesAWeek_largeFont() = capture()

    @Test
    @Config(qualifiers = "+en")
    fun timesAWeek_english() = capture()

    @Composable
    private fun Buttons() {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            // The longest line comes first, to be whole on the image at the largest font.
            Button("책 30쪽 읽기", HabitIcon.BOOK, count = 1, WeekProgress(3, target = 3))
            Button("물 마시기", HabitIcon.WATER, count = 0, WeekProgress(filledDays = 1, target = 3))
            Button("스트레칭", HabitIcon.STRETCH, 1, WeekProgress(1, target = 3), target = 2)
        }
    }

    @Composable
    private fun Button(
        name: String,
        icon: HabitIcon,
        count: Int,
        week: WeekProgress,
        target: Int = 1,
    ) = WearHabitButton(
        habit = WearHabitUi(1, name, icon, count, target, isFilled = count >= target, week),
        onClick = {},
        onLongClick = null,
    )
}
