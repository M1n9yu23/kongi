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
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.debugyu.kongi.core.designsystem.component.PixelOptionTile
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.feature.habitedit.impl.HabitRepeat
import com.debugyu.kongi.feature.habitedit.impl.R

/**
 * The choice between days of the week and a number of times a week: a tile for each, with
 * [selected] pushed in. A tile that does not fit beside the other goes under it.
 */
@Composable
internal fun RepeatPicker(
    selected: HabitRepeat,
    onSelect: (HabitRepeat) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val scheme = AppTheme.colorScheme
    val gap = AppTheme.spacing.chipGap
    FlowRow(
        modifier = modifier.selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(gap),
        verticalArrangement = Arrangement.spacedBy(gap),
    ) {
        HabitRepeat.entries.forEach { repeat ->
            val label = stringResource(repeat.labelRes)
            val isPicked = repeat == selected
            PixelOptionTile(
                selected = isPicked,
                onClick = { onSelect(repeat) },
                contentDescription = label,
                enabled = enabled,
            ) {
                Text(
                    text = label,
                    color = when {
                        !enabled -> scheme.onSurfaceVariant
                        isPicked -> scheme.onPrimary
                        else -> scheme.onSurface
                    },
                    style = AppTheme.typography.labelLarge,
                )
            }
        }
    }
}

private val HabitRepeat.labelRes: Int
    get() = when (this) {
        HabitRepeat.ON_DAYS -> R.string.habit_edit_repeat_on_days
        HabitRepeat.TIMES_PER_WEEK -> R.string.habit_edit_repeat_times_per_week
    }
