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

package com.debugyu.kongi.domain.pet.model

/**
 * How far Kongi, a panda, has grown, in order.
 *
 * A stage is reached once the bamboo leaves fed to Kongi reach [requiredBambooLeaves], and it is
 * never lost again: Kongi keeps the highest stage it has reached even if leaves are later taken
 * away by an undo or a deleted habit (see [KongiGrowth]).
 *
 * The thresholds are part of the app, never fetched remotely, so a user's stage cannot change
 * under them.
 *
 * @property requiredBambooLeaves the bamboo leaves, counted over the whole history, that reach
 *   this stage.
 */
enum class KongiStage(val requiredBambooLeaves: Int) {
    /** A newborn cub lying on its front. The stage Kongi is adopted at. */
    Newborn(requiredBambooLeaves = 0),

    /** A baby sitting up, its head bigger than its body. */
    Baby(requiredBambooLeaves = 7),

    /** A little panda whose body now shows below its head. */
    Little(requiredBambooLeaves = 30),

    /** A young panda, sitting taller with longer arms. */
    Young(requiredBambooLeaves = 90),

    /** A grown panda sitting with its legs out in front, the last stage. */
    Grown(requiredBambooLeaves = 200),
    ;

    /** The stage after this one, or null for the last. */
    val next: KongiStage? get() = entries.getOrNull(ordinal + 1)

    companion object {
        /** Returns the highest stage that [bambooLeaves] reach. Fewer than zero count as zero. */
        fun forBambooLeaves(bambooLeaves: Int): KongiStage =
            entries.lastOrNull { bambooLeaves >= it.requiredBambooLeaves } ?: Newborn
    }
}
