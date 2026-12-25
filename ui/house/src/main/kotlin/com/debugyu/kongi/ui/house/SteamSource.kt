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

import com.debugyu.kongi.domain.house.model.PlacedItem

/** Where two strands of steam rise from: the [column] of the left one and the lowest [row]. */
internal data class SteamSource(val column: Int, val row: Int) {

    /** The pixels its steam can reach, wherever the strands sway. */
    val area: SceneArea
        get() = SceneArea(
            columns = column - SWAY until column + WIDTH + SWAY,
            rows = row + 1 - HEIGHT..row,
        )

    companion object {
        /** Rows the strands rise. */
        const val HEIGHT = 8

        /** Columns the strands sway to either side. */
        const val SWAY = 1

        /** Columns from the first strand to the second. */
        const val STRANDS_APART = 5

        /** Columns the two strands take up, both included. */
        const val WIDTH = STRANDS_APART + 1
    }
}

/** Returns where steam rises from this item, or null if it never steams. */
internal fun PlacedItem.steamSource(): SteamSource? = item.look.steam?.let { steam ->
    SteamSource(
        column = column +
            if (flipped) area.width - steam.column - SteamSource.WIDTH else steam.column,
        row = row - steam.row,
    )
}
