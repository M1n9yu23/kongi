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

import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.domain.watchtoday.model.WatchDay
import com.debugyu.kongi.domain.watchtoday.model.WatchDayTimeline
import com.debugyu.kongi.ui.watchtoday.WatchProgressUi
import com.debugyu.kongi.ui.watchtoday.toWatchProgressUi
import java.time.Instant

/** What the today tile shows, in the same cases as the watch's Kongi screen. */
internal sealed interface TodayTileState {

    /** Nothing has come from the phone yet, so there is no Kongi to show. */
    data object NotReceived : TodayTileState

    /** The phone app has no Kongi yet: Kongi is adopted on the phone. */
    data object NotAdopted : TodayTileState

    /**
     * The watch's copy is from another day. Kongi's [stage] still holds, its mood does not, so
     * Kongi is shown calm; null when the copy has no Kongi.
     */
    data class Outdated(val stage: KongiStage?) : TodayTileState

    /** Kongi as it feels today and how far today has come; [progress] is null when nothing is due. */
    data class Ready(val stage: KongiStage, val mood: KongiMood, val progress: WatchProgressUi?) :
        TodayTileState
}

internal fun WatchDay.toTodayTileState(): TodayTileState = when (this) {
    WatchDay.NotReceived -> TodayTileState.NotReceived

    is WatchDay.Outdated -> TodayTileState.Outdated(stage = kongi?.stage)

    is WatchDay.Current -> {
        val kongi = today.kongi
        if (kongi == null) {
            TodayTileState.NotAdopted
        } else {
            TodayTileState.Ready(
                stage = kongi.stage,
                mood = kongi.mood,
                progress = today.habits.toWatchProgressUi(),
            )
        }
    }
}

/**
 * The tile shows [now] until [nextDayStart], then [nextDay]; [nextDay] is null when midnight
 * changes nothing on the tile.
 */
internal data class TodayTileTimeline(
    val now: TodayTileState,
    val nextDayStart: Instant,
    val nextDay: TodayTileState?,
)

internal fun WatchDayTimeline.toTodayTileTimeline(): TodayTileTimeline {
    val current = now.toTodayTileState()
    val next = nextDay.toTodayTileState()
    return TodayTileTimeline(current, nextDayStart, next.takeIf { it != current })
}
