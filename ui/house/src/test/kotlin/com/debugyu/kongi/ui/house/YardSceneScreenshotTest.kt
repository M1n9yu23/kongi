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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTestConfig
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import com.debugyu.kongi.core.designsystem.testing.captureThemed
import com.debugyu.kongi.domain.house.model.EffectStrength
import com.debugyu.kongi.domain.house.model.HouseEffect
import com.debugyu.kongi.domain.house.model.PlacedYardItem
import com.debugyu.kongi.domain.house.model.Yard
import com.debugyu.kongi.domain.house.model.YardBackdrop
import com.debugyu.kongi.domain.house.model.YardFence
import com.debugyu.kongi.domain.house.model.YardGround
import com.debugyu.kongi.domain.house.model.YardItem
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The yard in every light and with every part, three to a row. The scene has its own light and
 * shows no text, so there are no night theme or large font variants. Animations are turned off, so
 * every image is the picture a scene rests on.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = ScreenshotDevice.QUALIFIERS)
class YardSceneScreenshotTest {
    @get:Rule val composeRule =
        createComposeRule(ComposeUiTestConfig(effectContext = AnimationsOff))

    private fun sheet(vararg scenes: Pair<Yard, SceneConditions>) = composeRule.captureThemed {
        Column(verticalArrangement = Arrangement.spacedBy(SheetTokens.Gap)) {
            scenes.toList().chunked(SheetTokens.COLUMNS).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(SheetTokens.Gap)) {
                    row.forEach { (yard, conditions) -> Scene(yard, conditions) }
                }
            }
        }
    }

    @Test fun yard_everyLight_swapsTheColours() =
        sheet(*SceneLight.entries.map { Yard.Default to SceneConditions(it) }.toTypedArray())

    @Test fun yard_everyBackdropByDayAndNight_fitsTheYard() = sheet(
        *listOf(SceneLight.Day, SceneLight.Night).flatMap { light ->
            YardBackdrop.entries.map { Yard.Default.copy(backdrop = it) to SceneConditions(light) }
        }.toTypedArray(),
    )

    @Test fun yard_everyFenceAndGround_goTogether() = sheet(
        *YardGround.entries.flatMap { ground ->
            YardFence.entries.map { fence ->
                val yard = Yard.Default.copy(fence = fence, ground = ground, items = emptyList())
                yard to Day
            }
        }.toTypedArray(),
    )

    @Test fun yard_snowing_coversEveryBackdrop() = sheet(
        *YardBackdrop.entries.map {
            val yard = Yard.Default.copy(backdrop = it, fence = YardFence.WoodenFence)
            yard to SceneConditions(SceneLight.Cloudy, setOf(HouseEffect.Snow))
        }.toTypedArray(),
    )

    @Test fun yard_everyItem_standsWhereItIsPut() {
        val yard = Yard.Default.copy(items = EveryItem)
        sheet(
            yard to Day,
            yard to SceneConditions(SceneLight.Night),
            yard to SceneConditions(SceneLight.Cloudy, setOf(HouseEffect.Snow)),
            yard.copy(items = EveryItem.map { it.copy(flipped = true) }) to Day,
            Yard.Default to SceneConditions(SceneLight.Day, spring = true),
        )
    }

    @Test fun yard_everyEffect_showsInOnePicture() = sheet(
        *HouseEffect.entries.filterNot { it.isIndoors }.map { effect ->
            Yard.Default to SceneConditions(lightFor(effect), setOf(effect))
        }.toTypedArray(),
    )

    @Test fun yard_everyStrength_growsDenser() = sheet(
        *listOf(HouseEffect.Rain, HouseEffect.Petals, HouseEffect.Fog).flatMap { effect ->
            EffectStrength.entries.map { strength ->
                Yard.Default to SceneConditions(lightFor(effect), setOf(effect), strength)
            }
        }.toTypedArray(),
    )

    /** Fog changes colours instead of adding any, so each light needs its own. */
    @Test fun yard_fogInEveryLight_fitsTheSky() = sheet(
        *SceneLight.entries.map { light ->
            Yard.Default.copy(items = EveryItem) to SceneConditions(light, setOf(HouseEffect.Fog))
        }.toTypedArray(),
    )

    /** Whatever is being arranged is drawn whole and by daylight, with dots where it can go. */
    @Test fun yard_everyItemPicked_standsOutByDayAndNight() = picked(
        *YardItem.entries.mapIndexed { index, item ->
            val light = if (index / SheetTokens.COLUMNS % 2 == 0) {
                SceneLight.Day
            } else {
                SceneLight.Night
            }
            Triple(Yard.Default.copy(items = EveryItem), SceneConditions(light), item)
        }.toTypedArray(),
    )

    /** The dots have to be seen on every ground, and leave out what lies on it. */
    @Test fun yard_itemPicked_marksEveryGroundByDayAndNight() = picked(
        *listOf(SceneLight.Day, SceneLight.Night).flatMap { light ->
            YardGround.entries.map { ground ->
                Triple(Yard.Default.copy(ground = ground), SceneConditions(light), YardItem.Jars)
            } + Triple(Yard.Default.copy(ground = YardGround.Snow), Day, YardItem.Pond)
        }.toTypedArray(),
    )

    private fun picked(vararg scenes: Triple<Yard, SceneConditions, YardItem>) =
        composeRule.captureThemed {
            Column(verticalArrangement = Arrangement.spacedBy(SheetTokens.Gap)) {
                scenes.toList().chunked(SheetTokens.COLUMNS).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(SheetTokens.Gap)) {
                        row.forEach { (yard, conditions, item) ->
                            YardScene(
                                yard = yard,
                                conditions = conditions,
                                picked = item,
                                modifier = Modifier.width(SheetTokens.Width),
                            )
                        }
                    }
                }
            }
        }

    /** Each of the things a yard is first given, where it goes by itself. */
    @Test fun yard_somethingNewBroughtHome_findsAGoodPlace() {
        val bought = YardItem.entries.filter { it.price > 0 }
        sheet(
            *bought.map { Yard.Default.put(Yard.Default.placeFor(it)) to Day }.toTypedArray(),
            bought.fold(Yard.Default) { yard, item -> yard.put(yard.placeFor(item)) } to Day,
        )
    }

    /** At the size the home screen shows it, seven device pixels to an art pixel. */
    @Test fun yard_phoneWidth_keepsWholePixels() = composeRule.captureThemed {
        YardScene(yard = Yard.Default, conditions = Day)
    }

    @Test
    @Config(qualifiers = "w840dp-h900dp-xhdpi")
    fun yard_tabletWidthAndTallerSky_reachesEveryEdge() = composeRule.captureThemed {
        YardScene(
            yard = Yard.Default.copy(backdrop = YardBackdrop.SnowyVillage),
            conditions = Day,
            rows = SceneFrame.DEFAULT_ROWS + SheetTokens.EXTRA_ROWS,
        )
    }
}

@Composable
private fun Scene(yard: Yard, conditions: SceneConditions) =
    YardScene(yard = yard, conditions = conditions, modifier = Modifier.width(SheetTokens.Width))

private val Day = SceneConditions(SceneLight.Day)

private val EveryItem = listOf(
    PlacedYardItem(YardItem.PersimmonTree, column = 0, row = 4),
    PlacedYardItem(YardItem.StoneLantern, column = 40, row = 6),
    PlacedYardItem(YardItem.Swing, column = 112, row = 12),
    PlacedYardItem(YardItem.Deck, column = 54, row = 22),
    PlacedYardItem(YardItem.Jars, column = 4, row = 20),
    PlacedYardItem(YardItem.Campfire, column = 128, row = 28),
    PlacedYardItem(YardItem.VegetablePatch, column = 4, row = 42),
    PlacedYardItem(YardItem.FlowerBed, column = 48, row = 46),
    PlacedYardItem(YardItem.Pond, column = 94, row = 46),
)

private object SheetTokens {
    const val COLUMNS = 3
    const val EXTRA_ROWS = 30
    val Gap = 4.dp

    /** Two device pixels to an art pixel, a little wider than the yard. */
    val Width = 122.dp
}
