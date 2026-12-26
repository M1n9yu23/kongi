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

package com.debugyu.kongi.feature.homewidget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.action.clickable
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.debugyu.kongi.core.presentation.breakOnlyBetweenWords
import com.debugyu.kongi.ui.habit.habitIconBitmap
import java.time.LocalDate

/**
 * The habits due on [date], in the user's order, as tall as its rows and scrolling when they do not
 * fit. Tapping a row ticks the habit off, or takes one completion back once the day is filled, as
 * on the today screen.
 */
@Composable
internal fun WidgetHabitList(
    habits: List<TodayWidgetHabit>,
    date: LocalDate,
    showsIcons: Boolean,
    metrics: WidgetMetrics,
    modifier: GlanceModifier = GlanceModifier,
) {
    LazyColumn(modifier = modifier) {
        items(items = habits, itemId = { it.id.value }) { habit ->
            HabitRow(habit, date, showsIcons, metrics)
        }
    }
}

@Composable
private fun HabitRow(
    habit: TodayWidgetHabit,
    date: LocalDate,
    showsIcons: Boolean,
    metrics: WidgetMetrics,
) {
    val context = LocalContext.current
    val description = habitDescription(context, habit)
    Box(
        modifier = GlanceModifier
            .fillMaxWidth()
            .clickable(tapHabitAction(habit, date))
            .semantics { contentDescription = description },
        contentAlignment = Alignment.CenterStart,
    ) {
        // Glance has no minimum height: this keeps a short row tall enough to tap.
        Spacer(GlanceModifier.height(WidgetHabitListTokens.RowMinHeight))
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (showsIcons) {
                HabitIcon(habit, metrics)
                Spacer(GlanceModifier.width(WidgetHabitListTokens.ItemGap))
            }
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    text = habit.name.breakOnlyBetweenWords(),
                    style = NameStyle,
                    maxLines = WidgetHabitListTokens.NAME_MAX_LINES,
                )
                habitDetail(context, habit)?.let { detail ->
                    Text(
                        text = detail.breakOnlyBetweenWords(),
                        style = DetailStyle,
                        maxLines = WidgetHabitListTokens.DETAIL_MAX_LINES,
                    )
                }
            }
            Spacer(GlanceModifier.width(WidgetHabitListTokens.ItemGap))
            WidgetCheckbox(checked = habit.isFilled, metrics = metrics)
        }
    }
}

/** Decorative: the name says what the habit is. */
@Composable
private fun HabitIcon(habit: TodayWidgetHabit, metrics: WidgetMetrics) {
    val bitmap = remember(habit.icon, metrics.unitPx) {
        habitIconBitmap(habit.icon, metrics.unitPx)
    }
    Image(
        provider = ImageProvider(bitmap),
        contentDescription = null,
        modifier = GlanceModifier.size(metrics.dp(bitmap.width), metrics.dp(bitmap.height)),
    )
}

/**
 * The app's checkbox, drawn from one picture per colour so that each colour follows the system's
 * dark theme. The pictures are as many units across as the box, which keeps them on whole pixels.
 */
@Composable
private fun WidgetCheckbox(checked: Boolean, metrics: WidgetMetrics) {
    val size = GlanceModifier.size(
        metrics.dp(metrics.unitPx * WidgetHabitListTokens.CHECKBOX_UNITS),
    )
    Box {
        Image(
            provider = ImageProvider(R.drawable.home_widget_checkbox_face),
            contentDescription = null,
            modifier = size,
            colorFilter = ColorFilter.tint(
                if (checked) WidgetColors.checkedFace else WidgetColors.uncheckedFace,
            ),
        )
        Image(
            provider = ImageProvider(R.drawable.home_widget_checkbox_frame),
            contentDescription = null,
            modifier = size,
            colorFilter = ColorFilter.tint(WidgetColors.line),
        )
        if (checked) {
            Image(
                provider = ImageProvider(R.drawable.home_widget_checkbox_mark),
                contentDescription = null,
                modifier = size,
                colorFilter = ColorFilter.tint(WidgetColors.checkMark),
            )
        }
    }
}

/** The small line under a name: today's count, the week's, or both; null when neither is needed. */
private fun habitDetail(context: Context, habit: TodayWidgetHabit): String? {
    val count = if (habit.target > 1) {
        context.getString(R.string.home_widget_habit_count, habit.count, habit.target)
    } else {
        null
    }
    val week = habit.week?.let { week ->
        if (week.isDone) {
            context.getString(R.string.home_widget_habit_week_done)
        } else {
            context.getString(R.string.home_widget_habit_week, week.filledDays, week.target)
        }
    }
    return listOfNotNull(count, week).joinToString("\n").ifEmpty { null }
}

/** What a screen reader says for a row: the name, how far today has come and how far the week. */
private fun habitDescription(context: Context, habit: TodayWidgetHabit): String {
    val resources = context.resources
    val today = when {
        habit.isFilled -> resources.getString(R.string.home_widget_habit_done)

        habit.count == 0 -> resources.getString(R.string.home_widget_habit_not_done)

        else -> resources.getQuantityString(
            R.plurals.home_widget_habit_partly_done,
            habit.target,
            habit.count,
            habit.target,
        )
    }
    val week = habit.week?.let { week ->
        if (week.isDone) {
            resources.getString(R.string.home_widget_habit_week_done)
        } else {
            resources.getQuantityString(
                R.plurals.home_widget_habit_week_description,
                week.target,
                week.filledDays,
                week.target,
            )
        }
    }
    return if (week == null) {
        resources.getString(R.string.home_widget_habit_description, habit.name, today)
    } else {
        resources.getString(
            R.string.home_widget_habit_description_with_week,
            habit.name,
            today,
            week,
        )
    }
}

private val NameStyle = TextStyle(
    color = WidgetColors.text,
    fontSize = WidgetHabitListTokens.NAME_SIZE_SP.sp,
)

private val DetailStyle = TextStyle(
    color = WidgetColors.textVariant,
    fontSize = WidgetHabitListTokens.DETAIL_SIZE_SP.sp,
)

internal object WidgetHabitListTokens {
    /** The smallest a row may be and still be easy to tap. */
    val RowMinHeight = 48.dp
    val ItemGap = 8.dp

    /** The width a row gives its checkbox, 12 UI pixels and the gap before it. */
    val CheckboxRoom = 32.dp

    /** The width a row gives its icon, 13 UI pixels and the gap after it. */
    val IconRoom = 34.dp

    const val CHECKBOX_UNITS = 12
    const val NAME_SIZE_SP = 14f
    const val DETAIL_SIZE_SP = 12f
    const val NAME_MAX_LINES = 2

    /** Today's count on one line and the week's on up to two. */
    const val DETAIL_MAX_LINES = 3
}
