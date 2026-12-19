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

import android.content.Context
import android.content.Intent
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/** The receiver the launcher talks to about the today widget: adding, resizing, updating it. */
@AndroidEntryPoint
internal class TodayWidgetReceiver : GlanceAppWidgetReceiver() {

    @Inject
    lateinit var refreshAlarm: TodayWidgetRefreshAlarm

    @Inject
    lateinit var localeChanges: WidgetLocaleChanges

    /**
     * Not injected: Glance also creates this receiver by reflection, without a broadcast, and
     * reads this property before Hilt has filled anything in.
     */
    override val glanceAppWidget: GlanceAppWidget = TodayWidget()

    /** Hands a language change to open widget sessions too, which would keep the old text. */
    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == Intent.ACTION_LOCALE_CHANGED) localeChanges.onLocaleChanged()
    }

    /** The last today widget left the home screen, so nothing needs drawing at midnight. */
    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        refreshAlarm.cancel()
    }
}
