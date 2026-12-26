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

package com.debugyu.kongi.feature.weartile

import android.content.Context
import androidx.wear.tiles.TileService
import com.debugyu.kongi.core.domain.AppClock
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
 * Asks the system for a new tile whenever what the tile shows changes, for as long as the watch
 * app's process lives.
 *
 * That covers the phone's new list as well as the watch's own taps: when the phone publishes, the
 * Data Layer starts the process if it is not running, and this starts with it. What the hours
 * change is already in the tile.
 */
@Singleton
internal class TodayTileUpdater @Inject constructor(
    @ApplicationContext private val context: Context,
    private val observeWatchDay: ObserveWatchDayUseCase,
    private val clock: AppClock,
    @ApplicationScope private val scope: CoroutineScope,
) : AppInitializer {

    override fun initialize() {
        scope.launch {
            observeWatchDay()
                .map { it.toTodayTileState(clock.localNow()) }
                .distinctUntilChanged()
                .catch { e -> logFailure(e) }
                .collect { requestUpdate() }
        }
    }

    private fun requestUpdate() {
        TileService.getUpdater(context).requestUpdate(TodayTileService::class.java)
        Timber.d("오늘 사본이 바뀌어 타일을 다시 그려 달라고 했어요")
    }

    private fun logFailure(e: Throwable) {
        Timber.e(e, "타일 갱신을 위해 오늘 사본을 따라가지 못했어요")
    }
}
