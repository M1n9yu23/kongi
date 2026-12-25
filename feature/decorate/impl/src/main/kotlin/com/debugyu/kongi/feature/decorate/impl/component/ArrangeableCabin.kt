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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntRect
import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.house.model.Furniture
import com.debugyu.kongi.domain.house.model.HousePlace
import com.debugyu.kongi.domain.house.model.PlacedFurniture
import com.debugyu.kongi.feature.decorate.impl.DecorateAction
import com.debugyu.kongi.ui.house.CabinScene
import com.debugyu.kongi.ui.house.SceneConditions
import com.debugyu.kongi.ui.house.SceneSpot
import com.debugyu.kongi.ui.house.bedSpot
import com.debugyu.kongi.ui.house.floorSpot
import com.debugyu.kongi.ui.house.pieceAt
import com.debugyu.kongi.ui.house.seatSpot
import com.debugyu.kongi.ui.pet.KongiAtHomeState

/**
 * The room as a picture the user rearranges; see [ArrangedItems] for how. What is [picked] stands out.
 *
 * [kongi] sits where it does at home. It gets up from the bed or the sofa while that is picked, and to
 * eat a snack.
 */
@Composable
internal fun ArrangeableCabin(
    cabin: Cabin,
    picked: Furniture?,
    conditions: SceneConditions,
    kongi: KongiAtHomeState,
    onAction: (DecorateAction) -> Unit,
    modifier: Modifier = Modifier,
    topInset: Int = 0,
    controls: () -> IntRect? = { null },
) {
    var held by rememberHeldItem(cabin)
    val heldPiece = held?.placed as? PlacedFurniture
    val shown = heldPiece?.let(cabin::put) ?: cabin
    val shownPicked = heldPiece?.item ?: picked
    val spot = shown.kongiSpot(kongi, shownPicked)
    CabinScene(
        cabin = shown,
        conditions = conditions,
        spot = spot,
        picked = shownPicked,
        modifier = modifier,
        overlay = {
            ArrangedItems(
                items = Furniture.entries.mapNotNull { shown[it] },
                picked = shownPicked,
                itemAt = { column, row, reach -> shown.pieceAt(column, row, reach, shownPicked) },
                colorOf = { item -> (item as? Furniture)?.let(shown::colorOf) },
                held = held,
                onHold = { held = it },
                kongi = spot,
                topInset = topInset,
                controls = controls,
                onAction = onAction,
            )
        },
    ) {
        KongiInScene(
            state = kongi,
            spot = spot,
            light = conditions.light,
            place = HousePlace.Cabin,
            isInBed = spot == shown.bedSpot,
        )
    }
}

private fun Cabin.kongiSpot(kongi: KongiAtHomeState, picked: Furniture?): SceneSpot = when {
    kongi.needsFloor -> floorSpot
    kongi.isAsleep && picked != Furniture.Bed -> bedSpot ?: seatSpotUnless(picked)
    else -> seatSpotUnless(picked)
}

private fun Cabin.seatSpotUnless(picked: Furniture?): SceneSpot =
    if (picked == Furniture.Sofa) floorSpot else seatSpot
