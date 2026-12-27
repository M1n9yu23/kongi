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
import com.debugyu.kongi.domain.house.model.HouseEffect
import com.debugyu.kongi.domain.house.model.Yard
import com.debugyu.kongi.domain.house.model.YardItem

/**
 * The yard of Kongi's house, laid out as [yard] and seen in [conditions].
 *
 * Fills the width it is given, which decides how many whole device pixels one art pixel covers, and
 * is [rows] art pixels high. A wider screen shows more of the yard on both sides, and more [rows]
 * show more sky; one with less room than that shows less of it. The picture itself is decoration
 * that accessibility services skip.
 *
 * The water, the swing, fires and [effects][SceneConditions.effects] move while the scene is on the
 * screen. With animations turned off in the system settings or the battery saver on, it stays still.
 *
 * [content] is drawn on top, where [SceneScope] places each child on the floor; this is where Kongi
 * goes. Pass the place it has as [spot], and whatever stands closer than that covers it; without a
 * spot, nothing does.
 *
 * While the user arranges the yard, pass the item they are at as [picked], and the controls that
 * arrange it as [overlay], as for a [CabinScene]. [content] on the deck stays in front of it.
 */
@Composable
fun YardScene(
    yard: Yard,
    conditions: SceneConditions,
    modifier: Modifier = Modifier,
    rows: Int = SceneFrame.DEFAULT_ROWS,
    spot: SceneSpot? = null,
    picked: YardItem? = null,
    overlay: @Composable SceneScope.() -> Unit = {},
    content: @Composable SceneScope.() -> Unit = {},
) = HouseScene(
    rows = rows,
    floorRows = SceneFrame.YARD_FLOOR_ROWS,
    picture = { frame ->
        val shown = remember(yard, picked) { yard.without(picked) }
        remember(shown, conditions, frame, picked != null) {
            yardPicture(shown, conditions, frame, hasGuide = picked != null)
        }
    },
    cover = { frame ->
        remember(yard, conditions, spot, frame, picked) {
            spot?.let {
                SceneCover(frame, yard.movementsInFrontOf(it, picked)) { tick ->
                    drawInFrontOf(it, yard, conditions, tick, picked)
                }
            }
        }
    },
    modifier = modifier,
    highlight = { frame ->
        val item = picked?.let { yard[it] }
        val isNight = conditions.light == SceneLight.Night
        val snowy = yard.isSnowy(conditions)
        remember(item, isNight, snowy, frame) {
            item?.let {
                val lamp = if (isNight) lampOf(listOf(it).lights()) else null
                highlightOf(it, frame, lamp, snowy)
            }
        }
    },
    overlay = overlay,
    content = content,
)

/** Returns what of this yard to paint behind [picked], which is drawn on top. */
private fun Yard.without(picked: YardItem?): Yard = if (picked == null) this else putAway(picked)

internal fun yardPicture(
    yard: Yard,
    conditions: SceneConditions,
    frame: SceneFrame,
    hasGuide: Boolean = false,
): ScenePicture {
    val tables = SceneTables.outdoors(conditions.light)
    return ScenePicture(
        area = frame.area,
        tables = tables,
        movements = movementsOf(yard, frame.columns),
        effects = yardEffects(yard, conditions, tables),
        paint = { tick, _ -> drawYard(yard, conditions, tick, hasGuide) },
    )
}

/** Returns what paints the effects of [yard] in [conditions], or null if it has none. */
internal fun yardEffects(
    yard: Yard,
    conditions: SceneConditions,
    tables: SceneTables,
): ((SceneCanvas) -> EffectPainter)? {
    // Dust and steam are only ever indoors.
    val outdoors = conditions.copy(effects = conditions.effects.filterNot { it.isIndoors }.toSet())
    return if (outdoors.effects.isEmpty()) {
        null
    } else {
        { canvas ->
            EffectPainter(
                canvas = canvas,
                tables = tables,
                fog = SceneMaterials.inFog(conditions.light),
                area = EffectArea.yard(canvas),
                conditions = outdoors,
                clearings = yard.clearings(),
            )
        }
    }
}

@Preview
@Composable
private fun YardScenePreview() {
    YardScene(yard = Yard.Default, conditions = SceneConditions(SceneLight.Day))
}

@Preview
@Composable
private fun YardSceneNightPreview() {
    YardScene(yard = Yard.Default, conditions = SceneConditions(SceneLight.Night))
}

@Preview
@Composable
private fun YardSceneSnowPreview() {
    YardScene(
        yard = Yard.Default,
        conditions = SceneConditions(SceneLight.Cloudy, setOf(HouseEffect.Snow)),
    )
}
