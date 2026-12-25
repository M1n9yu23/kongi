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

package com.debugyu.kongi.ui.postcard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import com.debugyu.kongi.core.designsystem.testing.captureThemed
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.domain.postcard.model.PostcardPlace
import com.debugyu.kongi.domain.postcard.model.Season
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = ScreenshotDevice.QUALIFIERS)
class PostcardPictureScreenshotTest {
    @get:Rule val composeRule = createComposeRule()

    private fun capture(artPixelSize: Dp, perRow: Int, cards: List<Card>) =
        composeRule.captureThemed {
            Column(verticalArrangement = Arrangement.spacedBy(Gap)) {
                cards.chunked(perRow).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(Gap)) {
                        row.forEach { (place, season, stage) ->
                            PostcardPicture(place, season, stage, artPixelSize, null)
                        }
                    }
                }
            }
        }

    @Test
    fun nearPlaces_everySeason_changeWithTheYear() = capture(
        artPixelSize = 1.dp,
        perRow = Season.entries.size,
        cards = PostcardPlace.entries.filter { it.season == null }
            .flatMap { place -> Season.entries.map { Card(place, it, KongiStage.Little) } },
    )

    @Test
    fun farPlaces_theirSeason_showWhereKongiWent() = capture(
        artPixelSize = 2.dp,
        perRow = 2,
        cards = PostcardPlace.entries
            .mapNotNull { place -> place.season?.let { Card(place, it, KongiStage.Little) } },
    )

    @Test
    fun outfits_everyStage_fitKongi() = capture(
        artPixelSize = 1.dp,
        perRow = 4,
        cards = listOf(
            PostcardPlace.SummerSea to Season.Summer,
            PostcardPlace.Lakeside to Season.Winter,
        )
            .flatMap { (place, season) -> KongiStage.entries.map { Card(place, season, it) } },
    )

    private data class Card(val place: PostcardPlace, val season: Season, val stage: KongiStage)

    private companion object {
        val Gap = 4.dp
    }
}
