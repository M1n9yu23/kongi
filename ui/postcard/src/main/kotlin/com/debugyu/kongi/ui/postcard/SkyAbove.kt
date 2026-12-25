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
import com.debugyu.kongi.domain.postcard.model.PostcardPlace
import com.debugyu.kongi.domain.postcard.model.Season

/**
 * What goes on above the top edge of a picture when it is made taller. Plain sky for most of them:
 * their top left pixel, all the way up.
 *
 * @property bamboo the colour of the far bamboo that reaches the top edge, or null without any. It
 *   grows on, so that it does not end in a straight line.
 * @property falling the colours of what fills the whole sky: rain, snow or stars.
 * @property fallingRows how many rows of the picture, from the top, hold nothing else in those
 *   colours. They are repeated upwards, each time moved sideways, so that no pattern shows.
 * @property cutOff the part above the edge of something the edge runs through.
 */
internal class SkyAbove private constructor(
    private val bamboo: Char? = null,
    private val falling: String = "",
    private val fallingRows: Int = 0,
    private val cutOff: CutOff? = null,
) {

    /** Returns [picture] with [rows] rows added on top. */
    fun over(picture: PixelGrid, rows: Int): PixelGrid {
        if (rows <= 0) return picture
        val sky = picture[0, 0]
        val above = List(rows) { y ->
            // Counted upwards from the top edge.
            val height = rows - 1 - y
            CharArray(picture.width) { sky }.also { row ->
                if (bamboo != null) row.growBamboo(bamboo, height)
                if (falling.isNotEmpty()) row.letFall(picture, height)
            }.concatToString()
        }
        val taller = PixelGrid.blank(picture.width, rows + picture.height)
            .overlay(PixelGrid.parse(above.joinToString("\n")))
            .overlay(picture, y = rows)
        return cutOff?.let { taller.overlay(it.art, x = it.column, y = rows - it.art.height) }
            ?: taller
    }

    private fun CharArray.growBamboo(colour: Char, height: Int) {
        val row = FarBamboo.height - 1 - height % FarBamboo.height
        for (x in 0 until FarBamboo.width) {
            if (FarBamboo[x, row] != PixelGrid.TRANSPARENT) this[x] = colour
        }
    }

    private fun CharArray.letFall(picture: PixelGrid, height: Int) {
        val row = fallingRows - 1 - height % fallingRows
        val shift = (height / fallingRows + 1) * SHIFT
        for (x in indices) {
            val symbol = picture[x, row]
            if (symbol in falling) this[(x + shift) % size] = symbol
        }
    }

    private class CutOff(val column: Int, val art: PixelGrid)

    companion object {
        /** Returns what is above the picture of [place] in [season]. */
        fun of(place: PostcardPlace, season: Season): SkyAbove = when (place) {
            PostcardPlace.BambooGrove -> when (season) {
                Season.Spring -> RainyGrove
                Season.Summer -> NightGrove
                Season.Autumn -> AutumnGrove
                Season.Winter -> SnowyGrove
            }

            PostcardPlace.Lakeside -> if (season == Season.Summer) Stars else Plain

            PostcardPlace.SnowyVillage -> SnowyNight

            else -> Plain
        }

        private val Plain = SkyAbove()
        private val RainyGrove = SkyAbove(bamboo = 'H', falling = "Sn", fallingRows = 19)
        private val SnowyGrove = SkyAbove(bamboo = 'H', falling = "n", fallingRows = 19)
        private val NightGrove = SkyAbove(bamboo = '2')
        private val SnowyNight = SkyAbove(falling = "n", fallingRows = 24)
        private val Stars = SkyAbove(falling = "vz", fallingRows = 11)

        /** The top of a maple leaf that is halfway into the picture. */
        private val AutumnGrove = SkyAbove(
            cutOff = CutOff(
                column = 57,
                art = PixelGrid.parse(
                    """
                    ..f..
                    f.f.f
                    """,
                ),
            ),
        )

        /** Shares no factor with the width of a picture, so repeated rows line up late. */
        private const val SHIFT = 31

        /** The stalks behind the grove, with their joints. It meets itself, top to bottom. */
        private val FarBamboo = PixelGrid.parse(
            """
            .####...##.###..##
            .####...##.###..##
            .####...######..##
            .#####..######..##
            .######.##.###..##
            .#############..##
            .#############..##
            .####..###.###..##
            .####.########..##
            .#####.###.###..##
            .####...##.###..##
            .####.####.###..##
            .######.##.###..##
            .#####..##.###..##
            """,
        )
    }
}
