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

package com.debugyu.kongi.feature.postcardalbum.impl

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.debugyu.kongi.core.designsystem.component.PixelEmptyState
import com.debugyu.kongi.core.designsystem.component.PixelIconButton
import com.debugyu.kongi.core.designsystem.component.PixelTopBar
import com.debugyu.kongi.core.designsystem.component.ScreenLoading
import com.debugyu.kongi.core.designsystem.icon.AppIcons
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.domain.postcard.model.PostcardPlace
import com.debugyu.kongi.domain.postcard.model.Season
import com.debugyu.kongi.feature.postcardalbum.impl.component.AlbumMonthHeader
import com.debugyu.kongi.feature.postcardalbum.impl.component.AlbumPostcard
import com.debugyu.kongi.feature.postcardalbum.impl.component.rememberAlbumPostcardSize
import com.debugyu.kongi.feature.postcardalbum.impl.model.AlbumMonthUi
import com.debugyu.kongi.feature.postcardalbum.impl.model.AlbumPostcardUi
import java.time.LocalDate
import java.time.YearMonth

/** The album. Calls [onPostcardClick] with the first day of the postcard to open. */
@Composable
internal fun PostcardAlbumRoot(
    onPostcardClick: (LocalDate) -> Unit,
    onBack: () -> Unit,
    viewModel: PostcardAlbumViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    Surface(modifier = Modifier.fillMaxSize(), color = AppTheme.colorScheme.background) {
        PostcardAlbumScreen(
            state = state,
            onAction = { action ->
                when (action) {
                    is PostcardAlbumAction.OnPostcardClick -> onPostcardClick(action.firstDay)
                    PostcardAlbumAction.OnBackClick -> onBack()
                }
            },
        )
    }
}

/**
 * The fronts of all postcards under the month they are from, as many to a row as fit, below a bar
 * that counts them. Without any it says when the first one comes.
 */
@Composable
internal fun PostcardAlbumScreen(
    state: PostcardAlbumState,
    onAction: (PostcardAlbumAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val title = stringResource(R.string.postcard_album_title)
    Column(modifier = modifier.fillMaxSize().semantics { paneTitle = title }) {
        PixelTopBar(
            title = title,
            navigationIcon = {
                PixelIconButton(
                    icon = AppIcons.Back,
                    contentDescription = stringResource(R.string.postcard_album_back),
                    onClick = { onAction(PostcardAlbumAction.OnBackClick) },
                )
            },
            actions = { if (state.count > 0) Count(state.count) },
        )
        when (state.content) {
            PostcardAlbumContent.LOADING -> ScreenLoading()

            PostcardAlbumContent.READY -> Months(state, onAction, Modifier.weight(1f))

            PostcardAlbumContent.EMPTY -> Message(
                title = stringResource(R.string.postcard_album_empty_title),
                message = stringResource(R.string.postcard_album_empty_message),
                modifier = Modifier.weight(1f),
            )

            PostcardAlbumContent.LOAD_FAILED -> Message(
                title = stringResource(R.string.postcard_album_load_failed_title),
                message = stringResource(R.string.postcard_album_load_failed_message),
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun Count(count: Int) = Text(
    text = pluralStringResource(R.plurals.postcard_album_count, count, count),
    color = AppTheme.colorScheme.onSurfaceVariant,
    style = AppTheme.typography.bodyLarge,
    modifier = Modifier.padding(end = AlbumScreenTokens.CountEndPadding),
)

@Composable
private fun Message(title: String, message: String, modifier: Modifier = Modifier) =
    PixelEmptyState(
        title = title,
        message = message,
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(
                    WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal,
                ),
            )
            .verticalScroll(rememberScrollState()),
    )

@Composable
private fun Months(
    state: PostcardAlbumState,
    onAction: (PostcardAlbumAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = AppTheme.spacing
    val size = rememberAlbumPostcardSize()
    val labelWidth = with(LocalDensity.current) { AlbumScreenTokens.LabelWidth.toDp() }
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = maxOf(size.width, labelWidth)),
        modifier = modifier,
        contentPadding = WindowInsets.safeDrawing
            .only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)
            .add(
                WindowInsets(
                    left = spacing.screenMargin,
                    right = spacing.screenMargin,
                    bottom = spacing.sectionGap,
                ),
            )
            .asPaddingValues(),
        horizontalArrangement = Arrangement.spacedBy(spacing.itemGap),
        verticalArrangement = Arrangement.spacedBy(spacing.itemGap),
    ) {
        state.months.forEachIndexed { index, (month, postcards) ->
            item(
                key = month.toString(),
                span = { GridItemSpan(maxLineSpan) },
                contentType = ContentType.Month,
            ) {
                AlbumMonthHeader(
                    month = month,
                    withYear = month.year != state.today.year,
                    // The first one is right under the line of the top bar.
                    hasLine = index > 0,
                )
            }
            items(
                items = postcards,
                key = { it.firstDay.toEpochDay() },
                contentType = { ContentType.Postcard },
            ) { postcard ->
                AlbumPostcard(
                    postcard = postcard,
                    size = size,
                    onClick = { onAction(PostcardAlbumAction.OnPostcardClick(postcard.firstDay)) },
                )
            }
        }
    }
}

private enum class ContentType { Month, Postcard }

private object AlbumScreenTokens {
    /** With the padding of the top bar, puts the number at the screen margin. */
    val CountEndPadding = 12.dp

    /** Room for the longest single word under a postcard. Wider than a postcard in large fonts. */
    val LabelWidth = 60.sp
}

@Preview(showBackground = true)
@Composable
private fun PostcardAlbumScreenPreview() {
    AppTheme {
        PostcardAlbumScreen(
            state = PostcardAlbumState(
                today = LocalDate.of(2026, 12, 21),
                content = PostcardAlbumContent.READY,
                months = listOf(
                    AlbumMonthUi(
                        month = YearMonth.of(2026, 12),
                        postcards = listOf(
                            AlbumPostcardUi(
                                firstDay = LocalDate.of(2026, 12, 14),
                                place = PostcardPlace.SnowyVillage,
                                season = Season.Winter,
                                stage = KongiStage.Little,
                                isUnread = false,
                            ),
                        ),
                    ),
                ),
            ),
            onAction = {},
        )
    }
}
