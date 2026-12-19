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

package com.debugyu.kongi.data.settings

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import com.debugyu.kongi.core.crashreporting.FakeCrashReporter
import com.debugyu.kongi.domain.settings.model.AppSettings
import com.debugyu.kongi.domain.settings.model.ThemeMode
import com.debugyu.kongi.domain.settings.repository.FakeSettingsRepository
import com.debugyu.kongi.domain.settings.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

internal class CrashReportingConsentTest {

    private val settings = FakeSettingsRepository()
    private val reporter = FakeCrashReporter()

    /**
     * Follows the switch in the test's background scope. Tests run on an unconfined dispatcher, so
     * each change is followed before the next line, and a failure that escapes fails the test.
     */
    private fun TestScope.consent(repository: SettingsRepository = settings) =
        CrashReportingConsent(repository, reporter, backgroundScope)

    @Test
    fun initialize_switchOn_turnsCollectionOn() = runTest(UnconfinedTestDispatcher()) {
        consent().initialize()

        assertThat(reporter.collectionChanges).containsExactly(true)
    }

    @Test
    fun initialize_switchOff_turnsCollectionOff() = runTest(UnconfinedTestDispatcher()) {
        settings.settings.value = AppSettings(crashReportingEnabled = false)

        consent().initialize()

        assertThat(reporter.collectionChanges).containsExactly(false)
    }

    @Test
    fun switching_followsEachChange() = runTest(UnconfinedTestDispatcher()) {
        consent().initialize()

        settings.setCrashReportingEnabled(false)
        settings.setCrashReportingEnabled(true)

        assertThat(reporter.collectionChanges).containsExactly(true, false, true)
    }

    @Test
    fun otherSettingChanges_leaveCollectionAlone() = runTest(UnconfinedTestDispatcher()) {
        consent().initialize()

        settings.setThemeMode(ThemeMode.DARK)
        settings.setHapticsEnabled(false)

        assertThat(reporter.collectionChanges).containsExactly(true)
    }

    @Test
    fun initialize_unreadableSettings_changesNothing() = runTest(UnconfinedTestDispatcher()) {
        val broken = object : SettingsRepository by FakeSettingsRepository() {
            override fun observeSettings(): Flow<AppSettings> =
                flow { throw IllegalStateException("settings cannot be read") }
        }

        consent(broken).initialize()

        assertThat(reporter.collectionChanges).isEmpty()
    }
}
