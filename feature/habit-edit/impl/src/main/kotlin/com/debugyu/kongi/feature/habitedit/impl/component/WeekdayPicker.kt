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
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.debugyu.kongi.core.designsystem.component.PixelChip
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.feature.habitedit.impl.R
import com.debugyu.kongi.ui.habit.localeWeek
import java.time.DayOfWeek
import java.time.format.TextStyle

/**
 * A chip for each day of the week, starting on the day the user's locale starts the week, with
 * the picked [days] latched. Below them, how often the habit repeats (with no day picked, a hint
 * to pick one), or [errorText] in the error colour when there is one; screen readers announce the line when it changes. Each chip shows the
 * short name of its day and is read out by its full name.
 */
@Composable
internal fun WeekdayPicker(
    days: Set<DayOfWeek>,
    onDayClick: (DayOfWeek) -> Unit,
    errorText: String?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val locale = LocalConfiguration.current.locales[0]
    val week = remember(locale) { localeWeek(locale) }
    val scheme = AppTheme.colorScheme
    val gap = AppTheme.spacing.chipGap
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap),
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(gap),
            verticalArrangement = Arrangement.spacedBy(gap),
        ) {
            week.forEach { day ->
                PixelChip(
                    text = day.getDisplayName(TextStyle.SHORT, locale),
                    selected = day in days,
                    onSelectedChange = { onDayClick(day) },
                    enabled = enabled,
                    contentDescription = day.getDisplayName(TextStyle.FULL, locale),
                )
            }
        }
        Text(
            text = errorText ?: when (days.size) {
                0 -> stringResource(R.string.habit_edit_days_none)
                DayOfWeek.entries.size -> stringResource(R.string.habit_edit_days_every)
                else -> pluralStringResource(R.plurals.habit_edit_days_some, days.size, days.size)
            },
            color = if (errorText != null) scheme.error else scheme.onSurfaceVariant,
            style = AppTheme.typography.bodySmall,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )
    }
}
