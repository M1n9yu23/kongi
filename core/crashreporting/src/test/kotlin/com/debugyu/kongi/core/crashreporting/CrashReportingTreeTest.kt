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

package com.debugyu.kongi.core.crashreporting

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import org.junit.jupiter.api.Test
import timber.log.Timber
import java.io.IOException

internal class CrashReportingTreeTest {

    private val reporter = FakeCrashReporter()
    private val tree = CrashReportingTree(reporter)

    @Test
    fun debugAndInfo_stayOnTheDevice() {
        tree.d("trace")
        tree.i("started")

        assertThat(reporter.logs).isEmpty()
        assertThat(reporter.nonFatals).isEmpty()
    }

    @Test
    fun warning_joinsTheTrailFormatted() {
        tree.w("Saving failed (error=%s)", "STORAGE")

        assertThat(reporter.logs).containsExactly("W: Saving failed (error=STORAGE)")
        assertThat(reporter.nonFatals).isEmpty()
    }

    @Test
    fun taggedLine_namesTheTag() {
        Timber.plant(tree)
        try {
            Timber.tag("Sync").w("Retrying")
        } finally {
            Timber.uproot(tree)
        }

        assertThat(reporter.logs).containsExactly("W/Sync: Retrying")
    }

    @Test
    fun errorWithThrowable_leavesTheMessageOutOfTheTrail() {
        val error = IOException("habit name: Read 30 pages")

        tree.e(error, "Saving failed")

        assertThat(reporter.logs).containsExactly("E: Saving failed (IOException)")
        assertThat(reporter.nonFatals).containsExactly(error)
    }

    @Test
    fun throwableWithoutLine_namesOnlyItsClass() {
        tree.e(IOException("secret"))

        assertThat(reporter.logs).containsExactly("E: (IOException)")
    }

    @Test
    fun warningWithThrowable_isNotReportedAsAnError() {
        tree.w(IOException("offline"), "Will retry")

        assertThat(reporter.logs).containsExactly("W: Will retry (IOException)")
        assertThat(reporter.nonFatals).isEmpty()
    }
}
