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
import com.debugyu.kongi.core.designsystem.testing.AccessibilityScope
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import com.debugyu.kongi.core.designsystem.testing.captureScreen
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.domain.house.model.Ambience
import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.house.model.CabinFloor
import com.debugyu.kongi.domain.house.model.CabinWallpaper
import com.debugyu.kongi.domain.house.model.EffectStrength
import com.debugyu.kongi.domain.house.model.Furniture
import com.debugyu.kongi.domain.house.model.HouseEffect
import com.debugyu.kongi.domain.house.model.HouseTime
import com.debugyu.kongi.domain.house.model.PlacedYardItem
import com.debugyu.kongi.domain.house.model.Yard
import com.debugyu.kongi.domain.house.model.YardBackdrop
import com.debugyu.kongi.domain.house.model.YardFence
import com.debugyu.kongi.domain.house.model.YardGround
import com.debugyu.kongi.domain.house.model.YardItem
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.feature.decorate.impl.model.DecorateSection
import com.debugyu.kongi.feature.decorate.impl.model.HouseItemUi
import com.debugyu.kongi.feature.decorate.impl.model.ItemStatus
import com.debugyu.kongi.feature.decorate.impl.model.items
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

    private fun capture(
        state: DecorateState,
        scope: AccessibilityScope = AccessibilityScope.Screen,
    ) = composeRule.captureScreen(scope) {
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

    /** The list shows the colours the furniture has, also of what is put away. */
    @Test
    fun recoloured_roomAndListAgree() = capture(RECOLOURED)

    @Test
    fun nothingPicked_nothingToUndo() = capture(PLANT_PICKED.copy(picked = null, canUndo = false))

    @Test
    @Config(fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun largeFont_buttonsMoveUnderTheTitle() = capture(PLANT_PICKED, AccessibilityScope.BehindTools)

    @Test
    @Config(qualifiers = "+en")
    fun english() = capture(PLANT_PICKED, AccessibilityScope.BehindTools)

    @Test
    @Config(qualifiers = "+en", fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun english_largeFont() = capture(PLANT_PICKED.copy(picked = null))

    /** One half of a screen split between two apps. */
    @Test
    @Config(qualifiers = "+w411dp-h453dp")
    fun splitScreen_roomGivesWayToTheList() = capture(WITHOUT_CLOCK, AccessibilityScope.BehindTools)

    @Test
    @Config(qualifiers = "+w411dp-h453dp", fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun splitScreen_largeFont() = capture(
        // What is left of the bookshelf between the plant and the top edge is a sliver too.
        WITHOUT_CLOCK.copy(
            picked = null,
            cabin = WITHOUT_CLOCK.cabin.putAway(Furniture.Bookshelf),
        ),
    )

    @Test
    @Config(qualifiers = "w891dp-h411dp-land")
    fun phoneOnItsSide_listBesideTheRoom() = capture(PLANT_PICKED, AccessibilityScope.BehindTools)

    @Test
    @Config(qualifiers = "w851dp-h883dp")
    fun unfolded_listBesideTheRoom() = capture(PLANT_PICKED, AccessibilityScope.BehindTools)

    @Test
    @Config(qualifiers = "w1280dp-h800dp-land-mdpi")
    fun tablet_listBesideTheRoom() = capture(PLANT_PICKED)

    @Test fun yard_swingPicked() = capture(SWING_PICKED)

    @Test
    @Config(qualifiers = "+night")
    fun yard_night_pondPicked() = capture(
        SWING_PICKED.copy(
            picked = YardItem.Pond,
            mood = KongiMood.Asleep,
            conditions = SceneConditions(SceneLight.Night),
        ),
    )

    @Test
    @Config(qualifiers = "+w411dp-h453dp")
    fun yard_splitScreen() = capture(SWING_PICKED.copy(picked = null))

    @Test
    @Config(qualifiers = "w891dp-h411dp-land")
    fun yard_phoneOnItsSide() = capture(SWING_PICKED)

    @Test fun backdrops_light() = capture(BACKDROPS)

    @Test
    @Config(qualifiers = "+night")
    fun backdrops_night() = capture(BACKDROPS.copy(conditions = SceneConditions(SceneLight.Night)))

    @Test
    @Config(qualifiers = "+en", fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun backdrops_english_largeFont() = capture(BACKDROPS)

    @Test
    @Config(qualifiers = "w851dp-h883dp")
    fun backdrops_unfolded() = capture(BACKDROPS)

    @Test fun fencesAndGrounds_light() = capture(FENCES)

    @Test
    @Config(qualifiers = "+night")
    fun fencesAndGrounds_night() =
        capture(FENCES.copy(conditions = SceneConditions(SceneLight.Night)))

    @Test
    fun views_light() = capture(
        BACKDROPS.copy(
            section = DecorateSection.View,
            cabin = PLANT_PICKED.cabin.copy(view = YardBackdrop.CherryRiver),
        ),
    )

    @Test
    @Config(qualifiers = "+w411dp-h1100dp")
    fun wallsAndFloors_light() = capture(CLOUDS)

    @Test
    @Config(qualifiers = "+w411dp-h1100dp-night")
    fun wallsAndFloors_night() =
        capture(CLOUDS.copy(conditions = SceneConditions(SceneLight.Night)))

    @Test
    @Config(qualifiers = "+en-w411dp-h1100dp", fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun wallsAndFloors_english_largeFont() = capture(CLOUDS)

    @Test fun snacks_light() = capture(SNACKS)

    @Test
    @Config(qualifiers = "+night")
    fun snacks_yard_night() = capture(
        SNACKS.copy(
            section = DecorateSection.YardSnacks,
            conditions = SceneConditions(SceneLight.Night),
        ),
    )

    @Test
    @Config(qualifiers = "+en", fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun snacks_english_largeFont() = capture(SNACKS)

    @Test fun effects_yard_rainAndPetals() = capture(RAIN)

    @Test
    @Config(qualifiers = "+night")
    fun effects_cabin_unseenOnes_sayWhatTheyNeed() = capture(UNSEEN)

    @Test
    @Config(qualifiers = "+w411dp-h1400dp")
    fun effects_cabin_everyOne() = capture(UNSEEN)

    @Test
    fun effects_daily_marksTheOneForToday() = capture(
        RAIN.copy(
            ambience = Ambience.Default.copy(changesDaily = true),
            conditions = SceneConditions(SceneLight.Day, setOf(HouseEffect.Butterflies)),
        ),
    )

    @Test
    @Config(qualifiers = "+en-w411dp-h1400dp")
    fun effects_english() = capture(UNSEEN)

    @Test
    @Config(qualifiers = "+en-w411dp-h1400dp", fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun effects_english_largeFont() = capture(UNSEEN)

    @Test
    @Config(qualifiers = "w891dp-h411dp-land")
    fun effects_phoneOnItsSide() = capture(RAIN)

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
            items = listOf(
                Furniture.Sofa to ItemStatus.ForLeaves,
                Furniture.Desk to ItemStatus.ForLeaves,
                Furniture.FloorLamp to ItemStatus.ForLeaves,
                Furniture.PottedBamboo to ItemStatus.InUse,
                Furniture.SeaPicture to ItemStatus.Owned,
                Furniture.Bed to ItemStatus.InUse,
                Furniture.Stove to ItemStatus.InUse,
                Furniture.Bookshelf to ItemStatus.InUse,
                Furniture.Clock to ItemStatus.InUse,
                Furniture.Cushion to ItemStatus.InUse,
                Furniture.TeaTable to ItemStatus.InUse,
                Furniture.Rug to ItemStatus.InUse,
                Furniture.PaperLantern to ItemStatus.InUse,
                Furniture.LeafPicture to ItemStatus.InUse,
            ).map { (item, status) -> HouseItemUi(item, status) },
            leaves = 128,
            canUndo = true,
            isLoading = false,
        )

        val RECOLOURED = PLANT_PICKED.copy(
            cabin = Furniture.entries.fold(PLANT_PICKED.cabin, Cabin::recolor),
            items = PLANT_PICKED.items.map { (item, status) ->
                HouseItemUi(item, status, color = (item as Furniture).colors.getOrNull(1))
            },
        )

        val SWING_PICKED = PLANT_PICKED.copy(
            section = DecorateSection.YardItems,
            yard = Yard.Default.put(PlacedYardItem(YardItem.Swing, column = 4, row = 30))
                .put(PlacedYardItem(YardItem.Jars, column = 100, row = 7)),
            picked = YardItem.Swing,
            items = DecorateSection.YardItems.items.map { item ->
                HouseItemUi(
                    item = item,
                    status = when {
                        item == YardItem.Swing || item.price == 0 -> ItemStatus.InUse
                        else -> ItemStatus.ForLeaves
                    },
                )
            },
        )

        /** The one in use, two more that are the user's, and the rest for leaves. */
        val BACKDROPS = SWING_PICKED.copy(
            section = DecorateSection.Backdrop,
            yard = Yard.Default.copy(
                backdrop = YardBackdrop.CherryRiver,
                fence = YardFence.None,
                ground = YardGround.SteppingStones,
            ),
            picked = null,
            items = DecorateSection.Backdrop.items.map { item ->
                HouseItemUi(
                    item = item,
                    status = when (item) {
                        YardBackdrop.CherryRiver -> ItemStatus.InUse
                        YardBackdrop.BambooGrove, YardBackdrop.MapleMountain -> ItemStatus.Owned
                        else -> ItemStatus.ForLeaves
                    },
                )
            },
        )

        val FENCES = BACKDROPS.copy(
            section = DecorateSection.FenceAndGround,
            items = DecorateSection.FenceAndGround.items.map { item ->
                HouseItemUi(
                    item = item,
                    status = when {
                        item == YardFence.None || item == YardGround.SteppingStones ->
                            ItemStatus.InUse

                        item.price == 0 -> ItemStatus.Owned

                        else -> ItemStatus.ForLeaves
                    },
                )
            },
        )

        val CLOUDS = PLANT_PICKED.copy(
            section = DecorateSection.WallsAndFloor,
            cabin = PLANT_PICKED.cabin
                .copy(wallpaper = CabinWallpaper.Clouds, floor = CabinFloor.CheckedTiles),
            picked = null,
            items = DecorateSection.WallsAndFloor.items.map { item ->
                HouseItemUi(
                    item = item,
                    status = when {
                        item == CabinWallpaper.Clouds || item == CabinFloor.CheckedTiles ->
                            ItemStatus.InUse

                        item.price == 0 -> ItemStatus.Owned

                        else -> ItemStatus.ForLeaves
                    },
                )
            },
        )

        val SNACKS = PLANT_PICKED.copy(
            section = DecorateSection.CabinSnacks,
            picked = null,
            items = emptyList(),
        )

        val RAIN = SWING_PICKED.copy(
            section = DecorateSection.YardEffects,
            picked = null,
            items = emptyList(),
            ambience = Ambience(setOf(HouseEffect.Rain, HouseEffect.Petals), EffectStrength.Strong),
            conditions = SceneConditions(
                light = SceneLight.Cloudy,
                effects = setOf(HouseEffect.Rain, HouseEffect.Petals),
                strength = EffectStrength.Strong,
            ),
        )

        /** A night in a room without a kettle or a cup. */
        val UNSEEN = PLANT_PICKED.copy(
            section = DecorateSection.CabinEffects,
            cabin = PLANT_PICKED.cabin.putAway(Furniture.Stove).putAway(Furniture.TeaTable),
            picked = null,
            items = emptyList(),
            ambience = Ambience(
                effects = setOf(HouseEffect.SunDust, HouseEffect.Steam),
                strength = EffectStrength.Normal,
                time = HouseTime.Night,
            ),
            conditions = SceneConditions(
                light = SceneLight.Night,
                effects = setOf(HouseEffect.SunDust, HouseEffect.Steam),
            ),
        )

        /** For a low window, whose top edge would cut the clock down to a sliver. */
        val WITHOUT_CLOCK =
            PLANT_PICKED.copy(cabin = PLANT_PICKED.cabin.putAway(Furniture.Clock))
    }
}
