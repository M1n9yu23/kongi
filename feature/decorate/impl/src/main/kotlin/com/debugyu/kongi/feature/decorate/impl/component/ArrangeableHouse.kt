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

package com.debugyu.kongi.feature.decorate.impl.component

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.core.tween
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.roundToIntRect
import com.debugyu.kongi.core.designsystem.component.PixelTab
import com.debugyu.kongi.core.designsystem.component.PixelTabSize
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.domain.house.model.Furniture
import com.debugyu.kongi.domain.house.model.HousePlace
import com.debugyu.kongi.domain.house.model.YardItem
import com.debugyu.kongi.feature.decorate.impl.DecorateAction
import com.debugyu.kongi.feature.decorate.impl.DecorateState
import com.debugyu.kongi.feature.decorate.impl.R
import com.debugyu.kongi.feature.decorate.impl.model.DecorateNotice
import com.debugyu.kongi.feature.decorate.impl.model.act
import com.debugyu.kongi.feature.decorate.impl.model.nameRes
import com.debugyu.kongi.ui.house.rememberPowerSaving
import com.debugyu.kongi.ui.pet.rememberKongiAtHomeState

/**
 * The part of the house [state] shows, to arrange by hand, with two tabs over it that move between the
 * room and the yard. [topInset] is how many pixels of it the status bar covers, and [tabsTopGap] sets
 * the tabs off from the top of a picture that is not under the status bar.
 */
@Composable
internal fun ArrangeableHouse(
    state: DecorateState,
    onAction: (DecorateAction) -> Unit,
    modifier: Modifier = Modifier,
    topInset: Int = 0,
    tabsTopGap: Dp = 0.dp,
) {
    val isPowerSaving by rememberPowerSaving()
    val kongi = rememberKongiAtHomeState(
        stage = state.stage,
        mood = state.mood,
        feedings = state.snacksGiven,
        act = state.lastSnack?.act,
        isStill = isPowerSaving,
    )
    val motion = AppTheme.motion
    var tabs by remember { mutableStateOf<IntRect?>(null) }
    Box(modifier = modifier) {
        AnimatedContent(
            targetState = state.section.place,
            transitionSpec = {
                val spec = tween<IntOffset>(motion.transition, easing = motion.easing)
                val direction = when (targetState) {
                    HousePlace.Cabin -> SlideDirection.End
                    HousePlace.Yard -> SlideDirection.Start
                }
                slideIntoContainer(direction, spec) togetherWith
                    slideOutOfContainer(direction, spec)
            },
            label = "place",
        ) { place ->
            when (place) {
                HousePlace.Cabin -> ArrangeableCabin(
                    cabin = state.cabin,
                    picked = state.picked as? Furniture,
                    conditions = state.conditions,
                    kongi = kongi,
                    onAction = onAction,
                    topInset = topInset,
                    controls = { tabs },
                )

                HousePlace.Yard -> ArrangeableYard(
                    yard = state.yard,
                    picked = state.picked as? YardItem,
                    conditions = state.conditions,
                    kongi = kongi,
                    onAction = onAction,
                    topInset = topInset,
                    controls = { tabs },
                )
            }
        }
        PlaceTabs(
            selected = state.section.place,
            onClick = { onAction(DecorateAction.OnPlaceClick(it)) },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.End),
                )
                .padding(top = tabsTopGap, end = HouseTokens.TabsEndGap)
                .onPlaced { tabs = it.boundsInParent().roundToIntRect() },
        )
        Notice(state.notice)
    }
}

/** Says [notice] to screen readers. Always there, since they only hear of a text that changes. */
@Composable
private fun Notice(notice: DecorateNotice?) {
    val text = when (notice) {
        is DecorateNotice.PutAway ->
            stringResource(R.string.decorate_put_away_done, stringResource(notice.item.nameRes))

        is DecorateNotice.Undone -> if (notice.stepsLeft > 0) {
            pluralStringResource(R.plurals.decorate_undo_done, notice.stepsLeft, notice.stepsLeft)
        } else {
            stringResource(R.string.decorate_undo_done_last)
        }

        null -> null
    }
    Spacer(
        modifier = Modifier
            .size(HouseTokens.NoticeSize)
            .testTag(ArrangeableHouseTags.NOTICE)
            .semantics {
                liveRegion = LiveRegionMode.Polite
                if (text != null) contentDescription = text
            },
    )
}

@Composable
private fun PlaceTabs(
    selected: HousePlace,
    onClick: (HousePlace) -> Unit,
    modifier: Modifier = Modifier,
) = Row(
    modifier = modifier.selectableGroup(),
    horizontalArrangement = Arrangement.spacedBy(HouseTokens.TabGap),
) {
    HousePlace.entries.forEach { place ->
        PixelTab(
            text = stringResource(place.labelRes),
            selected = place == selected,
            onClick = { onClick(place) },
            size = PixelTabSize.Large,
            modifier = Modifier.testTag(ArrangeableHouseTags.tabOf(place)),
        )
    }
}

@get:StringRes
private val HousePlace.labelRes: Int
    get() = when (this) {
        HousePlace.Cabin -> R.string.decorate_place_cabin
        HousePlace.Yard -> R.string.decorate_place_yard
    }

/** Tags tests find the tabs by. */
internal object ArrangeableHouseTags {
    const val NOTICE = "text_decorate_notice"

    fun tabOf(place: HousePlace): String = "btn_decorate_place_${place.name}"
}

private object HouseTokens {
    val TabGap = 3.dp
    val TabsEndGap = 12.dp

    /** Shows nothing, but a node without a size is left out for screen readers. */
    val NoticeSize = 1.dp
}
