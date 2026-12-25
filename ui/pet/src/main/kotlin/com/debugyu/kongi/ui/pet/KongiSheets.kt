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

import com.debugyu.kongi.core.pixelart.PixelGrid
import com.debugyu.kongi.core.pixelart.SpriteSheet
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage

/**
 * Kongi's sprite sheets, each drawn the first time it is asked for and then shared by every
 * screen for the life of the process.
 *
 * All of them together take about 5 MB, a fifth of it for each stage, so none is ever dropped.
 * Safe to call from any thread; a caller that needs a sheet another thread is drawing waits for it.
 */
internal object KongiSheets {

    private val onGrass = sheets(onGrass = true)
    private val offGrass = sheets(onGrass = false)

    private val asleepOnDark = eachStage { stage ->
        sheet(KongiFrames.of(stage, KongiMood.Asleep, onGrass = true), KongiLetters.Light)
    }
    private val asleep = eachLetters { stage, letters ->
        sheet(KongiFrames.of(stage, KongiMood.Asleep, onGrass = false), letters)
    }
    private val inBed = eachLetters { stage, letters ->
        sheet(KongiFrames.inBed(stage), letters)
    }

    private val following = KongiAct.entries.associateWith { act ->
        eachStage { stage -> sheet(stage, act, KongiLetters.Dark) }
    }
    private val listening = eachLetters { stage, letters ->
        sheet(stage, KongiAct.Listen, letters)
    }

    /**
     * Returns the frames of Kongi at [stage] and in [mood], in the order of [KongiFrames], sitting
     * on its patch of grass. The letters it snores are light enough to see [onDark] ground.
     */
    fun of(stage: KongiStage, mood: KongiMood, onDark: Boolean): SpriteSheet =
        if (onDark && mood == KongiMood.Asleep) {
            asleepOnDark.getValue(stage).value
        } else {
            onGrass.getValue(stage).getValue(mood).value
        }

    /** Returns the frames of [of] without the grass, ending at the row Kongi sits on. */
    fun offGrass(stage: KongiStage, mood: KongiMood): SpriteSheet =
        offGrass.getValue(stage).getValue(mood).value

    /** Returns the frames of [offGrass] of Kongi asleep, snoring [letters]. */
    fun asleep(stage: KongiStage, letters: KongiLetters): SpriteSheet =
        if (letters == KongiLetters.Dark) {
            offGrass(stage, KongiMood.Asleep)
        } else {
            asleep.getValue(letters).getValue(stage).value
        }

    /** Returns the frames of [KongiFrames.inBed], snoring [letters]. */
    fun inBed(stage: KongiStage, letters: KongiLetters): SpriteSheet =
        inBed.getValue(letters).getValue(stage).value

    /**
     * Returns the pictures of [KongiActs.of], or null for [KongiAct.Sleep]. The notes of
     * [KongiAct.Listen] look like [letters]; the other acts are the same with any of them.
     */
    fun following(stage: KongiStage, act: KongiAct, letters: KongiLetters): SpriteSheet? =
        if (act == KongiAct.Listen) {
            listening.getValue(letters).getValue(stage).value
        } else {
            following.getValue(act).getValue(stage).value
        }

    private fun sheet(stage: KongiStage, act: KongiAct, letters: KongiLetters): SpriteSheet? =
        KongiActs.of(stage, act)?.let { sheet(it, letters) }

    private fun sheet(frames: List<PixelGrid>, letters: KongiLetters): SpriteSheet =
        SpriteSheet.of(frames.map(letters::prepare), letters.palette)

    private fun <T> eachLetters(
        draw: (KongiStage, KongiLetters) -> T,
    ): Map<KongiLetters, Map<KongiStage, Lazy<T>>> = KongiLetters.entries.associateWith { letters ->
        eachStage { stage -> draw(stage, letters) }
    }

    private fun <T> eachStage(draw: (KongiStage) -> T): Map<KongiStage, Lazy<T>> =
        KongiStage.entries.associateWith { stage -> lazy { draw(stage) } }

    private fun sheets(onGrass: Boolean): Map<KongiStage, Map<KongiMood, Lazy<SpriteSheet>>> =
        KongiStage.entries.associateWith { stage ->
            KongiMood.entries.associateWith { mood ->
                lazy { sheet(KongiFrames.of(stage, mood, onGrass), KongiLetters.Dark) }
            }
        }
}
