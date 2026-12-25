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

package com.debugyu.kongi.ui.postcard

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.pixelart.ArtColors
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.domain.postcard.model.PostcardPlace
import com.debugyu.kongi.domain.postcard.model.Season

/**
 * The front of a postcard, [size] large: the [PostcardPicture] from [place] with the paper around it.
 * A postcard is paper, so it looks the same in the dark theme.
 *
 * Decorative, and skipped by accessibility services, when [contentDescription] is null; otherwise
 * usually [postcardDescription].
 */
@Composable
fun PostcardFront(
    place: PostcardPlace,
    season: Season,
    stage: KongiStage,
    size: PostcardFrontSize,
    contentDescription: String?,
    modifier: Modifier = Modifier,
) {
    val paper = ArtColors.Grove.fur
    val ink = ArtColors.Grove.ink
    Box(
        modifier = modifier
            .size(size.width, size.height)
            .drawBehind {
                val unitPx = size.unit.toPx()
                fillInset(ink, inset = 0f)
                fillInset(paper, inset = unitPx)
                fillInset(ink, inset = (size.frameUnits - 1) * unitPx)
            }
            .padding(size.unit * size.frameUnits),
    ) {
        PostcardPicture(
            place = place,
            season = season,
            stage = stage,
            artPixelSize = size.artPixel,
            contentDescription = contentDescription,
        )
    }
}

private fun DrawScope.fillInset(color: Color, inset: Float) = drawRect(
    color = color,
    topLeft = Offset(inset, inset),
    size = Size(size.width - 2 * inset, size.height - 2 * inset),
)

@Preview
@Composable
private fun PostcardFrontPreview() {
    PostcardFront(
        place = PostcardPlace.CountryStation,
        season = Season.Autumn,
        stage = KongiStage.Little,
        size = PostcardFrontSize.exactly(2.dp, unit = 2.dp, density = LocalDensity.current),
        contentDescription = null,
    )
}
