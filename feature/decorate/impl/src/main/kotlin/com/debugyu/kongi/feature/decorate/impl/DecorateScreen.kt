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

package com.debugyu.kongi.feature.decorate.impl

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.debugyu.kongi.core.designsystem.component.ConfirmDialog
import com.debugyu.kongi.core.designsystem.component.PixelEmptyState
import com.debugyu.kongi.core.designsystem.component.PixelSnackbarHost
import com.debugyu.kongi.core.designsystem.component.PrimaryActionButton
import com.debugyu.kongi.core.designsystem.component.ScreenLoading
import com.debugyu.kongi.core.designsystem.component.StatusBarIcons
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.core.pixelart.withoutSpareRows
import com.debugyu.kongi.core.presentation.DeviceConfiguration
import com.debugyu.kongi.core.presentation.currentDeviceConfiguration
import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.house.model.Furniture
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.feature.decorate.impl.component.ArrangeableCabin
import com.debugyu.kongi.feature.decorate.impl.component.DecorateHeader
import com.debugyu.kongi.feature.decorate.impl.component.FurnitureTile
import com.debugyu.kongi.feature.decorate.impl.model.FurnitureStatus
import com.debugyu.kongi.feature.decorate.impl.model.FurnitureUi
import com.debugyu.kongi.feature.decorate.impl.model.nameRes
import com.debugyu.kongi.ui.house.cabinSceneHeight

/**
 * The screen that arranges Kongi's house. Shows failures in a snackbar, plays the confirm haptic
 * each time something is brought home, and calls [onDone] to close. There is nothing left to save by
 * then, so going back does the same.
 */
@Composable
internal fun DecorateRoot(onDone: () -> Unit, viewModel: DecorateViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    state.userMessage?.let { message ->
        LaunchedEffect(message) {
            snackbarHostState.showSnackbar(message.resolve(context))
            viewModel.onAction(DecorateAction.OnMessageShown)
        }
    }
    PurchaseHaptic(purchases = state.purchases)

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
        // The screen lays itself out under the bars: the room reaches the top edge and the list
        // scrolls behind the navigation bar.
        contentWindowInsets = WindowInsets(),
    ) { innerPadding ->
        DecorateScreen(
            state = state,
            onAction = remember(viewModel, onDone) {
                { action ->
                    when (action) {
                        DecorateAction.OnDoneClick -> onDone()
                        else -> viewModel.onAction(action)
                    }
                }
            },
            modifier = Modifier.padding(innerPadding),
        )
    }
}

/** Plays the confirm haptic when [purchases] goes up, but not when the screen first shows. */
@Composable
private fun PurchaseHaptic(purchases: Int) {
    val haptics = LocalHapticFeedback.current
    val playedFor = remember { mutableIntStateOf(purchases) }
    LaunchedEffect(purchases) {
        if (purchases > playedFor.intValue) {
            haptics.performHapticFeedback(HapticFeedbackType.Confirm)
        }
        playedFor.intValue = purchases
    }
}

/**
 * Kongi's room, to arrange by hand, above everything there is to put in it. A wider window keeps
 * the room on the left and the list on the right. Only the list scrolls: the room has to be in sight
 * when something from the list is put in it.
 */
@Composable
internal fun DecorateScreen(
    state: DecorateState,
    onAction: (DecorateAction) -> Unit,
    modifier: Modifier = Modifier,
    configuration: DeviceConfiguration = currentDeviceConfiguration(),
) {
    val title = stringResource(R.string.decorate_title)
    Box(modifier = modifier.fillMaxSize().semantics { paneTitle = title }) {
        when {
            state.isLoading -> ScreenLoading()

            state.isUnavailable -> Unavailable(onAction)

            configuration == DeviceConfiguration.MOBILE_PORTRAIT ->
                StackedDecorate(state, onAction)

            else -> SideBySideDecorate(
                state = state,
                onAction = onAction,
                // A phone on its side has no room for anything under the room.
                headerUnderRoom = configuration != DeviceConfiguration.MOBILE_LANDSCAPE,
            )
        }
    }
    state.offer?.let { Offer(it, onAction) }
}

/**
 * The room over the list. In a window too low for both, such as the half of a split screen, the room
 * shows less of its wall, and what is above the list scrolls away with it.
 */
@Composable
private fun StackedDecorate(state: DecorateState, onAction: (DecorateAction) -> Unit) {
    StatusBarIcons(dark = state.conditions.light.isWallPale)
    BoxWithConstraints {
        val roomHeight = cabinSceneHeight(maxWidth)
        val mostForRoom = max(
            maxHeight - DecorateTokens.LeastUnderRoom,
            maxHeight * DecorateTokens.LEAST_OF_ROOM,
        )
        val isLow = roomHeight > mostForRoom
        Column {
            Room(
                state = state,
                onAction = onAction,
                modifier = Modifier.heightIn(max = mostForRoom),
                topInset = WindowInsets.safeDrawing.getTop(LocalDensity.current),
            )
            Column(
                modifier = Modifier.windowInsetsPadding(
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal),
                ),
            ) {
                Line()
                if (!isLow) {
                    Header(state, onAction)
                    SectionTitle()
                }
                FurnitureList(state, onAction) {
                    if (isLow) {
                        Header(state, onAction)
                        SectionTitle()
                    }
                }
            }
        }
    }
}

@Composable
private fun SideBySideDecorate(
    state: DecorateState,
    onAction: (DecorateAction) -> Unit,
    headerUnderRoom: Boolean,
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
            ),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom)),
        ) {
            // Measured after the header, so that the picture gives way and not the buttons.
            Room(state, onAction, modifier = Modifier.weight(1f, fill = false))
            Line()
            if (headerUnderRoom) Header(state, onAction)
        }
        Spacer(
            modifier = Modifier
                .fillMaxHeight()
                .width(AppTheme.spacing.uiPixel)
                .background(AppTheme.colorScheme.outline),
        )
        Column(modifier = Modifier.weight(1f)) {
            if (!headerUnderRoom) Header(state, onAction)
            SectionTitle()
            FurnitureList(state, onAction)
        }
    }
}

@Composable
private fun Room(
    state: DecorateState,
    onAction: (DecorateAction) -> Unit,
    modifier: Modifier = Modifier,
    topInset: Int = 0,
) = ArrangeableCabin(
    cabin = state.cabin,
    picked = state.picked,
    conditions = state.conditions,
    stage = state.stage,
    mood = state.mood,
    onAction = onAction,
    modifier = modifier,
    topInset = topInset,
)

/** Sets the picture off from what is under it. */
@Composable
private fun Line() = Spacer(
    modifier = Modifier
        .fillMaxWidth()
        .height(AppTheme.spacing.uiPixel)
        .background(AppTheme.colorScheme.outline),
)

@Composable
private fun Header(state: DecorateState, onAction: (DecorateAction) -> Unit) = DecorateHeader(
    leaves = state.leaves,
    canUndo = state.canUndo,
    onUndoClick = { onAction(DecorateAction.OnUndoClick) },
    onDoneClick = { onAction(DecorateAction.OnDoneClick) },
)

/** What the list under it is of, underlined, on a line across the screen. */
@Composable
private fun SectionTitle() {
    val scheme = AppTheme.colorScheme
    Column(modifier = Modifier.padding(top = DecorateTokens.SectionGap)) {
        Column(
            modifier = Modifier
                .padding(start = AppTheme.spacing.screenMargin)
                .width(IntrinsicSize.Max),
        ) {
            Text(
                text = stringResource(R.string.decorate_furniture),
                color = scheme.onBackground,
                style = AppTheme.typography.titleMedium.withoutSpareRows(),
                modifier = Modifier.semantics { heading() },
            )
            Spacer(
                modifier = Modifier
                    .padding(top = DecorateTokens.UnderlineGap)
                    .fillMaxWidth()
                    .height(AppTheme.spacing.uiPixel * 2)
                    .background(scheme.primary),
            )
        }
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(AppTheme.spacing.uiPixel)
                .background(scheme.outlineVariant),
        )
    }
}

/**
 * [above] scrolls with the furniture. It is part of the first row: a list keeps its place by the row
 * at its top, and would hide what is put before that row while the screen is open.
 */
@Composable
private fun FurnitureList(
    state: DecorateState,
    onAction: (DecorateAction) -> Unit,
    above: @Composable () -> Unit = {},
) = BoxWithConstraints {
    // Large text needs wider tiles, and so fewer in a row, to keep words whole.
    val scale = LocalDensity.current.fontScale.coerceIn(1f, DecorateTokens.WIDEST_TILE)
    val columns = (maxWidth / (DecorateTokens.TileMinWidth * scale)).toInt().coerceAtLeast(1)
    // Whole pixels rather than weights, which may round to one pixel less than the height of a row
    // is worked out for: a name could then wrap to a line there is no room for.
    val tileWidth = with(LocalDensity.current) { (constraints.maxWidth / columns).toDp() }
    // Rows rather than a grid, whose tiles would each be as high as they need and not line up.
    LazyColumn(
        contentPadding = listEndPadding(),
        modifier = Modifier.fillMaxSize().testTag(DecorateScreenTags.LIST),
    ) {
        val rows = state.furniture.chunked(columns)
        itemsIndexed(rows, key = { _, row -> row.first().item }) { index, row ->
            Column {
                if (index == 0) above()
                Row(modifier = Modifier.height(IntrinsicSize.Max)) {
                    row.forEach { furniture ->
                        FurnitureTile(
                            furniture = furniture,
                            isPicked = furniture.item == state.picked,
                            onClick = {
                                onAction(DecorateAction.OnFurnitureClick(furniture.item))
                            },
                            modifier = Modifier.width(tileWidth).fillMaxHeight(),
                        )
                    }
                }
            }
        }
    }
}

/** Room under the last row, above the navigation bar the list scrolls behind. */
@Composable
private fun listEndPadding(): PaddingValues = WindowInsets.safeDrawing
    .only(WindowInsetsSides.Bottom)
    .add(WindowInsets(bottom = AppTheme.spacing.sectionGap))
    .asPaddingValues()

@Composable
private fun Offer(item: Furniture, onAction: (DecorateAction) -> Unit) = ConfirmDialog(
    title = stringResource(R.string.decorate_offer_title, stringResource(item.nameRes)),
    message = pluralStringResource(R.plurals.decorate_offer_message, item.price, item.price),
    confirmText = stringResource(R.string.decorate_action_bring_home),
    dismissText = stringResource(R.string.decorate_offer_dismiss),
    onConfirm = { onAction(DecorateAction.OnOfferAccept) },
    onDismiss = { onAction(DecorateAction.OnOfferDismiss) },
)

@Composable
private fun Unavailable(onAction: (DecorateAction) -> Unit) = PixelEmptyState(
    title = stringResource(R.string.decorate_unavailable_title),
    message = stringResource(R.string.decorate_unavailable_message),
    modifier = Modifier
        .fillMaxSize()
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .padding(AppTheme.spacing.screenMargin),
    action = {
        PrimaryActionButton(
            text = stringResource(R.string.decorate_unavailable_action),
            onClick = { onAction(DecorateAction.OnDoneClick) },
        )
    },
)

/** Tags tests find the screen by. */
internal object DecorateScreenTags {
    const val LIST = "list_decorate_furniture"
}

private object DecorateTokens {
    val SectionGap = 9.dp
    val UnderlineGap = 4.6.dp

    /** The least under the room of what does not scroll: about two rows of the list. */
    val LeastUnderRoom = 300.dp

    /** The least of a low window the room takes. */
    const val LEAST_OF_ROOM = 0.5f

    /** Three to a row on a phone of the usual width. */
    val TileMinWidth = 118.dp
    const val WIDEST_TILE = 1.5f
}

@Composable
private fun DecorateScreenPreview(configuration: DeviceConfiguration) = AppTheme {
    DecorateScreen(
        state = DecorateState(
            stage = KongiStage.Little,
            mood = KongiMood.Cheerful,
            picked = Furniture.PottedBamboo,
            furniture = Furniture.entries.map { item ->
                FurnitureUi(
                    item = item,
                    status = when {
                        Cabin.Default[item] != null -> FurnitureStatus.Placed
                        item == Furniture.Sofa -> FurnitureStatus.PutAway
                        else -> FurnitureStatus.ForLeaves
                    },
                )
            },
            leaves = 128,
            canUndo = true,
            isLoading = false,
        ),
        onAction = {},
        configuration = configuration,
    )
}

@Preview(name = "Phone", showBackground = true)
@Composable
private fun PhonePreview() = DecorateScreenPreview(DeviceConfiguration.MOBILE_PORTRAIT)

@Preview(name = "Unfolded", showBackground = true, widthDp = 851, heightDp = 883)
@Composable
private fun UnfoldedPreview() = DecorateScreenPreview(DeviceConfiguration.TABLET_LANDSCAPE)
