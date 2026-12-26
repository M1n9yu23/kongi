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

package com.debugyu.kongi.data.watchsync.protocol.dto

import com.debugyu.kongi.data.watchsync.protocol.WatchSyncPaths
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Today as the phone sees it, published at [WatchSyncPaths.TODAY] whenever it changes.
 *
 * Enum values travel by their Kotlin names (`HabitIcon.WATER` is `"WATER"`, `KongiStage.Baby`
 * is `"Baby"`), so renaming one of those constants breaks watches that run an older app. A
 * reader that meets a name it does not know falls back to a default rather than failing.
 *
 * @property date the phone's local date the habits and counts belong to, as `2026-12-13`.
 * @property kongi null until the user adopts Kongi on the phone.
 * @property habits the habits due on [date], in the user's order.
 * @property handledRequestIds the [CheckRequestDto.id]s the phone has applied and the watch still
 *   lists. A watch drops a request from its list once the id appears here.
 * @property hapticsEnabled whether the user lets controls vibrate; true from phones that do not say.
 */
@Serializable
data class TodaySnapshotDto(
    @SerialName("date") val date: String,
    @SerialName("kongi") val kongi: KongiDto? = null,
    @SerialName("habits") val habits: List<TodayHabitDto> = emptyList(),
    @SerialName("handledRequestIds") val handledRequestIds: List<String> = emptyList(),
    @SerialName("hapticsEnabled") val hapticsEnabled: Boolean = true,
)

/**
 * Kongi on the snapshot's date.
 *
 * @property mood the mood at the hour the snapshot was published, for watches that do not work it
 *   out themselves.
 * @property recentDays how the days before the snapshot's date went, from which the watch works out
 *   the mood after its own taps and at its own hour; null from phones that do not say.
 * @property leavesToNextStage the leaves Kongi still needs to grow; null once it is grown, and from
 *   phones that do not say.
 * @property home where Kongi lives; null from phones that do not say. It is part of Kongi so that
 *   the watch forgets it as well once the user deletes everything on the phone.
 */
@Serializable
data class KongiDto(
    @SerialName("name") val name: String,
    @SerialName("stage") val stage: String,
    @SerialName("mood") val mood: String,
    @SerialName("recentDays") val recentDays: RecentDaysDto? = null,
    @SerialName("leavesToNextStage") val leavesToNextStage: Int? = null,
    @SerialName("home") val home: KongiHomeDto? = null,
)

/**
 * How the days before the snapshot's date went, as far back as the mood looks.
 *
 * @property due how many habits those days asked for.
 * @property filled how many of them were filled.
 */
@Serializable
data class RecentDaysDto(@SerialName("due") val due: Int, @SerialName("filled") val filled: Int)

/**
 * One habit due on the snapshot's date.
 *
 * @property count the completions recorded on that date so far.
 * @property target the habit's daily target; the habit is filled when [count] reaches it.
 * @property week null for a habit with days of its own, and from phones that do not know habits
 *   done some times a week.
 */
@Serializable
data class TodayHabitDto(
    @SerialName("id") val id: Long,
    @SerialName("name") val name: String,
    @SerialName("icon") val icon: String,
    @SerialName("count") val count: Int,
    @SerialName("target") val target: Int,
    @SerialName("week") val week: HabitWeekDto? = null,
)

/**
 * The week of a habit done some times a week, without the snapshot's date: a tap on the watch can
 * fill that day or empty it again before the phone answers, and nothing here changes with it.
 *
 * @property filledBefore the days of the week before the snapshot's date the habit was filled on.
 * @property target the days the week asks for.
 * @property isNeeded whether the week cannot do without the snapshot's date.
 */
@Serializable
data class HabitWeekDto(
    @SerialName("filledBefore") val filledBefore: Int,
    @SerialName("target") val target: Int,
    @SerialName("isNeeded") val isNeeded: Boolean,
)
