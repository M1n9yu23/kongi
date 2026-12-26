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

import android.app.PendingIntent
import androidx.wear.watchface.complications.data.ComplicationData
import androidx.wear.watchface.complications.data.ComplicationType
import androidx.wear.watchface.complications.datasource.ComplicationDataTimeline
import androidx.wear.watchface.complications.datasource.ComplicationRequest
import androidx.wear.watchface.complications.datasource.SuspendingTimelineComplicationDataSourceService
import androidx.wear.watchface.complications.datasource.TimeInterval
import androidx.wear.watchface.complications.datasource.TimelineEntry
import com.debugyu.kongi.core.presentation.UiText
import com.debugyu.kongi.domain.watchtoday.model.TimedChange
import com.debugyu.kongi.domain.watchtoday.usecase.GetWatchDayTimelineUseCase
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import timber.log.Timber
import java.time.Instant
import javax.inject.Inject
import com.debugyu.kongi.ui.watchtoday.R as WatchTodayR

/**
 * The today complication: how many of today's habits are done, from the copy the phone last
 * sent. Tapping it opens the watch app.
 *
 * Like the tile, it hands the watch face what to show after midnight too, so yesterday's count
 * goes away at midnight without the app running. [TodayComplicationUpdater] pushes changes.
 */
@AndroidEntryPoint
internal class TodayComplicationService : SuspendingTimelineComplicationDataSourceService() {

    @Inject
    lateinit var getWatchDayTimeline: GetWatchDayTimelineUseCase

    override suspend fun onComplicationRequest(
        request: ComplicationRequest,
    ): ComplicationDataTimeline? {
        val type = request.complicationType
        if (type !in SupportedComplicationTypes) {
            Timber.w("지원하지 않는 컴플리케이션 형식을 요청받았어요 (%s)", type)
            return null
        }
        val changes = readChanges()
        val tapAction = openAppIntent()
        Timber.d("컴플리케이션을 보냈어요 (형식=%s, 앞으로 바뀔 횟수=%d)", type, changes.size - 1)
        // Each entry holds until the next change. The watch shows the shortest one that has not ended,
        // which is the one to show, and the default once all of them have.
        return ComplicationDataTimeline(
            defaultComplicationData =
                todayComplicationData(this, changes.last().value, type, tapAction),
            timelineEntries = changes.zipWithNext { change, next ->
                TimelineEntry(
                    TimeInterval(Instant.EPOCH, next.start),
                    todayComplicationData(this, change.value, type, tapAction),
                )
            },
        )
    }

    /** What the complication picker shows: two of three habits done. */
    override fun getPreviewData(type: ComplicationType): ComplicationData? {
        if (type !in SupportedComplicationTypes) return null
        val preview = TodayComplicationState.Progress(
            filled = PREVIEW_FILLED,
            due = PREVIEW_DUE,
            description = UiText.PluralResource(
                WatchTodayR.plurals.watch_today_progress_some,
                PREVIEW_DUE,
                listOf(PREVIEW_FILLED, PREVIEW_DUE),
            ),
        )
        return todayComplicationData(this, preview, type, tapAction = null)
    }

    /** Returns what to show now, and what midnight makes of it if that is something else. */
    private suspend fun readChanges(): List<TimedChange<TodayComplicationState>> = try {
        getWatchDayTimeline().changes { it.day.toTodayComplicationState() }
    } catch (e: Exception) {
        currentCoroutineContext().ensureActive()
        Timber.e(e, "컴플리케이션이 오늘 사본을 읽지 못했어요")
        listOf(TimedChange(Instant.EPOCH, TodayComplicationState.NotReceived))
    }

    /** Opens the watch app's launcher activity, so the complication does not have to name it. */
    private fun openAppIntent(): PendingIntent? =
        packageManager.getLaunchIntentForPackage(packageName)?.let { intent ->
            PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE)
        }
}

private const val PREVIEW_FILLED = 2
private const val PREVIEW_DUE = 3
