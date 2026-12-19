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

package com.debugyu.kongi.core.remoteconfig

import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import java.io.IOException

internal class RemoteFeatureFlagsTest {

    private val values = FakeRemoteValues()

    private fun TestScope.flags() = RemoteFeatureFlags(values, backgroundScope)

    @Test
    fun observe_waitsUntilTheStoredValuesAreRead() = runTest {
        val loaded = CompletableDeferred<Unit>()
        values.onLoad = { loaded.await() }
        values.active[FeatureFlag.CLOUD_BACKUP] = false
        val flags = flags()

        flags.initialize()
        flags.observe(FeatureFlag.CLOUD_BACKUP).test {
            runCurrent()
            expectNoEvents()

            loaded.complete(Unit)
            assertThat(awaitItem()).isFalse()
        }
    }

    @Test
    fun fetchThatActivatesNewValues_emitsTheNewValue() = runTest {
        values.onFetch = {
            values.active[FeatureFlag.CLOUD_BACKUP] = false
            true
        }
        val flags = flags()

        flags.observe(FeatureFlag.CLOUD_BACKUP).test {
            flags.initialize()

            assertThat(awaitItem()).isTrue()
            assertThat(awaitItem()).isFalse()
        }
    }

    @Test
    fun fetchThatActivatesTheSameValues_emitsOnce() = runTest {
        values.onFetch = { true }
        val flags = flags()

        flags.observe(FeatureFlag.CLOUD_BACKUP).test {
            flags.initialize()

            assertThat(awaitItem()).isTrue()
            runCurrent()
            expectNoEvents()
        }
    }

    @Test
    fun fetchThatActivatesNothing_emitsOnce() = runTest {
        values.onFetch = { false }
        val flags = flags()

        flags.observe(FeatureFlag.CLOUD_BACKUP).test {
            flags.initialize()

            assertThat(awaitItem()).isTrue()
            runCurrent()
            expectNoEvents()
        }
    }

    @Test
    fun failedFetch_keepsTheStoredValue() = runTest {
        values.active[FeatureFlag.CLOUD_BACKUP] = false
        values.onFetch = { throw IOException() }
        val flags = flags()

        flags.observe(FeatureFlag.CLOUD_BACKUP).test {
            flags.initialize()

            assertThat(awaitItem()).isFalse()
            runCurrent()
            expectNoEvents()
        }
    }

    @Test
    fun failedRead_stillFetches() = runTest {
        values.onLoad = { throw IllegalStateException() }
        values.onFetch = {
            values.active[FeatureFlag.CLOUD_BACKUP] = false
            true
        }
        val flags = flags()

        flags.observe(FeatureFlag.CLOUD_BACKUP).test {
            flags.initialize()

            assertThat(awaitItem()).isTrue()
            assertThat(awaitItem()).isFalse()
        }
    }

    private class FakeRemoteValues : RemoteValues {
        val active = mutableMapOf<FeatureFlag, Boolean>()
        var onLoad: suspend () -> Unit = {}
        var onFetch: suspend () -> Boolean = { false }

        override suspend fun load() = onLoad()

        override suspend fun fetchAndActivate(): Boolean = onFetch()

        override fun valueOf(flag: FeatureFlag): Boolean = active[flag] ?: flag.defaultValue
    }
}
