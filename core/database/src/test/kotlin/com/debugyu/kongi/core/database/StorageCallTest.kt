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

import assertk.assertFailure
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import com.debugyu.kongi.core.domain.DataError
import com.debugyu.kongi.core.domain.Outcome
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import java.io.IOException

internal class StorageCallTest {

    @Test
    fun storageCall_blockSucceeds_returnsItsOutcome() = runTest {
        val outcome = storageCall(SUBJECT) { Outcome.Success(42) }

        assertThat(outcome).isEqualTo(Outcome.Success(42))
    }

    @Test
    fun storageCall_blockThrowsOtherException_failsUnknown() = runTest {
        val outcome = storageCall<Int>(SUBJECT) { throw IOException("disk I/O error") }

        assertThat(outcome).isEqualTo(Outcome.Failure(DataError.Local.UNKNOWN))
    }

    @Test
    fun storageCall_blockIsCancelled_rethrowsCancellation() = runTest {
        assertFailure {
            storageCall<Int>(SUBJECT) { throw CancellationException("left the screen") }
        }
            .isInstanceOf<CancellationException>()
    }

    private companion object {
        const val SUBJECT = "시험"
    }
}
