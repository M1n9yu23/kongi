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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.glance.GlanceId
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.provideContent
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.first

/**
 * The today widget: Kongi, how far today has come and, when there is room, today's habits to tick
 * off, on the home screen. Tapping anything but a habit opens the app.
 *
 * Each time it is drawn it reads the records once, so the first picture is already right, then
 * follows them for as long as Glance keeps the session open. After that, [TodayWidgetUpdater]
 * draws it again when the records change while the app runs, and [TodayWidgetRefreshAlarm] at the
 * times the clock alone changes it.
 *
 * It takes nothing in its constructor and reaches the graph only when drawing. Glance creates
 * [TodayWidgetReceiver] by reflection to learn which widget it serves, the first time it lists the
 * widgets of a fresh install, and Hilt injects nothing into a receiver made that way.
 */
internal class TodayWidget : GlanceAppWidget() {

    /** Drawn for the widget's own size, which decides how large Kongi can be and where the habits go. */
    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val graph = EntryPointAccessors.fromApplication<TodayWidgetEntryPoint>(context)
        graph.refreshAlarm().setNext()
        val updates = graph.states().states()
        val first = updates.first()
        val localeChanges = graph.localeChanges()
        provideContent {
            val state by updates.collectAsState(initial = first)
            val localeVersion by localeChanges.version.collectAsState()
            // The text is read from resources, which nothing here observes: start over when the
            // language changes, so the words follow it.
            key(localeVersion) {
                TodayWidgetContent(state)
            }
        }
    }
}

/** What [TodayWidget] needs from the app's graph to draw. */
@EntryPoint
@InstallIn(SingletonComponent::class)
internal interface TodayWidgetEntryPoint {
    fun states(): TodayWidgetStates
    fun refreshAlarm(): TodayWidgetRefreshAlarm
    fun localeChanges(): WidgetLocaleChanges
}
