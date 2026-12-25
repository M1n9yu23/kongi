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
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.debugyu.kongi.core.designsystem.component.PixelIconButton
import com.debugyu.kongi.core.designsystem.component.PixelNumberField
import com.debugyu.kongi.core.designsystem.icon.AppIcons
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.domain.habit.model.Habit
import com.debugyu.kongi.feature.habitedit.impl.R

/**
 * How many times a day the habit is done: a number to type over, between a minus and a plus
 * button. A button is greyed out at its end of the range, and nothing reacts while [enabled] is
 * false. Screen readers announce the new count when it changes.
 */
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
) {
    // The number field shows a count changed by a button only once it is not being typed in.
    val focusManager = LocalFocusManager.current
    val count = pluralStringResource(R.plurals.habit_edit_target_value, target, target)
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap),
    ) {
        PixelIconButton(
            icon = AppIcons.Remove,
            contentDescription = stringResource(R.string.habit_edit_target_decrease),
            onClick = {
                focusManager.clearFocus()
                onDecrease()
            },
            enabled = canDecrease,
        )
        PixelNumberField(
            value = target,
            onValueChange = onTargetChange,
            range = Habit.DAILY_TARGETS,
            label = stringResource(R.string.habit_edit_target_label),
            enabled = enabled,
        )
        Text(
            text = pluralStringResource(R.plurals.habit_edit_target_unit, target),
            color = AppTheme.colorScheme.onSurface,
            style = AppTheme.typography.titleLarge,
            modifier = Modifier.semantics {
                contentDescription = count
                liveRegion = LiveRegionMode.Polite
            },
        )
        PixelIconButton(
            icon = AppIcons.Add,
            contentDescription = stringResource(R.string.habit_edit_target_increase),
            onClick = {
                focusManager.clearFocus()
                onIncrease()
            },
            enabled = canIncrease,
        )
    }
}
