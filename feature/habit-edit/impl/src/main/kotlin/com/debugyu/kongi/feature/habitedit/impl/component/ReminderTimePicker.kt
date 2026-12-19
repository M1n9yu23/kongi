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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.os.ConfigurationCompat
import com.debugyu.kongi.core.designsystem.component.PixelIconButton
import com.debugyu.kongi.core.designsystem.icon.AppIcons
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.feature.habitedit.impl.R
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/**
 * The reminder's [time], written the way the device writes times (12 or 24 hours), over two
 * pairs of minus and plus buttons: one moves it by an hour, the other by five minutes. Screen
 * readers announce the new time when it changes. The buttons ignore taps while [enabled] is false.
 */
@Composable
internal fun ReminderTimePicker(
    time: LocalTime,
    onHourDecrease: () -> Unit,
    onHourIncrease: () -> Unit,
    onMinuteDecrease: () -> Unit,
    onMinuteIncrease: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap),
    ) {
        Text(
            text = rememberTimeFormatter().format(time),
            color = AppTheme.colorScheme.onSurface,
            style = AppTheme.typography.titleLarge,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.sectionGap),
        ) {
            Stepper(
                label = stringResource(R.string.habit_edit_reminder_hour),
                decreaseDescription = stringResource(R.string.habit_edit_reminder_hour_decrease),
                increaseDescription = stringResource(R.string.habit_edit_reminder_hour_increase),
                onDecrease = onHourDecrease,
                onIncrease = onHourIncrease,
                enabled = enabled,
            )
            Stepper(
                label = stringResource(R.string.habit_edit_reminder_minute),
                decreaseDescription = stringResource(R.string.habit_edit_reminder_minute_decrease),
                increaseDescription = stringResource(R.string.habit_edit_reminder_minute_increase),
                onDecrease = onMinuteDecrease,
                onIncrease = onMinuteIncrease,
                enabled = enabled,
            )
        }
    }
}

/** A minus button, [label] and a plus button. */
@Composable
private fun Stepper(
    label: String,
    decreaseDescription: String,
    increaseDescription: String,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    enabled: Boolean,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        PixelIconButton(
            icon = AppIcons.Remove,
            contentDescription = decreaseDescription,
            onClick = onDecrease,
            enabled = enabled,
        )
        Text(
            text = label,
            color = AppTheme.colorScheme.onSurface,
            style = AppTheme.typography.labelLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(min = ReminderTimePickerTokens.LabelMinWidth),
        )
        PixelIconButton(
            icon = AppIcons.Add,
            contentDescription = increaseDescription,
            onClick = onIncrease,
            enabled = enabled,
        )
    }
}

/**
 * Writes times in the device's locale and its 12 or 24 hour choice, such as "오전 9:05" or
 * "21:05".
 */
@Composable
private fun rememberTimeFormatter(): DateTimeFormatter {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val is24Hour = DateFormat.is24HourFormat(context)
    return remember(configuration, is24Hour) {
        val locale =
            ConfigurationCompat.getLocales(configuration)[0] ?: java.util.Locale.getDefault()
        val skeleton = if (is24Hour) "Hm" else "hm"
        DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, skeleton), locale)
    }
}

private object ReminderTimePickerTokens {
    /** Wide enough for "Hour" and "Min", so both steppers keep the same width. */
    val LabelMinWidth = 40.dp
}
