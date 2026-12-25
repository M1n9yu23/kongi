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

import android.graphics.Bitmap
import androidx.compose.ui.graphics.toArgb
import assertk.assertThat
import assertk.assertions.isEqualTo
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import com.debugyu.kongi.core.pixelart.ArtColors
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.domain.postcard.model.PostcardPlace
import com.debugyu.kongi.domain.postcard.model.Season
import com.debugyu.kongi.ui.pet.KongiPicture
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [ScreenshotDevice.SDK])
internal class PostcardBitmapsTest {

    private val art = sceneOf(PostcardPlace.SnowyVillage, Season.Winter).draw(KongiStage.Little)

    private fun wallpaper(width: Int, height: Int) = postcardWallpaper(
        PostcardPlace.SnowyVillage,
        Season.Winter,
        KongiStage.Little,
        width,
        height,
    )

    private val colors = KongiPicture.colors + PostcardColors.added

    private fun colorOf(column: Int, row: Int): Int = colors.getValue(art[column, row]).toArgb()

    /** 1080 pixels are 83 whole art pixels of 13 and one that is cut in two, 6 pixels to a side. */
    @Test
    fun wallpaper_tallPhone_isAsLargeAsTheScreenWithThePictureAtTheBottom() {
        val wallpaper = wallpaper(1080, 2400)

        assertThat(wallpaper.width to wallpaper.height).isEqualTo(1080 to 2400)
        for (column in 0 until PostcardScene.WIDTH) {
            val x = column * 13
            for (row in 0 until PostcardScene.HEIGHT) {
                val y = 2400 - (PostcardScene.HEIGHT - row) * 13 + 6
                assertThat(wallpaper.getPixel(x, y)).isEqualTo(colorOf(column, row))
            }
        }
    }

    /** On a tablet held upright the picture is taller than the screen. */
    @Test
    fun wallpaper_wideScreen_losesTheTopOfThePicture() {
        val wallpaper = wallpaper(1680, 2000)

        assertThat(wallpaper.width to wallpaper.height).isEqualTo(1680 to 2000)
        assertThat(wallpaper.getPixel(10, 1999)).isEqualTo(colorOf(0, PostcardScene.HEIGHT - 1))
        assertThat(wallpaper.getPixel(10, 0)).isEqualTo(colorOf(0, PostcardScene.HEIGHT - 100))
    }

    @Test
    fun front_hasPaperAroundThePicture() {
        val front =
            postcardFrontBitmap(PostcardPlace.SnowyVillage, Season.Winter, KongiStage.Little)
        val ink = ArtColors.Grove.ink.toArgb()
        val paper = ArtColors.Grove.fur.toArgb()

        assertThat(front.width to front.height).isEqualTo(1080 to 1416)
        assertThat(front.diagonal(0..35 step 6)).isEqualTo(
            listOf(ink, paper, paper, paper, paper, ink),
        )
        assertThat(front.getPixel(36, 36)).isEqualTo(colorOf(0, 0))
        assertThat(front.getPixel(1080 - 37, 1416 - 37))
            .isEqualTo(colorOf(PostcardScene.WIDTH - 1, PostcardScene.HEIGHT - 1))
    }

    private fun Bitmap.diagonal(steps: IntProgression): List<Int> = steps.map { getPixel(it, it) }
}
