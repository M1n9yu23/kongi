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

import com.debugyu.kongi.core.pixelart.PixelGrid
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.ui.pet.KongiPicture

/**
 * One picture of a place in one season, painted in [PostcardColors], and Kongi in it.
 *
 * Unlike the scenes of Kongi's house, it names colours and not materials: it is one moment, and the
 * light in it never changes. The top left pixel is plain sky, so that the picture can be made taller
 * by adding rows of it on top.
 *
 * @property column the column just right of Kongi's middle.
 * @property row the row Kongi sits on.
 * @property outfit what Kongi wears, or null for nothing.
 * @param art the picture without Kongi, [WIDTH] by [HEIGHT].
 */
internal class PostcardScene(
    val column: Int,
    val row: Int,
    val mood: KongiMood,
    val outfit: Outfit? = null,
    art: String,
) {
    private val background: PixelGrid by lazy { PixelGrid.parse(art) }

    /** Returns the picture with Kongi at [stage] in it. */
    fun draw(stage: KongiStage): PixelGrid {
        val left = column - KongiPicture.MIDDLE_COLUMN
        val top = row - KongiPicture.SEAT_ROW
        val withKongi = background.overlay(KongiPicture.of(stage, mood), x = left, y = top)
        val garment = outfit?.garmentFor(stage) ?: return withKongi
        return withKongi.overlay(garment.grid, x = left + garment.left, y = top + garment.top)
    }

    companion object {
        /** Art pixels in each row of a picture. */
        const val WIDTH = PostcardPictureDefaults.WIDTH

        /** Rows of a picture. */
        const val HEIGHT = PostcardPictureDefaults.HEIGHT
    }
}
