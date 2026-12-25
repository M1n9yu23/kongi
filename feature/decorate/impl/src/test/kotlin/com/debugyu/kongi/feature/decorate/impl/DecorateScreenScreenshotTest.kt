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

package com.debugyu.kongi.feature.decorate.impl

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import com.debugyu.kongi.core.designsystem.testing.captureScreen
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.house.model.Furniture
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.feature.decorate.impl.model.FurnitureStatus
import com.debugyu.kongi.feature.decorate.impl.model.FurnitureUi
import com.debugyu.kongi.ui.house.SceneConditions
import com.debugyu.kongi.ui.house.SceneLight
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The decorate screen as a whole, in Korean unless the test says otherwise. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = "ko-${ScreenshotDevice.QUALIFIERS}")
class DecorateScreenScreenshotTest {
    @get:Rule val composeRule = createComposeRule()

    private fun capture(state: DecorateState) = composeRule.captureScreen {
        AppTheme {
            Surface(modifier = Modifier.fillMaxSize(), color = AppTheme.colorScheme.background) {
                DecorateScreen(state = state, onAction = {})
            }
        }
    }

    @Test fun plantPicked_light() = capture(PLANT_PICKED)

    @Test
    @Config(qualifiers = "+night")
    fun bedPicked_night_kongiGetsUp() = capture(
        PLANT_PICKED.copy(
            picked = Furniture.Bed,
            mood = KongiMood.Asleep,
            conditions = SceneConditions(SceneLight.Night),
        ),
    )

    @Test
    fun nothingPicked_nothingToUndo() = capture(PLANT_PICKED.copy(picked = null, canUndo = false))

    @Test
    @Config(fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun largeFont_buttonsMoveUnderTheTitle() = capture(PLANT_PICKED)

    @Test
    @Config(qualifiers = "+en")
    fun english() = capture(PLANT_PICKED)

    @Test
    @Config(qualifiers = "+en", fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun english_largeFont() = capture(PLANT_PICKED.copy(picked = null))

    /** One half of a screen split between two apps. */
    @Test
    @Config(qualifiers = "+w411dp-h453dp")
    fun splitScreen_roomGivesWayToTheList() = capture(WITHOUT_CLOCK)

    @Test
    @Config(qualifiers = "+w411dp-h453dp", fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun splitScreen_largeFont() = capture(WITHOUT_CLOCK.copy(picked = null))

    @Test
    @Config(qualifiers = "w891dp-h411dp-land")
    fun phoneOnItsSide_listBesideTheRoom() = capture(PLANT_PICKED)

    @Test
    @Config(qualifiers = "w851dp-h883dp")
    fun unfolded_listBesideTheRoom() = capture(PLANT_PICKED)

    @Test
    @Config(qualifiers = "w1280dp-h800dp-land-mdpi")
    fun tablet_listBesideTheRoom() = capture(PLANT_PICKED)

    @Test
    fun unavailable_offersTheWayBack() =
        capture(DecorateState(isLoading = false, isUnavailable = true))

    private companion object {
        val PLANT = Cabin.Default[Furniture.PottedBamboo]!!.copy(column = 82, row = 5)

        /** Between them these are in the room, put away and still to be had for leaves. */
        val PLANT_PICKED = DecorateState(
            cabin = Cabin.Default.put(PLANT).putAway(Furniture.SeaPicture),
            stage = KongiStage.Little,
            mood = KongiMood.Cheerful,
            picked = Furniture.PottedBamboo,
            furniture = listOf(
                Furniture.Sofa to FurnitureStatus.ForLeaves,
                Furniture.Desk to FurnitureStatus.ForLeaves,
                Furniture.FloorLamp to FurnitureStatus.ForLeaves,
                Furniture.PottedBamboo to FurnitureStatus.Placed,
                Furniture.SeaPicture to FurnitureStatus.PutAway,
                Furniture.Bed to FurnitureStatus.Placed,
                Furniture.Stove to FurnitureStatus.Placed,
                Furniture.Bookshelf to FurnitureStatus.Placed,
                Furniture.Clock to FurnitureStatus.Placed,
                Furniture.Cushion to FurnitureStatus.Placed,
                Furniture.TeaTable to FurnitureStatus.Placed,
                Furniture.Rug to FurnitureStatus.Placed,
                Furniture.PaperLantern to FurnitureStatus.Placed,
                Furniture.LeafPicture to FurnitureStatus.Placed,
            ).map { (item, status) -> FurnitureUi(item, status) },
            leaves = 128,
            canUndo = true,
            isLoading = false,
        )

        /** For a low window, whose top edge would cut the clock down to a sliver. */
        val WITHOUT_CLOCK =
            PLANT_PICKED.copy(cabin = PLANT_PICKED.cabin.putAway(Furniture.Clock))
    }
}
