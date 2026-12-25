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
import com.debugyu.kongi.domain.house.model.YardBackdrop

/**
 * A small picture of the cabin's window in [light], looking out on [view], for a list to choose from.
 * It fills the width it is given, is half as high, and stands still. Decorative: accessibility
 * services skip it.
 */
@Composable
fun WindowPicture(view: YardBackdrop, light: SceneLight, modifier: Modifier = Modifier) {
    val cutout = remember(view, light) {
        SceneCutout(
            across = WindowTokens.Columns,
            rows = WindowTokens.Rows,
            tables = SceneTables.indoors(light),
            paint = { drawCabin(Cabin(view, furniture = emptyList()), SceneConditions(light)) },
        )
    }
    SceneCutoutPicture(cutout, modifier)
}

private object WindowTokens {
    /** The window in the middle, with as much of the wall as makes the picture twice as wide. */
    val Columns = 14 until 130
    val Rows = -71 until -13
}

@Preview(widthDp = 180)
@Composable
private fun WindowPicturePreview() = WindowPicture(YardBackdrop.SummerSea, SceneLight.Day)
