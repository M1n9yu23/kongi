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

package com.debugyu.kongi.feature.postcard.impl

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.debugyu.kongi.core.designsystem.component.PixelEmptyState
import com.debugyu.kongi.core.designsystem.component.PixelIconButton
import com.debugyu.kongi.core.designsystem.component.PixelSnackbarHost
import com.debugyu.kongi.core.designsystem.component.PrimaryActionButton
import com.debugyu.kongi.core.designsystem.component.ScreenLoading
import com.debugyu.kongi.core.designsystem.component.SecondaryActionButton
import com.debugyu.kongi.core.designsystem.icon.AppIcons
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.core.pictures.sharePicture
import com.debugyu.kongi.core.presentation.DeviceConfiguration
import com.debugyu.kongi.core.presentation.currentDeviceConfiguration
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.domain.postcard.model.PostcardPlace
import com.debugyu.kongi.domain.postcard.model.Season
import com.debugyu.kongi.feature.postcard.impl.component.EqualWidthButtons
import com.debugyu.kongi.feature.postcard.impl.component.PostcardCard
import com.debugyu.kongi.feature.postcard.impl.component.PostcardGiftNote
import com.debugyu.kongi.feature.postcard.impl.component.PostcardHeading
import com.debugyu.kongi.feature.postcard.impl.model.KeptHabitUi
import com.debugyu.kongi.feature.postcard.impl.model.PostcardGiftUi
import com.debugyu.kongi.feature.postcard.impl.model.PostcardUi
import com.debugyu.kongi.ui.postcard.nameRes
import kotlinx.coroutines.launch
import java.time.LocalDate
import com.debugyu.kongi.ui.pet.R as PetR

/**
 * The postcards that have not been read or, with [firstEpochDay], all of them, starting at the one
 * about the week from that day on. Says in a snackbar how keeping or sending a picture went, and
 * calls [onClose] to leave.
 */
@Composable
internal fun PostcardRoot(
    firstEpochDay: Long?,
    onClose: () -> Unit,
    viewModel: PostcardViewModel =
        hiltViewModel<PostcardViewModel, PostcardViewModel.Factory>(
            creationCallback = { factory -> factory.create(firstEpochDay) },
        ),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val resources = LocalResources.current
    val pickFile = rememberWallpaperFilePicker(
        onPick = { firstDay, uri ->
            viewModel.onAction(PostcardAction.OnWallpaperFilePicked(firstDay, uri))
        },
        // Fails, and says so.
        onUnavailable = { viewModel.onAction(PostcardAction.OnWallpaperClick(it)) },
    )

    state.userMessage?.let { message ->
        LaunchedEffect(message) {
            snackbarHostState.showSnackbar(message.resolve(context))
            viewModel.onAction(PostcardAction.OnMessageShown)
        }
    }
    state.outgoing?.let { picture ->
        LaunchedEffect(picture) {
            val place = resources.getString(picture.place.nameRes)
            context.sharePicture(
                uri = picture.uri,
                title = resources.getString(R.string.postcard_title_kept, place),
            )
            viewModel.onAction(PostcardAction.OnSendSheetShown)
        }
    }

    Scaffold(
        snackbarHost = {
            PixelSnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.windowInsetsPadding(
                    WindowInsets.safeDrawing.only(
                        WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal,
                    ),
                ),
            )
        },
        containerColor = AppTheme.colorScheme.background,
        // The screen keeps clear of the bars itself.
        contentWindowInsets = WindowInsets(),
    ) { innerPadding ->
        PostcardScreen(
            state = state,
            onAction = { action ->
                when {
                    action == PostcardAction.OnCloseClick -> onClose()

                    action is PostcardAction.OnWallpaperClick && !viewModel.canSaveToGallery ->
                        pickFile(action.firstDay)

                    else -> viewModel.onAction(action)
                }
            },
            modifier = Modifier.padding(innerPadding),
        )
    }
}

/**
 * One postcard at a time: whose it is and from which week, the card itself, what came with it and
 * the buttons that turn it over, keep its picture as a wallpaper and send it. Several are swiped
 * through, or stepped through with the buttons at the top, and each is reported as shown once it has
 * come to rest.
 *
 * A phone on its side has the card on the left and the rest beside it. Everything scrolls where it
 * does not fit. With nothing to read the screen says so and offers a way back.
 */
@Composable
internal fun PostcardScreen(
    state: PostcardState,
    onAction: (PostcardAction) -> Unit,
    modifier: Modifier = Modifier,
    configuration: DeviceConfiguration = currentDeviceConfiguration(),
) {
    val title = stringResource(R.string.postcard_screen)
    Box(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .semantics { paneTitle = title },
    ) {
        when (state.content) {
            PostcardContent.LOADING -> ScreenLoading()

            PostcardContent.READY -> Postcards(state, onAction, configuration)

            PostcardContent.EMPTY -> NoPostcards(
                title = stringResource(R.string.postcard_empty_title),
                message = stringResource(R.string.postcard_empty_message),
                onClose = { onAction(PostcardAction.OnCloseClick) },
            )

            PostcardContent.LOAD_FAILED -> NoPostcards(
                title = stringResource(R.string.postcard_load_failed_title),
                message = stringResource(R.string.postcard_load_failed_message),
                onClose = { onAction(PostcardAction.OnCloseClick) },
            )
        }
    }
}

@Composable
private fun NoPostcards(title: String, message: String, onClose: () -> Unit) {
    PixelEmptyState(
        title = title,
        message = message,
        modifier = Modifier.fillMaxSize(),
        action = {
            SecondaryActionButton(
                text = stringResource(R.string.postcard_go_back),
                onClick = onClose,
            )
        },
    )
}

@Composable
private fun Postcards(
    state: PostcardState,
    onAction: (PostcardAction) -> Unit,
    configuration: DeviceConfiguration,
) {
    val postcards = state.postcards
    val pagerState = rememberPagerState(
        initialPage = postcards.indexOfFirst { it.firstDay == state.openedAt }.coerceAtLeast(0),
    ) { postcards.size }
    val currentPostcards by rememberUpdatedState(postcards)
    val currentOnAction by rememberUpdatedState(onAction)
    LaunchedEffect(pagerState) {
        snapshotFlow { currentPostcards.getOrNull(pagerState.settledPage)?.firstDay }
            .collect { day -> day?.let { currentOnAction(PostcardAction.OnPostcardShown(it)) } }
    }
    val name = state.kongiName ?: stringResource(PetR.string.pet_kongi_default_name)
    if (configuration == DeviceConfiguration.MOBILE_LANDSCAPE) {
        SideBySide(state, name, onAction, pagerState)
    } else {
        Stacked(
            state = state,
            name = name,
            onAction = onAction,
            pagerState = pagerState,
            artPixelSize = if (configuration == DeviceConfiguration.MOBILE_PORTRAIT) {
                ScreenTokens.ArtPixelSize
            } else {
                ScreenTokens.LargeArtPixelSize
            },
        )
    }
}

@Composable
private fun Stacked(
    state: PostcardState,
    name: String,
    onAction: (PostcardAction) -> Unit,
    pagerState: PagerState,
    artPixelSize: Dp,
) {
    val margin = AppTheme.spacing.screenMargin
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = ScreenTokens.ButtonEdge)) {
            CloseButton(onAction)
            Spacer(modifier = Modifier.weight(1f))
            Position(pagerState)
        }
        HorizontalPager(state = pagerState, modifier = Modifier.weight(1f)) { page ->
            val postcard = state.postcards.getOrNull(page) ?: return@HorizontalPager
            BoxWithConstraints {
                val cardHeight = maxHeight *
                    if (postcard.gift == null) {
                        ScreenTokens.CARD_SHARE
                    } else {
                        ScreenTokens.CARD_SHARE_WITH_GIFT
                    }
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = margin)
                        .padding(bottom = margin),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(margin),
                ) {
                    PostcardHeading(postcard, name, state.today, state.isArrival)
                    Card(postcard, state, name, onAction, artPixelSize, cardHeight)
                    postcard.gift?.let {
                        PostcardGiftNote(it, postcard.place, Modifier.widthIn(max = ControlWidth))
                    }
                }
            }
        }
        Buttons(
            state = state,
            postcard = state.postcards.getOrNull(pagerState.currentPage),
            onAction = onAction,
            modifier = Modifier
                .padding(horizontal = margin, vertical = AppTheme.spacing.itemGap)
                .widthIn(max = ControlWidth)
                .fillMaxWidth(),
        )
    }
}

@Composable
private fun SideBySide(
    state: PostcardState,
    name: String,
    onAction: (PostcardAction) -> Unit,
    pagerState: PagerState,
) {
    val margin = AppTheme.spacing.screenMargin
    val shown = state.postcards.getOrNull(pagerState.currentPage)
    Row {
        CloseButton(onAction, Modifier.padding(start = ScreenTokens.ButtonEdge))
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f).fillMaxHeight(),
        ) { page ->
            val postcard = state.postcards.getOrNull(page) ?: return@HorizontalPager
            BoxWithConstraints {
                val viewport = maxHeight
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .heightIn(min = viewport)
                        .padding(vertical = AppTheme.spacing.itemGap),
                    verticalArrangement = Arrangement.Center,
                ) {
                    Card(
                        postcard = postcard,
                        state = state,
                        name = name,
                        onAction = onAction,
                        artPixelSize = ScreenTokens.ArtPixelSize,
                        maxHeight = viewport - AppTheme.spacing.itemGap * 2,
                    )
                }
            }
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = margin, vertical = AppTheme.spacing.itemGap),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(margin, Alignment.CenterVertically),
        ) {
            Position(pagerState)
            if (shown != null) {
                PostcardHeading(shown, name, state.today, state.isArrival)
                shown.gift?.let {
                    PostcardGiftNote(it, shown.place, Modifier.widthIn(max = ControlWidth))
                }
            }
            Buttons(
                state = state,
                postcard = shown,
                onAction = onAction,
                modifier = Modifier.widthIn(max = ControlWidth).fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun Card(
    postcard: PostcardUi,
    state: PostcardState,
    name: String,
    onAction: (PostcardAction) -> Unit,
    artPixelSize: Dp,
    maxHeight: Dp,
) {
    PostcardCard(
        postcard = postcard,
        kongiName = name,
        isTurnedOver = state.turnedOver == postcard.firstDay,
        onTurn = { onAction(PostcardAction.OnTurnClick(postcard.firstDay)) },
        artPixelSize = artPixelSize,
        maxHeight = maxHeight,
    )
}

@Composable
private fun CloseButton(onAction: (PostcardAction) -> Unit, modifier: Modifier = Modifier) {
    PixelIconButton(
        icon = AppIcons.Close,
        contentDescription = stringResource(R.string.postcard_close),
        onClick = { onAction(PostcardAction.OnCloseClick) },
        modifier = modifier,
    )
}

/**
 * What can be done with [postcard], and under it, for one that just arrived, where to find it again.
 * The two buttons for its picture stand side by side where their names fit. Takes no room without a
 * postcard.
 */
@Composable
private fun Buttons(
    state: PostcardState,
    postcard: PostcardUi?,
    onAction: (PostcardAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (postcard == null) return
    val gap = AppTheme.spacing.itemGap
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(gap),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        TurnButton(state, postcard, onAction, Modifier.fillMaxWidth())
        EqualWidthButtons(gap = gap) {
            SecondaryActionButton(
                text = stringResource(R.string.postcard_wallpaper),
                onClick = { onAction(PostcardAction.OnWallpaperClick(postcard.firstDay)) },
                modifier = Modifier.testTag(PostcardScreenTags.BTN_WALLPAPER),
                icon = AppIcons.Picture,
            )
            SecondaryActionButton(
                text = stringResource(R.string.postcard_send),
                onClick = { onAction(PostcardAction.OnSendClick(postcard.firstDay)) },
                modifier = Modifier.testTag(PostcardScreenTags.BTN_SEND),
                icon = AppIcons.Share,
            )
        }
        if (state.isArrival) {
            Text(
                text = stringResource(R.string.postcard_in_album),
                color = AppTheme.colorScheme.onSurfaceVariant,
                style = AppTheme.typography.labelMedium,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** Turns [postcard] over, and says which side that brings up. */
@Composable
private fun TurnButton(
    state: PostcardState,
    postcard: PostcardUi,
    onAction: (PostcardAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val turn = { onAction(PostcardAction.OnTurnClick(postcard.firstDay)) }
    val tagged = modifier.testTag(PostcardScreenTags.BTN_TURN)
    if (state.turnedOver == postcard.firstDay) {
        SecondaryActionButton(stringResource(R.string.postcard_turn_back), turn, tagged)
    } else {
        PrimaryActionButton(stringResource(R.string.postcard_turn_over), turn, tagged)
    }
}

/** Which of several postcards is shown, between the buttons to the ones beside it. */
@Composable
private fun Position(pagerState: PagerState) {
    val count = pagerState.pageCount
    if (count < 2) return
    val scope = rememberCoroutineScope()
    // The page being moved to, so that quick taps count one by one.
    val target = pagerState.targetPage
    val position = pagerState.currentPage + 1
    val description = stringResource(R.string.postcard_position_description, position, count)
    Row(verticalAlignment = Alignment.CenterVertically) {
        PixelIconButton(
            icon = AppIcons.ChevronLeft,
            contentDescription = stringResource(R.string.postcard_previous),
            onClick = { scope.launch { pagerState.animateScrollToPage(target - 1) } },
            enabled = target > 0,
        )
        Text(
            text = stringResource(R.string.postcard_position, position, count),
            color = AppTheme.colorScheme.onSurfaceVariant,
            style = AppTheme.typography.bodyLarge,
            modifier = Modifier.clearAndSetSemantics {
                contentDescription = description
                liveRegion = LiveRegionMode.Polite
            },
        )
        PixelIconButton(
            icon = AppIcons.ChevronRight,
            contentDescription = stringResource(R.string.postcard_next),
            onClick = { scope.launch { pagerState.animateScrollToPage(target + 1) } },
            enabled = target < count - 1,
        )
    }
}

/** Tags tests find the screen's controls by. */
internal object PostcardScreenTags {
    const val BTN_TURN = "btn_postcard_turn"
    const val BTN_WALLPAPER = "btn_postcard_wallpaper"
    const val BTN_SEND = "btn_postcard_send"
}

/** As wide as a card on a phone of the usual size. */
private val ControlWidth = 344.dp

private object ScreenTokens {
    /** The buttons carry most of the screen margin inside their own touch targets. */
    val ButtonEdge = 4.dp

    /** Ten device pixels on a phone of the usual density. */
    val ArtPixelSize = 4.dp
    val LargeArtPixelSize = 6.dp

    /** How much of the height between the buttons a card takes at most, leaving room for its heading. */
    const val CARD_SHARE = 0.75f

    /** With a present, which is told about under the card. */
    const val CARD_SHARE_WITH_GIFT = 0.66f
}

@Composable
private fun PostcardScreenPreview(state: PostcardState) {
    AppTheme { PostcardScreen(state = state, onAction = {}) }
}

private val PreviewState = PostcardState(
    today = LocalDate.of(2026, 12, 21),
    content = PostcardContent.READY,
    kongiName = "콩이",
    postcards = listOf(
        PostcardUi(
            firstDay = LocalDate.of(2026, 12, 14),
            lastDay = LocalDate.of(2026, 12, 20),
            place = PostcardPlace.SnowyVillage,
            season = Season.Winter,
            stage = KongiStage.Little,
            habits = listOf(
                KeptHabitUi("책 읽기", HabitIcon.BOOK, 5),
                KeptHabitUi("스트레칭", HabitIcon.STRETCH, 4),
            ),
            gift = PostcardGiftUi.Backdrop,
        ),
    ),
)

@Preview(name = "Front", showBackground = true)
@Composable
private fun FrontPreview() = PostcardScreenPreview(PreviewState)

@Preview(name = "Back", showBackground = true)
@Composable
private fun BackPreview() =
    PostcardScreenPreview(PreviewState.copy(turnedOver = PreviewState.postcards.first().firstDay))

@Preview(name = "Nothing to read", showBackground = true)
@Composable
private fun EmptyPreview() =
    PostcardScreenPreview(PreviewState.copy(content = PostcardContent.EMPTY))
