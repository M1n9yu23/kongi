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

package com.debugyu.kongi.ui.house

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.house.model.HouseEffect
import com.debugyu.kongi.domain.house.model.Yard

/**
 * A small picture of [effect], for a list to choose from: in the yard or the cabin everyone starts
 * with, in the light that shows it best rather than the one there is now. It fills the width it is
 * given, is half as high, and stands still. Decorative: accessibility services skip it.
 */
@Composable
fun EffectPicture(effect: HouseEffect, modifier: Modifier = Modifier) {
    val cutout = remember(effect) { if (effect.isIndoors) indoors(effect) else outdoors(effect) }
    SceneCutoutPicture(cutout, modifier)
}

/** The light each effect looks best in. */
internal fun lightFor(effect: HouseEffect): SceneLight = when (effect) {
    HouseEffect.Butterflies, HouseEffect.Petals, HouseEffect.SunDust -> SceneLight.Day
    HouseEffect.Rain, HouseEffect.Snow -> SceneLight.Cloudy
    HouseEffect.Fog -> SceneLight.Misty
    HouseEffect.FallingLeaves -> SceneLight.Dusk
    HouseEffect.Fireflies, HouseEffect.ShootingStars, HouseEffect.Steam -> SceneLight.Night
}

private fun outdoors(effect: HouseEffect): SceneCutout {
    val conditions = SceneConditions(lightFor(effect), setOf(effect))
    val tables = SceneTables.outdoors(conditions.light)
    return SceneCutout(
        across = EffectPictureTokens.YardColumns,
        rows = EffectPictureTokens.YardRows,
        tables = tables,
        effects = yardEffects(Yard.Default, conditions, tables),
        paint = { drawYard(Yard.Default, conditions) },
    )
}

private fun indoors(effect: HouseEffect): SceneCutout {
    val conditions = SceneConditions(lightFor(effect), setOf(effect))
    val tables = SceneTables.indoors(conditions.light)
    return SceneCutout(
        across = with(EffectPictureTokens) {
            if (effect == HouseEffect.Steam) SteamColumns else SunbeamColumns
        },
        rows = EffectPictureTokens.CabinRows,
        tables = tables,
        effects = cabinEffects(conditions, tables, Cabin.Default.steamSources()),
        paint = { drawCabin(Cabin.Default, conditions) },
    )
}

private object EffectPictureTokens {
    /** Sky, bamboo and the fence, over some of the ground that petals and leaves lie on. */
    val YardColumns = 30 until 134
    val YardRows = -36 until 16

    /** The window and the beam that falls through it. */
    val SunbeamColumns = 30 until 134

    /** The stove with its kettle, and the cup on the table in front of it. */
    val SteamColumns = 56 until 160
    val CabinRows = -34 until 18
}

@Preview(widthDp = 180)
@Composable
private fun EffectPicturePreview() = Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
    HouseEffect.entries.forEach { EffectPicture(it) }
}
