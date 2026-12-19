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

/**
 * The state right after a request. Having just asked, a refusal without a rationale can only be
 * permanent. A grant the user has switched off in the system settings, which notifications allow,
 * counts as permanent too, because only those settings can turn it back on.
 */
internal fun resolveStateAfterRequest(
    granted: Boolean,
    showRationale: Boolean,
    switchedOff: Boolean,
): PermissionState = when {
    granted && switchedOff -> PermissionState.PERMANENTLY_DENIED
    granted -> PermissionState.GRANTED
    showRationale -> PermissionState.DENIED
    else -> PermissionState.PERMANENTLY_DENIED
}

/**
 * The state a query can tell without asking. A refusal without a rationale reads as never asked:
 * the next request shows the dialog or comes back permanently denied at once, while the opposite
 * guess would send a fresh install to the system settings before it ever asked.
 */
internal fun resolveQueriedState(
    granted: Boolean,
    showRationale: Boolean,
    switchedOff: Boolean,
): PermissionState = when {
    granted && switchedOff -> PermissionState.PERMANENTLY_DENIED
    granted -> PermissionState.GRANTED
    showRationale -> PermissionState.DENIED
    else -> PermissionState.NOT_DETERMINED
}
