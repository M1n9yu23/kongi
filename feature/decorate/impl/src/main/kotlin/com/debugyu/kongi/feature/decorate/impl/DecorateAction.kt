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

import com.debugyu.kongi.domain.house.model.Furniture
import com.debugyu.kongi.domain.house.model.PlacedFurniture

internal sealed interface DecorateAction {

    /**
     * Something in the list was tapped: picks it if it is in the room, puts it there if it was put
     * away, and offers it for leaves if it is not the user's yet.
     */
    data class OnFurnitureClick(val item: Furniture) : DecorateAction

    /** Picks a piece in the room to act on, or none. */
    data class OnPick(val item: Furniture?) : DecorateAction

    /** Moves a piece of the room to another place. */
    data class OnMove(val piece: PlacedFurniture) : DecorateAction

    data class OnFlip(val item: Furniture) : DecorateAction

    data class OnPutAway(val item: Furniture) : DecorateAction

    /** Takes back the last change to the room. */
    data object OnUndoClick : DecorateAction

    /** Pays for what [DecorateState.offer] offers. */
    data object OnOfferAccept : DecorateAction

    data object OnOfferDismiss : DecorateAction

    data object OnMessageShown : DecorateAction

    /** Closes the screen; handled by the Root as navigation. */
    data object OnDoneClick : DecorateAction
}
