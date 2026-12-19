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
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.debugyu.kongi.core.datalayer.ConnectedWatch
import com.debugyu.kongi.core.designsystem.component.PixelPanel
import com.debugyu.kongi.core.designsystem.component.SecondaryActionButton
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.feature.settings.impl.R
import com.debugyu.kongi.feature.settings.impl.WatchStatus

/**
 * The watch under its heading: a panel saying whether a watch is in touch and, for each one,
 * whether it has the app. A watch without the app gets a button that calls [onInstall] with its
 * id; the buttons ignore taps while [isInstalling].
 */
@Composable
internal fun WatchSection(
    status: WatchStatus,
    onInstall: (watchId: String) -> Unit,
    modifier: Modifier = Modifier,
    isInstalling: Boolean = false,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap),
    ) {
        Text(
            text = stringResource(R.string.settings_watch),
            color = AppTheme.colorScheme.onSurface,
            style = AppTheme.typography.titleMedium,
            modifier = Modifier.semantics { heading() },
        )
        when (status) {
            WatchStatus.Checking -> WatchNote(
                title = stringResource(R.string.settings_watch_checking),
            )

            WatchStatus.NoWatch -> WatchNote(
                title = stringResource(R.string.settings_watch_none),
                description = stringResource(R.string.settings_watch_none_description),
            )

            WatchStatus.CheckFailed -> WatchNote(
                title = stringResource(R.string.settings_watch_check_failed),
                description = stringResource(R.string.settings_watch_check_failed_description),
            )

            is WatchStatus.Connected -> status.watches.forEach { watch ->
                WatchPanel(
                    name = watch.name,
                    hasApp = watch.hasApp,
                    onInstall = { onInstall(watch.id) },
                    isInstalling = isInstalling,
                )
            }
        }
    }
}

/** A panel with [title] and, under it, [description]. */
@Composable
private fun WatchNote(title: String, description: String? = null) {
    PixelPanel(modifier = Modifier.fillMaxWidth()) {
        WatchText(title = title, description = description)
    }
}

/**
 * One watch: its name, whether it has the app and, if it does not, the install button. It takes
 * the watch's fields rather than [ConnectedWatch], which comes from a module the Compose compiler
 * does not see and so would count as unstable.
 */
@Composable
private fun WatchPanel(
    name: String,
    hasApp: Boolean,
    onInstall: () -> Unit,
    isInstalling: Boolean,
) {
    PixelPanel(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap)) {
            WatchText(
                title = name,
                description = stringResource(
                    if (hasApp) {
                        R.string.settings_watch_has_app
                    } else {
                        R.string.settings_watch_no_app
                    },
                ),
            )
            if (!hasApp) {
                SecondaryActionButton(
                    text = stringResource(R.string.settings_watch_install),
                    onClick = onInstall,
                    enabled = !isInstalling,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun WatchText(title: String, description: String?) {
    val scheme = AppTheme.colorScheme
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.uiPixel),
    ) {
        Text(text = title, color = scheme.onSurface, style = AppTheme.typography.bodyLarge)
        if (description != null) {
            Text(
                text = description,
                color = scheme.onSurfaceVariant,
                style = AppTheme.typography.bodyMedium,
            )
        }
    }
}

@Preview(name = "Watch section", showBackground = true)
@Composable
private fun WatchSectionPreview() {
    AppTheme {
        Column(verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.sectionGap)) {
            WatchSection(status = WatchStatus.NoWatch, onInstall = {})
            WatchSection(
                status = WatchStatus.Connected(
                    listOf(
                        ConnectedWatch(id = "a", name = "Galaxy Watch8", hasApp = true),
                        ConnectedWatch(id = "b", name = "Pixel Watch 3", hasApp = false),
                    ),
                ),
                onInstall = {},
            )
        }
    }
}
