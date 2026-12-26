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

import com.debugyu.kongi.domain.house.model.Yard
import kotlin.math.floor
import kotlin.math.roundToInt

/**
 * How a scene [rowCount] art pixels high, [floorRows] of them floor, fits a screen [widthPx] device
 * pixels wide.
 *
 * One art pixel covers [cellPx] device pixels, the whole number that brings the columns [across] the
 * scene closest to the width, but at least [minCellPx]. What is left over is shared between the two
 * sides: a wider screen shows more columns, and a narrower one cuts the outermost ones. Where that
 * would cut some of the columns [inView], the scene moves aside by as many whole ones as it takes.
 */
internal data class SceneFrame(
    val widthPx: Int,
    val rowCount: Int,
    val floorRows: Int,
    private val across: IntRange = 0 until Yard.COLUMNS,
    private val minCellPx: Int = 1,
    private val inView: IntRange? = null,
) {

    val cellPx: Int = (widthPx.toFloat() / across.count()).roundToInt().coerceAtLeast(minCellPx)

    val heightPx: Int = rowCount * cellPx

    private val leftPx: Int = run {
        val centred = (widthPx - across.count() * cellPx).floorDiv(2) - across.first * cellPx
        centred + (inView?.let { columnsAside(it, centred) } ?: 0) * cellPx
    }

    /** The columns that are at least partly on the screen. */
    val columns: IntRange =
        (-leftPx).floorDiv(cellPx)..(widthPx - 1 - leftPx).coerceAtLeast(0).floorDiv(cellPx)

    /** The rows, ending with the closest row of the floor: a taller scene shows more sky or wall. */
    val rows: IntRange = (floorRows - rowCount) until floorRows

    /** Everything of the scene that is at least partly on the screen. */
    val area: SceneArea get() = SceneArea(columns, rows)

    /**
     * Returns this frame without the rows at the top that do not fit in [maxHeightPx]. The floor
     * always stays whole.
     */
    fun cutTo(maxHeightPx: Int): SceneFrame =
        copy(rowCount = minOf(rowCount, maxOf(floorRows, maxHeightPx / cellPx)))

    /** Returns the distance from the left edge of the screen to [column]. */
    fun columnPx(column: Int): Int = leftPx + column * cellPx

    /** Returns the distance from the top of the scene to [row]. */
    fun rowPx(row: Int): Int = (row - rows.first) * cellPx

    /** Returns the column [px] device pixels from the left edge of the screen. */
    fun columnAt(px: Float): Int = floor((px - leftPx) / cellPx).toInt()

    /** Returns the row [px] device pixels from the top of the scene. */
    fun rowAt(px: Float): Int = floor(px / cellPx).toInt() + rows.first

    /** Returns how many columns to the right [columns] are out of view with column 0 at [leftPx]. */
    private fun columnsAside(columns: IntRange, leftPx: Int): Int {
        val before = -(leftPx + columns.first * cellPx)
        val after = leftPx + (columns.last + 1) * cellPx - widthPx
        return when {
            before > 0 -> wholeCells(before)
            after > 0 -> -wholeCells(after)
            else -> 0
        }
    }

    /** Returns how many whole cells it takes to cover [px]. */
    private fun wholeCells(px: Int): Int = (px + cellPx - 1) / cellPx

    companion object {
        /** Rows of the yard in front of its back edge. */
        const val YARD_FLOOR_ROWS = 50

        /** Rows of the cabin's floor in front of the wall. */
        const val CABIN_FLOOR_ROWS = 44

        /** The height the scenes are composed for. */
        const val DEFAULT_ROWS = 136
    }
}
