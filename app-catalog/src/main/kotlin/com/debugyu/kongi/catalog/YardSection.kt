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

package com.debugyu.kongi.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.debugyu.kongi.core.designsystem.component.PixelSwitchRow
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.domain.house.model.EffectStrength
import com.debugyu.kongi.domain.house.model.HouseEffect
import com.debugyu.kongi.domain.house.model.PlacedYardItem
import com.debugyu.kongi.domain.house.model.Yard
import com.debugyu.kongi.domain.house.model.YardBackdrop
import com.debugyu.kongi.domain.house.model.YardFence
import com.debugyu.kongi.domain.house.model.YardGround
import com.debugyu.kongi.domain.house.model.YardItem
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.ui.house.SceneConditions
import com.debugyu.kongi.ui.house.SceneLight
import com.debugyu.kongi.ui.house.YardScene
import com.debugyu.kongi.ui.house.floorSpot
import com.debugyu.kongi.ui.pet.KongiAtHome
import com.debugyu.kongi.ui.pet.rememberKongiAtHomeState

/**
 * The yard of Kongi's house with Kongi on its deck, and buttons to step through every light,
 * backdrop, fence, floor and effect, in any combination.
 */
@Composable
internal fun YardSection(modifier: Modifier = Modifier) {
    var light by rememberSaveable { mutableStateOf(SceneLight.Day) }
    var backdrop by rememberSaveable { mutableStateOf(YardBackdrop.BambooGrove) }
    var fence by rememberSaveable { mutableStateOf(YardFence.StoneWall) }
    var ground by rememberSaveable { mutableStateOf(YardGround.Grass) }
    var effect by rememberSaveable { mutableStateOf<HouseEffect?>(null) }
    var strength by rememberSaveable { mutableStateOf(EffectStrength.Normal) }
    var spring by rememberSaveable { mutableStateOf(false) }
    var everyItem by rememberSaveable { mutableStateOf(false) }
    val gap = AppTheme.spacing.itemGap
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(gap)) {
        Text(
            text = stringResource(R.string.catalog_yard_title),
            style = AppTheme.typography.titleMedium,
        )
        val yard = Yard(
            backdrop = backdrop,
            fence = fence,
            ground = ground,
            items = if (everyItem) SceneTokens.EveryItem else Yard.Default.items,
        )
        YardScene(
            yard = yard,
            conditions = SceneConditions(
                light = light,
                effects = setOfNotNull(effect),
                strength = strength,
                spring = spring,
            ),
            spot = yard.floorSpot,
        ) {
            KongiAtHome(
                state = rememberKongiAtHomeState(
                    stage = KongiStage.Little,
                    mood = KongiMood.Cheerful,
                    feedings = 0,
                    act = null,
                    isStill = false,
                ),
                artPixelSize = artPixelSize,
                isNight = light == SceneLight.Night,
                isOutdoors = true,
                modifier = Modifier.at(yard.floorSpot),
            )
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(gap),
            verticalArrangement = Arrangement.spacedBy(gap),
        ) {
            NextButton(R.string.catalog_scene_next_light) {
                light = SceneLight.entries.after(light)
            }
            NextButton(R.string.catalog_scene_next_backdrop) {
                backdrop = YardBackdrop.entries.after(backdrop)
            }
            NextButton(R.string.catalog_scene_next_fence) { fence = YardFence.entries.after(fence) }
            NextButton(R.string.catalog_scene_next_ground) {
                ground = YardGround.entries.after(ground)
            }
            NextButton(R.string.catalog_scene_next_effect) {
                effect = HouseEffect.entries.afterOrNone(effect)
            }
            NextButton(R.string.catalog_scene_next_strength) {
                strength = EffectStrength.entries.after(strength)
            }
        }
        PixelSwitchRow(
            text = stringResource(R.string.catalog_scene_spring),
            checked = spring,
            onCheckedChange = { spring = it },
        )
        PixelSwitchRow(
            text = stringResource(R.string.catalog_scene_every_item),
            checked = everyItem,
            onCheckedChange = { everyItem = it },
        )
    }
}

private object SceneTokens {
    val EveryItem = listOf(
        PlacedYardItem(YardItem.PersimmonTree, column = 0, depth = 4),
        PlacedYardItem(YardItem.StoneLantern, column = 40, depth = 6),
        PlacedYardItem(YardItem.Swing, column = 112, depth = 12),
        PlacedYardItem(YardItem.Deck, column = 54, depth = 22),
        PlacedYardItem(YardItem.Jars, column = 4, depth = 20),
        PlacedYardItem(YardItem.Campfire, column = 128, depth = 28),
        PlacedYardItem(YardItem.VegetablePatch, column = 4, depth = 42),
        PlacedYardItem(YardItem.FlowerBed, column = 48, depth = 46),
        PlacedYardItem(YardItem.Pond, column = 94, depth = 46, flipped = true),
    )
}
