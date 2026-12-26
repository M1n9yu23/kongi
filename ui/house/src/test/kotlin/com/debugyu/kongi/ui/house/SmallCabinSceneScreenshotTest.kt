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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ComposeUiTestConfig
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import com.debugyu.kongi.core.designsystem.testing.captureThemed
import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.house.model.Furniture
import com.debugyu.kongi.domain.house.model.PlacedFurniture
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The room on the smallest and the largest watch, with a white block for Kongi. Animations are turned
 * off, so every image is the picture a scene rests on.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = ScreenshotDevice.QUALIFIERS)
class SmallCabinSceneScreenshotTest {
    @get:Rule val composeRule =
        createComposeRule(ComposeUiTestConfig(effectContext = AnimationsOff))

    private fun sheet(vararg rooms: Pair<Cabin, SceneSpot>) = composeRule.captureThemed {
        val light = SceneConditions(SceneLight.Night)
        Column(verticalArrangement = Arrangement.spacedBy(SmallSheetTokens.Gap)) {
            rooms.forEach { (cabin, spot) ->
                SmallSheetTokens.WidthsPx.forEach { widthPx ->
                    SmallCabinScene(
                        cabin = cabin,
                        conditions = light,
                        spot = spot,
                        rows = SmallSheetTokens.ROWS,
                        modifier = Modifier.width(
                            with(LocalDensity.current) { widthPx.toDp() },
                        ),
                    ) {
                        Box(
                            modifier = Modifier
                                .at(spot)
                                .size(artPixelSize * SmallSheetTokens.KONGI_SIZE)
                                .drawBehind { drawRect(Color.White) },
                        )
                    }
                }
            }
        }
    }

    @Test fun smallCabin_someoneInTheMiddle_showsTheMiddleOfTheRoom() =
        sheet(Cabin.Default to Cabin.Default.seatSpot)

    /** On the small watch both beds would be cut off. */
    @Test fun smallCabin_someoneInBedAtEitherEnd_isWholeInView() = sheet(
        *listOf(
            PlacedFurniture(Furniture.Bed, column = 0, row = 8),
            PlacedFurniture(Furniture.Bed, column = 107, row = 30, flipped = true),
        ).map { bed ->
            Cabin.Default.put(bed).let { it to checkNotNull(it.bedSpot) }
        }.toTypedArray(),
    )
}

private object SmallSheetTokens {
    val WidthsPx = listOf(384, 480)
    const val ROWS = 100
    const val KONGI_SIZE = 24
    val Gap = 4.dp
}
