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

package com.debugyu.kongi.ui.pet

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import com.debugyu.kongi.core.designsystem.testing.captureThemed
import com.debugyu.kongi.core.pixelart.PixelSprite
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Kongi's frames, drawn one by one rather than played, so that every frame of every loop has a
 * baseline. Kongi shows no text, so there is no large font variant. Its colours are the same in
 * both themes but for the letters it snores; the night variant checks that those and the outline
 * still read on the dark background.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = ScreenshotDevice.QUALIFIERS)
class KongiScreenshotTest {
    @get:Rule val composeRule = createComposeRule()

    private fun allAtRest(onDark: Boolean) = composeRule.captureThemed {
        Grid(rows = KongiStage.entries, columns = KongiMood.entries) { stage, mood ->
            Frame(stage, mood, KongiFrames.REST, KongiScreenshotTokens.RestArtPixel, onDark)
        }
    }

    @Test fun kongi_everyStageAndMood_restsInPlace() = allAtRest(onDark = false)

    @Test
    @Config(qualifiers = "+night")
    fun kongi_everyStageAndMoodAtNight_keepsOutlineVisible() = allAtRest(onDark = true)

    @Test fun kongi_everyStageCheerful_drawsEveryFrame() = composeRule.captureThemed {
        Grid(rows = KongiStage.entries, columns = Frames) { stage, frame ->
            Frame(stage, KongiMood.Cheerful, frame, KongiScreenshotTokens.FrameArtPixel)
        }
    }

    @Test fun kongi_everyMoodAsLittle_drawsEveryFrame() = composeRule.captureThemed {
        Grid(rows = KongiMood.entries, columns = Frames) { mood, frame ->
            Frame(KongiStage.Little, mood, frame, KongiScreenshotTokens.FrameArtPixel)
        }
    }

    @Test fun acts_everyStage_staysReadable() =
        acts(KongiAct.entries.filterNot { it.isEating } - KongiAct.Sleep, picture = 0)

    @Test fun acts_moving_haveASecondPicture() = acts(
        KongiAct.entries.filter {
            !it.isEating && KongiActs.of(KongiStage.Little, it)?.size == 2
        },
        picture = 1,
    )

    @Test fun snacks_everyStage_staysReadable() =
        acts(KongiAct.entries.filter { it.isEating }, picture = 0)

    @Test
    @Config(qualifiers = "+night")
    fun snacks_onDark_haveASecondPicture() =
        acts(KongiAct.entries.filter { it.isEating }, picture = 1)

    @Test
    @Config(qualifiers = "+night")
    fun listening_atNight_hearsNotesThatShowInTheDark() =
        acts(listOf(KongiAct.Listen), picture = 0, letters = KongiLetters.Light)

    @Test fun listening_outdoors_hearsOutlinedNotes() =
        acts(listOf(KongiAct.Listen), picture = 0, letters = KongiLetters.Outlined)

    /** The tallest Kongi leaves the least room above it for the outline. */
    @Test fun asleep_outdoors_snoresOutlinedLetters() = composeRule.captureThemed {
        Grid(rows = SleepFrames, columns = KongiStage.entries) { frame, stage ->
            PixelSprite(
                sheet = KongiSheets.asleep(stage, KongiLetters.Outlined),
                artPixelSize = KongiScreenshotTokens.RestArtPixel,
                contentDescription = null,
                frameIndex = { frame },
            )
        }
    }

    private fun acts(
        acts: List<KongiAct>,
        picture: Int,
        letters: KongiLetters = KongiLetters.Dark,
    ) = composeRule.captureThemed {
        Grid(rows = acts, columns = KongiStage.entries) { act, stage ->
            Act(stage, act, picture, letters)
        }
    }

    @Test
    @Config(qualifiers = "+night")
    fun inBed_everyStage_hasItsFaceAtTheSameHeight() = inBed(KongiLetters.Light)

    /** The letters are then the darker blue. */
    @Test fun inBed_byDay_snoresInLettersThatShowOnAPaleWall() = inBed(KongiLetters.Dark)

    private fun inBed(letters: KongiLetters) = composeRule.captureThemed {
        Grid(rows = SleepFrames, columns = KongiStage.entries) { frame, stage ->
            PixelSprite(
                sheet = KongiSheets.inBed(stage, letters),
                artPixelSize = KongiScreenshotTokens.RestArtPixel,
                contentDescription = null,
                frameIndex = { frame },
            )
        }
    }

    /** The composable itself at the today screen's size, caught on a frame of its idle loop. */
    @Test fun kongi_todayScreenSize_breathesInPlace() = composeRule.captureThemed {
        Kongi(
            stage = KongiStage.Grown,
            mood = KongiMood.Sparkling,
            artPixelSize = KongiScreenshotTokens.TodayArtPixel,
            onDark = false,
        )
    }
}

private val Frames = (0 until KongiFrames.COUNT).toList()
private val SleepFrames = listOf(KongiFrames.REST, KongiFrames.BREATH, KongiFrames.ACCENT)

@Composable
private fun <R, C> Grid(rows: List<R>, columns: List<C>, cell: @Composable (R, C) -> Unit) {
    val gap = KongiScreenshotTokens.Gap
    Column(verticalArrangement = Arrangement.spacedBy(gap)) {
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                columns.forEach { column -> cell(row, column) }
            }
        }
    }
}

@Composable
private fun Frame(
    stage: KongiStage,
    mood: KongiMood,
    frame: Int,
    artPixelSize: Dp,
    onDark: Boolean = false,
) = PixelSprite(
    sheet = KongiSheets.of(stage, mood, onDark),
    artPixelSize = artPixelSize,
    contentDescription = null,
    frameIndex = { frame },
)

@Composable
private fun Act(stage: KongiStage, act: KongiAct, picture: Int, letters: KongiLetters) =
    PixelSprite(
        sheet = checkNotNull(KongiSheets.following(stage, act, letters)),
        artPixelSize = KongiScreenshotTokens.FrameArtPixel,
        contentDescription = null,
        frameIndex = { picture },
    )

private object KongiScreenshotTokens {
    val Gap = 4.dp

    /** The catalog's grid size: five Kongis across a phone. */
    val RestArtPixel = 1.5.dp

    /** Small enough for seven frames of a 40-pixel canvas across a phone. */
    val FrameArtPixel = 1.dp
    val TodayArtPixel = 4.dp
}
