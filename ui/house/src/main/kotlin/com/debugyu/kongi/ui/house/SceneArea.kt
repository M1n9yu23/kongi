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

import com.debugyu.kongi.core.pixelart.PixelGrid

/** The pixels of a scene within [columns] and [rows]. */
internal data class SceneArea(val columns: IntRange, val rows: IntRange) {
    val width: Int get() = columns.last - columns.first + 1
    val height: Int get() = rows.last - rows.first + 1

    /** Returns this area as far as it is within [columns] and [rows], or null if it is not. */
    fun within(columns: IntRange, rows: IntRange): SceneArea? = SceneArea(
        columns = this.columns.intersectedWith(columns),
        rows = this.rows.intersectedWith(rows),
    ).takeUnless { it.columns.isEmpty() || it.rows.isEmpty() }

    fun movedBy(columns: Int, rows: Int): SceneArea = SceneArea(
        columns = this.columns.first + columns..this.columns.last + columns,
        rows = this.rows.first + rows..this.rows.last + rows,
    )
}

/**
 * Returns the painted pixels of this canvas as few rectangles that do not overlap: rows painted from
 * the same column to the same column are one.
 */
internal fun SceneCanvas.paintedAreas(): List<SceneArea> {
    val done = mutableListOf<SceneArea>()
    var open = emptyList<SceneArea>()
    for (row in rows) {
        val areas = paintedColumns(row).map { columns ->
            val above = open.find { it.columns == columns }
            SceneArea(columns, rows = (above?.rows?.first ?: row)..row)
        }
        done += open.filter { area -> areas.none { it.columns == area.columns } }
        open = areas
    }
    return done + open
}

/** Returns where [row] of this canvas is painted, from left to right. */
private fun SceneCanvas.paintedColumns(row: Int): List<IntRange> = buildList {
    var start: Int? = null
    for (column in columns) {
        if (get(column, row) != PixelGrid.TRANSPARENT) {
            start = start ?: column
        } else {
            start?.let { add(it until column) }
            start = null
        }
    }
    start?.let { add(it..columns.last) }
}

private fun IntRange.intersectedWith(other: IntRange): IntRange =
    maxOf(first, other.first)..minOf(last, other.last)
