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
import com.debugyu.kongi.domain.house.model.YardBackdrop

/**
 * A small picture of [backdrop] in [light], with nothing of the yard in front of it, for a list to
 * choose from. It fills the width it is given, is half as high, and stands still. Decorative:
 * accessibility services skip it.
 */
@Composable
fun BackdropPicture(backdrop: YardBackdrop, light: SceneLight, modifier: Modifier = Modifier) {
    val cutout = remember(backdrop, light) {
        SceneCutout(
            across = 0 until Yard.COLUMNS,
            rows = BackdropTokens.Rows,
            tables = SceneTables.outdoors(light),
            paint = {
                val sun = Yard.Default.copy(backdrop = backdrop).sunIn(SceneConditions(light))
                drawOutdoors(backdrop, light, sun, snowy = false, tick = 0)
            },
        )
    }
    SceneCutoutPicture(cutout, modifier)
}

private object BackdropTokens {
    /** All of it but some of the empty sky. */
    val Rows = -78 until 0
}

@Preview(widthDp = 180)
@Composable
private fun BackdropPicturePreview() = BackdropPicture(YardBackdrop.CherryRiver, SceneLight.Day)
