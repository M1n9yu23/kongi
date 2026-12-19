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

import assertk.assertThat
import assertk.assertions.isEqualTo
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

internal class PermissionStateResolutionTest {

    @ParameterizedTest(name = "granted={0}, rationale={1}, switched off={2} -> {3}")
    @CsvSource(
        "true, false, false, GRANTED",
        "true, true, false, GRANTED",
        "true, false, true, PERMANENTLY_DENIED",
        "false, true, false, DENIED",
        "false, false, false, PERMANENTLY_DENIED",
        "false, false, true, PERMANENTLY_DENIED",
    )
    fun `a request's answer is never ambiguous`(
        granted: Boolean,
        showRationale: Boolean,
        switchedOff: Boolean,
        expected: PermissionState,
    ) {
        assertThat(resolveStateAfterRequest(granted, showRationale, switchedOff))
            .isEqualTo(expected)
    }

    @ParameterizedTest(name = "granted={0}, rationale={1}, switched off={2} -> {3}")
    @CsvSource(
        "true, false, false, GRANTED",
        "true, false, true, PERMANENTLY_DENIED",
        "false, true, false, DENIED",
        "false, false, false, NOT_DETERMINED",
        "false, false, true, NOT_DETERMINED",
    )
    fun `a query reads a refusal without a rationale as never asked`(
        granted: Boolean,
        showRationale: Boolean,
        switchedOff: Boolean,
        expected: PermissionState,
    ) {
        assertThat(resolveQueriedState(granted, showRationale, switchedOff)).isEqualTo(expected)
    }

    @ParameterizedTest(name = "{0} then queried {1} -> {2}")
    @CsvSource(
        "PERMANENTLY_DENIED, NOT_DETERMINED, PERMANENTLY_DENIED",
        "PERMANENTLY_DENIED, GRANTED, GRANTED",
        "DENIED, NOT_DETERMINED, NOT_DETERMINED",
        "NOT_DETERMINED, DENIED, DENIED",
        "GRANTED, PERMANENTLY_DENIED, PERMANENTLY_DENIED",
    )
    fun `a recheck never forgets a permanent refusal it cannot see`(
        before: PermissionState,
        queried: PermissionState,
        expected: PermissionState,
    ) {
        assertThat(before.mergeRechecked(queried)).isEqualTo(expected)
    }
}
