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
import androidx.glance.appwidget.updateAll
import com.debugyu.kongi.core.domain.AppInitializer
import com.debugyu.kongi.core.domain.ApplicationScope
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Draws every today widget again whenever what it shows changes, for as long as the app's
 * process lives: a check-in on the today screen or from the watch, a habit edited, the hour
 * turning.
 *
 * The state the app starts with is skipped. The records change only inside this process, so the
 * widgets already show it, and drawing them at every start would only add work to the start.
 */
@Singleton
internal class TodayWidgetUpdater @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val states: TodayWidgetStates,
    @param:ApplicationScope private val scope: CoroutineScope,
) : AppInitializer {

    override fun initialize() {
        scope.launch {
            states.states()
                .drop(1)
                .collect { update() }
        }
    }

    private suspend fun update() {
        TodayWidget().updateAll(context)
        Timber.d("오늘 기록이 바뀌어 위젯을 다시 그렸어요")
    }
}
