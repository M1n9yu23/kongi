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

package com.debugyu.kongi.ui.pet

import androidx.compose.ui.graphics.Color
import com.debugyu.kongi.core.pixelart.PixelGrid
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage

/**
 * Kongi as art pixels, for a picture that paints it into a scene of its own, such as a postcard.
 *
 * Everything that shows Kongi by itself uses [Kongi] or [kongiBitmap] instead.
 */
object KongiPicture {
    /** The column of [of] just right of Kongi's middle. Kongi is mirror symmetric about its left edge. */
    const val MIDDLE_COLUMN: Int = KongiArt.CANVAS_WIDTH / 2

    /** The row of [of] Kongi sits on, which is its last. */
    const val SEAT_ROW: Int = KongiFrames.SEAT_ROW

    /** The colour of each symbol [of] uses. */
    val colors: Map<Char, Color> get() = KongiArt.colors

    /**
     * Returns Kongi at [stage] and in [mood], at rest and without the grass it sits on elsewhere. The
     * grid is as large at every stage.
     */
    fun of(stage: KongiStage, mood: KongiMood): PixelGrid =
        KongiFrames.of(stage, mood, onGrass = false)[KongiFrames.REST]
}
