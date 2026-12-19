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

package com.debugyu.kongi.core.datalayer

import com.debugyu.kongi.core.domain.Outcome
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.CommonStatusCodes
import kotlinx.coroutines.CancellationException
import timber.log.Timber

/**
 * Runs [block], a call into Google Play services, and turns its failure into a [DataLayerError],
 * so no `ApiException` leaves this module. Cancellation is rethrown.
 */
internal suspend inline fun <T> dataLayerCall(block: () -> T): Outcome<T, DataLayerError> = try {
    Outcome.Success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    Outcome.Failure(e.toDataLayerError())
}

/** The [DataLayerError] for a failed Play services call, logged unless the API is missing. */
internal fun Throwable.toDataLayerError(): DataLayerError =
    if (this is ApiException && statusCode == CommonStatusCodes.API_NOT_CONNECTED) {
        DataLayerError.UNAVAILABLE
    } else {
        if (this is ApiException) {
            Timber.w("데이터 레이어 호출이 실패했어요 (상태 코드 %d)", statusCode)
        } else {
            Timber.w("데이터 레이어 호출이 실패했어요 (%s)", javaClass.simpleName)
        }
        DataLayerError.FAILED
    }
