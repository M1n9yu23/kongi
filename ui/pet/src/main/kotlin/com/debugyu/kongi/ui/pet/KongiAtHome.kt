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

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.pixelart.PixelSprite
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage

/**
 * Kongi in a scene of its house, doing what [state] says. It sits on whatever the scene has there:
 * there is no patch of grass, and the lowest row of the sprite is the one Kongi sits on.
 *
 * What Kongi holds and has around it while it follows a habit is drawn past the bounds of this
 * composable, which stay those of Kongi alone, so that neither its place nor what can be tapped
 * changes with what it does.
 *
 * While [isInBed], Kongi lies asleep with its head where a pillow is and expects the scene to draw the
 * blanket over it, whatever it does otherwise.
 *
 * Pass [isNight] for a scene in the colours of the night: the letters Kongi snores and the notes it
 * hears are then lighter. When it [isOutdoors] they are outlined instead, at any time of day, to
 * stand out from whatever landscape is behind them.
 *
 * Art pixels are [artPixelSize] rounded down to whole device pixels, as in [PixelSprite].
 */
@Composable
fun KongiAtHome(
    state: KongiAtHomeState,
    artPixelSize: Dp,
    isNight: Boolean,
    isOutdoors: Boolean,
    modifier: Modifier = Modifier,
    isInBed: Boolean = false,
    contentDescription: String? = kongiDescription(state),
) {
    val letters = when {
        isOutdoors -> KongiLetters.Outlined
        isNight -> KongiLetters.Light
        else -> KongiLetters.Dark
    }
    val doing = state.doing
    val act = (doing as? KongiDoing.Following)?.act
    val acting = if (act == null || isInBed) {
        null
    } else {
        KongiSheets.following(state.stage, act, letters)
    }
    PixelSprite(
        sheet = when {
            isInBed -> KongiSheets.inBed(state.stage, letters)
            acting != null -> acting
            state.isAsleep -> KongiSheets.asleep(state.stage, letters)
            else -> KongiSheets.offGrass(state.stage, state.mood)
        },
        artPixelSize = artPixelSize,
        contentDescription = contentDescription,
        modifier = if (acting == null) modifier else modifier.sizedAsKongiAlone(),
        frameIndex = { state.frameOf(doing) },
    )
}

/**
 * Lays out a sprite on the canvas of an act as if it were as large as the canvas of Kongi's other
 * frames, with Kongi in the same place, and lets the rest of it reach outside.
 */
private fun Modifier.sizedAsKongiAlone(): Modifier = layout { measurable, _ ->
    val placeable = measurable.measure(Constraints())
    val cell = placeable.width / KongiActs.CANVAS_WIDTH
    layout(KongiArt.CANVAS_WIDTH * cell, (KongiFrames.SEAT_ROW + 1) * cell) {
        placeable.place(-KongiActs.KONGI_LEFT * cell, -KongiActs.KONGI_TOP * cell)
    }
}

@Preview
@Composable
private fun KongiAtHomePreview() {
    KongiAtHome(
        state = rememberKongiAtHomeState(
            stage = KongiStage.Little,
            mood = KongiMood.Cheerful,
            feedings = 0,
            act = null,
            isStill = false,
        ),
        artPixelSize = 4.dp,
        isNight = false,
        isOutdoors = false,
    )
}
