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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.component.PixelTab
import com.debugyu.kongi.core.designsystem.component.PressableSurface
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.domain.house.model.House
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.feature.today.impl.R
import com.debugyu.kongi.feature.today.impl.model.HousePlace
import com.debugyu.kongi.ui.house.CabinScene
import com.debugyu.kongi.ui.house.SceneConditions
import com.debugyu.kongi.ui.house.SceneScope
import com.debugyu.kongi.ui.house.YardScene
import com.debugyu.kongi.ui.pet.Kongi
import kotlinx.coroutines.launch
import com.debugyu.kongi.ui.pet.R as PetR

/**
 * Kongi at home, across the width it is given: the room and the yard side by side, one shown at a
 * time. Swiping or the two tabs over the picture move between them, and [pagerState], with one page
 * for each [HousePlace], remembers which one is shown. Given less height than the picture needs, it
 * shows less of the wall and the sky. A line under the picture sets it off from what follows.
 *
 * Kongi catches a bamboo leaf each time [feedings] goes up. Tapping it calls [onKongiClick]; screen
 * readers hear its [name] with how it feels.
 */
@Composable
internal fun TodayHouse(
    house: House,
    conditions: SceneConditions,
    name: String?,
    stage: KongiStage,
    mood: KongiMood,
    feedings: Int,
    onKongiClick: () -> Unit,
    pagerState: PagerState,
    modifier: Modifier = Modifier,
) {
    val kongi: @Composable SceneScope.(column: Int, depth: Int) -> Unit = { column, depth ->
        SceneKongi(
            name = name ?: stringResource(PetR.string.pet_kongi_default_name),
            stage = stage,
            mood = mood,
            feedings = feedings,
            onClick = onKongiClick,
            modifier = Modifier.standingAt(column, depth),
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
                HousePlace.Cabin -> CabinScene(house.cabin, conditions) {
                    kongi(HouseTokens.CABIN_COLUMN, HouseTokens.CABIN_DEPTH)
                }

                HousePlace.Yard -> YardScene(house.yard, conditions) {
                    kongi(HouseTokens.YARD_COLUMN, HouseTokens.YARD_DEPTH)
                }
            }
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

/** Kongi on the floor of a scene, as one button that opens its growth. */
@Composable
private fun SceneScope.SceneKongi(
    name: String,
    stage: KongiStage,
    mood: KongiMood,
    feedings: Int,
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
        Kongi(
            stage = stage,
            mood = mood,
            artPixelSize = artPixelSize,
            feedings = feedings,
            onGrass = false,
            isStill = isPowerSaving,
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
    const val BTN_CABIN = "btn_today_place_cabin"
    const val BTN_YARD = "btn_today_place_yard"
}

private object HouseTokens {
    /** The middle of the rug everyone starts with. */
    const val CABIN_COLUMN = 78
    const val CABIN_DEPTH = 26

    /** The middle of the deck everyone starts with, on its boards. */
    const val YARD_COLUMN = 75
    const val YARD_DEPTH = 13

    /**
     * How far the tabs' touch targets reach below the picture, which leaves their frames 8 dp above
     * its edge whatever the font size.
     */
    val TabDrop = 2.dp
}
