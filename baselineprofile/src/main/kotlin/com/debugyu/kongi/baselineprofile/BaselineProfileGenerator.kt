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

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Generates the Baseline Profile the app ships with: the classes and methods its common paths
 * run, which ART then compiles ahead of time at install instead of interpreting them at first use.
 *
 * Run it with `./gradlew :app:generateBaselineProfile` on a device running Android 13 or later. The
 * profile is written to `app/src/release/generated/baselineProfiles/` and goes into every release
 * build from there. Run it again after a change to startup or to a screen it visits.
 */
@RunWith(AndroidJUnit4::class)
internal class BaselineProfileGenerator {

    @get:Rule
    val rule = BaselineProfileRule()

    /**
     * A cold start up to today's habits. Also kept as the startup profile, by which R8 puts the
     * code startup needs together at the front of the app's dex files.
     */
    @Test
    fun startup() = rule.collect(packageName = PACKAGE_NAME, includeInStartupProfile = true) {
        pressHome()
        startActivityAndWait()
        reachToday()
    }

    /** The screens a user visits most after the today screen. */
    @Test
    fun journeys() = rule.collect(packageName = PACKAGE_NAME) {
        pressHome()
        startActivityAndWait()
        reachToday()
        browseToday()
        visitDecorate()
        visitKongiRoom()
        visitHabits()
        visitSettings()
    }
}
