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

package com.debugyu.kongi.feature.onboarding.impl

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import com.debugyu.kongi.core.designsystem.testing.captureScreen
import com.debugyu.kongi.core.designsystem.theme.AppTheme
import com.debugyu.kongi.core.presentation.UiText
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Each page of onboarding as a whole screen, in Korean unless the test says otherwise. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [ScreenshotDevice.SDK], qualifiers = "ko-${ScreenshotDevice.QUALIFIERS}")
class OnboardingScreenScreenshotTest {
    @get:Rule val composeRule = createComposeRule()

    private fun capture(state: OnboardingState, kongiName: String = "콩이", habitName: String = "") =
        composeRule.captureScreen {
            AppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = AppTheme.colorScheme.background,
                ) {
                    OnboardingScreen(
                        state = state,
                        kongiName = TextFieldState(kongiName),
                        habitName = TextFieldState(habitName),
                        onAction = {},
                    )
                }
            }
        }

    @Test fun adoptPage_light() = capture(OnboardingState())

    @Test
    @Config(qualifiers = "+night")
    fun adoptPage_night() = capture(OnboardingState())

    @Test
    fun adoptPage_blankName_showsError() = capture(
        OnboardingState(
            kongiNameError = UiText.StringResource(R.string.onboarding_kongi_name_blank),
        ),
        kongiName = "",
    )

    @Test
    @Config(fontScale = ScreenshotDevice.LARGE_FONT_SCALE)
    fun adoptPage_largeFont_scrollsAboveButton() = capture(OnboardingState())

    @Test
    fun firstHabitPage_empty_showsPlaceholder() =
        capture(OnboardingState(step = OnboardingStep.FIRST_HABIT))

    @Test
    @Config(qualifiers = "+night")
    fun firstHabitPage_blankName_showsHowToSkip() = capture(
        OnboardingState(
            step = OnboardingStep.FIRST_HABIT,
            habitNameError = UiText.StringResource(R.string.onboarding_habit_name_blank),
        ),
    )

    @Test fun remindersPage_light() = capture(OnboardingState(step = OnboardingStep.REMINDERS))

    @Test
    @Config(qualifiers = "+en")
    fun adoptPage_english() = capture(OnboardingState(), kongiName = "Kongi")

    @Test
    @Config(qualifiers = "+land")
    fun adoptPage_landscape_showsNameFieldBesideKongi() = capture(OnboardingState())
}
