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

package com.debugyu.kongi

import android.content.Context
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.pressBackUnconditionally
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.debugyu.kongi.domain.pet.usecase.AdoptKongiUseCase
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import javax.inject.Inject
import com.debugyu.kongi.feature.onboarding.impl.R as OnboardingR
import com.debugyu.kongi.feature.today.impl.R as TodayR

/**
 * The activity picks its first screen from whether Kongi has been adopted, through the real
 * navigation shell and the real `pet.db`, which each test empties first.
 */
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
internal class AppNavigationTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createEmptyComposeRule()

    @Inject
    lateinit var adoptKongi: AdoptKongiUseCase

    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext

    @Before
    fun setUp() {
        // Before the graph opens it, so this test's database starts with no Kongi.
        context.deleteDatabase("pet.db")
        hiltRule.inject()
    }

    @Test
    fun launch_noKongi_showsOnboarding() {
        ActivityScenario.launch(MainActivity::class.java).use {
            composeRule.onNodeWithText(text(OnboardingR.string.onboarding_adopt_title))
                .assertIsDisplayed()
        }
    }

    @Test
    fun launch_kongiAdopted_showsToday() = runTest {
        adoptKongi("콩이")

        ActivityScenario.launch(MainActivity::class.java).use {
            composeRule.onNode(isTodayScreen()).assertIsDisplayed()
        }
    }

    @Test
    fun onboarding_finished_replacesItselfWithToday() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            composeRule.onNodeWithText(text(OnboardingR.string.onboarding_adopt_action))
                .performClick()
            composeRule.onNodeWithText(text(OnboardingR.string.onboarding_habit_skip))
                .performClick()
            composeRule.onNodeWithText(text(OnboardingR.string.onboarding_reminders_action))
                .performClick()

            composeRule.onNode(isTodayScreen()).assertIsDisplayed()

            // Onboarding is gone from the back stack: back leaves the app, which the system
            // either finishes or sends to the background.
            pressBackUnconditionally()
            composeRule.waitUntil(TIMEOUT_MILLIS) {
                !scenario.state.isAtLeast(Lifecycle.State.RESUMED)
            }
        }
    }

    private fun text(id: Int): String = context.getString(id)

    /** The today screen names itself for screen readers; its top bar shows the date. */
    private fun isTodayScreen() =
        SemanticsMatcher.expectValue(SemanticsProperties.PaneTitle, text(TodayR.string.today_title))

    private companion object {
        const val TIMEOUT_MILLIS = 5_000L
    }
}
