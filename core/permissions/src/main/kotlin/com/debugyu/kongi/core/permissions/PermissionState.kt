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

package com.debugyu.kongi.core.permissions

/** Where a [Permission] stands, as far as the app can tell. */
enum class PermissionState {
    GRANTED,

    /** Refused, but the system will show its dialog again. */
    DENIED,

    /** Only the system settings can change this; asking again shows nothing. */
    PERMANENTLY_DENIED,

    /**
     * Never asked, as far as a query can tell. Android cannot tell this apart from
     * [PERMANENTLY_DENIED] without asking, so asking is how the screen finds out.
     */
    NOT_DETERMINED,
}

/**
 * Returns the state to show after a query returned [queried].
 *
 * A query reports a permanent refusal as [PermissionState.NOT_DETERMINED], and asking for a
 * permission pauses and resumes the activity, so the query that follows every request would
 * otherwise undo the refusal the request had just seen.
 */
fun PermissionState.mergeRechecked(queried: PermissionState): PermissionState =
    if (queried == PermissionState.NOT_DETERMINED && this == PermissionState.PERMANENTLY_DENIED) {
        this
    } else {
        queried
    }
