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

package com.debugyu.kongi.feature.habitdetail.impl.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.debugyu.kongi.core.designsystem.component.PixelPanel
import com.debugyu.kongi.core.designsystem.component.PixelProgressBar
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.domain.habit.model.WeekProgress
import com.debugyu.kongi.feature.habitdetail.impl.R
import com.debugyu.kongi.feature.habitdetail.impl.model.HabitStatsUi

/**
 * A habit's record in one panel: the run of filled days it is on now, its longest run, and how
 * many of its scheduled days in the last 30 were filled, as a percentage with a bar and in days.
 * Before any day counts the last line says when it will. Each line is read out as one item.
 *
 * A habit done some times a week starts with how far this week has come, and the rest is counted in
 * weeks.
 */
@Composable
internal fun HabitStatsPanel(stats: HabitStatsUi, modifier: Modifier = Modifier) {
    PixelPanel(modifier = modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap)) {
            if (stats.thisWeek != null) ThisWeekLine(stats.thisWeek)
            StatLine(
                label = stringResource(R.string.habit_detail_current_streak),
                value = streak(stats.currentStreak, stats),
                modifier = Modifier.semantics(mergeDescendants = true) {},
            )
            StatLine(
                label = stringResource(R.string.habit_detail_longest_streak),
                value = streak(stats.longestStreak, stats),
                modifier = Modifier.semantics(mergeDescendants = true) {},
            )
            RecentLine(stats)
        }
    }
}

@Composable
private fun ThisWeekLine(week: WeekProgress) {
    val spoken = pluralStringResource(
        R.plurals.habit_detail_this_week_description,
        week.target,
        week.filledDays,
        week.target,
    )
    StatLine(
        label = stringResource(R.string.habit_detail_this_week),
        value = stringResource(R.string.habit_detail_this_week_count, week.filledDays, week.target),
        modifier = Modifier.clearAndSetSemantics { contentDescription = spoken },
    )
}

@Composable
private fun RecentLine(stats: HabitStatsUi) {
    val percent = stats.recentPercent
    val isByWeek = stats.thisWeek != null
    val detail = if (percent == null) {
        stringResource(
            if (isByWeek) {
                R.string.habit_detail_recent_none_message_weeks
            } else {
                R.string.habit_detail_recent_none_message
            },
        )
    } else {
        pluralStringResource(
            if (isByWeek) {
                R.plurals.habit_detail_recent_days_of_weeks
            } else {
                R.plurals.habit_detail_recent_days
            },
            stats.recentDueDays,
            stats.recentFilledDays,
            stats.recentDueDays,
        )
    }
    Column(
        modifier = Modifier.semantics(mergeDescendants = true) {},
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap),
    ) {
        StatLine(
            label = stringResource(
                if (isByWeek) {
                    R.string.habit_detail_recent_rate_weeks
                } else {
                    R.string.habit_detail_recent_rate
                },
            ),
            value = if (percent == null) {
                stringResource(R.string.habit_detail_recent_none)
            } else {
                stringResource(R.string.habit_detail_percent, percent)
            },
        )
        if (percent != null) {
            // The days line below says the same in words.
            PixelProgressBar(
                progress = percent / FULL_PERCENT,
                modifier = Modifier.clearAndSetSemantics {},
            )
        }
        Text(
            text = detail,
            color = AppTheme.colorScheme.onSurfaceVariant,
            style = AppTheme.typography.bodySmall,
        )
    }
}

/**
 * A label on the left with its value on the right. The caller merges it for screen readers, or
 * merges a larger group around it: a nested merge would split that group in two.
 */
@Composable
private fun StatLine(label: String, value: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap),
    ) {
        Text(
            text = label,
            color = AppTheme.colorScheme.onSurface,
            style = AppTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            color = AppTheme.colorScheme.onSurface,
            style = AppTheme.typography.titleMedium,
        )
    }
}

/** The length of a streak in weeks or in days, whichever the habit is counted by. */
@Composable
private fun streak(length: Int, stats: HabitStatsUi): String = pluralStringResource(
    if (stats.thisWeek != null) R.plurals.habit_detail_weeks else R.plurals.habit_detail_days,
    length,
    length,
)

private const val FULL_PERCENT = 100f
