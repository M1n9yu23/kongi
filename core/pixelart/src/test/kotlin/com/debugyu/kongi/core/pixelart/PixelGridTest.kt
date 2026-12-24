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

import assertk.assertFailure
import assertk.assertThat
import assertk.assertions.hasMessage
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import org.junit.jupiter.api.Test

class PixelGridTest {

    @Test
    fun parse_indentedRawString_dropsIndentAndBlankEdges() {
        val grid = PixelGrid.parse(
            """
            .ab
            c..
            """,
        )

        assertThat(grid.width).isEqualTo(3)
        assertThat(grid.height).isEqualTo(2)
        assertThat(grid[0, 0]).isEqualTo('.')
        assertThat(grid[2, 0]).isEqualTo('b')
        assertThat(grid[0, 1]).isEqualTo('c')
    }

    @Test
    fun parse_singlePixel_isOneByOne() {
        val grid = PixelGrid.parse("x")

        assertThat(grid.width).isEqualTo(1)
        assertThat(grid.height).isEqualTo(1)
        assertThat(grid[0, 0]).isEqualTo('x')
    }

    @Test
    fun parse_blankText_throws() {
        assertFailure { PixelGrid.parse("   \n  ") }
            .isInstanceOf<IllegalArgumentException>()
    }

    @Test
    fun parse_raggedRows_namesTheRow() {
        assertFailure { PixelGrid.parse("abc\nab") }
            .isInstanceOf<IllegalArgumentException>()
            .hasMessage("Row 1 is 2 pixels wide, but row 0 is 3")
    }

    @Test
    fun parse_spaceInsideRow_throws() {
        assertFailure { PixelGrid.parse("a b\nabc") }
            .isInstanceOf<IllegalArgumentException>()
            .hasMessage("Row 0 has whitespace at column 1")
    }

    @Test
    fun get_outsideGrid_throws() {
        val grid = PixelGrid.parse("ab")

        assertFailure { grid[2, 0] }.isInstanceOf<IllegalArgumentException>()
        assertFailure { grid[0, 1] }.isInstanceOf<IllegalArgumentException>()
        assertFailure { grid[-1, 0] }.isInstanceOf<IllegalArgumentException>()
    }

    @Test
    fun mirrored_everyRow_readsRightToLeft() {
        val grid = PixelGrid.parse("abc\n.de")

        val mirrored = grid.mirrored()

        val rows = List(mirrored.height) { y ->
            List(mirrored.width) { x -> mirrored[x, y] }.joinToString(separator = "")
        }
        assertThat(rows).isEqualTo(listOf("cba", "ed."))
    }

    @Test
    fun blank_isAllEmptyPixels() {
        val grid = PixelGrid.blank(width = 3, height = 2)

        assertThat(grid.width).isEqualTo(3)
        assertThat(grid.height).isEqualTo(2)
        assertThat(grid.rows()).isEqualTo(listOf("...", "..."))
    }

    @Test
    fun blank_zeroSide_throws() {
        assertFailure { PixelGrid.blank(width = 0, height = 2) }
            .isInstanceOf<IllegalArgumentException>()
    }

    @Test
    fun overlay_emptyPixelsOfTop_letBottomShowThrough() {
        val bottom = PixelGrid.parse("aaa\naaa")
        val top = PixelGrid.parse("b.\n.b")

        val result = bottom.overlay(top, x = 1, y = 0)

        assertThat(result.rows()).isEqualTo(listOf("aba", "aab"))
    }

    @Test
    fun overlay_topPartlyOutside_dropsTheOutsidePixels() {
        val bottom = PixelGrid.blank(width = 3, height = 2)
        val top = PixelGrid.parse("xy\nzw")

        assertThat(bottom.overlay(top, x = 2, y = 1).rows()).isEqualTo(listOf("...", "..x"))
        assertThat(bottom.overlay(top, x = -1, y = -1).rows()).isEqualTo(listOf("w..", "..."))
    }

    @Test
    fun overlay_leavesBothGridsUnchanged() {
        val bottom = PixelGrid.parse("aa")
        val top = PixelGrid.parse("b")

        bottom.overlay(top)

        assertThat(bottom.rows()).isEqualTo(listOf("aa"))
        assertThat(top.rows()).isEqualTo(listOf("b"))
    }

    private fun PixelGrid.rows(): List<String> =
        (0 until height).map { y -> (0 until width).map { x -> this[x, y] }.joinToString("") }
}
