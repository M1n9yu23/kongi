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

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import com.debugyu.kongi.core.pixelart.PixelScale

/**
 * The size of a [PostcardFront] on one screen. Everything in it is a whole number of device pixels:
 * [artPixel], and the [unit] its lines are thick, [frameUnits] of which lie between the edge of the
 * card and its picture.
 */
@Immutable
@ConsistentCopyVisibility
data class PostcardFrontSize internal constructor(
    val width: Dp,
    val height: Dp,
    internal val artPixel: Dp,
    internal val unit: Dp,
    internal val frameUnits: Int,
) {
    companion object {
        /** From the edge of a card to its picture: a line, the paper, and a line. */
        const val FRAME_UNITS: Int = 6

        /**
         * Returns the largest front with art pixels of [artPixelSize] or less, and a frame of
         * [frameUnits] times [unit], within [maxWidth] and [maxHeight].
         */
        fun within(
            maxWidth: Dp,
            maxHeight: Dp,
            artPixelSize: Dp,
            unit: Dp,
            density: Density,
            frameUnits: Int = FRAME_UNITS,
        ): PostcardFrontSize = with(density) {
            val unitPx = PixelScale.unitPx(unit, this)
            val framePx = frameUnits * unitPx
            val scale = PixelScale.fit(
                artWidth = PostcardPictureDefaults.WIDTH,
                artHeight = PostcardPictureDefaults.HEIGHT,
                preferred = PixelScale.unitPx(artPixelSize, this),
                maxWidth = maxWidth.roundToPx() - 2 * framePx,
                maxHeight = maxHeight.roundToPx() - 2 * framePx,
            )
            sizeOf(scale, unitPx, frameUnits)
        }

        /** Returns the front with art pixels of [artPixelSize], rounded down to device pixels. */
        fun exactly(
            artPixelSize: Dp,
            unit: Dp,
            density: Density,
            frameUnits: Int = FRAME_UNITS,
        ): PostcardFrontSize = with(density) {
            sizeOf(
                scale = PixelScale.unitPx(artPixelSize, this),
                unitPx = PixelScale.unitPx(unit, this),
                frameUnits = frameUnits,
            )
        }

        private fun Density.sizeOf(scale: Int, unitPx: Int, frameUnits: Int): PostcardFrontSize {
            val framePx = frameUnits * unitPx
            return PostcardFrontSize(
                width = (PostcardPictureDefaults.WIDTH * scale + 2 * framePx).toDp(),
                height = (PostcardPictureDefaults.HEIGHT * scale + 2 * framePx).toDp(),
                artPixel = scale.toDp(),
                unit = unitPx.toDp(),
                frameUnits = frameUnits,
            )
        }
    }
}
