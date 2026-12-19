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

package com.debugyu.kongi.feature.licenses.impl.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.debugyu.kongi.core.designsystem.component.PixelIcon
import com.debugyu.kongi.core.designsystem.component.PixelPanel
import com.debugyu.kongi.core.designsystem.component.PressableSurface
import com.debugyu.kongi.core.designsystem.icon.AppIcons
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.feature.licenses.impl.R
import com.debugyu.kongi.feature.licenses.impl.model.LicenseUi
import com.debugyu.kongi.feature.licenses.impl.model.OpenSourceNoticeUi

/**
 * One library or font: a pressable panel with its name, version and license names, and, while
 * [expanded], each license's full text under the panel in the system font. A plus or minus at
 * the end of the panel tells whether the text is open.
 *
 * The panel is one item for screen readers, with "Show license" or "Hide license" as what a tap
 * does; the license text is read separately, so the panel stays short to hear.
 */
@Composable
internal fun OpenSourceNoticeItem(
    notice: OpenSourceNoticeUi,
    expanded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = AppTheme.spacing
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing.itemGap),
    ) {
        PressableSurface(
            onClick = onClick,
            clickLabel = stringResource(
                if (expanded) R.string.licenses_hide else R.string.licenses_show,
            ),
        ) {
            PixelPanel(modifier = Modifier.fillMaxWidth()) {
                NoticeSummary(notice = notice, expanded = expanded)
            }
        }
        if (expanded) {
            Column(
                modifier = Modifier.padding(horizontal = spacing.itemGap),
                verticalArrangement = Arrangement.spacedBy(spacing.itemGap),
            ) {
                notice.licenses.forEach { license ->
                    LicenseText(license = license, showName = notice.licenses.size > 1)
                }
            }
        }
    }
}

@Composable
private fun NoticeSummary(notice: OpenSourceNoticeUi, expanded: Boolean) {
    val scheme = AppTheme.colorScheme
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap),
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.uiPixel),
        ) {
            Text(
                text = notice.name,
                color = scheme.onSurface,
                style = AppTheme.typography.bodyLarge,
            )
            notice.version?.let { version ->
                Text(
                    text = stringResource(R.string.licenses_version, version),
                    color = scheme.onSurfaceVariant,
                    style = AppTheme.typography.bodyMedium,
                )
            }
            Text(
                text = notice.licenses.joinToString { it.name },
                color = scheme.onSurfaceVariant,
                style = AppTheme.typography.bodyMedium,
            )
        }
        PixelIcon(
            icon = if (expanded) AppIcons.Remove else AppIcons.Add,
            contentDescription = null,
        )
    }
}

@Composable
private fun LicenseText(license: LicenseUi, showName: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap)) {
        if (showName) {
            Text(
                text = license.name,
                color = AppTheme.colorScheme.onSurface,
                style = AppTheme.typography.titleSmall,
                modifier = Modifier.semantics { heading() },
            )
        }
        val text =
            license.text ?: license.url?.let { stringResource(R.string.licenses_text_at, it) }
        if (text != null) {
            Text(
                text = text,
                color = AppTheme.colorScheme.onSurface,
                style = AppTheme.proseTextStyle,
            )
        }
    }
}
