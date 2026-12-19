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

package com.debugyu.kongi.core.time

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import org.junit.jupiter.api.Test
import java.time.Duration
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

internal class TimeTravelTest {

    private val seoul = ZoneId.of("Asia/Seoul")
    private val realNow = Instant.parse("2026-12-12T05:00:00Z")

    @Test
    fun parse_at_movesToThatLocalTime() {
        val travel = TimeTravel.parse(at = "2026-12-12T23:59:30", by = null, reset = false)

        assertThat(travel).isEqualTo(TimeTravel.To(LocalDateTime.of(2026, 12, 12, 23, 59, 30)))
    }

    @Test
    fun parse_negativeDuration_movesBack() {
        val travel = TimeTravel.parse(at = null, by = "-P1D", reset = false)

        assertThat(travel).isEqualTo(TimeTravel.By(Duration.ofDays(-1)))
    }

    @Test
    fun parse_resetWithOthers_resets() {
        val travel = TimeTravel.parse(at = "2026-12-12T23:59:30", by = "PT1H", reset = true)

        assertThat(travel).isEqualTo(TimeTravel.Reset)
    }

    @Test
    fun parse_nothingGiven_isNull() {
        assertThat(TimeTravel.parse(at = null, by = null, reset = false)).isNull()
    }

    @Test
    fun parse_malformed_isNull() {
        assertThat(TimeTravel.parse(at = "tomorrow", by = null, reset = false)).isNull()
        assertThat(TimeTravel.parse(at = null, by = "1h", reset = false)).isNull()
    }

    @Test
    fun to_offsetIsFromRealTimeInDeviceZone() {
        // 05:00Z is 14:00 in Seoul, so 23:59:30 there is 9h 59m 30s ahead.
        val travel = TimeTravel.To(LocalDateTime.of(2026, 12, 12, 23, 59, 30))

        val offset = travel.offsetAfter(Duration.ofDays(3), realNow, seoul)

        assertThat(offset).isEqualTo(Duration.ofHours(9).plusMinutes(59).plusSeconds(30))
    }

    @Test
    fun by_addsToCurrentOffset() {
        val offset = TimeTravel.By(
            Duration.ofHours(-2),
        ).offsetAfter(Duration.ofHours(5), realNow, seoul)

        assertThat(offset).isEqualTo(Duration.ofHours(3))
    }

    @Test
    fun reset_isZero() {
        val offset = TimeTravel.Reset.offsetAfter(Duration.ofHours(5), realNow, seoul)

        assertThat(offset).isEqualTo(Duration.ZERO)
    }
}
