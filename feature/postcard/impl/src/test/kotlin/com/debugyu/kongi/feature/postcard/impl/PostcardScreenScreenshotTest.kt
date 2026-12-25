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

package com.debugyu.kongi.feature.postcard.impl

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.debugyu.kongi.core.designsystem.testing.AccessibilityScope
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import com.debugyu.kongi.core.designsystem.testing.captureScreen
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.domain.habit.model.HabitIcon
import com.debugyu.kongi.feature.postcard.impl.PostcardFixtures.BAMBOO_GROVE
import com.debugyu.kongi.feature.postcard.impl.PostcardFixtures.MAPLE_MOUNTAIN
import com.debugyu.kongi.feature.postcard.impl.PostcardFixtures.SNOWY_VILLAGE
import com.debugyu.kongi.feature.postcard.impl.PostcardFixtures.STATE
import com.debugyu.kongi.feature.postcard.impl.model.KeptHabitUi
import com.debugyu.kongi.feature.postcard.impl.model.PostcardUi
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The postcard screen as a whole, in Korean unless the test says otherwise. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = "ko-${ScreenshotDevice.QUALIFIERS}")
class PostcardScreenScreenshotTest {
    @get:Rule val composeRule = createComposeRule()

    private fun capture(
        state: PostcardState,
        scope: AccessibilityScope = AccessibilityScope.Screen,
    ) = composeRule.captureScreen(scope) {
        AppTheme {
            Surface(modifier = Modifier.fillMaxSize(), color = AppTheme.colorScheme.background) {
                PostcardScreen(state = state, onAction = {})
            }
        }
    }

    private fun back(postcard: PostcardUi) =
        STATE.copy(postcards = listOf(postcard), turnedOver = postcard.firstDay)

    @Test fun front_light() = capture(STATE)

    @Test
    @Config(qualifiers = "+night")
    fun front_night() = capture(STATE)

    @Test fun back_light() = capture(back(SNOWY_VILLAGE))

    @Test
    @Config(qualifiers = "+night")
    fun back_night_staysPaper() = capture(back(SNOWY_VILLAGE))

    @Test
    fun several_showWhichOneIsUp() = capture(
        STATE.copy(postcards = listOf(BAMBOO_GROVE, MAPLE_MOUNTAIN, SNOWY_VILLAGE)),
        AccessibilityScope.Illustrated,
    )

    @Test fun back_nothingKept_isStillALetter() = capture(back(BAMBOO_GROVE))

    @Test fun back_manyHabits_growsDownwards() = capture(back(MAPLE_MOUNTAIN))

    @Test
    @Config(fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun front_largeFont() = capture(STATE.copy(postcards = listOf(SNOWY_VILLAGE, BAMBOO_GROVE)))

    @Test
    @Config(fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun back_largeFont() = capture(back(SNOWY_VILLAGE))

    @Test
    @Config(qualifiers = "+en")
    fun back_english() = capture(
        back(
            SNOWY_VILLAGE.copy(
                habits = listOf(
                    KeptHabitUi("Read ten pages", HabitIcon.BOOK, 5),
                    KeptHabitUi("Stretch", HabitIcon.STRETCH, 1),
                ),
            ),
        ).copy(kongiName = null),
    )

    @Test
    @Config(qualifiers = "ko-w891dp-h411dp-land-420dpi")
    fun phoneOnItsSide_front() =
        capture(STATE.copy(postcards = listOf(SNOWY_VILLAGE, BAMBOO_GROVE)))

    @Test
    @Config(qualifiers = "ko-w891dp-h411dp-land-420dpi")
    fun phoneOnItsSide_back() = capture(back(SNOWY_VILLAGE))

    @Test
    @Config(qualifiers = "ko-w360dp-h640dp-xhdpi")
    fun smallPhone_front() = capture(STATE)

    @Test
    @Config(qualifiers = "ko-w851dp-h883dp-420dpi")
    fun unfolded_front() = capture(STATE)

    @Test
    @Config(qualifiers = "+en", fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun front_english_largeFont() = capture(STATE)

    @Test
    fun fromTheAlbum_saysWhereItIsFrom() = capture(
        STATE.copy(
            postcards = listOf(SNOWY_VILLAGE, BAMBOO_GROVE, MAPLE_MOUNTAIN),
            openedAt = BAMBOO_GROVE.firstDay,
        ),
        AccessibilityScope.Illustrated,
    )

    @Test fun nothingToRead() = capture(STATE.copy(content = PostcardContent.EMPTY))

    @Test fun loadFailed() = capture(STATE.copy(content = PostcardContent.LOAD_FAILED))
}
