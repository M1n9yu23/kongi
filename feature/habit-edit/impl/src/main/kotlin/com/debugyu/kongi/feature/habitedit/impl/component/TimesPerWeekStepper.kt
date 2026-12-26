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

package com.debugyu.kongi.feature.habitedit.impl.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.domain.habit.model.Schedule
import com.debugyu.kongi.feature.habitedit.impl.R

/**
 * How many days a week the habit is done on, as a [TimesStepper] over
 * [Schedule.TimesPerWeek.TIMES], with a line under it saying that any days will do.
 */
@Composable
internal fun TimesPerWeekStepper(
    times: Int,
    onTimesChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val range = Schedule.TimesPerWeek.TIMES
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap),
    ) {
        TimesStepper(
            times = times,
            range = range,
            label = stringResource(R.string.habit_edit_repeat_times_per_week),
            decreaseLabel = stringResource(R.string.habit_edit_times_per_week_decrease),
            increaseLabel = stringResource(R.string.habit_edit_times_per_week_increase),
            canDecrease = enabled && times > range.first,
            canIncrease = enabled && times < range.last,
            onDecrease = { onTimesChange(times - 1) },
            onIncrease = { onTimesChange(times + 1) },
            onTimesChange = onTimesChange,
            enabled = enabled,
        )
        Text(
            text = pluralStringResource(R.plurals.habit_edit_times_per_week_note, times, times),
            color = AppTheme.colorScheme.onSurfaceVariant,
            style = AppTheme.typography.bodySmall,
        )
    }
}
