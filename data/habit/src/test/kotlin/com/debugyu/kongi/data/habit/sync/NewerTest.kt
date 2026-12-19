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

package com.debugyu.kongi.data.habit.sync

import assertk.assertThat
import assertk.assertions.isEqualTo
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import java.time.Instant

internal class NewerTest {

    @ParameterizedTest(name = "device={0}, backup={1} -> {2}")
    @MethodSource("cases")
    fun newerOf_picksTheLaterChange(device: Instant?, backup: Instant?, expected: Newer) {
        assertThat(newerOf(device, backup)).isEqualTo(expected)
    }

    private companion object {
        val EARLIER: Instant = Instant.parse("2026-12-14T05:00:00Z")
        val LATER: Instant = Instant.parse("2026-12-14T05:00:00.001Z")

        @JvmStatic
        fun cases() = listOf(
            Arguments.of(null, null, Newer.NEITHER),
            Arguments.of(EARLIER, EARLIER, Newer.NEITHER),
            Arguments.of(EARLIER, null, Newer.DEVICE),
            Arguments.of(null, EARLIER, Newer.BACKUP),
            Arguments.of(EARLIER, LATER, Newer.BACKUP),
            Arguments.of(LATER, EARLIER, Newer.DEVICE),
        )
    }
}
