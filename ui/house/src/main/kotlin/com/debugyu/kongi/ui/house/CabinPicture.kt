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
import com.debugyu.kongi.domain.house.model.CabinFloor
import com.debugyu.kongi.domain.house.model.CabinWallpaper

/**
 * A small picture of the wall and the floor of [cabin] in [light], for a list to choose from. The
 * furniture is left out. It fills the width it is given, is half as high, and stands still.
 * Decorative: accessibility services skip it.
 */
@Composable
fun CabinPicture(cabin: Cabin, light: SceneLight, modifier: Modifier = Modifier) {
    val cutout = remember(cabin, light) {
        SceneCutout(
            across = 0 until Cabin.COLUMNS,
            rows = CabinPictureTokens.Rows,
            tables = SceneTables.indoors(light),
            paint = { drawCabin(cabin.copy(furniture = emptyList()), SceneConditions(light)) },
        )
    }
    SceneCutoutPicture(cutout, modifier)
}

private object CabinPictureTokens {
    /** From the middle of the window down to where the pattern of every floor shows. */
    val Rows = -46 until 32
}

@Preview(widthDp = 180)
@Composable
private fun CabinPicturePreview() = CabinPicture(
    cabin = Cabin.Default.copy(
        wallpaper = CabinWallpaper.Clouds,
        floor = CabinFloor.CheckedTiles,
    ),
    light = SceneLight.Day,
)
