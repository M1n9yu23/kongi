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

package com.debugyu.kongi.feature.homewidget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import android.content.Context
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.test.core.app.ApplicationProvider
import assertk.assertThat
import assertk.assertions.isEmpty
import assertk.assertions.isInstanceOf
import com.debugyu.kongi.core.designsystem.testing.ScreenshotDevice
import kotlinx.coroutines.runBlocking
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * The receiver as Glance meets it outside a broadcast. On a fresh install, before any widget has
 * been added, the first widget update makes Glance create each receiver by reflection and read
 * which widget it serves; nothing has been injected into a receiver made that way.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [ScreenshotDevice.SDK])
class TodayWidgetReceiverTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun `a receiver made by reflection names its widget`() {
        val receiver = TodayWidgetReceiver::class.java.getDeclaredConstructor().newInstance()

        assertThat(receiver.glanceAppWidget).isInstanceOf<TodayWidget>()
    }

    @Test
    fun `listing the widgets of a fresh install finds none`() {
        val provider = AppWidgetProviderInfo().apply {
            this.provider = ComponentName(context, TodayWidgetReceiver::class.java)
        }
        shadowOf(AppWidgetManager.getInstance(context)).addInstalledProvider(provider)

        val ids = runBlocking {
            GlanceAppWidgetManager(context).getGlanceIds(TodayWidget::class.java)
        }

        assertThat(ids).isEmpty()
    }
}
