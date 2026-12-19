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

package com.debugyu.kongi.core.designsystem.icon

import assertk.assertFailure
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.hasSize
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import assertk.assertions.isLessThanOrEqualTo
import assertk.assertions.isNotEmpty
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.MethodSource
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.math.abs

/**
 * Checks the icon drawables against the grid rules. Gradle runs unit tests from the module
 * directory, so the XML sources are read straight from `src/main/res/drawable`.
 */
internal class AppIconTest {

    @Test
    fun drawables_oneFilePerIcon() {
        assertThat(iconFiles()).hasSize(AppIcons.all.size)
        assertThat(AppIcons.all.toSet()).hasSize(AppIcons.all.size)
    }

    @Test
    fun parseCells_oneRowRectangles_coverTheirCells() {
        assertThat(parseCells("M2,7h3v1h-3zM9,0h1v1h-1z")).containsExactly(
            Cell(2, 7),
            Cell(3, 7),
            Cell(4, 7),
            Cell(9, 0),
        )
    }

    @Test
    fun parseCells_fractionalCoordinate_fails() {
        assertFailure { parseCells("M2.5,7h3v1h-3z") }.isInstanceOf<IllegalArgumentException>()
    }

    @Test
    fun parseCells_rectangleTallerThanARow_fails() {
        assertFailure { parseCells("M2,7h3v2h-3z") }.isInstanceOf<IllegalArgumentException>()
    }

    @ParameterizedTest
    @MethodSource("iconFiles")
    fun everyIcon_hasAGridViewportAndATintableFill(file: File) {
        val vector = vector(file)
        val paths = vector.getElementsByTagName("path")

        assertThat(vector.getAttribute("android:viewportWidth")).isEqualTo("${AppIcon.SIZE}")
        assertThat(vector.getAttribute("android:viewportHeight")).isEqualTo("${AppIcon.SIZE}")
        assertThat(paths.length).isEqualTo(1)
        // Opaque black: a tint keeps only the shape, so the icon comes out exactly in the tint.
        assertThat((paths.item(0) as Element).getAttribute("android:fillColor"))
            .isEqualTo("#FF000000")
    }

    @ParameterizedTest
    @MethodSource("iconFiles")
    fun everyIcon_hasInkInsideAOneCellMargin(file: File) {
        val cells = cells(file)
        val inside = 1 until AppIcon.SIZE - 1

        assertThat(cells).isNotEmpty()
        assertThat(cells.filter { it.x !in inside || it.y !in inside }).isEmpty()
    }

    @ParameterizedTest
    @MethodSource("iconFiles")
    fun everyIcon_isCentredWithinHalfACell(file: File) {
        val cells = cells(file)
        val left = cells.minOf { it.x }
        val right = AppIcon.SIZE - 1 - cells.maxOf { it.x }
        val top = cells.minOf { it.y }
        val bottom = AppIcon.SIZE - 1 - cells.maxOf { it.y }

        // The gaps on opposite sides differ by twice the offset, so 1 is half a cell off centre,
        // the closest a shape an even number of cells wide can get.
        assertThat(abs(left - right)).isLessThanOrEqualTo(1)
        assertThat(abs(top - bottom)).isLessThanOrEqualTo(1)
    }

    private data class Cell(val x: Int, val y: Int)

    private fun cells(file: File): List<Cell> {
        val path = vector(file).getElementsByTagName("path").item(0) as Element
        return parseCells(path.getAttribute("android:pathData"))
    }

    /**
     * Turns path data made only of `M x,y h w v1 h-w z` rectangles into the cells they cover, and
     * fails on anything else, so a drawing cannot slip off the grid.
     */
    private fun parseCells(pathData: String): List<Cell> {
        val rectangles = Rectangle.findAll(pathData).toList()
        require(rectangles.joinToString("") { it.value } == pathData) {
            "Path data must be whole-cell rectangles one row high: $pathData"
        }
        return rectangles.flatMap { match ->
            val (x, y, width, back) = match.destructured
            require(width == back) { "Rectangle does not close: ${match.value}" }
            (x.toInt() until x.toInt() + width.toInt()).map { Cell(it, y.toInt()) }
        }
    }

    private fun vector(file: File): Element = DocumentBuilderFactory.newInstance()
        .newDocumentBuilder()
        .parse(file)
        .documentElement

    private companion object {
        val Rectangle = Regex("""M(\d+),(\d+)h(\d+)v1h-(\d+)z""")

        @JvmStatic
        fun iconFiles(): List<File> = File("src/main/res/drawable")
            .listFiles { file -> file.name.startsWith("ic_") && file.extension == "xml" }
            .orEmpty()
            .sortedBy { it.name }
    }
}
