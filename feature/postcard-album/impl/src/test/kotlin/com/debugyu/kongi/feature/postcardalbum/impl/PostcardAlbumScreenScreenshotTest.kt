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

package com.debugyu.kongi.feature.postcardalbum.impl

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.debugyu.kongi.core.designsystem.testing.AccessibilityScope
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import com.debugyu.kongi.core.designsystem.testing.captureScreen
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.feature.postcardalbum.impl.AlbumFixtures.STATE
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The album as a whole, in Korean unless the test says otherwise. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = "ko-${ScreenshotDevice.QUALIFIERS}")
class PostcardAlbumScreenScreenshotTest {
    @get:Rule val composeRule = createComposeRule()

    private fun capture(
        content: PostcardAlbumContent = PostcardAlbumContent.READY,
        scope: AccessibilityScope = AccessibilityScope.Screen,
    ) {
        val state = if (content == PostcardAlbumContent.READY) {
            STATE
        } else {
            PostcardAlbumState(STATE.today, content)
        }
        composeRule.captureScreen(scope) {
            AppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = AppTheme.colorScheme.background,
                ) {
                    PostcardAlbumScreen(state = state, onAction = {})
                }
            }
        }
    }

    @Test fun months_light() = capture()

    @Test
    @Config(qualifiers = "+night")
    fun months_night() = capture()

    @Test
    @Config(fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun months_largeFont() = capture()

    @Test
    @Config(qualifiers = "+en", fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun months_english_largeFont() = capture()

    @Test
    @Config(qualifiers = "ko-w891dp-h411dp-land-420dpi")
    fun months_phoneOnItsSide() = capture()

    @Test
    @Config(qualifiers = "ko-w360dp-h640dp-xhdpi")
    fun months_smallPhone() = capture()

    @Test
    @Config(qualifiers = "ko-w851dp-h883dp-420dpi")
    fun months_unfolded() = capture()

    @Test fun nothingYet() = capture(PostcardAlbumContent.EMPTY)

    @Test fun loadFailed() = capture(PostcardAlbumContent.LOAD_FAILED)
}
