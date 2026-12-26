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

package com.debugyu.kongi.feature.weartoday.impl.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.Text
import com.debugyu.kongi.core.designsystemwear.theme.WearAppTheme
import com.debugyu.kongi.core.pixelart.SteppedCornerShape
import com.debugyu.kongi.domain.habit.model.WeekProgress
import com.debugyu.kongi.feature.weartoday.impl.R
import com.debugyu.kongi.feature.weartoday.impl.model.WearHabitUi
import com.debugyu.kongi.ui.habit.HabitIconImage

private object WearHabitButtonTokens {
    /** Two UI pixels: the stepped corners and the icon sit on the same grid as the font. */
    val UiPixel = 2.dp

    /** List items step their corners twice, as the phone's panels do. */
    const val CORNER_STEPS = 2

    const val NAME_MAX_LINES = 2
}

/**
 * One habit on the watch's today list: its icon, name and count so far. One done some times a week
 * shows how far the week has come, under its count, or in place of it when once a day is enough:
 * the colour already tells whether today is done. Screen readers hear the name and whether it is
 * done, as on the phone, rather than the "1/3" written on it.
 *
 * A tap checks it off, or takes one completion back once it is filled, as on the phone's today
 * screen; a long press always takes one back. A filled habit turns moss green, the colour of a
 * chosen toggle on the watch.
 */
@Composable
internal fun WearHabitButton(
    habit: WearHabitUi,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val progress = when {
        habit.isFilled -> stringResource(R.string.wear_today_habit_done)

        habit.count == 0 -> stringResource(R.string.wear_today_habit_not_done)

        else -> pluralStringResource(
            R.plurals.wear_today_count_description,
            habit.target,
            habit.count,
            habit.target,
        )
    }
    Button(
        onClick = onClick,
        onLongClick = onLongClick,
        onLongClickLabel = stringResource(R.string.wear_today_undo_label),
        modifier = modifier
            .fillMaxWidth()
            .semantics { stateDescription = progress },
        shape = SteppedCornerShape(
            steps = WearHabitButtonTokens.CORNER_STEPS,
            unit = WearHabitButtonTokens.UiPixel,
        ),
        colors = if (habit.isFilled) {
            ButtonDefaults.filledVariantButtonColors()
        } else {
            ButtonDefaults.filledTonalButtonColors()
        },
        icon = {
            HabitIconImage(icon = habit.icon, artPixelSize = WearHabitButtonTokens.UiPixel)
        },
        secondaryLabel = {
            val color = if (habit.isFilled) {
                WearAppTheme.colorScheme.onPrimaryContainer
            } else {
                WearAppTheme.colorScheme.onSurfaceVariant
            }
            Column {
                if (habit.week == null || habit.target > 1) {
                    Text(
                        text = stringResource(R.string.wear_today_count, habit.count, habit.target),
                        color = color,
                        modifier = Modifier.clearAndSetSemantics {},
                    )
                }
                if (habit.week != null) WeekLine(habit.week, color)
            }
        },
        label = {
            Text(
                text = habit.name,
                maxLines = WearHabitButtonTokens.NAME_MAX_LINES,
                overflow = TextOverflow.Ellipsis,
            )
        },
    )
}

/** How many days of the week a habit done some times a week has, or that it has them all. */
@Composable
private fun WeekLine(week: WeekProgress, color: Color) {
    val spoken = if (week.isDone) {
        stringResource(R.string.wear_today_week_done)
    } else {
        pluralStringResource(
            R.plurals.wear_today_week_description,
            week.target,
            week.filledDays,
            week.target,
        )
    }
    Text(
        text = if (week.isDone) {
            spoken
        } else {
            stringResource(R.string.wear_today_week, week.filledDays, week.target)
        },
        color = color,
        modifier = Modifier.semantics { contentDescription = spoken },
    )
}
