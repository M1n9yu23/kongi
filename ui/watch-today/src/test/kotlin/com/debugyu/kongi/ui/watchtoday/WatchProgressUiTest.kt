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

package com.debugyu.kongi.ui.watchtoday

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import com.debugyu.kongi.core.presentation.UiText
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.habit.model.HabitId
import com.debugyu.kongi.domain.watchtoday.model.WatchHabit
import org.junit.jupiter.api.Test

class WatchProgressUiTest {

    @Test
    fun nothingDue_isNull() {
        assertThat(emptyList<WatchHabit>().toWatchProgressUi()).isNull()
    }

    @Test
    fun noneFilled_countsWhatIsLeft() {
        val progress = listOf(habit(1, count = 0), habit(2, count = 1, target = 3))
            .toWatchProgressUi()

        assertThat(progress).isEqualTo(
            WatchProgressUi(
                text = UiText.PluralResource(R.plurals.watch_today_progress_none, 2, listOf(2)),
                fraction = 0f,
            ),
        )
    }

    @Test
    fun someFilled_saysHowManyOfAll() {
        val progress = listOf(habit(1, count = 1), habit(2, count = 1, target = 3), habit(3))
            .toWatchProgressUi()

        assertThat(progress).isEqualTo(
            WatchProgressUi(
                text = UiText.PluralResource(R.plurals.watch_today_progress_some, 3, listOf(1, 3)),
                fraction = 1 / 3f,
            ),
        )
    }

    @Test
    fun allFilled_saysSo() {
        val progress = listOf(habit(1, count = 1), habit(2, count = 4, target = 3))
            .toWatchProgressUi()

        assertThat(progress).isEqualTo(
            WatchProgressUi(
                text = UiText.StringResource(R.string.watch_today_progress_all),
                fraction = 1f,
            ),
        )
    }

    private fun habit(id: Long, count: Int = 0, target: Int = 1) =
        WatchHabit(HabitId(id), "habit $id", HabitIcon.WATER, count = count, target = target)
}
