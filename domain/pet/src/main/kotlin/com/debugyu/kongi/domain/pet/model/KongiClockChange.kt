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

import java.time.LocalDateTime
import java.time.LocalTime

/**
 * Returns the first local date and time after [now] at which the clock alone changes what Kongi
 * shows: midnight, when the day its mood is judged on moves on, Kongi's bedtime, or its wake-up
 * time, whichever comes first. Between two of these only a check-in or a habit edit changes it.
 *
 * For surfaces that are drawn once and then left alone, such as a home screen widget, to know when
 * to be drawn again.
 */
fun kongiClockChangeAfter(now: LocalDateTime): LocalDateTime =
    listOf(LocalTime.MIDNIGHT, KongiMoodCalculator.SLEEP_START, KongiMoodCalculator.WAKE_UP)
        .map { time -> now.toLocalDate().atTime(time) }
        .map { at -> if (at.isAfter(now)) at else at.plusDays(1) }
        .min()
