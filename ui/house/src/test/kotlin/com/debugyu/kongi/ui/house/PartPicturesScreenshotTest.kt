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
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import com.debugyu.kongi.core.designsystem.testing.captureThemed
import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.house.model.CabinFloor
import com.debugyu.kongi.domain.house.model.CabinWallpaper
import com.debugyu.kongi.domain.house.model.HouseEffect
import com.debugyu.kongi.domain.house.model.Snack
import com.debugyu.kongi.domain.house.model.Yard
import com.debugyu.kongi.domain.house.model.YardBackdrop
import com.debugyu.kongi.domain.house.model.YardFence
import com.debugyu.kongi.domain.house.model.YardGround
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The small pictures of what there is one of at a time, two to a row by day and by night. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = ScreenshotDevice.QUALIFIERS)
class PartPicturesScreenshotTest {
    @get:Rule val composeRule = createComposeRule()

    private fun <T> everyOne(
        options: List<T>,
        width: Dp = PartTokens.Width,
        picture: @Composable (T, SceneLight, Modifier) -> Unit,
    ) = composeRule.captureThemed {
        Row(horizontalArrangement = Arrangement.spacedBy(PartTokens.Gap)) {
            listOf(SceneLight.Day, SceneLight.Night).forEach { light ->
                Column(verticalArrangement = Arrangement.spacedBy(PartTokens.Gap)) {
                    options.forEach { picture(it, light, Modifier.width(width)) }
                }
            }
        }
    }

    @Test fun backdrops_showTheirLandscape() = everyOne(
        YardBackdrop.entries,
    ) { option, light, modifier ->
        BackdropPicture(option, light, modifier)
    }

    /** No whole art pixel fits this width: the picture is cut at the sides, not stretched. */
    @Test fun backdrops_oddWidth_keepWholePixels() =
        everyOne(YardBackdrop.entries, PartTokens.OddWidth) { option, light, modifier ->
            BackdropPicture(option, light, modifier)
        }

    @Test fun views_showThroughTheWindow() = everyOne(
        YardBackdrop.entries,
    ) { option, light, modifier ->
        WindowPicture(option, light, modifier)
    }

    @Test fun effects_showInTheirOwnLight() = composeRule.captureThemed {
        Row(horizontalArrangement = Arrangement.spacedBy(PartTokens.Gap)) {
            HouseEffect.entries.chunked(HouseEffect.entries.size / 2).forEach { effects ->
                Column(verticalArrangement = Arrangement.spacedBy(PartTokens.Gap)) {
                    effects.forEach { EffectPicture(it, Modifier.width(PartTokens.Width)) }
                }
            }
        }
    }

    @Test fun fences_standAroundTheYard() = everyOne(YardFence.entries) { option, light, modifier ->
        YardPicture(Yard.Default.copy(fence = option), light, modifier)
    }

    @Test fun wallpapers_coverTheWall() = everyOne(
        CabinWallpaper.entries,
    ) { option, light, modifier ->
        CabinPicture(Cabin.Default.copy(wallpaper = option), light, modifier)
    }

    @Test fun cabinFloors_lieInFrontOfTheWall() = everyOne(
        CabinFloor.entries,
    ) { option, light, modifier ->
        CabinPicture(Cabin.Default.copy(floor = option), light, modifier)
    }

    @Test fun snacks_areOnTheTable() = composeRule.captureThemed {
        Row {
            listOf(false, true).forEach { onDark ->
                Column {
                    Snack.entries.forEach { SnackPicture(it, artPixelSize = 2.dp, onDark = onDark) }
                }
            }
        }
    }

    @Test fun grounds_lieInFrontOfTheFence() = everyOne(
        YardGround.entries,
    ) { option, light, modifier ->
        YardPicture(Yard.Default.copy(ground = option), light, modifier)
    }
}

private object PartTokens {
    val Gap = 4.dp

    /** Three device pixels to an art pixel, as in the list on a phone. */
    val Width = 178.dp
    val OddWidth = 150.dp
}
