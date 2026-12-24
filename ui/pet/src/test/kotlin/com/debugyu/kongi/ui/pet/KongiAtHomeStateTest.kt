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

package com.debugyu.kongi.ui.pet

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.test.ComposeUiTestConfig
import androidx.compose.ui.test.junit4.v2.createComposeRule
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.ui.pet.KongiDoing.Eating
import com.debugyu.kongi.ui.pet.KongiDoing.Following
import com.debugyu.kongi.ui.pet.KongiDoing.Resting
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** What Kongi does at home, and for how long, on a clock the test moves. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [ScreenshotDevice.SDK])
class KongiAtHomeStateTest {

    private val motion = FlickeringScale()

    @get:Rule val composeRule = createComposeRule(ComposeUiTestConfig(effectContext = motion))

    private var asked by mutableStateOf(Asked())
    private lateinit var kongi: KongiAtHomeState

    /** The system's animation speed, which may be read while it is on its way back and forth. */
    private class FlickeringScale : MotionDurationScale {
        private var level by mutableFloatStateOf(1f)
        private var flicks by mutableIntStateOf(0)
        private val misreads = ArrayDeque<Float>()

        override var scaleFactor: Float
            get() {
                // Read so that a flicker wakes whoever watches the scale.
                val settled = level.also { flicks }
                return misreads.removeFirstOrNull() ?: settled
            }
            set(value) {
                level = value
            }

        /** Changes, but only for the [reads] that come next, until it [settles][settle]. */
        fun flicker(reads: List<Float>) {
            misreads += reads
            flicks++
        }

        fun settle() = misreads.clear()
    }

    /** What the screen passes in. */
    private data class Asked(
        val stage: KongiStage = KongiStage.Little,
        val mood: KongiMood = KongiMood.Calm,
        val feedings: Int = 3,
        val act: KongiAct? = null,
        val isStill: Boolean = false,
    )

    private fun show(first: Asked = Asked()) {
        asked = first
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            kongi = with(asked) { rememberKongiAtHomeState(stage, mood, feedings, act, isStill) }
        }
        after(FRAME)
    }

    private fun feed(act: KongiAct?) {
        asked = asked.copy(feedings = asked.feedings + 1, act = act)
        after(FRAME)
    }

    private fun after(millis: Long) {
        // Lets the composition see what the test has changed before time passes.
        composeRule.waitForIdle()
        composeRule.mainClock.advanceTimeBy(millis)
    }

    @Test
    fun firstShown_afterEarlierFeedings_rests() {
        show(Asked(feedings = 3, act = KongiAct.Read))

        after(FEEDING)

        assertThat(kongi.doing).isEqualTo(Resting)
        assertThat(kongi.needsFloor).isFalse()
    }

    @Test
    fun fed_withAnAct_eatsThenFollowsThenRests() {
        show()

        feed(KongiAct.Sweep)
        after(MOMENT)
        assertThat(kongi.doing).isEqualTo(Eating)
        assertThat(kongi.needsFloor).isFalse()

        after(FEEDING)
        assertThat(kongi.doing).isEqualTo(Following(KongiAct.Sweep))
        assertThat(kongi.needsFloor).isTrue()

        after(ACT - MOMENT * 2)
        assertThat(kongi.doing).isEqualTo(Following(KongiAct.Sweep))

        after(MOMENT * 3)
        assertThat(kongi.doing).isEqualTo(Resting)
    }

    @Test
    fun fed_withoutAnAct_goesBackToRest() {
        show()

        feed(act = null)
        after(FEEDING + MOMENT)

        assertThat(kongi.doing).isEqualTo(Resting)
    }

    @Test
    fun fed_atAStageWithoutActs_onlyEats() {
        KongiStage.entries.filterNot { KongiActs.canDo(it, KongiAct.Read) }.let { stages ->
            show(Asked(stage = stages.first()))
            stages.forEach { stage ->
                asked = asked.copy(stage = stage)

                feed(KongiAct.Read)
                after(MOMENT)
                assertThat(kongi.doing, name = stage.name).isEqualTo(Eating)
                after(FEEDING)

                assertThat(kongi.doing, name = stage.name).isEqualTo(Resting)
            }
        }
    }

    /** The new stage is read from storage, a moment after the check that reached it. */
    @Test
    fun fed_grownIntoAnActAMomentLater_followsIt() {
        show()
        listOf(false, true).forEach { isStill ->
            asked = Asked(stage = KongiStage.Baby, isStill = isStill)
            after(ACT)

            feed(KongiAct.Read)
            after(MOMENT)
            asked = asked.copy(stage = KongiStage.Little)
            after(FEEDING)

            assertThat(kongi.doing, name = "still $isStill").isEqualTo(Following(KongiAct.Read))
        }
    }

    /** As when a check on the watch lets Kongi grow in the middle of it. */
    @Test
    fun grown_outOfTheActOnTheWay_rests() {
        show()
        feed(KongiAct.Read)
        after(FEEDING + MOMENT)

        asked = asked.copy(stage = KongiStage.Young)
        after(MOMENT)

        assertThat(KongiActs.canDo(KongiStage.Young, KongiAct.Read)).isFalse()
        assertThat(kongi.doing).isEqualTo(Resting)
        assertThat(kongi.needsFloor).isFalse()
    }

    @Test
    fun fedAgain_whileFollowing_startsOverWithTheNewAct() {
        show()
        feed(KongiAct.Read)
        after(FEEDING + ACT / 2)

        feed(KongiAct.BrushTeeth)
        after(MOMENT)
        assertThat(kongi.doing).isEqualTo(Eating)

        after(FEEDING)
        assertThat(kongi.doing).isEqualTo(Following(KongiAct.BrushTeeth))
        after(ACT / 2 + MOMENT)
        assertThat(kongi.doing).isEqualTo(Following(KongiAct.BrushTeeth))
    }

    @Test
    fun countedDown_playsNothing() {
        show()

        asked = asked.copy(feedings = asked.feedings - 1, act = KongiAct.Read)
        after(MOMENT)

        assertThat(kongi.doing).isEqualTo(Resting)
    }

    /** At six in the morning, or when the check itself cheers Kongi up. */
    @Test
    fun moodChanged_whileFollowing_doesNotCutTheActShort() {
        show(Asked(mood = KongiMood.Asleep))
        feed(KongiAct.Write)
        after(FEEDING + MOMENT)

        asked = asked.copy(mood = KongiMood.Cheerful)
        after(MOMENT)

        assertThat(kongi.doing).isEqualTo(Following(KongiAct.Write))
        after(ACT)
        assertThat(kongi.doing).isEqualTo(Resting)
        assertThat(kongi.isAsleep).isFalse()
    }

    @Test
    fun fedAtNight_getsUpAndFallsAsleepAgain() {
        show(Asked(mood = KongiMood.Asleep))
        assertThat(kongi.isAsleep).isTrue()

        feed(KongiAct.Read)
        after(MOMENT)
        assertThat(kongi.isAsleep).isFalse()

        after(FEEDING + ACT)
        assertThat(kongi.isAsleep).isTrue()
    }

    @Test
    fun fed_withSleepByDay_goesToBedForAWhile() {
        show()

        feed(KongiAct.Sleep)
        after(FEEDING + MOMENT)
        assertThat(kongi.isAsleep).isTrue()
        assertThat(kongi.needsFloor).isFalse()

        after(ACT)
        assertThat(kongi.isAsleep).isFalse()
    }

    @Test
    fun fed_animationsOff_holdsTheFirstPictureForAsLong() {
        motion.scaleFactor = 0f
        show()

        feed(KongiAct.Exercise)
        after(MOMENT)
        assertThat(kongi.doing).isEqualTo(Resting)
        after(FEEDING)
        assertHoldsTheFirstPicture()
    }

    @Test
    fun fed_whileStill_holdsTheFirstPictureForAsLong() {
        show(Asked(isStill = true))

        feed(KongiAct.Exercise)
        after(MOMENT)
        assertThat(kongi.doing).isEqualTo(Resting)
        after(FEEDING)
        assertHoldsTheFirstPicture()
    }

    private fun assertHoldsTheFirstPicture() {
        repeat(PICTURES_SHOWN) {
            assertThat(kongi.doing).isEqualTo(Following(KongiAct.Exercise))
            assertThat(kongi.frameOf(kongi.doing)).isEqualTo(0)
            after(ACT / PICTURES_SHOWN - FRAME)
        }
        after(MOMENT * 3)
        assertThat(kongi.doing).isEqualTo(Resting)
    }

    /** Turning the battery saver on or off on the way must not cut the act short. */
    @Test
    fun stillChanged_whileFollowing_startsTheActOver() {
        show()
        feed(KongiAct.Exercise)
        after(FEEDING + ACT - MOMENT)

        asked = asked.copy(isStill = true)
        after(MOMENT)
        assertHoldsTheFirstPicture()

        feed(KongiAct.Exercise)
        after(FEEDING + ACT / 2)
        asked = asked.copy(isStill = false)
        after(ACT - MOMENT)
        assertThat(kongi.doing).isEqualTo(Following(KongiAct.Exercise))
        after(MOMENT * 2)
        assertThat(kongi.doing).isEqualTo(Resting)
    }

    @Test
    fun animationsTurnedOff_whileFollowing_holdsTheFirstPicture() {
        show()
        feed(KongiAct.Exercise)
        after(FEEDING + ACT / 2)

        composeRule.runOnIdle { motion.scaleFactor = 0f }
        after(MOMENT)

        assertHoldsTheFirstPicture()
    }

    /** Whoever reads the setting first, and however late the others do. */
    @Test
    fun animationsFlickedOffAndOn_whileFollowing_neverKeepsKongiAtIt() {
        show()
        val off = 0f
        val on = 1f
        val reads = (1..FLICKER_READS).fold(listOf(emptyList<Float>())) { known, _ ->
            known.flatMap { listOf(it + off, it + on) }
        }
        reads.forEach { read ->
            feed(KongiAct.Exercise)
            after(FEEDING + ACT / 2)

            composeRule.runOnIdle { motion.flicker(read) }
            after(MOMENT)
            composeRule.runOnIdle { motion.settle() }
            after(ACT * 2)

            assertThat(kongi.doing, name = "$read").isEqualTo(Resting)
        }
    }

    @Test
    fun frameOf_somethingKongiNoLongerDoes_isTheFirst() {
        show()
        feed(KongiAct.Read)
        after(FEEDING / 2)

        assertThat(kongi.frameOf(Eating)).isEqualTo(KongiFrames.MUNCH)
        assertThat(kongi.frameOf(Following(KongiAct.Read))).isEqualTo(0)
    }

    private companion object {
        const val FRAME = 16L

        /** Long enough to be past the edge of what happens next. */
        const val MOMENT = 100L
        val FEEDING = KongiFrames.Feeding.durationMillis
        val ACT = KongiActs.animationOf(KongiAct.Read).durationMillis
        const val PICTURES_SHOWN = 6

        /** More than there are readers of the setting. */
        const val FLICKER_READS = 5
    }
}
