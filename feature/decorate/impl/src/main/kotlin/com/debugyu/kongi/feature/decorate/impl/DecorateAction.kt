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

import com.debugyu.kongi.domain.house.model.EffectStrength
import com.debugyu.kongi.domain.house.model.HouseEffect
import com.debugyu.kongi.domain.house.model.HouseItem
import com.debugyu.kongi.domain.house.model.HousePlace
import com.debugyu.kongi.domain.house.model.HouseTime
import com.debugyu.kongi.domain.house.model.PlaceableItem
import com.debugyu.kongi.domain.house.model.PlacedItem
import com.debugyu.kongi.domain.house.model.Snack
import com.debugyu.kongi.feature.decorate.impl.model.DecorateSection

internal sealed interface DecorateAction {

    /** Shows the other part of the house, and what there is for it. */
    data class OnPlaceClick(val place: HousePlace) : DecorateAction

    data class OnSectionClick(val section: DecorateSection) : DecorateAction

    /**
     * Something in the list was tapped: offers it for leaves if it is not the user's yet, and otherwise
     * uses it. What has a place in the house is picked as well, wherever it is.
     */
    data class OnItemClick(val item: HouseItem) : DecorateAction

    /** Picks something in the house to act on, or nothing. */
    data class OnPick(val item: PlaceableItem?) : DecorateAction

    /** Moves something in the house to another place. */
    data class OnMove(val placed: PlacedItem) : DecorateAction

    data class OnFlip(val item: PlaceableItem) : DecorateAction

    /** Gives something the next of the colours it comes in. */
    data class OnColorClick(val item: PlaceableItem) : DecorateAction

    data class OnPutAway(val item: PlaceableItem) : DecorateAction

    /** Turns something in the air on or off. An outdoor effect also ends the daily change. */
    data class OnEffectClick(val effect: HouseEffect) : DecorateAction

    data class OnStrengthClick(val strength: EffectStrength) : DecorateAction

    /** Keeps the house in [time], or has it follow the clock again if that is null. */
    data class OnTimeClick(val time: HouseTime?) : DecorateAction

    data class OnDailyChange(val changesDaily: Boolean) : DecorateAction

    /** Takes back the last change to the house. */
    data object OnUndoClick : DecorateAction

    /** Offers Kongi a snack for leaves. */
    data class OnSnackClick(val snack: Snack) : DecorateAction

    /** Pays for what [DecorateState.offer] or [DecorateState.snackOffer] offers. */
    data object OnOfferAccept : DecorateAction

    data object OnOfferDismiss : DecorateAction

    data object OnMessageShown : DecorateAction

    /** Closes the screen; handled by the Root as navigation. */
    data object OnDoneClick : DecorateAction
}
