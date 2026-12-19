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

import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.runtime.Immutable
import kotlin.math.floor

/**
 * An [Easing] that moves in [steps] jumps instead of continuously, the way a sprite drawn at a
 * low frame rate does.
 *
 * Time is cut into [steps] equal slices. Each slice holds the value [base] has at the start of
 * the slice, and the animation reaches its end value only when it finishes. With 4 steps, a
 * linear 200 ms animation shows 0, 0.25, 0.5 and 0.75 for 50 ms each, then 1.
 *
 * Throws [IllegalArgumentException] when [steps] is less than 1.
 */
@Immutable
class SteppedEasing(private val steps: Int, private val base: Easing = LinearEasing) : Easing {

    init {
        require(steps >= 1) { "An easing needs at least one step, not $steps" }
    }

    override fun transform(fraction: Float): Float {
        if (fraction >= 1f) return base.transform(1f)
        val stepped = floor(fraction.coerceAtLeast(0f) * steps) / steps
        return base.transform(stepped)
    }

    override fun equals(other: Any?): Boolean =
        other is SteppedEasing && other.steps == steps && other.base == base

    override fun hashCode(): Int = 31 * steps + base.hashCode()

    override fun toString(): String = "SteppedEasing(steps=$steps, base=$base)"
}
