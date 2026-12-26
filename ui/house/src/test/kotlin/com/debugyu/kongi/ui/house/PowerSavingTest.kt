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

package com.debugyu.kongi.ui.house

import android.app.Application
import android.content.Context
import android.content.Intent
import android.os.PowerManager
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.test.core.app.ApplicationProvider
import assertk.assertThat
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [ScreenshotDevice.SDK])
class PowerSavingTest {

    @get:Rule val composeRule = createComposeRule()

    private val context = ApplicationProvider.getApplicationContext<Application>()
    private val power =
        shadowOf(context.getSystemService(Context.POWER_SERVICE) as PowerManager)
    private var isSaving = false

    private fun show() = composeRule.setContent {
        val isPowerSaving by rememberPowerSaving()
        isSaving = isPowerSaving
    }

    private fun announce(action: String) {
        context.sendBroadcast(Intent(action))
        composeRule.waitForIdle()
    }

    @Test
    fun screenOn_isFalse() {
        show()

        composeRule.waitForIdle()
        assertThat(isSaving).isFalse()
    }

    @Test
    fun screenDims_isTrueUntilItIsOnAgain() {
        show()

        power.turnScreenOn(false)
        announce(Intent.ACTION_SCREEN_OFF)
        assertThat(isSaving).isTrue()

        power.turnScreenOn(true)
        announce(Intent.ACTION_SCREEN_ON)
        assertThat(isSaving).isFalse()
    }

    @Test
    fun screenAlreadyDimmed_isTrueFromTheStart() {
        power.turnScreenOn(false)
        show()

        composeRule.waitForIdle()
        assertThat(isSaving).isTrue()
    }

    @Test
    fun batterySaver_isTrueWhileOn() {
        show()

        power.setIsPowerSaveMode(true)
        announce(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED)
        assertThat(isSaving).isTrue()

        power.setIsPowerSaveMode(false)
        announce(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED)
        assertThat(isSaving).isFalse()
    }
}
