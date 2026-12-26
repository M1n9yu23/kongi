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

package com.debugyu.kongi.feature.weartoday.impl.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.debugyu.kongi.core.designsystem.testing.captureScreen
import com.debugyu.kongi.core.designsystemwear.theme.WearAppTheme
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.feature.weartoday.impl.WearTodayScreenScreenshotTest
import com.debugyu.kongi.ui.pet.rememberKongiAtHomeState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Where the band lies on the large round watch, over a plain surface instead of the list. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [WearTodayScreenScreenshotTest.SDK], qualifiers = WearTodayScreenScreenshotTest.WATCH)
class LeafBandScreenshotTest {
    @get:Rule val composeRule = createComposeRule()

    private fun capture(edge: LeafBandEdge) = composeRule.captureScreen {
        WearAppTheme {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(WearAppTheme.colorScheme.surfaceContainer),
            ) {
                LeafBand(
                    edge = edge,
                    kongi = rememberKongiAtHomeState(
                        stage = KongiStage.Grown,
                        mood = KongiMood.Sparkling,
                        feedings = 0,
                        act = null,
                        isStill = true,
                    ),
                    onDismiss = {},
                )
            }
        }
    }

    @Test fun top() = capture(LeafBandEdge.Top)

    @Test fun bottom() = capture(LeafBandEdge.Bottom)
}
