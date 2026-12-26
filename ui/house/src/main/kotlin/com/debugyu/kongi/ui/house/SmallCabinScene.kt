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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.house.model.FurnitureSpot

/**
 * [CabinScene] for a screen as small as a watch's, with someone at [spot].
 *
 * An art pixel covers three device pixels or more, so that Kongi's face can be told: on the
 * smallest screens both ends of the room are then cut off, but never [spot]. Of the [rows], the
 * lowest is the one right below the closest thing on the floor. The bare floor in front of it is
 * left out, for more of the wall and what hangs there.
 */
@Composable
fun SmallCabinScene(
    cabin: Cabin,
    conditions: SceneConditions,
    spot: SceneSpot,
    rows: Int,
    modifier: Modifier = Modifier,
    content: @Composable SceneScope.() -> Unit = {},
) = HouseScene(
    rows = rows,
    floorRows = cabin.furnishedFloorRows,
    picture = { frame ->
        remember(cabin, conditions, frame) { cabinPicture(cabin, conditions, frame) }
    },
    cover = { frame -> rememberCabinCover(cabin, spot, frame) },
    modifier = modifier,
    isBedInUse = spot == cabin.bedSpot,
    minCellPx = SmallCabinTokens.MIN_CELL_PX,
    inView = spot.area.columns,
    content = content,
)

/** How many rows of the floor there are down to the one below the closest thing on it. */
internal val Cabin.furnishedFloorRows: Int
    get() {
        val closest = furniture
            .filter { it.item.spot in SmallCabinTokens.OnTheFloor }
            .maxOfOrNull { it.row + 1 }
            ?: 0
        return (closest + 1).coerceIn(
            SmallCabinTokens.LEAST_FLOOR_ROWS,
            SceneFrame.CABIN_FLOOR_ROWS,
        )
    }

internal object SmallCabinTokens {
    const val MIN_CELL_PX = 3

    /** Down to right below the rug everyone starts with, where Kongi sits in an empty room too. */
    const val LEAST_FLOOR_ROWS = 33

    val OnTheFloor = setOf(FurnitureSpot.FloorCovering, FurnitureSpot.Floor)
}

@Preview(widthDp = 227)
@Composable
private fun SmallCabinScenePreview() = SmallCabinScene(
    cabin = Cabin.Default,
    conditions = SceneConditions(SceneLight.Day),
    spot = Cabin.Default.seatSpot,
    rows = 100,
)
