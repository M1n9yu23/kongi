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
import com.debugyu.kongi.domain.house.model.Yard
import com.debugyu.kongi.domain.house.model.YardFence

/**
 * A small picture of the fence and the ground of [yard] in [light], for a list to choose from. What
 * stands in the yard is left out. It fills the width it is given, is half as high, and stands still.
 * Decorative: accessibility services skip it.
 */
@Composable
fun YardPicture(yard: Yard, light: SceneLight, modifier: Modifier = Modifier) {
    val cutout = remember(yard, light) {
        SceneCutout(
            across = 0 until Yard.COLUMNS,
            rows = YardPictureTokens.Rows,
            tables = SceneTables.outdoors(light),
            paint = { drawYard(yard.copy(items = emptyList()), SceneConditions(light)) },
        )
    }
    SceneCutoutPicture(cutout, modifier)
}

private object YardPictureTokens {
    /** From well above the fence to where the path has come out of the gate. */
    val Rows = -38 until 40
}

@Preview(widthDp = 180)
@Composable
private fun YardPicturePreview() =
    YardPicture(Yard.Default.copy(fence = YardFence.WoodenFence), SceneLight.Day)
