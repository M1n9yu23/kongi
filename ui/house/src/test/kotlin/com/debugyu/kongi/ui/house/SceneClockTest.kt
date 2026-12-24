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

import androidx.compose.runtime.MonotonicFrameClock
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.MotionDurationScale
import assertk.assertThat
import assertk.assertions.isBetween
import assertk.assertions.isEqualTo
import assertk.assertions.isTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import kotlin.coroutines.CoroutineContext

@OptIn(ExperimentalCoroutinesApi::class)
internal class SceneClockTest {

    private val clock = SceneClock()

    @Test
    fun run_oneSecond_countsTwelveTicks() = runTest {
        val job = launch(display()) { clock.run { it + 1 } }
        advanceTimeBy(1_050)
        runCurrent()
        job.cancel()

        assertThat(clock.tick).isBetween(11, 12)
    }

    @Test
    fun run_changesFarApart_sleepsInBetween() = runTest {
        val display = Display(testScheduler)

        val job = launch(display + AnimationSpeed(1f)) { clock.run { (it / 6 + 1) * 6 } }
        advanceTimeBy(1_050)
        runCurrent()
        job.cancel()

        assertThat(clock.tick).isEqualTo(12)
        // One to know when it started, and one for each of the two changes.
        assertThat(display.frames).isEqualTo(3)
    }

    @Test
    fun run_nothingEverChanges_returns() = runTest {
        var returned = false
        val job = launch(Display(testScheduler)) {
            clock.run { null }
            returned = true
        }
        runCurrent()
        job.cancel()

        assertThat(returned).isTrue()
        assertThat(clock.tick).isEqualTo(SceneClock.REST)
    }

    @Test
    fun run_halfSpeed_countsHalfTheTicks() = runTest {
        val job = launch(display(speed = 2f)) { clock.run { it + 1 } }
        advanceTimeBy(1_050)
        runCurrent()
        job.cancel()

        assertThat(clock.tick).isBetween(5, 6)
    }

    @Test
    fun run_cancelledAndRunAgain_countsOn() = runTest {
        repeat(2) {
            val job = launch(display()) { clock.run { it + 1 } }
            advanceTimeBy(1_050)
            runCurrent()
            job.cancel()
        }

        assertThat(clock.tick).isBetween(22, 24)
    }

    @Test
    fun run_animationsTurnedOffAndOn_restsAndStartsAgain() = runTest {
        val speed = AnimationSpeed(1f)
        val job = launch(Display(testScheduler) + speed) { clock.run { it + 1 } }
        advanceTimeBy(500)

        change { speed.scaleFactor = 0f }
        advanceTimeBy(500)
        assertThat(clock.tick).isEqualTo(SceneClock.REST)

        change { speed.scaleFactor = 1f }
        advanceTimeBy(550)
        runCurrent()
        job.cancel()
        assertThat(clock.tick).isBetween(5, 6)
    }

    private fun TestScope.display(speed: Float = 1f): CoroutineContext =
        Display(testScheduler) + AnimationSpeed(speed)

    /** Changes state the way the system does, and lets whoever watches it know. */
    private fun TestScope.change(block: () -> Unit) {
        Snapshot.withMutableSnapshot(block)
        Snapshot.sendApplyNotifications()
        runCurrent()
    }

    private class AnimationSpeed(scale: Float) : MotionDurationScale {
        private val state = mutableFloatStateOf(scale)
        override var scaleFactor: Float
            get() = state.floatValue
            set(value) {
                state.floatValue = value
            }
    }

    /** Delivers frames on virtual time and counts how many the clock asked for. */
    private class Display(private val scheduler: TestCoroutineScheduler) : MonotonicFrameClock {
        var frames = 0
            private set

        override suspend fun <R> withFrameNanos(onFrame: (frameTimeNanos: Long) -> R): R {
            frames++
            return onFrame(scheduler.currentTime * NANOS_PER_MILLI)
        }
    }

    private companion object {
        const val NANOS_PER_MILLI = 1_000_000L
    }
}
