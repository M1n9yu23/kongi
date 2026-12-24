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

import androidx.concurrent.futures.CallbackToFutureAdapter
import androidx.wear.protolayout.LayoutElementBuilders
import androidx.wear.protolayout.TimelineBuilders
import androidx.wear.tiles.RequestBuilders
import androidx.wear.tiles.TileBuilders
import androidx.wear.tiles.TileService
import com.debugyu.kongi.core.domain.AppClock
import com.debugyu.kongi.core.domain.DefaultDispatcher
import com.debugyu.kongi.domain.watchtoday.usecase.GetWatchDayTimelineUseCase
import com.google.common.util.concurrent.ListenableFuture
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import timber.log.Timber
import java.time.Duration
import javax.inject.Inject

/**
 * The today tile: Kongi and how far the watch's today has come, built from the copy the phone
 * last sent each time the watch asks for the tile. Tapping it opens the watch app.
 *
 * The tile carries what it shows after midnight too, so it stops showing yesterday's counts even
 * when the watch app is not running, and asks to be fetched again soon after: that request finds
 * the list outdated and asks the phone for the new day. [TodayTileUpdater] asks for a new tile
 * whenever the list changes.
 */
@AndroidEntryPoint
internal class TodayTileService : TileService() {

    @Inject
    lateinit var getWatchDayTimeline: GetWatchDayTimelineUseCase

    @Inject
    lateinit var clock: AppClock

    @Inject
    @DefaultDispatcher
    lateinit var defaultDispatcher: CoroutineDispatcher

    private val scope: CoroutineScope by lazy {
        CoroutineScope(SupervisorJob() + defaultDispatcher)
    }

    override fun onTileRequest(
        requestParams: RequestBuilders.TileRequest,
    ): ListenableFuture<TileBuilders.Tile> = scope.future {
        val timeline = readTimeline()
        val tile = TileBuilders.Tile.Builder()
            // TileService adds a hash of the images to this, and on a watch that asks for the
            // images separately it finds them again only if this part is not empty.
            .setResourcesVersion(RESOURCES_VERSION)
            .setTileTimeline(tileTimeline(timeline, requestParams))
        if (timeline.nextDay != null) {
            val untilNextDay = Duration.between(clock.now(), timeline.nextDayStart)
            tile.setFreshnessIntervalMillis((untilNextDay + REFRESH_AFTER_MIDNIGHT).toMillis())
        }
        tile.build()
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    private suspend fun readTimeline(): TodayTileTimeline = try {
        getWatchDayTimeline().toTodayTileTimeline()
    } catch (e: Exception) {
        currentCoroutineContext().ensureActive()
        Timber.e(e, "타일이 오늘 사본을 읽지 못했어요")
        TodayTileTimeline(
            now = TodayTileState.NotReceived,
            nextDayStart = clock.now(),
            nextDay = null,
        )
    }

    /**
     * One entry, or two when midnight changes the tile: the first lasts until the next day starts
     * and, being the shorter, wins until then; the second has no end and takes over after it.
     */
    private fun tileTimeline(
        timeline: TodayTileTimeline,
        requestParams: RequestBuilders.TileRequest,
    ): TimelineBuilders.Timeline {
        fun entry(state: TodayTileState) = TimelineBuilders.TimelineEntry.Builder().setLayout(
            LayoutElementBuilders.Layout.fromLayoutElement(
                todayTileLayout(
                    context = this,
                    state = state,
                    device = requestParams.deviceConfiguration,
                    scope = requestParams.scope,
                ),
            ),
        )

        val builder = TimelineBuilders.Timeline.Builder()
        val nextDay = timeline.nextDay
        if (nextDay == null) {
            builder.addTimelineEntry(entry(timeline.now).build())
        } else {
            val untilNextDay = TimelineBuilders.TimeInterval.Builder()
                .setEndMillis(timeline.nextDayStart.toEpochMilli())
                .build()
            builder.addTimelineEntry(entry(timeline.now).setValidity(untilNextDay).build())
            builder.addTimelineEntry(entry(nextDay).build())
        }
        return builder.build()
    }
}

/** The layout's own part of the resources version; the images are versioned by their hash. */
private const val RESOURCES_VERSION = "1"

/**
 * How long after midnight the tile asks to be fetched again. The system refreshes at some point
 * after the interval, not on the dot, and the margin keeps the request on the new day.
 */
private val REFRESH_AFTER_MIDNIGHT: Duration = Duration.ofMinutes(1)

/**
 * Runs [block] in this scope and hands its result over as the [ListenableFuture] TileService
 * expects. Cancelling the future cancels [block], and cancelling the scope cancels the future.
 */
private fun <T : Any> CoroutineScope.future(block: suspend () -> T): ListenableFuture<T> =
    CallbackToFutureAdapter.getFuture { completer ->
        val job = launch {
            try {
                completer.set(block())
            } catch (e: CancellationException) {
                completer.setCancelled()
                throw e
            }
        }
        completer.addCancellationListener({ job.cancel() }, Runnable::run)
        "TodayTileService"
    }
