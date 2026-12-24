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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.debugyu.kongi.core.designsystem.component.SecondaryActionButton
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.feature.habitedit.impl.R
import com.debugyu.kongi.feature.habitedit.impl.ReminderPunctuality

/**
 * Says how close to their times the reminders come, with the one step that would bring them at
 * the exact minute: asking for it with [onAskExact], or allowing it in the device settings with
 * [onOpenSettings]. Asking applies to every habit at once, without saving the form. The buttons
 * ignore taps while [enabled] is false.
 */
@Composable
internal fun PunctualityNotice(
    punctuality: ReminderPunctuality,
    onAskExact: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap),
    ) {
        Text(
            text = stringResource(
                when (punctuality) {
                    ReminderPunctuality.APPROXIMATE -> R.string.habit_edit_reminder_approximate

                    ReminderPunctuality.EXACT -> R.string.habit_edit_reminder_exact

                    ReminderPunctuality.EXACT_NOT_ALLOWED ->
                        R.string.habit_edit_reminder_exact_not_allowed
                },
            ),
            color = AppTheme.colorScheme.onSurfaceVariant,
            style = AppTheme.proseTextStyle,
        )
        when (punctuality) {
            ReminderPunctuality.APPROXIMATE -> SecondaryActionButton(
                text = stringResource(R.string.habit_edit_reminder_ask_exact),
                onClick = onAskExact,
                enabled = enabled,
                modifier = Modifier.fillMaxWidth(),
            )

            ReminderPunctuality.EXACT -> Unit

            ReminderPunctuality.EXACT_NOT_ALLOWED -> SecondaryActionButton(
                text = stringResource(R.string.habit_edit_notifications_open_settings),
                onClick = onOpenSettings,
                enabled = enabled,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
