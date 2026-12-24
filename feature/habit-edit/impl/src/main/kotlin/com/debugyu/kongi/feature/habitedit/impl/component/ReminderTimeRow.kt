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

import android.text.format.DateFormat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import com.debugyu.kongi.core.designsystem.component.PixelIconButton
import com.debugyu.kongi.core.designsystem.component.PixelNumberField
import com.debugyu.kongi.core.designsystem.component.SecondaryActionButton
import com.debugyu.kongi.core.designsystem.icon.AppIcons
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.feature.habitedit.impl.R
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/**
 * One reminder's [time] as an hour and a minute to type over, and a button that removes it.
 *
 * It follows how the device writes times: with 12 hours, a button beside them switches between
 * morning and afternoon, before or after the numbers as the language has it. [position] counts the
 * habit's reminders from 1, so screen readers can tell the fields of several apart. Nothing
 * reacts while [enabled] is false.
 */
@Composable
internal fun ReminderTimeRow(
    time: LocalTime,
    position: Int,
    onTimeChange: (LocalTime) -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val format = rememberTimeFormat()
    val gap = AppTheme.spacing.itemGap
    val period: @Composable () -> Unit = {
        PeriodButton(time, format, onSwitch = { onTimeChange(time.plusHours(HALF_DAY)) }, enabled)
    }
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        FlowRow(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(gap),
            verticalArrangement = Arrangement.spacedBy(gap),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            if (!format.is24Hour && format.isPeriodFirst) period()
            HourAndMinute(time, position, format.is24Hour, onTimeChange, enabled)
            if (!format.is24Hour && !format.isPeriodFirst) period()
        }
        PixelIconButton(
            icon = AppIcons.Close,
            contentDescription = stringResource(
                R.string.habit_edit_reminder_remove,
                format.time.format(time),
            ),
            onClick = onRemove,
            enabled = enabled,
        )
    }
}

@Composable
private fun HourAndMinute(
    time: LocalTime,
    position: Int,
    is24Hour: Boolean,
    onTimeChange: (LocalTime) -> Unit,
    enabled: Boolean,
) {
    // Typing in one field right after the other must not bring back the other's older number.
    val current by rememberUpdatedState(time)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.chipGap),
    ) {
        PixelNumberField(
            value = if (is24Hour) time.hour else time.hourOfHalfDay,
            onValueChange = { hour ->
                onTimeChange(
                    if (is24Hour) current.withHour(hour) else current.withHourOfHalfDay(hour),
                )
            },
            range = if (is24Hour) HOURS_OF_DAY else HOURS_OF_HALF_DAY,
            label = stringResource(R.string.habit_edit_reminder_hour, position),
            minDigits = if (is24Hour) 2 else 1,
            enabled = enabled,
            imeAction = ImeAction.Next,
        )
        Text(
            text = ":",
            color = AppTheme.colorScheme.onSurface,
            style = AppTheme.typography.titleLarge,
            modifier = Modifier.clearAndSetSemantics {},
        )
        PixelNumberField(
            value = time.minute,
            onValueChange = { onTimeChange(current.withMinute(it)) },
            range = MINUTES_OF_HOUR,
            label = stringResource(R.string.habit_edit_reminder_minute, position),
            minDigits = 2,
            enabled = enabled,
        )
    }
}

/** Shows which half of the day [time] is in and switches to the other one. */
@Composable
private fun PeriodButton(
    time: LocalTime,
    format: TimeFormat,
    onSwitch: () -> Unit,
    enabled: Boolean,
) {
    val switchLabel = stringResource(
        R.string.habit_edit_reminder_switch_period,
        format.period.format(time.plusHours(HALF_DAY)),
    )
    SecondaryActionButton(
        text = format.period.format(time),
        onClick = onSwitch,
        enabled = enabled,
        modifier = Modifier.semantics { onClick(label = switchLabel, action = null) },
    )
}

/**
 * How the device writes times: in its locale and its 12 or 24 hour choice, such as "오전 9:05",
 * "9:05 AM" or "21:05".
 */
private class TimeFormat(
    val time: DateTimeFormatter,
    val period: DateTimeFormatter,
    val is24Hour: Boolean,
    val isPeriodFirst: Boolean,
)

@Composable
private fun rememberTimeFormat(): TimeFormat {
    val context = LocalContext.current
    val locale = LocalConfiguration.current.locales[0]
    val is24Hour = DateFormat.is24HourFormat(context)
    return remember(locale, is24Hour) {
        val pattern = DateFormat.getBestDateTimePattern(locale, if (is24Hour) "Hm" else "hm")
        TimeFormat(
            time = DateTimeFormatter.ofPattern(pattern, locale),
            period = DateTimeFormatter.ofPattern("a", locale),
            is24Hour = is24Hour,
            isPeriodFirst = pattern.startsWith('a'),
        )
    }
}

/** The hour as a 12 hour clock shows it, 1 to 12. */
private val LocalTime.hourOfHalfDay: Int
    get() = (hour % HOURS_OF_HALF_DAY.last).let { if (it == 0) HOURS_OF_HALF_DAY.last else it }

/** The time at [hour] of a 12 hour clock, in the same half of the day. */
private fun LocalTime.withHourOfHalfDay(hour: Int): LocalTime {
    val halfDay = HOURS_OF_HALF_DAY.last
    return withHour(this.hour / halfDay * halfDay + hour % halfDay)
}

private const val HALF_DAY = 12L
private val HOURS_OF_DAY = 0..23
private val HOURS_OF_HALF_DAY = 1..12
private val MINUTES_OF_HOUR = 0..59
