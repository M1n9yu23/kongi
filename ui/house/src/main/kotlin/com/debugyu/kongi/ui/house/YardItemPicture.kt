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

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.pixelart.PixelScale
import com.debugyu.kongi.core.pixelart.PixelSprite
import com.debugyu.kongi.domain.house.model.YardItem

/**
 * A framed picture of [item] on a lawn under a plain sky, for a list to choose from. As large as a
 * [FurniturePicture], and like it in daytime colours, dimmed around the item for a screen that is
 * dark with [onDark]. An item too tall for the frame is drawn in smaller art pixels.
 */
@Composable
fun YardItemPicture(
    item: YardItem,
    artPixelSize: Dp,
    onDark: Boolean,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        PixelSprite(
            sheet = remember(onDark) { FurniturePictureArt.yardFrame(onDark) },
            artPixelSize = artPixelSize,
            contentDescription = null,
        )
        PixelSprite(
            sheet = remember(item) { FurniturePictureArt.sheetOf(item) },
            artPixelSize = artPixelSize,
            contentDescription = null,
            modifier = Modifier.standingInFrame(
                artPixelSize = artPixelSize,
                lowestRow = if (item == YardItem.Pond) {
                    YardPictureArt.LYING_ROW
                } else {
                    FurniturePictureArt.STANDING_ROW
                },
            ),
        )
    }
}

/** Takes the size of the frame and puts the item in the middle of it, down to [lowestRow]. */
private fun Modifier.standingInFrame(artPixelSize: Dp, lowestRow: Int): Modifier =
    layout { measurable, constraints ->
        val cell = PixelScale.fit(
            artWidth = FurniturePictureArt.WIDTH,
            artHeight = FurniturePictureArt.HEIGHT,
            preferred = PixelScale.unitPx(artPixelSize, this),
            maxWidth = constraints.maxWidth,
            maxHeight = constraints.maxHeight,
        )
        val width = FurniturePictureArt.WIDTH * cell
        val item = measurable.measure(
            Constraints(maxWidth = width, maxHeight = YardPictureArt.MOST_ROWS * cell),
        )
        layout(width, FurniturePictureArt.HEIGHT * cell) {
            item.place((width - item.width) / 2, (lowestRow + 1) * cell - item.height)
        }
    }

private object YardPictureArt {
    /** A pond lies on the lawn, closer than things stand. */
    const val LYING_ROW = 40

    /** The tallest an item can be, in the frame's art pixels. */
    const val MOST_ROWS = 35
}

@Preview
@Composable
private fun YardItemPicturePreview() {
    Row {
        YardItemPicture(item = YardItem.Swing, artPixelSize = 2.dp, onDark = false)
        YardItemPicture(item = YardItem.Pond, artPixelSize = 2.dp, onDark = true)
    }
}
