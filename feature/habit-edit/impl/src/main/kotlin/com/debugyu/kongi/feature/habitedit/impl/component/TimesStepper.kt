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
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.debugyu.kongi.core.designsystem.component.PixelIconButton
import com.debugyu.kongi.core.designsystem.component.PixelNumberField
import com.debugyu.kongi.core.designsystem.icon.AppIcons
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.feature.habitedit.impl.R

/**
 * A number of times: a number to type over, between a minus and a plus button. A button is greyed
 * out when [canDecrease] or [canIncrease] is false, and nothing reacts while [enabled] is false.
 * Screen readers know the field by [label] and announce the new count when it changes.
 */
@Composable
internal fun TimesStepper(
    times: Int,
    range: IntRange,
    label: String,
    decreaseLabel: String,
    increaseLabel: String,
    canDecrease: Boolean,
    canIncrease: Boolean,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    onTimesChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    // The number field shows a count changed by a button only once it is not being typed in.
    val focusManager = LocalFocusManager.current
    val count = pluralStringResource(R.plurals.habit_edit_target_value, times, times)
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap),
    ) {
        PixelIconButton(
            icon = AppIcons.Remove,
            contentDescription = decreaseLabel,
            onClick = {
                focusManager.clearFocus()
                onDecrease()
            },
            enabled = canDecrease,
        )
        PixelNumberField(
            value = times,
            onValueChange = onTimesChange,
            range = range,
            label = label,
            enabled = enabled,
        )
        Text(
            text = pluralStringResource(R.plurals.habit_edit_target_unit, times),
            color = AppTheme.colorScheme.onSurface,
            style = AppTheme.typography.titleLarge,
            modifier = Modifier.semantics {
                contentDescription = count
                liveRegion = LiveRegionMode.Polite
            },
        )
        PixelIconButton(
            icon = AppIcons.Add,
            contentDescription = increaseLabel,
            onClick = {
                focusManager.clearFocus()
                onIncrease()
            },
            enabled = canIncrease,
        )
    }
}
