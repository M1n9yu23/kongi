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

import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.pixelart.PixelGrid
import com.debugyu.kongi.core.pixelart.PixelSprite
import com.debugyu.kongi.domain.house.model.Snack

/**
 * A framed picture of [snack] on a table, for a list to choose from. As large as a [FurniturePicture]
 * but from twice as close, a snack being so small. It is in daytime colours too, with the wall dimmed
 * for a dark screen with [onDark]. Decorative: accessibility services skip it.
 */
@Composable
fun SnackPicture(snack: Snack, artPixelSize: Dp, onDark: Boolean, modifier: Modifier = Modifier) {
    PixelSprite(
        sheet = remember(snack, onDark) { FurniturePictureArt.sheetOf(snack.art, onDark) },
        artPixelSize = artPixelSize,
        contentDescription = null,
        modifier = modifier,
    )
}

private val Snack.art: PixelGrid
    get() = when (this) {
        Snack.BambooShoot -> SnackArt.BambooShoot
        Snack.Watermelon -> SnackArt.Watermelon
        Snack.SweetPotato -> SnackArt.SweetPotato
        Snack.IcePop -> SnackArt.IcePop
        Snack.StrawberryCake -> SnackArt.StrawberryCake
    }

@Preview
@Composable
private fun SnackPicturePreview() {
    Row {
        SnackPicture(Snack.Watermelon, artPixelSize = 2.dp, onDark = false)
        SnackPicture(Snack.StrawberryCake, artPixelSize = 2.dp, onDark = true)
    }
}
