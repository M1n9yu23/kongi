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

package com.debugyu.kongi.ui.house

import androidx.compose.runtime.Immutable
import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.house.model.Furniture
import com.debugyu.kongi.domain.house.model.FurnitureSpot
import com.debugyu.kongi.domain.house.model.PlacedFurniture
import com.debugyu.kongi.domain.house.model.PlacedYardItem
import com.debugyu.kongi.domain.house.model.Yard
import com.debugyu.kongi.domain.house.model.YardItem

/**
 * A place in a scene for something as small as Kongi, in the scene's art pixels: its middle at the
 * left edge of [column] and its lowest row on row [depth], counted down from the back edge of the
 * floor. Of the furniture or the yard's items, counted from the farthest, whoever is here is in front
 * of the first [piecesBehind]; the others stand closer and cover them.
 */
@Immutable
data class SceneSpot(val column: Int, val depth: Int, internal val piecesBehind: Int) {

    /** About as much of the scene as a grown Kongi takes up here. */
    val area: SceneArea
        get() = SceneArea(
            columns = column - SpotTokens.KONGI_SIZE / 2..column + SpotTokens.KONGI_SIZE / 2,
            rows = depth - SpotTokens.KONGI_SIZE..depth,
        )

    /** The part of [area] Kongi's face is in while it sits here. */
    val faceArea: SceneArea
        get() = area.let { it.copy(rows = it.rows.first..depth - SpotTokens.KONGI_CHIN) }
}

/** The middle of the rug, wherever it lies, or of the floor in a room without one. */
val Cabin.floorSpot: SceneSpot
    get() {
        val rug = this[Furniture.Rug] ?: SpotTokens.Rug
        val depth = rug.row - SpotTokens.RUG_EDGE
        return SceneSpot(
            column = rug.column + FurnitureArt.Rug.width / 2,
            depth = depth,
            piecesBehind = furniture.count {
                it.item.spot != FurnitureSpot.Floor || it.row <= depth
            },
        )
    }

/** On the sofa, or [floorSpot] in a room without one. */
val Cabin.seatSpot: SceneSpot
    get() = this[Furniture.Sofa]?.let { sofa ->
        SceneSpot(
            column = sofa.column + FurnitureArt.Sofa.width / 2,
            depth = sofa.row - SpotTokens.SOFA_SEAT,
            piecesBehind = backToFront().indexOf(sofa) + 1,
        )
    } ?: floorSpot

/**
 * In the bed with the head on the pillow, or null in a room without a bed. [CabinScene] covers whoever
 * lies there with the blanket.
 */
val Cabin.bedSpot: SceneSpot?
    get() = bed?.let { bed ->
        val width = FurnitureArt.Bed.width
        SceneSpot(
            column = bed.column +
                if (bed.flipped) width - SpotTokens.BED_PILLOW else SpotTokens.BED_PILLOW,
            depth = bed.row - SpotTokens.BED_FRAME,
            piecesBehind = backToFront().indexOf(bed) + 1,
        )
    }

/** The middle of the deck, wherever it stands, or of the ground in a yard without one. */
val Yard.floorSpot: SceneSpot
    get() {
        val deck = this[YardItem.Deck]
        val place = deck ?: SpotTokens.Deck
        val depth = place.row - SpotTokens.DECK_BOARDS
        return SceneSpot(
            column = place.column + YardItemArt.Deck.width / 2,
            depth = depth,
            piecesBehind = if (deck == null) {
                items.count { it.row <= depth }
            } else {
                backToFront().indexOf(deck) + 1
            },
        )
    }

internal val Cabin.bed: PlacedFurniture? get() = this[Furniture.Bed]

private object SpotTokens {
    /** At its largest. */
    const val KONGI_SIZE = 25

    /** Rows of Kongi below its face. */
    const val KONGI_CHIN = 7

    /** The rug and the deck everyone starts with, for where they were in a house without them. */
    val Rug = PlacedFurniture(Furniture.Rug, column = 49, row = 31)
    val Deck = PlacedYardItem(YardItem.Deck, column = 54, row = 22)

    /** Rows between the front of a thing and whoever sits on it. */
    const val RUG_EDGE = 5
    const val SOFA_SEAT = 5
    const val BED_FRAME = 2
    const val DECK_BOARDS = 9

    /** The middle of the pillow, in columns from the head of the bed. */
    const val BED_PILLOW = 17
}
