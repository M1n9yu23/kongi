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

import androidx.compose.runtime.MonotonicFrameClock
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.MotionDurationScale
import assertk.assertFailure
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import assertk.assertions.isTrue
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

class FrameAnimationTest {

    private val loop =
        FrameAnimation(frames = listOf(0, 1, 2), framesPerSecond = 10, repeats = true)
    private val once = loop.copy(repeats = false)

    @ParameterizedTest(name = "at {0} ms shows frame {1}")
    @CsvSource("-5, 0", "0, 0", "99, 0", "100, 1", "250, 2", "300, 0", "1050, 1")
    fun frameAt_loop_wrapsAround(elapsedMillis: Long, expected: Int) {
        assertThat(loop.frameAt(elapsedMillis)).isEqualTo(expected)
    }

    @ParameterizedTest(name = "at {0} ms shows frame {1}")
    @CsvSource("0, 0", "199, 1", "200, 2", "5000, 2")
    fun frameAt_once_holdsLastFrame(elapsedMillis: Long, expected: Int) {
        assertThat(once.frameAt(elapsedMillis)).isEqualTo(expected)
    }

    @Test
    fun frameAt_repeatedIndices_playsBackAndForth() {
        val pingPong = FrameAnimation(listOf(0, 1, 2, 1), framesPerSecond = 8, repeats = true)

        val shown = (0 until 6).map { pingPong.frameAt(it * 125L) }

        assertThat(shown).containsExactly(0, 1, 2, 1, 0, 1)
    }

    @Test
    fun durationMillis_twelveFps_roundsDown() {
        val animation = FrameAnimation(listOf(0, 1, 2, 3), framesPerSecond = 12, repeats = false)

        assertThat(animation.durationMillis).isEqualTo(333L)
    }

    @Test
    fun constructor_invalidArguments_throw() {
        assertFailure { FrameAnimation(emptyList(), 8, repeats = true) }
            .isInstanceOf<IllegalArgumentException>()
        assertFailure { FrameAnimation(listOf(-1), 8, repeats = true) }
            .isInstanceOf<IllegalArgumentException>()
        assertFailure { FrameAnimation(listOf(0), 0, repeats = true) }
            .isInstanceOf<IllegalArgumentException>()
    }

    @Test
    fun play_loop_changesFrameOnSchedule() = runTest {
        val shown = mutableListOf<Pair<Long, Int>>()

        val job = launch(frameContext(testScheduler, scale = 1f)) {
            loop.play { shown += testScheduler.currentTime to it }
        }
        advanceTimeBy(350)
        runCurrent()
        job.cancel()

        assertThat(shown).containsExactly(0L to 0, 100L to 1, 200L to 2, 300L to 0)
    }

    @Test
    fun play_once_returnsOnLastFrame() = runTest {
        val shown = mutableListOf<Int>()

        withContext(frameContext(testScheduler, scale = 1f)) { once.play { shown += it } }

        assertThat(shown).containsExactly(0, 1, 2)
        assertThat(testScheduler.currentTime).isEqualTo(200L)
    }

    @Test
    fun play_loopHoldingFrames_wakesOnlyWhenThePictureChanges() = runTest {
        val held = FrameAnimation(listOf(0, 0, 0, 1), framesPerSecond = 10, repeats = true)
        val shown = mutableListOf<Pair<Long, Int>>()
        val clock = CountingFrameClock(testScheduler)

        val job = launch(clock + animationScale(1f)) {
            held.play { shown += testScheduler.currentTime to it }
        }
        advanceTimeBy(750)
        runCurrent()
        job.cancel()

        assertThat(shown).containsExactly(0L to 0, 300L to 1, 400L to 0, 700L to 1)
        assertThat(clock.frames).isEqualTo(4)
    }

    @Test
    fun play_onceHoldingItsLastFrame_stillReturnsAtTheEnd() = runTest {
        val held = FrameAnimation(listOf(0, 1, 1, 1), framesPerSecond = 10, repeats = false)
        val shown = mutableListOf<Int>()

        withContext(frameContext(testScheduler, scale = 1f)) { held.play { shown += it } }

        assertThat(shown).containsExactly(0, 1, 1)
        assertThat(testScheduler.currentTime).isEqualTo(300L)
    }

    @Test
    fun play_loopOfOneFrame_wakesOncePerPass() = runTest {
        val still = FrameAnimation(listOf(2, 2), framesPerSecond = 10, repeats = true)
        val clock = CountingFrameClock(testScheduler)

        val job = launch(clock + animationScale(1f)) { still.play {} }
        advanceTimeBy(450)
        runCurrent()
        job.cancel()

        assertThat(clock.frames).isEqualTo(3)
    }

    @Test
    fun play_doubleAnimationScale_takesTwiceAsLong() = runTest {
        withContext(frameContext(testScheduler, scale = 2f)) { once.play {} }

        assertThat(testScheduler.currentTime).isEqualTo(400L)
    }

    @Test
    fun play_animationsOff_showsLastFrameOfOnceImmediately() = runTest {
        val shown = mutableListOf<Int>()

        withContext(frameContext(testScheduler, scale = 0f)) { once.play { shown += it } }

        assertThat(shown).containsExactly(2)
        assertThat(testScheduler.currentTime).isEqualTo(0L)
    }

    @Test
    fun play_animationsOff_holdsFirstFrameOfLoop() = runTest {
        val shown = mutableListOf<Int>()

        val job = launch(frameContext(testScheduler, scale = 0f)) { loop.play { shown += it } }
        advanceTimeBy(1_000)
        runCurrent()
        job.cancel()

        assertThat(shown).containsExactly(0)
    }

    @Test
    fun play_animationsTurnedOffAndOn_restsAndStartsTheLoopOver() = runTest {
        val speed = AnimationSpeed(1f)
        val shown = mutableListOf<Int>()
        val job = launch(CountingFrameClock(testScheduler) + speed) { loop.play { shown += it } }
        advanceTimeBy(150)

        shown.clear()
        change { speed.scaleFactor = 0f }
        advanceTimeBy(1_000)
        assertThat(shown).containsExactly(0)

        change { speed.scaleFactor = 1f }
        advanceTimeBy(150)
        runCurrent()
        job.cancel()
        assertThat(shown).containsExactly(0, 0, 1)
    }

    @Test
    fun play_animationsTurnedOffDuringOnce_endsOnItsLastFrame() = runTest {
        val speed = AnimationSpeed(1f)
        val shown = mutableListOf<Int>()
        var returned = false
        launch(CountingFrameClock(testScheduler) + speed) {
            once.play { shown += it }
            returned = true
        }
        advanceTimeBy(50)

        change { speed.scaleFactor = 0f }

        assertThat(shown.last()).isEqualTo(2)
        assertThat(returned).isTrue()
    }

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

    /** A display whose frames arrive exactly on virtual time, with an animation speed setting. */
    private fun frameContext(scheduler: TestCoroutineScheduler, scale: Float) =
        CountingFrameClock(scheduler) + animationScale(scale)

    private fun animationScale(scale: Float) = object : MotionDurationScale {
        override val scaleFactor: Float = scale
    }

    /** Delivers frames on virtual time and counts how many the player asked for. */
    private class CountingFrameClock(private val scheduler: TestCoroutineScheduler) :
        MonotonicFrameClock {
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
