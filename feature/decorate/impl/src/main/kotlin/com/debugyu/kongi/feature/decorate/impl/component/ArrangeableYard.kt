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
import com.debugyu.kongi.domain.house.model.HousePlace
import com.debugyu.kongi.domain.house.model.PlacedYardItem
import com.debugyu.kongi.domain.house.model.Yard
import com.debugyu.kongi.domain.house.model.YardItem
import com.debugyu.kongi.feature.decorate.impl.DecorateAction
import com.debugyu.kongi.ui.house.SceneConditions
import com.debugyu.kongi.ui.house.YardScene
import com.debugyu.kongi.ui.house.floorSpot
import com.debugyu.kongi.ui.house.pieceAt
import com.debugyu.kongi.ui.pet.KongiAtHomeState

/**
 * The yard as a picture the user rearranges; see [ArrangedItems] for how. What is [picked] stands out.
 *
 * [kongi] sits on the deck, wherever that goes, and on the ground once it is put away.
 */
@Composable
internal fun ArrangeableYard(
    yard: Yard,
    picked: YardItem?,
    conditions: SceneConditions,
    kongi: KongiAtHomeState,
    onAction: (DecorateAction) -> Unit,
    modifier: Modifier = Modifier,
    topInset: Int = 0,
    controls: () -> IntRect? = { null },
) {
    var held by rememberHeldItem(yard)
    val heldItem = held?.placed as? PlacedYardItem
    val shown = heldItem?.let(yard::put) ?: yard
    val shownPicked = heldItem?.item ?: picked
    val spot = shown.floorSpot
    YardScene(
        yard = shown,
        conditions = conditions,
        spot = spot,
        picked = shownPicked,
        modifier = modifier,
        overlay = {
            ArrangedItems(
                items = YardItem.entries.mapNotNull { shown[it] },
                picked = shownPicked,
                itemAt = { column, row, reach -> shown.pieceAt(column, row, reach, shownPicked) },
                colorOf = { null },
                held = held,
                onHold = { held = it },
                kongi = spot,
                topInset = topInset,
                controls = controls,
                onAction = onAction,
            )
        },
    ) {
        KongiInScene(kongi, spot, conditions.light, HousePlace.Yard)
    }
}
