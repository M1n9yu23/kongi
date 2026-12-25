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

package com.debugyu.kongi.data.habit

/**
 * The room left between two habits when nothing else decides it. Positions start out as creation
 * times in milliseconds, so this is about a minute, and halving it leaves room for sixteen moves
 * into the same place before other habits have to make way.
 */
private const val POSITION_GAP = 1L shl 16

/**
 * The position of a habit made at [createdAtMillis], after the habit at [last]: its creation time,
 * unless a habit was already moved, or made by a clock running ahead, past that.
 */
internal fun positionAtEnd(createdAtMillis: Long, last: Long?): Long =
    if (last == null || createdAtMillis > last) createdAtMillis else last + POSITION_GAP

/**
 * Returns [this] list of positions, in order, with a new one at [index].
 *
 * The new position lies halfway between its neighbours, so a move changes only the habit that
 * moved, and moves of different habits on two devices can both stand. Only when the neighbours
 * leave no room do the positions after it grow, as few of them as it takes.
 */
internal fun List<Long>.withPositionAt(index: Int): List<Long> {
    val before = getOrNull(index - 1)
    val after = getOrNull(index)
    val inserted = when {
        before == null -> (after ?: 0L) - POSITION_GAP
        after == null || after - before < 2 -> before + POSITION_GAP
        else -> before + (after - before) / 2
    }
    val positions = toMutableList().apply { add(index, inserted) }
    for (i in index + 1..positions.lastIndex) {
        if (positions[i] > positions[i - 1]) break
        positions[i] = positions[i - 1] + POSITION_GAP
    }
    return positions
}
