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
 * Kongi at [stage] and in [mood], at rest, as a bitmap of [scale] by [scale] device pixels per art
 * pixel: the picture [Kongi] starts from, for surfaces drawn outside Compose such as a watch tile.
 *
 * Show it at its own size in device pixels; scaled again, the art pixels blur. Takes about a
 * millisecond, so keep the result rather than drawing it for every frame.
 */
fun kongiBitmap(stage: KongiStage, mood: KongiMood, scale: Int): Bitmap =
    KongiFrames.of(stage, mood)[KongiFrames.REST].toBitmap(KongiArt.palette, scale)
