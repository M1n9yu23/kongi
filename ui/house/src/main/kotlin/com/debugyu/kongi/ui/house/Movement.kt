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

/**
 * A part of a scene that moves by itself: whatever is within [columns] and [rows] changes every
 * [ticks] ticks and stays the same in between.
 *
 * Knowing where and when the picture changes lets a scene repaint that part only, and sleep until
 * the next change.
 */
internal data class Movement(val columns: IntRange, val rows: IntRange, val ticks: Int) {

    /** Whether the picture at [tick] differs from the one at [earlier]. */
    fun hasMoved(earlier: Int, tick: Int): Boolean = earlier / ticks != tick / ticks

    /** Returns the first tick after [tick] at which the picture changes. */
    fun nextChangeAfter(tick: Int): Int = (tick / ticks + 1) * ticks

    /** Returns this movement as far as it is within [columns] and [rows], or null if it is not. */
    fun within(columns: IntRange, rows: IntRange): Movement? {
        val visible = copy(
            columns = this.columns.intersectedWith(columns),
            rows = this.rows.intersectedWith(rows),
        )
        return visible.takeUnless { it.columns.isEmpty() || it.rows.isEmpty() }
    }

    fun movedBy(columns: Int, rows: Int): Movement = copy(
        columns = this.columns.first + columns..this.columns.last + columns,
        rows = this.rows.first + rows..this.rows.last + rows,
    )
}

private fun IntRange.intersectedWith(other: IntRange): IntRange =
    maxOf(first, other.first)..minOf(last, other.last)
