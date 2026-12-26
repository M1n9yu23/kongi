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
import com.debugyu.kongi.domain.watchtoday.model.TimedChange
import com.debugyu.kongi.domain.watchtoday.model.WatchDayTimeline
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
 * The tile carries what it shows for the rest of the day and after midnight too. So the light in
 * Kongi's room changes with the hours, Kongi goes to bed and yesterday's counts go away even when the
 * watch app is not running. The system may make such a change up to an hour late, so the tile also
 * counts as stale soon after each one, for the system to fetch it again. After midnight that request
 * finds the list outdated and asks the phone for the new day. [TodayTileUpdater] asks for a new tile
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
        val changes = timeline?.changes { it.day.toTodayTileState(it.dateTime) }
            ?: listOf(TimedChange(clock.now(), TodayTileState.NotReceived))
        val tile = TileBuilders.Tile.Builder()
            // TileService adds a hash of the images to this, and on a watch that asks for the
            // images separately it finds them again only if this part is not empty.
            .setResourcesVersion(RESOURCES_VERSION)
            .setTileTimeline(tileTimeline(changes, requestParams))
        changes.getOrNull(1)?.let { next ->
            val untilNext = Duration.between(clock.now(), next.start)
            tile.setFreshnessIntervalMillis((untilNext + REFRESH_AFTER_CHANGE).toMillis())
        }
        tile.build()
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    private suspend fun readTimeline(): WatchDayTimeline? = try {
        getWatchDayTimeline()
    } catch (e: Exception) {
        currentCoroutineContext().ensureActive()
        Timber.e(e, "타일이 오늘 사본을 읽지 못했어요")
        null
    }

    /**
     * An entry for each of [changes], all but the last ending when the next one starts. The watch
     * shows the shortest one that has not ended, which is the one to show.
     */
    private fun tileTimeline(
        changes: List<TimedChange<TodayTileState>>,
        requestParams: RequestBuilders.TileRequest,
    ): TimelineBuilders.Timeline {
        val builder = TimelineBuilders.Timeline.Builder()
        changes.forEachIndexed { index, change ->
            val layout = todayTileLayout(
                context = this,
                state = change.value,
                device = requestParams.deviceConfiguration,
                scope = requestParams.scope,
            )
            val entry = TimelineBuilders.TimelineEntry.Builder()
                .setLayout(LayoutElementBuilders.Layout.fromLayoutElement(layout))
            changes.getOrNull(index + 1)?.let { next ->
                entry.setValidity(
                    TimelineBuilders.TimeInterval.Builder()
                        .setEndMillis(next.start.toEpochMilli())
                        .build(),
                )
            }
            builder.addTimelineEntry(entry.build())
        }
        return builder.build()
    }
}

/** The layout's own part of the resources version; the images are versioned by their hash. */
private const val RESOURCES_VERSION = "1"

/**
 * How long after a change the tile counts as stale. The margin keeps the request that follows on the
 * far side of the change.
 */
private val REFRESH_AFTER_CHANGE: Duration = Duration.ofMinutes(1)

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
