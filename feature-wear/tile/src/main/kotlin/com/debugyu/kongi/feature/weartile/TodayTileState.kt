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

import com.debugyu.kongi.domain.house.model.Cabin
import com.debugyu.kongi.domain.pet.model.KongiMood
import com.debugyu.kongi.domain.pet.model.KongiStage
import com.debugyu.kongi.domain.watchtoday.model.WatchDay
import com.debugyu.kongi.domain.watchtoday.model.WatchKongi
import com.debugyu.kongi.ui.house.SceneConditions
import com.debugyu.kongi.ui.house.toSceneConditions
import com.debugyu.kongi.ui.watchtoday.WatchProgressUi
import com.debugyu.kongi.ui.watchtoday.toWatchProgressUi
import java.time.LocalDateTime

/** What the today tile shows, in the same cases as the watch's Kongi screen. */
internal sealed interface TodayTileState {

    /** Nothing has come from the phone yet, so there is no Kongi to show. */
    data object NotReceived : TodayTileState

    /** The phone app has no Kongi yet: Kongi is adopted on the phone. */
    data object NotAdopted : TodayTileState

    /**
     * The watch's copy is from another day. [kongi] waits for today's, calm or asleep; null when
     * the copy has no Kongi.
     */
    data class Outdated(val kongi: TodayTileKongi?) : TodayTileState

    /** Kongi as it feels today and how far today has come; [progress] is null when none is listed. */
    data class Ready(val kongi: TodayTileKongi, val progress: WatchProgressUi?) : TodayTileState
}

/**
 * Kongi in the room the user arranged on the phone.
 *
 * @property conditions the room at the hour the tile is shown.
 */
internal data class TodayTileKongi(
    val stage: KongiStage,
    val mood: KongiMood,
    val cabin: Cabin,
    val conditions: SceneConditions,
)

/** Returns what the tile shows of this day at [dateTime] on the watch's clock. */
internal fun WatchDay.toTodayTileState(dateTime: LocalDateTime): TodayTileState = when (this) {
    WatchDay.NotReceived -> TodayTileState.NotReceived

    is WatchDay.Outdated -> TodayTileState.Outdated(kongi?.toTodayTileKongi(dateTime))

    is WatchDay.Current -> {
        val kongi = today.kongi
        if (kongi == null) {
            TodayTileState.NotAdopted
        } else {
            TodayTileState.Ready(
                kongi = kongi.toTodayTileKongi(dateTime),
                progress = today.habits.toWatchProgressUi(),
            )
        }
    }
}

private fun WatchKongi.toTodayTileKongi(dateTime: LocalDateTime) = TodayTileKongi(
    stage = stage,
    mood = mood,
    cabin = cabin,
    conditions = ambience.toSceneConditions(dateTime),
)
