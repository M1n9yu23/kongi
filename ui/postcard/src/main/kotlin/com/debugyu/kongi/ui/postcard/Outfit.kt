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
import com.debugyu.kongi.domain.pet.model.KongiStage

/** What Kongi puts on for a trip. */
internal enum class Outfit {
    StrawHat,
    Scarf,
    ;

    /** Returns this in the size of Kongi at [stage]. */
    fun garmentFor(stage: KongiStage): Garment = when (this) {
        StrawHat -> when (stage) {
            KongiStage.Newborn -> StrawHatArt.Newborn
            KongiStage.Baby -> StrawHatArt.Baby
            KongiStage.Little -> StrawHatArt.Little
            KongiStage.Young -> StrawHatArt.Young
            KongiStage.Grown -> StrawHatArt.Grown
        }

        Scarf -> when (stage) {
            KongiStage.Newborn -> ScarfArt.Newborn
            KongiStage.Baby -> ScarfArt.Baby
            KongiStage.Little -> ScarfArt.Little
            KongiStage.Young -> ScarfArt.Young
            KongiStage.Grown -> ScarfArt.Grown
        }
    }
}

/**
 * An [Outfit] in one size, in the symbols of [PostcardColors]. Its top left pixel is at column [left]
 * and row [top] of the picture of Kongi, and it may reach below that picture.
 */
internal class Garment(val left: Int, val top: Int, art: String) {
    val grid: PixelGrid = PixelGrid.parse(art)
}
