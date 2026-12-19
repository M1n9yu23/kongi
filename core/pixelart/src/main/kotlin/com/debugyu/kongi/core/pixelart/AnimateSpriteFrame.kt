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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.MotionDurationScale
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay

/**
 * Plays [animation] and returns the sprite sheet frame index to show now, for [PixelSprite]'s
 * `frameIndex`.
 *
 * Starts when it enters the composition and starts over whenever [animation] changes; to replay
 * an animation that plays once, put the caller in a `key` block that changes. Follows the
 * system's animation speed setting, and shows [FrameAnimation]'s resting frame without animating
 * when animations are turned off. Wakes only when the picture changes, not on every display frame
 * or every step of a held frame, and pauses with the rest of Compose while the app is in the
 * background.
 */
@Composable
fun animateSpriteFrame(animation: FrameAnimation): State<Int> =
    produceState(initialValue = animation.frames.first(), animation) {
        animation.play { frame -> value = frame }
    }

/**
 * Calls [onFrame] with each frame of this animation as it becomes due, on the frame clock of the
 * calling coroutine, and returns when an animation that does not repeat reaches its last frame.
 * A loop returns only when the coroutine is cancelled. A frame held for several steps is reported
 * once: the player sleeps until the picture changes instead of waking for every step, because
 * each wake costs a display frame.
 *
 * For chaining animations, such as a reaction that plays once and then falls back to a loop,
 * from a `produceState` block; [animateSpriteFrame] covers a single animation. Follows the
 * system's animation speed in the same way.
 */
suspend fun FrameAnimation.play(onFrame: (Int) -> Unit) {
    val scale = currentCoroutineContext()[MotionDurationScale]?.scaleFactor ?: 1f
    if (scale == 0f) {
        onFrame(restingFrame)
        return
    }
    var startMillis: Long? = null
    while (true) {
        val nowMillis = withFrameMillis { it }
        val start = startMillis ?: nowMillis.also { startMillis = it }
        val elapsed = ((nowMillis - start) / scale).toLong()
        val step = stepAt(elapsed)
        onFrame(frameAtStep(step))
        if (!repeats && step >= frames.lastIndex) return
        val untilNextChange = startOfStep(nextChangeAfter(step)) - elapsed
        delay((untilNextChange * scale).toLong().coerceAtLeast(1))
    }
}
