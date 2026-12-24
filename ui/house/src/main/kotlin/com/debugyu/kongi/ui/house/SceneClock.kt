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

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.MotionDurationScale
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.flowOf

/** Counts the ticks a scene moves by, [TICKS_PER_SECOND] of them a second, from [REST] on. */
@Stable
internal class SceneClock {

    var tick: Int by mutableIntStateOf(REST)
        private set

    /** Goes back to the picture a scene that does not move shows. */
    fun rest() {
        tick = REST
    }

    /**
     * Counts on from the current tick on the frame clock of the calling coroutine, until it is
     * cancelled or [nextChangeAfter] returns null for the current tick.
     *
     * Sleeps until the tick [nextChangeAfter] returns instead of waking for every one, because each
     * wake costs a display frame. Follows the system's animation speed setting, also when it
     * changes on the way, and [rests][rest] while animations are turned off.
     */
    suspend fun run(nextChangeAfter: (tick: Int) -> Int?) {
        val motion = currentCoroutineContext()[MotionDurationScale]
        val scales = if (motion == null) flowOf(1f) else snapshotFlow { motion.scaleFactor }
        scales.collectLatest { scale ->
            if (scale == 0f) rest() else runAt(scale, nextChangeAfter)
        }
    }

    private suspend fun runAt(scale: Float, nextChangeAfter: (tick: Int) -> Int?) {
        val startTick = tick
        val startMillis = withFrameMillis { it }
        val tickMillis = MILLIS_PER_SECOND * scale / TICKS_PER_SECOND
        var nowMillis = startMillis
        while (true) {
            val next = nextChangeAfter(tick) ?: return
            val dueMillis = startMillis + ((next - startTick) * tickMillis).toLong()
            delay((dueMillis - nowMillis).coerceAtLeast(1))
            nowMillis = withFrameMillis { it }
            // A late frame may be past the tick it was meant for.
            tick = maxOf(next, startTick + ((nowMillis - startMillis) / tickMillis).toInt())
        }
    }

    companion object {
        /** The first tick, and the one shown when nothing moves. */
        const val REST = 0
        const val TICKS_PER_SECOND = 12
        private const val MILLIS_PER_SECOND = 1_000
    }
}
