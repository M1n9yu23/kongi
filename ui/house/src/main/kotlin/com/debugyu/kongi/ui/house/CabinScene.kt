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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.house.model.Furniture
import com.debugyu.kongi.domain.house.model.FurnitureSpot
import com.debugyu.kongi.domain.house.model.HouseEffect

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
 *
 * While the user arranges the room, pass the piece they are at as [picked]: it is drawn in full and
 * in daylight, over everything but [content] on a rug, with a band around it, and dots mark where it
 * can be put. [overlay] is on top of the scene, for the controls that arrange it.
 */
@Composable
fun CabinScene(
    cabin: Cabin,
    conditions: SceneConditions,
    modifier: Modifier = Modifier,
    rows: Int = SceneFrame.DEFAULT_ROWS,
    spot: SceneSpot? = null,
    picked: Furniture? = null,
    overlay: @Composable SceneScope.() -> Unit = {},
    content: @Composable SceneScope.() -> Unit = {},
) = HouseScene(
    rows = rows,
    floorRows = SceneFrame.CABIN_FLOOR_ROWS,
    picture = { frame ->
        val shown = remember(cabin, picked) { cabin.without(picked) }
        remember(shown, conditions, frame, picked) {
            cabinPicture(shown, conditions, frame, guide = picked?.spot)
        }
    },
    cover = { frame -> rememberCabinCover(cabin, spot, frame, picked) },
    modifier = modifier,
    isBedInUse = spot != null && spot == cabin.bedSpot,
    highlight = { frame ->
        val piece = picked?.let { cabin[it] }
        val dye = picked?.let(cabin::dyeOf) ?: Dye.None
        val room = remember(cabin, picked) { cabin.without(picked) }
        val isNight = conditions.light == SceneLight.Night
        val steams = HouseEffect.Steam in conditions.effects
        remember(piece, dye, room, isNight, steams, frame) {
            piece?.let {
                val lamp = if (isNight) room.lampFrom(it) else null
                highlightOf(it, frame, lamp, steams = steams, dye = dye)
            }
        }
    },
    overlay = overlay,
    content = content,
)

/** Remembers the furniture of [cabin] that is closer than [spot], without [picked]. */
@Composable
internal fun rememberCabinCover(
    cabin: Cabin,
    spot: SceneSpot?,
    frame: SceneFrame,
    picked: Furniture? = null,
): SceneCover? {
    val closer = remember(cabin, spot, picked) { spot?.let { cabin.coverAt(it, picked) } }
    return remember(closer, frame) {
        closer?.let { SceneCover(frame, it.movements) { tick -> draw(it, tick) } }
    }
}

/**
 * Returns how high [CabinScene] is across [width] if nothing limits its height. A [YardScene] is as
 * high.
 */
@Composable
fun houseSceneHeight(width: Dp): Dp = with(LocalDensity.current) {
    SceneFrame(width.roundToPx(), SceneFrame.DEFAULT_ROWS, SceneFrame.CABIN_FLOOR_ROWS)
        .heightPx.toDp()
}

/**
 * Returns what of this room to paint behind [picked]. The piece itself is drawn on top, so it is
 * left out, and so is its colour: the room then stays the same however the piece is changed.
 */
private fun Cabin.without(picked: Furniture?): Cabin =
    if (picked == null) this else putAway(picked).copy(colors = colors - picked)

internal fun cabinPicture(
    cabin: Cabin,
    conditions: SceneConditions,
    frame: SceneFrame,
    guide: FurnitureSpot? = null,
): ScenePicture {
    val tables = SceneTables.indoors(conditions.light)
    return ScenePicture(
        area = frame.area,
        tables = tables,
        movements = movementsOf(cabin),
        effects = cabinEffects(conditions, tables, cabin.steamSources()),
        bed = cabin.bed?.area,
        paint = { tick, isBedInUse ->
            drawCabin(cabin, conditions, tick, isBedInUse, guide)
        },
    )
}

/** Returns what paints the effects of a room in [conditions], or null if there are none. */
internal fun cabinEffects(
    conditions: SceneConditions,
    tables: SceneTables,
    steamSources: List<SteamSource>,
): ((SceneCanvas) -> EffectPainter)? = if (conditions.effects.isEmpty()) {
    null
} else {
    { canvas ->
        EffectPainter(
            canvas = canvas,
            tables = tables,
            fog = SceneMaterials.inFog(conditions.light),
            area = EffectArea.window(),
            conditions = conditions,
            steamSources = steamSources,
        )
    }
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
