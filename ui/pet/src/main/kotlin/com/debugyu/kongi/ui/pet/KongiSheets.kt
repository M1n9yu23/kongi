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

import com.debugyu.kongi.core.pixelart.PixelPalette
import com.debugyu.kongi.core.pixelart.SpriteSheet
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage

/**
 * Kongi's sprite sheets, each drawn the first time it is asked for and then shared by every
 * screen for the life of the process.
 *
 * All of them together take about 4.5 MB, a fifth of it for each stage, so none is ever dropped.
 * Safe to call from any thread; a caller that needs a sheet another thread is drawing waits for it.
 */
internal object KongiSheets {

    private val onGrass = sheets(onGrass = true)
    private val offGrass = sheets(onGrass = false)

    private val asleepOnDark = asleepOnDark(onGrass = true)
    private val asleepAtNight = asleepOnDark(onGrass = false)

    private val inBed = inBed(KongiArt.palette)
    private val inBedAtNight = inBed(KongiActArt.paletteOnDark)

    private val following = KongiStage.entries.associateWith { stage ->
        KongiAct.entries.associateWith { act -> lazy { sheet(stage, act, KongiActArt.palette) } }
    }
    private val listeningAtNight = KongiStage.entries.associateWith { stage ->
        lazy { sheet(stage, KongiAct.Listen, KongiActArt.paletteOnDark) }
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

    /**
     * Returns the frames of [offGrass] of Kongi asleep, the letters it snores light enough to see in
     * a scene [atNight].
     */
    fun asleep(stage: KongiStage, atNight: Boolean): SpriteSheet =
        if (atNight) asleepAtNight.getValue(stage).value else offGrass(stage, KongiMood.Asleep)

    /** Returns the frames of [KongiFrames.inBed], the letters coloured as in [asleep]. */
    fun inBed(stage: KongiStage, atNight: Boolean): SpriteSheet =
        (if (atNight) inBedAtNight else inBed).getValue(stage).value

    /**
     * Returns the pictures of [KongiActs.of], or null for [KongiAct.Sleep]. The notes of
     * [KongiAct.Listen] are coloured as the letters in [asleep]; the other acts look the same
     * [atNight].
     */
    fun following(stage: KongiStage, act: KongiAct, atNight: Boolean): SpriteSheet? =
        if (atNight && act == KongiAct.Listen) {
            listeningAtNight.getValue(stage).value
        } else {
            following.getValue(stage).getValue(act).value
        }

    private fun sheet(stage: KongiStage, act: KongiAct, palette: PixelPalette): SpriteSheet? =
        KongiActs.of(stage, act)?.let { SpriteSheet.of(it, palette) }

    private fun asleepOnDark(onGrass: Boolean): Map<KongiStage, Lazy<SpriteSheet>> =
        KongiStage.entries.associateWith { stage ->
            lazy {
                val frames = KongiFrames.of(stage, KongiMood.Asleep, onGrass)
                SpriteSheet.of(frames, KongiActArt.paletteOnDark)
            }
        }

    private fun inBed(palette: PixelPalette): Map<KongiStage, Lazy<SpriteSheet>> =
        KongiStage.entries.associateWith { stage ->
            lazy { SpriteSheet.of(KongiFrames.inBed(stage), palette) }
        }

    private fun sheets(onGrass: Boolean): Map<KongiStage, Map<KongiMood, Lazy<SpriteSheet>>> =
        KongiStage.entries.associateWith { stage ->
            KongiMood.entries.associateWith { mood ->
                lazy { SpriteSheet.of(KongiFrames.of(stage, mood, onGrass), KongiArt.palette) }
            }
        }
}
