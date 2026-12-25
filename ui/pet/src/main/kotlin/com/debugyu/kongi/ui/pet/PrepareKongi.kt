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

import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage

/**
 * Draws Kongi at [stage] ahead of time: in every mood with and without its grass, asleep in its bed
 * and out of it, and in every act, on any ground. Neither the first screen with Kongi nor a checked
 * habit then has to.
 *
 * Runs on the calling thread; call it off the main one. Pictures already drawn are kept, so
 * calling it again costs nothing.
 */
fun prepareKongi(stage: KongiStage) {
    KongiMood.entries.forEach { mood -> KongiSheets.offGrass(stage, mood) }
    listOf(false, true).forEach { dark ->
        KongiMood.entries.forEach { mood -> KongiSheets.of(stage, mood, onDark = dark) }
    }
    KongiLetters.entries.forEach { letters ->
        KongiSheets.asleep(stage, letters)
        KongiAct.entries.forEach { act -> KongiSheets.following(stage, act, letters) }
    }
    listOf(KongiLetters.Dark, KongiLetters.Light).forEach { KongiSheets.inBed(stage, it) }
}
