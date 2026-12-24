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

import com.debugyu.kongi.core.pixelart.SpriteSheet
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage

/**
 * Kongi's sprite sheets, each drawn the first time it is asked for and then shared by every
 * screen for the life of the process.
 *
 * All of them together take under 4 MB, so none is ever dropped. Safe to call from any thread; a
 * caller that needs a sheet another thread is drawing waits for it.
 */
internal object KongiSheets {

    private val onGrass = sheets(onGrass = true)
    private val offGrass = sheets(onGrass = false)

    private val inBed = KongiStage.entries.associateWith { stage ->
        lazy { SpriteSheet.of(KongiFrames.inBed(stage), KongiActArt.inBedPalette) }
    }

    private val following = KongiStage.entries.associateWith { stage ->
        KongiAct.entries.associateWith { act ->
            lazy { KongiActs.of(stage, act)?.let { SpriteSheet.of(it, KongiActArt.palette) } }
        }
    }

    /**
     * Returns the frames of Kongi at [stage] and in [mood], in the order of [KongiFrames], sitting
     * on its patch of grass or, without [onGrass], on nothing.
     */
    fun of(stage: KongiStage, mood: KongiMood, onGrass: Boolean = true): SpriteSheet =
        (if (onGrass) this.onGrass else offGrass).getValue(stage).getValue(mood).value

    /** Returns the frames of [of] without the grass, ending at the row Kongi sits on. */
    fun offGrass(stage: KongiStage, mood: KongiMood): SpriteSheet =
        offGrass.getValue(stage).getValue(mood).value

    /** Returns the frames of [KongiFrames.inBed]. */
    fun inBed(stage: KongiStage): SpriteSheet = inBed.getValue(stage).value

    /** Returns the pictures of [KongiActs.of], or null where it has none. */
    fun following(stage: KongiStage, act: KongiAct): SpriteSheet? =
        following.getValue(stage).getValue(act).value

    private fun sheets(onGrass: Boolean): Map<KongiStage, Map<KongiMood, Lazy<SpriteSheet>>> =
        KongiStage.entries.associateWith { stage ->
            KongiMood.entries.associateWith { mood ->
                lazy { SpriteSheet.of(KongiFrames.of(stage, mood, onGrass), KongiArt.palette) }
            }
        }
}
