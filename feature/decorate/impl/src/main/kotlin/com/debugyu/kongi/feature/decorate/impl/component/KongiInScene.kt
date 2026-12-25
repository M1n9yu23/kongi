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

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.debugyu.kongi.domain.house.model.HousePlace
import com.debugyu.kongi.ui.house.SceneLight
import com.debugyu.kongi.ui.house.SceneScope
import com.debugyu.kongi.ui.house.SceneSpot
import com.debugyu.kongi.ui.pet.KongiAtHome
import com.debugyu.kongi.ui.pet.KongiAtHomeState
import com.debugyu.kongi.ui.pet.kongiDescription

/**
 * Kongi at [spot]. Part of the picture here: what can be acted on is around it. Screen readers only
 * hear of it when it eats what it was given, and then at once.
 */
@Composable
internal fun SceneScope.KongiInScene(
    state: KongiAtHomeState,
    spot: SceneSpot,
    light: SceneLight,
    place: HousePlace,
    isInBed: Boolean = false,
) = KongiAtHome(
    state = state,
    artPixelSize = artPixelSize,
    isNight = light == SceneLight.Night,
    isOutdoors = place == HousePlace.Yard,
    isInBed = isInBed,
    contentDescription = if (state.needsFloor) kongiDescription(state) else null,
    modifier = Modifier
        .at(spot)
        .semantics { if (state.needsFloor) liveRegion = LiveRegionMode.Polite },
)
