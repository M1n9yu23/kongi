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
 * A part of a scene that moves by itself: whatever is within [area] changes every [ticks] ticks and
 * stays the same in between.
 *
 * Knowing where and when the picture changes lets a scene repaint that part only, and sleep until
 * the next change.
 */
internal data class Movement(val area: SceneArea, val ticks: Int) {

    constructor(columns: IntRange, rows: IntRange, ticks: Int) :
        this(SceneArea(columns, rows), ticks)

    /** Whether the picture at [tick] differs from the one at [earlier]. */
    fun hasMoved(earlier: Int, tick: Int): Boolean = earlier / ticks != tick / ticks

    /** Returns this movement as far as it is within [columns] and [rows], or null if it is not. */
    fun within(columns: IntRange, rows: IntRange): Movement? =
        area.within(columns, rows)?.let { copy(area = it) }

    fun movedBy(columns: Int, rows: Int): Movement = copy(area = area.movedBy(columns, rows))
}

/**
 * Returns the first tick after [tick] at which something that changes every so many ticks, for one
 * of these numbers of them, does so. Returns null if there are none.
 */
internal fun Set<Int>.nextChangeAfter(tick: Int): Int? = minOfOrNull { (tick / it + 1) * it }
