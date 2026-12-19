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
 * The taps a watch made that the phone has not confirmed yet, kept at
 * [WatchSyncPaths.CHECK_REQUESTS].
 *
 * The watch adds a request when the user taps and removes it once its id shows up in
 * [TodaySnapshotDto.handledRequestIds]. Because the list is a data item, taps made while the
 * watch is away from the phone wait on the watch and reach the phone when the two reconnect.
 *
 * @property refreshRequest a random id the watch replaces each time it finds the phone's snapshot
 *   from another day, or null. The phone does not read it: a new id changes the item, and a change
 *   wakes the phone app, which publishes a snapshot for its own today.
 */
@Serializable
data class CheckRequestsDto(
    @SerialName("requests") val requests: List<CheckRequestDto> = emptyList(),
    @SerialName("refreshRequest") val refreshRequest: String? = null,
)

/**
 * One tap on the watch.
 *
 * @property id a random id the watch picks, so the phone applies each tap once.
 * @property date the [TodaySnapshotDto.date] of the list the user tapped.
 * @property action one of [CheckActions]. The phone drops a request whose action it does not know.
 */
@Serializable
data class CheckRequestDto(
    @SerialName("id") val id: String,
    @SerialName("habitId") val habitId: Long,
    @SerialName("date") val date: String,
    @SerialName("action") val action: String,
)

/** The values of [CheckRequestDto.action]. */
object CheckActions {

    /** Adds one completion. */
    const val CHECK: String = "check"

    /** Takes one completion back. */
    const val UNDO: String = "undo"
}
