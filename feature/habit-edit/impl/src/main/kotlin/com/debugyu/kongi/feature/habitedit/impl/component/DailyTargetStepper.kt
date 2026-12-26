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

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.debugyu.kongi.domain.habit.model.Habit
import com.debugyu.kongi.feature.habitedit.impl.R

/** How many times a day the habit is done, as a [TimesStepper] over [Habit.DAILY_TARGETS]. */
@Composable
internal fun DailyTargetStepper(
    target: Int,
    canDecrease: Boolean,
    canIncrease: Boolean,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    onTargetChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) = TimesStepper(
    times = target,
    range = Habit.DAILY_TARGETS,
    label = stringResource(R.string.habit_edit_target_label),
    decreaseLabel = stringResource(R.string.habit_edit_target_decrease),
    increaseLabel = stringResource(R.string.habit_edit_target_increase),
    canDecrease = canDecrease,
    canIncrease = canIncrease,
    onDecrease = onDecrease,
    onIncrease = onIncrease,
    onTimesChange = onTargetChange,
    modifier = modifier,
    enabled = enabled,
)
