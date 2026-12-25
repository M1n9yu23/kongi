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

package com.debugyu.kongi.feature.habitlist.impl

/**
 * An order the user gave one group of habits by dragging, until the store has it.
 *
 * It applies only to the group exactly as it was stored when the drag began. Once the store
 * catches up, or changes for another reason such as a sync, what is stored is shown again.
 *
 * @property stored the ids of the group's habits in the order they were stored.
 * @property shown the same ids in the order to show them.
 */
internal data class HabitArrangement(val stored: List<Long>, val shown: List<Long> = stored) {

    /** Returns this arrangement with [id] right below [other], or right above it. */
    fun moved(id: Long, other: Long, isBelow: Boolean): HabitArrangement {
        if (id == other || id !in shown || other !in shown) return this
        val others = shown - id
        val index = others.indexOf(other) + if (isBelow) 1 else 0
        return copy(shown = others.take(index) + id + others.drop(index))
    }

    /** Returns whether this arrangement was made for a group stored as [ids]. */
    fun isFor(ids: List<Long>): Boolean = ids == stored
}
