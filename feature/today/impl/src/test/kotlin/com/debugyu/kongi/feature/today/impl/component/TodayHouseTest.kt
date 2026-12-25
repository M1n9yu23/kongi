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

package com.debugyu.kongi.feature.today.impl.component

import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import assertk.assertions.isGreaterThan
import assertk.assertions.isLessThan
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.house.model.Furniture
import com.debugyu.kongi.domain.house.model.House
import com.debugyu.kongi.domain.house.model.HousePlace
import com.debugyu.kongi.domain.house.model.PlacedFurniture
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.ui.house.SceneConditions
import com.debugyu.kongi.ui.house.SceneLight
import com.debugyu.kongi.ui.pet.KongiAct
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The house on the today screen: Kongi opens its growth, and the tabs move between its places. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = "en")
internal class TodayHouseTest {
    @get:Rule val composeRule = createComposeRule()

    private lateinit var pagerState: PagerState
    private var house by mutableStateOf(House.Default)
    private var light by mutableStateOf(SceneLight.Day)
    private var mood by mutableStateOf(KongiMood.Cheerful)
    private var feedings by mutableIntStateOf(0)
    private var act by mutableStateOf<KongiAct?>(null)

    @Test
    fun kongi_tap_opensGrowthAndReadsKongiWithItsName() {
        var opened = 0
        setHouse(onKongiClick = { opened++ })

        composeRule.onNodeWithTag(TodayHouseTags.BTN_KONGI)
            .assertContentDescriptionEquals("Bao", "Little Kongi, smiling")
            .assert(
                SemanticsMatcher("click label is See growth") {
                    it.config.getOrNull(SemanticsActions.OnClick)?.label == "See growth"
                },
            )
            .performClick()

        assertThat(opened).isEqualTo(1)
    }

    @Test
    fun decorate_tap_saysWhichPlaceIsShown() {
        val opened = mutableListOf<HousePlace>()
        setHouse(onDecorateClick = { opened += it })

        composeRule.onNodeWithTag(TodayHouseTags.BTN_DECORATE).performClick()
        composeRule.runOnIdle { runBlocking { pagerState.scrollToPage(HousePlace.Yard.ordinal) } }
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.onNodeWithTag(TodayHouseTags.BTN_DECORATE).performClick()

        assertThat(opened).containsExactly(HousePlace.Cabin, HousePlace.Yard)
    }

    @Test
    fun postcards_waiting_buttonSaysHowManyAndOpensThem() {
        var opened = 0
        setHouse(unreadPostcards = 3, onPostcardsClick = { opened++ })

        composeRule.onNodeWithTag(TodayHouseTags.BTN_POSTCARDS)
            .assertContentDescriptionEquals("Read 3 new postcards")
            .performClick()

        assertThat(opened).isEqualTo(1)
    }

    @Test
    fun postcards_noneWaiting_buttonOpensTheAlbum() {
        var opened = 0
        setHouse(onPostcardsClick = { opened++ })

        composeRule.onNodeWithTag(TodayHouseTags.BTN_POSTCARDS)
            .assertContentDescriptionEquals("Open the postcard album")
            .performClick()

        assertThat(opened).isEqualTo(1)
    }

    @Test
    fun yardTab_tap_movesToTheYard() {
        setHouse()
        composeRule.onNodeWithTag(TodayHouseTags.BTN_CABIN).assertIsSelected()

        composeRule.onNodeWithTag(TodayHouseTags.BTN_YARD).performClick()
        composeRule.mainClock.advanceTimeBy(PAGE_CHANGE_MILLIS)

        composeRule.onNodeWithTag(TodayHouseTags.BTN_YARD).assertIsSelected()
        composeRule.onNodeWithTag(TodayHouseTags.BTN_CABIN).assertIsNotSelected()
        assertThat(pagerState.settledPage).isEqualTo(HousePlace.Yard.ordinal)
    }

    @Test
    fun checkedHabit_kongiFollowsItInTheRoomAndInTheYard() {
        setHouse()

        follow(KongiAct.Read)
        composeRule.onNodeWithTag(TodayHouseTags.BTN_KONGI)
            .assertContentDescriptionEquals("Bao", "Little Kongi, reading a book")

        composeRule.runOnIdle { runBlocking { pagerState.scrollToPage(HousePlace.Yard.ordinal) } }
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.onNodeWithTag(TodayHouseTags.BTN_KONGI)
            .assertContentDescriptionEquals("Bao", "Little Kongi, reading a book")
    }

    /** Only what Kongi holds may reach further than Kongi: the button stays as it was. */
    @Test
    fun checkedHabit_leavesTheButtonWhereItWas() {
        setHouse()
        val resting = kongiBounds()

        KongiAct.entries.filter { it != KongiAct.Sleep }.forEach { next ->
            follow(next)

            assertThat(kongiBounds(), name = next.name).isEqualTo(resting)
        }
    }

    @Test
    fun night_kongiLiesInItsBedAndIsStillAButton() {
        var opened = 0
        setHouse(onKongiClick = { opened++ })
        val onTheRug = kongiBounds()

        mood = KongiMood.Asleep
        composeRule.mainClock.advanceTimeBy(MOMENT_MILLIS)

        assertThat(kongiBounds().left).isLessThan(onTheRug.left)
        composeRule.onNodeWithTag(TodayHouseTags.BTN_KONGI)
            .assertContentDescriptionEquals("Bao", "Little Kongi, asleep")
            .performClick()
        assertThat(opened).isEqualTo(1)
    }

    @Test
    fun night_withoutABed_kongiSleepsWhereItSits() {
        house = House.Default.copy(cabin = Cabin.Default.without(Furniture.Bed))
        setHouse()
        val onTheRug = kongiBounds()

        mood = KongiMood.Asleep
        composeRule.mainClock.advanceTimeBy(MOMENT_MILLIS)

        assertThat(kongiBounds()).isEqualTo(onTheRug)
    }

    /** In its bed and out of it. The room is empty but for the bed, so that little else is blue. */
    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun asleep_snoresInLettersThatShowInEveryLight() {
        mood = KongiMood.Asleep
        setHouse()
        val bed = Cabin.Default.furniture.filter { it.item == Furniture.Bed }
        listOf(bed, emptyList()).forEach { furniture ->
            house = House.Default.copy(cabin = Cabin.Default.copy(furniture = furniture))
            SceneLight.entries.forEach { next ->
                light = next
                composeRule.waitForIdle()
                composeRule.mainClock.advanceTimeBy(MOMENT_MILLIS)

                val colors = kongiColors()
                val isNight = next == SceneLight.Night
                val name = "$next, ${furniture.size} beds"
                assertThat(LIGHT_LETTERS in colors, name).isEqualTo(isNight)
                // The blanket has this blue as well at night.
                if (!isNight || furniture.isEmpty()) {
                    assertThat(DARK_LETTERS in colors, name).isEqualTo(!isNight)
                }
            }
        }
    }

    /** The edges of the notes reach into Kongi's bounds, and an empty room has neither blue. */
    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun listening_hearsNotesThatShowInEveryLight() {
        house = House.Default.copy(cabin = Cabin.Default.copy(furniture = emptyList()))
        setHouse()
        SceneLight.entries.forEach { next ->
            light = next
            follow(KongiAct.Listen)
            composeRule.mainClock.advanceTimeBy(MOMENT_MILLIS)
            composeRule.waitForIdle()

            val colors = kongiColors()
            val isNight = next == SceneLight.Night
            assertThat(LIGHT_LETTERS in colors, next.name).isEqualTo(isNight)
            assertThat(DARK_LETTERS in colors, next.name).isEqualTo(!isNight)
        }
    }

    /** In the yard the letters are light in every light, with an outline to show on any backdrop. */
    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun asleepInTheYard_snoresTheSameLettersInEveryLight() {
        mood = KongiMood.Asleep
        setHouse()
        composeRule.onNodeWithTag(TodayHouseTags.BTN_YARD).performClick()
        composeRule.mainClock.advanceTimeBy(PAGE_CHANGE_MILLIS)
        SceneLight.entries.forEach { next ->
            light = next
            composeRule.waitForIdle()
            composeRule.mainClock.advanceTimeBy(MOMENT_MILLIS)

            assertThat(DARK_LETTERS in kongiColors(), next.name).isEqualTo(false)
        }
    }

    private fun kongiColors(): Set<Color> {
        val kongi = composeRule.onNodeWithTag(TodayHouseTags.BTN_KONGI).captureToImage()
        val pixels = kongi.toPixelMap()
        return buildSet {
            for (y in 0 until pixels.height) for (x in 0 until pixels.width) add(pixels[x, y])
        }
    }

    @Test
    fun sofa_kongiSitsOnItAndGetsUpToFollowAHabit() {
        setHouse()
        val onTheRug = kongiBounds()
        val sofa = PlacedFurniture(Furniture.Sofa, column = 100, row = 30)
        house = House.Default.copy(
            cabin = Cabin.Default.copy(furniture = Cabin.Default.furniture + sofa),
        )
        composeRule.mainClock.advanceTimeBy(MOMENT_MILLIS)
        assertThat(kongiBounds().left).isGreaterThan(onTheRug.left)

        follow(KongiAct.Sweep)

        assertThat(kongiBounds()).isEqualTo(onTheRug)
    }

    /** Checks off a habit and waits until Kongi has eaten its leaf. */
    private fun follow(next: KongiAct) {
        act = next
        feedings++
        composeRule.mainClock.advanceTimeBy(FEEDING_MILLIS)
    }

    private fun kongiBounds(): Rect =
        composeRule.onNodeWithTag(TodayHouseTags.BTN_KONGI).fetchSemanticsNode().boundsInRoot

    private fun Cabin.without(item: Furniture) =
        copy(furniture = furniture.filter { it.item != item })

    private fun setHouse(
        onKongiClick: () -> Unit = {},
        onDecorateClick: (HousePlace) -> Unit = {},
        unreadPostcards: Int = 0,
        onPostcardsClick: () -> Unit = {},
    ) {
        // The scene and Kongi's idle loop never end; a frozen clock lets the test settle.
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            pagerState = rememberPagerState { HousePlace.entries.size }
            AppTheme {
                TodayHouse(
                    house = house,
                    conditions = SceneConditions(light),
                    name = "Bao",
                    stage = KongiStage.Little,
                    mood = mood,
                    feedings = feedings,
                    act = act,
                    onKongiClick = onKongiClick,
                    onDecorateClick = onDecorateClick,
                    unreadPostcards = unreadPostcards,
                    onPostcardsClick = onPostcardsClick,
                    pagerState = pagerState,
                )
            }
        }
    }

    private companion object {
        const val PAGE_CHANGE_MILLIS = 1_000L
        const val MOMENT_MILLIS = 100L

        /** A little longer than Kongi takes over a leaf. */
        const val FEEDING_MILLIS = 900L

        val LIGHT_LETTERS = Color(0xFF7CC0EC)
        val DARK_LETTERS = Color(0xFF33709F)
    }
}
