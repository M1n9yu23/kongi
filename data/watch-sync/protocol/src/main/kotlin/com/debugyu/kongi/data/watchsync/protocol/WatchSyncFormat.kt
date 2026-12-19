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

package com.debugyu.kongi.data.watchsync.protocol

import com.debugyu.kongi.data.watchsync.protocol.dto.CheckRequestsDto
import com.debugyu.kongi.data.watchsync.protocol.dto.TodaySnapshotDto
import kotlinx.serialization.json.Json

/**
 * Turns the items at [WatchSyncPaths] into bytes and back.
 *
 * Unknown fields are ignored, so the phone and the watch can each add a field before the other
 * learns it: Play updates the two apps separately.
 */
object WatchSyncFormat {

    private val json = Json { ignoreUnknownKeys = true }

    fun encode(snapshot: TodaySnapshotDto): ByteArray =
        json.encodeToString(TodaySnapshotDto.serializer(), snapshot).encodeToByteArray()

    fun encode(requests: CheckRequestsDto): ByteArray =
        json.encodeToString(CheckRequestsDto.serializer(), requests).encodeToByteArray()

    /** Returns the snapshot in [bytes], or null when they do not hold one. */
    fun decodeSnapshot(bytes: ByteArray): TodaySnapshotDto? = decodeOrNull {
        json.decodeFromString(TodaySnapshotDto.serializer(), bytes.decodeToString())
    }

    /** Returns the requests in [bytes], or null when they do not hold a list of them. */
    fun decodeRequests(bytes: ByteArray): CheckRequestsDto? = decodeOrNull {
        json.decodeFromString(CheckRequestsDto.serializer(), bytes.decodeToString())
    }

    // Malformed JSON, a missing field and a wrong type all throw SerializationException, which
    // is an IllegalArgumentException.
    private inline fun <T> decodeOrNull(decode: () -> T): T? = try {
        decode()
    } catch (_: IllegalArgumentException) {
        null
    }
}
