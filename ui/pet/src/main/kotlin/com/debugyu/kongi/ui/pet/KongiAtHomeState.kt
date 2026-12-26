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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.MotionDurationScale
import com.debugyu.kongi.core.pixelart.FrameAnimation
import com.debugyu.kongi.core.pixelart.play
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge

/**
 * What [KongiAtHome] is doing. Hold one for all the places Kongi can be seen in, so that it carries
 * on with the same thing when the user looks from one to another.
 */
@Stable
class KongiAtHomeState internal constructor(
    internal val stage: KongiStage,
    internal val mood: KongiMood,
    private val pose: State<KongiPose>,
) {
    /** Changes with what Kongi does, not with every frame of it. */
    internal val doing: KongiDoing by derivedStateOf { pose.value.doing }

    /** Whether Kongi is asleep, for the night or because the user went to bed: in its bed, if any. */
    val isAsleep: Boolean
        get() = when (val doing = doing) {
            KongiDoing.Resting -> mood == KongiMood.Asleep
            KongiDoing.Eating -> false
            is KongiDoing.Following -> doing.act == KongiAct.Sleep
        }

    /** Whether Kongi is busy with things that take room around it on the floor. */
    val needsFloor: Boolean
        get() = (doing as? KongiDoing.Following)?.act.let { it != null && it != KongiAct.Sleep }

    /**
     * Whether Kongi is still busy with the last leaf and what follows it, also while animations are
     * turned off and it holds still for as long as that takes.
     */
    val isReacting: Boolean by derivedStateOf { pose.value.isReacting }

    /**
     * Returns the frame to show from the pictures of [doing]. Between a change of what Kongi does and
     * the next composition the old pictures may still be drawn once, and they start with this.
     */
    internal fun frameOf(doing: KongiDoing): Int =
        pose.value.let { if (it.doing == doing) it.frame else KongiFrames.REST }
}

/**
 * Remembers what Kongi does at home: it rests in [mood], breathing, blinking or snoring in a loop.
 *
 * Each time [feedings] goes up while Kongi is shown, it catches a bamboo leaf as [Kongi] does, and
 * then does [act] for about four seconds; pass the act and the new mood in the same update as the new
 * count. An act that is eating a snack starts at once, without the leaf. With no act Kongi goes
 * back to rest. Being fed again on the way starts over with the new act; counting down (an undone
 * check), rotating the screen and coming into view play nothing, and a new [stage] or [mood]
 * changes how Kongi looks without cutting anything short.
 *
 * While [isStill], and with animations turned off in the system settings, nothing moves: Kongi rests
 * on the first frame of its loop and, for as long as the act takes, shows the first picture of it.
 * When that changes on the way, what Kongi is doing starts over rather than ending early.
 *
 * Pass false for [isSeen] while nothing on the screen shows this Kongi. It then holds still once it
 * comes to rest, so that the device does not wake for pictures nobody sees.
 */
@Composable
fun rememberKongiAtHomeState(
    stage: KongiStage,
    mood: KongiMood,
    feedings: Int,
    act: KongiAct?,
    isStill: Boolean,
    isSeen: Boolean = true,
): KongiAtHomeState {
    val reactedTo = remember { mutableIntStateOf(feedings) }
    val currentMood by rememberUpdatedState(mood)
    val currentIsStill by rememberUpdatedState(isStill)
    val currentIsSeen by rememberUpdatedState(isSeen)
    val pose = produceState(
        initialValue = restingIn(mood),
        feedings,
    ) {
        val fed = feedings > reactedTo.intValue
        reactedTo.intValue = feedings
        if (fed) {
            if (act?.isEating != true) {
                KongiFrames.Feeding.playOrHold({ currentIsStill }) { frame, isHeld ->
                    // The leaf is only there to see while it moves.
                    value = if (isHeld) {
                        restingIn(currentMood).copy(isReacting = true)
                    } else {
                        KongiPose(KongiDoing.Eating, frame)
                    }
                }
            }
            if (act != null) {
                KongiActs.animationOf(act).playOrHold({ currentIsStill }) { frame, _ ->
                    value = KongiPose(KongiDoing.Following(act), frame)
                }
            }
        }
        snapshotFlow { idleAtHome(currentMood) to (currentIsStill || !currentIsSeen) }
            .collectLatest { (idle, isStill) ->
                if (isStill) {
                    value = KongiPose(KongiDoing.Resting, idle.frames.first())
                } else {
                    idle.play { value = KongiPose(KongiDoing.Resting, it) }
                }
            }
    }
    return remember(stage, mood, pose) { KongiAtHomeState(stage, mood, pose) }
}

/**
 * Plays this animation, which does not repeat, or holds its first frame for as long as it takes while
 * [isStill] or animations are turned off. Starts over when that changes on the way.
 */
private suspend fun FrameAnimation.playOrHold(
    isStill: () -> Boolean,
    onFrame: (frame: Int, isHeld: Boolean) -> Unit,
) {
    val motion = currentCoroutineContext()[MotionDurationScale]
    val isHeld = { isStill() || motion?.scaleFactor == 0f }
    do {
        val held = isHeld()
        val showing = flow {
            if (held) {
                onFrame(frames.first(), true)
                delay(durationMillis)
            } else {
                play { onFrame(it, false) }
            }
            // Turning animations off ends what plays at once, which is not the end of it.
            emit(isHeld() == held)
        }
        val changing = snapshotFlow(isHeld).filter { it != held }.map { false }
        val isOver = merge(showing, changing).first()
    } while (!isOver)
}

private fun restingIn(mood: KongiMood) =
    KongiPose(KongiDoing.Resting, idleAtHome(mood).frames.first())

private fun idleAtHome(mood: KongiMood): FrameAnimation =
    if (mood == KongiMood.Asleep) KongiFrames.AsleepAtHome else KongiFrames.idle(mood)

/** One frame of what Kongi is [doing]. */
internal data class KongiPose(
    val doing: KongiDoing,
    val frame: Int,
    val isReacting: Boolean = doing != KongiDoing.Resting,
)

internal sealed interface KongiDoing {
    data object Resting : KongiDoing

    data object Eating : KongiDoing

    /** Doing [act] along with the user. */
    data class Following(val act: KongiAct) : KongiDoing
}
