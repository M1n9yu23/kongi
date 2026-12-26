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
import assertk.assertions.isBetween
import assertk.assertions.isEqualTo
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.ResourceLock
import org.junit.jupiter.api.parallel.Resources
import java.time.DayOfWeek
import java.time.Instant
import java.time.ZoneId
import java.util.Locale
import java.util.TimeZone

@ResourceLock(Resources.TIME_ZONE)
@ResourceLock(Resources.LOCALE)
internal class SystemAppClockTest {

    @Test
    fun now_readsTheSystemClock() {
        val before = Instant.now()

        val now = SystemAppClock.now()

        assertThat(now).isBetween(before, Instant.now())
    }

    @Test
    fun zone_afterDefaultZoneChanges_returnsTheNewZone() {
        val original = TimeZone.getDefault()
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("Asia/Seoul"))
            assertThat(SystemAppClock.zone()).isEqualTo(ZoneId.of("Asia/Seoul"))

            TimeZone.setDefault(TimeZone.getTimeZone("Europe/London"))

            assertThat(SystemAppClock.zone()).isEqualTo(ZoneId.of("Europe/London"))
        } finally {
            TimeZone.setDefault(original)
        }
    }

    @Test
    fun firstDayOfWeek_afterDefaultLocaleChanges_followsTheNewOne() {
        val original = Locale.getDefault()
        try {
            Locale.setDefault(Locale.KOREA)
            assertThat(SystemAppClock.firstDayOfWeek()).isEqualTo(DayOfWeek.SUNDAY)

            Locale.setDefault(Locale.GERMANY)

            assertThat(SystemAppClock.firstDayOfWeek()).isEqualTo(DayOfWeek.MONDAY)
        } finally {
            Locale.setDefault(original)
        }
    }
}
