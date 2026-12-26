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

import com.debugyu.kongi.core.presentation.UiText
import com.debugyu.kongi.domain.watchtoday.model.WatchDay
import com.debugyu.kongi.domain.watchtoday.model.WatchDayTimeline
import com.debugyu.kongi.ui.watchtoday.toWatchProgressUi
import java.time.Instant

/** What the today complication shows: a count when today asks for habits, otherwise why not. */
internal sealed interface TodayComplicationState {

    /** [filled] of the [due] habits today asks for are done; [description] says so in words. */
    data class Progress(val filled: Int, val due: Int, val description: UiText) :
        TodayComplicationState

    /** Kongi is adopted, but no habit is due today. */
    data object NothingDue : TodayComplicationState

    /** Habits are listed today, but each can wait for another day of the week. */
    data object Free : TodayComplicationState

    /** Nothing has come from the phone yet. */
    data object NotReceived : TodayComplicationState

    /** The phone app has no Kongi yet. */
    data object NotAdopted : TodayComplicationState

    /** The watch's copy is from another day, so its counts would mislead. */
    data object Outdated : TodayComplicationState
}

internal fun WatchDay.toTodayComplicationState(): TodayComplicationState = when (this) {
    WatchDay.NotReceived -> TodayComplicationState.NotReceived

    is WatchDay.Outdated -> TodayComplicationState.Outdated

    is WatchDay.Current -> {
        val progress = today.habits.toWatchProgressUi()
        val expected = today.habits.filter { it.isExpected }
        when {
            today.kongi == null -> TodayComplicationState.NotAdopted

            progress == null -> TodayComplicationState.NothingDue

            expected.isEmpty() -> TodayComplicationState.Free

            else -> TodayComplicationState.Progress(
                filled = expected.count { it.isFilled },
                due = expected.size,
                description = progress.text,
            )
        }
    }
}

/**
 * The complication shows [now] until [nextDayStart], then [nextDay]; [nextDay] is null when
 * midnight changes nothing.
 */
internal data class TodayComplicationTimeline(
    val now: TodayComplicationState,
    val nextDayStart: Instant,
    val nextDay: TodayComplicationState?,
)

internal fun WatchDayTimeline.toTodayComplicationTimeline(): TodayComplicationTimeline {
    val current = now.toTodayComplicationState()
    val next = nextDay.toTodayComplicationState()
    return TodayComplicationTimeline(current, nextDayStart, next.takeIf { it != current })
}
