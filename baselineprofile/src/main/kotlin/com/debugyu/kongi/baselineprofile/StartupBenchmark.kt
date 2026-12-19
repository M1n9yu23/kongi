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
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.StartupTimingMetric
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Measures a cold start of the release-like build up to today's habits, first with nothing
 * compiled ahead of time, as on the first run after a sideload, then with the Baseline Profile
 * compiled in, as after an install from the Play Store.
 *
 * Reports time to initial display (the first frame) and time to full display (the today screen
 * reporting its habits drawn). The app must already be past onboarding with a habit due today,
 * as [BaselineProfileGenerator] leaves it. Run it with
 * `./gradlew :baselineprofile:connectedBenchmarkReleaseAndroidTest`.
 */
@RunWith(AndroidJUnit4::class)
internal class StartupBenchmark {

    @get:Rule
    val rule = MacrobenchmarkRule()

    /** Nothing compiled ahead of time: every method runs interpreted or JIT compiled at first. */
    @Test
    fun startupWithoutCompilation() = measureColdStartup(CompilationMode.None())

    /** The shipped Baseline Profile compiled in; fails when the build has none. */
    @Test
    fun startupWithBaselineProfile() =
        measureColdStartup(CompilationMode.Partial(BaselineProfileMode.Require))

    private fun measureColdStartup(compilationMode: CompilationMode) = rule.measureRepeated(
        packageName = PACKAGE_NAME,
        metrics = listOf(StartupTimingMetric()),
        compilationMode = compilationMode,
        startupMode = StartupMode.COLD,
        iterations = ITERATIONS,
        setupBlock = { pressHome() },
    ) {
        startActivityAndWait()
        waitForHabitsDueToday()
    }

    private companion object {
        const val ITERATIONS = 10
    }
}
