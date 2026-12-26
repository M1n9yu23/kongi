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
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import com.debugyu.kongi.core.designsystem.testing.captureThemed
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Kongi in front of its strip of grass, resting and with the acts that reach the furthest. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = ScreenshotDevice.QUALIFIERS)
class KongiOnGrassScreenshotTest {
    @get:Rule val composeRule = createComposeRule()

    private fun kongi(doing: KongiDoing): KongiAtHomeState {
        val pose: State<KongiPose> = mutableStateOf(KongiPose(doing, KongiFrames.REST))
        return KongiAtHomeState(KongiStage.Grown, KongiMood.Cheerful, pose)
    }

    @Test
    @Config(qualifiers = "+night")
    fun strip_staysUnderEverythingKongiHas() = composeRule.captureThemed {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            KongiOnGrass(kongi(KongiDoing.Resting), artPixelSize = 2.dp)
            KongiOnGrass(kongi(KongiDoing.Following(KongiAct.Sweep)), artPixelSize = 2.dp)
            KongiOnGrass(kongi(KongiDoing.Following(KongiAct.Write)), artPixelSize = 2.dp)
        }
    }

    @Test
    @Config(qualifiers = "+night")
    fun endlessStrip_runsFromEdgeToEdge() = composeRule.captureThemed {
        KongiOnGrass(
            state = kongi(KongiDoing.Following(KongiAct.Exercise)),
            artPixelSize = 1.5.dp,
            modifier = Modifier.width(227.dp),
            isGrassEndless = true,
        )
    }
}
