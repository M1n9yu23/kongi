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

package com.debugyu.kongi.feature.today.impl.component

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.component.PixelPictureButton
import com.debugyu.kongi.core.designsystem.component.PixelTab
import com.debugyu.kongi.core.designsystem.component.PressableSurface
import com.debugyu.kongi.core.designsystem.icon.AppIcons
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.domain.house.model.House
import com.debugyu.kongi.domain.house.model.HousePlace
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.feature.today.impl.R
import com.debugyu.kongi.ui.house.CabinScene
import com.debugyu.kongi.ui.house.SceneConditions
import com.debugyu.kongi.ui.house.SceneLight
import com.debugyu.kongi.ui.house.SceneScope
import com.debugyu.kongi.ui.house.SceneSpot
import com.debugyu.kongi.ui.house.YardScene
import com.debugyu.kongi.ui.house.bedSpot
import com.debugyu.kongi.ui.house.floorSpot
import com.debugyu.kongi.ui.house.rememberPowerSaving
import com.debugyu.kongi.ui.house.seatSpot
import com.debugyu.kongi.ui.pet.KongiAct
import com.debugyu.kongi.ui.pet.KongiAtHome
import com.debugyu.kongi.ui.pet.KongiAtHomeState
import com.debugyu.kongi.ui.pet.rememberKongiAtHomeState
import kotlinx.coroutines.launch
import com.debugyu.kongi.ui.pet.R as PetR

/**
 * Kongi at home, across the width it is given: the room and the yard side by side, one shown at a
 * time. Swiping or the two tabs over the picture move between them, and [pagerState], with one page
 * for each [HousePlace], remembers which one is shown. Given less height than the picture needs, it
 * shows less of the wall and the sky. A line under the picture sets it off from what follows.
 *
 * Kongi catches a bamboo leaf each time [feedings] goes up and then does [act] on the rug or the
 * deck. The rest of the time it sits there, or on the sofa if the room has one, and at night it
 * sleeps in its bed. Tapping it calls [onKongiClick]; screen readers hear its [name] with what it
 * does or how it feels. The button in the top corner, below the status bar, calls [onDecorateClick]
 * with the place that is shown. The one beside it calls [onPostcardsClick], and is highlighted and has
 * their number while there are [unreadPostcards]. [buttonTopGap] sets both off from the top of a
 * picture that is not under the status bar itself.
 */
@Composable
internal fun TodayHouse(
    house: House,
    conditions: SceneConditions,
    name: String?,
    stage: KongiStage,
    mood: KongiMood,
    feedings: Int,
    act: KongiAct?,
    onKongiClick: () -> Unit,
    onDecorateClick: (HousePlace) -> Unit,
    unreadPostcards: Int,
    onPostcardsClick: () -> Unit,
    pagerState: PagerState,
    modifier: Modifier = Modifier,
    buttonTopGap: Dp = 0.dp,
) {
    val isPowerSaving by rememberPowerSaving()
    val kongi = rememberKongiAtHomeState(stage, mood, feedings, act, isStill = isPowerSaving)
    val kongiAt: @Composable SceneScope.(
        SceneSpot,
        HousePlace,
        Boolean,
    ) -> Unit = { spot, place, isInBed ->
        SceneKongi(
            name = name ?: stringResource(PetR.string.pet_kongi_default_name),
            state = kongi,
            isNight = conditions.light == SceneLight.Night,
            isOutdoors = place == HousePlace.Yard,
            isInBed = isInBed,
            onClick = onKongiClick,
            modifier = Modifier.at(spot),
        )
    }
    val line = AppTheme.spacing.uiPixel
    Box(modifier = modifier.fillMaxWidth()) {
        HorizontalPager(
            state = pagerState,
            key = { HousePlace.entries[it] },
            modifier = Modifier.padding(bottom = line),
        ) { page ->
            when (HousePlace.entries[page]) {
                HousePlace.Cabin -> {
                    val cabin = house.cabin
                    val bed = cabin.bedSpot.takeIf { kongi.isAsleep }
                    val spot = bed ?: if (kongi.needsFloor) cabin.floorSpot else cabin.seatSpot
                    CabinScene(cabin, conditions, spot = spot) {
                        kongiAt(
                            spot,
                            HousePlace.Cabin,
                            bed != null,
                        )
                    }
                }

                HousePlace.Yard -> {
                    val spot = house.yard.floorSpot
                    YardScene(house.yard, conditions, spot = spot) {
                        kongiAt(spot, HousePlace.Yard, false)
                    }
                }
            }
        }
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.End),
                )
                .padding(top = buttonTopGap, end = AppTheme.spacing.screenMargin),
            horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.itemGap),
        ) {
            PostcardsButton(unreadPostcards, onPostcardsClick)
            PixelPictureButton(
                icon = AppIcons.Decorate,
                text = stringResource(R.string.today_decorate),
                onClick = { onDecorateClick(HousePlace.entries[pagerState.currentPage]) },
                modifier = Modifier.testTag(TodayHouseTags.BTN_DECORATE),
            )
        }
        PlaceTabs(
            pagerState = pagerState,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = AppTheme.spacing.screenMargin, bottom = line)
                .offset(y = HouseTokens.TabDrop),
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(line)
                .background(AppTheme.colorScheme.outline),
        )
    }
}

@Composable
private fun PostcardsButton(unread: Int, onClick: () -> Unit) {
    val description = if (unread > 0) {
        pluralStringResource(R.plurals.today_new_postcards_description, unread, unread)
    } else {
        stringResource(R.string.today_postcards_description)
    }
    PixelPictureButton(
        icon = AppIcons.Postcard,
        text = if (unread > 0) {
            stringResource(R.string.today_new_postcards, unread)
        } else {
            stringResource(R.string.today_postcards)
        },
        onClick = onClick,
        modifier = Modifier
            .testTag(TodayHouseTags.BTN_POSTCARDS)
            .semantics { contentDescription = description },
        highlighted = unread > 0,
    )
}

/** Kongi in a scene, as one button that opens its growth. */
@Composable
private fun SceneScope.SceneKongi(
    name: String,
    state: KongiAtHomeState,
    isNight: Boolean,
    isOutdoors: Boolean,
    isInBed: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    PressableSurface(
        onClick = onClick,
        clickLabel = stringResource(R.string.today_open_kongi_room),
        modifier = modifier
            .testTag(TodayHouseTags.BTN_KONGI)
            .semantics { contentDescription = name },
    ) {
        KongiAtHome(
            state = state,
            artPixelSize = artPixelSize,
            isNight = isNight,
            isOutdoors = isOutdoors,
            isInBed = isInBed,
        )
    }
}

@Composable
private fun PlaceTabs(pagerState: PagerState, modifier: Modifier = Modifier) {
    val scope = rememberCoroutineScope()
    Row(
        modifier = modifier.selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.uiPixel),
    ) {
        HousePlace.entries.forEach { place ->
            PixelTab(
                text = stringResource(place.labelRes),
                // The page being swiped to, so that a tab answers a tap at once.
                selected = pagerState.targetPage == place.ordinal,
                onClick = { scope.launch { pagerState.animateScrollToPage(place.ordinal) } },
                modifier = Modifier.testTag(place.tag),
            )
        }
    }
}

@get:StringRes
private val HousePlace.labelRes: Int
    get() = when (this) {
        HousePlace.Cabin -> R.string.today_place_cabin
        HousePlace.Yard -> R.string.today_place_yard
    }

private val HousePlace.tag: String
    get() = when (this) {
        HousePlace.Cabin -> TodayHouseTags.BTN_CABIN
        HousePlace.Yard -> TodayHouseTags.BTN_YARD
    }

/** Tags tests and the benchmarks find the house's controls by. */
internal object TodayHouseTags {
    const val BTN_KONGI = "btn_today_kongi"
    const val BTN_DECORATE = "btn_today_decorate"
    const val BTN_POSTCARDS = "btn_today_postcards"
    const val BTN_CABIN = "btn_today_place_cabin"
    const val BTN_YARD = "btn_today_place_yard"
}

private object HouseTokens {
    /**
     * How far the tabs' touch targets reach below the picture, which leaves their frames 8 dp above
     * its edge whatever the font size.
     */
    val TabDrop = 2.dp
}
