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
 * show only through the window.
 *
 * Fills the width it is given, which decides how many whole device pixels one art pixel covers, and
 * is [rows] art pixels high. A wider screen shows more of the room on both sides, and more [rows]
 * show more wall. The picture itself is decoration that accessibility services skip.
 *
 * [content] is drawn on top, where [SceneScope] places each child on the floor; this is where Kongi
 * goes, so that nothing in the scene ever covers it.
 */
@Composable
fun CabinScene(
    cabin: Cabin,
    conditions: SceneConditions,
    modifier: Modifier = Modifier,
    rows: Int = SceneFrame.DEFAULT_ROWS,
    content: @Composable SceneScope.() -> Unit = {},
) = HouseScene(
    rows = rows,
    floorRows = SceneFrame.CABIN_FLOOR_ROWS,
    image = { frame ->
        remember(cabin, conditions, frame) {
            val materials = SceneMaterials.indoors(conditions.light)
            sceneImage(frame, conditions.light, materials) { drawCabin(cabin, conditions) }
        }
    },
    modifier = modifier,
    content = content,
)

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
