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

package com.debugyu.kongi.core.database

import android.database.sqlite.SQLiteFullException
import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.Outcome
import kotlinx.coroutines.CancellationException
import timber.log.Timber

/**
 * Runs a write against a domain's database and turns a storage exception into a [DataError.Local].
 *
 * A full disk becomes [DataError.Local.DISK_FULL], which the user can act on; any other failure
 * becomes [DataError.Local.UNKNOWN]. Cancellation is rethrown, because a cancelled caller is not a
 * storage failure and must stop.
 *
 * @param subject whose data it is, in Korean, for the log only.
 */
suspend fun <T> storageCall(
    subject: String,
    block: suspend () -> Outcome<T, DataError.Local>,
): Outcome<T, DataError.Local> = try {
    block()
} catch (e: CancellationException) {
    throw e
} catch (e: SQLiteFullException) {
    Timber.e(e, "저장 공간이 부족해서 %s 데이터를 저장하지 못했어요", subject)
    Outcome.Failure(DataError.Local.DISK_FULL)
} catch (e: Exception) {
    Timber.e(e, "%s 데이터를 저장하지 못했어요", subject)
    Outcome.Failure(DataError.Local.UNKNOWN)
}
