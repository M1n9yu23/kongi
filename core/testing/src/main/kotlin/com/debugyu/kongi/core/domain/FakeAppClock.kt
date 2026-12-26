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

import java.time.DayOfWeek
import java.time.Instant
import java.time.ZoneId

/**
 * An [AppClock] that stays at [instant] in [zone] until a test moves it. Its weeks start on
 * [firstDayOfWeek], whatever the locale of the machine the test runs on.
 */
class FakeAppClock(
    var instant: Instant,
    var zone: ZoneId,
    var firstDayOfWeek: DayOfWeek = DayOfWeek.SUNDAY,
) : AppClock {

    override fun now(): Instant = instant

    override fun zone(): ZoneId = zone

    override fun firstDayOfWeek(): DayOfWeek = firstDayOfWeek
}
