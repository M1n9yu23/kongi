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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.debugyu.kongi.core.designsystem.component.PixelSwitchRow
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.house.model.EffectStrength
import com.debugyu.kongi.domain.house.model.Furniture
import com.debugyu.kongi.domain.house.model.HouseEffect
import com.debugyu.kongi.domain.house.model.PlacedFurniture
import com.debugyu.kongi.domain.house.model.YardBackdrop
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.ui.house.CabinScene
import com.debugyu.kongi.ui.house.SceneConditions
import com.debugyu.kongi.ui.house.SceneLight
import com.debugyu.kongi.ui.house.bedSpot
import com.debugyu.kongi.ui.house.floorSpot
import com.debugyu.kongi.ui.house.seatSpot
import com.debugyu.kongi.ui.pet.KongiAct
import com.debugyu.kongi.ui.pet.KongiAtHome
import com.debugyu.kongi.ui.pet.rememberKongiAtHomeState

/**
 * The room inside Kongi's house with Kongi in it, and buttons to step through every light, every
 * view from the window, every effect, the colours of the furniture, and what Kongi does at every
 * stage.
 */
@Composable
internal fun CabinSection(modifier: Modifier = Modifier) {
    var light by rememberSaveable { mutableStateOf(SceneLight.Day) }
    var view by rememberSaveable { mutableStateOf(YardBackdrop.BambooGrove) }
    var effect by rememberSaveable { mutableStateOf<HouseEffect?>(null) }
    var strength by rememberSaveable { mutableStateOf(EffectStrength.Normal) }
    var colorStep by rememberSaveable { mutableIntStateOf(0) }
    var everyPiece by rememberSaveable { mutableStateOf(false) }
    var stage by rememberSaveable { mutableStateOf(KongiStage.Little) }
    var act by rememberSaveable { mutableStateOf<KongiAct?>(null) }
    var feedings by rememberSaveable { mutableIntStateOf(0) }
    var asleep by rememberSaveable { mutableStateOf(false) }
    val kongi = rememberKongiAtHomeState(
        stage = stage,
        mood = if (asleep) KongiMood.Asleep else KongiMood.Cheerful,
        feedings = feedings,
        act = act,
        isStill = false,
    )
    val gap = AppTheme.spacing.itemGap
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(gap)) {
        Text(
            text = stringResource(R.string.catalog_cabin_title),
            style = AppTheme.typography.titleMedium,
        )
        val cabin = Cabin(
            view = view,
            furniture = if (everyPiece) CabinTokens.EveryPiece else Cabin.Default.furniture,
            colors = Furniture.entries.filter { it.colors.isNotEmpty() }
                .associateWith { it.colors[colorStep % it.colors.size] },
        )
        val bed = cabin.bedSpot.takeIf { kongi.isAsleep }
        val spot = bed ?: if (kongi.needsFloor) cabin.floorSpot else cabin.seatSpot
        CabinScene(
            cabin = cabin,
            conditions = SceneConditions(
                light = light,
                effects = setOfNotNull(effect),
                strength = strength,
            ),
            spot = spot,
        ) {
            KongiAtHome(
                state = kongi,
                artPixelSize = artPixelSize,
                isNight = light == SceneLight.Night,
                isOutdoors = false,
                isInBed = bed != null,
                modifier = Modifier.at(spot),
            )
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(gap),
            verticalArrangement = Arrangement.spacedBy(gap),
        ) {
            NextButton(R.string.catalog_scene_next_light) {
                light = SceneLight.entries.after(light)
            }
            NextButton(R.string.catalog_cabin_next_view) { view = YardBackdrop.entries.after(view) }
            NextButton(R.string.catalog_cabin_next_colors) { colorStep++ }
            NextButton(R.string.catalog_scene_next_effect) {
                effect = HouseEffect.entries.afterOrNone(effect)
            }
            NextButton(R.string.catalog_scene_next_strength) {
                strength = EffectStrength.entries.after(strength)
            }
            NextButton(R.string.catalog_kongi_next_stage) {
                stage = KongiStage.entries.after(stage)
            }
            NextButton(R.string.catalog_cabin_next_act) {
                act = act?.let { KongiAct.entries.after(it) } ?: KongiAct.entries.first()
                feedings++
            }
        }
        PixelSwitchRow(
            text = stringResource(R.string.catalog_cabin_asleep),
            checked = asleep,
            onCheckedChange = { asleep = it },
        )
        PixelSwitchRow(
            text = stringResource(R.string.catalog_cabin_every_piece),
            checked = everyPiece,
            onCheckedChange = { everyPiece = it },
        )
    }
}

private object CabinTokens {
    val EveryPiece = listOf(
        PlacedFurniture(Furniture.SeaPicture, column = 4, row = -52),
        PlacedFurniture(Furniture.LeafPicture, column = 24, row = -52),
        PlacedFurniture(Furniture.Clock, column = 104, row = -52),
        PlacedFurniture(Furniture.PaperLantern, column = 124, row = -50),
        PlacedFurniture(Furniture.Bookshelf, column = 2, row = 2),
        PlacedFurniture(Furniture.FloorLamp, column = 23, row = 3),
        PlacedFurniture(Furniture.Desk, column = 40, row = 4),
        PlacedFurniture(Furniture.PottedBamboo, column = 92, row = 3),
        PlacedFurniture(Furniture.Stove, column = 130, row = 5),
        PlacedFurniture(Furniture.Bed, column = 2, row = 24),
        PlacedFurniture(Furniture.Rug, column = 49, row = 31),
        PlacedFurniture(Furniture.Sofa, column = 118, row = 24, flipped = true),
        PlacedFurniture(Furniture.Cushion, column = 14, row = 40),
        PlacedFurniture(Furniture.TeaTable, column = 114, row = 41),
    )
}
