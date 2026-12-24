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

/**
 * The room inside Kongi's house, laid out as [cabin] and seen in [conditions]. Weather and season
 * show only through the window. The scene moves; see [YardScene] for when it does not.
 *
 * Fills the width it is given, which decides how many whole device pixels one art pixel covers, and
 * is [rows] art pixels high. A wider screen shows more of the room on both sides, and more [rows]
 * show more wall; one with less room than that shows less of it. The picture itself is decoration
 * that accessibility services skip.
 *
 * [content] is drawn on top, where [SceneScope] places each child; this is where Kongi goes. Pass the
 * place it has as [spot], and furniture that stands closer than that covers it; without a spot,
 * nothing does. For someone at [bedSpot], the bed is drawn with its blanket folded back, and the
 * blanket then goes over them.
 */
@Composable
fun CabinScene(
    cabin: Cabin,
    conditions: SceneConditions,
    modifier: Modifier = Modifier,
    rows: Int = SceneFrame.DEFAULT_ROWS,
    spot: SceneSpot? = null,
    content: @Composable SceneScope.() -> Unit = {},
) = HouseScene(
    rows = rows,
    floorRows = SceneFrame.CABIN_FLOOR_ROWS,
    picture = { frame ->
        remember(cabin, conditions, frame) { cabinPicture(cabin, conditions, frame) }
    },
    cover = { frame ->
        remember(cabin, spot, frame) {
            spot?.let {
                SceneCover(frame, cabin.movementsInFrontOf(it)) { tick ->
                    drawInFrontOf(it, cabin, tick)
                }
            }
        }
    },
    modifier = modifier,
    isBedInUse = spot != null && spot == cabin.bedSpot,
    content = content,
)

internal fun cabinPicture(
    cabin: Cabin,
    conditions: SceneConditions,
    frame: SceneFrame,
): ScenePicture {
    val tables = SceneTables.indoors(conditions.light)
    val effects = { canvas: SceneCanvas ->
        EffectPainter(
            canvas = canvas,
            tables = tables,
            fog = SceneMaterials.inFog(conditions.light),
            area = EffectArea.window(),
            conditions = conditions,
            steamSources = cabin.steamSources(),
        )
    }
    return ScenePicture(
        frame = frame,
        tables = tables,
        movements = movementsOf(cabin),
        effects = effects.takeIf { conditions.effects.isNotEmpty() },
        bed = cabin.bedArea(),
        paint = { tick, isBedInUse -> drawCabin(cabin, conditions, tick, isBedInUse) },
    )
}

@Preview
@Composable
private fun CabinScenePreview() {
    CabinScene(cabin = Cabin.Default, conditions = SceneConditions(SceneLight.Day))
}

@Preview
@Composable
private fun CabinSceneNightPreview() {
    CabinScene(cabin = Cabin.Default, conditions = SceneConditions(SceneLight.Night))
}
