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

import androidx.compose.runtime.Immutable

/**
 * A sequence of sprite sheet [frames] shown for an equal time each at [framesPerSecond].
 *
 * A frame index may appear more than once to hold it longer or to play frames back and forth
 * (`listOf(0, 1, 2, 1)`). When [repeats] is true the sequence loops for as long as it is shown;
 * otherwise it stops on its last frame.
 *
 * Throws [IllegalArgumentException] when [frames] is empty, holds a negative index, or
 * [framesPerSecond] is not positive.
 */
@Immutable
data class FrameAnimation(val frames: List<Int>, val framesPerSecond: Int, val repeats: Boolean) {

    init {
        require(frames.isNotEmpty()) { "An animation needs at least one frame" }
        require(frames.all { it >= 0 }) { "Frame indices cannot be negative: $frames" }
        require(framesPerSecond > 0) { "Frames per second must be positive, not $framesPerSecond" }
    }

    /** How long one pass through [frames] takes, rounded down to whole milliseconds. */
    val durationMillis: Long get() = frames.size * MILLIS_PER_SECOND / framesPerSecond

    /**
     * The frame shown when animations are turned off: the first for a loop, which has no end
     * to jump to, and the last for an animation that plays once.
     */
    internal val restingFrame: Int get() = if (repeats) frames.first() else frames.last()

    /** Returns the frame index shown [elapsedMillis] after the animation started. */
    fun frameAt(elapsedMillis: Long): Int = frameAtStep(stepAt(elapsedMillis))

    /** Returns how many frames have finished by [elapsedMillis], not counting the one showing. */
    internal fun stepAt(elapsedMillis: Long): Long =
        elapsedMillis.coerceAtLeast(0) * framesPerSecond / MILLIS_PER_SECOND

    internal fun frameAtStep(step: Long): Int = if (repeats) {
        frames[(step % frames.size).toInt()]
    } else {
        frames[step.coerceAtMost(frames.lastIndex.toLong()).toInt()]
    }

    /**
     * Returns the first step after [step] that shows a different frame, so a player can sleep
     * through frames held for several steps. An animation that plays once also stops at its last
     * step, where it ends, and a loop showing one frame throughout stops a full pass later.
     */
    internal fun nextChangeAfter(step: Long): Long {
        val frame = frameAtStep(step)
        var next = step + 1
        while (
            frameAtStep(next) == frame &&
            next - step < frames.size &&
            (repeats || next < frames.lastIndex)
        ) {
            next++
        }
        return next
    }

    /** Returns the time, in milliseconds since the start, at which [step] begins. */
    internal fun startOfStep(step: Long): Long =
        (step * MILLIS_PER_SECOND + framesPerSecond - 1) / framesPerSecond

    private companion object {
        const val MILLIS_PER_SECOND = 1_000L
    }
}
