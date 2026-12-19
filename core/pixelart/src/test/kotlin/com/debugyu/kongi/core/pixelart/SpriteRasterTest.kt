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

package com.debugyu.kongi.core.pixelart

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntOffset
import assertk.assertFailure
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.hasMessage
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import assertk.assertions.isLessThanOrEqualTo
import org.junit.jupiter.api.Test

class SpriteRasterTest {

    private val palette = PixelPalette(mapOf('r' to Color.Red, 'b' to Color.Blue))

    @Test
    fun layout_fourFrames_isTwoByTwo() {
        val layout = SpriteLayout(frameWidth = 3, frameHeight = 2, frameCount = 4)

        assertThat(layout.columns).isEqualTo(2)
        assertThat(layout.rows).isEqualTo(2)
        assertThat(layout.sheetWidth).isEqualTo(6)
        assertThat(layout.sheetHeight).isEqualTo(4)
        assertThat(layout.offsetOf(3)).isEqualTo(IntOffset(3, 2))
    }

    @Test
    fun layout_hundredAndThirtyFrames_staysUnderTextureLimit() {
        val layout = SpriteLayout(frameWidth = 32, frameHeight = 32, frameCount = 130)

        assertThat(layout.columns).isEqualTo(12)
        assertThat(layout.rows).isEqualTo(11)
        assertThat(layout.sheetWidth).isLessThanOrEqualTo(MAX_SAFE_TEXTURE_PX)
        assertThat(layout.sheetHeight).isLessThanOrEqualTo(MAX_SAFE_TEXTURE_PX)
    }

    @Test
    fun layout_frameIndexPastEnd_throws() {
        val layout = SpriteLayout(frameWidth = 1, frameHeight = 1, frameCount = 3)

        assertFailure { layout.offsetOf(3) }.isInstanceOf<IllegalArgumentException>()
    }

    @Test
    fun rasterize_twoFrames_placesThemSideBySideWithTransparentGaps() {
        val frames = listOf(PixelGrid.parse("r."), PixelGrid.parse(".b"))
        val layout = SpriteLayout(frameWidth = 2, frameHeight = 1, frameCount = 2)

        val pixels = rasterize(frames, palette, layout)

        assertThat(pixels.toList()).containsExactly(RED, 0, 0, BLUE)
    }

    @Test
    fun rasterize_threeFrames_leavesUnusedCellTransparent() {
        val frames = List(3) { PixelGrid.parse("r") }
        val layout = SpriteLayout(frameWidth = 1, frameHeight = 1, frameCount = 3)

        val pixels = rasterize(frames, palette, layout)

        assertThat(pixels.toList()).containsExactly(RED, RED, RED, 0)
    }

    @Test
    fun rasterize_framesOfDifferentSize_namesTheFrame() {
        val frames = listOf(PixelGrid.parse("r"), PixelGrid.parse("rz"))
        val layout = SpriteLayout(frameWidth = 1, frameHeight = 1, frameCount = 2)

        assertFailure { rasterize(frames, palette, layout) }
            .isInstanceOf<IllegalArgumentException>()
            .hasMessage("Frame 1 is 2x1, but frames are 1x1")
    }

    @Test
    fun rasterize_symbolMissingFromPalette_throws() {
        val frames = listOf(PixelGrid.parse("r\nz"))
        val layout = SpriteLayout(frameWidth = 1, frameHeight = 2, frameCount = 1)

        assertFailure { rasterize(frames, palette, layout) }
            .isInstanceOf<IllegalArgumentException>()
            .hasMessage("Frame 0 has 'z' at (0, 1), which the palette does not map")
    }

    @Test
    fun palette_mappingTransparentSymbol_throws() {
        assertFailure { PixelPalette(mapOf(PixelGrid.TRANSPARENT to Color.Red)) }
            .isInstanceOf<IllegalArgumentException>()
    }

    private companion object {
        const val RED = 0xFFFF0000.toInt()
        const val BLUE = 0xFF0000FF.toInt()
        const val MAX_SAFE_TEXTURE_PX = 4096
    }
}
