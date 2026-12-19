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

package com.debugyu.kongi.feature.wearlicenses.impl.licenselist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.ListHeader
import androidx.wear.compose.material3.ListHeaderDefaults
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import androidx.wear.tooling.preview.devices.WearDevices
import com.debugyu.kongi.core.designsystemwear.theme.WearAppTheme
import com.debugyu.kongi.core.pixelart.SteppedCornerShape
import com.debugyu.kongi.feature.wearlicenses.impl.R
import com.debugyu.kongi.feature.wearlicenses.impl.component.LoadFailedMessage
import com.debugyu.kongi.feature.wearlicenses.impl.model.WearNoticeUi

private object WearLicenseListTokens {
    /** Two UI pixels between rows, so their stepped corners read as separate buttons. */
    val ItemSpacing = 4.dp

    /** Stepped corners on the font's two-pixel grid, as the today screen's habit buttons. */
    val NoticeShape = SteppedCornerShape(steps = 2, unit = 2.dp)

    const val NAME_MAX_LINES = 3
}

/** The watch's notices list, wired to its ViewModel. */
@Composable
internal fun WearLicenseListRoot(
    onOpenNotice: (String) -> Unit,
    viewModel: WearLicenseListViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    WearLicenseListScreen(
        state = state,
        onAction = { action ->
            when (action) {
                is WearLicenseListAction.OnNoticeClick -> onOpenNotice(action.id)
            }
        },
    )
}

/**
 * Every library and font the watch app is built with, a button each with its version; a tap
 * opens its license text.
 */
@Composable
internal fun WearLicenseListScreen(
    state: WearLicenseListState,
    onAction: (WearLicenseListAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val title = stringResource(R.string.wear_licenses_title)
    val screenModifier = modifier.semantics { paneTitle = title }
    when (state.content) {
        WearLicenseListContent.LOADING -> ScreenScaffold(modifier = screenModifier) {}
        WearLicenseListContent.READY -> NoticeList(title, state.notices, onAction, screenModifier)
        WearLicenseListContent.LOAD_FAILED -> LoadFailedMessage(modifier = screenModifier)
    }
}

/**
 * Items keep their size while they scroll past the curved edge, as on the today screen: a
 * fractional scale would blur the pixel font.
 */
@Composable
private fun NoticeList(
    title: String,
    notices: List<WearNoticeUi>,
    onAction: (WearLicenseListAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val columnState = rememberTransformingLazyColumnState()
    ScreenScaffold(scrollState = columnState, modifier = modifier) { contentPadding ->
        TransformingLazyColumn(
            state = columnState,
            contentPadding = contentPadding,
            verticalArrangement = Arrangement.spacedBy(WearLicenseListTokens.ItemSpacing),
        ) {
            item(key = "title") {
                ListHeader(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumVerticalContentPadding(
                            ListHeaderDefaults.minimumTopListContentPadding,
                        )
                        .semantics { heading() },
                ) {
                    Text(
                        text = title,
                        style = WearAppTheme.typography.titleSmall,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            items(notices, key = { it.id }) { notice ->
                NoticeButton(
                    notice = notice,
                    onClick = { onAction(WearLicenseListAction.OnNoticeClick(notice.id)) },
                    modifier = Modifier.minimumVerticalContentPadding(
                        ButtonDefaults.minimumVerticalListContentPadding,
                    ),
                )
            }
        }
    }
}

@Composable
private fun NoticeButton(notice: WearNoticeUi, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = WearLicenseListTokens.NoticeShape,
        colors = ButtonDefaults.filledTonalButtonColors(),
        secondaryLabel = notice.version?.let { version ->
            { Text(text = stringResource(R.string.wear_licenses_version, version)) }
        },
        label = {
            Text(
                text = notice.name,
                maxLines = WearLicenseListTokens.NAME_MAX_LINES,
                overflow = TextOverflow.Ellipsis,
            )
        },
    )
}

@Preview(device = WearDevices.LARGE_ROUND, showSystemUi = true)
@Composable
private fun WearLicenseListScreenPreview() {
    WearAppTheme {
        WearLicenseListScreen(
            state = WearLicenseListState(
                content = WearLicenseListContent.READY,
                notices = listOf(
                    WearNoticeUi("androidx.activity:activity", "Activity", "1.13.0"),
                    WearNoticeUi("quiple:galmuri", "Galmuri11", "2.40.4"),
                ),
            ),
            onAction = {},
        )
    }
}
