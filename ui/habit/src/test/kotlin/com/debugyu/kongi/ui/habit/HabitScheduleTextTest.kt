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

package com.debugyu.kongi.ui.habit

import androidx.compose.ui.test.junit4.v2.createComposeRule
import assertk.assertThat
import assertk.assertions.isEqualTo
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import com.debugyu.kongi.domain.habit.model.Schedule
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.DayOfWeek

/** How often a habit repeats, in words. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = "en")
internal class HabitScheduleTextTest {
    @get:Rule val composeRule = createComposeRule()

    private fun textOf(schedule: Schedule, dailyTarget: Int = 1): String {
        var text = ""
        composeRule.setContent { text = habitScheduleText(schedule, dailyTarget) }
        composeRule.waitForIdle()
        return text
    }

    @Test
    fun allSevenDays_readAsEveryDay() {
        assertThat(textOf(Schedule.Weekly(DayOfWeek.entries.toSet()))).isEqualTo("Every day")
    }

    @Test
    fun timesPerWeek_onceADay_readsAsTimes() {
        assertThat(textOf(Schedule.TimesPerWeek(3))).isEqualTo("3 times a week")
    }

    @Test
    fun timesPerWeek_moreThanOnceADay_tellsTheTwoNumbersApart() {
        assertThat(textOf(Schedule.TimesPerWeek(3), dailyTarget = 2))
            .isEqualTo("2 times a day on 3 days a week")
    }

    @Test
    @Config(qualifiers = "ko")
    fun timesPerWeek_korean_tellsTheTwoNumbersApart() {
        assertThat(textOf(Schedule.TimesPerWeek(3), dailyTarget = 2))
            .isEqualTo("일주일에 3일, 하루 2번")
    }
}
