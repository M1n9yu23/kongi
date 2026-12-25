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

package com.debugyu.kongi.ui.postcard

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.createBitmap
import com.debugyu.kongi.core.pixelart.ArtColors
import com.debugyu.kongi.core.pixelart.toBitmap
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.domain.postcard.model.PostcardPlace
import com.debugyu.kongi.domain.postcard.model.Season

/**
 * The picture of a postcard as a wallpaper for a screen of [width] by [height] device pixels: right
 * across it, with the bottom of the picture at the bottom and more sky above. On a screen too wide
 * for its height the top of the picture is cut off instead.
 *
 * Every art pixel covers the same whole number of device pixels, so up to one of them is lost at the
 * sides. Takes a few milliseconds; call it off the main thread.
 */
fun postcardWallpaper(
    place: PostcardPlace,
    season: Season,
    stage: KongiStage,
    width: Int,
    height: Int,
): Bitmap {
    require(width > 0 && height > 0) { "A wallpaper cannot be ${width}x$height" }
    val scale = ceilDiv(width, PostcardScene.WIDTH)
    val rows = maxOf(ceilDiv(height, scale), PostcardScene.HEIGHT)
    val art = SkyAbove.of(place, season)
        .over(sceneOf(place, season).draw(stage), rows = rows - PostcardScene.HEIGHT)
        .toBitmap(PostcardColors.palette, scale = 1)
    val left = (width - art.width * scale) / 2
    return createBitmap(width, height).also {
        Canvas(it).drawArt(art, left = left, top = height - art.height * scale, scale = scale)
    }
}

/**
 * The front of a postcard, with its paper edge, as a picture to send to someone:
 * [SENT_WIDTH] by [SENT_HEIGHT] pixels whatever the device. It has nothing in it that the user wrote.
 *
 * Takes a few milliseconds; call it off the main thread.
 */
fun postcardFrontBitmap(place: PostcardPlace, season: Season, stage: KongiStage): Bitmap {
    val art = sceneOf(place, season).draw(stage).toBitmap(PostcardColors.palette, scale = 1)
    val ink = ArtColors.Grove.ink.toArgb()
    val frame = SENT_FRAME
    return createBitmap(SENT_WIDTH, SENT_HEIGHT).also {
        val canvas = Canvas(it)
        canvas.drawColor(ink)
        canvas.drawInset(ArtColors.Grove.fur.toArgb(), inset = SENT_UNIT)
        canvas.drawInset(ink, inset = frame - SENT_UNIT)
        canvas.drawArt(art, left = frame, top = frame, scale = SENT_SCALE)
    }
}

private fun Canvas.drawInset(color: Int, inset: Int) = drawRect(
    Rect(inset, inset, width - inset, height - inset),
    Paint().apply { this.color = color },
)

/** Enlarges without smoothing: a bitmap paint does not filter unless asked to. */
private fun Canvas.drawArt(art: Bitmap, left: Int, top: Int, scale: Int) = drawBitmap(
    art,
    null,
    Rect(left, top, left + art.width * scale, top + art.height * scale),
    Paint().apply { isFilterBitmap = false },
)

private fun ceilDiv(value: Int, by: Int): Int = (value + by - 1) / by

/** Pixels to an art pixel, twice what the lines of the frame are thick. */
private const val SENT_SCALE = 12
private const val SENT_UNIT = SENT_SCALE / 2
private const val SENT_FRAME = PostcardFrontSize.FRAME_UNITS * SENT_UNIT

internal const val SENT_WIDTH = PostcardPictureDefaults.WIDTH * SENT_SCALE + 2 * SENT_FRAME
internal const val SENT_HEIGHT = PostcardPictureDefaults.HEIGHT * SENT_SCALE + 2 * SENT_FRAME
