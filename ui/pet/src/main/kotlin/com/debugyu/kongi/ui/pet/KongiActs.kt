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

/**
 * The pictures of each [KongiAct], and how long it takes.
 *
 * An act has one picture, or two that take turns when something in it moves. Kongi itself keeps
 * still, so that the picture alone tells what it does: that is all there is to see while animations
 * are turned off.
 */
internal object KongiActs {
    /** The canvas of an act, wider than Kongi's own by what it has around it. */
    const val CANVAS_WIDTH = 70
    const val CANVAS_HEIGHT = 42

    /** Where the canvas of Kongi's own frames is on that of an act. */
    const val KONGI_LEFT = 8
    const val KONGI_TOP = 1

    /** Whether Kongi at [stage] can do [act]: sleep at any stage, and what [of] has pictures of. */
    fun canDo(stage: KongiStage, act: KongiAct): Boolean =
        act == KongiAct.Sleep || KongiActArt.bodyWithoutArms(stage) != null

    /**
     * Returns the pictures of [act] at [stage], or null where there are none: [KongiAct.Sleep] is
     * Kongi asleep, and the other acts are only drawn for some stages.
     */
    fun of(stage: KongiStage, act: KongiAct): List<PixelGrid>? {
        val scene = scenes[act] ?: return null
        val bare = KongiActArt.bodyWithoutArms(stage) ?: return null
        val kongi = scene.arms.drawOn(KongiFrames.artOf(stage), bare)
            .withFace(KongiFrames.artOf(stage), scene.face)
        return List(scene.pictureCount) { index -> scene.draw(kongi, index) }
    }

    /**
     * Returns how [act] is played: once, for about four seconds. The frames are those of [of], or of
     * a sleeping Kongi for [KongiAct.Sleep].
     */
    fun animationOf(act: KongiAct): FrameAnimation = scenes[act]?.let { scene ->
        val turn = List(scene.pictureCount) { picture ->
            List(ActTokens.PICTURE_FRAMES) { picture }
        }
        FrameAnimation(
            frames = List(ActTokens.PICTURES) { turn[it % turn.size] }.flatten(),
            framesPerSecond = ActTokens.FRAMES_PER_SECOND,
            repeats = false,
        )
    } ?: KongiFrames.AsleepAtHome.let { loop ->
        loop.copy(frames = List(ActTokens.SLEEP_LOOPS) { loop.frames }.flatten(), repeats = false)
    }

    private val scenes: Map<KongiAct, ActScene> = with(KongiActArt) {
        mapOf(
            KongiAct.Read to ActScene(
                face = KongiFrames.faceOf(KongiMood.Calm),
                things = listOf(Thing(Book)),
            ),
            KongiAct.Drink to ActScene(
                face = KongiFrames.faceOf(KongiMood.Cheerful),
                things = listOf(Thing(Glass), Thing(Bottle)),
            ),
            KongiAct.Exercise to ActScene(
                face = Face(EyeShape.Squint, Nose, cheeks = true),
                behind = listOf(Thing(RaisedArms, stepY = -1)),
                things = listOf(Thing(Barbell, stepY = -1)),
            ),
            KongiAct.Sweep to ActScene(
                face = KongiFrames.faceOf(KongiMood.Cheerful),
                arms = Arms.Left,
                things = listOf(
                    Thing(Kerchief),
                    Thing(Broom),
                    Thing(Litter, stepX = 1),
                ),
            ),
            KongiAct.Write to ActScene(
                face = KongiFrames.faceOf(KongiMood.Calm),
                things = listOf(Thing(Desk)),
            ),
            KongiAct.Listen to ActScene(
                face = KongiFrames.faceOf(KongiMood.Cheerful),
                arms = Arms.Both,
                things = listOf(
                    Thing(Headphones),
                    Thing(BigNote, stepY = 1),
                    Thing(SmallNote, stepY = -1),
                ),
            ),
            KongiAct.BrushTeeth to ActScene(
                face = KongiFrames.faceOf(KongiMood.Cheerful),
                arms = Arms.Left,
                things = listOf(
                    Thing(Toothbrush),
                    Thing(RisingBubbles, stepY = -1),
                    Thing(SinkingBubble, stepY = 1),
                ),
            ),
        )
    }
}

/**
 * One act: the [face] Kongi makes, which of its own [arms] it has at its sides, and what is drawn
 * [behind] it and in front of it, back to front. The other arms are part of the things they hold.
 */
private class ActScene(
    val face: Face,
    val arms: Arms = Arms.None,
    val behind: List<Thing> = emptyList(),
    val things: List<Thing>,
) {
    val pictureCount: Int =
        if ((behind + things).any { it.stepX != 0 || it.stepY != 0 }) MOVING_PICTURES else 1

    /** Returns picture [index] with [kongi], drawn on its own canvas, among the things. */
    fun draw(kongi: PixelGrid, index: Int): PixelGrid =
        PixelGrid.blank(KongiActs.CANVAS_WIDTH, KongiActs.CANVAS_HEIGHT)
            .overlayAll(behind, index)
            .overlay(kongi, x = KongiActs.KONGI_LEFT, y = KongiActs.KONGI_TOP)
            .overlayAll(things, index)

    private fun PixelGrid.overlayAll(things: List<Thing>, index: Int): PixelGrid =
        things.fold(this) { grid, thing ->
            val prop = thing.prop.grid
            val left = KongiActs.KONGI_LEFT + thing.prop.left + thing.stepX * index
            val top = KongiActs.KONGI_TOP + thing.prop.top + thing.stepY * index
            check(left in 0..grid.width - prop.width && top in 0..grid.height - prop.height) {
                "The canvas of an act cuts a thing at column $left and row $top"
            }
            grid.overlay(prop, x = left, y = top)
        }

    private companion object {
        const val MOVING_PICTURES = 2
    }
}

/** A [prop] in an act, moved in the second picture by [stepX] columns and [stepY] rows. */
private class Thing(val prop: Prop, val stepX: Int = 0, val stepY: Int = 0)

/** Which of its arms Kongi has at its sides. */
private enum class Arms {
    None,

    /** The left one in the picture. */
    Left,
    Both,
    ;

    /** Returns the body of [art] at rest with these arms, given the same body [bare] of them. */
    fun drawOn(art: StageArt, bare: Layer): PixelGrid {
        val canvas = PixelGrid.blank(KongiArt.CANVAS_WIDTH, KongiFrames.SEAT_ROW + 1)
        val body = canvas.overlay(bare.grid, y = bare.top)
        // The two halves of the body do not share a pixel, so its left half has the left arm.
        val columns = when (this) {
            None -> return body
            Left -> KongiArt.CANVAS_WIDTH / 2
            Both -> KongiArt.CANVAS_WIDTH
        }
        val rest = PixelGrid.blank(columns, art.rest.grid.height).overlay(art.rest.grid)
        return body.overlay(rest, y = art.rest.top)
    }
}

private object ActTokens {
    const val FRAMES_PER_SECOND = 20

    /** Each picture shows for 0.35 seconds, twelve of them in all. */
    const val PICTURE_FRAMES = 7
    const val PICTURES = 12
    const val SLEEP_LOOPS = 2
}
