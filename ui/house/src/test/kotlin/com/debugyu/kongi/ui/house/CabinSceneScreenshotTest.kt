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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ComposeUiTestConfig
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import com.debugyu.kongi.core.designsystem.testing.captureThemed
import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.house.model.CabinFloor
import com.debugyu.kongi.domain.house.model.CabinWallpaper
import com.debugyu.kongi.domain.house.model.Furniture
import com.debugyu.kongi.domain.house.model.HouseEffect
import com.debugyu.kongi.domain.house.model.PlacedFurniture
import com.debugyu.kongi.domain.house.model.YardBackdrop
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The room in every light, with every view and every piece of furniture, three to a row. The scene
 * has its own light and shows no text, so there are no night theme or large font variants.
 * Animations are turned off, so every image is the picture a scene rests on.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = ScreenshotDevice.QUALIFIERS)
class CabinSceneScreenshotTest {
    @get:Rule val composeRule =
        createComposeRule(ComposeUiTestConfig(effectContext = AnimationsOff))

    private fun sheet(vararg scenes: Pair<Cabin, SceneConditions>) = composeRule.captureThemed {
        Column(verticalArrangement = Arrangement.spacedBy(CabinSheetTokens.Gap)) {
            scenes.toList().chunked(CabinSheetTokens.COLUMNS).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(CabinSheetTokens.Gap)) {
                    row.forEach { (cabin, conditions) -> Scene(cabin, conditions) }
                }
            }
        }
    }

    @Test fun cabin_everyLight_swapsTheColours() =
        sheet(*SceneLight.entries.map { Cabin.Default to SceneConditions(it) }.toTypedArray())

    @Test fun cabin_everyViewByDayAndNight_showsThroughTheWindow() = sheet(
        *listOf(SceneLight.Day, SceneLight.Night).flatMap { light ->
            YardBackdrop.entries.map { Cabin(it, emptyList()) to SceneConditions(light) }
        }.toTypedArray(),
    )

    @Test fun cabin_snowing_staysOutside() = sheet(
        *YardBackdrop.entries.map {
            Cabin.Default.copy(view = it) to
                SceneConditions(SceneLight.Cloudy, setOf(HouseEffect.Snow))
        }.toTypedArray(),
    )

    @Test fun cabin_everyPiece_standsWhereItIsPut() {
        val cabin = Cabin(YardBackdrop.SummerSea, EveryPiece)
        sheet(
            cabin to Day,
            cabin to SceneConditions(SceneLight.Night),
            cabin.copy(furniture = EveryPiece.map { it.copy(flipped = true) }) to Day,
        )
    }

    /** Each row has the next colour of everything, by day and by night. */
    @Test fun cabin_everyColour_isTheSameInEveryLight() {
        val rooms = generateSequence(Cabin(YardBackdrop.SummerSea, EveryPiece)) { room ->
            Furniture.entries.fold(room, Cabin::recolor)
        }
        val lights = listOf(SceneLight.Day, SceneLight.Dusk, SceneLight.Night)
        sheet(
            *rooms.take(Furniture.entries.maxOf { it.colors.size })
                .flatMap { room -> lights.map { room to SceneConditions(it) } }
                .toList().toTypedArray(),
        )
    }

    /** Each row has the next wallpaper and floor: by day, in the low sun and by night. */
    @Test fun cabin_everyWallpaperAndFloor_changesWithTheLight() {
        val lights = listOf(
            Day,
            SceneConditions(SceneLight.Dusk, setOf(HouseEffect.SunDust)),
            SceneConditions(SceneLight.Night),
        )
        sheet(
            *CabinWallpaper.entries.zip(CabinFloor.entries).flatMap { (wallpaper, floor) ->
                lights.map { Cabin.Default.copy(wallpaper = wallpaper, floor = floor) to it }
            }.toTypedArray(),
        )
    }

    @Test fun cabin_everyEffect_staysBehindTheWindowOrInTheRoom() = sheet(
        *HouseEffect.entries.map { effect ->
            Cabin.Default to SceneConditions(lightFor(effect), setOf(effect))
        }.toTypedArray(),
    )

    /** The blanket goes over whoever lies in the bed, in the light of the room. */
    @Test fun cabin_bedInUse_coversWhoLiesInIt() = occupied(
        listOf(
            PlacedFurniture(Furniture.Bed, column = 3, row = 8),
            PlacedFurniture(Furniture.Bed, column = 60, row = 30, flipped = true),
        ).map { bed -> Cabin.Default.with(bed) },
    ) { checkNotNull(bedSpot) }

    /** What stands behind them must not show on top, nor what is in front end up behind. */
    @Test fun cabin_furnitureCloserThanTheSpot_coversWhoIsThere() {
        val lamp = PlacedFurniture(Furniture.FloorLamp, column = 14, row = 14)
        val sofa = PlacedFurniture(Furniture.Sofa, column = 56, row = 22)
        val plant = PlacedFurniture(Furniture.PottedBamboo, column = 60, row = 30)
        occupied(
            listOf(Cabin.Default.with(lamp), Cabin.Default.with(sofa).with(plant)),
        ) { if (seatSpot == floorSpot) checkNotNull(bedSpot) else seatSpot }
    }

    /** Whatever is being arranged is drawn whole and by daylight, with dots where it can go. */
    @Test fun cabin_everyPiecePicked_standsOutByDayAndNight() = composeRule.captureThemed {
        val room = Cabin(YardBackdrop.BambooGrove, EveryPiece)
        Column(verticalArrangement = Arrangement.spacedBy(CabinSheetTokens.Gap)) {
            Furniture.entries.chunked(CabinSheetTokens.COLUMNS).forEachIndexed { index, row ->
                Row(horizontalArrangement = Arrangement.spacedBy(CabinSheetTokens.Gap)) {
                    row.forEach { item ->
                        CabinScene(
                            cabin = room,
                            conditions = SceneConditions(
                                if (index % 2 == 0) SceneLight.Day else SceneLight.Night,
                            ),
                            picked = item,
                            modifier = Modifier.width(CabinSheetTokens.Width),
                        )
                    }
                }
            }
        }
    }

    /** The approved drawing of the decorate screen: the plant picked between rug and bookshelf. */
    @Test fun cabin_plantPickedAtPhoneWidth_keepsWholePixels() = composeRule.captureThemed {
        CabinScene(
            cabin = Cabin.Default.put(
                PlacedFurniture(Furniture.PottedBamboo, column = 82, row = 5),
            ),
            conditions = Day,
            picked = Furniture.PottedBamboo,
        )
    }

    /** Each of [cabins] by day and by night with a white block for Kongi at [spot]. */
    private fun occupied(cabins: List<Cabin>, spot: Cabin.() -> SceneSpot) =
        composeRule.captureThemed {
            Column(verticalArrangement = Arrangement.spacedBy(CabinSheetTokens.Gap)) {
                listOf(SceneLight.Day, SceneLight.Night).forEach { light ->
                    Row(horizontalArrangement = Arrangement.spacedBy(CabinSheetTokens.Gap)) {
                        cabins.forEach { cabin ->
                            CabinScene(
                                cabin = cabin,
                                conditions = SceneConditions(light),
                                spot = cabin.spot(),
                                modifier = Modifier.width(CabinSheetTokens.HalfWidth),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .at(cabin.spot())
                                        .size(artPixelSize * CabinSheetTokens.SLEEPER_SIZE)
                                        .drawBehind { drawRect(Color.White) },
                                )
                            }
                        }
                    }
                }
            }
        }

    /** Returns this room with [placed] instead of the same piece elsewhere. */
    private fun Cabin.with(placed: PlacedFurniture): Cabin =
        copy(furniture = furniture.filter { it.item != placed.item } + placed)

    /** At the size the home screen shows it, seven device pixels to an art pixel. */
    @Test fun cabin_phoneWidth_keepsWholePixels() = composeRule.captureThemed {
        CabinScene(cabin = Cabin.Default, conditions = Day)
    }

    @Test
    @Config(qualifiers = "w840dp-h900dp-xhdpi")
    fun cabin_tabletWidthAndTallerWall_reachesEveryEdge() = composeRule.captureThemed {
        CabinScene(
            cabin = Cabin.Default,
            conditions = SceneConditions(SceneLight.Night),
            rows = SceneFrame.DEFAULT_ROWS + CabinSheetTokens.EXTRA_ROWS,
        )
    }
}

@Composable
private fun Scene(cabin: Cabin, conditions: SceneConditions) = CabinScene(
    cabin = cabin,
    conditions = conditions,
    modifier = Modifier.width(CabinSheetTokens.Width),
)

private val Day = SceneConditions(SceneLight.Day)

private val EveryPiece = listOf(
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
    PlacedFurniture(Furniture.Sofa, column = 118, row = 24),
    PlacedFurniture(Furniture.Rug, column = 52, row = 30),
    PlacedFurniture(Furniture.TeaTable, column = 66, row = 26),
    PlacedFurniture(Furniture.Cushion, column = 14, row = 40),
)

private object CabinSheetTokens {
    const val COLUMNS = 3
    const val EXTRA_ROWS = 30
    val Gap = 4.dp

    /** Two device pixels to an art pixel, a little wider than the room. */
    val Width = 122.dp

    /** Three device pixels to an art pixel. */
    val HalfWidth = 180.dp

    /** As wide as the head of a small Kongi, in art pixels. */
    const val SLEEPER_SIZE = 24
}
