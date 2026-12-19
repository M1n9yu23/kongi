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

package com.debugyu.kongi.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.interaction.rememberHapticToggle
import com.debugyu.kongi.core.designsystem.theme.AppTheme

/**
 * An on/off setting as one row: [text] with an optional [description] under it, and a
 * [PixelSwitch] at the end.
 *
 * The whole row toggles: it takes at least a 48 dp touch target, plays the toggle on or toggle off
 * haptic for the new value, and is announced as a switch named by [text] and [description] that
 * says its new state when it changes. The press and focus lines come from the theme's indication
 * around the row. Greyed out and not toggleable when [enabled] is false.
 */
@Composable
fun PixelSwitchRow(
    text: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    enabled: Boolean = true,
) {
    val scheme = AppTheme.colorScheme
    val spacing = AppTheme.spacing
    val toggle = rememberHapticToggle(onCheckedChange)
    val stateDescription = switchStateDescription(checked)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = SwitchRowTokens.MinHeight)
            .semantics { this.stateDescription = stateDescription }
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                onValueChange = toggle,
            )
            .padding(vertical = spacing.itemGap),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.itemGap),
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(spacing.uiPixel),
        ) {
            Text(
                text = text,
                color = if (enabled) scheme.onSurface else scheme.onSurfaceVariant,
                style = AppTheme.typography.bodyLarge,
            )
            if (description != null) {
                Text(
                    text = description,
                    color = scheme.onSurfaceVariant,
                    style = AppTheme.typography.bodyMedium,
                )
            }
        }
        PixelSwitch(checked = checked, onCheckedChange = null, enabled = enabled)
    }
}

private object SwitchRowTokens {
    /** The smallest touch target a control may have. */
    val MinHeight = 48.dp
}

@Preview(name = "Switch row", showBackground = true)
@Composable
private fun PixelSwitchRowPreview() {
    AppTheme {
        Surface {
            Column(modifier = Modifier.padding(AppTheme.spacing.screenMargin)) {
                PixelSwitchRow(text = "버튼 진동", checked = true, onCheckedChange = {})
                PixelSwitchRow(
                    text = "버튼 진동",
                    description = "버튼을 누르거나 습관을 체크할 때 짧게 진동해요",
                    checked = false,
                    onCheckedChange = {},
                )
                PixelSwitchRow(
                    text = "버튼 진동",
                    checked = true,
                    onCheckedChange = {},
                    enabled = false,
                )
            }
        }
    }
}
