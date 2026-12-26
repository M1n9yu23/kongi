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

package com.debugyu.kongi.feature.today.impl.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.component.PixelCheckbox
import com.debugyu.kongi.core.designsystem.component.PixelPanel
import com.debugyu.kongi.core.designsystem.component.PressableSurface
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.domain.habit.model.WeekProgress
import com.debugyu.kongi.feature.today.impl.R
import com.debugyu.kongi.feature.today.impl.model.TodayHabitUi
import com.debugyu.kongi.ui.habit.HabitIconImage

/**
 * One habit due today: its pixel icon and name, how far the week has come under the name when it is
 * done some times a week, today's count when it is done more than once a day, and a check that
 * fills once the day is done.
 *
 * A tap checks the habit off while it is not done and takes one completion back once it is; a long
 * press takes one back when there is one, and acts as a tap when there is none. Screen readers hear
 * what the tap does and how far the habit has come.
 */
@Composable
internal fun TodayHabitRow(
    habit: TodayHabitUi,
    onCheckIn: () -> Unit,
    onUndo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val undoLabel = stringResource(R.string.today_action_undo)
    val progress = when {
        habit.isFilled -> stringResource(R.string.today_habit_done)

        habit.count == 0 -> stringResource(R.string.today_habit_not_done)

        else -> pluralStringResource(
            R.plurals.today_habit_partly_done,
            habit.target,
            habit.count,
            habit.target,
        )
    }
    PressableSurface(
        onClick = if (habit.isFilled) onUndo else onCheckIn,
        onLongClick = onUndo.takeIf { habit.count > 0 },
        clickLabel = if (habit.isFilled) undoLabel else stringResource(R.string.today_action_feed),
        longClickLabel = undoLabel,
        modifier = modifier
            .fillMaxWidth()
            .testTag(TodayHabitRowTags.ITEM_HABIT)
            .semantics { stateDescription = progress },
    ) {
        PixelPanel(contentPadding = TodayHabitRowTokens.ContentPadding) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap),
            ) {
                // Decorative: the name says what the habit is.
                HabitIconImage(icon = habit.icon, artPixelSize = AppTheme.spacing.uiPixel)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = habit.name,
                        color = AppTheme.colorScheme.onSurface,
                        style = AppTheme.typography.bodyLarge,
                        maxLines = TodayHabitRowTokens.NAME_MAX_LINES,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (habit.week != null) WeekLine(habit.week)
                }
                if (habit.target > 1) {
                    Text(
                        text = stringResource(
                            R.string.today_habit_count,
                            habit.count,
                            habit.target,
                        ),
                        color = AppTheme.colorScheme.onSurfaceVariant,
                        style = AppTheme.typography.labelLarge,
                        // The state description says it in words.
                        modifier = Modifier.clearAndSetSemantics {},
                    )
                }
                PixelCheckbox(checked = habit.isFilled, onCheckedChange = null)
            }
        }
    }
}

/** How many days of the week a habit done some times a week has, or that it has them all. */
@Composable
private fun WeekLine(week: WeekProgress) {
    val spoken = if (week.isDone) {
        stringResource(R.string.today_habit_week_done)
    } else {
        pluralStringResource(
            R.plurals.today_habit_week_description,
            week.target,
            week.filledDays,
            week.target,
        )
    }
    Text(
        text = if (week.isDone) {
            spoken
        } else {
            stringResource(R.string.today_habit_week, week.filledDays, week.target)
        },
        color = AppTheme.colorScheme.onSurfaceVariant,
        style = AppTheme.typography.bodySmall,
        modifier = Modifier.semantics { contentDescription = spoken },
    )
}

/** Tags tests find the rows by. */
internal object TodayHabitRowTags {
    const val ITEM_HABIT = "item_today_habit"
}

private object TodayHabitRowTokens {
    val ContentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)

    /** A long name wraps once and is cut after that, so rows stay about the same height. */
    const val NAME_MAX_LINES = 2
}
