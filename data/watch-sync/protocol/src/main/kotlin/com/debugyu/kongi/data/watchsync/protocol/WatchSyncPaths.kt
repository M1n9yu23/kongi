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

/** The Data Layer paths of the items the phone and the watch keep. */
object WatchSyncPaths {

    /** The phone's [TodaySnapshotDto]: what the watch shows. */
    const val TODAY: String = "/kongi/today"

    /** Each watch's [CheckRequestsDto]: taps the phone has not confirmed yet. */
    const val CHECK_REQUESTS: String = "/kongi/check-requests"
}
