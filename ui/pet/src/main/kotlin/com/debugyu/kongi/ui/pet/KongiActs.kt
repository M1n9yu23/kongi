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
 * are turned off. An act has as many pictures at every stage, so it carries on when Kongi grows in
 * the middle of it.
 */
internal object KongiActs {
    /** The canvas of an act, wider than Kongi's own by what it has around it. */
    const val CANVAS_WIDTH = 70
    const val CANVAS_HEIGHT = 42

    /** Where the canvas of Kongi's own frames is on that of an act. */
    const val KONGI_LEFT = 8
    const val KONGI_TOP = 1

    /** The acts in which something moves. */
    private val moving =
        setOf(KongiAct.Exercise, KongiAct.Sweep, KongiAct.Listen, KongiAct.BrushTeeth) +
            KongiAct.entries.filter { it.isEating }

    /** Returns the pictures of [act] at [stage], or null for [KongiAct.Sleep]: Kongi asleep. */
    fun of(stage: KongiStage, act: KongiAct): List<PixelGrid>? {
        val acts = actsOf(stage)
        val scene = acts.scenes[act] ?: return null
        val art = KongiFrames.artOf(stage)
        val kongi = scene.arms.drawOn(art, acts.bodyWithoutArms).withFace(art, faceOf(act, stage))
        return List(pictureCountOf(act)) { index -> scene.draw(kongi, index) }
    }

    /**
     * Returns how [act] is played: once, for about four seconds. The frames are those of [of], or of
     * a sleeping Kongi for [KongiAct.Sleep].
     */
    fun animationOf(act: KongiAct): FrameAnimation {
        if (act == KongiAct.Sleep) {
            val loop = KongiFrames.AsleepAtHome
            val frames = List(ActTokens.SLEEP_LOOPS) { loop.frames }.flatten()
            return loop.copy(frames = frames, repeats = false)
        }
        val pictures = List(ActTokens.PICTURES) { it % pictureCountOf(act) }
        return FrameAnimation(
            frames = pictures.flatMap { picture -> List(ActTokens.PICTURE_FRAMES) { picture } },
            framesPerSecond = ActTokens.FRAMES_PER_SECOND,
            repeats = false,
        )
    }

    private fun pictureCountOf(act: KongiAct): Int =
        if (act in moving) ActTokens.MOVING_PICTURES else 1

    private fun faceOf(act: KongiAct, stage: KongiStage): Face = when (act) {
        KongiAct.Read, KongiAct.Write -> KongiFrames.faceOf(KongiMood.Calm)

        KongiAct.Drink,
        KongiAct.Sweep,
        KongiAct.Listen,
        KongiAct.BrushTeeth,
        KongiAct.EatBambooShoot,
        KongiAct.EatWatermelon,
        -> KongiFrames.faceOf(KongiMood.Cheerful)

        // The ice pop is in its mouth.
        KongiAct.Exercise, KongiAct.EatIcePop ->
            Face(EyeShape.Squint, KongiActArt.Nose, cheeks = true)

        // The eyes closed with pleasure, without the letters of sleep.
        KongiAct.Sleep, KongiAct.EatSweetPotato -> KongiFrames.faceOf(KongiMood.Asleep)

        // The strawberry would reach the smile of a small Kongi and look like its tongue.
        KongiAct.EatStrawberryCake -> Face(
            eyes = EyeShape.Squint,
            mouth = if (stage < KongiStage.Little) KongiArt.MouthFlat else KongiArt.MouthSmile,
            cheeks = true,
        )
    }

    private fun actsOf(stage: KongiStage): StageActs = when (stage) {
        KongiStage.Newborn -> NewbornActs
        KongiStage.Baby -> BabyActs
        KongiStage.Little -> LittleActs
        KongiStage.Young -> YoungActs
        KongiStage.Grown -> GrownActs
    }
}

private object ActTokens {
    const val MOVING_PICTURES = 2
    const val FRAMES_PER_SECOND = 20

    /** Each picture shows for 0.35 seconds, twelve of them in all. */
    const val PICTURE_FRAMES = 7
    const val PICTURES = 12
    const val SLEEP_LOOPS = 2
}
