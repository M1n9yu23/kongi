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

import android.graphics.Bitmap
import android.graphics.Color
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTestConfig
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import assertk.assertThat
import assertk.assertions.isEqualTo
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.house.model.Furniture
import com.debugyu.kongi.domain.house.model.PlacedFurniture
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import androidx.compose.ui.graphics.Color as ComposeColor

/** The bitmap against the composable it stands in for, pixel by pixel, with a white block for Kongi. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = ScreenshotDevice.QUALIFIERS)
class SmallCabinBitmapTest {
    @get:Rule val composeRule =
        createComposeRule(ComposeUiTestConfig(effectContext = AnimationsOff))

    private val night = SceneConditions(SceneLight.Night)
    private val sitter =
        Bitmap.createBitmap(SITTER_SIZE, SITTER_SIZE, Bitmap.Config.ARGB_8888)
            .apply { eraseColor(Color.WHITE) }

    private fun assertLooksLikeTheScene(cabin: Cabin, spot: SceneSpot, widthPx: Int) {
        composeRule.setContent {
            SmallCabinScene(
                cabin = cabin,
                conditions = night,
                spot = spot,
                rows = ROWS,
                modifier = Modifier
                    .testTag(SCENE)
                    .width(with(LocalDensity.current) { widthPx.toDp() }),
            ) {
                Box(
                    modifier = Modifier
                        .at(spot)
                        .size(artPixelSize * SITTER_SIZE)
                        .drawBehind { drawRect(ComposeColor.White) },
                )
            }
        }
        val scene = composeRule.onNodeWithTag(SCENE).captureToImage().asAndroidBitmap()

        val bitmap = bitmapOf(cabin, spot, widthPx)

        assertThat(bitmap.width to bitmap.height).isEqualTo(scene.width to scene.height)
        assertThat(bitmap.differencesFrom(scene)).isEqualTo(0)
    }

    private fun bitmapOf(
        cabin: Cabin,
        spot: SceneSpot,
        widthPx: Int,
        maxHeightPx: Int = Int.MAX_VALUE,
    ) = smallCabinBitmap(cabin, night, spot, sitter, widthPx, ROWS, maxHeightPx)

    @Test
    fun bitmap_someoneOnTheRug_looksLikeTheScene() =
        assertLooksLikeTheScene(Cabin.Default, Cabin.Default.seatSpot, widthPx = 454)

    @Test
    fun bitmap_someoneInBedOnASmallWatch_looksLikeTheScene() {
        val cabin = Cabin.Default.put(PlacedFurniture(Furniture.Bed, column = 0, row = 8))

        assertLooksLikeTheScene(cabin, checkNotNull(cabin.bedSpot), widthPx = 384)
    }

    @Test
    fun bitmap_lessHeight_leavesOutRowsAtTheTop() {
        val spot = Cabin.Default.seatSpot
        val whole = bitmapOf(Cabin.Default, spot, widthPx = 454)

        val low = bitmapOf(Cabin.Default, spot, widthPx = 454, maxHeightPx = 200)

        // 66 whole art pixels of 3 px.
        assertThat(low.height).isEqualTo(198)
        val lowest = Bitmap.createBitmap(whole, 0, whole.height - 198, 454, 198)
        assertThat(low.differencesFrom(lowest)).isEqualTo(0)
    }

    private fun Bitmap.differencesFrom(other: Bitmap): Int =
        pixels().zip(other.pixels()).count { (one, another) -> one != another }

    private fun Bitmap.pixels(): List<Int> =
        IntArray(width * height).also { getPixels(it, 0, width, 0, 0, width, height) }.toList()

    private companion object {
        const val SCENE = "scene"
        const val ROWS = 100
        const val SITTER_SIZE = 24
    }
}
