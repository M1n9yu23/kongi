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

package com.debugyu.kongi.baselineprofile

import androidx.benchmark.macro.BaselineProfileMode
import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.ExperimentalMetricApi
import androidx.benchmark.macro.FrameTimingMetric
import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.benchmark.macro.TraceSectionMetric
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Measures how smoothly the app moves between its screens and scrolls them, in the release-like
 * build with the Baseline Profile compiled in.
 *
 * Reports each frame's time, how far it ran past its deadline (`frameOverrunMs`, late when above
 * zero) and how long screens stood empty while they read their content (`screenLoading`). Every
 * iteration starts a new process, so each screen is opened for the first time, its slowest. The
 * app must already be past onboarding with a habit due today, as [BaselineProfileGenerator]
 * leaves it. Nothing is checked, changed or saved.
 */
@OptIn(ExperimentalMetricApi::class)
@RunWith(AndroidJUnit4::class)
internal class NavigationBenchmark {

    @get:Rule
    val rule = MacrobenchmarkRule()

    /** Flings the today list to its end and back. */
    @Test
    fun scrollToday() = measureFrames { browseToday() }

    /** The screen that arranges the house, there and back. */
    @Test
    fun openDecorate() = measureFrames { visitDecorate() }

    /**
     * Drags a piece of furniture around the room. Which one is the instrumentation argument
     * `piece`, a name such as `Desk`: one that gives light changes the whole room at night.
     */
    @Test
    fun dragFurniture() {
        val piece = InstrumentationRegistry.getArguments().getString("piece", "PottedBamboo")
        measureFrames(prepare = { enterDecorate() }) { dragAround(piece) }
    }

    /** Kongi's room, there and back. */
    @Test
    fun openKongiRoom() = measureFrames { visitKongiRoom() }

    /** The habit list, then a habit's details and calendar, there and back. */
    @Test
    fun openHabits() = measureFrames { visitHabits() }

    /** The settings, scrolled to their end, there and back. */
    @Test
    fun openSettings() = measureFrames { visitSettings() }

    private fun measureFrames(
        prepare: MacrobenchmarkScope.() -> Unit = {},
        journey: MacrobenchmarkScope.() -> Unit,
    ) = rule.measureRepeated(
        packageName = PACKAGE_NAME,
        metrics = listOf(
            FrameTimingMetric(),
            TraceSectionMetric(sectionName = SCREEN_LOADING_SECTION, label = "screenLoading"),
        ),
        compilationMode = CompilationMode.Partial(BaselineProfileMode.Require),
        iterations = ITERATIONS,
        setupBlock = {
            // Not StartupMode.COLD, which kills the app again after this block.
            killProcess()
            pressHome()
            startActivityAndWait()
            reachToday()
            prepare()
            // Startup work that goes on after the first screen would count against the journey.
            Thread.sleep(SETTLE_MILLIS)
        },
        measureBlock = journey,
    )

    private companion object {
        /** The section `ScreenLoading` in the design system keeps open while it is shown. */
        const val SCREEN_LOADING_SECTION = "KongiScreenLoading"
        const val ITERATIONS = 8
        const val SETTLE_MILLIS = 2_000L
    }
}
