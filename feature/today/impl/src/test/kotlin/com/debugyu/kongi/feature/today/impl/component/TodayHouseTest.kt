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
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import assertk.assertThat
import assertk.assertions.isEqualTo
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.domain.house.model.House
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.feature.today.impl.model.HousePlace
import com.debugyu.kongi.ui.house.SceneConditions
import com.debugyu.kongi.ui.house.SceneLight
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The house on the today screen: Kongi opens its growth, and the tabs move between its places. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = "en")
internal class TodayHouseTest {
    @get:Rule val composeRule = createComposeRule()

    private lateinit var pagerState: PagerState

    @Test
    fun kongi_tap_opensGrowthAndReadsKongiWithItsName() {
        var opened = 0
        setHouse(onKongiClick = { opened++ })

        composeRule.onNodeWithTag(TodayHouseTags.BTN_KONGI)
            .assertContentDescriptionEquals("Bao", "Baby Kongi, smiling")
            .assert(
                SemanticsMatcher("click label is See growth") {
                    it.config.getOrNull(SemanticsActions.OnClick)?.label == "See growth"
                },
            )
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

    private fun setHouse(onKongiClick: () -> Unit = {}) {
        // The scene and Kongi's idle loop never end; a frozen clock lets the test settle.
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            pagerState = rememberPagerState { HousePlace.entries.size }
            AppTheme {
                TodayHouse(
                    house = House.Default,
                    conditions = SceneConditions(SceneLight.Day),
                    name = "Bao",
                    stage = KongiStage.Baby,
                    mood = KongiMood.Cheerful,
                    feedings = 0,
                    onKongiClick = onKongiClick,
                    pagerState = pagerState,
                )
            }
        }
    }

    private companion object {
        const val PAGE_CHANGE_MILLIS = 1_000L
    }
}
