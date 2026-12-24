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

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNotSameInstanceAs
import assertk.assertions.isSameInstanceAs
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Runs under Robolectric because a sheet is an Android bitmap. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [ScreenshotDevice.SDK])
class KongiSheetsTest {

    @Test
    fun of_sameLookTwice_drawsItOnce() {
        val first = KongiSheets.of(KongiStage.Baby, KongiMood.Calm)

        assertThat(KongiSheets.of(KongiStage.Baby, KongiMood.Calm)).isSameInstanceAs(first)
    }

    @Test
    fun of_anotherMood_isAnotherSheet() {
        val calm = KongiSheets.of(KongiStage.Baby, KongiMood.Calm)

        assertThat(KongiSheets.of(KongiStage.Baby, KongiMood.Gloomy)).isNotSameInstanceAs(calm)
    }

    @Test
    fun prepareKongi_everyStage_drawsEverySheetItNeeds() {
        KongiStage.entries.forEach { stage ->
            prepareKongi(stage)

            KongiMood.entries.forEach { mood ->
                assertThat(KongiSheets.of(stage, mood).frameCount).isEqualTo(KongiFrames.COUNT)
                assertThat(KongiSheets.offGrass(stage, mood).frameCount)
                    .isEqualTo(KongiFrames.COUNT)
            }
            KongiAct.entries.forEach { act ->
                assertThat(KongiSheets.following(stage, act)?.frameCount)
                    .isEqualTo(KongiActs.of(stage, act)?.size)
            }
        }
    }
}
