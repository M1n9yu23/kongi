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

package com.debugyu.kongi.feature.habitlist.impl.component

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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.component.PixelIcon
import com.debugyu.kongi.core.designsystem.component.PixelPanel
import com.debugyu.kongi.core.designsystem.component.PressableSurface
import com.debugyu.kongi.core.designsystem.icon.AppIcons
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.feature.habitlist.impl.R
import com.debugyu.kongi.feature.habitlist.impl.model.HabitListItemUi
import com.debugyu.kongi.ui.habit.HabitIconImage
import com.debugyu.kongi.ui.habit.habitScheduleText

/**
 * One habit in the list: its pixel icon, its name and how often it repeats, and an arrow saying
 * the row opens more. A tap opens the habit's detail screen, which screen readers hear as what
 * the tap does.
 *
 * [dragHandle], when set, stands before the icon, against the row's edge. A [raised] row is one
 * being dragged.
 */
@Composable
internal fun HabitListRow(
    habit: HabitListItemUi,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    raised: Boolean = false,
    dragHandle: (@Composable () -> Unit)? = null,
) {
    val scheme = AppTheme.colorScheme
    PressableSurface(
        onClick = onClick,
        clickLabel = stringResource(R.string.habit_list_open_habit),
        modifier = modifier
            .fillMaxWidth()
            .testTag(HabitListRowTags.ITEM_HABIT),
    ) {
        PixelPanel(
            contentPadding = if (dragHandle == null) {
                HabitListRowTokens.ContentPadding
            } else {
                HabitListRowTokens.ContentPaddingBesideHandle
            },
            raised = raised,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                dragHandle?.invoke()
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap),
                ) {
                    // Decorative: the name says what the habit is.
                    HabitIconImage(icon = habit.icon, artPixelSize = AppTheme.spacing.uiPixel)
                    HabitNameAndSchedule(habit, modifier = Modifier.weight(1f))
                    PixelIcon(
                        icon = AppIcons.ChevronRight,
                        contentDescription = null,
                        tint = scheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun HabitNameAndSchedule(habit: HabitListItemUi, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = habit.name,
            color = AppTheme.colorScheme.onSurface,
            style = AppTheme.typography.bodyLarge,
            maxLines = HabitListRowTokens.NAME_MAX_LINES,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = habitScheduleText(habit.schedule, habit.dailyTarget),
            color = AppTheme.colorScheme.onSurfaceVariant,
            style = AppTheme.typography.bodySmall,
        )
    }
}

/** Tags tests find the rows by. */
internal object HabitListRowTags {
    const val ITEM_HABIT = "item_habit_list_habit"
}

private object HabitListRowTokens {
    val ContentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
    val ContentPaddingBesideHandle = PaddingValues(end = 16.dp, top = 12.dp, bottom = 12.dp)

    /** A long name wraps once and is cut after that, so rows stay about the same height. */
    const val NAME_MAX_LINES = 2
}
