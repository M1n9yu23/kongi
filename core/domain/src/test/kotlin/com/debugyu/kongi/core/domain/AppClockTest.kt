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

package com.debugyu.kongi.core.domain

import assertk.assertThat
import assertk.assertions.isEqualTo
import org.junit.jupiter.api.Test
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

internal class AppClockTest {

    private val seoul = ZoneId.of("Asia/Seoul")
    private val newYork = ZoneId.of("America/New_York")

    @Test
    fun today_justBeforeLocalMidnight_isThatDay() {
        val clock = FakeAppClock(Instant.parse("2026-12-12T14:59:59Z"), seoul)

        assertThat(clock.today()).isEqualTo(LocalDate.of(2026, 12, 12))
    }

    @Test
    fun today_atLocalMidnight_isTheNextDay() {
        val clock = FakeAppClock(Instant.parse("2026-12-12T15:00:00Z"), seoul)

        assertThat(clock.today()).isEqualTo(LocalDate.of(2026, 12, 13))
    }

    @Test
    fun today_sameInstantInAnotherZone_followsThatZone() {
        val clock = FakeAppClock(Instant.parse("2026-12-12T15:00:00Z"), seoul)

        clock.zone = newYork

        assertThat(clock.today()).isEqualTo(LocalDate.of(2026, 12, 12))
    }

    @Test
    fun today_acrossDaylightSavingStart_keepsMidnightBoundary() {
        // New York skips 02:00-03:00 on 2026-03-08; midnight before it is 05:00Z.
        val midnight = Instant.parse("2026-03-08T05:00:00Z")
        val clock = FakeAppClock(midnight.minus(Duration.ofSeconds(1)), newYork)
        assertThat(clock.today()).isEqualTo(LocalDate.of(2026, 3, 7))

        clock.instant = midnight

        assertThat(clock.today()).isEqualTo(LocalDate.of(2026, 3, 8))
    }

    @Test
    fun localNow_followsTheZone() {
        val clock = FakeAppClock(Instant.parse("2026-12-12T14:30:00Z"), seoul)

        assertThat(clock.localNow()).isEqualTo(LocalDateTime.of(2026, 12, 12, 23, 30))

        clock.zone = newYork

        assertThat(clock.localNow()).isEqualTo(LocalDateTime.of(2026, 12, 12, 9, 30))
    }
}
