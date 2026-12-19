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

package com.debugyu.kongi.domain.pet.model

import assertk.assertThat
import assertk.assertions.isEqualTo
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import java.time.LocalDateTime

internal class KongiClockChangeTest {

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource(
        // During the day, bedtime comes next.
        "2026-12-10T12:00, 2026-12-10T23:00",
        "2026-12-10T06:00, 2026-12-10T23:00",
        // After bedtime, midnight.
        "2026-12-10T23:00, 2026-12-11T00:00",
        "2026-12-10T23:59:59, 2026-12-11T00:00",
        // At or after midnight, wake-up.
        "2026-12-11T00:00, 2026-12-11T06:00",
        "2026-12-11T05:59, 2026-12-11T06:00",
        // A change is always strictly later, so a caller at the very moment moves on.
        "2026-12-11T06:00, 2026-12-11T23:00",
        // The year turns like any other day.
        "2026-12-31T23:30, 2027-01-01T00:00",
    )
    fun `the next change is the first of midnight, bedtime and wake-up after now`(
        now: LocalDateTime,
        expected: LocalDateTime,
    ) {
        assertThat(kongiClockChangeAfter(now)).isEqualTo(expected)
    }
}
