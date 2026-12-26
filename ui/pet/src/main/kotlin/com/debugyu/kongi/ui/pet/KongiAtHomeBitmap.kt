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

import android.graphics.Bitmap
import com.debugyu.kongi.core.pixelart.toBitmap
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage

/**
 * Kongi at [stage] and in [mood] as [KongiAtHome] shows it indoors with animations turned off, for a
 * still picture of a scene. One pixel is one art pixel, for the scene to enlarge with its own, and
 * the lowest row is the one Kongi sits on.
 *
 * While [isInBed], Kongi lies asleep, whatever its [mood]. [isNight] makes the letters it snores
 * lighter.
 */
fun kongiAtHomeBitmap(
    stage: KongiStage,
    mood: KongiMood,
    isNight: Boolean,
    isInBed: Boolean,
): Bitmap {
    val letters = if (isNight) KongiLetters.Light else KongiLetters.Dark
    val frames =
        if (isInBed) KongiFrames.inBed(stage) else KongiFrames.of(stage, mood, onGrass = false)
    val animation = if (isInBed || mood == KongiMood.Asleep) {
        KongiFrames.AsleepAtHome
    } else {
        KongiFrames.AwakeIdle
    }
    return letters.prepare(frames[animation.frames.first()]).toBitmap(letters.palette, scale = 1)
}
