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

import com.debugyu.kongi.domain.house.model.Furniture
import com.debugyu.kongi.domain.house.model.HouseEffect
import com.debugyu.kongi.domain.house.model.PlacedItem
import com.debugyu.kongi.domain.house.model.YardItem

/**
 * The [picture] of the one piece of a scene the user is arranging, drawn over the scene's own: also
 * over its content, unless [isUnderContent].
 *
 * @property lamp the light the piece throws on the rest of the scene, or null if it gives none.
 */
internal class SceneHighlight(
    val picture: ScenePicture,
    val isUnderContent: Boolean,
    val lamp: SceneCanvas? = null,
)

/**
 * Returns [placed] as it looks while the user arranges it, by daylight whatever the time, in the
 * colours of [dye] and [snowy] if the scene is, or null if none of it is in [frame]. What [steams]
 * goes on doing so. The rug and the deck are under Kongi, who stays on them.
 */
internal fun highlightOf(
    placed: PlacedItem,
    frame: SceneFrame,
    lamp: SceneCanvas?,
    snowy: Boolean = false,
    steams: Boolean = false,
    dye: Dye = Dye.None,
): SceneHighlight? {
    val steam = if (steams) placed.steamSource() else null
    val band = placed.area.grownBy(PICKED_BAND)
    val outline = steam?.let { band.joinedWith(it.area) } ?: band
    // One that hangs brings the cord it hangs from.
    val top = if (placed.item.hasCord) frame.rows.first else outline.rows.first
    val area = outline.copy(rows = top..outline.rows.last).within(frame.columns, frame.rows)
        ?: return null
    val tables = SceneTables(SceneMaterials.of(SceneLight.Day))
    return SceneHighlight(
        picture = ScenePicture(
            area = area,
            tables = tables,
            movements = listOfNotNull(placed.movement()),
            effects = steam?.let {
                val steamOnly = SceneConditions(SceneLight.Day, setOf(HouseEffect.Steam))
                cabinEffects(steamOnly, tables, listOf(it))
            },
            paint = { tick, _ -> drawPicked(placed, tick, snowy, dye) },
        ),
        isUnderContent = placed.item == Furniture.Rug || placed.item == YardItem.Deck,
        lamp = lamp,
    )
}
