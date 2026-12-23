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

package com.debugyu.kongi.feature.licenses.impl

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.debugyu.kongi.core.designsystem.component.PixelEmptyState
import com.debugyu.kongi.core.designsystem.component.PixelIconButton
import com.debugyu.kongi.core.designsystem.component.PixelTopBar
import com.debugyu.kongi.core.designsystem.component.ScreenLoading
import com.debugyu.kongi.core.designsystem.component.SecondaryActionButton
import com.debugyu.kongi.core.designsystem.icon.AppIcons
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.feature.licenses.impl.component.OpenSourceNoticeItem
import com.debugyu.kongi.feature.licenses.impl.model.LicenseUi
import com.debugyu.kongi.feature.licenses.impl.model.OpenSourceNoticeUi

/** The open source notices. Calls [onBack] to leave. */
@Composable
internal fun LicensesRoot(onBack: () -> Unit, viewModel: LicensesViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    Surface(modifier = Modifier.fillMaxSize(), color = AppTheme.colorScheme.background) {
        LicensesScreen(
            state = state,
            onAction = { action ->
                when (action) {
                    LicensesAction.OnBackClick -> onBack()
                    is LicensesAction.OnNoticeClick -> viewModel.onAction(action)
                }
            },
        )
    }
}

/**
 * A top bar with back, a short paragraph, then one item per library and font, sorted by name.
 * Tapping an item opens its license text under it and closes the one open before. While the list
 * loads the screen below the bar stays empty; when it cannot be read the screen says so and offers
 * a way back.
 */
@Composable
internal fun LicensesScreen(
    state: LicensesState,
    onAction: (LicensesAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val title = stringResource(R.string.licenses_title)
    Column(modifier = modifier.fillMaxSize().semantics { paneTitle = title }) {
        PixelTopBar(
            title = title,
            navigationIcon = {
                PixelIconButton(
                    icon = AppIcons.Back,
                    contentDescription = stringResource(R.string.licenses_back),
                    onClick = { onAction(LicensesAction.OnBackClick) },
                )
            },
        )
        when (state.content) {
            LicensesContent.LOADING -> ScreenLoading()

            LicensesContent.READY -> NoticeList(state, onAction)

            LicensesContent.LOAD_FAILED -> PixelEmptyState(
                title = stringResource(R.string.licenses_load_failed_title),
                message = stringResource(R.string.licenses_load_failed_message),
                modifier = Modifier.fillMaxSize(),
                action = {
                    SecondaryActionButton(
                        text = stringResource(R.string.licenses_go_back),
                        onClick = { onAction(LicensesAction.OnBackClick) },
                    )
                },
            )
        }
    }
}

@Composable
private fun NoticeList(state: LicensesState, onAction: (LicensesAction) -> Unit) {
    val spacing = AppTheme.spacing
    val insets = WindowInsets.safeDrawing
        .only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)
        .asPaddingValues()
    val direction = LocalLayoutDirection.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = insets.calculateStartPadding(direction) + spacing.screenMargin,
            end = insets.calculateEndPadding(direction) + spacing.screenMargin,
            top = spacing.sectionGap,
            bottom = insets.calculateBottomPadding() + spacing.sectionGap,
        ),
        verticalArrangement = Arrangement.spacedBy(spacing.itemGap),
    ) {
        item(key = INTRO_KEY) {
            Text(
                text = stringResource(R.string.licenses_intro),
                color = AppTheme.colorScheme.onSurface,
                style = AppTheme.proseTextStyle,
            )
        }
        items(items = state.notices, key = { it.id }) { notice ->
            OpenSourceNoticeItem(
                notice = notice,
                expanded = notice.id == state.expandedId,
                onClick = { onAction(LicensesAction.OnNoticeClick(notice.id)) },
            )
        }
    }
}

/** Not a notice id: those are Maven coordinates or a font's owner and name, which hold a colon. */
private const val INTRO_KEY = "intro"

@Composable
private fun LicensesScreenPreview(state: LicensesState) {
    AppTheme { LicensesScreen(state = state, onAction = {}) }
}

private val PreviewNotices = listOf(
    OpenSourceNoticeUi(
        id = "androidx.activity:activity",
        name = "Activity",
        version = "1.13.0",
        licenses = listOf(
            LicenseUi(
                name = "Apache License 2.0",
                text = "Apache License\nVersion 2.0, January 2004\nhttp://www.apache.org/licenses/",
                url = "https://www.apache.org/licenses/LICENSE-2.0",
            ),
        ),
    ),
    OpenSourceNoticeUi(
        id = "quiple:galmuri",
        name = "Galmuri11",
        version = "2.40.4",
        licenses = listOf(
            LicenseUi(
                name = "SIL Open Font License 1.1",
                text = null,
                url = "https://openfontlicense.org",
            ),
        ),
    ),
)

@Preview(name = "Ready", showBackground = true)
@Composable
private fun ReadyPreview() = LicensesScreenPreview(
    LicensesState(
        content = LicensesContent.READY,
        notices = PreviewNotices,
        expandedId = "androidx.activity:activity",
    ),
)

@Preview(name = "Load failed", showBackground = true)
@Composable
private fun LoadFailedPreview() = LicensesScreenPreview(
    LicensesState(content = LicensesContent.LOAD_FAILED),
)
