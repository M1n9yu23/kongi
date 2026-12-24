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
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.pixelart.PixelSprite
import com.debugyu.kongi.core.pixelart.play
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage

/**
 * Kongi at [stage] and in [mood], sitting on its patch of grass and breathing, blinking or snoring
 * in a loop.
 *
 * Each time [feedings] goes up while Kongi is shown, a bamboo leaf falls, Kongi munches it, hops
 * once and comes to rest in [mood], in 0.7 seconds; pass the new mood in the same update as the
 * new count. Coming into view, rotating the screen or counting down (an undone check) plays
 * nothing. Changing [stage] or [mood] swaps the picture without restarting the loop.
 *
 * Art pixels are [artPixelSize] rounded down to whole device pixels, as in [PixelSprite]. With
 * animations turned off in the system settings, Kongi stays still at rest in [mood].
 *
 * Without [onGrass] the patch of grass is left out and the sprite ends at the row Kongi sits on, so
 * that it can be placed on something else, such as the floor of a scene. While [isStill], Kongi
 * stays at rest as it does with animations turned off.
 */
@Composable
fun Kongi(
    stage: KongiStage,
    mood: KongiMood,
    artPixelSize: Dp,
    modifier: Modifier = Modifier,
    feedings: Int = 0,
    onGrass: Boolean = true,
    isStill: Boolean = false,
    contentDescription: String? = kongiDescription(stage, mood),
) {
    val frame by rememberKongiFrame(mood, feedings, isStill)
    PixelSprite(
        sheet = KongiSheets.of(stage, mood, onGrass),
        artPixelSize = artPixelSize,
        contentDescription = contentDescription,
        modifier = modifier,
        frameIndex = { frame },
    )
}

/**
 * Plays the feeding reaction once for every rise in [feedings], then [mood]'s idle loop.
 *
 * The idle loop restarts only when Kongi falls asleep or wakes up; moods that share a loop keep
 * its timing.
 */
@Composable
private fun rememberKongiFrame(mood: KongiMood, feedings: Int, isStill: Boolean): State<Int> {
    val reactedTo = remember { mutableIntStateOf(feedings) }
    val idle = KongiFrames.idle(mood)
    return produceState(initialValue = KongiFrames.REST, idle, feedings, isStill) {
        val fed = feedings > reactedTo.intValue
        reactedTo.intValue = feedings
        if (isStill) {
            value = KongiFrames.REST
            return@produceState
        }
        if (fed) KongiFrames.Feeding.play { value = it }
        idle.play { value = it }
    }
}

@Preview
@Composable
private fun KongiPreview() {
    Kongi(
        stage = KongiStage.Grown,
        mood = KongiMood.Sparkling,
        artPixelSize = PreviewTokens.ArtPixelSize,
    )
}

private object PreviewTokens {
    val ArtPixelSize = 4.dp
}
