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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.compose.ui.zIndex
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.debugyu.kongi.core.designsystem.component.ConfirmDialog
import com.debugyu.kongi.core.designsystem.component.PixelEmptyState
import com.debugyu.kongi.core.designsystem.component.PixelSnackbarHost
import com.debugyu.kongi.core.designsystem.component.PrimaryActionButton
import com.debugyu.kongi.core.designsystem.component.ScreenLoading
import com.debugyu.kongi.core.designsystem.component.StatusBarIcons
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.core.presentation.DeviceConfiguration
import com.debugyu.kongi.core.presentation.currentDeviceConfiguration
import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.house.model.Furniture
import com.debugyu.kongi.domain.house.model.HouseItem
import com.debugyu.kongi.domain.house.model.HousePlace
import com.debugyu.kongi.domain.house.model.Snack
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.feature.decorate.impl.component.ArrangeableHouse
import com.debugyu.kongi.feature.decorate.impl.component.DecorateHeader
import com.debugyu.kongi.feature.decorate.impl.component.EffectList
import com.debugyu.kongi.feature.decorate.impl.component.ItemList
import com.debugyu.kongi.feature.decorate.impl.component.SectionTabs
import com.debugyu.kongi.feature.decorate.impl.component.SnackList
import com.debugyu.kongi.feature.decorate.impl.model.DecorateSection
import com.debugyu.kongi.feature.decorate.impl.model.HouseItemUi
import com.debugyu.kongi.feature.decorate.impl.model.ItemStatus
import com.debugyu.kongi.feature.decorate.impl.model.effects
import com.debugyu.kongi.feature.decorate.impl.model.hasSnacks
import com.debugyu.kongi.feature.decorate.impl.model.items
import com.debugyu.kongi.feature.decorate.impl.model.nameRes
import com.debugyu.kongi.ui.house.houseSceneHeight

/**
 * The screen that arranges Kongi's house, at first the yard with [startsInYard]. Shows failures in a snackbar, plays the confirm haptic
 * each time something is brought home or given to Kongi, and calls [onDone] to close. There is nothing left to save by
 * then, so going back does the same.
 */
@Composable
internal fun DecorateRoot(
    startsInYard: Boolean,
    onDone: () -> Unit,
    viewModel: DecorateViewModel =
        hiltViewModel<DecorateViewModel, DecorateViewModel.Factory>(
            creationCallback = { factory -> factory.create(startsInYard) },
        ),
) {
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
        // The screen lays itself out under the bars: the house reaches the top edge and the list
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
 * Kongi's room or yard, to arrange by hand, above everything there is for it. A wider window keeps
 * the house on the left and the list on the right. Only the list scrolls: the house has to be in sight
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
            state.isLoading -> {
                // The house comes in under the status bar next.
                if (configuration == DeviceConfiguration.MOBILE_PORTRAIT) {
                    StatusBarIcons(dark = null)
                }
                ScreenLoading()
            }

            state.isUnavailable -> Unavailable(onAction)

            configuration == DeviceConfiguration.MOBILE_PORTRAIT ->
                StackedDecorate(state, onAction)

            else -> SideBySideDecorate(
                state = state,
                onAction = onAction,
                // A phone on its side has no room for anything under the house.
                headerUnderHouse = configuration != DeviceConfiguration.MOBILE_LANDSCAPE,
            )
        }
    }
    state.offer?.let { Offer(it, onAction) }
    state.snackOffer?.let { SnackOffer(it, onAction) }
}

/**
 * The house over the list. In a window too low for both, such as the half of a split screen, it shows
 * less of the wall or the sky, and what is above the list scrolls away with it.
 */
@Composable
private fun StackedDecorate(state: DecorateState, onAction: (DecorateAction) -> Unit) {
    val light = state.conditions.light
    StatusBarIcons(
        dark = when (state.section.place) {
            HousePlace.Cabin -> light.isWallPale
            HousePlace.Yard -> light.isSkyPale
        },
    )
    BoxWithConstraints {
        val houseHeight = houseSceneHeight(maxWidth)
        val mostForHouse = max(
            maxHeight - DecorateTokens.LeastUnderHouse,
            maxHeight * DecorateTokens.LEAST_OF_HOUSE,
        )
        val isLow = houseHeight > mostForHouse
        Column {
            ArrangeableHouse(
                state = state,
                onAction = onAction,
                modifier = Modifier.heightIn(max = mostForHouse),
                topInset = WindowInsets.safeDrawing.getTop(LocalDensity.current),
            )
            Column(
                modifier = Modifier.windowInsetsPadding(
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal),
                ),
            ) {
                Line()
                val controls = @Composable {
                    Header(state, onAction)
                    Sections(state, onAction)
                }
                if (!isLow) controls()
                SectionList(state, onAction) { if (isLow) controls() }
            }
        }
    }
}

@Composable
private fun SideBySideDecorate(
    state: DecorateState,
    onAction: (DecorateAction) -> Unit,
    headerUnderHouse: Boolean,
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
            ArrangeableHouse(
                state = state,
                onAction = onAction,
                modifier = Modifier.weight(1f, fill = false),
                tabsTopGap = AppTheme.spacing.itemGap,
            )
            Line()
            if (headerUnderHouse) Header(state, onAction)
        }
        Spacer(
            modifier = Modifier
                .fillMaxHeight()
                .width(AppTheme.spacing.uiPixel)
                .background(AppTheme.colorScheme.outline),
        )
        Column(modifier = Modifier.weight(1f)) {
            if (!headerUnderHouse) Header(state, onAction)
            Sections(state, onAction)
            SectionList(state, onAction)
        }
    }
}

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
    // Its buttons are in front of the tabs, which can be touched a little above their own line.
    modifier = Modifier.zIndex(1f),
)

@Composable
private fun Sections(state: DecorateState, onAction: (DecorateAction) -> Unit) = SectionTabs(
    selected = state.section,
    onClick = { onAction(DecorateAction.OnSectionClick(it)) },
    modifier = Modifier.padding(top = DecorateTokens.SectionGap),
)

/** Each section scrolls for itself and starts at the top. */
@Composable
private fun SectionList(
    state: DecorateState,
    onAction: (DecorateAction) -> Unit,
    above: @Composable () -> Unit = {},
) = key(state.section) {
    when {
        state.section.hasSnacks -> SnackList(onAction, above)
        state.section.effects.isNotEmpty() -> EffectList(state, onAction, above)
        else -> ItemList(state, onAction, above)
    }
}

@Composable
private fun Offer(item: HouseItem, onAction: (DecorateAction) -> Unit) = ConfirmDialog(
    title = stringResource(R.string.decorate_offer_title, stringResource(item.nameRes)),
    message = pluralStringResource(R.plurals.decorate_offer_message, item.price, item.price),
    confirmText = stringResource(R.string.decorate_action_bring_home),
    dismissText = stringResource(R.string.decorate_offer_dismiss),
    onConfirm = { onAction(DecorateAction.OnOfferAccept) },
    onDismiss = { onAction(DecorateAction.OnOfferDismiss) },
)

@Composable
private fun SnackOffer(snack: Snack, onAction: (DecorateAction) -> Unit) = ConfirmDialog(
    title = stringResource(R.string.decorate_snack_offer_title, stringResource(snack.nameRes)),
    message =
        pluralStringResource(R.plurals.decorate_snack_offer_message, snack.price, snack.price),
    confirmText = stringResource(R.string.decorate_action_give),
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

private object DecorateTokens {
    /** Leaves the tabs, down to the last one under the buttons, all of their height to touch. */
    val SectionGap = 18.2.dp

    /** The least under the house of what does not scroll: about two rows of the list. */
    val LeastUnderHouse = 300.dp

    /** The least of a low window the house takes. */
    const val LEAST_OF_HOUSE = 0.5f
}

@Composable
private fun DecorateScreenPreview(
    configuration: DeviceConfiguration,
    section: DecorateSection = DecorateSection.Furniture,
) = AppTheme {
    DecorateScreen(
        state = DecorateState(
            stage = KongiStage.Little,
            mood = KongiMood.Cheerful,
            section = section,
            items = section.items.mapIndexed { index, item ->
                val status = if (item.price == 0) ItemStatus.Owned else ItemStatus.ForLeaves
                HouseItemUi(item, status.takeIf { index > 0 } ?: ItemStatus.InUse)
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

@Preview(name = "Phone, yard", showBackground = true)
@Composable
private fun PhoneYardPreview() =
    DecorateScreenPreview(DeviceConfiguration.MOBILE_PORTRAIT, DecorateSection.Backdrop)

@Preview(name = "Unfolded", showBackground = true, widthDp = 851, heightDp = 883)
@Composable
private fun UnfoldedPreview() = DecorateScreenPreview(DeviceConfiguration.TABLET_LANDSCAPE)
