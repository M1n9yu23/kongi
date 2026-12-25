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

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import com.debugyu.kongi.core.designsystem.testing.captureThemed
import com.debugyu.kongi.domain.house.model.Furniture
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = ScreenshotDevice.QUALIFIERS)
class FurniturePictureScreenshotTest {
    @get:Rule val composeRule = createComposeRule()

    private fun everyItem(onDark: Boolean) = composeRule.captureThemed {
        Column {
            Furniture.entries.chunked(3).forEach { row ->
                Row {
                    row.forEach { FurniturePicture(it, artPixelSize = 2.dp, onDark = onDark) }
                }
            }
        }
    }

    @Test fun everyColour_onLight_keepsTheRoomAsItIs() = composeRule.captureThemed {
        Column {
            Furniture.entries.filter { it.colors.isNotEmpty() }.forEach { item ->
                Row {
                    item.colors.forEach {
                        FurniturePicture(item, artPixelSize = 1.dp, onDark = false, color = it)
                    }
                }
            }
        }
    }

    @Test fun everyItem_onLight_fitsItsFrame() = everyItem(onDark = false)

    @Test fun everyItem_onDark_fitsItsFrame() = everyItem(onDark = true)
}
