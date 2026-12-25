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

package com.debugyu.kongi.feature.postcard.impl.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.sp
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.core.pixelart.ArtColors
import com.debugyu.kongi.core.pixelart.PixelFont
import com.debugyu.kongi.core.pixelart.PixelGrid
import com.debugyu.kongi.core.pixelart.PixelPalette
import com.debugyu.kongi.core.pixelart.PixelScale
import com.debugyu.kongi.core.pixelart.PixelSprite
import com.debugyu.kongi.core.pixelart.SpriteSheet
import com.debugyu.kongi.core.pixelart.snappedToFontGrid
import com.debugyu.kongi.core.pixelart.withoutSpareRows
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.domain.postcard.model.PostcardPlace
import com.debugyu.kongi.feature.postcard.impl.R
import com.debugyu.kongi.feature.postcard.impl.model.postmarkRes
import com.debugyu.kongi.ui.pet.KongiPicture
import java.time.LocalDate

/**
 * A stamp with grown Kongi's face, and over its edge the postmark of [place] with the day the
 * postcard was [sentOn]. A picture: its text does not follow the font size setting, and screen
 * readers skip it, because the postcard says both elsewhere.
 */
@Composable
internal fun PostcardStamp(place: PostcardPlace, sentOn: LocalDate, modifier: Modifier = Modifier) {
    val density = LocalDensity.current
    val uiPixel = AppTheme.spacing.uiPixel
    // In whole device pixels, so that the postmark meets the stamp on the same pixel everywhere.
    val unit = remember(density, uiPixel) {
        with(density) { PixelScale.unitPx(uiPixel, this).toDp() }
    }
    // The red of the light theme, the only one dark enough for small letters on paper.
    val postmark = AppTheme.colorScheme.error
    val regular = remember(density) { postmarkStyle(FontWeight.Normal, density) }
    val bold = remember(density) { postmarkStyle(FontWeight.Bold, density) }
    Box(modifier = modifier.clearAndSetSemantics {}) {
        PixelSprite(
            sheet = StampArt.stamp,
            artPixelSize = unit,
            contentDescription = null,
            modifier = Modifier.padding(start = unit * StampArt.STAMP_LEFT),
        )
        Box(
            modifier = Modifier.offset(y = unit * StampArt.POSTMARK_TOP),
            contentAlignment = Alignment.Center,
        ) {
            PixelSprite(
                sheet = remember(postmark) { StampArt.postmark(postmark) },
                artPixelSize = unit,
                contentDescription = null,
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = stringResource(place.postmarkRes),
                    color = postmark,
                    style = bold,
                    maxLines = 1,
                    softWrap = false,
                )
                Text(
                    text = stringResource(
                        R.string.postcard_postmark_date,
                        sentOn.monthValue,
                        sentOn.dayOfMonth,
                    ),
                    color = postmark,
                    style = regular,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}

/** The smallest text of the type scale, at the size it has with the default font size. */
private fun postmarkStyle(weight: FontWeight, density: Density): TextStyle {
    val style = PixelFont.style(StampArt.PostmarkText, weight)
        .snappedToFontGrid(Density(density.density))
    return style.copy(fontSize = style.fontSize / density.fontScale).withoutSpareRows()
}

/** The stamp and the postmark's ring, in the UI's own pixels. */
private object StampArt {
    private const val WIDTH = 32
    private const val HEIGHT = 38

    /** The width of the stamp's border, and the length and depth of a hole along its edge. */
    private const val BORDER = 4
    private const val HOLE = 2

    /** Where Kongi's face is in [KongiPicture], and where it goes on the stamp. */
    private const val FACE_COLUMN = 8
    private const val FACE_ROW = 10
    private const val FACE_WIDTH = 24
    private const val FACE_HEIGHT = 22
    private const val FACE_TOP = 8

    private const val RING_RADIUS = 17

    /** The stamp starts this far right of the postmark, which covers some of its border. */
    const val STAMP_LEFT = 29

    /** The postmark starts this far below the top of the stamp. */
    const val POSTMARK_TOP = 8

    val PostmarkText = 14.sp

    // Letters KongiPicture does not use.
    private const val EDGE = '#'
    private const val PAPER = '_'
    private const val LINE = '*'

    val stamp: SpriteSheet by lazy {
        val face = PixelGrid.blank(FACE_WIDTH, FACE_HEIGHT).overlay(
            KongiPicture.of(KongiStage.Grown, KongiMood.Cheerful),
            x = -FACE_COLUMN,
            y = -FACE_ROW,
        )
        SpriteSheet.of(
            frames = listOf(
                gridOf(WIDTH, HEIGHT, ::stampLetter).overlay(face, x = BORDER, y = FACE_TOP),
            ),
            palette = PixelPalette(
                KongiPicture.colors + mapOf(
                    EDGE to ArtColors.Grove.leaf,
                    PAPER to ArtColors.Grove.cream,
                ),
            ),
        )
    }

    fun postmark(color: Color): SpriteSheet {
        val size = 2 * RING_RADIUS + 1
        return SpriteSheet.of(
            frames = listOf(gridOf(size, size, ::ringLetter)),
            palette = PixelPalette(mapOf(LINE to color)),
        )
    }

    private fun stampLetter(x: Int, y: Int): Char {
        val onSide = x < HOLE || x >= WIDTH - HOLE
        val onEnd = y < HOLE || y >= HEIGHT - HOLE
        return when {
            onEnd && x % (2 * HOLE) < HOLE -> PixelGrid.TRANSPARENT
            onSide && y % (2 * HOLE) < HOLE -> PixelGrid.TRANSPARENT
            x in BORDER until WIDTH - BORDER && y in BORDER until HEIGHT - BORDER -> PAPER
            else -> EDGE
        }
    }

    /** One pixel wide: the band around the radius that every row and column crosses once. */
    private fun ringLetter(x: Int, y: Int): Char {
        val dx = x - RING_RADIUS
        val dy = y - RING_RADIUS
        val distance = dx * dx + dy * dy
        val square = RING_RADIUS * RING_RADIUS
        val isLine = distance >= square - RING_RADIUS * INNER_BAND &&
            distance <= square + RING_RADIUS * OUTER_BAND
        return if (isLine) LINE else PixelGrid.TRANSPARENT
    }

    private const val INNER_BAND = 1.6f
    private const val OUTER_BAND = 0.3f

    private fun gridOf(width: Int, height: Int, letter: (Int, Int) -> Char): PixelGrid =
        PixelGrid.parse(
            (0 until height).joinToString("\n") { y ->
                String(CharArray(width) { x -> letter(x, y) })
            },
        )
}

@Preview(showBackground = true)
@Composable
private fun PostcardStampPreview() {
    AppTheme(darkTheme = false) {
        PostcardStamp(PostcardPlace.SnowyVillage, LocalDate.of(2026, 12, 20))
    }
}
