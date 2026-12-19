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

package com.debugyu.kongi.core.time

import android.app.Application
import android.content.Context
import android.content.Intent
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [SystemClockTicksTest.SDK])
internal class SystemClockTicksTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val ticks = SystemClockTicks(context)

    @Test
    fun ticks_onCollection_emitsOnce() = runTest {
        ticks.ticks().test {
            assertThat(awaitItem()).isEqualTo(Unit)
            expectNoEvents()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun ticks_minuteAndUserChanges_emitEach() = runTest {
        ticks.ticks().test {
            awaitItem()
            listOf(
                Intent.ACTION_TIME_TICK,
                Intent.ACTION_TIME_CHANGED,
                Intent.ACTION_DATE_CHANGED,
                Intent.ACTION_TIMEZONE_CHANGED,
            ).forEach { action ->
                broadcast(action)
                assertThat(awaitItem()).isEqualTo(Unit)
            }
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun ticks_otherBroadcast_isIgnored() = runTest {
        ticks.ticks().test {
            awaitItem()
            broadcast(Intent.ACTION_SCREEN_ON)
            expectNoEvents()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun ticks_collectionEnds_unregistersReceiver() = runTest {
        ticks.ticks().test {
            awaitItem()
            cancelAndIgnoreRemainingEvents()
        }

        assertThat(shadowOf(context as Application).registeredReceivers).isEmpty()
    }

    private fun broadcast(action: String) {
        context.sendBroadcast(Intent(action))
        shadowOf(Looper.getMainLooper()).idle()
    }

    companion object {
        /** Robolectric runs 35 at most on Java 17. */
        const val SDK = 35
    }
}
