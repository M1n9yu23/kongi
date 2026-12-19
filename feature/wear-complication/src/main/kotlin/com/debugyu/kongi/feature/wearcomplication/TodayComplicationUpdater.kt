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

package com.debugyu.kongi.feature.wearcomplication

import android.content.ComponentName
import android.content.Context
import androidx.wear.watchface.complications.datasource.ComplicationDataSourceUpdateRequester
import com.debugyu.kongi.core.domain.AppInitializer
import com.debugyu.kongi.core.domain.ApplicationScope
import com.debugyu.kongi.domain.watchtoday.usecase.ObserveWatchDayUseCase
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Asks every watch face showing the today complication for a new one whenever its count changes,
 * for as long as the watch app's process lives. The phone's new list starts the process through
 * the Data Layer, and the watch's own taps happen while it runs.
 */
@Singleton
internal class TodayComplicationUpdater @Inject constructor(
    @ApplicationContext private val context: Context,
    private val observeWatchDay: ObserveWatchDayUseCase,
    @ApplicationScope private val scope: CoroutineScope,
) : AppInitializer {

    private val requester by lazy {
        ComplicationDataSourceUpdateRequester.create(
            context,
            ComponentName(context, TodayComplicationService::class.java),
        )
    }

    override fun initialize() {
        scope.launch {
            observeWatchDay()
                .map { it.toTodayComplicationState() }
                .distinctUntilChanged()
                .catch { e -> logFailure(e) }
                .collect { requestUpdate() }
        }
    }

    private fun requestUpdate() {
        requester.requestUpdateAll()
        Timber.d("오늘 사본이 바뀌어 컴플리케이션을 다시 보내 달라고 했어요")
    }

    private fun logFailure(e: Throwable) {
        Timber.e(e, "컴플리케이션 갱신을 위해 오늘 사본을 따라가지 못했어요")
    }
}
