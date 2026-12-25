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
import com.debugyu.kongi.domain.house.model.PlacedItem

/**
 * The light a thing gives, its middle [column] columns from the thing's left edge and [height] rows
 * above its lowest row.
 */
internal class ItemLight(val column: Int, val height: Int, val glow: Glow)

/** Returns what of these gives light at night, and which. */
internal fun List<PlacedItem>.lights(): Map<PlacedItem, ItemLight> =
    mapNotNull { placed -> placed.item.look.light?.let { placed to it } }.toMap()

/**
 * Lights what is around everything in [lights]. A rug is lit all over, since the sparse dots at the
 * edge of a light would spoil its pattern.
 */
internal fun SceneCanvas.light(lights: Map<PlacedItem, ItemLight>) =
    lights.forEach { (placed, light) ->
        light(light.columnOn(placed), placed.row - light.height, light.glow)
        if (placed.item == Furniture.Rug) lightAll(placed.area.columns, placed.area.rows)
    }

/** Returns [lights] alone, to shine on a scene as [SceneCanvas.lamp], or null if there are none. */
internal fun lampOf(lights: Map<PlacedItem, ItemLight>): SceneCanvas? {
    if (lights.isEmpty()) return null
    val area = lights.map { (placed, light) -> light.areaAround(placed) }
        .reduce(SceneArea::joinedWith)
    return SceneCanvas(area.columns, area.rows).apply { light(lights) }
}

private fun ItemLight.areaAround(placed: PlacedItem): SceneArea {
    val column = columnOn(placed)
    val row = placed.row - height
    return SceneArea(
        columns = column - glow.columns until column + glow.columns,
        rows = row - glow.rows until row + glow.rows,
    )
}

private fun ItemLight.columnOn(placed: PlacedItem): Int =
    placed.column + if (placed.flipped) placed.area.width - column else column
