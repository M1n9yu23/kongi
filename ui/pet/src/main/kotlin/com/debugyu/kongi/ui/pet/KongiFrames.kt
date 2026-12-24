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

import com.debugyu.kongi.core.pixelart.FrameAnimation
import com.debugyu.kongi.core.pixelart.PixelGrid
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.ui.pet.KongiArt.Grass
import com.debugyu.kongi.ui.pet.KongiArt.HopShadow
import com.debugyu.kongi.ui.pet.KongiArt.Leaf
import com.debugyu.kongi.ui.pet.KongiArt.MouthFlat
import com.debugyu.kongi.ui.pet.KongiArt.MouthFrown
import com.debugyu.kongi.ui.pet.KongiArt.MouthGrin
import com.debugyu.kongi.ui.pet.KongiArt.MouthMunch
import com.debugyu.kongi.ui.pet.KongiArt.MouthSmile
import com.debugyu.kongi.ui.pet.KongiArt.SnoreBig
import com.debugyu.kongi.ui.pet.KongiArt.SnoreSmall
import com.debugyu.kongi.ui.pet.KongiArt.SparklesA
import com.debugyu.kongi.ui.pet.KongiArt.SparklesB

/**
 * Kongi's frames for one stage and mood, and the animations that play them.
 *
 * Every stage and mood has the same [COUNT] frames at the same indices, so an animation keeps
 * playing unchanged when the stage or mood changes under it; only the pictures change.
 */
internal object KongiFrames {
    /** Kongi at rest. The frame shown when animations are turned off. */
    const val REST = 0

    /** Kongi breathing out, its head one row lower. */
    const val BREATH = 1

    /** A blink when awake; the big Z drifting up when asleep. */
    const val ACCENT = 2

    /** A bamboo leaf high above Kongi. */
    const val LEAF_HIGH = 3

    /** The leaf just above Kongi's ear, drifting left as it falls. */
    const val LEAF_LOW = 4

    /** Kongi with the leaf in its mouth, eyes squeezed shut, its head one row lower. */
    const val MUNCH = 5

    /** Kongi in the air above the grass, grinning, its shadow on the grass. */
    const val HOP = 6

    const val COUNT = 7

    /** The row of the canvas Kongi sits on. Without the grass, it is the last one. */
    const val SEAT_ROW = 38

    /**
     * Breathing, with a blink every third breath. Slow enough to sit beside a list without
     * pulling the eye.
     */
    val AwakeIdle: FrameAnimation = run {
        val breath = List(FrameTokens.BREATH_IN_FRAMES) { REST } +
            List(FrameTokens.BREATH_OUT_FRAMES) { BREATH }
        val breathWithBlink = breath.toMutableList().apply { set(FrameTokens.BLINK_AT, ACCENT) }
        FrameAnimation(
            frames = breath + breath + breathWithBlink,
            framesPerSecond = FrameTokens.FRAMES_PER_SECOND,
            repeats = true,
        )
    }

    /** Slow breathing while the letters Z drift up: small, then both, then the big one alone. */
    val AsleepIdle: FrameAnimation = asleep(REST, BREATH, ACCENT)

    /**
     * A leaf falls, Kongi catches it in its mouth and munches, hops, lands and comes to rest, in
     * 0.7 seconds. Ends on [REST], so the new mood shows as soon as it is over.
     */
    val Feeding: FrameAnimation = FrameAnimation(
        frames = listOf(LEAF_HIGH, LEAF_LOW, MUNCH, MUNCH, HOP, BREATH, REST),
        framesPerSecond = FrameTokens.FEEDING_FRAMES_PER_SECOND,
        repeats = false,
    )

    /**
     * [AsleepIdle] from the frame with both letters on, which is the one Kongi rests on at home
     * while animations are turned off.
     */
    val AsleepAtHome: FrameAnimation = asleep(BREATH, ACCENT, REST)

    /** Returns the idle loop for [mood]. */
    fun idle(mood: KongiMood): FrameAnimation =
        if (mood == KongiMood.Asleep) AsleepIdle else AwakeIdle

    private fun asleep(vararg frames: Int) = FrameAnimation(
        frames = frames.flatMap { frame -> List(FrameTokens.SLEEP_HOLD_FRAMES) { frame } },
        framesPerSecond = FrameTokens.FRAMES_PER_SECOND,
        repeats = true,
    )

    /**
     * Returns the [COUNT] frames of Kongi at [stage] and in [mood], in index order. Without
     * [onGrass] they are as wide but shorter: their last row is the one Kongi sits on.
     */
    fun of(stage: KongiStage, mood: KongiMood, onGrass: Boolean = true): List<PixelGrid> {
        val seat = if (onGrass) Seat.Grass else Seat.Bare
        val art = artOf(stage)
        val face = faceOf(mood)
        val leafFalling =
            Placement(Leaf, x = -FrameTokens.LEAF_DRIFT, shift = FrameTokens.LEAF_FALL)
        return listOf(
            art.draw(seat, Pose.Rest, face, idleEffects(mood, REST)),
            art.draw(seat, Pose.Breath, face, idleEffects(mood, BREATH)),
            art.draw(seat, Pose.Rest, face.copy(eyes = EyeShape.Closed), idleEffects(mood, ACCENT)),
            art.draw(seat, Pose.Rest, face, listOf(Placement(Leaf))),
            art.draw(seat, Pose.Rest, face, listOf(leafFalling)),
            art.draw(seat, Pose.Breath, Face(EyeShape.Squint, MouthMunch, cheeks = false)),
            art.draw(seat, Pose.Hop, Face(EyeShape.Squint, MouthGrin, cheeks = true)),
        )
    }

    /**
     * Returns Kongi at [stage] asleep in bed, in the order of [REST], [BREATH] and [ACCENT]: without
     * grass, and moved up or down so that its nose is on the same row at every stage. The blanket
     * then ends just below the face of a small Kongi and of a tall one.
     */
    fun inBed(stage: KongiStage): List<PixelGrid> {
        val art = artOf(stage)
        val face = faceOf(KongiMood.Asleep)
        val shift = KongiArt.Little.noseRow - art.noseRow
        return listOf(REST to Pose.Rest, BREATH to Pose.Breath, ACCENT to Pose.Rest)
            .map { (frame, pose) ->
                art.draw(Seat.Bare, pose, face, idleEffects(KongiMood.Asleep, frame), shift)
            }
    }

    fun artOf(stage: KongiStage): StageArt = when (stage) {
        KongiStage.Newborn -> KongiArt.Newborn
        KongiStage.Baby -> KongiArt.Baby
        KongiStage.Little -> KongiArt.Little
        KongiStage.Young -> KongiArt.Young
        KongiStage.Grown -> KongiArt.Grown
    }

    fun faceOf(mood: KongiMood): Face = when (mood) {
        KongiMood.Sparkling -> Face(EyeShape.Squint, MouthGrin, cheeks = true)
        KongiMood.Cheerful -> Face(EyeShape.Open, MouthSmile, cheeks = true)
        KongiMood.Calm -> Face(EyeShape.Open, MouthFlat, cheeks = true)
        KongiMood.Gloomy -> Face(EyeShape.Downcast, MouthFrown, cheeks = false)
        KongiMood.Asleep -> Face(EyeShape.Closed, MouthFlat, cheeks = true)
    }

    private fun idleEffects(mood: KongiMood, frame: Int): List<Placement> = when (mood) {
        KongiMood.Sparkling -> listOf(Placement(if (frame == BREATH) SparklesB else SparklesA))

        KongiMood.Asleep -> when (frame) {
            REST -> listOf(Placement(SnoreSmall))

            BREATH -> listOf(
                Placement(SnoreSmall, shift = -FrameTokens.SNORE_RISE),
                Placement(SnoreBig),
            )

            else -> listOf(Placement(SnoreBig, shift = -FrameTokens.SNORE_RISE))
        }

        else -> emptyList()
    }
}

/**
 * How the body sits: whether it is the stage's body breathing out, how many rows it is lifted
 * off the grass, and what it casts on the grass.
 */
private enum class Pose(val breathing: Boolean, val lift: Int = 0, val shadow: Layer? = null) {
    Rest(breathing = false),
    Breath(breathing = true),
    Hop(breathing = false, lift = FrameTokens.HOP_HEIGHT, shadow = HopShadow),
}

/** What Kongi sits on, and how many rows of the canvas that leaves in the picture. */
private enum class Seat(val rows: Int) {
    Grass(rows = KongiArt.CANVAS_HEIGHT),
    Bare(rows = KongiFrames.SEAT_ROW + 1),
}

internal data class Face(val eyes: EyeShape, val mouth: PixelGrid, val cheeks: Boolean)

/** [effect] moved [x] columns to the right and [shift] rows lower than its own place. */
private class Placement(val effect: Effect, val x: Int = 0, val shift: Int = 0)

/**
 * Kongi on [seat] in [pose] with [face], and [effects] placed from the top of its head. The
 * face moves with the head: one row down while breathing out, and up with the whole body in a
 * hop. An effect that would start above the canvas starts at its top row instead. [shift] draws
 * all but the grass that many rows lower.
 */
private fun StageArt.draw(
    seat: Seat,
    pose: Pose,
    face: Face,
    effects: List<Placement> = emptyList(),
    shift: Int = 0,
): PixelGrid {
    val body = if (pose.breathing) breath else rest
    val headTop = body.top - pose.lift + shift
    val faceShift = (if (pose.breathing) FrameTokens.BREATH_SINK else 0) - pose.lift + shift
    var grid = PixelGrid.blank(KongiArt.CANVAS_WIDTH, seat.rows)
        .overlay(body.grid, y = headTop)
        .withFace(this, face, faceShift)
    effects.forEach { placement ->
        val top = headTop + placement.effect.fromHeadTop + placement.shift
        grid = grid.overlay(placement.effect.grid, x = placement.x, y = top.coerceAtLeast(0))
    }
    if (seat == Seat.Grass) {
        grid = grid.overlay(Grass.grid, y = Grass.top)
        pose.shadow?.let { grid = grid.overlay(it.grid, y = it.top) }
    }
    return grid
}

/** Draws [face] where [art] has its face, [shift] rows lower. */
internal fun PixelGrid.withFace(art: StageArt, face: Face, shift: Int = 0): PixelGrid {
    val grid = overlay(art.eyes[face.eyes], y = art.eyeRow + shift)
        .overlay(face.mouth, y = art.noseRow + shift)
    return if (face.cheeks) grid.overlay(art.cheeks, y = art.cheekRow + shift) else grid
}

private object FrameTokens {
    const val FRAMES_PER_SECOND = 8
    const val FEEDING_FRAMES_PER_SECOND = 10
    const val BREATH_IN_FRAMES = 6
    const val BREATH_OUT_FRAMES = 2
    const val BLINK_AT = 2
    const val SLEEP_HOLD_FRAMES = 5
    const val BREATH_SINK = 1
    const val HOP_HEIGHT = 3
    const val SNORE_RISE = 1
    const val LEAF_FALL = 6
    const val LEAF_DRIFT = 2
}
