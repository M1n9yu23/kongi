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
import androidx.compose.ui.tooling.preview.Preview
import com.debugyu.kongi.core.designsystem.component.DestructiveActionButton
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.feature.settings.impl.R

/**
 * A line on starting over, then the button that calls [onDelete] to delete all data. The button
 * ignores taps unless [enabled], and says the data is being deleted while [isDeleting].
 */
@Composable
internal fun DeleteAllDataSection(
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isDeleting: Boolean = false,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap),
    ) {
        Text(
            text = stringResource(R.string.settings_delete_all_data_description),
            color = AppTheme.colorScheme.onSurfaceVariant,
            style = AppTheme.typography.bodyMedium,
        )
        DestructiveActionButton(
            text = stringResource(
                if (isDeleting) R.string.settings_deleting else R.string.settings_delete_all_data,
            ),
            onClick = onDelete,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Preview(name = "Delete all data", showBackground = true)
@Composable
private fun DeleteAllDataSectionPreview() {
    AppTheme { DeleteAllDataSection(onDelete = {}) }
}
