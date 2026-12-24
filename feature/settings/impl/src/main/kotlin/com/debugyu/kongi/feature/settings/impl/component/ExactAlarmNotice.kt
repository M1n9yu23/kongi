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

package com.debugyu.kongi.feature.settings.impl.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.debugyu.kongi.core.designsystem.component.PixelPanel
import com.debugyu.kongi.core.designsystem.component.SecondaryActionButton
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.feature.settings.impl.R

/**
 * Says that reminders come a little later than asked until the device allows exact alarms, with
 * a button that opens the settings page for it.
 */
@Composable
internal fun ExactAlarmNotice(onOpenSettings: () -> Unit, modifier: Modifier = Modifier) {
    PixelPanel(modifier = modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap)) {
            Text(
                text = stringResource(R.string.settings_exact_reminders_not_allowed),
                color = AppTheme.colorScheme.onSurface,
                style = AppTheme.proseTextStyle,
            )
            SecondaryActionButton(
                text = stringResource(R.string.settings_notifications_open_settings),
                onClick = onOpenSettings,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
