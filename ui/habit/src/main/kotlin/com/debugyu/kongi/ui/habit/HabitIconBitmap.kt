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

package com.debugyu.kongi.ui.habit

import android.graphics.Bitmap
import com.debugyu.kongi.core.pixelart.toBitmap
import com.debugyu.kongi.domain.habit.model.HabitIcon

/**
 * A habit's pixel [icon] as a bitmap of [scale] by [scale] device pixels per art pixel: the picture
 * [HabitIconImage] draws, for surfaces outside Compose such as a home screen widget.
 *
 * Show it at its own size in device pixels; scaled again, the art pixels blur.
 */
fun habitIconBitmap(icon: HabitIcon, scale: Int): Bitmap =
    HabitIconArt.of(icon).toBitmap(HabitIconArt.palette, scale)
