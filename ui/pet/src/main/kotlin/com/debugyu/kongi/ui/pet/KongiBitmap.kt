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
 * pixel: the picture [Kongi] starts from, for surfaces drawn outside Compose such as a home screen
 * widget.
 *
 * Pass [onDark] for a dark background: the letters Kongi snores are then lighter.
 *
 * Show it at its own size in device pixels; scaled again, the art pixels blur. Takes about a
 * millisecond, so keep the result rather than drawing it for every frame.
 */
fun kongiBitmap(stage: KongiStage, mood: KongiMood, scale: Int, onDark: Boolean): Bitmap =
    KongiFrames.of(stage, mood)[KongiFrames.REST]
        .toBitmap(if (onDark) KongiActArt.paletteOnDark else KongiArt.palette, scale)

/**
 * The letters Kongi snores in the [kongiBitmap] of it asleep at [stage], alone on a bitmap of the
 * same size. For a surface that learns only when it is shown whether its background is dark, such
 * as a home screen widget: laid over that picture, it can be tinted by then.
 */
fun kongiSnoreBitmap(stage: KongiStage, scale: Int): Bitmap =
    KongiFrames.of(stage, KongiMood.Asleep)[KongiFrames.REST]
        .toBitmap(KongiArt.snorePalette, scale)
