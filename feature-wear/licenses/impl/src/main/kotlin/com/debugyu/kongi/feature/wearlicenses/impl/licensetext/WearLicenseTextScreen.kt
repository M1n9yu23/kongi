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

package com.debugyu.kongi.feature.wearlicenses.impl.licensetext

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.TransformingLazyColumnScope
import androidx.wear.compose.foundation.lazy.itemsIndexed
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.ListHeader
import androidx.wear.compose.material3.ListHeaderDefaults
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import androidx.wear.tooling.preview.devices.WearDevices
import com.debugyu.kongi.core.designsystemwear.theme.WearAppTheme
import com.debugyu.kongi.feature.wearlicenses.impl.R
import com.debugyu.kongi.feature.wearlicenses.impl.component.LoadFailedMessage
import com.debugyu.kongi.feature.wearlicenses.impl.model.WearLicenseUi

private object WearLicenseTextTokens {
    /** Space between paragraphs, two UI pixels as between the list's buttons. */
    val ParagraphSpacing = 4.dp

    /**
     * The share of the screen's width kept clear on each side of the text, on top of the list's
     * own padding: lines stay whole across the middle two thirds of a round screen, where they
     * are read, instead of losing letters to the curve as soon as they leave the centre.
     */
    const val TEXT_SIDE_FRACTION = 0.1f
}

/** A notice's license text, wired to its ViewModel. Swiping the screen away goes back. */
@Composable
internal fun WearLicenseTextRoot(
    noticeId: String,
    viewModel: WearLicenseTextViewModel =
        hiltViewModel<WearLicenseTextViewModel, WearLicenseTextViewModel.Factory>(
            creationCallback = { factory -> factory.create(noticeId) },
        ),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    WearLicenseTextScreen(state = state)
}

/**
 * The name and version of a library or font, then each license it is released under: the
 * license's name and its full text, or where to read it when the app does not include the text.
 */
@Composable
internal fun WearLicenseTextScreen(state: WearLicenseTextState, modifier: Modifier = Modifier) {
    val title = state.name
    val screenModifier = modifier.semantics { paneTitle = title }
    when (state.content) {
        WearLicenseTextContent.LOADING -> ScreenScaffold(modifier = screenModifier) {}
        WearLicenseTextContent.READY -> LicenseText(state, screenModifier)
        WearLicenseTextContent.LOAD_FAILED -> LoadFailedMessage(modifier = screenModifier)
    }
}

/**
 * Paragraphs are items of their own, so a license of a few thousand words composes only the part
 * on screen.
 */
@Composable
private fun LicenseText(state: WearLicenseTextState, modifier: Modifier = Modifier) {
    val columnState = rememberTransformingLazyColumnState()
    val screenWidth =
        with(LocalDensity.current) { LocalWindowInfo.current.containerSize.width.toDp() }
    val textPadding = screenWidth * WearLicenseTextTokens.TEXT_SIDE_FRACTION
    ScreenScaffold(scrollState = columnState, modifier = modifier) { contentPadding ->
        TransformingLazyColumn(
            state = columnState,
            contentPadding = contentPadding,
            verticalArrangement = Arrangement.spacedBy(WearLicenseTextTokens.ParagraphSpacing),
        ) {
            item(key = "name") {
                ListHeader(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumVerticalContentPadding(
                            ListHeaderDefaults.minimumTopListContentPadding,
                        )
                        .semantics { heading() },
                ) {
                    Heading(state.name)
                }
            }
            state.version?.let { version ->
                item(key = "version") {
                    Text(
                        text = stringResource(R.string.wear_licenses_version, version),
                        style = WearAppTheme.typography.bodySmall,
                        color = WearAppTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            state.licenses.forEachIndexed { index, license ->
                licenseItems(index, license, textPadding)
            }
        }
    }
}

private fun TransformingLazyColumnScope.licenseItems(
    index: Int,
    license: WearLicenseUi,
    textPadding: Dp,
) {
    item(key = "license-$index") {
        ListHeader(modifier = Modifier.fillMaxWidth().semantics { heading() }) {
            Heading(license.name)
        }
    }
    if (license.paragraphs.isNotEmpty()) {
        itemsIndexed(
            license.paragraphs,
            key = { paragraphIndex, _ -> "license-$index-$paragraphIndex" },
        ) { _, paragraph ->
            Paragraph(paragraph, textPadding)
        }
    } else if (license.url != null) {
        item(key = "license-$index-url") {
            Paragraph(stringResource(R.string.wear_licenses_text_at, license.url), textPadding)
        }
    }
}

@Composable
private fun Heading(text: String) {
    Text(text = text, style = WearAppTheme.typography.titleSmall, textAlign = TextAlign.Center)
}

@Composable
private fun Paragraph(text: String, horizontalPadding: Dp) {
    Text(
        text = text,
        style = WearAppTheme.proseTextStyle,
        color = WearAppTheme.colorScheme.onSurface,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding),
    )
}

@Preview(device = WearDevices.LARGE_ROUND, showSystemUi = true)
@Composable
private fun WearLicenseTextScreenPreview() {
    WearAppTheme {
        WearLicenseTextScreen(
            state = WearLicenseTextState(
                content = WearLicenseTextContent.READY,
                name = "Activity",
                version = "1.13.0",
                licenses = listOf(
                    WearLicenseUi(
                        name = "Apache License 2.0",
                        paragraphs = listOf("Apache License", "Version 2.0, January 2004"),
                        url = "https://www.apache.org/licenses/LICENSE-2.0",
                    ),
                ),
            ),
        )
    }
}
